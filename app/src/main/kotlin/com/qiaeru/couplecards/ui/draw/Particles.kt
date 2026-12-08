package com.qiaeru.couplecards.ui.draw

import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.roundToInt
import kotlin.math.sin
import kotlin.random.Random


private val EaseIn = CubicBezierEasing(0.5f, 0f, 0.75f, 0f)
private val EaseOut = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)

private val ShockwavePink = Color(0xFFFFB4D2).copy(alpha = 0.5f)

/**
 * The particles of the reveal, positioned in dp from the center of the card
 * stage, as on the web:
 * - motes: gold dust swirling into the card during the charge;
 * - shockwaves and embers: the landing, when the card has turned over;
 * - drifts: thin dust rising beside the revealed card.
 *
 * Every particle is a pure function of the time since it was born, so the
 * field only needs a frame clock; nothing moves when [clock] is not read.
 */
private val ShockwaveStrokes = listOf(18.dp to 0.12f, 8.dp to 0.25f, 2.dp to 1f)

internal class ParticleField(private val particleDensity: Float) {

  val clock = mutableLongStateOf(0L)

  /** The latest frame time, for the spawners; [clock] stops while nothing shows. */
  var now = 0L
    private set

  /** The dust colors of the current theme (`CardPalette.dust`). */
  var dust: List<Color> = emptyList()

  private val random = Random(System.nanoTime())
  private val motes = ArrayList<Mote>()
  private val embers = ArrayList<Ember>()
  private val drifts = ArrayList<Drift>()
  private val shockwaves = ArrayList<Shockwave>()

  private var dustSwirl = 1f
  private var dustUntil = Long.MIN_VALUE
  private var nextDustTick = 0L
  private var ambient = false
  private var nextAmbientTick = 0L

  /** Card half size and screen half width, in dp, for the drift bands. */
  var cardHalf = Size(150f, 220f)
  var screenHalfWidth = 200f

  fun clear() {
    motes.clear()
    embers.clear()
    drifts.clear()
    shockwaves.clear()
    dustUntil = Long.MIN_VALUE
    ambient = false
  }

  /** An opening burst, then a steady inflow until [stopDust]. */
  fun startDust(now: Long) {
    dustSwirl = if (random.nextBoolean()) 1f else -1f
    repeat((70 * particleDensity).roundToInt()) { motes += newMote(now) }
    dustUntil = Long.MAX_VALUE
    nextDustTick = now + 55
  }

  fun stopDust(now: Long) {
    dustUntil = now
  }

  fun landing(now: Long, glow: Color) {
    shockwaves += Shockwave(now, glow)
    shockwaves += Shockwave(now + 120, ShockwavePink)
    repeat((70 * particleDensity).roundToInt()) {
      val depth = random.nextFloat()
      embers += Ember(
        born = now + (random.nextFloat() * 500).toLong(),
        x0 = random.nextFloat() * 260 - 130,
        y0 = random.nextFloat() * 340 - 180,
        dx = random.nextFloat() * 180 - 90,
        dy = 100 + random.nextFloat() * 160,
        size = 5 - depth * 3,
        duration = 1800 + random.nextFloat() * 1600,
        color = dust.random(random)
      )
    }
  }

  fun startAmbient(now: Long) {
    ambient = true
    nextAmbientTick = now
  }

  fun stopAmbient() {
    ambient = false
  }

  /** Advances the spawners and drops finished particles; call once a frame. */
  fun tick(now: Long) {
    // Frames stop in the background: on return, start the spawners afresh
    // rather than replay minutes of particles that would expire at once.
    if (now - nextDustTick > 55) nextDustTick = now
    if (now - nextAmbientTick > 550) nextAmbientTick = now
    if (now < dustUntil) {
      val perTick = max(1, (2 * particleDensity).roundToInt())
      while (nextDustTick <= now) {
        repeat(perTick) { motes += newMote(nextDustTick) }
        nextDustTick += 55
      }
    }
    if (ambient) {
      val perTick = max(2, (3 * particleDensity).roundToInt())
      while (nextAmbientTick <= now) {
        repeat(perTick) { drifts += newDrift(nextAmbientTick) }
        nextAmbientTick += 550
      }
    }
    motes.removeAll { now > it.born + it.delay + it.duration }
    embers.removeAll { now > it.born + it.duration }
    drifts.removeAll { now > it.born + it.duration }
    shockwaves.removeAll { now > it.born + SHOCKWAVE_MS }
    this.now = now
    // Writing the clock redraws both canvases: an empty field skips it, or
    // the stage would repaint every frame for nothing.
    val alive = motes.isNotEmpty() || embers.isNotEmpty() || drifts.isNotEmpty() || shockwaves.isNotEmpty()
    if (alive) clock.longValue = now
  }

  private fun newMote(now: Long): Mote {
    val angle = random.nextFloat() * 2 * PI.toFloat()
    val dist = 220 + random.nextFloat() * 300
    // The midpoint is pushed sideways so the dust arcs in, all in one swirl.
    val midAngle = angle + dustSwirl * (0.5f + random.nextFloat() * 0.4f)
    val midDist = dist * (0.4f + random.nextFloat() * 0.15f)
    val depth = random.nextFloat()
    return Mote(
      born = now,
      x0 = cos(angle) * dist,
      y0 = sin(angle) * dist * 0.8f,
      xm = cos(midAngle) * midDist,
      ym = sin(midAngle) * midDist * 0.8f,
      size = 5.5f - depth * 3.5f,
      duration = 850 + random.nextFloat() * 650,
      delay = random.nextFloat() * 150,
      opacity = (0.55f + random.nextFloat() * 0.45f - depth * 0.25f).coerceIn(0f, 1f),
      color = dust.random(random)
    )
  }

  private fun newDrift(now: Long): Drift {
    val depth = random.nextFloat()
    val zone = random.nextFloat()
    val halfW = cardHalf.width
    val halfH = cardHalf.height
    val x0: Float
    val y0: Float
    if (zone < 0.8f) {
      // Beside the card, clamped to the screen so narrow phones still see it.
      val dir = if (zone < 0.4f) -1f else 1f
      x0 = dir * min(halfW + 10 + random.nextFloat() * 80, screenHalfWidth - 14)
      y0 = -halfH * 0.3f + random.nextFloat() * halfH * 1.3f
    } else {
      x0 = (random.nextFloat() * 2 - 1) * (halfW + 60)
      y0 = halfH + 10 + random.nextFloat() * 60
    }
    return Drift(
      born = now,
      x0 = x0,
      y0 = y0,
      dx = random.nextFloat() * 60 - 30,
      dy = -(80 + random.nextFloat() * 80),
      size = 3.5f - depth * 2,
      duration = 4000 + random.nextFloat() * 2500,
      opacity = 0.55f - depth * 0.3f,
      color = dust.random(random)
    )
  }

  /** Motes and drifts: drawn behind the card. */
  fun drawBehind(scope: DrawScope) = with(scope) {
    val now = clock.longValue
    val center = Offset(size.width / 2, size.height / 2)
    for (m in motes) {
      val t = (now - m.born - m.delay) / m.duration
      if (t <= 0f || t >= 1f) continue
      val (pos, scale) = if (t < 0.6f) {
        val e = EaseIn.transform(t / 0.6f)
        Offset(lerp(m.x0, m.xm, e), lerp(m.y0, m.ym, e)) to lerp(0.4f, 0.85f, e)
      } else {
        val e = EaseIn.transform((t - 0.6f) / 0.4f)
        Offset(lerp(m.xm, 0f, e), lerp(m.ym, 0f, e)) to lerp(0.85f, 1.05f, e)
      }
      val alpha = when {
        t < 0.2f -> m.opacity * EaseIn.transform(t / 0.2f)
        t < 0.6f -> m.opacity
        else -> m.opacity * (1f - EaseIn.transform((t - 0.6f) / 0.4f))
      }
      glowDot(center + pos * density, m.size * scale, m.color, alpha, glow = 8.dp)
    }
    for (d in drifts) {
      val t = (now - d.born) / d.duration
      if (t <= 0f || t >= 1f) continue
      val alpha = when {
        t < 0.15f -> d.opacity * t / 0.15f
        t < 0.85f -> d.opacity
        else -> d.opacity * (1f - (t - 0.85f) / 0.15f)
      }
      val pos = Offset(d.x0 + d.dx * t, d.y0 + d.dy * t)
      glowDot(center + pos * density, d.size * lerp(1f, 0.7f, t), d.color, alpha, glow = 6.dp)
    }
  }

  /** Shockwaves and embers: drawn over the card. */
  fun drawAbove(scope: DrawScope, cardSize: Size) = with(scope) {
    val now = clock.longValue
    val center = Offset(size.width / 2, size.height / 2)
    for (w in shockwaves) {
      val t = (now - w.born) / SHOCKWAVE_MS.toFloat()
      if (t <= 0f || t >= 1f) continue
      val e = EaseOut.transform(t)
      val scale = lerp(1f, 1.55f, e)
      val alpha = lerp(0.95f, 0f, e)
      val ringSize = Size((cardSize.width + 8.dp.toPx()) * scale, (cardSize.height + 8.dp.toPx()) * scale)
      val topLeft = center - Offset(ringSize.width / 2, ringSize.height / 2)
      val radius = CornerRadius(26.dp.toPx() * scale)
      // A wide faint stroke under the sharp one stands in for the CSS glow.
      for ((width, glowAlpha) in ShockwaveStrokes) {
        drawRoundRect(
          color = w.color,
          topLeft = topLeft,
          size = ringSize,
          cornerRadius = radius,
          alpha = alpha * glowAlpha * w.color.alpha,
          style = Stroke(width.toPx())
        )
      }
    }
    for (em in embers) {
      val t = (now - em.born) / em.duration
      if (t <= 0f || t >= 1f) continue
      val e = EaseOut.transform(t)
      val alpha = if (t < 0.12f) EaseOut.transform(t / 0.12f) else 1f - EaseOut.transform((t - 0.12f) / 0.88f)
      val pos = Offset(em.x0 + em.dx * e, em.y0 + em.dy * e)
      glowDot(center + pos * density, em.size * lerp(1f, 0.5f, e), em.color, alpha, glow = 10.dp)
    }
  }

  private fun DrawScope.glowDot(at: Offset, sizeDp: Float, color: Color, alpha: Float, glow: Dp) {
    if (alpha <= 0.01f) return
    val r = sizeDp * density / 2
    drawCircle(color, radius = r + glow.toPx() * 0.5f, center = at, alpha = alpha * 0.18f)
    drawCircle(color, radius = r + glow.toPx() * 0.2f, center = at, alpha = alpha * 0.3f)
    drawCircle(color, radius = r, center = at, alpha = alpha)
  }

  private class Mote(
    val born: Long,
    val x0: Float,
    val y0: Float,
    val xm: Float,
    val ym: Float,
    val size: Float,
    val duration: Float,
    val delay: Float,
    val opacity: Float,
    val color: Color
  )

  private class Ember(
    val born: Long,
    val x0: Float,
    val y0: Float,
    val dx: Float,
    val dy: Float,
    val size: Float,
    val duration: Float,
    val color: Color
  )

  private class Drift(
    val born: Long,
    val x0: Float,
    val y0: Float,
    val dx: Float,
    val dy: Float,
    val size: Float,
    val duration: Float,
    val opacity: Float,
    val color: Color
  )

  private class Shockwave(val born: Long, val color: Color)

  private companion object {
    const val SHOCKWAVE_MS = 900L
  }
}

private fun lerp(a: Float, b: Float, t: Float) = a + (b - a) * t
