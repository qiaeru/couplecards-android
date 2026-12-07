package com.qiaeru.couplecards.ui.feedback

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.os.Handler
import android.os.Looper
import java.util.concurrent.Executors

/**
 * Plays the synthesized sound effects once, lazily, on a background thread.
 * Callers decide whether sounds are enabled via `Settings.sounds`; this
 * object does not read settings.
 */
object Sounds {

  private val executor = Executors.newSingleThreadExecutor()
  private val handler = Handler(Looper.getMainLooper())

  private val drawPcm by lazy { SoundSynth.draw() }
  private val revealPcm by lazy { SoundSynth.reveal(false) }
  private val revealFoilPcm by lazy { SoundSynth.reveal(true) }
  private val banPcm by lazy { SoundSynth.ban() }
  private val returnedPcm by lazy { SoundSynth.returned() }
  private val redrawPcm by lazy { SoundSynth.redraw() }

  fun draw() = schedule { play(drawPcm) }

  fun reveal(foil: Boolean) = schedule { play(if (foil) revealFoilPcm else revealPcm) }

  fun ban() = schedule { play(banPcm) }

  fun returned() = schedule { play(returnedPcm) }

  fun redraw() = schedule { play(redrawPcm) }

  private fun schedule(action: () -> Unit) {
    // Rendering and track creation must not block the UI thread. A sound
    // effect is best effort: it must never crash the app, so any failure
    // (no audio device, emulator without audio) is ignored.
    executor.execute { runCatching(action) }
  }

  private fun play(pcm: ShortArray) {
    // One static track per play so several sounds can overlap.
    val track = AudioTrack.Builder()
      .setAudioAttributes(
        AudioAttributes.Builder()
          .setUsage(AudioAttributes.USAGE_GAME)
          .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
          .build(),
      )
      .setAudioFormat(
        AudioFormat.Builder()
          .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
          .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
          .setSampleRate(SoundSynth.SAMPLE_RATE)
          .build(),
      )
      .setBufferSizeInBytes(pcm.size * 2)
      .setTransferMode(AudioTrack.MODE_STATIC)
      .build()
    try {
      track.write(pcm, 0, pcm.size)
      track.play()
    } catch (e: RuntimeException) {
      track.release()
      return
    }
    val durationMs = pcm.size.toLong() * 1000L / SoundSynth.SAMPLE_RATE
    handler.postDelayed({ track.release() }, durationMs + 100)
  }
}