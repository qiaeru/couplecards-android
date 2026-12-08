package com.qiaeru.couplecards.ui.common

import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalWindowInfo
import androidx.compose.ui.unit.DpSize
import com.qiaeru.couplecards.deck.FALLBACK_LOCALE

/** The window size in dp, the Compose stand-in for the web's viewport. */
@Composable
internal fun windowSize(): DpSize {
  val size = LocalWindowInfo.current.containerSize
  return with(LocalDensity.current) { DpSize(size.width.toDp(), size.height.toDp()) }
}

/** The web's height breakpoints for the draw screen: 740 and 620 px. */
internal enum class HeightClass { REGULAR, SHORT, TINY }

@Composable
internal fun heightClass(): HeightClass {
  val height = windowSize().height.value
  return when {
    height <= 620 -> HeightClass.TINY
    height <= 740 -> HeightClass.SHORT
    else -> HeightClass.REGULAR
  }
}

/** A phone on its side: the card takes the height and the buttons go beside it. */
@Composable
internal fun isShortLandscape(): Boolean {
  val size = windowSize()
  return size.height.value <= 620 && size.width > size.height
}

/** The language the cards are shown in: the app's first locale. */
@Composable
internal fun cardLanguage(): String {
  val locales = LocalConfiguration.current.locales
  return if (locales.isEmpty) FALLBACK_LOCALE else locales[0].language
}
