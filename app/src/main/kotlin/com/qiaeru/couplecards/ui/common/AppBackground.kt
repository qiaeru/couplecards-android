package com.qiaeru.couplecards.ui.common

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.unit.dp
import com.qiaeru.couplecards.ui.card.cssLinearGradient
import com.qiaeru.couplecards.ui.card.cssRadialGradient
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import com.qiaeru.couplecards.ui.theme.accent2
import com.qiaeru.couplecards.ui.theme.appColors
import com.qiaeru.couplecards.ui.theme.violet

private val CssEaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/**
 * The page background of the web app: a dark violet base with two corner
 * glows, and over it a pink and a violet haze; both layers drift slowly in
 * opposite directions so the screen feels alive without drawing the eye.
 */
@Composable
fun AppBackground(modifier: Modifier = Modifier) {
  val reduced = rememberReducedMotion()
  val loop = rememberInfiniteTransition(label = "background")
  val shimmer = loop.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(42_000, easing = CssEaseInOut), RepeatMode.Reverse),
    label = "shimmer"
  )
  val drift = loop.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(34_000, easing = CssEaseInOut), RepeatMode.Reverse),
    label = "drift"
  )
  val colors = appColors
  val backgroundTop = colors.backgroundTop
  val backgroundBottom = colors.backgroundBottom
  val surfaceVariant = colors.backgroundGlow
  Canvas(modifier.fillMaxSize()) {
    drawRect(backgroundTop)
    // Both layers overflow the screen by 10 % on each side, like `inset: -10%`.
    val layer = Size(size.width * 1.2f, size.height * 1.2f)
    val origin = Offset(-size.width * 0.1f, -size.height * 0.1f)

    val s = if (reduced) 0.5f else shimmer.value
    translate(origin.x + layer.width * (0.03f - 0.06f * s), origin.y + layer.height * (0.02f - 0.04f * s)) {
      drawRect(cssLinearGradient(160f, layer, 0f to backgroundTop, 1f to backgroundBottom), size = layer)
      drawRect(cssRadialGradient(Offset(0.05f, 0.05f), layer, surfaceVariant, 0.45f), size = layer)
      drawRect(cssRadialGradient(Offset(0.95f, 0.95f), layer, backgroundBottom, 0.45f), size = layer)
    }

    val d = if (reduced) 0.5f else drift.value
    val dx = (-55f + 110f * d).dp.toPx()
    val dy = (-35f + 70f * d).dp.toPx()
    val grow = 1f + 0.08f * d
    translate(origin.x + dx, origin.y + dy) {
      scale(grow, grow, Offset(layer.width / 2, layer.height / 2)) {
        drawRect(cssRadialGradient(Offset(0.25f, 0.3f), layer, accent2.copy(alpha = 0.13f), 0.45f), size = layer)
        drawRect(cssRadialGradient(Offset(0.75f, 0.7f), layer, violet.copy(alpha = 0.11f), 0.45f), size = layer)
      }
    }
  }
}
