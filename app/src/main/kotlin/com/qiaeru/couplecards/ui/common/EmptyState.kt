package com.qiaeru.couplecards.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.ui.theme.Inter
import com.qiaeru.couplecards.ui.theme.primary

/** The web's `.empty` block: a big emoji, a title, a hint and an optional way out. */
@Composable
internal fun EmptyState(
  title: String,
  hint: String,
  modifier: Modifier = Modifier,
  icon: String = "💝",
  actionLabel: String? = null,
  onAction: (() -> Unit)? = null
) {
  Column(
    modifier = modifier
      .fillMaxWidth()
      .padding(horizontal = 24.dp, vertical = 60.dp),
    horizontalAlignment = Alignment.CenterHorizontally,
    verticalArrangement = Arrangement.spacedBy(10.dp)
  ) {
    Text(
      text = icon,
      // Color emoji ignore the text color: fade the whole glyph instead.
      modifier = Modifier.alpha(0.7f).clearAndSetSemantics {},
      style = TextStyle(
        fontSize = 56.sp,
        shadow = androidx.compose.ui.graphics.Shadow(
          primary.copy(alpha = 0.25f),
          androidx.compose.ui.geometry.Offset(0f, 4f),
          28f
        )
      )
    )
    Text(
      text = title,
      style = TextStyle(
        fontFamily = Inter,
        fontWeight = FontWeight.SemiBold,
        fontSize = 18.sp,
        color = TextColor,
        textAlign = TextAlign.Center,
        lineBreak = LineBreak.Heading
      )
    )
    Text(
      text = hint,
      modifier = Modifier.widthIn(max = 260.dp),
      style = TextStyle(
        fontFamily = Inter,
        fontSize = 14.sp,
        lineHeight = 1.5.em,
        color = TextMuted,
        textAlign = TextAlign.Center,
        lineBreak = LineBreak.Paragraph
      )
    )
    if (actionLabel != null && onAction != null) {
      SmallButton(text = actionLabel, onClick = onAction)
    }
  }
}
