package com.qiaeru.couplecards.ui.feedback

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.abs
import kotlin.math.roundToInt

class SoundSynthTest {

  @Test
  fun soundLengths() {
    // Latest voice end plus the 0.02 s tail, converted to samples.
    assertEquals(samples(0.005 + 0.08 + 0.12 + 0.02), SoundSynth.draw().size)
    assertEquals(samples(0.16 + 0.22 + 0.3 + 0.02), SoundSynth.reveal(false).size)
    assertEquals(samples(0.26 + 0.3 + 0.5 + 0.02), SoundSynth.reveal(true).size)
    assertTrue(SoundSynth.reveal(true).size > SoundSynth.reveal(false).size)
    assertEquals(samples(0.32 + 0.02), SoundSynth.ban().size)
    assertEquals(samples(0.24 + 0.02), SoundSynth.returned().size)
    assertEquals(samples(0.06 + 0.1 + 0.02), SoundSynth.redraw().size)
  }

  @Test
  fun samplesStayInRangeWithQuietEdges() {
    for (pcm in allSounds()) {
      for (sample in pcm) {
        assertTrue(sample >= Short.MIN_VALUE && sample <= Short.MAX_VALUE)
      }
      for (i in 0 until 10) {
        assertTrue(abs(pcm[i].toInt()) < 200)
        assertTrue(abs(pcm[pcm.size - 1 - i].toInt()) < 200)
      }
    }
  }

  @Test
  fun soundsAreNotSilent() {
    // Threshold from SoundSynth's voice peaks times the 0.35 master gain. redraw
    // tops out at 0.22 * 0.35 * 32767 ~= 2523, below the 3000 used elsewhere.
    assertNotSilent(SoundSynth.draw(), 3000)
    assertNotSilent(SoundSynth.reveal(false), 3000)
    assertNotSilent(SoundSynth.reveal(true), 3000)
    assertNotSilent(SoundSynth.ban(), 3000)
    assertNotSilent(SoundSynth.returned(), 3000)
    assertNotSilent(SoundSynth.redraw(), 2000)
  }

  @Test
  fun envelopePeaksNearAttackEnd() {
    val pcm = SoundSynth.render(
      listOf(Voice(freq = 440.0, attack = 0.01, decayEnd = 0.3, peak = 0.5, wave = Wave.SINE)),
    )
    val nearAttack = maxAbs(pcm, 0.005, 0.02)
    val nearEnd = maxAbs(pcm, 0.25, 0.3)
    assertTrue(nearAttack > nearEnd)
  }

  @Test
  fun glideRaisesFrequencyOverTime() {
    val pcm = SoundSynth.render(
      listOf(
        Voice(
          freq = 200.0,
          endFreq = 400.0,
          glideSeconds = 0.2,
          attack = 0.01,
          decayEnd = 5.0,
          peak = 0.5,
          wave = Wave.SINE,
        ),
      ),
    )
    val earlyCrossings = zeroCrossings(pcm, 0.0, 0.05)
    val lateCrossings = zeroCrossings(pcm, 0.15, 0.2)
    assertTrue(lateCrossings > earlyCrossings)
  }

  private fun allSounds(): List<ShortArray> = listOf(
    SoundSynth.draw(),
    SoundSynth.reveal(false),
    SoundSynth.reveal(true),
    SoundSynth.ban(),
    SoundSynth.returned(),
    SoundSynth.redraw(),
  )

  private fun assertNotSilent(pcm: ShortArray, minPeak: Int) {
    assertTrue(peak(pcm) > minPeak)
  }

  private fun samples(seconds: Double): Int = (seconds * SoundSynth.SAMPLE_RATE).roundToInt()

  private fun maxAbs(pcm: ShortArray, fromSeconds: Double, toSeconds: Double): Int =
    (pcm.indices
      .filter { it >= samples(fromSeconds) && it < samples(toSeconds) }
      .maxOf { abs(pcm[it].toInt()) })

  private fun peak(pcm: ShortArray): Int = pcm.maxOf { abs(it.toInt()) }

  private fun zeroCrossings(pcm: ShortArray, fromSeconds: Double, toSeconds: Double): Int {
    var crossings = 0
    var previous: Short? = null
    for (i in samples(fromSeconds) until samples(toSeconds)) {
      val current = pcm[i]
      if (current.toInt() != 0) {
        val before = previous
        if (before != null && (current > 0.toShort()) != (before > 0.toShort())) {
          crossings++
        }
        previous = current
      }
    }
    return crossings
  }
}