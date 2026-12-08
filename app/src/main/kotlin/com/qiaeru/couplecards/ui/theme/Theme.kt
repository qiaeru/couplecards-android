package com.qiaeru.couplecards.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import com.qiaeru.couplecards.state.ThemeMode

private val DarkColorScheme = darkColorScheme(
  primary = primary,
  onPrimary = onPrimary,
  secondary = secondary,
  background = backgroundTop,
  onBackground = onBackground,
  surface = surface,
  onSurface = onSurface,
  surfaceVariant = surfaceVariant,
  onSurfaceVariant = onSurfaceVariant,
  error = error,
  outline = outline
)

private val LightColorScheme = lightColorScheme(
  primary = LightColors.accentText,
  onPrimary = LightColors.chrome,
  secondary = secondary,
  background = LightColors.backgroundTop,
  onBackground = LightColors.text,
  surface = LightColors.chrome,
  onSurface = LightColors.text,
  surfaceVariant = LightColors.backgroundGlow,
  onSurfaceVariant = LightColors.textSoft,
  error = LightColors.danger,
  outline = LightColors.textMuted
)

/** Whether [mode] resolves to the light palette right now. */
@Composable
@ReadOnlyComposable
fun ThemeMode.isLight(): Boolean = when (this) {
  ThemeMode.DARK -> false
  ThemeMode.LIGHT -> true
  ThemeMode.SYSTEM -> !isSystemInDarkTheme()
}

@Composable
fun CouplecardsTheme(mode: ThemeMode = ThemeMode.DARK, content: @Composable () -> Unit) {
  val light = mode.isLight()
  CompositionLocalProvider(LocalAppColors provides if (light) LightColors else DarkColors) {
    MaterialTheme(
      colorScheme = if (light) LightColorScheme else DarkColorScheme,
      typography = Typography,
      content = content
    )
  }
}

/** The dark palette whatever the theme: the draw and preview screens. */
@Composable
fun DarkStage(content: @Composable () -> Unit) {
  CompositionLocalProvider(LocalAppColors provides DarkColors) {
    MaterialTheme(colorScheme = DarkColorScheme, typography = Typography, content = content)
  }
}

/** The palette of the current theme. */
val appColors: AppColors
  @Composable
  @ReadOnlyComposable
  get() = LocalAppColors.current
