package com.qiaeru.couplecards.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.draw.PileCount
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.feedback.Haptics
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.pileGradient
import com.qiaeru.couplecards.ui.theme.pileText

private val PileTapPattern = longArrayOf(20)

@Composable
fun HomeScreen(
  viewModel: GameViewModel,
  onOpenDraw: (Pile) -> Unit,
  onOpenBannedCollection: () -> Unit,
  onEmptyPile: () -> Unit
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  if (!uiState.loaded) {
    // Nothing but the background until the deck is ready.
    return
  }
  val context = LocalContext.current
  val vibrationsEnabled = uiState.playerState.settings.vibrations
  val counts = uiState.pileCounts

  fun tapPile(pile: Pile) {
    if (vibrationsEnabled) {
      Haptics.vibrate(context, PileTapPattern)
    }
    if (viewModel.startDraw(pile)) {
      onOpenDraw(pile)
    } else {
      onEmptyPile()
    }
  }

  Column(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp),
    verticalArrangement = Arrangement.spacedBy(16.dp)
  ) {
    for (pile in Pile.entries) {
      val count = counts.getValue(pile)
      PileButton(
        pile = pile,
        count = count,
        modifier = Modifier
          .fillMaxWidth()
          .weight(1f),
        onClick = { tapPile(pile) }
      )
    }
    for (pile in Pile.entries) {
      if (counts.getValue(pile).isEmpty) {
        EmptyPileNotice(
          label = pileLabel(pile),
          onRestore = onOpenBannedCollection
        )
      }
    }
  }
}

@Composable
private fun PileButton(
  pile: Pile,
  count: PileCount,
  modifier: Modifier = Modifier,
  onClick: () -> Unit
) {
  val label = pileLabel(pile)
  val lowHint = stringResource(R.string.home_pile_lowHint)
  val baseAria = stringResource(
    when (pile) {
      Pile.HOME -> R.string.home_pile_home_aria
      Pile.OUTDOOR -> R.string.home_pile_outdoor_aria
    }
  )
  val showsLowHint = count.isLow
  val description = if (showsLowHint) "$baseAria, $lowHint" else baseAria

  Box(
    modifier = modifier
      .alpha(if (count.isEmpty) 0.4f else 1f)
      .clip(RoundedCornerShape(24.dp))
      .background(Brush.verticalGradient(pileGradient(pile)))
      .clickable(enabled = !count.isEmpty, onClick = onClick)
      .semantics { contentDescription = description }
      .padding(20.dp),
    contentAlignment = Alignment.Center
  ) {
    Column(
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
      Text(
        text = label,
        color = pileText,
        fontSize = 26.sp,
        fontWeight = FontWeight.Bold
      )
      Text(
        text = "${count.remaining} / ${count.total}",
        color = pileText,
        fontSize = 18.sp
      )
      if (showsLowHint) {
        Text(
          text = lowHint,
          color = pileText,
          fontSize = 14.sp
        )
      }
    }
  }
}

@Composable
private fun EmptyPileNotice(label: String, onRestore: () -> Unit) {
  Column(
    modifier = Modifier.fillMaxWidth(),
    horizontalAlignment = Alignment.CenterHorizontally
  ) {
    Text(
      text = stringResource(R.string.home_pile_empty_allBanned, label),
      color = MaterialTheme.colorScheme.onSurfaceVariant,
      textAlign = TextAlign.Center,
      fontSize = 14.sp
    )
    TextButton(onClick = onRestore) {
      Text(stringResource(R.string.home_pile_empty_restore))
    }
  }
}