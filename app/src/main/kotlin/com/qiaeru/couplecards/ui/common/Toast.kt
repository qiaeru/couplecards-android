package com.qiaeru.couplecards.ui.common

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.Orientation
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.gestures.rememberDraggableState
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.SnackbarData
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.innerShadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.graphics.shadow.Shadow
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.DpOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.ui.feedback.rememberReducedMotion
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.gold
import com.qiaeru.couplecards.ui.theme.appColors
import kotlin.math.abs
import kotlin.math.sign
import kotlinx.coroutines.launch

/**
 * The web's `.toast`: a dark glass pill with a gold top highlight. A toast
 * with an action also carries a close button, since it stays until the user
 * reacts. Any toast can be swiped away sideways.
 */
@Composable
internal fun Toast(data: SnackbarData) {
  val visuals = data.visuals
  val offset = remember(data) { Animatable(0f) }
  val scope = rememberCoroutineScope()
  val reduced = rememberReducedMotion()
  val density = LocalDensity.current
  Row(
    modifier = Modifier
      .padding(horizontal = 12.dp)
      // Swipe sideways to dismiss, like the notifications of most apps.
      .graphicsLayer {
        translationX = offset.value
        alpha = (1f - abs(offset.value) / (size.width * 0.8f)).coerceIn(0.2f, 1f)
      }
      .draggable(
        orientation = Orientation.Horizontal,
        state = rememberDraggableState { delta -> scope.launch { offset.snapTo(offset.value + delta) } },
        onDragStopped = { velocity ->
          val threshold = with(density) { SWIPE_DISMISS.toPx() }
          if (abs(offset.value) > threshold || abs(velocity) > FLING_VELOCITY) {
            val direction = if (offset.value != 0f) sign(offset.value) else sign(velocity)
            if (!reduced) offset.animateTo(direction * with(density) { 480.dp.toPx() }, tween(180))
            data.dismiss()
          } else {
            offset.animateTo(0f, tween(200))
          }
        }
      )
      .widthIn(max = 560.dp)
      .tileSurface(CircleShape, ShadowLg, appColors.chrome.copy(alpha = 0.92f))
      .innerShadow(CircleShape, Shadow(0.dp, gold.copy(alpha = 0.25f), offset = DpOffset(0.dp, 1.dp)))
      .padding(start = 20.dp, end = if (visuals.withDismissAction) 8.dp else 20.dp, top = 11.dp, bottom = 11.dp),
    verticalAlignment = Alignment.CenterVertically,
    horizontalArrangement = Arrangement.spacedBy(12.dp)
  ) {
    Text(
      text = visuals.message,
      modifier = Modifier.weight(1f, fill = false),
      style = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 14.sp,
        color = TextColor,
        textAlign = TextAlign.Center
      )
    )
    val action = visuals.actionLabel
    if (action != null) {
      Text(
        text = action.uppercase(),
        modifier = Modifier
          .clip(CircleShape)
          .clickable(role = Role.Button) { data.performAction() }
          .padding(horizontal = 4.dp, vertical = 2.dp),
        style = TextStyle(
          fontFamily = Inter,
          fontWeight = FontWeight.Bold,
          fontSize = 14.sp,
          letterSpacing = 0.04.em,
          color = appColors.accentText
        )
      )
    }
    if (visuals.withDismissAction) {
      val label = stringResource(R.string.common_dismiss)
      Box(
        modifier = Modifier
          .size(32.dp)
          .clip(CircleShape)
          .clickable(role = Role.Button) { data.dismiss() }
          .semantics { contentDescription = label },
        contentAlignment = Alignment.Center
      ) {
        val cross = TextSoft
        Canvas(Modifier.size(16.dp)) {
          val unit = size.width / 24f
          val width = 2.4f * unit
          drawLine(cross, Offset(6 * unit, 6 * unit), Offset(18 * unit, 18 * unit), width, StrokeCap.Round)
          drawLine(cross, Offset(18 * unit, 6 * unit), Offset(6 * unit, 18 * unit), width, StrokeCap.Round)
        }
      }
    }
  }
}

private val SWIPE_DISMISS = 72.dp
private const val FLING_VELOCITY = 1_200f
