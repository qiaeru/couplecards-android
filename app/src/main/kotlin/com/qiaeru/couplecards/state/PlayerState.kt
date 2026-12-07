package com.qiaeru.couplecards.state

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable

const val HISTORY_CAP = 500

@Serializable
enum class HistoryAction {
  @SerialName("returned")
  RETURNED,

  @SerialName("banned")
  BANNED
}

@Serializable
data class HistoryEntry(
  val id: String,
  val cardId: String,
  val action: HistoryAction,
  val drawnAt: Long
)

@Serializable
data class Settings(
  val vibrations: Boolean = true,
  val sounds: Boolean = true
)

@Serializable
data class PlayerState(
  val bans: Map<String, Long> = emptyMap(),
  val history: List<HistoryEntry> = emptyList(),
  val settings: Settings = Settings()
)
