package com.qiaeru.couplecards.ui.feedback

import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.roundToInt
import kotlin.math.sin

enum class Wave { SINE, TRIANGLE, SQUARE, SAWTOOTH }

data class Voice(
  val freq: Double,
  val endFreq: Double = freq, // for a pitch glide; exponential ramp from freq to endFreq over glideSeconds
  val glideSeconds: Double = 0.0,
  val start: Double = 0.0, // seconds from the start of the sound
  val attack: Double,
  val decayEnd: Double, // seconds after start when the gain reaches 0.0001
  val peak: Double,
  val wave: Wave,
)

/**
 * Synthesizes the app's short sound effects as 16-bit PCM, porting the Web
 * Audio effects of the web app. Pure Kotlin (no Android imports) so it is
 * unit-testable on the JVM.
 */
object SoundSynth {

  const val SAMPLE_RATE = 44_100

  private const val MASTER_GAIN = 0.35

  // Same floor as the web app's exponentialRampToValueAtTime, which cannot
  // ramp to or from a zero gain.
  private const val ENVELOPE_FLOOR = 0.0001

  private const val TAIL_SECONDS = 0.02

  fun draw(): ShortArray = render(
    listOf(
      Voice(freq = 180.0, attack = 0.003, decayEnd = 0.05 + 0.1, peak = 0.55, wave = Wave.TRIANGLE),
      Voice(freq = 90.0, start = 0.005, attack = 0.005, decayEnd = 0.08 + 0.12, peak = 0.35, wave = Wave.SINE),
    ),
  )

  fun reveal(foil: Boolean): ShortArray {
    val base = if (foil) 392.0 else 329.63
    val third = base * 1.25
    val fifth = base * 1.5
    val voices = mutableListOf(
      Voice(freq = base, attack = 0.01, decayEnd = 0.18 + 0.22, peak = 0.45, wave = Wave.TRIANGLE),
      Voice(freq = third, start = 0.08, attack = 0.01, decayEnd = 0.18 + 0.22, peak = 0.4, wave = Wave.TRIANGLE),
      Voice(freq = fifth, start = 0.16, attack = 0.01, decayEnd = 0.22 + 0.3, peak = 0.38, wave = Wave.TRIANGLE),
    )
    if (foil) {
      voices += Voice(freq = fifth * 2, start = 0.2, attack = 0.02, decayEnd = 0.35 + 0.45, peak = 0.18, wave = Wave.SINE)
      voices += Voice(freq = fifth * 3, start = 0.26, attack = 0.03, decayEnd = 0.3 + 0.5, peak = 0.1, wave = Wave.SINE)
    }
    return render(voices)
  }

  fun ban(): ShortArray = render(
    listOf(
      Voice(freq = 340.0, endFreq = 110.0, glideSeconds = 0.28, attack = 0.01, decayEnd = 0.32, peak = 0.32, wave = Wave.SAWTOOTH),
    ),
  )

  fun returned(): ShortArray = render(
    listOf(
      Voice(freq = 260.0, endFreq = 420.0, glideSeconds = 0.2, attack = 0.01, decayEnd = 0.24, peak = 0.35, wave = Wave.SINE),
    ),
  )

  fun redraw(): ShortArray = render(
    listOf(
      Voice(freq = 520.0, attack = 0.004, decayEnd = 0.06 + 0.1, peak = 0.22, wave = Wave.SQUARE),
    ),
  )

  fun render(voices: List<Voice>): ShortArray {
    val length = ((voices.maxOf { it.start + it.decayEnd } + TAIL_SECONDS) * SAMPLE_RATE).roundToInt()
    val mix = DoubleArray(length)
    for (voice in voices) {
      renderVoice(voice, mix)
    }
    return ShortArray(length) { i ->
      val sample = (mix[i] * MASTER_GAIN).coerceIn(-1.0, 1.0)
      (sample * 32767).toInt().toShort()
    }
  }

  private fun renderVoice(voice: Voice, mix: DoubleArray) {
    val firstSample = (voice.start * SAMPLE_RATE).roundToInt()
    val endSample = minOf(mix.size, ((voice.start + voice.decayEnd) * SAMPLE_RATE).roundToInt() + 1)
    var phase = 0.0
    for (i in firstSample until endSample) {
      val time = i / SAMPLE_RATE.toDouble()
      val elapsed = time - voice.start
      mix[i] += envelopeAt(voice, time) * oscillator(phase, voice.wave)
      // Accumulating the phase keeps glides click-free.
      phase += frequencyAt(voice, elapsed) / SAMPLE_RATE
      if (phase >= 1.0) {
        phase -= 1.0
      }
    }
  }

  private fun frequencyAt(voice: Voice, elapsed: Double): Double {
    if (voice.glideSeconds <= 0.0 || elapsed >= voice.glideSeconds) {
      return voice.endFreq
    }
    return voice.freq * (voice.endFreq / voice.freq).pow(elapsed / voice.glideSeconds)
  }

  private fun envelopeAt(voice: Voice, time: Double): Double {
    val start = voice.start
    val end = start + voice.decayEnd
    if (time < start || time > end) {
      return 0.0
    }
    val attackEnd = start + voice.attack
    if (time <= attackEnd) {
      return ENVELOPE_FLOOR * (voice.peak / ENVELOPE_FLOOR).pow((time - start) / voice.attack)
    }
    return voice.peak * (ENVELOPE_FLOOR / voice.peak).pow((time - attackEnd) / (end - attackEnd))
  }

  private fun oscillator(phase: Double, wave: Wave): Double = when (wave) {
    Wave.SINE -> sin(2.0 * PI * phase)
    Wave.TRIANGLE -> 1.0 - 4.0 * abs(phase - 0.5)
    Wave.SQUARE -> if (phase < 0.5) 1.0 else -1.0
    Wave.SAWTOOTH -> 2.0 * phase - 1.0
  }
}