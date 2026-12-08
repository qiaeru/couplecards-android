package com.qiaeru.couplecards.ui.navigation

import com.qiaeru.couplecards.ui.tutorial.TARGET_NAV
import com.qiaeru.couplecards.ui.tutorial.tutorialTarget
import androidx.annotation.DrawableRes
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.WindowInsetsSides
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.only
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.dropShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.RectangleShape
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.ui.card.cssRadialGradient
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.gold
import com.qiaeru.couplecards.ui.theme.goldPale
import com.qiaeru.couplecards.ui.theme.appColors
import com.qiaeru.couplecards.ui.theme.primary

internal class NavTab(val label: String, @DrawableRes val icon: Int, val selected: Boolean, val onClick: () -> Unit)

/**
 * The bottom navigation of the web app: a dark parchment bar with a thin
 * gold line on top, and a pink glow and marker on the current tab.
 */
@Composable
internal fun BottomNav(tabs: List<NavTab>) {
  val colors = appColors
  Box(
    modifier = Modifier
      .fillMaxWidth()
      .tutorialTarget(TARGET_NAV)
      .dropShadow(RectangleShape, Shadow(30.dp, Color.Black.copy(alpha = 0.4f * colors.shadowAlpha), offset = DpOffset(0.dp, (-10).dp)))
      .background(colors.chrome.copy(alpha = 0.88f))
      .drawBehind {
        drawRect(
          cssRadialGradient(Offset(0.5f, 0f), size, goldPale.copy(alpha = 0.08f), 0.55f)
        )
        drawRect(
          Brush.verticalGradient(listOf(colors.wash.copy(alpha = 0.035f), colors.wash.copy(alpha = 0.015f)))
        )
        drawRect(colors.surfaceBorder, size = Size(size.width, 1.dp.toPx()))
        drawRect(
          Brush.horizontalGradient(
            listOf(Color.Transparent, gold.copy(alpha = 0.45f), Color.Transparent),
            startX = size.width * 0.14f,
            endX = size.width * 0.86f
          ),
          topLeft = Offset(size.width * 0.14f, 0f),
          size = Size(size.width * 0.72f, 1.dp.toPx())
        )
      }
      .windowInsetsPadding(WindowInsets.navigationBars)
  ) {
    Row(
      modifier = Modifier
        .align(Alignment.Center)
        .widthIn(max = 560.dp)
        .fillMaxWidth()
        .padding(10.dp)
        .selectableGroup(),
      horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      for (tab in tabs) {
        NavItem(tab, Modifier.weight(1f))
      }
    }
  }
}

/**
 * The same bar standing on the left edge, for a phone on its side: the
 * height it frees goes to the screen content, which is what landscape is for.
 */
@Composable
internal fun SideNav(tabs: List<NavTab>) {
  val colors = appColors
  Box(
    modifier = Modifier
      .fillMaxHeight()
      .tutorialTarget(TARGET_NAV)
      .dropShadow(RectangleShape, Shadow(30.dp, Color.Black.copy(alpha = 0.4f * colors.shadowAlpha), offset = DpOffset(10.dp, 0.dp)))
      .background(colors.chrome.copy(alpha = 0.88f))
      .drawBehind {
        drawRect(
          cssRadialGradient(Offset(1f, 0.5f), size, goldPale.copy(alpha = 0.08f), 0.55f)
        )
        drawRect(colors.surfaceBorder, topLeft = Offset(size.width - 1.dp.toPx(), 0f), size = Size(1.dp.toPx(), size.height))
        drawRect(
          Brush.verticalGradient(
            listOf(Color.Transparent, gold.copy(alpha = 0.45f), Color.Transparent),
            startY = size.height * 0.14f,
            endY = size.height * 0.86f
          ),
          topLeft = Offset(size.width - 1.dp.toPx(), size.height * 0.14f),
          size = Size(1.dp.toPx(), size.height * 0.72f)
        )
      }
      .windowInsetsPadding(
        WindowInsets.safeDrawing.only(WindowInsetsSides.Start + WindowInsetsSides.Vertical)
      )
  ) {
    Column(
      modifier = Modifier
        .align(Alignment.Center)
        .width(96.dp)
        .padding(horizontal = 8.dp, vertical = 6.dp)
        .selectableGroup(),
      verticalArrangement = Arrangement.spacedBy(2.dp, Alignment.CenterVertically)
    ) {
      for (tab in tabs) {
        NavItem(tab, Modifier.fillMaxWidth(), side = true)
      }
    }
  }
}

@Composable
private fun NavItem(tab: NavTab, modifier: Modifier, side: Boolean = false) {
  val interaction = remember { MutableInteractionSource() }
  val pressed by interaction.collectIsPressedAsState()
  val scale by animateFloatAsState(if (pressed) 0.96f else 1f, tween(180), label = "press")
  val color = if (tab.selected) appColors.accentText else appColors.textSoft
  Box(modifier = modifier, contentAlignment = if (side) Alignment.CenterEnd else Alignment.TopCenter) {
    Column(
      modifier = Modifier
        .graphicsLayer {
          scaleX = scale
          scaleY = scale
        }
        .clip(RoundedCornerShape(10.dp))
        .then(
          if (tab.selected) {
            Modifier.drawBehind {
              drawRect(
                Brush.radialGradient(
                  0f to primary.copy(alpha = 0.10f),
                  0.8f to Color.Transparent,
                  center = if (side) Offset(size.width, size.height / 2) else Offset(size.width / 2, 0f),
                  radius = if (side) size.width else size.height * 1.1f
                )
              )
            }
          } else {
            Modifier
          }
        )
        .selectable(
          selected = tab.selected,
          interactionSource = interaction,
          indication = null,
          role = Role.Tab,
          onClick = tab.onClick
        )
        .then(if (side) Modifier.fillMaxWidth() else Modifier)
        .padding(horizontal = 6.dp, vertical = if (side) 6.dp else 8.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
      Icon(
        painter = painterResource(tab.icon),
        contentDescription = null,
        tint = color,
        modifier = Modifier.size(if (side) 24.dp else 26.dp)
      )
      Text(
        text = tab.label,
        maxLines = 2,
        style = TextStyle(
          fontFamily = Inter,
          fontWeight = FontWeight.SemiBold,
          fontSize = 12.sp,
          lineHeight = 1.15.em,
          letterSpacing = 0.01.em,
          color = color,
          textAlign = TextAlign.Center
        )
      )
    }
    if (tab.selected) {
      // The pink marker sits on the gold line, over the current tab.
      Box(
        Modifier
          .graphicsLayer {
            if (side) translationX = 9.dp.toPx() else translationY = -11.dp.toPx()
          }
          .dropShadow(RoundedCornerShape(2.dp), Shadow(10.dp, primary.copy(alpha = 0.5f)))
          .size(if (side) 2.dp else 28.dp, if (side) 28.dp else 2.dp)
          .background(
            if (side) {
              Brush.verticalGradient(listOf(Color.Transparent, primary, Color.Transparent))
            } else {
              Brush.horizontalGradient(listOf(Color.Transparent, primary, Color.Transparent))
            },
            RoundedCornerShape(2.dp)
          )
      )
    }
  }
}
