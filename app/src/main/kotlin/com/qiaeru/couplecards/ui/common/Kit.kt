package com.qiaeru.couplecards.ui.common

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.ui.card.cssLinearGradient
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.LocalAppColors
import com.qiaeru.couplecards.ui.theme.accent2
import com.qiaeru.couplecards.ui.theme.gold
import com.qiaeru.couplecards.ui.theme.goldPale
import com.qiaeru.couplecards.ui.theme.pileGradient
import com.qiaeru.couplecards.ui.theme.pileText
import com.qiaeru.couplecards.ui.theme.primary
import com.qiaeru.couplecards.ui.theme.violet

// The web's theme tokens that the tab screens share, read from the theme.
internal val TextColor: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.text
internal val TextSoft: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.textSoft
internal val TextMuted: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.textMuted
internal val SurfaceTint: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.surface
internal val SurfaceBorder: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.surfaceBorder
internal val Danger: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.danger
internal val DangerBright: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.dangerBright
internal val SuccessBright: Color @Composable @ReadOnlyComposable get() = LocalAppColors.current.successBright

internal val RadiusMd = RoundedCornerShape(18.dp)
internal val RadiusLg = RoundedCornerShape(26.dp)

private val ShadowSm = Shadow(10.dp, Color.Black.copy(alpha = 0.3f), offset = DpOffset(0.dp, 2.dp))
internal val ShadowLg = Shadow(50.dp, Color.Black.copy(alpha = 0.55f), offset = DpOffset(0.dp, 20.dp))

/**
 * The parchment finish of every tile on the web (`--tile-surface` over
 * `--surface`): a faint gold light from the top edge and a white wash,
 * a hairline border and a small shadow.
 */
@Composable
internal fun Modifier.tileSurface(
  shape: Shape = RadiusMd,
  shadow: Shadow = ShadowSm,
  color: Color = SurfaceTint
): Modifier {
  val border = SurfaceBorder
  val shadowAlpha = LocalAppColors.current.shadowAlpha
  val cast = if (shadowAlpha == 1f) {
    shadow
  } else {
    Shadow(shadow.radius, shadow.color, shadow.spread, shadow.offset, shadow.alpha * shadowAlpha)
  }
  return dropShadow(shape, cast)
    .clip(shape)
    .background(color)
    .drawBehind {
      drawRect(
        Brush.radialGradient(
          0f to goldPale.copy(alpha = 0.08f),
          0.55f to Color.Transparent,
          center = Offset(size.width / 2, 0f),
          radius = kotlin.math.hypot(size.width / 2, size.height)
        )
      )
      drawRect(
        Brush.verticalGradient(
          0f to Color.White.copy(alpha = 0.035f),
          1f to Color.White.copy(alpha = 0.015f)
        )
      )
    }
    .border(1.dp, border, shape)
}

/** Shrinks to 0.96 while pressed, the web's `:active` feedback. */
@Composable
internal fun rememberPressScale(interaction: MutableInteractionSource): Float {
  val pressed by interaction.collectIsPressedAsState()
  val scale by animateFloatAsState(if (pressed) 0.96f else 1f, tween(120), label = "press")
  return scale
}

/** The round 44 dp button of the screen headers (`.icon-btn`). */
@Composable
internal fun IconCircleButton(iconRes: Int, label: String, onClick: () -> Unit) {
  val interaction = remember { MutableInteractionSource() }
  Box(
    modifier = Modifier
      .scale(rememberPressScale(interaction))
      .size(44.dp)
      .tileSurface(CircleShape)
      .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
      .semantics { contentDescription = label },
    contentAlignment = Alignment.Center
  ) {
    Image(
      painter = painterResource(iconRes),
      contentDescription = null,
      modifier = Modifier.size(20.dp),
      colorFilter = ColorFilter.tint(TextColor)
    )
  }
}

/** The uppercase pile pill (`.tag-home`, `.tag-outdoor`, `.pile-badge`). */
@Composable
internal fun PileTag(pile: Pile, modifier: Modifier = Modifier) {
  Text(
    text = pileLabel(pile).uppercase(),
    modifier = modifier
      .clip(CircleShape)
      .drawBehind { drawRect(cssLinearGradient(135f, size, 0f to pileGradient(pile)[0], 1f to pileGradient(pile)[1])) }
      .padding(horizontal = 10.dp, vertical = 3.dp),
    style = TextStyle(
      fontFamily = Inter,
      fontWeight = FontWeight.Bold,
      fontSize = 12.sp,
      letterSpacing = 0.06.em,
      color = pileText
    ),
    maxLines = 1
  )
}

/** The gold "Rare" pill (`.tag-accent`). */
@Composable
internal fun GoldTag(text: String, modifier: Modifier = Modifier) {
  Text(
    text = text,
    modifier = modifier
      .clip(CircleShape)
      .background(gold.copy(alpha = 0.14f))
      .padding(horizontal = 10.dp, vertical = 3.dp),
    style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.Bold, fontSize = 12.sp, color = gold),
    maxLines = 1
  )
}

/** The rubber stamp of a history row (`.stamp`), tilted by 8 degrees. */
@Composable
internal fun Stamp(text: String, color: Color, modifier: Modifier = Modifier) {
  Text(
    text = text.uppercase(),
    modifier = modifier
      .rotate(-8f)
      .border(2.dp, color, RoundedCornerShape(6.dp))
      .padding(horizontal = 9.dp, vertical = 3.dp),
    style = TextStyle(
      fontFamily = Inter,
      fontWeight = FontWeight.Black,
      fontSize = 12.sp,
      lineHeight = 1.15.em,
      letterSpacing = 0.06.em,
      color = color,
      textAlign = TextAlign.Center,
      shadow = androidx.compose.ui.graphics.Shadow(color.copy(alpha = 0.35f), Offset(0f, 1f), 4f)
    )
  )
}

/** A filter chip of the Collection and History toolbars (`.chip`). */
@Composable
internal fun Chip(text: String, selected: Boolean, onClick: () -> Unit) {
  val wash = LocalAppColors.current.wash
  val border by animateColorAsState(
    if (selected) primary.copy(alpha = 0.55f) else SurfaceBorder,
    tween(180),
    label = "chipBorder"
  )
  Box(
    modifier = Modifier
      .heightIn(min = 36.dp)
      .clip(CircleShape)
      .then(
        if (selected) {
          Modifier.drawBehind {
            drawRect(cssLinearGradient(135f, size, 0f to primary.copy(alpha = 0.22f), 1f to violet.copy(alpha = 0.22f)))
          }
        } else {
          Modifier.background(wash.copy(alpha = 0.04f))
        }
      )
      .border(1.dp, border, CircleShape)
      .clickable(role = Role.Tab, onClick = onClick)
      .semantics { this.selected = selected }
      .padding(horizontal = 14.dp, vertical = 8.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      style = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = if (selected) TextColor else TextSoft
      ),
      maxLines = 1
    )
  }
}

internal enum class SmallButtonStyle { DEFAULT, PRIMARY, DANGER_OUTLINE }

/** The small pill buttons of the settings rows and empty states (`.btn-sm`). */
@Composable
internal fun SmallButton(
  text: String,
  style: SmallButtonStyle = SmallButtonStyle.DEFAULT,
  onClick: () -> Unit
) {
  val interaction = remember { MutableInteractionSource() }
  val (fill, borderColor, textColor) = when (style) {
    SmallButtonStyle.DEFAULT -> Triple(SolidColor(SurfaceTint), SurfaceBorder, TextColor)
    SmallButtonStyle.PRIMARY -> Triple(null, Color.Transparent, pileText)
    SmallButtonStyle.DANGER_OUTLINE -> Triple(SolidColor(Color.Transparent), Danger, Danger)
  }
  Box(
    modifier = Modifier
      .scale(rememberPressScale(interaction))
      .then(if (style == SmallButtonStyle.DEFAULT) Modifier.dropShadow(CircleShape, ShadowSm) else Modifier)
      .heightIn(min = 40.dp)
      .clip(CircleShape)
      .then(
        if (fill != null) {
          Modifier.background(fill)
        } else {
          Modifier.drawBehind { drawRect(cssLinearGradient(135f, size, 0f to primary, 1f to accent2)) }
        }
      )
      .border(1.dp, borderColor, CircleShape)
      .clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
      .padding(horizontal = 14.dp, vertical = 7.dp),
    contentAlignment = Alignment.Center
  ) {
    Text(
      text = text,
      style = TextStyle(fontFamily = Inter, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, color = textColor)
    )
  }
}

/** The pill switch of the settings rows (`.switch`): 50 by 30, pink when on. */
@Composable
internal fun PillSwitch(checked: Boolean, modifier: Modifier = Modifier) {
  val progress by animateFloatAsState(if (checked) 1f else 0f, tween(220), label = "switch")
  val track = LocalAppColors.current.wash.copy(alpha = 0.15f)
  Box(
    modifier = modifier
      .size(50.dp, 30.dp)
      .clip(CircleShape)
      .drawBehind {
        drawRect(track)
        if (progress > 0f) {
          drawRect(cssLinearGradient(135f, size, 0f to primary, 1f to accent2), alpha = progress)
        }
      }
  ) {
    Box(
      Modifier
        .padding(3.dp)
        .graphicsOffset(progress)
        .dropShadow(CircleShape, Shadow(6.dp, Color.Black.copy(alpha = 0.2f), offset = DpOffset(0.dp, 2.dp)))
        .size(24.dp)
        .background(Color.White, CircleShape)
    )
  }
}

private fun Modifier.graphicsOffset(progress: Float) =
  graphicsLayer { translationX = progress * 20.dp.toPx() }

/** The gold hairline with a heart in the middle (`.manual-divider`). */
@Composable
internal fun HeartDivider(modifier: Modifier = Modifier) {
  val line = Brush.horizontalGradient(listOf(Color.Transparent, gold.copy(alpha = 0.3f), Color.Transparent))
  Row(
    modifier = modifier.fillMaxWidth().padding(vertical = 14.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Box(Modifier.weight(1f).height(1.dp).background(line))
    Image(
      painter = painterResource(R.drawable.ic_heart_gold),
      contentDescription = null,
      modifier = Modifier.size(16.dp),
      alpha = 0.75f
    )
    Box(Modifier.weight(1f).height(1.dp).background(line))
  }
}

/** The web's `stagger-in`: rises 10 dp and fades in, 45 ms after the previous row. */
@Composable
internal fun Modifier.staggerIn(index: Int): Modifier {
  val reduced = com.qiaeru.couplecards.ui.feedback.rememberReducedMotion()
  val progress = remember { androidx.compose.animation.core.Animatable(if (reduced) 1f else 0f) }
  androidx.compose.runtime.LaunchedEffect(Unit) {
    progress.animateTo(
      1f,
      tween(350, index.coerceAtMost(8) * 45, androidx.compose.animation.core.CubicBezierEasing(0.2f, 0.8f, 0.2f, 1f))
    )
  }
  return graphicsLayer {
    alpha = progress.value
    translationY = (1f - progress.value) * 10.dp.toPx()
  }
}

/** Fades a scrolling list out at its edges, like the web's `.list` mask. */
internal fun Modifier.fadingEdges(top: androidx.compose.ui.unit.Dp = 16.dp, bottom: androidx.compose.ui.unit.Dp = 8.dp) =
  graphicsLayer { compositingStrategy = androidx.compose.ui.graphics.CompositingStrategy.Offscreen }
    .drawWithContent {
      drawContent()
      val h = size.height
      drawRect(
        Brush.verticalGradient(
          0f to Color.Transparent,
          (top.toPx() / h) to Color.Black,
          (1f - bottom.toPx() / h) to Color.Black,
          1f to Color.Transparent
        ),
        blendMode = androidx.compose.ui.graphics.BlendMode.DstIn
      )
    }
