package com.qiaeru.couplecards.ui.home

import com.qiaeru.couplecards.ui.tutorial.tutorialTarget
import com.qiaeru.couplecards.ui.tutorial.TARGET_PILE_OUTDOOR
import com.qiaeru.couplecards.ui.tutorial.TARGET_PILE_HOME
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.compositeOver
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.disabled
import androidx.compose.ui.semantics.onClick
import androidx.compose.ui.semantics.role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.draw.PileCount
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.card.EmojiImage
import com.qiaeru.couplecards.ui.common.windowSize
import com.qiaeru.couplecards.ui.card.cssLinearGradient
import com.qiaeru.couplecards.ui.card.cssRadialGradient
import com.qiaeru.couplecards.ui.card.grainBrush
import com.qiaeru.couplecards.ui.common.Logo
import com.qiaeru.couplecards.ui.feedback.Haptics
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.appColors
import com.qiaeru.couplecards.ui.theme.gold
import com.qiaeru.couplecards.ui.theme.goldPale
import com.qiaeru.couplecards.ui.theme.ink
import com.qiaeru.couplecards.ui.theme.pileGradient
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private val PileTapPattern = longArrayOf(20)
private const val LAUNCH_MS = 450
private const val LAUNCH_NAVIGATE_MS = 380L

// Longer than the NavDisplay crossfade (700 ms by default).
private const val SCREEN_TRANSITION_MS = 1_000L

private val EaseInOut = CubicBezierEasing(0.4f, 0f, 0.3f, 1f)
private val CssEaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
private val StackShape = RoundedCornerShape(26.dp)

private val Warning = Color(0xFFFFB050)
private val WarningText = Color(0xFFFFD089)
private val WarningPill = Warning.copy(alpha = 0.22f).compositeOver(ink)

@Composable
fun HomeScreen(
  viewModel: GameViewModel,
  onOpenDraw: (Pile) -> Unit,
  onOpenBannedCollection: () -> Unit,
  onEmptyPile: () -> Unit
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val scope = rememberCoroutineScope()
  var launching by remember { mutableStateOf<Pile?>(null) }

  Box(Modifier.fillMaxSize()) {
    FloatingSides()
    Column(
      modifier = Modifier
        .fillMaxSize()
        .padding(horizontal = 16.dp),
      horizontalAlignment = Alignment.CenterHorizontally
    ) {
      Logo(
        modifier = Modifier.padding(top = 24.dp, bottom = 22.dp),
        glow = true
      )
      // Nothing but the logo until the deck is ready.
      if (!uiState.loaded) return@Column
      val counts = uiState.pileCounts
      val emptyPiles = Pile.entries.filter { counts.getValue(it).isEmpty }

      fun tapPile(pile: Pile) {
        if (launching != null) return
        if (uiState.playerState.settings.vibrations) Haptics.vibrate(context, PileTapPattern)
        if (!viewModel.startDraw(pile)) {
          onEmptyPile()
          return
        }
        launching = pile
        scope.launch {
          delay(LAUNCH_NAVIGATE_MS)
          onOpenDraw(pile)
          // The pile stays launched while the screen transition shows Home:
          // reset at once, it would snap back into view under the draw.
          delay(SCREEN_TRANSITION_MS)
          launching = null
        }
      }

      BoxWithConstraints(
        modifier = Modifier
          .weight(1f)
          .fillMaxWidth(),
        contentAlignment = Alignment.Center
      ) {
        val pileModifier = Modifier.aspectRatio(3f / 4f)
        // Small phones get the web's narrower piles; a phone on its side, or
        // any space too short for two stacked piles, lines them up instead.
        val screen = windowSize()
        val compact = screen.width.value <= 539 && screen.height.value <= 720
        val baseGap = if (compact) 12.dp else 24.dp
        val maxPile = if (compact) 152.dp else 186.dp
        val stackedWidth = minOf(maxPile, (maxHeight - baseGap - 16.dp) / 2 * 0.75f)
        val sideWidth = minOf(maxPile, (maxWidth - 12.dp) / 2, (maxHeight - 16.dp) * 0.75f)
        val sideBySide = maxWidth > maxHeight || sideWidth > stackedWidth * 1.15f
        if (emptyPiles.isEmpty() && !sideBySide) {
          // Let the gap grow with the free height, so tall phones spread the
          // piles instead of leaving a big void above and below them.
          val pileHeight = stackedWidth / 0.75f
          val free = maxHeight - pileHeight * 2f - 16.dp
          val gap = (free / 3).coerceIn(baseGap, 72.dp)
          Column(
            modifier = Modifier.width(stackedWidth).padding(vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(gap, Alignment.CenterVertically)
          ) {
            for (pile in Pile.entries) {
              PileStack(pile, counts.getValue(pile), launching == pile, pileModifier.fillMaxWidth(), compact) {
                tapPile(pile)
              }
            }
          }
        } else if (emptyPiles.isEmpty()) {
          Row(horizontalArrangement = Arrangement.spacedBy(baseGap)) {
            for (pile in Pile.entries) {
              PileStack(pile, counts.getValue(pile), launching == pile, pileModifier.width(sideWidth), compact) {
                tapPile(pile)
              }
            }
          }
        } else {
          // A notice needs room under the piles: they move side by side.
          Column(
            modifier = Modifier.widthIn(max = 340.dp).fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(24.dp)
          ) {
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
              for (pile in Pile.entries) {
                PileStack(pile, counts.getValue(pile), launching == pile, pileModifier.weight(1f), compact) {
                  tapPile(pile)
                }
              }
            }
            EmptyPileNotice(emptyPiles.map { pileLabel(it) }, onOpenBannedCollection)
          }
        }
      }
    }
  }
}

/**
 * A pile: two card backs fanned under the top card, which shows the pile
 * emoji, its name and how many cards are left.
 */
@Composable
private fun PileStack(
  pile: Pile,
  count: PileCount,
  launching: Boolean,
  modifier: Modifier,
  compact: Boolean,
  onClick: () -> Unit
) {
  val reduced = rememberReducedMotion()
  val label = pileLabel(pile)
  val lowHint = stringResource(R.string.home_pile_lowHint)
  val aria = stringResource(
    when (pile) {
      Pile.HOME -> R.string.home_pile_home_aria
      Pile.OUTDOOR -> R.string.home_pile_outdoor_aria
    }
  )
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val pressScale by animateFloatAsState(if (pressed && !count.isEmpty) 0.96f else 1f, tween(250), label = "press")

  val launch = remember { Animatable(0f) }
  LaunchedEffect(launching) {
    if (launching && !reduced) {
      launch.snapTo(0f)
      launch.animateTo(1f, keyframes {
        durationMillis = LAUNCH_MS
        0f at 0 using EaseInOut
        0.4f at (LAUNCH_MS * 0.4f).toInt() using EaseInOut
      })
    } else {
      launch.snapTo(0f)
    }
  }

  val idle = rememberInfiniteTransition(label = "stack")
  val idle3 by idle.animateFloat(
    initialValue = 0f,
    targetValue = 1f,
    animationSpec = infiniteRepeatable(tween(3_500, easing = CssEaseInOut), RepeatMode.Reverse),
    label = "idle3"
  )
  // stack-idle-2 runs half a cycle behind stack-idle-3. Both are read in the
  // layers only, so the endless loop never recomposes the pile.

  // Pop the count when it changes, like `count-pop`.
  val pop = remember { Animatable(1f) }
  var lastRemaining by remember { mutableIntStateOf(count.remaining) }
  LaunchedEffect(count.remaining) {
    if (count.remaining != lastRemaining && !reduced) {
      pop.snapTo(1.18f)
      pop.animateTo(1f, tween(500, easing = CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)))
    }
    lastRemaining = count.remaining
  }

  Box(
    modifier = modifier
      .tutorialTarget(if (pile == Pile.HOME) TARGET_PILE_HOME else TARGET_PILE_OUTDOOR)
      .graphicsLayer {
        // pile-launch: swells and tips, then flies up and fades.
        val p = launch.value
        val swell = p <= 0.4f
        val k = if (swell) p / 0.4f else (p - 0.4f) / 0.6f
        val s = if (swell) 1f + 0.1f * k else 1.1f + 0.2f * k
        scaleX = s * pressScale
        scaleY = s * pressScale
        rotationZ = if (swell) -3f * k else -3f - 2f * k
        translationY = if (swell) 0f else (-12f * k).dp.toPx()
        alpha = if (count.isEmpty) 0.7f else if (swell) 1f else 1f - k
        // Fades each drawing rather than an offscreen copy of the pile, which
        // would be cut to the layer's rectangle and clip the soft shadows.
        compositingStrategy = CompositingStrategy.ModulateAlpha
      }
      .clickable(
        interactionSource = interaction,
        indication = null,
        enabled = !count.isEmpty,
        onClick = onClick
      )
      .clearAndSetSemantics {
        role = Role.Button
        contentDescription = buildString {
          append(aria)
          append(", ")
          append("${count.remaining} / ${count.total}")
          if (count.isLow) append(", ").append(lowHint)
        }
        if (count.isEmpty) disabled()
        onClick { onClick(); true }
      }
  ) {
    val glow = launch.value
    val dim = count.isEmpty
    val cards = appColors.cards
    StackCard(
      pile, back = true, glow = glow, dim = dim,
      modifier = Modifier
        .matchParentSize()
        .padding(start = 6.dp, end = 18.dp, bottom = 14.dp)
        .graphicsLayer {
          rotationZ = -5f - (if (reduced) 0f else 1.5f * idle3)
          translationY = if (reduced) 0f else -2.dp.toPx() * idle3
          alpha = 0.85f
          compositingStrategy = CompositingStrategy.ModulateAlpha
        }
    )
    StackCard(
      pile, back = true, glow = glow, dim = dim,
      modifier = Modifier
        .matchParentSize()
        .padding(start = 14.dp, top = 6.dp, end = 10.dp, bottom = 8.dp)
        .graphicsLayer {
          val idle2 = 1f - idle3
          rotationZ = 3f + (if (reduced) 0f else 1.5f * idle2)
          translationY = if (reduced) 0f else -2.dp.toPx() * idle2
          alpha = 0.92f
          compositingStrategy = CompositingStrategy.ModulateAlpha
        }
    )
    StackCard(
      pile, back = false, glow = glow, dim = dim,
      modifier = Modifier
        .matchParentSize()
        .padding(start = 8.dp, top = 12.dp, end = 4.dp)
        .graphicsLayer { rotationZ = -1f }
    ) {
      Column(
        modifier = Modifier.align(Alignment.Center).padding(horizontal = 16.dp, vertical = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
      ) {
        EmojiImage(if (pile == Pile.HOME) "house" else "city", Modifier.size(if (compact) 28.dp else 36.dp))
        Text(
          text = label,
          style = TextStyle(
            fontFamily = Inter,
            fontWeight = FontWeight.ExtraBold,
            fontSize = if (compact) 16.sp else 18.sp,
            letterSpacing = (-0.01).em,
            color = cards.pileInk,
            textAlign = TextAlign.Center,
            shadow = Shadow(cards.shade(0.2f), Offset(0f, 2f), 4f)
          )
        )
        Text(
          text = "${count.remaining} / ${count.total}",
          modifier = Modifier
            .graphicsLayer {
              scaleX = pop.value
              scaleY = pop.value
            }
            .clip(CircleShape)
            .background(if (count.isLow) WarningPill else cards.pileChip)
            .padding(horizontal = 12.dp, vertical = 4.dp),
          style = TextStyle(
            fontFamily = Inter,
            fontWeight = FontWeight.SemiBold,
            fontSize = 12.sp,
            color = if (count.isLow) WarningText else cards.pileInk
          )
        )
        if (count.isLow) {
          Text(
            text = lowHint.uppercase(),
            modifier = Modifier
              .clip(CircleShape)
              .background(WarningPill)
              .padding(horizontal = 10.dp, vertical = 3.dp),
            style = TextStyle(
              fontFamily = Inter,
              fontWeight = FontWeight.Bold,
              fontSize = 12.sp,
              letterSpacing = 0.08.em,
              color = WarningText,
              textAlign = TextAlign.Center
            )
          )
        }
      }
    }
  }
}

/**
 * One card of a pile, tinted like the pile's card back. The backs show the
 * logo mark and a gold dashed liner, the top card a white one.
 */
@Composable
private fun StackCard(
  pile: Pile,
  back: Boolean,
  glow: Float,
  dim: Boolean,
  modifier: Modifier,
  content: @Composable BoxScope.() -> Unit = {}
) {
  val cards = appColors.cards
  val wash = appColors.wash
  val gradient = pileGradient(pile)
  val (washStart, washEnd, crestGlow) = when (pile) {
    Pile.HOME -> Triple(0.48f, 0.55f, 0.18f)
    Pile.OUTDOOR -> Triple(0.52f, 0.58f, 0.14f)
  }
  Box(
    modifier = modifier
      .dropShadow(StackShape) {
        radius = 40.dp.toPx()
        offset = Offset(0f, 18.dp.toPx())
        color = cards.shade(0.55f)
      }
      .dropShadow(StackShape) {
        radius = 34.dp.toPx()
        color = gold.copy(alpha = 0.55f)
        alpha = glow
      }
      .clip(StackShape)
      .drawWithCache {
        val grain = grainBrush()
        val layers = listOf(
          cssLinearGradient(145f, size, 0f to gradient[0], 1f to gradient[1]),
          cssLinearGradient(145f, size, 0f to cards.veil(washStart), 1f to cards.veil(washEnd)),
          cssRadialGradient(Offset(0.5f, 0.45f), size, gold.copy(alpha = crestGlow), 0.65f),
          cssRadialGradient(Offset(0.28f, 0.18f), size, goldPale.copy(alpha = 0.22f), 0.55f)
        )
        onDrawBehind {
          for (layer in layers) drawRect(layer)
          drawRect(grain, alpha = 0.6f * cards.grainAlpha)
          if (dim) drawRect(Color.Black.copy(alpha = 0.45f))
        }
      }
      .border(1.dp, wash.copy(alpha = 0.08f), StackShape)
      .border(1.5.dp, goldPale.copy(alpha = 0.6f * glow), StackShape)
      .drawBehind {
        val inset = 10.dp.toPx()
        val stroke = if (back) 2.dp.toPx() else 1.5.dp.toPx()
        drawRoundRect(
          color = if (back) cards.gold.copy(alpha = 0.35f) else cards.liner,
          topLeft = Offset(inset, inset),
          size = Size(size.width - 2 * inset, size.height - 2 * inset),
          cornerRadius = CornerRadius(16.dp.toPx()),
          style = Stroke(stroke, pathEffect = PathEffect.dashPathEffect(floatArrayOf(6.dp.toPx(), 4.dp.toPx())))
        )
      }
  ) {
    if (back) {
      Image(
        painter = painterResource(R.drawable.ic_logo),
        contentDescription = null,
        modifier = Modifier
          .align(Alignment.Center)
          .size(48.dp)
          .graphicsLayer { alpha = 0.55f }
      )
    }
    content()
  }
}

@Composable
private fun EmptyPileNotice(labels: List<String>, onRestore: () -> Unit) {
  Column(
    modifier = Modifier
      .fillMaxWidth()
      .clip(RoundedCornerShape(16.dp))
      .background(Warning.copy(alpha = 0.10f))
      .border(1.dp, Warning.copy(alpha = 0.30f), RoundedCornerShape(16.dp))
      .padding(horizontal = 18.dp, vertical = 16.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    for (label in labels) {
      Text(
        text = stringResource(R.string.home_pile_empty_allBanned, label),
        style = TextStyle(
          fontFamily = Inter,
          fontSize = 14.sp,
          lineHeight = 1.5.em,
          color = WarningText,
          textAlign = TextAlign.Center
        )
      )
    }
    Text(
      text = stringResource(R.string.home_pile_empty_restore),
      modifier = Modifier
        .clip(CircleShape)
        .border(1.dp, WarningText.copy(alpha = 0.6f), CircleShape)
        .clickable(onClick = onRestore)
        .padding(horizontal = 16.dp, vertical = 10.dp),
      style = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = WarningText
      )
    )
  }
}
