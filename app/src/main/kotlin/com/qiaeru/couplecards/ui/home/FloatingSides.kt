package com.qiaeru.couplecards.ui.home

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.unit.dp
import com.qiaeru.couplecards.ui.card.EmojiImage
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import kotlin.math.abs
import kotlin.math.hypot
import kotlin.math.max
import kotlin.math.min
import kotlin.random.Random

// The SLUGS of the web's floating-bg.js.
private val Slugs = listOf(
  "red-heart", "growing-heart", "sparkling-heart", "two-hearts", "heart-arrow",
  "heart-ribbon", "kiss-mark", "couple-with-heart", "love-letter",
  "bottle-with-popping-cork", "cocktail-glass", "popcorn", "shortcake", "guitar",
  "musical-notes", "soccer-ball", "hiking-boot", "crystal-ball", "game-die"
)

private const val PER_SIDE = 3

private class FloatingIcon(
  val slug: String,
  val right: Boolean,
  val x: Float,
  val y: Float,
  val size: Float,
  val opacity: Float,
  val durationMs: Int,
  val phase: Float,
  val drift: Float,
  val rotate: Float
)

/**
 * Faint emoji drifting in the strips beside the piles, the phone layout of
 * the web's side background: three per side, no blur, at half size.
 */
@Composable
internal fun FloatingSides() {
  val reduced = rememberReducedMotion()
  BoxWithConstraints(Modifier.fillMaxSize().clearAndSetSemantics {}) {
    val bandWidth = max(60f, maxWidth.value / 2 - 105f)
    val height = maxHeight.value
    val icons = remember(bandWidth, height) { placeIcons(bandWidth, height) }
    val clock = rememberInfiniteTransition(label = "floating")
    // One slow clock in seconds; each icon runs its own period on it.
    val seconds by clock.animateFloat(
      initialValue = 0f,
      targetValue = 3_600f,
      animationSpec = infiniteRepeatable(tween(3_600_000, easing = LinearEasing)),
      label = "seconds"
    )
    for (icon in icons) {
      val left = if (icon.right) maxWidth.value - bandWidth + icon.x * bandWidth else icon.x * bandWidth
      Box(
        Modifier
          .offset((left - icon.size / 2).dp, (icon.y * height - icon.size / 2).dp)
          .size(icon.size.dp)
          .graphicsLayer {
            // float-y and float-fade: up and sideways, then back, over the period.
            val t = if (reduced) 0f else ((seconds * 1000f / icon.durationMs) + icon.phase) % 1f
            val k = EaseInOut.transform(if (t < 0.5f) t * 2 else (1 - t) * 2)
            translationX = (icon.drift * 0.5f * k).dp.toPx()
            translationY = (-28f * k).dp.toPx()
            rotationZ = icon.rotate * k
            alpha = 0.75f * (icon.opacity + 0.18f * k)
          }
      ) {
        EmojiImage(icon.slug, Modifier.size(icon.size.dp))
      }
    }
  }
}

private val EaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

/**
 * Best-candidate sampling, as on the web: each icon is, out of a few random
 * candidates, the one farthest from those already placed, so the icons
 * spread out without lining up in rows.
 */
private fun placeIcons(bandWidth: Float, height: Float): List<FloatingIcon> {
  val random = Random(7)
  val slugs = Slugs.shuffled(random)
  data class Spot(val right: Boolean, val x: Float, val y: Float)
  val spots = ArrayList<Spot>()
  for (i in 0 until PER_SIDE * 2) {
    var best: Spot? = null
    var bestGap = -1f
    repeat(24) {
      val candidate = Spot(i % 2 == 1, 0.25f + random.nextFloat() * 0.5f, 0.08f + random.nextFloat() * 0.8f)
      val gap = if (spots.isEmpty()) {
        random.nextFloat()
      } else {
        spots.minOf { p ->
          val dy = abs(candidate.y - p.y) * height
          if (p.right != candidate.right) dy + 120f else hypot((candidate.x - p.x) * bandWidth, dy)
        }
      }
      if (gap > bestGap) {
        best = candidate
        bestGap = gap
      }
    }
    spots += best!!
  }
  return spots.mapIndexed { i, spot ->
    val depth = random.nextFloat()
    val duration = 14f + depth * 20f
    FloatingIcon(
      slug = slugs[i % slugs.size],
      right = spot.right,
      x = spot.x,
      y = spot.y,
      size = min(60f, (120f - depth * 70f) * 0.5f),
      opacity = 0.24f - depth * 0.16f,
      durationMs = (duration * 1000).toInt(),
      phase = random.nextFloat(),
      drift = random.nextFloat() * 40f - 20f,
      rotate = random.nextFloat() * 30f - 15f
    )
  }
}
