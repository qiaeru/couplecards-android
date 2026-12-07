package com.qiaeru.couplecards.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.qiaeru.couplecards.R

private val InterWeights = listOf(400, 500, 600, 700, 800, 900)

@OptIn(ExperimentalTextApi::class)
val Inter = FontFamily(
  InterWeights.map { w ->
    Font(
      R.font.inter_variable,
      weight = FontWeight(w),
      variationSettings = FontVariation.Settings(FontVariation.weight(w))
    )
  }
)

// The web sets Fraunces titles at optical size 60 and the italic descriptions
// at 14; a variable font only honors that through explicit axis settings.
@OptIn(ExperimentalTextApi::class)
private fun fraunces(weight: Int, opsz: Float) = Font(
  R.font.fraunces_variable,
  weight = FontWeight(weight),
  variationSettings = FontVariation.Settings(
    FontVariation.weight(weight),
    FontVariation.Setting("opsz", opsz)
  )
)

@OptIn(ExperimentalTextApi::class)
private fun frauncesItalic(weight: Int, opsz: Float) = Font(
  R.font.fraunces_italic_variable,
  weight = FontWeight(weight),
  style = FontStyle.Italic,
  variationSettings = FontVariation.Settings(
    FontVariation.weight(weight),
    FontVariation.Setting("opsz", opsz)
  )
)

/** Fraunces at the display optical size, for titles and the logo. */
val FrauncesDisplay = FontFamily(
  fraunces(400, 60f),
  fraunces(600, 60f),
  fraunces(700, 60f),
  fraunces(800, 60f),
  frauncesItalic(400, 60f),
  frauncesItalic(700, 60f)
)

/** Fraunces at the text optical size, for the italic card descriptions. */
val FrauncesText = FontFamily(
  fraunces(400, 14f),
  frauncesItalic(400, 14f)
)

private val Default = Typography()

val Typography = Typography(
  displayLarge = Default.displayLarge.copy(fontFamily = FrauncesDisplay),
  displayMedium = Default.displayMedium.copy(fontFamily = FrauncesDisplay),
  displaySmall = Default.displaySmall.copy(fontFamily = FrauncesDisplay),
  headlineLarge = Default.headlineLarge.copy(fontFamily = FrauncesDisplay, fontWeight = FontWeight.Bold),
  headlineMedium = Default.headlineMedium.copy(fontFamily = FrauncesDisplay, fontWeight = FontWeight.Bold),
  headlineSmall = Default.headlineSmall.copy(fontFamily = FrauncesDisplay, fontWeight = FontWeight.Bold),
  titleLarge = Default.titleLarge.copy(fontFamily = FrauncesDisplay, fontWeight = FontWeight.Bold),
  titleMedium = Default.titleMedium.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
  titleSmall = Default.titleSmall.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
  bodyLarge = TextStyle(
    fontFamily = Inter,
    fontWeight = FontWeight.Normal,
    fontSize = 16.sp,
    lineHeight = 24.sp,
    letterSpacing = 0.sp
  ),
  bodyMedium = Default.bodyMedium.copy(fontFamily = Inter, letterSpacing = 0.sp),
  bodySmall = Default.bodySmall.copy(fontFamily = Inter, letterSpacing = 0.sp),
  labelLarge = Default.labelLarge.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
  labelMedium = Default.labelMedium.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold),
  labelSmall = Default.labelSmall.copy(fontFamily = Inter, fontWeight = FontWeight.SemiBold)
)

/** The wordmark: Fraunces at its softest and most wonky, as on the web logo. */
@OptIn(ExperimentalTextApi::class)
val FrauncesLogo = FontFamily(
  Font(
    R.font.fraunces_variable,
    weight = FontWeight.Normal,
    variationSettings = FontVariation.Settings(
      FontVariation.weight(400),
      FontVariation.Setting("opsz", 144f),
      FontVariation.Setting("SOFT", 100f),
      FontVariation.Setting("WONK", 1f)
    )
  )
)
