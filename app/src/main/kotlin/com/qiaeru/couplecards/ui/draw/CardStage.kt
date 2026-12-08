package com.qiaeru.couplecards.ui.draw

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.AnimationVector1D
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.Easing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import com.qiaeru.couplecards.ui.common.HeightClass
import com.qiaeru.couplecards.ui.common.heightClass
import com.qiaeru.couplecards.ui.common.isShortLandscape
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.computedStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.withFrameMillis
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.input.pointer.util.VelocityTracker
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.ResolvedText
import com.qiaeru.couplecards.ui.card.CARD_ASPECT
import com.qiaeru.couplecards.ui.card.CardBack
import com.qiaeru.couplecards.ui.card.CardFront
import com.qiaeru.couplecards.ui.feedback.isLowEndDevice
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.accent2
import com.qiaeru.couplecards.ui.theme.appColors
import com.qiaeru.couplecards.ui.theme.pileGlow
import com.qiaeru.couplecards.ui.theme.violet
import kotlinx.coroutines.Job
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.abs
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sign

// Timings and curves of the web reveal (`config.js`, `cards.css`).
private const val ENTER_MS = 700
private const val CHARGE_MS = 1_900
private const val CLIMAX_MS = 500
private const val FLIP_MS = 700
private const val REVEAL_DELAY_MS = 900L
private const val REDUCED_DELAY_MS = 150L

private val EaseSpring = CubicBezierEasing(0.16f, 1f, 0.3f, 1f)
private val EaseInOut = CubicBezierEasing(0.4f, 0f, 0.3f, 1f)
private val EaseFlip = CubicBezierEasing(0.7f, 0f, 0.25f, 1f)
private val EaseIn = CubicBezierEasing(0.5f, 0f, 0.75f, 0f)
private val CssEase = CubicBezierEasing(0.25f, 0.1f, 0.25f, 1f)
private val CssEaseIn = CubicBezierEasing(0.42f, 0f, 1f, 1f)
private val CssEaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)

private const val TILT_MAX = 14f
private const val ORIENTATION_CLAMP = 22f
private const val DRAG_THRESHOLD = 8f
private const val SWIPE_MIN = 90f
private const val SWIPE_FULL = 120f
private const val SWIPE_MAX_MS = 700L
private const val SWIPE_RATIO = 1.5f
private const val FLICK_VELOCITY = 450f
private const val EXIT_MS = 350

private val HomeHalo = Color(0x8CFF7896)
private val OutdoorHalo = Color(0x8C82A0FF)

/**
 * The draw stage: the card with its full reveal (enter, charge with gold
 * dust, inhale, flip with a light streak, landing with shockwaves and
 * embers, text cascade), then floating over its shadow with ambient dust,
 * tilting under the finger or with the phone, and swiped left to ban or
 * right to return when [swipeEnabled].
 *
 * [animateReveal] false shows the card already turned over (a preview, or
 * a draw restored after a rotation).
 */
@Composable
internal fun CardStage(
  card: Card,
  label: String,
  text: ResolvedText,
  animateReveal: Boolean,
  swipeEnabled: Boolean,
  modifier: Modifier = Modifier,
  onRevealStart: () -> Unit = {},
  onRevealed: () -> Unit = {},
  onSwipeThreshold: () -> Unit = {},
  onSwipeCommit: () -> Unit = {},
  onSwipe: (direction: Int) -> Unit = {}
) {
  val reduced = rememberReducedMotion()
  val density = LocalDensity.current
  val scope = rememberCoroutineScope()
  val particles = remember { ParticleField(if (isLowEndDevice) 0.5f else 1f) }
  particles.dust = appColors.cards.dust
  val groundShade = appColors.cards.shade(0.55f)
  val currentOnRevealed by rememberUpdatedState(onRevealed)
  val currentOnRevealStart by rememberUpdatedState(onRevealStart)
  val currentOnSwipe by rememberUpdatedState(onSwipe)
  val currentOnThreshold by rememberUpdatedState(onSwipeThreshold)
  val currentOnSwipeCommit by rememberUpdatedState(onSwipeCommit)

  val alpha = remember { Animatable(0f) }
  val scale = remember { Animatable(0.5f) }
  val lift = remember { Animatable(0f) }
  val turn = remember { Animatable(0f) }
  val edge = remember { Animatable(0f) }
  val glow = remember { Animatable(0f) }
  val streak = remember { Animatable(-1f) }
  val float = remember { Animatable(0f) }
  val ground = remember { Animatable(0f) }
  var textShown by remember { mutableStateOf(false) }
  var cascade by remember { mutableStateOf(false) }
  var settled by remember { mutableStateOf(false) }
  var revealed by remember { mutableStateOf(false) }

  // Tilt and swipe, written by the gesture and the gyroscope.
  var tx by remember { mutableFloatStateOf(0f) }
  var tz by remember { mutableFloatStateOf(0f) }
  var rx by remember { mutableFloatStateOf(0f) }
  var ry by remember { mutableFloatStateOf(0f) }
  var banLabel by remember { mutableFloatStateOf(0f) }
  var returnLabel by remember { mutableFloatStateOf(0f) }
  var exitAlpha by remember { mutableFloatStateOf(1f) }
  var holoOn by remember { mutableStateOf(false) }
  var dragging by remember { mutableStateOf(false) }
  var returnJob by remember { mutableStateOf<Job?>(null) }
  val holoAlpha by animateFloatAsState(if (holoOn) 1f else 0f, tween(300), label = "holo")
  // Read in composition to swap the back for the face: only the crossing of
  // the edge must recompose the stage, not every frame of the flip.
  val showFace by remember { computedStateOf { turn.value > 90f } }

  LaunchedEffect(Unit) {
    while (isActive) withFrameMillis { particles.tick(it) }
  }

  LaunchedEffect(card.id) {
    particles.clear()
    revealed = false
    settled = false
    textShown = false
    cascade = false
    tx = 0f; tz = 0f; rx = 0f; ry = 0f
    banLabel = 0f; returnLabel = 0f; exitAlpha = 1f
    holoOn = false
    streak.snapTo(-1f)
    edge.snapTo(0f)
    ground.snapTo(0f)
    float.snapTo(0f)

    if (!animateReveal) {
      alpha.snapTo(1f); scale.snapTo(1f); lift.snapTo(0f); turn.snapTo(180f); glow.snapTo(0f)
      textShown = true
      settled = true
      revealed = true
      if (!reduced) {
        launch { ground.animateTo(1f, tween(600)) }
        if (swipeEnabled) particles.startAmbient(particles.now)
      }
      currentOnRevealed()
      return@LaunchedEffect
    }

    alpha.snapTo(0f); scale.snapTo(if (reduced) 1f else 0.82f); lift.snapTo(if (reduced) 0f else 46f)
    turn.snapTo(0f); glow.snapTo(0f)
    currentOnRevealStart()
    delay(30)
    if (reduced) {
      alpha.animateTo(1f, tween(300, easing = CssEase))
      turn.animateTo(180f, tween(400, easing = CssEase))
    } else {
      coroutineScope {
        launch { alpha.animateTo(1f, tween(ENTER_MS, easing = EaseSpring)) }
        launch { scale.animateTo(1f, tween(ENTER_MS, easing = EaseSpring)) }
        launch { lift.animateTo(0f, tween(ENTER_MS, easing = EaseSpring)) }
      }
      // Charge: the card levitates while the gold dust swirls into it.
      particles.startDust(particles.now)
      launch { glow.animateTo(1f, tween(400, easing = CssEase)) }
      launch { edge.animateTo(1f, tween(1_600, easing = CssEaseIn)) }
      coroutineScope {
        launch { scale.keys(CHARGE_MS, EaseInOut, 0.55f to 1.03f, 1f to 1.06f) }
        launch { lift.keys(CHARGE_MS, EaseInOut, 0.55f to -14f, 1f to -18f) }
      }
      // Inhale: one sharp contraction before the release.
      particles.stopDust(particles.now)
      coroutineScope {
        launch { scale.keys(CLIMAX_MS, EaseInOut, 0.55f to 0.965f, 1f to 1.09f) }
        launch { lift.keys(CLIMAX_MS, EaseInOut, 0.55f to -14f, 1f to -20f) }
      }
      coroutineScope {
        launch {
          streak.snapTo(0f)
          streak.animateTo(1f, tween(650, easing = EaseInOut))
        }
        launch { turn.keys(FLIP_MS, EaseFlip, 0.5f to 92f, 1f to 180f) }
        launch { scale.keys(FLIP_MS, EaseFlip, 0.5f to 1.12f, 1f to 1f) }
        launch { lift.keys(FLIP_MS, EaseFlip, 0.5f to -30f, 1f to 0f) }
      }
    }

    settled = true
    launch { glow.animateTo(0f, tween(400, easing = CssEase)) }
    if (!reduced) {
      particles.landing(particles.now, pileGlow(card.pile))
      cascade = true
      launch { ground.animateTo(1f, tween(600)) }
    }
    textShown = true
    delay(if (reduced) REDUCED_DELAY_MS else REVEAL_DELAY_MS)
    revealed = true
    if (!reduced && swipeEnabled) particles.startAmbient(particles.now)
    currentOnRevealed()
  }

  // The revealed card floats gently, its shadow breathing in sync. A held
  // card stays still, or it would bob against the swipe label beside it.
  LaunchedEffect(settled, reduced, dragging) {
    if (!settled || reduced) return@LaunchedEffect
    if (dragging) {
      float.animateTo(0f, tween(150))
      return@LaunchedEffect
    }
    delay(600)
    while (isActive) {
      float.animateTo(-7f, tween(2_250, easing = CssEaseInOut))
      float.animateTo(0f, tween(2_250, easing = CssEaseInOut))
    }
  }

  val loops = rememberInfiniteTransition(label = "stage")
  // Reduced motion draws the glows still: no loop, so no frame either.
  val breathe = if (reduced) null else loops.animateFloat(
    initialValue = 0.8f,
    targetValue = 1.05f,
    animationSpec = infiniteRepeatable(tween(800, easing = CssEaseInOut), RepeatMode.Reverse),
    label = "breathe"
  )
  val heartbeat = if (reduced) null else loops.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(1_600, easing = LinearEasing)),
    label = "heartbeat"
  )
  val groundBreath = if (reduced) null else loops.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(2_250, easing = CssEaseInOut), RepeatMode.Reverse),
    label = "ground"
  )

  fun smoothReturn() {
    returnJob?.cancel()
    val start = floatArrayOf(tx, tz, rx, ry, banLabel, returnLabel)
    returnJob = scope.launch {
      val progress = Animatable(0f)
      progress.animateTo(1f, tween(320, easing = CubicBezierEasing(0.33f, 1f, 0.68f, 1f))) {
        val k = 1f - value
        tx = start[0] * k; tz = start[1] * k; rx = start[2] * k; ry = start[3] * k
        banLabel = start[4] * k; returnLabel = start[5] * k
      }
    }
  }

  fun applyTilt(x: Float, y: Float) {
    if (reduced) return
    rx = x.coerceIn(-TILT_MAX, TILT_MAX)
    ry = y.coerceIn(-TILT_MAX, TILT_MAX)
    holoOn = true
  }

  GyroTilt(enabled = revealed && !reduced) { x, y ->
    if (dragging || returnJob?.isActive == true) return@GyroTilt
    if (abs(x) + abs(y) < 0.6f) {
      rx = 0f; ry = 0f
      holoOn = false
    } else {
      applyTilt(x, y)
    }
  }

  val tier = heightClass()
  val landscape = isShortLandscape()
  BoxWithConstraints(modifier = modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
    // The web's stage sizes, from tall phones down to a phone on its side.
    val (stageW, stageH) = when {
      landscape -> min(245f, maxHeight.value * 0.57f) to min(360f, maxHeight.value * 0.84f)
      tier == HeightClass.TINY -> min(260f, maxWidth.value * 0.72f) to min(360f, maxHeight.value * 0.6f)
      tier == HeightClass.SHORT -> min(300f, maxWidth.value * 0.8f) to min(420f, maxHeight.value * 0.64f)
      else -> min(340f, maxWidth.value * 0.82f) to min(500f, maxHeight.value * 0.72f)
    }
    val cardW = min(stageW, stageH * CARD_ASPECT)
    val cardH = cardW / CARD_ASPECT
    particles.cardHalf = Size(cardW / 2, cardH / 2)
    particles.screenHalfWidth = maxWidth.value / 2
    val glowDiameter = min(900f, max(maxWidth.value, maxHeight.value) * 0.9f)

    // Behind the card: the breathing glow, the dust and the ground shadow.
    Canvas(Modifier.fillMaxSize()) {
      val center = Offset(size.width / 2, size.height / 2)
      val g = glow.value
      if (g > 0f) {
        val r = glowDiameter.dp.toPx() / 2 * (breathe?.value ?: 1f)
        val reach = r * 1.4142f
        drawCircle(
          Brush.radialGradient(
            0f to accent2.copy(alpha = 0.32f),
            0.22f to violet.copy(alpha = 0.20f),
            0.42f to violet.copy(alpha = 0.08f),
            0.62f to Color.Transparent,
            center = center,
            radius = reach
          ),
          radius = reach,
          center = center,
          alpha = if (reduced) g * 0.4f else g
        )
      }
      particles.drawBehind(this)
      val gr = ground.value
      if (gr > 0f) {
        val breath = groundBreath?.value ?: 0f
        val w = cardW.dp.toPx() * 0.68f * (1f - 0.14f * breath)
        val h = 22.dp.toPx()
        val cy = center.y + cardH.dp.toPx() / 2 + cardH.dp.toPx() * 0.06f - h / 2
        scale(scaleX = w / h, scaleY = 1f, pivot = Offset(center.x, cy)) {
          drawCircle(
            Brush.radialGradient(
              0f to groundShade,
              0.7f to Color.Transparent,
              center = Offset(center.x, cy),
              radius = h / 2
            ),
            radius = h / 2,
            center = Offset(center.x, cy),
            alpha = gr * (1f - 0.3f * breath)
          )
        }
      }
    }

    // The tilt layer carries the swipe; the flip layer inside it the reveal.
    Box(
      modifier = Modifier
        .size(cardW.dp, cardH.dp)
        .graphicsLayer {
          translationX = tx.dp.toPx()
          rotationZ = tz
          rotationX = rx
          rotationY = ry
          this.alpha = exitAlpha
          cameraDistance = 22f * this.density
        }
        .pointerInput(swipeEnabled) {
          awaitEachGesture {
            val down = awaitFirstDown(requireUnconsumed = false)
            if (!revealed) return@awaitEachGesture
            val start = down.position
            val startTime = down.uptimeMillis
            val tracker = VelocityTracker()
            tracker.addPosition(down.uptimeMillis, down.position)
            var mode = 0 // 0 idle, 1 swipe, 2 tilt
            var past = false
            var last = down.position
            var lastTime = down.uptimeMillis
            while (true) {
              val event = awaitPointerEvent()
              val change = event.changes.firstOrNull { it.id == down.id } ?: break
              last = change.position
              lastTime = change.uptimeMillis
              if (!change.pressed) break
              val dx = (change.position.x - start.x) / density.density
              val dy = (change.position.y - start.y) / density.density
              if (mode == 0) {
                if (abs(dx) < DRAG_THRESHOLD && abs(dy) < DRAG_THRESHOLD) continue
                // A drag takes over from an in-flight return; a plain tap leaves
                // it running, or the card would stay frozen off-center.
                returnJob?.cancel()
                mode = if (swipeEnabled) 1 else 2
                dragging = true
              }
              change.consume()
              if (mode == 1) {
                tracker.addPosition(change.uptimeMillis, change.position)
                tx = dx
                tz = dx * 0.08f
                rx = 0f; ry = 0f
                val isPast = abs(dx) >= SWIPE_MIN
                if (isPast != past) {
                  past = isPast
                  if (isPast) currentOnThreshold()
                }
                val intensity = min(abs(dx) / SWIPE_FULL, 1f)
                returnLabel = if (dx > 0) intensity else 0f
                banLabel = if (dx < 0) intensity else 0f
              } else {
                val px = (change.position.x / size.width).coerceIn(0f, 1f)
                val py = (change.position.y / size.height).coerceIn(0f, 1f)
                applyTilt(-((py - 0.5f) / 0.5f) * TILT_MAX, ((px - 0.5f) / 0.5f) * TILT_MAX)
              }
            }
            dragging = false
            if (mode == 1) {
              val dx = (last.x - start.x) / density.density
              val dy = (last.y - start.y) / density.density
              val velocity = tracker.calculateVelocity().x / density.density
              val flick = abs(velocity) > FLICK_VELOCITY && abs(dx) > 30 && abs(dx) > abs(dy)
              val distance = abs(dx) > SWIPE_MIN && abs(dx) > abs(dy) * SWIPE_RATIO &&
                lastTime - startTime < SWIPE_MAX_MS
              if (flick || distance) {
                val direction = if (flick) sign(velocity).toInt() else sign(dx).toInt()
                revealed = false
                particles.stopAmbient()
                currentOnSwipeCommit()
                scope.launch {
                  val from = floatArrayOf(tx, tz)
                  val out = Animatable(0f)
                  out.animateTo(1f, tween(EXIT_MS, easing = EaseIn)) {
                    tx = from[0] + (direction * cardW * 1.3f - from[0]) * value
                    tz = from[1] + (direction * 18f - from[1]) * value
                    exitAlpha = 1f - value
                  }
                  currentOnSwipe(direction)
                }
              } else {
                smoothReturn()
              }
            } else if (mode == 2) {
              holoOn = false
              smoothReturn()
            }
          }
        }
    ) {
      Box(
        modifier = Modifier
          .fillMaxSize()
          .graphicsLayer {
            this.alpha = alpha.value
            scaleX = scale.value
            scaleY = scale.value
            translationY = (lift.value + float.value).dp.toPx()
            rotationY = turn.value
            cameraDistance = 22f * this.density
          }
          .drawBehind { drawHalo(card.pile, heartbeat?.value ?: 0f, reduced) }
      ) {
        if (!showFace) {
          CardBack(card.pile, Modifier.fillMaxSize(), edgeLight = { if (reduced) 0f else edge.value })
        } else {
          CardFront(
            card = card,
            label = label,
            text = text,
            modifier = Modifier
              .fillMaxSize()
              .graphicsLayer { rotationY = 180f },
            textShown = textShown,
            cascade = cascade,
            shine = settled,
            announce = revealed,
            holoPoint = { Offset(0.5f + (ry / TILT_MAX) * 0.4f, 0.5f - (rx / TILT_MAX) * 0.4f) },
            holoAlpha = { holoAlpha },
            streak = { streak.value }
          )
        }
      }
      SwipeLabel(
        text = stringResource(R.string.draw_swipe_ban),
        color = appColors.dangerBright,
        angle = 14f,
        alpha = { banLabel },
        modifier = Modifier.align(Alignment.TopEnd).padding(top = 22.dp, end = 20.dp)
      )
      SwipeLabel(
        text = stringResource(R.string.draw_swipe_return),
        color = appColors.successBright,
        angle = -14f,
        alpha = { returnLabel },
        modifier = Modifier.align(Alignment.TopStart).padding(top = 22.dp, start = 20.dp)
      )
    }

    // Over the card: the landing shockwaves and the falling embers.
    Canvas(Modifier.fillMaxSize()) {
      particles.drawAbove(this, Size(cardW.dp.toPx(), cardH.dp.toPx()))
    }
  }
}

private suspend fun Animatable<Float, AnimationVector1D>.keys(
  durationMillis: Int,
  easing: Easing,
  vararg points: Pair<Float, Float>
) {
  val from = value
  animateTo(
    points.last().second,
    keyframes {
      this.durationMillis = durationMillis
      from at 0 using easing
      for ((fraction, v) in points.dropLast(1)) v at (fraction * durationMillis).toInt() using easing
    }
  )
}

/**
 * The pile-tinted halo behind the card, beating twice then resting
 * (`halo-heartbeat`): an ellipse reaching 20 dp past the card on every side.
 */
private fun androidx.compose.ui.graphics.drawscope.DrawScope.drawHalo(pile: Pile, t: Float, reduced: Boolean) {
  val (opacity, scale) = if (reduced) {
    0.55f to 0.92f
  } else {
    heartbeatAt(t)
  }
  val color = if (pile == Pile.HOME) HomeHalo else OutdoorHalo
  val inset = 20.dp.toPx()
  val w = (size.width + 2 * inset) * scale
  val h = (size.height + 2 * inset) * scale
  val center = Offset(size.width / 2, size.height / 2)
  val reach = kotlin.math.hypot(w / 2, h / 2)
  drawOval(
    Brush.radialGradient(0f to color, 0.65f to Color.Transparent, center = center, radius = reach),
    topLeft = Offset((size.width - w) / 2, (size.height - h) / 2),
    size = Size(w, h),
    alpha = opacity
  )
}

private val HeartbeatKeys = floatArrayOf(0f, 0.08f, 0.18f, 0.28f, 0.38f, 1f)
private val HeartbeatOpacity = floatArrayOf(0.55f, 1f, 0.7f, 0.95f, 0.6f, 0.55f)
private val HeartbeatScale = floatArrayOf(0.92f, 1.18f, 1f, 1.14f, 0.96f, 0.92f)

private fun heartbeatAt(t: Float): Pair<Float, Float> {
  for (i in 0 until HeartbeatKeys.size - 1) {
    if (t <= HeartbeatKeys[i + 1]) {
      val local = (t - HeartbeatKeys[i]) / (HeartbeatKeys[i + 1] - HeartbeatKeys[i])
      val e = EaseInOut.transform(local.coerceIn(0f, 1f))
      return (HeartbeatOpacity[i] + (HeartbeatOpacity[i + 1] - HeartbeatOpacity[i]) * e) to
        (HeartbeatScale[i] + (HeartbeatScale[i + 1] - HeartbeatScale[i]) * e)
    }
  }
  return HeartbeatOpacity.last() to HeartbeatScale.last()
}

@Composable
private fun SwipeLabel(
  text: String,
  color: Color,
  angle: Float,
  alpha: () -> Float,
  modifier: Modifier
) {
  Text(
    text = text.uppercase(),
    modifier = modifier
      .graphicsLayer {
        this.alpha = alpha()
        rotationZ = angle
      }
      .border(3.dp, color, RoundedCornerShape(10.dp))
      .padding(horizontal = 14.dp, vertical = 6.dp),
    style = TextStyle(
      fontFamily = Inter,
      fontWeight = FontWeight.Black,
      fontSize = 18.sp,
      lineHeight = 1.1.em,
      letterSpacing = 0.06.em,
      color = color,
      textAlign = TextAlign.Center,
      shadow = Shadow(color.copy(alpha = 0.4f), Offset(0f, 2f), 10f)
    )
  )
}

/**
 * Tilts the card with the phone, like the web's `deviceorientation`: the
 * first reading is the rest position, and the angle away from it (clamped
 * to 22 degrees) maps to at most 14 degrees of tilt.
 */
@Composable
private fun GyroTilt(enabled: Boolean, onTilt: (rx: Float, ry: Float) -> Unit) {
  val context = LocalContext.current
  val currentOnTilt by rememberUpdatedState(onTilt)
  DisposableEffect(enabled, context) {
    if (!enabled) return@DisposableEffect onDispose {}
    val manager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    val sensor = manager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
      ?: manager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
    if (manager == null || sensor == null) return@DisposableEffect onDispose {}
    val matrix = FloatArray(9)
    val angles = FloatArray(3)
    var basePitch = Float.NaN
    var baseRoll = Float.NaN
    var smoothX = 0f
    var smoothY = 0f
    val listener = object : SensorEventListener {
      override fun onSensorChanged(event: SensorEvent) {
        SensorManager.getRotationMatrixFromVector(matrix, event.values)
        SensorManager.getOrientation(matrix, angles)
        val pitch = Math.toDegrees(angles[1].toDouble()).toFloat()
        val roll = Math.toDegrees(angles[2].toDouble()).toFloat()
        if (basePitch.isNaN()) {
          basePitch = pitch
          baseRoll = roll
          return
        }
        val dBeta = (basePitch - pitch).coerceIn(-ORIENTATION_CLAMP, ORIENTATION_CLAMP)
        val dGamma = (roll - baseRoll).coerceIn(-ORIENTATION_CLAMP, ORIENTATION_CLAMP)
        // A light low-pass filter: raw sensor readings jitter at rest.
        smoothX += (-(dBeta / ORIENTATION_CLAMP) * TILT_MAX - smoothX) * 0.25f
        smoothY += ((dGamma / ORIENTATION_CLAMP) * TILT_MAX - smoothY) * 0.25f
        currentOnTilt(smoothX, smoothY)
      }

      override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
    }
    manager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_GAME)
    onDispose { manager.unregisterListener(listener) }
  }
}
