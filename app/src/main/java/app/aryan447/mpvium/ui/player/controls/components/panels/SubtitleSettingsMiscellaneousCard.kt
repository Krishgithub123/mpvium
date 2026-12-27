package app.aryan447.mpvium.ui.player.controls.components.panels

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AlignVerticalCenter
import androidx.compose.material.icons.filled.EditOff
import androidx.compose.material.icons.filled.FormatSize
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import app.aryan447.mpvium.preferences.preference.collectAsState as collectPreferenceAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import app.aryan447.mpvium.R
import app.aryan447.mpvium.preferences.SubtitlesPreferences
import app.aryan447.mpvium.preferences.SubtitleScope
import app.aryan447.mpvium.preferences.preference.deleteAndGet
import app.aryan447.mpvium.presentation.components.ExpandableCard
import app.aryan447.mpvium.presentation.components.SliderItem
import app.aryan447.mpvium.repository.subtitle.SubtitleProfileRepository
import app.aryan447.mpvium.ui.player.controls.CARDS_MAX_WIDTH
import app.aryan447.mpvium.ui.player.controls.components.sheets.toFixed
import app.aryan447.mpvium.ui.player.controls.panelCardsColors
import app.aryan447.mpvium.ui.theme.spacing
import `is`.xyz.mpv.MPV
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlin.math.roundToInt
import me.zhanghai.compose.preference.ProvidePreferenceLocals
import app.aryan447.mpvium.ui.preferences.HapticSwitchPreference
import org.koin.compose.koinInject
import app.aryan447.mpvium.ui.player.MpvPlayer
import `is`.xyz.mpv.propFlow

@Composable
fun SubtitlesMiscellaneousCard(modifier: Modifier = Modifier) {
  val preferences = koinInject<SubtitlesPreferences>()
  val subtitleProfileRepository = koinInject<SubtitleProfileRepository>()
  val coroutineScope = rememberCoroutineScope()
  var isExpanded by remember { mutableStateOf(true) }
  ExpandableCard(
    isExpanded,
    title = {
      Row(horizontalArrangement = Arrangement.spacedBy(MaterialTheme.spacing.medium)) {
        Icon(Icons.Default.Tune, null)
        Text(stringResource(R.string.player_sheets_sub_misc_card_title))
      }
    },
    onExpand = { isExpanded = !isExpanded },
    modifier.widthIn(max = CARDS_MAX_WIDTH),
    colors = panelCardsColors(),
  ) {
    ProvidePreferenceLocals {
      Column {
        var overrideAssSubs by remember {
          mutableStateOf(MpvPlayer.mpv.getPropertyString("sub-ass-override") == "force")
        }
        HapticSwitchPreference(
          overrideAssSubs,
          onValueChange = {
            overrideAssSubs = it
            preferences.overrideAssSubs.set(it)
            MpvPlayer.mpv.setPropertyString("sub-ass-override", if (it) "force" else "scale")
            MpvPlayer.mpv.setPropertyString("secondary-sub-ass-override", if (it) "force" else "scale")
          },
          { Text(stringResource(R.string.player_sheets_sub_override_ass)) },
        )
        var scaleByWindow by remember {
          mutableStateOf(MpvPlayer.mpv.getPropertyString("sub-scale-by-window") == "yes")
        }
        HapticSwitchPreference(
          scaleByWindow,
          onValueChange = {
            scaleByWindow = it
            preferences.scaleByWindow.set(it)
            val value = if (it) "yes" else "no"
            MpvPlayer.mpv.setPropertyString("sub-scale-by-window", value)
            MpvPlayer.mpv.setPropertyString("sub-use-margins", value)
          },
          { Text(stringResource(R.string.player_sheets_sub_scale_by_window)) },
          summary = { Text(stringResource(R.string.player_sheets_sub_scale_by_window_summary)) },
        )
        val subScale by MpvPlayer.mpv.propFlow<Float>("sub-scale").collectAsState()
        val subPos by MpvPlayer.mpv.propFlow<Int>("sub-pos").collectAsState()
        val currentScalePercent = ((subScale ?: preferences.subScale.get()) * 100f)
          .roundToInt()
          .coerceIn(
            SubtitlesPreferences.MIN_SUB_SCALE_PERCENT,
            SubtitlesPreferences.MAX_SUB_SCALE_PERCENT,
          )
        SliderItem(
          label = stringResource(R.string.player_sheets_sub_scale),
          value = currentScalePercent.toFloat(),
          valueText = "$currentScalePercent%",
          onChange = { raw ->
            val percent = raw.roundToInt().coerceIn(
              SubtitlesPreferences.MIN_SUB_SCALE_PERCENT,
              SubtitlesPreferences.MAX_SUB_SCALE_PERCENT,
            )
            val newScale = percent / 100f
            if (preferences.subtitleScope.get() == SubtitleScope.PER_TITLE) {
              val mediaTitle = MpvPlayer.mpv.getPropertyString("force-media-title")
                ?.takeIf { it.isNotBlank() }
                ?: MpvPlayer.mpv.getPropertyString("media-title")
                ?: ""
              val path = MpvPlayer.mpv.getPropertyString("path")
              val key = subtitleProfileRepository.resolveKey(mediaTitle, path)
              val currentPos = (MpvPlayer.mpv.getPropertyInt("sub-pos") ?: preferences.subPos.get())
                .coerceIn(SubtitlesPreferences.MIN_SUB_POS, SubtitlesPreferences.MAX_SUB_POS)
              coroutineScope.launch(Dispatchers.IO) {
                subtitleProfileRepository.saveProfile(key, subPos = currentPos, subScale = newScale)
              }
            } else {
              preferences.subScale.set(newScale)
            }
            MpvPlayer.mpv.setPropertyFloat("sub-scale", newScale)
          },
          min = SubtitlesPreferences.MIN_SUB_SCALE_PERCENT.toFloat(),
          max = SubtitlesPreferences.MAX_SUB_SCALE_PERCENT.toFloat(),
          steps = SubtitlesPreferences.MAX_SUB_SCALE_PERCENT - SubtitlesPreferences.MIN_SUB_SCALE_PERCENT - 1,
          icon = {
            Icon(
              Icons.Default.FormatSize,
              null,
            )
          },
        )
        val persistSubPos by preferences.persistSubPos.collectPreferenceAsState()
        val currentSubPos = (subPos ?: preferences.subPos.get())
          .coerceIn(SubtitlesPreferences.MIN_SUB_POS, SubtitlesPreferences.MAX_SUB_POS)
        SliderItem(
          label = stringResource(R.string.player_sheets_sub_position),
          value = currentSubPos.toFloat(),
          valueText = currentSubPos.toString(),
          onChange = { raw ->
            val clampedPos = raw.roundToInt().coerceIn(
              SubtitlesPreferences.MIN_SUB_POS,
              SubtitlesPreferences.MAX_SUB_POS,
            )
            if (preferences.subtitleScope.get() == SubtitleScope.PER_TITLE) {
              val mediaTitle = MpvPlayer.mpv.getPropertyString("force-media-title")
                ?.takeIf { it.isNotBlank() }
                ?: MpvPlayer.mpv.getPropertyString("media-title")
                ?: ""
              val path = MpvPlayer.mpv.getPropertyString("path")
              val key = subtitleProfileRepository.resolveKey(mediaTitle, path)
              val currentScale = (MpvPlayer.mpv.getPropertyFloat("sub-scale") ?: preferences.subScale.get())
                .coerceIn(SubtitlesPreferences.MIN_SUB_SCALE, SubtitlesPreferences.MAX_SUB_SCALE)
              coroutineScope.launch(Dispatchers.IO) {
                subtitleProfileRepository.saveProfile(key, subPos = clampedPos, subScale = currentScale)
              }
            } else if (persistSubPos) {
              preferences.subPos.set(clampedPos)
            }
            MpvPlayer.mpv.setPropertyInt("sub-pos", clampedPos)
            MpvPlayer.mpv.setPropertyInt("secondary-sub-pos", (clampedPos - 10).coerceIn(1, 100))
          },
          min = SubtitlesPreferences.MIN_SUB_POS.toFloat(),
          max = SubtitlesPreferences.MAX_SUB_POS.toFloat(),
          steps = SubtitlesPreferences.MAX_SUB_POS - SubtitlesPreferences.MIN_SUB_POS - 1,
          icon = {
            Icon(
              Icons.Default.AlignVerticalCenter,
              null,
            )
          },
        )
        HapticSwitchPreference(
          value = persistSubPos,
          onValueChange = { preferences.persistSubPos.set(it) },
          title = { Text(stringResource(R.string.pref_subtitles_persist_pos_title)) },
          summary = { Text(stringResource(R.string.pref_subtitles_persist_pos_summary)) },
        )
        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .padding(end = MaterialTheme.spacing.medium, bottom = MaterialTheme.spacing.medium),
          horizontalArrangement = Arrangement.End,
        ) {
          TextButton(
            onClick = {
              if (preferences.subtitleScope.get() == SubtitleScope.PER_TITLE) {
                val mediaTitle = MpvPlayer.mpv.getPropertyString("force-media-title")
                  ?.takeIf { it.isNotBlank() }
                  ?: MpvPlayer.mpv.getPropertyString("media-title")
                  ?: ""
                val path = MpvPlayer.mpv.getPropertyString("path")
                val key = subtitleProfileRepository.resolveKey(mediaTitle, path)
                coroutineScope.launch(Dispatchers.IO) {
                  subtitleProfileRepository.deleteProfile(key)
                }
              }
              preferences.subPos.deleteAndGet().coerceIn(
                SubtitlesPreferences.MIN_SUB_POS,
                SubtitlesPreferences.MAX_SUB_POS,
              ).let {
                MpvPlayer.mpv.setPropertyInt("sub-pos", it)
                MpvPlayer.mpv.setPropertyInt("secondary-sub-pos", (it - 10).coerceIn(1, 100))
              }
              preferences.subScale.deleteAndGet().coerceIn(
                SubtitlesPreferences.MIN_SUB_SCALE,
                SubtitlesPreferences.MAX_SUB_SCALE,
              ).let {
                MpvPlayer.mpv.setPropertyFloat("sub-scale", it)
              }
              val defaultOverride = preferences.overrideAssSubs.deleteAndGet()
              overrideAssSubs = defaultOverride
              MpvPlayer.mpv.setPropertyString("sub-ass-override", if (defaultOverride) "force" else "scale")
              MpvPlayer.mpv.setPropertyString("secondary-sub-ass-override", if (defaultOverride) "force" else "scale")
              val defaultScaleByWindow = preferences.scaleByWindow.deleteAndGet()
              scaleByWindow = defaultScaleByWindow
              val scaleValue = if (defaultScaleByWindow) "yes" else "no"
              MpvPlayer.mpv.setPropertyString("sub-scale-by-window", scaleValue)
              MpvPlayer.mpv.setPropertyString("sub-use-margins", scaleValue)
            },
          ) {
            Row {
              Icon(Icons.Default.EditOff, null)
              Text(stringResource(R.string.generic_reset))
            }
          }
        }
      }
    }
  }
}
