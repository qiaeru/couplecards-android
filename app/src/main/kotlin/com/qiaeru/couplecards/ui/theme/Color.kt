package com.qiaeru.couplecards.ui.theme

import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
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

/**
 * The cards and piles of a theme: candlelit velvet in the dark one, ivory
 * paper tinted by the pile in the light one, like the web's card tokens.
 */
@Immutable
class CardPalette(
  val home: List<Color>,
  val outdoor: List<Color>,
  val foil: List<Color>,
  val title: Color,
  val text: Color,
  // Lines and lettering on a card; glows keep the bright [gold].
  val gold: Color,
  // Shadows and inner shading: black on the dark page, a soft plum on the
  // light one, where black reads as dirt. Use [shade].
  val shadeColor: Color,
  val shadeScale: Float,
  // The band between the two gold rings of a face.
  val rim: Color,
  // The veil over the bright pile colors: ink on the dark page, white on
  // the light one. Use [veil].
  val veilColor: Color,
  val veilScale: Float,
  val pileInk: Color,
  val pileChip: Color,
  val liner: Color,
  val locked: Color,
  val lockedMark: Color,
  val stageEdge: Color,
  val dust: List<Color>,
  val grainAlpha: Float
) {
  fun shade(alpha: Float) = shadeColor.copy(alpha = alpha * shadeScale)
  fun veil(alpha: Float) = veilColor.copy(alpha = alpha * veilScale)
}

val DarkCards = CardPalette(
  home = cardHome,
  outdoor = cardOutdoor,
  foil = cardFoil,
  title = cardTitle,
  text = cardText,
  gold = gold,
  shadeColor = Color.Black,
  shadeScale = 1f,
  rim = Color.Black.copy(alpha = 0.55f),
  veilColor = ink,
  veilScale = 1f,
  pileInk = Color.White,
  pileChip = Color.Black.copy(alpha = 0.28f),
  liner = Color.White.copy(alpha = 0.35f),
  locked = ink,
  lockedMark = Color.White.copy(alpha = 0.4f),
  stageEdge = ink,
  dust = listOf(Color(0xFFFFE2AD), Color(0xFFFFD3E4), Color(0xFFFFF3D6), Color(0xFFFFCF8F), Color(0xFFF7E6FF)),
  grainAlpha = 1f
)

// Text on these faces keeps at least 4.5:1, the old gold included.
val LightCards = CardPalette(
  home = listOf(Color(0xFFFFF4EC), Color(0xFFFDE6DE), Color(0xFFFBE2E2)),
  outdoor = listOf(Color(0xFFF3F4FF), Color(0xFFE6E9FB), Color(0xFFECE6FB)),
  foil = listOf(Color(0xFFFFF8FD), Color(0xFFF2EAF9), Color(0xFFF8F0FF)),
  title = Color(0xFF2B1638),
  text = Color(0xFF47305A),
  gold = Color(0xFF8A5A10),
  shadeColor = Color(0xFF6B2D5C),
  shadeScale = 0.42f,
  rim = Color.White.copy(alpha = 0.7f),
  veilColor = Color.White,
  veilScale = 0.5f,
  pileInk = Color(0xFF2B1638),
  pileChip = Color.White.copy(alpha = 0.62f),
  liner = Color(0xFF2B1638).copy(alpha = 0.3f),
  locked = Color(0xFFEFDEEB),
  lockedMark = Color(0xFF2B1638).copy(alpha = 0.55f),
  stageEdge = Color(0xFFECD2E3),
  // The pale dust vanishes on the light page: deeper golds and pinks.
  dust = listOf(Color(0xFFF0B545), Color(0xFFF08BB4), Color(0xFFE9A23B), Color(0xFFD68FD6), Color(0xFFF5C46A)),
  grainAlpha = 0.35f
)

/**
 * The colors that change with the theme: the page, the tiles, the text, the
 * chrome (navigation, toasts, dialogs) and the [cards].
 */
@Immutable
class AppColors(
  val isLight: Boolean,
  val backgroundTop: Color,
  val backgroundBottom: Color,
  val backgroundGlow: Color,
  val text: Color,
  val textSoft: Color,
  val textMuted: Color,
  val surface: Color,
  // Opaque, for the dialogs that sit over a dimmed screen.
  val surfaceSolid: Color,
  val surfaceBorder: Color,
  val chrome: Color,
  val accentText: Color,
  val danger: Color,
  val dangerBright: Color,
  val successBright: Color,
  // Washes and hairlines over the page: light on dark, dark on light.
  val wash: Color,
  val shadowAlpha: Float,
  val cards: CardPalette
)

val DarkColors = AppColors(
  isLight = false,
  backgroundTop = backgroundTop,
  backgroundBottom = backgroundBottom,
  backgroundGlow = surfaceVariant,
  text = Color(0xFFF7F2FF),
  textSoft = Color(0xFFD2C6EF),
  textMuted = Color(0xFFA89DCC),
  surface = Color(0xFF321E54).copy(alpha = 0.72f),
  surfaceSolid = surface,
  surfaceBorder = Color.White.copy(alpha = 0.16f),
  chrome = ink,
  accentText = primary,
  danger = Color(0xFFFF6677),
  dangerBright = Color(0xFFFF6680),
  successBright = Color(0xFF4EE09A),
  wash = Color.White,
  shadowAlpha = 1f,
  cards = DarkCards
)

// A blush paper rather than a white sheet. Text colors keep at least 4.5:1
// on the tiles.
val LightColors = AppColors(
  isLight = true,
  backgroundTop = Color(0xFFFFF4F7),
  backgroundBottom = Color(0xFFF5E4F0),
  backgroundGlow = Color(0xFFF0D3E6),
  text = Color(0xFF2B1638),
  textSoft = Color(0xFF574068),
  textMuted = Color(0xFF7A6390),
  surface = Color.White.copy(alpha = 0.7f),
  surfaceSolid = Color(0xFFFFFAFC),
  surfaceBorder = Color(0xFF2B1638).copy(alpha = 0.12f),
  chrome = Color(0xFFFFF9FC),
  accentText = Color(0xFFC2357A),
  danger = Color(0xFFCC3350),
  dangerBright = Color(0xFFCC3350),
  successBright = Color(0xFF16875A),
  wash = Color(0xFF2B1638),
  shadowAlpha = 0.35f,
  cards = LightCards
)

val LocalAppColors = staticCompositionLocalOf { DarkColors }
