package com.qiaeru.couplecards.ui.preview

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.qiaeru.couplecards.R
import com.qiaeru.couplecards.deck.textFor
import com.qiaeru.couplecards.ui.GameViewModel
import com.qiaeru.couplecards.ui.common.HeightClass
import com.qiaeru.couplecards.ui.common.Logo
import com.qiaeru.couplecards.ui.common.cardLanguage
import com.qiaeru.couplecards.ui.common.heightClass
import com.qiaeru.couplecards.ui.common.isShortLandscape
import com.qiaeru.couplecards.ui.draw.ActionButton
import com.qiaeru.couplecards.ui.draw.ActionStyle
import com.qiaeru.couplecards.ui.draw.CardStage
import com.qiaeru.couplecards.ui.draw.drawBackdrop
import com.qiaeru.couplecards.ui.feedback.Haptics
import com.qiaeru.couplecards.ui.feedback.Sounds
import com.qiaeru.couplecards.ui.pileLabel
import kotlinx.coroutines.flow.filter
import kotlinx.coroutines.flow.first

private val BanPattern = longArrayOf(20, 40, 20)
private val RestorePattern = longArrayOf(25)

@Composable
fun PreviewScreen(
  cardId: String,
  viewModel: GameViewModel,
  onExit: () -> Unit,
  showSnackbar: (message: String, actionLabel: String?, onAction: () -> Unit) -> Unit
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()
  val context = LocalContext.current
  val vibrationsEnabled = uiState.playerState.settings.vibrations
  val soundsEnabled = uiState.playerState.settings.sounds

  // Like the web app, a card unknown to the deck or never drawn can never be
  // previewed: leave right away.
  LaunchedEffect(cardId) {
    viewModel.uiState.filter { it.loaded }.first().let { state ->
      val known = cardId in state.cardsById
      val discovered = state.playerState.history.any { it.cardId == cardId }
      if (!known || !discovered) {
        onExit()
      }
    }
  }

  val card = uiState.cardsById[cardId] ?: return
  val banned = cardId in uiState.bannedIds
  val text = card.textFor(cardLanguage())
  val bannedMessage = stringResource(R.string.collection_toast_banned)
  val restoredMessage = stringResource(R.string.collection_toast_restored)
  val undoActionLabel = stringResource(R.string.common_undo)

  Box(
    modifier = Modifier
      .fillMaxSize()
      .background(drawBackdrop)
      .windowInsetsPadding(WindowInsets.safeDrawing)
  ) {
    val landscape = isShortLandscape()
    val compact = heightClass() != HeightClass.REGULAR
    val stage: @Composable (Modifier) -> Unit = { stageModifier ->
      CardStage(
        card = card,
        label = pileLabel(card.pile),
        text = text,
        animateReveal = false,
        swipeEnabled = false,
        modifier = stageModifier
      )
    }
    val actions: @Composable (Modifier) -> Unit = { actionsModifier ->
      Column(
        modifier = actionsModifier.widthIn(max = 300.dp).fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(if (compact) 6.dp else 8.dp)
      ) {
        if (banned) {
          ActionButton(
            text = stringResource(R.string.collection_action_unban),
            style = ActionStyle.SUCCESS,
            modifier = Modifier.fillMaxWidth(),
            compact = compact,
            onClick = {
              if (vibrationsEnabled) Haptics.vibrate(context, RestorePattern)
              if (soundsEnabled) Sounds.returned()
              viewModel.unbanCard(cardId)
              showSnackbar(restoredMessage, null) {}
            }
          )
        } else {
          ActionButton(
            text = stringResource(R.string.collection_action_ban),
            style = ActionStyle.DANGER,
            modifier = Modifier.fillMaxWidth(),
            compact = compact,
            onClick = {
              if (vibrationsEnabled) Haptics.vibrate(context, BanPattern)
              if (soundsEnabled) Sounds.ban()
              viewModel.banCard(cardId)
              showSnackbar(bannedMessage, undoActionLabel) { viewModel.unbanCard(cardId) }
            }
          )
        }
        ActionButton(
          text = stringResource(R.string.draw_action_close),
          style = ActionStyle.PRIMARY,
          modifier = Modifier.fillMaxWidth(),
          compact = compact,
          onClick = onExit
        )
      }
    }
    if (landscape) {
      Row(
        modifier = Modifier.fillMaxSize().padding(horizontal = 24.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(32.dp)
      ) {
        stage(Modifier.weight(1f))
        actions(Modifier.width(220.dp))
      }
    } else {
      Logo(
        modifier = Modifier
          .align(Alignment.TopCenter)
          .padding(top = if (compact) 12.dp else 20.dp)
      )
      stage(Modifier.padding(bottom = if (compact) 56.dp else 68.dp))
      actions(
        Modifier
          .align(Alignment.BottomCenter)
          .padding(start = 16.dp, end = 16.dp, bottom = if (compact) 12.dp else 20.dp)
      )
    }
  }
}
