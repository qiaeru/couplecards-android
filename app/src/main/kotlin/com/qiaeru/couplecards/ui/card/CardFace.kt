package com.qiaeru.couplecards.ui.card

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.ResolvedText
import com.qiaeru.couplecards.deck.emojiOrDefault
import com.qiaeru.couplecards.ui.theme.pileGradient

@Composable
internal fun CardFace(card: Card, label: String, text: ResolvedText) {
  val announce = stringResource(R.string.draw_announce, text.title, text.description)
  Box(
    modifier = Modifier
      .width(280.dp)
      .aspectRatio(0.68f)
      .clip(RoundedCornerShape(20.dp))
      .background(
        Brush.verticalGradient(
          pileGradient(card.pile).map { it.copy(alpha = 0.22f) }
        )
      )
      .border(
        width = 1.dp,
        color = MaterialTheme.colorScheme.outline.copy(alpha = 0.6f),
        shape = RoundedCornerShape(20.dp)
      )
      .semantics(mergeDescendants = true) {
        liveRegion = LiveRegionMode.Polite
        contentDescription = announce
      }
      .padding(20.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
      Text(
        text = if (card.foil) "$label · ${stringResource(R.string.draw_foil_rare)}" else label,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        fontSize = 14.sp
      )
      // The emoji slug as plain text for now; the art comes later.
      Text(
        text = card.emojiOrDefault(),
        fontSize = 40.sp
      )
      Text(
        text = text.title,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold,
        textAlign = TextAlign.Center
      )
      Text(
        text = text.description,
        color = MaterialTheme.colorScheme.onSurface,
        fontSize = 16.sp,
        textAlign = TextAlign.Center
      )
    }
  }
}
