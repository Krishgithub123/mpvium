package app.aryan447.mpvium.ui.player.controls

import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsFocusedAsState
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.asPaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.systemGestures
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.systemGestureExclusion
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.AspectRatio
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.FitScreen
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PictureInPictureAlt
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.ZoomOutMap
import androidx.compose.material.icons.outlined.Forward10
import androidx.compose.material.icons.outlined.GraphicEq
import androidx.compose.material.icons.outlined.MoreVert
import androidx.compose.material.icons.outlined.Replay10
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.key
import androidx.compose.ui.input.key.onKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import app.aryan447.mpvium.R
import app.aryan447.mpvium.preferences.CustomScriptButton
import app.aryan447.mpvium.preferences.PlayerUiBackgroundStyle
import app.aryan447.mpvium.ui.components.IconTooltipBox
import app.aryan447.mpvium.ui.player.Panels
import app.aryan447.mpvium.ui.player.PlayerActivity
import app.aryan447.mpvium.ui.player.PlayerTitleMode
import app.aryan447.mpvium.ui.player.PlayerViewModel
import app.aryan447.mpvium.ui.player.SeekCacheResolver
import app.aryan447.mpvium.ui.player.Sheets
import app.aryan447.mpvium.ui.player.VideoAspect
import app.aryan447.mpvium.ui.player.controls.components.CustomButtonsRow
import app.aryan447.mpvium.ui.player.controls.components.IntroSkipChip
import app.aryan447.mpvium.ui.player.controls.components.PlayerControlBackdropSurface
import app.aryan447.mpvium.ui.player.controls.components.formatPlaybackEndTime
import app.aryan447.mpvium.ui.theme.LocalGlass
import app.aryan447.mpvium.ui.theme.playerGlass
import app.aryan447.mpvium.ui.utils.LocalIsTv
import app.aryan447.mpvium.ui.utils.tvFocusHighlight
import app.aryan447.mpvium.utils.media.EpisodeTitleFormatter
import dev.vivvvek.seeker.Segment
import `is`.xyz.mpv.Utils
import java.util.Locale
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlinx.collections.immutable.ImmutableList

/**
 * Lumen player layout: modern, minimalist Material 3 Expressive floating dock.
 *
 * Characteristics:
 * - Top bar: Circular tonal Back button, clean borderless title / episode stack (tap opens
 *   Playlist or Chapters), and compact Lock + PiP buttons at the trailing edge.
 * - Center: Completely unobstructed video frame.
 * - Bottom dock: Single rounded Material 3 tonal surface (`widthIn(max = 780.dp)` centered for
 *   tablets and 16:9 Android TV) containing:
 *   - Slim expressive Material 3 Slider with buffered ranges, chapter markers, floating scrub
 *     time preview pill, smooth Float dragging with whole-second seek dispatch, and inline
 *     tabular timers (tap end timer to cycle Remaining / Total / End-Time).
 *   - Balanced 3-zone action bar:
 *     [ Subtitles | Audio | Speed ]  [ Replay 10 | Morphing Play/Pause | Forward 10 ]  [ Aspect | More ]
 *     (Stacks into clean transport + secondary rows on narrow portrait widths.)
 */
@OptIn(
  ExperimentalMaterial3Api::class,
  ExperimentalMaterial3ExpressiveApi::class,
  ExperimentalFoundationApi::class,
)
@Composable
fun LumenPlayerControls(
  viewModel: PlayerViewModel,
  onBackPress: () -> Unit,
  onOpenSheet: (Sheets) -> Unit,
  onOpenPanel: (Panels) -> Unit,
  activity: PlayerActivity,
  controlsShown: Boolean,
  areControlsLocked: Boolean,
  isSeeking: Boolean,
  onSeekingChanged: (Boolean) -> Unit,
  resetControlsTimestamp: () -> Unit,
  paused: Boolean,
  /** Read only inside the timeline so playback ticks don't recompose the whole layout. */
  position: () -> Float,
  duration: Float,
  chapters: ImmutableList<Segment>,
  currentChapter: Int?,
  cacheRanges: ImmutableList<SeekCacheResolver.SeekableRange>,
  invertDuration: Boolean,
  showEndTime: Boolean,
  onToggleInvertDuration: () -> Unit,
  mediaTitle: String = "",
  tmdbEpisodeTitle: String? = null,
  titleLogoUrl: String? = null,
  showEpisodeHeader: Boolean = true,
  titleMode: PlayerTitleMode = PlayerTitleMode.TwoLine,
  amoledMode: Boolean = false,
  showUiBackground: Boolean = true,
  showSystemStatusBar: Boolean = false,
  showSystemNavigationBar: Boolean = false,
  tabletBottomOffset: Dp = 0.dp,
  isSpeedNonOne: Boolean = false,
  playbackSpeed: Float = 1f,
  aspect: VideoAspect = VideoAspect.Fit,
  playPauseFocusRequester: FocusRequester = remember { FocusRequester() },
  customButtons: List<CustomScriptButton> = emptyList(),
  reduceMotion: Boolean = false,
  onSeekbarOccupiedHeightChanged: (Float) -> Unit = {},
  modifier: Modifier = Modifier,
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val haptic = LocalHapticFeedback.current
  val configuration = LocalConfiguration.current
  val isTv = LocalIsTv.current
  val isPortrait = configuration.orientation == Configuration.ORIENTATION_PORTRAIT
  val isCompactWidth = configuration.screenWidthDp < 560 || isPortrait
  val nextEpisodePrompt by viewModel.nextEpisodePrompt.collectAsState()
  val nextEpisodeRemaining by viewModel.nextEpisodeRemaining.collectAsState()

  val supportsPip = remember(context) {
    context.packageManager.hasSystemFeature(PackageManager.FEATURE_PICTURE_IN_PICTURE)
  }

  val navBarPadding = WindowInsets.navigationBars.asPaddingValues()
  val systemGesturesPadding = WindowInsets.systemGestures.asPaddingValues()
  val statusBarPadding = WindowInsets.statusBars.asPaddingValues()

  val bottomSafeInset = maxOf(
    if (showSystemNavigationBar) navBarPadding.calculateBottomPadding() else systemGesturesPadding.calculateBottomPadding(),
    navBarPadding.calculateBottomPadding(),
    16.dp,
  ) + tabletBottomOffset

  val topSafeInset = if (showSystemStatusBar) {
    statusBarPadding.calculateTopPadding() + 10.dp
  } else {
    16.dp
  }

  val startSafeInset = maxOf(navBarPadding.calculateLeftPadding(LayoutDirection.Ltr), if (isPortrait) 16.dp else 24.dp)
  val endSafeInset = maxOf(navBarPadding.calculateRightPadding(LayoutDirection.Ltr), if (isPortrait) 16.dp else 24.dp)

  // Always maintain high legibility over dark video frames, harmonized with the active M3 scheme.
  val colorScheme = MaterialTheme.colorScheme
  val isSchemeDark = colorScheme.surface.luminance() < 0.5f
  val useGlass = LocalGlass.current && showUiBackground
  val uiBgStyle = LocalPlayerUiBackgroundStyle.current

  val dockBaseColor = when {
    !showUiBackground -> Color.Transparent
    amoledMode -> Color(0xD90A0B0F)
    isSchemeDark -> colorScheme.surfaceContainerHigh.copy(alpha = 0.88f)
    else -> Color(0xD916181F)
  }
  val chipSurfaceFill = when {
    !showUiBackground -> Color.Transparent
    amoledMode -> Color(0xC20D0F14)
    isSchemeDark -> colorScheme.surfaceContainerHigh.copy(alpha = 0.78f)
    else -> Color(0xB8181B22)
  }
  val dockBorder = if (showUiBackground && !useGlass) {
    BorderStroke(1.dp, Color.White.copy(alpha = 0.13f))
  } else {
    null
  }
  val onDock = Color.White
  val onDockMuted = Color.White.copy(alpha = 0.72f)
  val primaryAccent = colorScheme.primary
  val onPrimaryAccent = colorScheme.onPrimary
  val activePillFill = Color.Transparent
  val subtleButtonFill = Color.Transparent

  val cleanTitle = remember(mediaTitle, tmdbEpisodeTitle, showEpisodeHeader) {
    if (mediaTitle.isNotBlank()) EpisodeTitleFormatter.resolve(mediaTitle, tmdbEpisodeTitle) else null
  }
  val hasPlaylist = viewModel.hasPlaylistSupport()
  val canOpenTitleSheet = hasPlaylist || chapters.isNotEmpty()
  val topCustomButtons = remember(customButtons) {
    customButtons.filter { it.position.equals("top", ignoreCase = true) }
  }
  val bottomCustomButtons = remember(customButtons) {
    customButtons.filterNot { it.position.equals("top", ignoreCase = true) }
  }

  val activeChapterTitle = remember(chapters, currentChapter) {
    currentChapter?.let { idx -> chapters.getOrNull(idx)?.name?.takeIf { it.isNotBlank() } }
  }

  Box(modifier = modifier.fillMaxSize()) {
    // -------------------------------------------------------------
    // TOP BAR: [ Back ]  Title / Episode  ...  [ Lock ] [ PiP ]
    // -------------------------------------------------------------
    AnimatedVisibility(
      visible = controlsShown && !areControlsLocked,
      enter = if (reduceMotion) {
        fadeIn(playerControlsEnterAnimationSpec())
      } else {
        slideInVertically(playerControlsEnterAnimationSpec()) { -it / 2 } + fadeIn(playerControlsEnterAnimationSpec())
      },
      exit = if (reduceMotion) {
        fadeOut(playerControlsExitAnimationSpec())
      } else {
        slideOutVertically(playerControlsExitAnimationSpec()) { -it / 2 } + fadeOut(playerControlsExitAnimationSpec())
      },
      modifier = Modifier
        .align(Alignment.TopCenter)
        .fillMaxWidth()
        .padding(top = topSafeInset, start = startSafeInset, end = endSafeInset),
    ) {
      Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.fillMaxWidth(),
      ) {
        Row(
          modifier = Modifier.fillMaxWidth(),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(12.dp),
        ) {
          LumenIconCircle(
            icon = Icons.AutoMirrored.Filled.ArrowBack,
            contentDescription = stringResource(R.string.back),
            fillColor = Color.Transparent,
            borderStroke = null,
            contentColor = onDock,
            glass = false,
            uiBgStyle = PlayerUiBackgroundStyle.NONE,
            onClick = {
              haptic.performHapticFeedback(HapticFeedbackType.LongPress)
              resetControlsTimestamp()
              onBackPress()
            },
          )

          // Borderless clean title block
          val showTwoLines = showEpisodeHeader && titleMode == PlayerTitleMode.TwoLine && cleanTitle?.subtitle != null
          val titleClickModifier = if (canOpenTitleSheet) {
            Modifier
              .clip(RoundedCornerShape(10.dp))
              .clickable {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                resetControlsTimestamp()
                if (hasPlaylist) onOpenSheet(Sheets.Playlist) else onOpenSheet(Sheets.Chapters)
              }
              .padding(horizontal = 4.dp, vertical = 2.dp)
          } else {
            Modifier
          }

          Box(modifier = Modifier.weight(1f)) {
            if (showTwoLines && cleanTitle != null) {
              Column(
                verticalArrangement = Arrangement.spacedBy(1.dp),
                modifier = titleClickModifier,
              ) {
                Text(
                  text = cleanTitle.subtitle.orEmpty(),
                  style = MaterialTheme.typography.labelMedium.copy(
                    color = onDockMuted,
                    fontWeight = FontWeight.Medium,
                    shadow = Shadow(color = Color.Black.copy(alpha = 0.55f), blurRadius = 4f),
                  ),
                  maxLines = 1,
                  overflow = TextOverflow.Ellipsis,
                )
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                ) {
                  PlayerTitleTextOrLogo(
                    title = cleanTitle.title,
                    logoUrl = titleLogoUrl,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                      color = onDock,
                      fontWeight = FontWeight.SemiBold,
                      shadow = Shadow(color = Color.Black.copy(alpha = 0.6f), blurRadius = 6f),
                    ),
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (canOpenTitleSheet) {
                    Icon(
                      imageVector = Icons.Filled.ChevronRight,
                      contentDescription = null,
                      tint = onDockMuted,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            } else {
              val singleLine = cleanTitle?.singleLine ?: mediaTitle
              if (singleLine.isNotBlank()) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(2.dp),
                  modifier = titleClickModifier,
                ) {
                  PlayerTitleTextOrLogo(
                    title = singleLine,
                    logoUrl = titleLogoUrl,
                    textStyle = MaterialTheme.typography.titleMedium.copy(
                      color = onDock,
                      fontWeight = FontWeight.SemiBold,
                      shadow = Shadow(color = Color.Black.copy(alpha = 0.6f), blurRadius = 6f),
                    ),
                    modifier = Modifier.weight(1f, fill = false),
                  )
                  if (canOpenTitleSheet) {
                    Icon(
                      imageVector = Icons.Filled.ChevronRight,
                      contentDescription = null,
                      tint = onDockMuted,
                      modifier = Modifier.size(18.dp),
                    )
                  }
                }
              }
            }
          }

          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
          ) {
            LumenIconCircle(
              icon = Icons.Filled.LockOpen,
              contentDescription = "Lock controls",
              fillColor = Color.Transparent,
              borderStroke = null,
              contentColor = onDock,
              glass = false,
              uiBgStyle = PlayerUiBackgroundStyle.NONE,
              onClick = {
                haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                viewModel.lockControls()
              },
            )
            if (supportsPip) {
              LumenIconCircle(
                icon = Icons.Filled.PictureInPictureAlt,
                contentDescription = "Picture in Picture",
                fillColor = Color.Transparent,
                borderStroke = null,
                contentColor = onDock,
                glass = false,
                uiBgStyle = PlayerUiBackgroundStyle.NONE,
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  resetControlsTimestamp()
                  activity.enterPipModeHidingOverlay()
                },
              )
            }
          }
        }

        if (topCustomButtons.isNotEmpty()) {
          CustomButtonsRow(
            buttons = topCustomButtons,
            onExecute = { cmd -> viewModel.executeCustomCommand(cmd) },
            resetControlsTimestamp = resetControlsTimestamp,
            surfaceColor = chipSurfaceFill,
            borderStroke = dockBorder,
            glass = useGlass,
          )
        }
      }
    }

    // -------------------------------------------------------------
    // BOTTOM FLOATING DOCK (Material 3 Expressive)
    // -------------------------------------------------------------
    AnimatedVisibility(
      visible = controlsShown && !areControlsLocked,
      enter = if (reduceMotion) {
        fadeIn(playerControlsEnterAnimationSpec())
      } else {
        slideInVertically(playerControlsEnterAnimationSpec()) { it / 2 } + fadeIn(playerControlsEnterAnimationSpec())
      },
      exit = if (reduceMotion) {
        fadeOut(playerControlsExitAnimationSpec())
      } else {
        slideOutVertically(playerControlsExitAnimationSpec()) { it / 2 } + fadeOut(playerControlsExitAnimationSpec())
      },
      modifier = Modifier
        .align(Alignment.BottomCenter)
        .fillMaxWidth()
        .padding(start = startSafeInset, end = endSafeInset, bottom = bottomSafeInset),
    ) {
      Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier
          .fillMaxWidth()
          .onSizeChanged { size ->
            val occupied = size.height + with(density) { bottomSafeInset.toPx() }
            onSeekbarOccupiedHeightChanged(occupied)
          },
      ) {
        // Subtle context row above the dock: current chapter pill / next episode chip / custom buttons
        val showContextRow = nextEpisodePrompt != null || activeChapterTitle != null || bottomCustomButtons.isNotEmpty()
        if (showContextRow) {
          Row(
            modifier = Modifier
              .widthIn(max = 780.dp)
              .fillMaxWidth()
              .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
          ) {
            if (activeChapterTitle != null && chapters.isNotEmpty()) {
              Surface(
                onClick = {
                  haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                  resetControlsTimestamp()
                  onOpenSheet(Sheets.Chapters)
                },
                shape = CircleShape,
                color = chipSurfaceFill,
                border = dockBorder,
                modifier = Modifier.weight(1f, fill = false),
              ) {
                Row(
                  verticalAlignment = Alignment.CenterVertically,
                  horizontalArrangement = Arrangement.spacedBy(4.dp),
                  modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                ) {
                  Text(
                    text = activeChapterTitle,
                    style = MaterialTheme.typography.labelMedium.copy(
                      color = onDock,
                      fontWeight = FontWeight.Medium,
                    ),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                  )
                  Icon(
                    imageVector = Icons.Filled.ChevronRight,
                    contentDescription = null,
                    tint = onDockMuted,
                    modifier = Modifier.size(14.dp),
                  )
                }
              }
            } else {
              Spacer(modifier = Modifier.size(1.dp))
            }

            if (nextEpisodePrompt != null) {
              IntroSkipChip(
                label = stringResource(R.string.player_next_episode),
                detail = stringResource(R.string.player_smart_skip_seconds, nextEpisodeRemaining),
                icon = Icons.Filled.SkipNext,
                reduceMotion = reduceMotion,
                onDismiss = viewModel::dismissNextEpisodePrompt,
                onClick = viewModel::triggerNextEpisode,
              )
            }
          }

          if (bottomCustomButtons.isNotEmpty()) {
            CustomButtonsRow(
              buttons = bottomCustomButtons,
              onExecute = { cmd -> viewModel.executeCustomCommand(cmd) },
              resetControlsTimestamp = resetControlsTimestamp,
              surfaceColor = chipSurfaceFill,
              borderStroke = dockBorder,
              glass = useGlass,
              modifier = Modifier.widthIn(max = 780.dp),
            )
          }
        }

        val dockShape = RoundedCornerShape(28.dp)
        PlayerControlBackdropSurface(
          shape = dockShape,
          surfaceColor = dockBaseColor,
          borderStroke = dockBorder,
          style = if (useGlass || !showUiBackground) PlayerUiBackgroundStyle.NONE else uiBgStyle,
          modifier = Modifier
            .widthIn(max = 780.dp)
            .fillMaxWidth()
            .then(
              if (useGlass) {
                Modifier.playerGlass(dockShape, enabled = true, tint = dockBaseColor)
              } else {
                Modifier
              },
            ),
        ) {
          Column(
            modifier = Modifier
              .fillMaxWidth()
              .padding(
                horizontal = if (isCompactWidth) 16.dp else 20.dp,
                vertical = if (isCompactWidth) 12.dp else 12.dp,
              ),
            verticalArrangement = Arrangement.spacedBy(if (isCompactWidth) 8.dp else 6.dp),
          ) {
            // Timeline row isolated inside WithLivePosition so position ticks only recompose here.
            WithLivePosition(position) { currentPos ->
              LumenTimelineSection(
                position = currentPos,
                duration = duration,
                chapters = chapters,
                cacheRanges = cacheRanges,
                invertDuration = invertDuration,
                showEndTime = showEndTime,
                playbackSpeed = playbackSpeed,
                isPaused = paused,
                isCompact = isCompactWidth,
                accentColor = primaryAccent,
                onAccentColor = onPrimaryAccent,
                containerHighlight = colorScheme.primaryContainer,
                onContainerHighlight = colorScheme.onPrimaryContainer,
                textColor = onDock,
                mutedTextColor = onDockMuted,
                reduceMotion = reduceMotion,
                onToggleInvertDuration = {
                  haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                  resetControlsTimestamp()
                  onToggleInvertDuration()
                },
                onSeekStart = {
                  onSeekingChanged(true)
                  resetControlsTimestamp()
                },
                onSeekChange = { targetSec ->
                  resetControlsTimestamp()
                  viewModel.seekTo(targetSec, isScrubbing = true)
                },
                onSeekFinish = { targetSec, resumePlayback ->
                  onSeekingChanged(false)
                  resetControlsTimestamp()
                  if (resumePlayback) {
                    viewModel.seekToAndResume(targetSec, exact = false)
                  } else {
                    viewModel.seekTo(targetSec, isScrubbing = false, exact = false)
                  }
                },
                onTransientPause = {
                  if (!paused) viewModel.pause(transientPause = true)
                },
              )
            }

            if (isCompactWidth) {
              // Portrait / Narrow: Centered expressive transport cluster, divider, evenly spaced tools.
              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                LumenTransportCluster(
                  paused = paused,
                  subtleFill = subtleButtonFill,
                  accentColor = primaryAccent,
                  onAccentColor = onPrimaryAccent,
                  iconTint = onDock,
                  isTv = isTv,
                  reduceMotion = reduceMotion,
                  playPauseFocusRequester = playPauseFocusRequester,
                  onSeekBack = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    resetControlsTimestamp()
                    viewModel.seekBy(-10)
                  },
                  onPlayPause = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    resetControlsTimestamp()
                    viewModel.handleMediaPlay()
                  },
                  onSeekForward = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    resetControlsTimestamp()
                    viewModel.seekBy(10)
                  },
                )
              }

              HorizontalDivider(
                color = Color.White.copy(alpha = 0.10f),
                thickness = 1.dp,
                modifier = Modifier.padding(vertical = 2.dp),
              )

              Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
              ) {
                LumenDockActionButton(
                  icon = Icons.Filled.Subtitles,
                  contentDescription = "Subtitles",
                  onClick = {
                    resetControlsTimestamp()
                    onOpenSheet(Sheets.SubtitleTracks)
                  },
                  onLongClick = {
                    resetControlsTimestamp()
                    onOpenPanel(Panels.SubtitleSettings)
                  },
                  tint = onDock,
                )
                LumenDockActionButton(
                  icon = Icons.Outlined.GraphicEq,
                  contentDescription = "Audio",
                  onClick = {
                    resetControlsTimestamp()
                    onOpenSheet(Sheets.AudioTracks)
                  },
                  tint = onDock,
                )
                LumenSpeedPill(
                  playbackSpeed = playbackSpeed,
                  isSpeedNonOne = isSpeedNonOne,
                  activeFill = activePillFill,
                  idleFill = subtleButtonFill,
                  activeTint = primaryAccent,
                  idleTint = onDock,
                  onClick = {
                    resetControlsTimestamp()
                    onOpenSheet(Sheets.PlaybackSpeed)
                  },
                  onLongClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    resetControlsTimestamp()
                    viewModel.setPlaybackSpeed(1f)
                  },
                )
                LumenAspectButton(
                  aspect = aspect,
                  tint = if (aspect != VideoAspect.Fit) primaryAccent else onDock,
                  onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    resetControlsTimestamp()
                    viewModel.changeVideoAspect(nextVideoAspect(aspect))
                  },
                  onLongClick = {
                    resetControlsTimestamp()
                    onOpenSheet(Sheets.AspectRatios)
                  },
                )
                LumenDockActionButton(
                  icon = Icons.Outlined.MoreVert,
                  contentDescription = "More",
                  onClick = {
                    resetControlsTimestamp()
                    onOpenSheet(Sheets.More)
                  },
                  tint = onDock,
                )
              }
            } else {
              // Landscape / Tablet / TV: Balanced 3-zone expressive toolbar.
              Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
              ) {
                Row(
                  modifier = Modifier.weight(1f),
                  horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.Start),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  LumenDockActionButton(
                    icon = Icons.Filled.Subtitles,
                    contentDescription = "Subtitles",
                    onClick = {
                      resetControlsTimestamp()
                      onOpenSheet(Sheets.SubtitleTracks)
                    },
                    onLongClick = {
                      resetControlsTimestamp()
                      onOpenPanel(Panels.SubtitleSettings)
                    },
                    tint = onDock,
                  )
                  LumenDockActionButton(
                    icon = Icons.Outlined.GraphicEq,
                    contentDescription = "Audio",
                    onClick = {
                      resetControlsTimestamp()
                      onOpenSheet(Sheets.AudioTracks)
                    },
                    tint = onDock,
                  )
                  Spacer(modifier = Modifier.width(2.dp))
                  LumenSpeedPill(
                    playbackSpeed = playbackSpeed,
                    isSpeedNonOne = isSpeedNonOne,
                    activeFill = activePillFill,
                    idleFill = subtleButtonFill,
                    activeTint = primaryAccent,
                    idleTint = onDock,
                    onClick = {
                      resetControlsTimestamp()
                      onOpenSheet(Sheets.PlaybackSpeed)
                    },
                    onLongClick = {
                      haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                      resetControlsTimestamp()
                      viewModel.setPlaybackSpeed(1f)
                    },
                  )
                }

                LumenTransportCluster(
                  paused = paused,
                  subtleFill = subtleButtonFill,
                  accentColor = primaryAccent,
                  onAccentColor = onPrimaryAccent,
                  iconTint = onDock,
                  isTv = isTv,
                  reduceMotion = reduceMotion,
                  playPauseFocusRequester = playPauseFocusRequester,
                  onSeekBack = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    resetControlsTimestamp()
                    viewModel.seekBy(-10)
                  },
                  onPlayPause = {
                    haptic.performHapticFeedback(HapticFeedbackType.LongPress)
                    resetControlsTimestamp()
                    viewModel.handleMediaPlay()
                  },
                  onSeekForward = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    resetControlsTimestamp()
                    viewModel.seekBy(10)
                  },
                )

                Row(
                  modifier = Modifier.weight(1f),
                  horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.End),
                  verticalAlignment = Alignment.CenterVertically,
                ) {
                  LumenAspectButton(
                    aspect = aspect,
                    tint = if (aspect != VideoAspect.Fit) primaryAccent else onDock,
                    onClick = {
                      haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                      resetControlsTimestamp()
                      viewModel.changeVideoAspect(nextVideoAspect(aspect))
                    },
                    onLongClick = {
                      resetControlsTimestamp()
                      onOpenSheet(Sheets.AspectRatios)
                    },
                  )
                  LumenDockActionButton(
                    icon = Icons.Outlined.MoreVert,
                    contentDescription = "More",
                    onClick = {
                      resetControlsTimestamp()
                      onOpenSheet(Sheets.More)
                    },
                    tint = onDock,
                  )
                }
              }
            }
          }
        }
      }
    }

    // Next episode floating chip when controls are hidden
    AnimatedVisibility(
      visible = !controlsShown && !areControlsLocked && nextEpisodePrompt != null,
      enter = if (reduceMotion) fadeIn() else slideInVertically { it / 2 } + fadeIn(),
      exit = if (reduceMotion) fadeOut() else slideOutVertically { it / 2 } + fadeOut(),
      modifier = Modifier
        .align(Alignment.BottomEnd)
        .padding(end = endSafeInset, bottom = bottomSafeInset),
    ) {
      if (nextEpisodePrompt != null) {
        IntroSkipChip(
          label = stringResource(R.string.player_next_episode),
          detail = stringResource(R.string.player_smart_skip_seconds, nextEpisodeRemaining),
          icon = Icons.Filled.SkipNext,
          reduceMotion = reduceMotion,
          onDismiss = viewModel::dismissNextEpisodePrompt,
          onClick = viewModel::triggerNextEpisode,
        )
      }
    }
  }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LumenTimelineSection(
  position: Float,
  duration: Float,
  chapters: ImmutableList<Segment>,
  cacheRanges: ImmutableList<SeekCacheResolver.SeekableRange>,
  invertDuration: Boolean,
  showEndTime: Boolean,
  playbackSpeed: Float,
  isPaused: Boolean,
  isCompact: Boolean,
  accentColor: Color,
  onAccentColor: Color,
  containerHighlight: Color,
  onContainerHighlight: Color,
  textColor: Color,
  mutedTextColor: Color,
  reduceMotion: Boolean,
  onToggleInvertDuration: () -> Unit,
  onSeekStart: () -> Unit,
  onSeekChange: (Int) -> Unit,
  onSeekFinish: (Int, Boolean) -> Unit,
  onTransientPause: () -> Unit,
) {
  val context = LocalContext.current
  val density = LocalDensity.current
  val safeDuration = duration.coerceAtLeast(1f)
  var isDragging by remember { mutableStateOf(false) }
  var dragPosition by remember { mutableFloatStateOf(position) }
  var dragStartValue by remember { mutableFloatStateOf(position) }
  var hasPausedForDrag by remember { mutableStateOf(false) }
  var lastEmittedSecond by remember { mutableIntStateOf(-1) }
  var wasPausedAtDragStart by remember { mutableStateOf(isPaused) }
  var sliderWidthPx by remember { mutableIntStateOf(0) }

  // Lightweight post-seek settle hold so stale position polls don't snap the
  // thumb backward for a few frames after releasing a drag or tapping.
  var settling by remember { mutableStateOf(false) }
  var settleTarget by remember { mutableFloatStateOf(Float.NaN) }
  var settleUntilMs by remember { mutableLongStateOf(0L) }

  val latestDuration by rememberUpdatedState(duration)
  val latestPosition by rememberUpdatedState(position)
  val latestIsPaused by rememberUpdatedState(isPaused)
  val latestOnSeekStart by rememberUpdatedState(onSeekStart)
  val latestOnSeekChange by rememberUpdatedState(onSeekChange)
  val latestOnSeekFinish by rememberUpdatedState(onSeekFinish)
  val latestOnTransientPause by rememberUpdatedState(onTransientPause)

  val displayPos = when {
    isDragging -> dragPosition
    settling && !settleTarget.isNaN() -> settleTarget
    else -> position
  }.coerceIn(0f, safeDuration)
  val remaining = (duration - displayPos).coerceAtLeast(0f)

  val elapsedText = remember(displayPos.toInt()) {
    Utils.prettyTime(displayPos.toInt(), false)
  }
  val trailingText = remember(duration.toInt(), remaining.toInt(), invertDuration, showEndTime, playbackSpeed) {
    when {
      showEndTime && duration > 0f -> formatPlaybackEndTime(context, remaining, playbackSpeed)
      invertDuration -> Utils.prettyTime(-remaining.toInt(), true)
      else -> Utils.prettyTime(duration.toInt(), false)
    }
  }

  val activeChapterDuringDrag = remember(isDragging, displayPos, chapters) {
    if (!isDragging || chapters.isEmpty()) {
      null
    } else {
      chapters.lastOrNull { it.start <= displayPos }?.name?.takeIf { it.isNotBlank() }
    }
  }

  val sliderInteraction = remember { MutableInteractionSource() }
  val isSliderFocused by sliderInteraction.collectIsFocusedAsState()
  val sliderState = remember(safeDuration) {
    SliderState(displayPos, 0, 0f..safeDuration)
  }

  fun finishDrag() {
    if (!isDragging) return
    val finalPos = dragPosition
    val finalSec = finalPos.roundToInt()
    val shouldResume = hasPausedForDrag && !wasPausedAtDragStart
    isDragging = false
    hasPausedForDrag = false
    lastEmittedSecond = -1
    settling = true
    settleTarget = finalPos
    settleUntilMs = android.os.SystemClock.uptimeMillis() + 650L
    sliderState.value = finalPos.coerceIn(0f, safeDuration)
    latestOnSeekFinish(finalSec, shouldResume)
  }

  // Safety net: if Material 3 Slider cancels/ends a drag without invoking
  // onValueChangeFinished, still complete the seek and resume playback.
  var prevSliderDragging by remember { mutableStateOf(false) }
  LaunchedEffect(sliderState.isDragging) {
    if (prevSliderDragging && !sliderState.isDragging && isDragging) {
      finishDrag()
    }
    prevSliderDragging = sliderState.isDragging
  }

  LaunchedEffect(position, isDragging, settling, settleTarget, settleUntilMs, safeDuration) {
    if (isDragging) return@LaunchedEffect
    if (settling && !settleTarget.isNaN()) {
      val now = android.os.SystemClock.uptimeMillis()
      val arrived = kotlin.math.abs(position - settleTarget) <= 1.5f
      if (arrived || now >= settleUntilMs) {
        settling = false
        settleTarget = Float.NaN
        sliderState.value = position.coerceIn(0f, safeDuration)
      } else {
        sliderState.value = settleTarget.coerceIn(0f, safeDuration)
        kotlinx.coroutines.delay(settleUntilMs - now)
        settling = false
        settleTarget = Float.NaN
        sliderState.value = latestPosition.coerceIn(0f, safeDuration)
      }
    } else {
      sliderState.value = position.coerceIn(0f, safeDuration)
    }
  }

  val sliderContent: @Composable (Modifier) -> Unit = { sliderModifier ->
    BoxWithConstraints(
      modifier = sliderModifier
        .systemGestureExclusion()
        .onSizeChanged { sliderWidthPx = it.width },
    ) {
      val fraction = sliderState.coercedValueAsFraction.coerceIn(0f, 1f)

      // Floating M3 scrub preview pill directly above the thumb while dragging
      AnimatedVisibility(
        visible = isDragging,
        enter = fadeIn() + scaleIn(initialScale = 0.85f),
        exit = fadeOut() + scaleOut(targetScale = 0.85f),
        modifier = Modifier
          .align(Alignment.TopStart)
          .offset {
            val pillHalfWidth = with(density) { 48.dp.roundToPx() }
            val rawX = (sliderWidthPx * fraction).roundToInt() - pillHalfWidth
            val maxX = (sliderWidthPx - pillHalfWidth * 2).coerceAtLeast(0)
            IntOffset(x = rawX.coerceIn(0, maxX), y = -with(density) { 42.dp.roundToPx() })
          },
      ) {
        Surface(
          shape = CircleShape,
          color = containerHighlight,
          contentColor = onContainerHighlight,
          shadowElevation = 6.dp,
        ) {
          Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
          ) {
            Text(
              text = elapsedText,
              style = MaterialTheme.typography.labelMedium.copy(
                fontWeight = FontWeight.Bold,
                fontFeatureSettings = "tnum",
              ),
              maxLines = 1,
            )
            if (activeChapterDuringDrag != null) {
              Text(
                text = "· $activeChapterDuringDrag",
                style = MaterialTheme.typography.labelSmall,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.widthIn(max = 120.dp),
              )
            }
          }
        }
      }

      Slider(
        state = sliderState,
        onValueChange = { nextValue ->
          val clamped = nextValue.coerceIn(0f, safeDuration)
          if (!isDragging) {
            isDragging = true
            settling = false
            settleTarget = Float.NaN
            dragStartValue = clamped
            hasPausedForDrag = false
            wasPausedAtDragStart = latestIsPaused
            lastEmittedSecond = -1
            latestOnSeekStart()
          }
          // Only pause transiently once the finger actually scrubs away from the
          // tap point so a plain seekbar tap doesn't trigger a redundant pause/resume.
          if (!hasPausedForDrag && kotlin.math.abs(clamped - dragStartValue) >= 0.5f) {
            hasPausedForDrag = true
            latestOnTransientPause()
          }
          dragPosition = clamped
          sliderState.value = clamped
          val roundedSec = clamped.roundToInt()
          if (hasPausedForDrag && roundedSec != lastEmittedSecond) {
            lastEmittedSecond = roundedSec
            latestOnSeekChange(roundedSec)
          }
        },
        onValueChangeFinished = { finishDrag() },
        enabled = duration > 0f,
        interactionSource = sliderInteraction,
        modifier = Modifier
          .fillMaxWidth()
          .height(30.dp)
          .then(
            if (isSliderFocused) {
              Modifier.border(BorderStroke(2.dp, accentColor.copy(alpha = 0.9f)), RoundedCornerShape(10.dp))
            } else {
              Modifier
            },
          )
          .onKeyEvent { keyEvent ->
            if (keyEvent.type == KeyEventType.KeyDown && latestDuration > 0f) {
              val step = 10f
              val base = if (settling && !settleTarget.isNaN()) settleTarget else latestPosition
              when (keyEvent.key) {
                Key.DirectionLeft -> {
                  val target = (base - step).coerceAtLeast(0f)
                  settling = true
                  settleTarget = target
                  settleUntilMs = android.os.SystemClock.uptimeMillis() + 650L
                  sliderState.value = target
                  latestOnSeekFinish(target.roundToInt(), !latestIsPaused)
                  true
                }
                Key.DirectionRight -> {
                  val target = (base + step).coerceAtMost(latestDuration)
                  settling = true
                  settleTarget = target
                  settleUntilMs = android.os.SystemClock.uptimeMillis() + 650L
                  sliderState.value = target
                  latestOnSeekFinish(target.roundToInt(), !latestIsPaused)
                  true
                }
                else -> false
              }
            } else {
              false
            }
          },
        thumb = {
          val thumbSize by animateDpAsState(
            targetValue = when {
              isDragging -> 18.dp
              isSliderFocused -> 14.dp
              else -> 12.dp
            },
            animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "lumen_thumb_size",
          )
          Box(
            modifier = Modifier
              .size(thumbSize)
              .background(color = accentColor, shape = CircleShape)
              .then(
                if (isDragging || isSliderFocused) {
                  Modifier.border(BorderStroke(2.dp, onAccentColor.copy(alpha = 0.55f)), CircleShape)
                } else {
                  Modifier
                },
              ),
          )
        },
        track = { state ->
          val activeFrac = state.coercedValueAsFraction.coerceIn(0f, 1f)
          val trackHeightDp by animateDpAsState(
            targetValue = if (isDragging || isSliderFocused) 6.dp else 4.5.dp,
            animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
            label = "lumen_track_height",
          )
          Canvas(
            modifier = Modifier
              .fillMaxWidth()
              .height(trackHeightDp),
          ) {
            val h = size.height
            val w = size.width
            val r = h / 2f
            val cy = h / 2f
            val trackEndX = (w - r).coerceAtLeast(r)

            // Inactive background track with true semicircular round caps
            drawLine(
              color = Color.White.copy(alpha = 0.22f),
              start = Offset(r, cy),
              end = Offset(trackEndX, cy),
              strokeWidth = h,
              cap = StrokeCap.Round,
            )

            // Buffered / cached ranges with round caps
            if (duration > 0f && cacheRanges.isNotEmpty()) {
              cacheRanges.forEach { range ->
                val startX = ((range.start / duration).coerceIn(0f, 1f) * w).coerceIn(r, trackEndX)
                val endX = ((range.end / duration).coerceIn(0f, 1f) * w).coerceIn(r, trackEndX)
                if (endX > startX) {
                  drawLine(
                    color = Color.White.copy(alpha = 0.34f),
                    start = Offset(startX, cy),
                    end = Offset(endX, cy),
                    strokeWidth = h,
                    cap = StrokeCap.Round,
                  )
                }
              }
            }

            // Active played track with round caps so the end is never flat
            if (activeFrac > 0f) {
              val activeEndX = (r + (trackEndX - r) * activeFrac).coerceIn(r, trackEndX)
              drawLine(
                brush = Brush.horizontalGradient(
                  colors = listOf(accentColor.copy(alpha = 0.85f), accentColor),
                  startX = 0f,
                  endX = activeEndX + r,
                ),
                start = Offset(r, cy),
                end = Offset(activeEndX, cy),
                strokeWidth = h,
                cap = StrokeCap.Round,
              )
            }

            // Subtle rounded chapter dots
            if (duration > 0f && chapters.size > 1) {
              val dotRadius = (h * 0.28f).coerceAtLeast(1.2.dp.toPx())
              chapters.forEach { chapter ->
                val frac = (chapter.start / duration).coerceIn(0f, 1f)
                if (frac in 0.02f..0.98f) {
                  val x = r + (trackEndX - r) * frac
                  drawCircle(
                    color = Color.Black.copy(alpha = 0.55f),
                    radius = dotRadius,
                    center = Offset(x, cy),
                  )
                }
              }
            }
          }
        },
      )
    }
  }

  val timerStyle = MaterialTheme.typography.labelMedium.copy(
    fontFeatureSettings = "tnum",
    fontWeight = FontWeight.Medium,
    fontSize = 12.sp,
  )

  if (isCompact) {
    Column(
      verticalArrangement = Arrangement.spacedBy(2.dp),
      modifier = Modifier.fillMaxWidth(),
    ) {
      sliderContent(Modifier.fillMaxWidth())
      Row(
        modifier = Modifier
          .fillMaxWidth()
          .padding(horizontal = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically,
      ) {
        Text(
          text = elapsedText,
          style = timerStyle,
          color = textColor,
          maxLines = 1,
        )
        Text(
          text = trailingText,
          style = timerStyle,
          color = mutedTextColor,
          maxLines = 1,
          modifier = Modifier
            .clip(RoundedCornerShape(6.dp))
            .clickable(onClick = onToggleInvertDuration)
            .padding(horizontal = 4.dp, vertical = 2.dp),
        )
      }
    }
  } else {
    Row(
      modifier = Modifier.fillMaxWidth(),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp),
    ) {
      Text(
        text = elapsedText,
        style = timerStyle,
        color = textColor,
        maxLines = 1,
      )
      sliderContent(Modifier.weight(1f))
      Text(
        text = trailingText,
        style = timerStyle,
        color = mutedTextColor,
        maxLines = 1,
        modifier = Modifier
          .clip(RoundedCornerShape(6.dp))
          .clickable(onClick = onToggleInvertDuration)
          .padding(horizontal = 4.dp, vertical = 2.dp),
      )
    }
  }
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun LumenTransportCluster(
  paused: Boolean,
  subtleFill: Color,
  accentColor: Color,
  onAccentColor: Color,
  iconTint: Color,
  isTv: Boolean,
  reduceMotion: Boolean,
  playPauseFocusRequester: FocusRequester,
  onSeekBack: () -> Unit,
  onPlayPause: () -> Unit,
  onSeekForward: () -> Unit,
) {
  Row(
    horizontalArrangement = Arrangement.spacedBy(12.dp),
    verticalAlignment = Alignment.CenterVertically,
  ) {
    // Replay 10s
    val backInteraction = remember { MutableInteractionSource() }
    Surface(
      onClick = onSeekBack,
      shape = CircleShape,
      color = subtleFill,
      interactionSource = backInteraction,
      modifier = Modifier
        .size(44.dp)
        .tvFocusHighlight(CircleShape, backInteraction, scale = 1.08f, borderColor = accentColor),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Outlined.Replay10,
          contentDescription = "Rewind 10 seconds",
          tint = iconTint,
          modifier = Modifier.size(22.dp),
        )
      }
    }

    // Morphing Material 3 Expressive Play/Pause button: pill/circle when paused <-> rounded squircle when playing
    val playInteraction = remember { MutableInteractionSource() }
    val isPressed by playInteraction.collectIsPressedAsState()
    val isFocused by playInteraction.collectIsFocusedAsState()
    val cornerRadius by animateDpAsState(
      targetValue = if (paused) 26.dp else 16.dp,
      animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.defaultSpatialSpec(),
      label = "lumen_play_corner",
    )
    val pressScale by animateFloatAsState(
      targetValue = when {
        isPressed -> 0.92f
        isFocused -> if (isTv) 1.08f else 1.04f
        else -> 1f
      },
      animationSpec = if (reduceMotion) snap() else MaterialTheme.motionScheme.fastSpatialSpec(),
      label = "lumen_play_scale",
    )
    val playShape = RoundedCornerShape(cornerRadius)

    Surface(
      onClick = onPlayPause,
      shape = playShape,
      color = accentColor,
      contentColor = onAccentColor,
      interactionSource = playInteraction,
      modifier = Modifier
        .focusRequester(playPauseFocusRequester)
        .size(width = 62.dp, height = 48.dp)
        .graphicsLayer {
          scaleX = pressScale
          scaleY = pressScale
        }
        .then(
          if (isFocused) {
            Modifier.border(BorderStroke(2.5.dp, Color.White.copy(alpha = 0.92f)), playShape)
          } else {
            Modifier
          },
        ),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Crossfade(
          targetState = paused,
          label = "lumen_play_pause_icon",
        ) { isPaused ->
          Icon(
            imageVector = if (isPaused) Icons.Filled.PlayArrow else Icons.Filled.Pause,
            contentDescription = if (isPaused) "Play" else "Pause",
            tint = onAccentColor,
            modifier = Modifier.size(28.dp),
          )
        }
      }
    }

    // Forward 10s
    val fwdInteraction = remember { MutableInteractionSource() }
    Surface(
      onClick = onSeekForward,
      shape = CircleShape,
      color = subtleFill,
      interactionSource = fwdInteraction,
      modifier = Modifier
        .size(44.dp)
        .tvFocusHighlight(CircleShape, fwdInteraction, scale = 1.08f, borderColor = accentColor),
    ) {
      Box(contentAlignment = Alignment.Center) {
        Icon(
          imageVector = Icons.Outlined.Forward10,
          contentDescription = "Forward 10 seconds",
          tint = iconTint,
          modifier = Modifier.size(22.dp),
        )
      }
    }
  }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LumenDockActionButton(
  icon: ImageVector,
  contentDescription: String,
  tint: Color,
  onClick: () -> Unit,
  onLongClick: (() -> Unit)? = null,
) {
  val interactionSource = remember { MutableInteractionSource() }
  IconTooltipBox(
    tooltipText = contentDescription,
    enabled = onLongClick == null,
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier
        .size(40.dp)
        .tvFocusHighlight(CircleShape, interactionSource, scale = 1.12f)
        .clip(CircleShape)
        .combinedClickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = Color.White),
          onClick = onClick,
          onLongClick = onLongClick,
        ),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = tint,
        modifier = Modifier.size(21.dp),
      )
    }
  }
}

@Composable
private fun LumenAspectButton(
  aspect: VideoAspect,
  tint: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val icon = when (aspect) {
    VideoAspect.Fit -> Icons.Filled.AspectRatio
    VideoAspect.Stretch -> Icons.Filled.ZoomOutMap
    VideoAspect.Crop -> Icons.Filled.FitScreen
    VideoAspect.DynamicCrop -> ImageVector.vectorResource(R.drawable.ic_dynamic_crop_24)
  }
  LumenDockActionButton(
    icon = icon,
    contentDescription = stringResource(aspect.titleRes),
    tint = tint,
    onClick = onClick,
    onLongClick = onLongClick,
  )
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LumenSpeedPill(
  playbackSpeed: Float,
  isSpeedNonOne: Boolean,
  activeFill: Color,
  idleFill: Color,
  activeTint: Color,
  idleTint: Color,
  onClick: () -> Unit,
  onLongClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  val label = remember(playbackSpeed) {
    val rounded = ((playbackSpeed * 100f).roundToInt() / 100f)
    when {
      abs(rounded - rounded.roundToInt()) < 0.01f -> "${rounded.roundToInt()}.0×"
      abs(rounded * 10f - (rounded * 10f).roundToInt()) < 0.01f -> String.format(Locale.US, "%.1f×", rounded)
      else -> String.format(Locale.US, "%.2f×", rounded)
    }
  }
  Surface(
    shape = CircleShape,
    color = if (isSpeedNonOne) activeFill else idleFill,
    border = null,
    modifier = Modifier
      .height(32.dp)
      .tvFocusHighlight(CircleShape, interactionSource, scale = 1.08f)
      .clip(CircleShape)
      .combinedClickable(
        interactionSource = interactionSource,
        indication = ripple(bounded = true, color = Color.White),
        onClick = onClick,
        onLongClick = onLongClick,
      ),
  ) {
    Box(
      contentAlignment = Alignment.Center,
      modifier = Modifier.padding(horizontal = 10.dp),
    ) {
      Text(
        text = label,
        style = MaterialTheme.typography.labelMedium.copy(
          fontWeight = if (isSpeedNonOne) FontWeight.Bold else FontWeight.Medium,
          fontFeatureSettings = "tnum",
          color = if (isSpeedNonOne) activeTint else idleTint,
        ),
        maxLines = 1,
      )
    }
  }
}

@Composable
private fun LumenIconCircle(
  icon: ImageVector,
  contentDescription: String,
  fillColor: Color,
  borderStroke: BorderStroke?,
  contentColor: Color,
  glass: Boolean,
  uiBgStyle: PlayerUiBackgroundStyle,
  onClick: () -> Unit,
) {
  val interactionSource = remember { MutableInteractionSource() }
  IconTooltipBox(tooltipText = contentDescription) {
    PlayerControlBackdropSurface(
      shape = CircleShape,
      surfaceColor = fillColor,
      borderStroke = borderStroke,
      style = if (glass) PlayerUiBackgroundStyle.NONE else uiBgStyle,
      modifier = Modifier
        .size(42.dp)
        .tvFocusHighlight(CircleShape, interactionSource, scale = 1.1f)
        .then(
          if (glass) {
            Modifier.playerGlass(CircleShape, enabled = true, tint = fillColor)
          } else {
            Modifier
          },
        )
        .clip(CircleShape)
        .clickable(
          interactionSource = interactionSource,
          indication = ripple(bounded = true, color = Color.White),
          onClick = onClick,
        ),
    ) {
      Icon(
        imageVector = icon,
        contentDescription = contentDescription,
        tint = contentColor,
        modifier = Modifier.size(20.dp),
      )
    }
  }
}

private fun nextVideoAspect(current: VideoAspect): VideoAspect = when (current) {
  VideoAspect.Fit -> VideoAspect.Stretch
  VideoAspect.Stretch -> VideoAspect.Crop
  VideoAspect.Crop -> VideoAspect.DynamicCrop
  VideoAspect.DynamicCrop -> VideoAspect.Fit
}
