package com.qiaeru.couplecards.ui.draw

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.FALLBACK_LOCALE
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.deck.ResolvedText
import com.qiaeru.couplecards.deck.emojiOrDefault
import com.qiaeru.couplecards.deck.textFor
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.feedback.Haptics
import com.qiaeru.couplecards.ui.pileLabel
import com.qiaeru.couplecards.ui.theme.pileGradient

private val BanPattern = longArrayOf(20, 40, 20)
private val ReturnPattern = longArrayOf(25)
private val RedrawPattern = longArrayOf(15)

@Composable
fun DrawScreen(
  pile: Pile,
  viewModel: GameViewModel,
  onExit: () -> Unit
) {
  val currentCard by viewModel.currentCard.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val view = LocalView.current
  val configuration = LocalConfiguration.current
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val vibrationsEnabled = uiState.playerState.settings.vibrations

  DisposableEffect(view) {
    view.keepScreenOn = true
    onDispose { view.keepScreenOn = false }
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
  val locales = configuration.locales
  val localeCode = if (locales.size() > 0) locales[0].language else null
  val text = card.textFor(localeCode ?: FALLBACK_LOCALE)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .padding(24.dp)
  ) {
    Column(
      modifier = Modifier.align(Alignment.Center),
      horizontalAlignment = Alignment.CenterHorizontally,
      verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
      CardFace(
        card = card,
        label = pileLabel(pile),
        text = text
      )
      Row(
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically
      ) {
        Button(
          onClick = {
            if (vibrationsEnabled) Haptics.vibrate(context, BanPattern)
            viewModel.banCurrent()
            onExit()
          }
        ) {
          Text(stringResource(R.string.draw_action_ban))
        }
        FilledTonalIconButton(
          onClick = {
            if (vibrationsEnabled) Haptics.vibrate(context, RedrawPattern)
            viewModel.redraw()
          },
          shape = CircleShape
        ) {
          Icon(
            painter = painterResource(R.drawable.ic_redraw),
            contentDescription = stringResource(R.string.draw_action_redraw)
          )
        }
        Button(
          onClick = {
            if (vibrationsEnabled) Haptics.vibrate(context, ReturnPattern)
            viewModel.returnCurrent()
            onExit()
          }
        ) {
          Text(stringResource(R.string.draw_action_return))
        }
      }
    }
  }
}

@Composable
private fun CardFace(card: Card, label: String, text: ResolvedText) {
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