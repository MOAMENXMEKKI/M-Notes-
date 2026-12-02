package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import java.util.concurrent.Executors
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object NavigationSoundPlayer {
  private val executor = Executors.newSingleThreadExecutor()

  private val navigateSamples: ShortArray by lazy {
    synthesizeSweep(startHz = 540.0, endHz = 820.0, durationMs = 34, amplitude = 0.28)
  }

  private val toggleSamples: ShortArray by lazy {
    synthesizeSweep(startHz = 680.0, endHz = 960.0, durationMs = 28, amplitude = 0.25)
  }

  private val reorderSamples: ShortArray by lazy {
    synthesizeSweep(startHz = 420.0, endHz = 560.0, durationMs = 22, amplitude = 0.22)
  }

  fun playNavigate(enabled: Boolean) {
    if (!enabled) return
    playSamples(navigateSamples)
  }

  fun playToggle(enabled: Boolean) {
    if (!enabled) return
    playSamples(toggleSamples)
  }

  fun playReorder(enabled: Boolean) {
    if (!enabled) return
    playSamples(reorderSamples)
  }

  private fun playSamples(samples: ShortArray) {
    executor.execute {
      runCatching {
        val sampleRate = 44_100
        val bufferBytes = samples.size * 2
        val track =
          AudioTrack.Builder()
            .setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            )
            .setAudioFormat(
              AudioFormat.Builder()
                .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                .setSampleRate(sampleRate)
                .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                .build()
            )
            .setBufferSizeInBytes(bufferBytes)
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(samples, 0, samples.size)
        track.play()
        Thread.sleep(45L)
        track.stop()
        track.release()
      }
    }
  }

  private fun synthesizeSweep(
    startHz: Double,
    endHz: Double,
    durationMs: Int,
    amplitude: Double,
  ): ShortArray {
    val sampleRate = 44_100
    val count = (sampleRate * durationMs) / 1000
    val out = ShortArray(count)
    var phase = 0.0
    for (i in 0 until count) {
      val t = i.toDouble() / count.toDouble()
      val freq = startHz + (endHz - startHz) * t
      phase += 2.0 * PI * freq / sampleRate
      val attack = (i / (sampleRate * 0.003)).coerceAtMost(1.0)
      val decay = exp(-5.0 * t)
      val sample = sin(phase) * amplitude * attack * decay
      out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return out
  }
}
