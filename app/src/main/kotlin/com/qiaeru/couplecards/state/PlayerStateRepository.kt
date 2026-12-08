package com.qiaeru.couplecards.state

import androidx.datastore.core.DataStore
import kotlinx.coroutines.flow.Flow

class PlayerStateRepository(
  private val dataStore: DataStore<PlayerState>,
  private val clock: () -> Long = System::currentTimeMillis,
  private val newId: () -> String = { java.util.UUID.randomUUID().toString() }
) {

  val state: Flow<PlayerState> = dataStore.data

  suspend fun ban(cardId: String) {
    dataStore.updateData { state ->
      if (cardId in state.bans) state else state.copy(bans = state.bans + (cardId to clock()))
    }
  }

  suspend fun unban(cardId: String) {
    dataStore.updateData { state ->
      state.copy(bans = state.bans - cardId)
    }
  }

  suspend fun addHistory(cardId: String, action: HistoryAction): HistoryEntry {
    val entry = HistoryEntry(id = newId(), cardId = cardId, action = action, drawnAt = clock())
    dataStore.updateData { state ->
      state.copy(history = (listOf(entry) + state.history).take(HISTORY_CAP))
    }
    return entry
  }

  suspend fun removeHistory(entryId: String) {
    dataStore.updateData { state ->
      state.copy(history = state.history.filterNot { it.id == entryId })
    }
  }

  suspend fun setVibrations(enabled: Boolean) {
    dataStore.updateData { state ->
      state.copy(settings = state.settings.copy(vibrations = enabled))
    }
  }

  suspend fun setSounds(enabled: Boolean) {
    dataStore.updateData { state ->
      state.copy(settings = state.settings.copy(sounds = enabled))
    }
  }

  suspend fun setTheme(theme: ThemeMode) {
    dataStore.updateData { state ->
      state.copy(settings = state.settings.copy(theme = theme))
    }
  }

  suspend fun setTutorialSeen() {
    dataStore.updateData { state ->
      state.copy(settings = state.settings.copy(tutorialSeen = true))
    }
  }

  suspend fun resetData() {
    dataStore.updateData { state ->
      state.copy(bans = emptyMap(), history = emptyList())
    }
  }
}
