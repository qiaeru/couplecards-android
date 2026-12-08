package com.qiaeru.couplecards.ui.feedback

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager

object Haptics {

  /**
   * Plays [pattern], an alternating list of on/off durations in ms starting
   * with an on duration, like the legacy vibration pattern format.
   */
  fun vibrate(context: Context, pattern: LongArray) {
    val effect = if (pattern.size == 1) {
      VibrationEffect.createOneShot(pattern[0], VibrationEffect.DEFAULT_AMPLITUDE)
    } else {
      // Waveform format: leading 0 delay, then alternating on/off durations.
      VibrationEffect.createWaveform(longArrayOf(0L) + pattern, -1)
    }
    vibrator(context)?.vibrate(effect)
  }

  // getSystemService may return null: no vibration then, rather than a crash.
  private fun vibrator(context: Context): Vibrator? =
    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
      context.getSystemService(VibratorManager::class.java)?.defaultVibrator
    } else {
      @Suppress("DEPRECATION")
      context.getSystemService(Vibrator::class.java)
    }
}