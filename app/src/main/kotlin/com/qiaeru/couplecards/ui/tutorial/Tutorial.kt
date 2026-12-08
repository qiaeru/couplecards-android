package com.qiaeru.couplecards.ui.tutorial

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.VectorConverter
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateValueAsState
import androidx.compose.animation.core.snap
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathFillType
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.Layout
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.paneTitle
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Constraints
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.ui.common.PileTag
import com.qiaeru.couplecards.ui.common.RadiusLg
import com.qiaeru.couplecards.ui.common.ShadowLg
import com.qiaeru.couplecards.ui.common.SmallButton
import com.qiaeru.couplecards.ui.common.SmallButtonStyle
import com.qiaeru.couplecards.ui.common.TextColor
import com.qiaeru.couplecards.ui.common.TextMuted
import com.qiaeru.couplecards.ui.common.tileSurface
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import com.qiaeru.couplecards.ui.theme.FrauncesDisplay
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.gold
import com.qiaeru.couplecards.ui.theme.appColors
import com.qiaeru.couplecards.ui.theme.ink
import com.qiaeru.couplecards.ui.theme.primary
import kotlin.math.max

/** Where the parts of the screen the tour points at sit, in root coordinates. */
class TutorialTargets {
  internal val rects = mutableStateMapOf<String, Rect>()
}

val LocalTutorialTargets = staticCompositionLocalOf { TutorialTargets() }

internal const val TARGET_PILE_HOME = "pile_home"
internal const val TARGET_PILE_OUTDOOR = "pile_outdoor"
internal const val TARGET_NAV = "nav"

/** Marks this element as something the tour can point at. */
@Composable
internal fun Modifier.tutorialTarget(key: String): Modifier {
  val targets = LocalTutorialTargets.current
  return onGloballyPositioned { targets.rects[key] = it.boundsInRoot() }
}

@Composable
fun ProvideTutorialTargets(targets: TutorialTargets, content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalTutorialTargets provides targets, content = content)
}

private class Step(val target: (Map<String, Rect>) -> Rect?, val body: @Composable () -> Unit)

private val Body = TextStyle(
  fontFamily = Inter,
  fontSize = 16.sp,
  lineHeight = 1.5.em,
  lineBreak = LineBreak.Paragraph
)

private fun union(a: Rect?, b: Rect?): Rect? = when {
  a == null -> b
  b == null -> a
  else -> Rect(minOf(a.left, b.left), minOf(a.top, b.top), max(a.right, b.right), max(a.bottom, b.bottom))
}

/**
 * The guided tour that replaces the rules page: the screen dims, a gold ring
 * lights the part being explained (a pile, both piles, the navigation), and
 * a parchment bubble beside it says what it does. A tap anywhere goes on.
 */
@Composable
fun TutorialOverlay(onFinish: () -> Unit) {
  val targets = LocalTutorialTargets.current
  val reduced = rememberReducedMotion()
  val text = TextColor
  val steps = remember {
    listOf(
      Step({ null }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(
            stringResource(R.string.tutorial_welcome_title),
            style = TextStyle(fontFamily = FrauncesDisplay, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, color = text)
          )
          Text(stringResource(R.string.tutorial_welcome_text), style = Body.copy(color = text))
        }
      },
      Step({ it[TARGET_PILE_HOME] }) { PileLine(Pile.HOME, stringResource(R.string.rules_home_text), text) },
      Step({ it[TARGET_PILE_OUTDOOR] }) { PileLine(Pile.OUTDOOR, stringResource(R.string.rules_outdoor_text), text) },
      Step({ union(it[TARGET_PILE_HOME], it[TARGET_PILE_OUTDOOR]) }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(stringResource(R.string.rules_draw), style = Body.copy(color = text))
          Text(stringResource(R.string.rules_foil), style = Body.copy(color = text))
        }
      },
      Step({ null }) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
          Text(stringResource(R.string.rules_reveal), style = Body.copy(color = text))
          Bullet(stringResource(R.string.rules_return), text)
          Bullet(stringResource(R.string.rules_ban), text)
          Text(stringResource(R.string.rules_swipe), style = Body.copy(color = text))
        }
      },
      Step({ it[TARGET_NAV] }) { Text(stringResource(R.string.tutorial_nav), style = Body.copy(color = text)) }
    )
  }
  var index by rememberSaveable { mutableIntStateOf(0) }
  val last = index == steps.lastIndex
  fun next() {
    if (last) onFinish() else index++
  }
  BackHandler {
    if (index > 0) index-- else onFinish()
  }

  val hole = steps[index].target(targets.rects)
  val padding = with(androidx.compose.ui.platform.LocalDensity.current) { 10.dp.toPx() }
  val holeRect = hole?.inflate(padding)
  // Without a target the hole stays where it was and only the ring fades,
  // so the light does not fly across the screen for nothing.
  var lastHole by remember { mutableStateOf(Rect(Offset.Zero, Size.Zero)) }
  if (holeRect != null) lastHole = holeRect
  val animated by animateValueAsState(
    targetValue = lastHole,
    typeConverter = Rect.VectorConverter,
    animationSpec = if (reduced) snap() else tween(350),
    label = "hole"
  )
  val ringAlpha by animateFloatAsState(if (holeRect != null) 1f else 0f, tween(if (reduced) 0 else 250), label = "ring")
  val stepLabel = stringResource(R.string.tutorial_step, index + 1, steps.size)
  val skipLabel = stringResource(R.string.tutorial_skip)

  Box(
    Modifier
      .fillMaxSize()
      .semantics { paneTitle = stepLabel }
  ) {
    // The dimmed room with its lit hole. Tapping it moves on.
    Canvas(
      Modifier
        .fillMaxSize()
        .clickable(interactionSource = remember { MutableInteractionSource() }, indication = null) { next() }
        .clearAndSetSemantics {}
    ) {
      val radius = CornerRadius(26.dp.toPx())
      val path = Path().apply {
        fillType = PathFillType.EvenOdd
        addRect(Rect(Offset.Zero, size))
        if (ringAlpha > 0f) addRoundRect(RoundRect(animated, radius))
      }
      drawPath(path, ink.copy(alpha = 0.72f))
      if (ringAlpha > 0f) {
        val ring = Path().apply { addRoundRect(RoundRect(animated, radius)) }
        drawPath(ring, gold.copy(alpha = 0.3f * ringAlpha), style = Stroke(10.dp.toPx()))
        drawPath(ring, gold.copy(alpha = ringAlpha), style = Stroke(2.dp.toPx()))
      }
    }

    // The bubble goes on the side of the hole with the most room, or in the
    // middle of the screen when nothing is lit.
    Layout(
      content = {
        AnimatedContent(
          targetState = index,
          transitionSpec = {
            if (reduced) {
              fadeIn(snap()) togetherWith fadeOut(snap())
            } else {
              (fadeIn(tween(250)) + slideInVertically(tween(250)) { it / 12 }) togetherWith fadeOut(tween(120))
            }
          },
          label = "bubble"
        ) { step ->
          Bubble(
            stepCount = steps.size,
            index = step,
            stepLabel = stringResource(R.string.tutorial_step, step + 1, steps.size),
            skipLabel = skipLabel,
            last = step == steps.lastIndex,
            onSkip = onFinish,
            onNext = ::next,
            body = steps[step].body
          )
        }
      },
      modifier = Modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .padding(16.dp)
    ) { measurables, constraints ->
      val bubble = measurables.first().measure(
        Constraints(maxWidth = minOf(constraints.maxWidth, 380.dp.roundToPx()), maxHeight = constraints.maxHeight)
      )
      layout(constraints.maxWidth, constraints.maxHeight) {
        val x = (constraints.maxWidth - bubble.width) / 2
        // The layout starts below the system bars: hole coordinates are in
        // the root, so shift them into this box first.
        val origin = coordinates?.let { it.localToRoot(Offset.Zero) } ?: Offset.Zero
        val gap = 16.dp.roundToPx()
        val y = if (holeRect == null) {
          (constraints.maxHeight - bubble.height) / 2
        } else {
          val top = holeRect.top - origin.y
          val bottom = holeRect.bottom - origin.y
          val below = constraints.maxHeight - bottom
          if (below >= top) bottom.toInt() + gap else top.toInt() - gap - bubble.height
        }
        bubble.place(x, y.coerceIn(0, max(0, constraints.maxHeight - bubble.height)))
      }
    }
  }
}

@Composable
private fun Bubble(
  stepCount: Int,
  index: Int,
  stepLabel: String,
  skipLabel: String,
  last: Boolean,
  onSkip: () -> Unit,
  onNext: () -> Unit,
  body: @Composable () -> Unit
) {
  Column(
    modifier = Modifier
      .widthIn(max = 380.dp)
      .fillMaxWidth()
      // Opaque: when both piles are lit the bubble may overlap the ring.
      .tileSurface(RadiusLg, ShadowLg, appColors.surfaceSolid)
      .padding(horizontal = 20.dp, vertical = 18.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    Box(Modifier.semantics { liveRegion = LiveRegionMode.Polite }) { body() }
    Row(verticalAlignment = Alignment.CenterVertically) {
      val muted = TextMuted
      Row(
        modifier = Modifier
          .weight(1f)
          .semantics { contentDescription = stepLabel },
        horizontalArrangement = Arrangement.spacedBy(6.dp)
      ) {
        for (i in 0 until stepCount) {
          Box(
            Modifier
              .size(if (i == index) 8.dp else 6.dp)
              .align(Alignment.CenterVertically)
              .background(if (i == index) primary else muted.copy(alpha = 0.5f), CircleShape)
          )
        }
      }
      if (!last) {
        SmallButton(text = skipLabel, style = SmallButtonStyle.DEFAULT, onClick = onSkip)
        Box(Modifier.size(8.dp))
      }
      SmallButton(
        text = stringResource(if (last) R.string.tutorial_done else R.string.tutorial_next),
        style = SmallButtonStyle.PRIMARY,
        onClick = onNext
      )
    }
  }
}

@Composable
private fun PileLine(pile: Pile, text: String, color: Color) {
  Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.Top) {
    PileTag(pile, Modifier.padding(top = 2.dp))
    Text(text, modifier = Modifier.weight(1f), style = Body.copy(color = color))
  }
}

@Composable
private fun Bullet(text: String, color: Color) {
  Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
    Text("•", modifier = Modifier.clearAndSetSemantics {}, style = Body.copy(color = color, textAlign = TextAlign.Center))
    Text(text, modifier = Modifier.weight(1f), style = Body.copy(color = color))
  }
}
