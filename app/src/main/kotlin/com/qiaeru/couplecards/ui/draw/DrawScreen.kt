package com.qiaeru.couplecards.ui.draw

import android.os.SystemClock
import androidx.activity.compose.BackHandler
import androidx.compose.runtime.collectAsState
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.pointerInput
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LocalLifecycleOwner
import kotlinx.coroutines.delay
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.IntrinsicSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.FALLBACK_LOCALE
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.textFor
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.common.HeightClass
import com.qiaeru.couplecards.ui.common.Logo
import com.qiaeru.couplecards.ui.common.heightClass
import com.qiaeru.couplecards.ui.common.isShortLandscape
import com.qiaeru.couplecards.ui.feedback.Haptics
import com.qiaeru.couplecards.ui.feedback.Sounds
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.accent2
import com.qiaeru.couplecards.ui.theme.primary
import com.qiaeru.couplecards.ui.theme.appColors
import com.qiaeru.couplecards.ui.theme.pileText

private const val INACTIVITY_MS = 30 * 60 * 1000L

private val BanPattern = longArrayOf(20, 40, 20)
private val ReturnPattern = longArrayOf(25)
private val RedrawPattern = longArrayOf(15)
private val RevealPattern = longArrayOf(30, 40, 60)
private val ThresholdPattern = longArrayOf(8)

private val DangerButton = Color(0xFFFF6677)
private val Success = Color(0xFF2FCF8A)
private val SuccessDark = Color(0xFF239B68)

/** The radial backdrop of the draw overlay (`#screen-draw`), in the theme's colors. */
internal val drawBackdrop: Brush
  @Composable
  get() {
    val colors = appColors
    val edge = colors.cards.stageEdge
    return Brush.radialGradient(
      0f to colors.backgroundGlow.copy(alpha = 0.7f).compositeOver(edge),
      1f to edge
    )
  }

private fun Color.compositeOver(background: Color): Color {
  val a = alpha
  return Color(
    red = red * a + background.red * (1 - a),
    green = green * a + background.green * (1 - a),
    blue = blue * a + background.blue * (1 - a)
  )
}

@Composable
fun DrawScreen(
  pile: Pile,
  viewModel: GameViewModel,
  onExit: () -> Unit,
  onInactive: () -> Unit
) {
  val currentCard by viewModel.currentCard.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val view = LocalView.current
  val configuration = LocalConfiguration.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val settings = uiState.playerState.settings

  // The card that already played its reveal, so a rotation does not replay it.
  var revealedId by rememberSaveable { mutableStateOf<String?>(null) }
  var actionsShown by remember { mutableStateOf(false) }

  DisposableEffect(view) {
    view.keepScreenOn = true
    onDispose { view.keepScreenOn = false }
  }

  // Back to Home after 30 minutes without a touch, as on the web. The count
  // only runs while the app is in the foreground, and restarts on return.
  // A plain holder, not Compose state: a touch must not recompose the screen.
  val lastTouch = remember { longArrayOf(0L) }
  val lifecycleState by LocalLifecycleOwner.current.lifecycle.currentStateFlow.collectAsState()
  val foreground = lifecycleState.isAtLeast(Lifecycle.State.STARTED)
  val currentOnInactive by rememberUpdatedState(onInactive)
  LaunchedEffect(foreground) {
    if (!foreground) return@LaunchedEffect
    lastTouch[0] = SystemClock.uptimeMillis()
    while (true) {
      val left = lastTouch[0] + INACTIVITY_MS - SystemClock.uptimeMillis()
      if (left <= 0) break
      delay(left)
    }
    currentOnInactive()
  }

  // A process death can restore this screen without a card to show.
  LaunchedEffect(Unit) {
    if (viewModel.currentCard.value == null) {
      onExit()
    }
  }

  // System Back leaves without any decision on the card: no history, no ban.
  BackHandler {
    viewModel.clearCurrentCard()
    onExit()
  }

  val card = currentCard ?: return
  val landscape = isShortLandscape()
  val compact = heightClass() != HeightClass.REGULAR
  val locales = configuration.locales
  val localeCode = if (locales.size() > 0) locales[0].language else null
  val text = card.textFor(localeCode ?: FALLBACK_LOCALE)

  fun vibrate(pattern: LongArray) {
    if (settings.vibrations) Haptics.vibrate(context, pattern)
  }

  fun ban() {
    vibrate(BanPattern)
    if (settings.sounds) Sounds.ban()
    viewModel.banCurrent()
    onExit()
  }

  fun returnCard() {
    vibrate(ReturnPattern)
    if (settings.sounds) Sounds.returned()
    viewModel.returnCurrent()
    onExit()
  }

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(drawBackdrop)
      // Watches every touch without consuming it, so the card keeps its gestures.
      .pointerInput(Unit) {
        awaitPointerEventScope {
          while (true) {
            awaitPointerEvent(PointerEventPass.Initial)
            lastTouch[0] = SystemClock.uptimeMillis()
          }
        }
      }
      .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    val stage: @Composable (Modifier) -> Unit = { stageModifier ->
      CardStage(
        card = card,
        label = pileLabel(pile),
        text = text,
        animateReveal = revealedId != card.id,
        swipeEnabled = true,
        modifier = stageModifier,
        onRevealStart = {
          actionsShown = false
          if (settings.sounds) Sounds.draw()
        },
        onRevealed = {
          if (revealedId != card.id) {
            revealedId = card.id
            vibrate(RevealPattern)
            if (settings.sounds) Sounds.reveal(card.foil)
          }
          actionsShown = true
        },
        onSwipeThreshold = { vibrate(ThresholdPattern) },
        onSwipe = { direction -> if (direction > 0) returnCard() else ban() }
      )
    }
    val onRedraw = {
      actionsShown = false
      vibrate(RedrawPattern)
      if (settings.sounds) Sounds.redraw()
      viewModel.redraw()
    }
    if (landscape) {
      // The card takes the height, the buttons stack beside it, and the
      // decorative wordmark makes room.
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(32.dp)
      ) {
        stage(Modifier.weight(1f))
        Box(Modifier.width(220.dp)) {
          if (actionsShown) {
            DrawActions(Modifier, stacked = true, compact = true, onBan = ::ban, onReturn = ::returnCard, onRedraw = onRedraw)
          }
        }
      }
    } else {
      Logo(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = if (compact) 12.dp else 20.dp)
      )
      // The buttons at the bottom take more room than the logo at the top:
      // lift the card back to the middle of the free space, as the web does.
      stage(Modifier.padding(bottom = if (compact) 56.dp else 68.dp))
      if (actionsShown) {
        DrawActions(
          modifier = Modifier
            .align(Alignment.BottomCenter)
            .padding(start = 16.dp, end = 16.dp, bottom = if (compact) 12.dp else 20.dp),
          stacked = false,
          compact = compact,
          onBan = ::ban,
          onReturn = ::returnCard,
          onRedraw = onRedraw
        )
      }
    }
  }
}

@Composable
private fun DrawActions(
  modifier: Modifier,
  stacked: Boolean,
  compact: Boolean,
  onBan: () -> Unit,
  onReturn: () -> Unit,
  onRedraw: () -> Unit
) {
  val reduced = rememberReducedMotion()
  val gap = if (compact) 6.dp else 8.dp
  Column(
    modifier = modifier
      .widthIn(max = 420.dp)
      .fillMaxWidth()
      .enterFrom(if (reduced) 0f else 20f, 0),
    verticalArrangement = Arrangement.spacedBy(gap)
  ) {
    if (stacked) {
      ActionButton(stringResource(R.string.draw_action_ban), ActionStyle.DANGER, Modifier.fillMaxWidth(), compact, onBan)
      ActionButton(stringResource(R.string.draw_action_return), ActionStyle.SUCCESS, Modifier.fillMaxWidth(), compact, onReturn)
      ActionButton(stringResource(R.string.draw_action_redraw), ActionStyle.GHOST, Modifier.fillMaxWidth(), compact, onRedraw)
      return@Column
    }
    Row(
      modifier = Modifier.height(IntrinsicSize.Min),
      horizontalArrangement = Arrangement.spacedBy(gap)
    ) {
      ActionButton(
        text = stringResource(R.string.draw_action_ban),
        style = ActionStyle.DANGER,
        modifier = Modifier.weight(1f).fillMaxHeight().enterFrom(if (reduced) 0f else 12f, 0),
        compact = compact,
        onClick = onBan
      )
      ActionButton(
        text = stringResource(R.string.draw_action_return),
        style = ActionStyle.SUCCESS,
        modifier = Modifier.weight(1f).fillMaxHeight().enterFrom(if (reduced) 0f else 12f, 60),
        compact = compact,
        onClick = onReturn
      )
    }
    ActionButton(
      text = stringResource(R.string.draw_action_redraw),
      style = ActionStyle.GHOST,
      modifier = Modifier.fillMaxWidth().enterFrom(if (reduced) 0f else 12f, 140),
      compact = compact,
      onClick = onRedraw
    )
  }
}

/** Slides up and fades in on first composition, like `action-btn-in`. */
@Composable
private fun Modifier.enterFrom(offsetDp: Float, delayMs: Int): Modifier {
  val progress = remember { Animatable(if (offsetDp == 0f) 1f else 0f) }
  LaunchedEffect(Unit) {
    progress.animateTo(1f, tween(350, delayMs, CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f)))
  }
  return graphicsLayer {
    val p = progress.value
    alpha = p
    translationY = (1f - p) * offsetDp.dp.toPx()
    val s = 0.97f + 0.03f * p
    scaleX = s
    scaleY = s
  }
}

internal enum class ActionStyle { DANGER, SUCCESS, PRIMARY, GHOST }

/** The pill buttons of the draw and preview screens (`.btn` on the web). */
@Composable
internal fun ActionButton(
  text: String,
  style: ActionStyle,
  modifier: Modifier = Modifier,
  compact: Boolean = false,
  onClick: () -> Unit
) {
  val (background, textColor) = when (style) {
    ActionStyle.DANGER -> SolidColor(DangerButton) to pileText
    ActionStyle.SUCCESS -> cssButtonGradient(Success, SuccessDark) to pileText
    ActionStyle.PRIMARY -> cssButtonGradient(primary, accent2) to pileText
    ActionStyle.GHOST -> SolidColor(appColors.wash.copy(alpha = 0.10f)) to appColors.text
  }
  val glow = when (style) {
    ActionStyle.SUCCESS -> Success.copy(alpha = 0.3f)
    ActionStyle.PRIMARY -> primary.copy(alpha = 0.3f)
    else -> null
  }
  Box(
    modifier = modifier
      .then(
        if (glow != null) {
          Modifier.dropShadow(CircleShape, Shadow(40.dp, glow, offset = DpOffset(0.dp, 14.dp)))
        } else {
          Modifier
        }
      )
      .clip(CircleShape)
      .background(background)
      .then(
        if (style == ActionStyle.GHOST) Modifier.border(1.dp, appColors.wash.copy(alpha = 0.18f), CircleShape) else Modifier
      )
      .clickable(onClick = onClick)
      .semantics { role = Role.Button }
      .heightIn(min = if (compact) 40.dp else 48.dp)
      .padding(horizontal = if (compact) 12.dp else 14.dp, vertical = if (compact) 9.dp else 12.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      style = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = if (compact) 14.sp else 16.sp,
        color = textColor,
        textAlign = TextAlign.Center
      )
    )
  }
}

private fun cssButtonGradient(from: Color, to: Color) = Brush.linearGradient(listOf(from, to))
