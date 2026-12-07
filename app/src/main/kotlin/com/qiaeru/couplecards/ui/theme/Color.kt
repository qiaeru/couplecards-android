package com.qiaeru.couplecards.ui.theme

import androidx.compose.ui.graphics.Color
import com.qiaeru.couplecards.deck.Pile

val backgroundTop = Color(0xFF0F0820)
val backgroundBottom = Color(0xFF1A0F35)

val surface = Color(0xFF261447)
val surfaceVariant = Color(0xFF2A1450)
val onBackground = Color(0xFFF7F2FF)
val onSurface = Color(0xFFF7F2FF)
val onSurfaceVariant = Color(0xFFD2C6EF)
val primary = Color(0xFFEC5A9E)
val onPrimary = Color(0xFF1A0730)
val secondary = Color(0xFFF49CC5)
val error = Color(0xFFFF6677)
val outline = Color(0xFFA89DCC)

// Dark text on top of the bright pile gradients.
val pileText = Color(0xFF1A0730)

val homePileGradient = listOf(Color(0xFFFF9A6C), Color(0xFFFF5E8E))
val outdoorPileGradient = listOf(Color(0xFF7AB8FF), Color(0xFF9B7AFF))

fun pileGradient(pile: Pile): List<Color> = when (pile) {
  Pile.HOME -> homePileGradient
  Pile.OUTDOOR -> outdoorPileGradient
}
val ink = Color(0xFF140A24)
val gold = Color(0xFFFFD37A)
val goldPale = Color(0xFFFFE2AD)
val violet = Color(0xFF9B7AFF)
val accent2 = Color(0xFFF49CC5)
val foil4 = Color(0xFFB3F5C5)
val danger = Color(0xFFFF6680)
val success = Color(0xFF4EE09A)
val cardTitle = Color(0xFFFFF7E2)
val cardText = Color(0xFFE8DCFF)

val cardHome = listOf(Color(0xFF5A1A3A), Color(0xFF2A0A28), Color(0xFF3E0F30))
val cardOutdoor = listOf(Color(0xFF1C2D66), Color(0xFF0C1236), Color(0xFF181E50))
val cardFoil = listOf(Color(0xFF2A1A4A), Color(0xFF12082C), Color(0xFF1A0F3A))

/** The light the reveal casts around the card, per pile. */
fun pileGlow(pile: Pile): Color = when (pile) {
  Pile.HOME -> Color(0xFFFFB47A)
  Pile.OUTDOOR -> Color(0xFF8AB4FF)
}
