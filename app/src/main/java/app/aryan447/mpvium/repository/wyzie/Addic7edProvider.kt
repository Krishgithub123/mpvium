package app.aryan447.mpvium.repository.wyzie

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URLEncoder
import java.util.Locale

/**
 * Addic7ed.com, scraped without an account.
 *
 * Searches via `/srch.php?search=<query>&Submit=Search` (with a direct
 * `/serie/<Title>/<season>/<episode>/1` fallback for episodes) and parses
 * completed subtitle rows from each `Version ...` table. Downloads send the
 * required `Referer` header pointing back to `www.addic7ed.com`.
 */
internal class Addic7edProvider(
  baseClient: OkHttpClient,
) : KeylessSubtitleProvider {
  private companion object {
    const val TAG = "Addic7edProvider"
    const val BASE = "https://www.addic7ed.com"
    const val HANDLE_PREFIX = "addic7ed://"
    const val MAX_RESULTS = 60

    val MULTIPLE_RESULTS_REGEX = Regex("""<b>\d+\s+results found</b>""", RegexOption.IGNORE_CASE)
    val ZERO_RESULTS_REGEX = Regex("""<b>0\s+results found</b>""", RegexOption.IGNORE_CASE)
    val REFERER_SHOW_REGEX = Regex("""/show/(\d+)""")
    val VERSION_BLOCK_REGEX = Regex("""Version\s+([^,<]+),(.+?)</table>""", setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE))
    val SUB_ROW_REGEX = Regex(
      """class="language">([^<]+)<a[^>]*>.*?(\d+%\s*)?Completed.*?href="([^"]+)"><strong>(?:most updated|Download)""",
      setOf(RegexOption.DOT_MATCHES_ALL, RegexOption.IGNORE_CASE),
    )
    val DOWNLOAD_PATH_REGEX = Regex("""^/(?:updated|original)/\d+/\d+(?:/\d+)?$""")
  }

  private val client = baseClient

  override val id = "addic7ed"
  override val name = "Addic7ed.com"

  override fun handles(url: String): Boolean = url.startsWith(HANDLE_PREFIX)

  override suspend fun search(
    query: String,
    imdbId: String?,
    season: Int?,
    episode: Int?,
    year: String?,
  ): List<WyzieSubtitle> = withContext(Dispatchers.IO) {
    val cleanQuery = query.trim()
    if (cleanQuery.isBlank()) return@withContext emptyList()

    val searchTerm = buildString {
      append(cleanQuery)
      if (season != null && episode != null) {
        append(String.format(Locale.US, " %02d %02d", season, episode))
      } else if (!year.isNullOrBlank()) {
        append(' ').append(year.trim())
      }
    }.trim()

    val searchUrl = "$BASE/srch.php".toHttpUrl().newBuilder()
      .addQueryParameter("search", searchTerm)
      .addQueryParameter("Submit", "Search")
      .build()
      .toString()

    var pageHtml = fetchText(searchUrl, "$BASE/")
    var pageReferer = searchUrl

    if (MULTIPLE_RESULTS_REGEX.containsMatchIn(pageHtml)) {
      if (ZERO_RESULTS_REGEX.containsMatchIn(pageHtml)) {
        pageHtml = ""
      } else {
        val targetPath = findBestResultPath(pageHtml, season, episode)
        if (targetPath != null) {
          val resolved = "$BASE/${targetPath.trimStart('/')}"
          pageHtml = fetchText(resolved, searchUrl)
          pageReferer = resolved
        } else {
          pageHtml = ""
        }
      }
    }

    // Direct episode URL fallback when search returns nothing or fails to redirect.
    if ((pageHtml.isBlank() || !VERSION_BLOCK_REGEX.containsMatchIn(pageHtml)) && season != null && episode != null) {
      val encodedShow = URLEncoder.encode(cleanQuery.replace(' ', '_'), "UTF-8")
      val directUrl = "$BASE/serie/$encodedShow/$season/$episode/1"
      val directHtml = runCatching { fetchText(directUrl, "$BASE/") }.getOrNull()
      if (!directHtml.isNullOrBlank()) {
        pageHtml = directHtml
        pageReferer = directUrl
      }
    }

    if (pageHtml.isBlank()) return@withContext emptyList()
    parseEpisodeOrMoviePage(pageHtml, cleanQuery, season, episode, pageReferer)
  }

  override suspend fun download(handle: String): Pair<ByteArray, String> = withContext(Dispatchers.IO) {
    val body = handle.removePrefix(HANDLE_PREFIX)
    val rawPath = SubtitleSiteText.decodePathSegment(body.substringBefore('?'))
    val query = body.substringAfter('?', "")
    if (!rawPath.startsWith("/") || !DOWNLOAD_PATH_REGEX.matches(rawPath)) {
      throw IOException("Invalid Addic7ed download link")
    }
    val refererParam = query.split('&')
      .firstOrNull { it.startsWith("ref=") }
      ?.substringAfter('=')
      ?.let { SubtitleSiteText.decodePathSegment(it) }
    val referer = if (refererParam != null && refererParam.startsWith("/")) {
      "$BASE$refererParam"
    } else {
      "$BASE/show/1"
    }

    val url = "$BASE$rawPath"
    if (!SubtitleSiteText.isAllowedDownloadUrl(url, "addic7ed.com")) {
      throw IOException("Refusing an unexpected Addic7ed download link")
    }

    val request = Request.Builder()
      .url(url)
      .header("User-Agent", SubtitleSiteText.USER_AGENT)
      .header("Referer", referer)
      .build()

    val bytes = client.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        throw IOException("Addic7ed download failed: HTTP ${response.code}")
      }
      SubtitleSiteText.readBody(response.body, SubtitleSiteText.MAX_FILE_BYTES)
    }

    if (looksLikeHtml(bytes)) {
      throw IOException("Addic7ed returned a web page or daily download limit notice")
    }
    bytes to "srt"
  }

  private fun findBestResultPath(html: String, season: Int?, episode: Int?): String? {
    val pattern = if (season != null && episode != null) {
      Regex("""href="(serie/[^/]+/$season/$episode/[^"]+)"""", RegexOption.IGNORE_CASE)
    } else {
      Regex("""href="(movie/\d+)"""", RegexOption.IGNORE_CASE)
    }
    return pattern.find(html)?.groupValues?.get(1)
  }

  private fun parseEpisodeOrMoviePage(
    html: String,
    fallbackTitle: String,
    season: Int?,
    episode: Int?,
    refererUrl: String,
  ): List<WyzieSubtitle> {
    val refererPath = REFERER_SHOW_REGEX.find(html)?.value
      ?: refererUrl.removePrefix(BASE).takeIf { it.startsWith("/") }
      ?: "/show/1"
    val episodeTag = SubtitleSiteText.episodeCode(season, episode)
    val results = mutableListOf<WyzieSubtitle>()
    val seenLinks = HashSet<String>()

    for (versionMatch in VERSION_BLOCK_REGEX.findAll(html)) {
      val version = SubtitleSiteText.unescapeHtml(versionMatch.groupValues[1]).trim()
      val block = versionMatch.groupValues[2]
      val isHi = block.contains("Hearing Impaired", ignoreCase = true)

      for (rowMatch in SUB_ROW_REGEX.findAll(block)) {
        // Skip incomplete translations like "45% Completed"
        if (rowMatch.groupValues[2].isNotBlank()) continue

        val rawLang = SubtitleSiteText.unescapeHtml(rowMatch.groupValues[1])
          .replace(Regex("""\([^)]*\)"""), "")
          .trim()
        val rawHref = SubtitleSiteText.unescapeHtml(rowMatch.groupValues[3]).trim()
        val linkPath = when {
          rawHref.startsWith("/") -> rawHref
          rawHref.startsWith("$BASE/") -> rawHref.removePrefix(BASE)
          else -> "/$rawHref"
        }
        if (!DOWNLOAD_PATH_REGEX.matches(linkPath) || !seenLinks.add(linkPath)) continue

        val iso = SubtitleSiteLanguages.fromName(rawLang)
          ?: SubtitleSiteLanguages.fromLanguageCode(rawLang)
          ?: "en"
        val displayLang = SubtitleSiteLanguages.displayName(iso, rawLang)
        val displayName = buildString {
          append(fallbackTitle)
          if (!episodeTag.isNullOrBlank()) append(' ').append(episodeTag)
          if (version.isNotBlank()) append(" · ").append(version)
        }
        val handle = "$HANDLE_PREFIX${URLEncoder.encode(linkPath, "UTF-8")}?ref=${URLEncoder.encode(refererPath, "UTF-8")}"

        results.add(
          WyzieSubtitle(
            id = "addic7ed_${linkPath.hashCode()}",
            url = handle,
            language = iso,
            display = displayLang,
            format = "srt",
            release = displayName,
            isHearingImpaired = isHi,
            encoding = "UTF-8",
            source = name,
          ),
        )
        if (results.size >= MAX_RESULTS) return results
      }
    }
    return results
  }

  private fun fetchText(url: String, referer: String): String {
    val request = Request.Builder()
      .url(url)
      .header("User-Agent", SubtitleSiteText.USER_AGENT)
      .header("Referer", referer)
      .header("Accept", "text/html,application/xhtml+xml")
      .build()
    return client.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        Log.w(TAG, "Addic7ed HTTP ${response.code} for $url")
        throw IOException("Addic7ed request failed: HTTP ${response.code}")
      }
      String(SubtitleSiteText.readBody(response.body, SubtitleSiteText.MAX_PAGE_BYTES), Charsets.UTF_8)
    }
  }

  private fun looksLikeHtml(bytes: ByteArray): Boolean {
    val head = String(bytes.copyOf(minOf(bytes.size, 256)), Charsets.ISO_8859_1)
      .trimStart()
      .lowercase(Locale.US)
    return head.startsWith("<!doctype html") || head.startsWith("<html")
  }
}
