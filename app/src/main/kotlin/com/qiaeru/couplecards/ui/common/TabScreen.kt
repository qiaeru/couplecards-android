package com.qiaeru.couplecards.ui.common

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.LineBreak
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.ui.theme.Inter

/**
 * A secondary screen with the web's `.app-header`: the round back button,
 * the centered title, and an empty slot of the same width on the other side
 * so the title stays centered.
 */
@Composable
internal fun TabScreen(
  title: String,
  onBack: () -> Unit,
  content: @Composable (PaddingValues) -> Unit
) {
  // On a phone on its side the header slims down so the content keeps
  // most of the little height there is.
  val landscape = isShortLandscape()
  Column(Modifier.fillMaxSize()) {
    Row(
      modifier = Modifier
        .fillMaxWidth()
        .padding(
          start = 16.dp,
          top = if (landscape) 6.dp else 16.dp,
          end = 16.dp,
          bottom = if (landscape) 6.dp else 22.dp
        ),
      verticalAlignment = Alignment.CenterVertically,
      horizontalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      IconCircleButton(R.drawable.ic_back, stringResource(R.string.common_back), onBack)
      Text(
        text = title,
        modifier = Modifier
          .weight(1f)
          .semantics { heading() },
        style = TextStyle(
          fontFamily = Inter,
          fontWeight = FontWeight.SemiBold,
          fontSize = if (landscape) 22.sp else 28.sp,
          lineHeight = 1.2.em,
          letterSpacing = (-0.015).em,
          color = TextColor,
          textAlign = TextAlign.Center,
          lineBreak = LineBreak.Heading
        )
      )
      Spacer(Modifier.size(44.dp))
    }
    Box(Modifier.weight(1f).fillMaxWidth()) {
      content(PaddingValues(0.dp))
    }
  }
}
