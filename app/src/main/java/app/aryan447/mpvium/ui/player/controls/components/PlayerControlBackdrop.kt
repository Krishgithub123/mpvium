package app.aryan447.mpvium.ui.player.controls.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.blur.BlurRadiusSpec
import androidx.compose.ui.unit.dp
import app.aryan447.mpvium.preferences.PlayerUiBackgroundStyle
import app.aryan447.mpvium.ui.player.controls.LocalPlayerUiBackgroundStyle

/**
 * Cool frosted base tint matching the YouTube-style borderless Light pill bar.
 * Combined with the user-selected opacity (0–100%) so white icons remain crisp
 * over both bright slides and dark video scenes.
 */
val PlayerUiLightBackdropBase = Color(0xFF6B7C93)

fun playerLightBackdropColor(opacityPercent: Int): Color =
  PlayerUiLightBackdropBase.copy(alpha = opacityPercent.coerceIn(0, 100) / 100f)

/**
 * Shared backdrop container for player control pills, circles, and buttons.
 *
 * - [PlayerUiBackgroundStyle.SOLID]: Standard frosted-glass surface with optional border.
 * - [PlayerUiBackgroundStyle.PROGRESSIVE_BLUR]: Compose 1.13 progressive radial blur
 *   ([BlurRadiusSpec.radialGradient]) applied only to the backdrop layer so foreground
 *   icons and text stay sharp.
 * - [PlayerUiBackgroundStyle.LIGHT]: Borderless translucent cool-light pill background
 *   with user-configurable opacity (0%–100%).
 * - [PlayerUiBackgroundStyle.NONE]: Completely transparent with no border or backdrop.
 */
@Composable
fun PlayerControlBackdropSurface(
  shape: Shape,
  surfaceColor: Color,
  borderStroke: BorderStroke?,
  modifier: Modifier = Modifier,
  style: PlayerUiBackgroundStyle = LocalPlayerUiBackgroundStyle.current,
  contentAlignment: Alignment = Alignment.Center,
  content: @Composable BoxScope.() -> Unit,
) {
  when (style) {
    PlayerUiBackgroundStyle.SOLID -> {
      Surface(
        modifier = modifier,
        shape = shape,
        color = surfaceColor,
        border = borderStroke,
      ) {
        Box(contentAlignment = contentAlignment, content = content)
      }
    }

    PlayerUiBackgroundStyle.PROGRESSIVE_BLUR -> {
      Box(
        modifier = modifier,
        contentAlignment = contentAlignment,
      ) {
        Box(
          modifier = Modifier
            .matchParentSize()
            .blur(
              blurRadiusSpec = BlurRadiusSpec.radialGradient(
                startRadius = 0.dp,
                endRadius = 18.dp,
              ),
              edgeTreatment = BlurredEdgeTreatment.Unbounded,
            )
            .background(color = surfaceColor, shape = shape),
        )
        content()
      }
    }

    PlayerUiBackgroundStyle.LIGHT -> {
      Box(
        modifier = modifier.background(color = surfaceColor, shape = shape),
        contentAlignment = contentAlignment,
        content = content,
      )
    }

    PlayerUiBackgroundStyle.NONE -> {
      Box(
        modifier = modifier,
        contentAlignment = contentAlignment,
        content = content,
      )
    }
  }
}
