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

/** Dark is the app's own look and the default; Auto follows the system. */
@Serializable
enum class ThemeMode {
  @SerialName("dark")
  DARK,

  @SerialName("light")
  LIGHT,

  @SerialName("system")
  SYSTEM
}

@Serializable
data class Settings(
  val vibrations: Boolean = true,
  val sounds: Boolean = true,
  val theme: ThemeMode = ThemeMode.DARK,
  val tutorialSeen: Boolean = false
)

@Serializable
data class PlayerState(
  val bans: Map<String, Long> = emptyMap(),
  val history: List<HistoryEntry> = emptyList(),
  val settings: Settings = Settings()
)
