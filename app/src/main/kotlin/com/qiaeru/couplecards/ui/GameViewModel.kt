package com.qiaeru.couplecards.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.qiaeru.couplecards.AppContainer
import com.qiaeru.couplecards.deck.Card
import com.qiaeru.couplecards.deck.Pile
import com.qiaeru.couplecards.draw.PileCount
import com.qiaeru.couplecards.draw.drawCard
import com.qiaeru.couplecards.draw.pileCounts
import com.qiaeru.couplecards.draw.recentCardIds
import com.qiaeru.couplecards.state.HistoryAction
import com.qiaeru.couplecards.state.PlayerState
import com.qiaeru.couplecards.state.PlayerStateRepository
import com.qiaeru.couplecards.ui.collection.CollectionFilter
import com.qiaeru.couplecards.ui.history.HistoryFilter
import kotlin.random.Random
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.launch

sealed interface UndoEvent {
  data class Returned(val entryId: String) : UndoEvent
  data class Banned(val cardId: String, val entryId: String) : UndoEvent
}

class GameViewModel(
  private val deck: List<Card>,
  private val repository: PlayerStateRepository,
  private val random: Random = Random.Default
) : ViewModel() {

  data class GameUiState(
    val cards: List<Card>,
    val playerState: PlayerState,
    val loaded: Boolean
  ) {
    val bannedIds: Set<String> get() = playerState.bans.keys
    val cardsById: Map<String, Card> get() = cards.associateBy { it.id }
    val pileCounts: Map<Pile, PileCount> get() = pileCounts(cards, bannedIds)
  }

  // Null until the stored state has been read once: drawing from an empty
  // default state could hand out a banned card right after launch.
  private val latestState = MutableStateFlow<PlayerState?>(null)
  private val undoChannel = Channel<UndoEvent>(Channel.UNLIMITED)

  private val mutableCurrentCard = MutableStateFlow<Card?>(null)
  val currentCard: StateFlow<Card?> = mutableCurrentCard

  // Kept here so the filters survive leaving a tab and coming back.
  private val mutableHistoryFilter = MutableStateFlow(HistoryFilter.ALL)
  val historyFilter: StateFlow<HistoryFilter> = mutableHistoryFilter

  private val mutableCollectionFilter = MutableStateFlow(CollectionFilter.ALL)
  val collectionFilter: StateFlow<CollectionFilter> = mutableCollectionFilter

  val undoEvents: Flow<UndoEvent> = undoChannel.receiveAsFlow()

  val uiState: StateFlow<GameUiState> = latestState
    .map { GameUiState(cards = deck, playerState = it ?: PlayerState(), loaded = it != null) }
    .stateIn(
      scope = viewModelScope,
      started = SharingStarted.WhileSubscribed(5_000),
      initialValue = GameUiState(cards = deck, playerState = PlayerState(), loaded = false)
    )

  init {
    viewModelScope.launch {
      repository.state.collect { latestState.value = it }
    }
  }

  fun startDraw(pile: Pile): Boolean {
    val state = latestState.value ?: return false
    return drawFrom(state, pile)
  }

  private fun drawFrom(state: PlayerState, pile: Pile): Boolean {
    val recentIds = recentCardIds(pile, state.history, deck.associateBy { it.id })
    val card = drawCard(pile, deck, state.bans.keys, recentIds, random) ?: return false
    mutableCurrentCard.value = card
    return true
  }

  fun returnCurrent() {
    val card = mutableCurrentCard.value ?: return
    mutableCurrentCard.value = null
    viewModelScope.launch {
      val entry = repository.addHistory(card.id, HistoryAction.RETURNED)
      undoChannel.trySend(UndoEvent.Returned(entry.id))
    }
  }

  fun banCurrent() {
    val card = mutableCurrentCard.value ?: return
    mutableCurrentCard.value = null
    viewModelScope.launch {
      repository.ban(card.id)
      val entry = repository.addHistory(card.id, HistoryAction.BANNED)
      undoChannel.trySend(UndoEvent.Banned(card.id, entry.id))
    }
  }

  fun redraw() {
    val card = mutableCurrentCard.value ?: return
    viewModelScope.launch {
      repository.addHistory(card.id, HistoryAction.RETURNED)
      // Read the store again rather than latestState, which may not have seen
      // the entry just written: the returned card must count as recent. The
      // current card stays on screen until the replacement is drawn.
      drawFrom(repository.state.first(), card.pile)
    }
  }

  fun undo(event: UndoEvent) {
    viewModelScope.launch {
      when (event) {
        is UndoEvent.Returned -> repository.removeHistory(event.entryId)
        is UndoEvent.Banned -> {
          repository.unban(event.cardId)
          repository.removeHistory(event.entryId)
        }
      }
    }
  }

  fun clearCurrentCard() {
    mutableCurrentCard.value = null
  }

  fun setHistoryFilter(filter: HistoryFilter) {
    mutableHistoryFilter.value = filter
  }

  fun setCollectionFilter(filter: CollectionFilter) {
    mutableCollectionFilter.value = filter
  }

  fun setVibrations(enabled: Boolean) {
    viewModelScope.launch {
      repository.setVibrations(enabled)
    }
  }

  fun setSounds(enabled: Boolean) {
    viewModelScope.launch {
      repository.setSounds(enabled)
    }
  }

  fun resetData() {
    viewModelScope.launch {
      repository.resetData()
    }
  }

  // Preview ban and restore never write a history entry, like the web app.
  fun banCard(cardId: String) {
    viewModelScope.launch {
      repository.ban(cardId)
    }
  }

  fun unbanCard(cardId: String) {
    viewModelScope.launch {
      repository.unban(cardId)
    }
  }

  class Factory(private val container: AppContainer) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
      require(modelClass.isAssignableFrom(GameViewModel::class.java)) {
        "Cannot create a $modelClass from the app container"
      }
      @Suppress("UNCHECKED_CAST")
      return GameViewModel(container.deck, container.playerStateRepository) as T
    }
  }
}
