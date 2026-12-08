package com.qiaeru.couplecards.ui.feedback

import android.provider.Settings
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.compose.animation.core.CubicBezierEasing

/**
 * True when the user turned animations off (Settings > Accessibility >
 * Remove animations, or the developer animator scale at 0). The reveal then
 * skips straight to the card, like `prefers-reduced-motion` on the web.
 */
@Composable
fun rememberReducedMotion(): Boolean {
  val context = LocalContext.current
  return remember(context) {
    Settings.Global.getFloat(context.contentResolver, Settings.Global.ANIMATOR_DURATION_SCALE, 1f) == 0f
  }
}

/** Phones with four cores or fewer get half the particles, as on the web. */
val isLowEndDevice: Boolean by lazy { Runtime.getRuntime().availableProcessors() <= 4 }

/** The web's CSS `ease-in-out`, shared by every animation that copies one. */
internal val CssEaseInOut = CubicBezierEasing(0.42f, 0f, 0.58f, 1f)
