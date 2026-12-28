package app.aryan447.mpvium.repository.wyzie

import android.util.Log
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable
import kotlinx.serialization.json.Json
import okhttp3.HttpUrl.Companion.toHttpUrl
import okhttp3.HttpUrl.Companion.toHttpUrlOrNull
import okhttp3.OkHttpClient
import okhttp3.Request
import java.io.IOException
import java.net.URLEncoder
import java.util.Locale

/**
 * The Subtitle DB (thesubtitledb.org) keyless public lookup API.
 *
 * Every lookup and download works without an API key:
 * - IMDb lookups use `/v1/by-imdb/{imdbId}[/season/{s}[/episode/{e}]]`
 * - Title lookups use `/v1/by-title[/season/{s}[/episode/{e}]]?q=...`
 * - Downloads follow the API host's HTTPS redirect to its files host (guarded
 *   by [SubtitleSiteText.publicClient] against private/LAN addresses).
 */
internal class TheSubtitleDbProvider(
  baseClient: OkHttpClient,
  private val json: Json,
) : KeylessSubtitleProvider {
  private companion object {
    const val TAG = "TheSubtitleDbProvider"
    const val API_BASE = "https://api.thesubtitledb.org"
    const val HANDLE_PREFIX = "thesubtitledb://"
    const val MAX_RESULTS = 50
    val IMDB_DIGITS_REGEX = Regex("""^(?:tt)?(\d{5,10})$""", RegexOption.IGNORE_CASE)
  }

  private val client = baseClient

  override val id = "thesubtitledb"
  override val name = "TheSubtitleDB"

  override fun handles(url: String): Boolean = url.startsWith(HANDLE_PREFIX)

  override suspend fun search(
    query: String,
    imdbId: String?,
    season: Int?,
    episode: Int?,
    year: String?,
  ): List<WyzieSubtitle> = withContext(Dispatchers.IO) {
    val cleanImdb = imdbId?.trim()?.takeIf { IMDB_DIGITS_REGEX.matches(it) }?.let {
      if (it.lowercase(Locale.US).startsWith("tt")) it.lowercase(Locale.US) else "tt$it"
    }
    val cleanQuery = query.trim()
    if (cleanImdb == null && cleanQuery.isBlank()) return@withContext emptyList()

    val drill = buildString {
      if (season != null && season > 0) {
        append("/season/").append(season)
        if (episode != null && episode > 0) {
          append("/episode/").append(episode)
        }
      }
    }

    val url = if (cleanImdb != null) {
      "$API_BASE/v1/by-imdb/$cleanImdb$drill".toHttpUrl().newBuilder()
        .addQueryParameter("limit", MAX_RESULTS.toString())
        .addQueryParameter("sort", "lang")
        .addQueryParameter("client", "mpvium")
        .build()
    } else {
      "$API_BASE/v1/by-title$drill".toHttpUrl().newBuilder()
        .addQueryParameter("q", cleanQuery)
        .addQueryParameter("limit", MAX_RESULTS.toString())
        .addQueryParameter("sort", "lang")
        .addQueryParameter("client", "mpvium")
        .build()
    }

    val request = Request.Builder()
      .url(url)
      .header("User-Agent", SubtitleSiteText.USER_AGENT)
      .header("Accept", "application/json")
      .build()

    val bodyText = client.newCall(request).execute().use { response ->
      if (response.code == 404) return@withContext emptyList()
      if (!response.isSuccessful) {
        throw IOException("TheSubtitleDB request failed: HTTP ${response.code}")
      }
      String(SubtitleSiteText.readBody(response.body, SubtitleSiteText.MAX_PAGE_BYTES), Charsets.UTF_8)
    }

    val bundle = runCatching {
      json.decodeFromString<TsdbLookupBundle>(bodyText)
    }.onFailure {
      Log.w(TAG, "Failed to parse TheSubtitleDB response: ${it.message}")
    }.getOrNull() ?: return@withContext emptyList()

    if (bundle.title?.partial == true) return@withContext emptyList()
    val items = bundle.subtitles?.items.orEmpty()
    if (items.isEmpty()) return@withContext emptyList()

    val baseTitle = bundle.title?.name?.takeIf { it.isNotBlank() } ?: cleanQuery
    val episodeTag = SubtitleSiteText.episodeCode(season, episode)

    items.mapNotNull { entry ->
      val downloadUrl = entry.downloadUrl?.trim()?.takeIf { it.isNotEmpty() } ?: return@mapNotNull null
      val resolvedUrl = when {
        downloadUrl.startsWith("https://", ignoreCase = true) -> downloadUrl
        downloadUrl.startsWith("/") -> "$API_BASE$downloadUrl"
        else -> return@mapNotNull null
      }
      val parsed = resolvedUrl.toHttpUrlOrNull() ?: return@mapNotNull null
      if (!parsed.isHttps || SubtitleSiteText.isPrivateHost(parsed.host)) return@mapNotNull null

      val iso = normalizeLanguage(entry.language)
      val displayLang = SubtitleSiteLanguages.displayName(iso, entry.language)
      val format = entry.format?.trim()?.lowercase(Locale.US)?.takeIf { it.isNotEmpty() } ?: "srt"
      val releaseLabel = entry.releaseName?.trim()?.takeIf { it.isNotEmpty() }
      val displayName = buildString {
        append(baseTitle)
        if (!episodeTag.isNullOrBlank()) {
          append(' ').append(episodeTag)
        }
        if (releaseLabel != null && !releaseLabel.equals(baseTitle, ignoreCase = true)) {
          append(" · ").append(releaseLabel)
        }
      }

      val encodedUrl = URLEncoder.encode(resolvedUrl, "UTF-8")
      val handle = buildString {
        append(HANDLE_PREFIX).append(encodedUrl)
        append("?format=").append(format)
        if (season != null) append("&season=").append(season)
        if (episode != null) append("&episode=").append(episode)
      }

      WyzieSubtitle(
        id = "thesubtitledb_${entry.id}",
        url = handle,
        language = iso,
        display = displayLang,
        format = format,
        release = displayName,
        isHearingImpaired = entry.hearingImpaired == true,
        encoding = entry.encoding?.takeIf { it.isNotBlank() } ?: "UTF-8",
        source = name,
      )
    }
  }

  override suspend fun download(handle: String): Pair<ByteArray, String> = withContext(Dispatchers.IO) {
    val body = handle.removePrefix(HANDLE_PREFIX)
    val encodedUrl = body.substringBefore('?')
    val queryString = body.substringAfter('?', "")
    val targetUrl = SubtitleSiteText.decodePathSegment(encodedUrl)
    val parsed = targetUrl.toHttpUrlOrNull()
      ?: throw IOException("Invalid TheSubtitleDB download link")
    if (!parsed.isHttps || SubtitleSiteText.isPrivateHost(parsed.host)) {
      throw IOException("Refusing an unsafe TheSubtitleDB download link")
    }

    val format = queryParam(queryString, "format") ?: "srt"
    val season = queryParam(queryString, "season")?.toIntOrNull()
    val episode = queryParam(queryString, "episode")?.toIntOrNull()

    val request = Request.Builder()
      .url(parsed)
      .header("User-Agent", SubtitleSiteText.USER_AGENT)
      .header("Accept", "*/*")
      .build()

    val payload = client.newCall(request).execute().use { response ->
      if (!response.isSuccessful) {
        throw IOException("TheSubtitleDB download failed: HTTP ${response.code}")
      }
      SubtitleSiteText.readBody(response.body, SubtitleSiteText.MAX_FILE_BYTES)
    }

    if (SubtitleArchive.isZip(payload)) {
      return@withContext SubtitleArchive.unwrapIfZip(payload, format, season, episode)
    }
    if (looksLikeHtml(payload)) {
      throw IOException("TheSubtitleDB returned a web page instead of a subtitle file")
    }
    payload to format
  }

  private fun normalizeLanguage(raw: String?): String {
    val code = raw?.trim()?.lowercase(Locale.US)?.takeIf { it.isNotEmpty() } ?: return "en"
    return when (code) {
      "pb" -> "pt"
      "ea" -> "es"
      "zt", "ze" -> "zh"
      else -> SubtitleSiteLanguages.fromLanguageCode(code) ?: code
    }
  }

  private fun queryParam(query: String, key: String): String? =
    query.split('&')
      .firstOrNull { it.startsWith("$key=") }
      ?.substringAfter('=')
      ?.takeIf { it.isNotBlank() }

  private fun looksLikeHtml(bytes: ByteArray): Boolean {
    val head = String(bytes.copyOf(minOf(bytes.size, 256)), Charsets.ISO_8859_1)
      .trimStart()
      .lowercase(Locale.US)
    return head.startsWith("<!doctype html") || head.startsWith("<html")
  }

  @Serializable
  private data class TsdbLookupBundle(
    val title: TsdbTitle? = null,
    val subtitles: TsdbSubtitlePage? = null,
  )

  @Serializable
  private data class TsdbTitle(
    val name: String? = null,
    val partial: Boolean? = null,
  )

  @Serializable
  private data class TsdbSubtitlePage(
    val items: List<TsdbSubtitleItem> = emptyList(),
  )

  @Serializable
  private data class TsdbSubtitleItem(
    val id: Long = 0L,
    val language: String? = null,
    val format: String? = null,
    @SerialName("release_name") val releaseName: String? = null,
    @SerialName("hearing_impaired") val hearingImpaired: Boolean? = null,
    val encoding: String? = null,
    @SerialName("download_url") val downloadUrl: String? = null,
  )
}
