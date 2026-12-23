package app.aryan447.mpvium.utils.media

import android.annotation.SuppressLint
import android.content.Context
import android.graphics.Typeface
import android.net.Uri
import android.util.Log
import androidx.compose.ui.text.font.FontFamily
import com.github.k1rakishou.fsaf.FileManager
import com.yubyf.truetypeparser.TTFFile
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.util.Locale

private val FONT_FILE_REGEX = ".*\\.[ot]tf$".toRegex()

/** Copies font files from the selected directory to the app's internal storage. */
@SuppressLint("UseKtx")
fun copyFontsFromDirectory(
  context: Context,
  fileManager: FileManager,
  uriString: String,
) {
  runCatching {
    val destinationPath = context.filesDir.path + "/fonts"
    val destinationDir = fileManager.fromPath(destinationPath)

    if (!fileManager.exists(destinationDir)) {
      File(destinationPath).mkdirs()
    }

    val sourceDir = fileManager.fromUri(Uri.parse(uriString))
    if (sourceDir != null && fileManager.exists(sourceDir)) {
      fileManager.listFiles(sourceDir).forEach { file ->
        if (fileManager.isFile(file)) {
          val fileName = fileManager.getName(file)
          if (fileName.lowercase().matches(FONT_FILE_REGEX)) {
            val inputStream = fileManager.getInputStream(file) ?: return@forEach
            val outputFile = File(destinationPath, fileName)
            outputFile.outputStream().use { outputStream ->
              inputStream.use { it.copyTo(outputStream) }
            }
          }
        }
      }
    }
  }.onFailure { e ->
    Log.e("SubtitlesPreferences", "Error copying fonts", e)
  }
}

// getSimplifiedPathFromUri is defined in AdvancedPreferencesScreen.kt within this package.

/** Represents a custom font discovered in the app's internal fonts directory. */
data class CustomFontEntry(
  val familyName: String,
  val file: File,
)

/**
 * Loads custom fonts (family name + file) from the app's internal fonts directory for previews.
 * Returns one entry per family name (first match kept if duplicates exist).
 */
suspend fun loadCustomFontEntries(context: Context): List<CustomFontEntry> =
  withContext(Dispatchers.IO) {
    val fontsDir = File(context.filesDir, "fonts")
    if (!fontsDir.exists()) return@withContext emptyList()

    val fontFiles =
      fontsDir
        .listFiles()
        ?.filter { it.isFile && it.name.lowercase(Locale.ROOT).matches(FONT_FILE_REGEX) }
        .orEmpty()

    val entries = mutableListOf<CustomFontEntry>()
    val seenFamilies = mutableSetOf<String>()

    for (fontFile in fontFiles) {
      val familyName =
        runCatching {
          fontFile.inputStream().use { input ->
            TTFFile
              .open(input)
              .families
              .values
              .firstOrNull()
          }
        }.getOrNull()

      if (!familyName.isNullOrBlank() && seenFamilies.add(familyName)) {
        entries += CustomFontEntry(familyName, fontFile)
      }
    }

    entries.sortedBy { it.familyName }
  }

/**
 * Builds a Compose [FontFamily] from a font file in the app's internal subtitle fonts directory.
 * Returns null if [familyName] is blank or the matching font file cannot be loaded.
 */
suspend fun loadCustomFontFamily(
  context: Context,
  familyName: String,
): FontFamily? = withContext(Dispatchers.IO) {
  if (familyName.isBlank()) return@withContext null
  val entry = loadCustomFontEntries(context).firstOrNull {
    it.familyName.equals(familyName, ignoreCase = true)
  } ?: return@withContext null
  createFontFamilyFromFile(entry.file)
}

/** Creates a Compose [FontFamily] from a font file safely, returning null on invalid files. */
fun createFontFamilyFromFile(file: File): FontFamily? =
  runCatching { FontFamily(Typeface.createFromFile(file)) }.getOrNull()
