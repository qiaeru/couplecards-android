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