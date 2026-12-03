package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.media.RingtoneManager
import android.net.Uri
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.data.preferences.NotificationRingtoneMode
import java.util.concurrent.Executors
import java.util.concurrent.atomic.AtomicBoolean
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

object PulsatingAlertPlayer {
  private val executor = Executors.newSingleThreadExecutor()
  private val isPlaying = AtomicBoolean(false)

  @Volatile
  private var activeMediaPlayer: MediaPlayer? = null

  @Volatile
  private var activeVibrator: Vibrator? = null

  private val pulseBeatSamples: ShortArray by lazy {
    buildDoublePulseBeat()
  }

  fun resolveRingtoneUri(
    mode: NotificationRingtoneMode,
    customUriString: String,
  ): Uri? {
    return when (mode) {
      NotificationRingtoneMode.PULSATING_CHIME -> null
      NotificationRingtoneMode.SYSTEM_ALARM ->
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
          ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      NotificationRingtoneMode.SYSTEM_NOTIFICATION ->
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
      NotificationRingtoneMode.SYSTEM_RINGTONE ->
        RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
          ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
      NotificationRingtoneMode.CUSTOM_URI ->
        customUriString.takeIf { it.isNotBlank() }?.let { runCatching { Uri.parse(it) }.getOrNull() }
          ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
    }
  }

  fun startAlert(
    context: Context,
    ringtoneMode: NotificationRingtoneMode,
    customUriString: String,
    pulsatingEnabled: Boolean,
    vibrationEnabled: Boolean,
    loopIndefinitely: Boolean = true,
  ) {
    stop()
    val appContext = context.applicationContext
    isPlaying.set(true)

    if (vibrationEnabled) {
      startPulsatingVibration(appContext)
    }

    val ringtoneUri = resolveRingtoneUri(ringtoneMode, customUriString)
    val shouldLoopTone = loopIndefinitely

    if (ringtoneUri != null) {
      runCatching {
        val player =
          MediaPlayer().apply {
            setAudioAttributes(
              AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_ALARM)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build()
            )
            setDataSource(appContext, ringtoneUri)
            isLooping = shouldLoopTone
            prepare()
            start()
          }
        activeMediaPlayer = player
      }
    }

    if (pulsatingEnabled || ringtoneUri == null) {
      executor.execute {
        val sampleRate = 44_100
        val samples = pulseBeatSamples
        var cycles = 0
        val maxPreviewCycles = if (loopIndefinitely) Int.MAX_VALUE else 2
        while (isPlaying.get() && cycles < maxPreviewCycles) {
          runCatching {
            val track =
              AudioTrack.Builder()
                .setAudioAttributes(
                  AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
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
                .setBufferSizeInBytes(samples.size * 2)
                .setTransferMode(AudioTrack.MODE_STATIC)
                .build()
            track.write(samples, 0, samples.size)
            track.play()
            val totalDurationMs = (samples.size * 1000L) / sampleRate
            var elapsed = 0L
            while (isPlaying.get() && elapsed < totalDurationMs) {
              Thread.sleep(60L)
              elapsed += 60L
            }
            track.stop()
            track.release()
          }
          cycles++
          if (isPlaying.get() && cycles < maxPreviewCycles) {
            Thread.sleep(240L)
          }
        }
        if (!loopIndefinitely) {
          stop()
        }
      }
    } else if (!loopIndefinitely) {
      executor.execute {
        Thread.sleep(2600L)
        stop()
      }
    }
  }

  fun playPreview(
    context: Context,
    ringtoneMode: NotificationRingtoneMode,
    customUriString: String,
    pulsatingEnabled: Boolean,
  ) {
    startAlert(
      context = context,
      ringtoneMode = ringtoneMode,
      customUriString = customUriString,
      pulsatingEnabled = pulsatingEnabled,
      vibrationEnabled = false,
      loopIndefinitely = false,
    )
  }

  fun stop() {
    isPlaying.set(false)
    runCatching {
      activeMediaPlayer?.let { mp ->
        if (mp.isPlaying) mp.stop()
        mp.release()
      }
    }
    activeMediaPlayer = null
    runCatching { activeVibrator?.cancel() }
    activeVibrator = null
  }

  private fun startPulsatingVibration(context: Context) {
    runCatching {
      val vibrator =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
          val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as VibratorManager
          vm.defaultVibrator
        } else {
          @Suppress("DEPRECATION")
          context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        }
      activeVibrator = vibrator
      if (vibrator.hasVibrator()) {
        val pattern = longArrayOf(0, 170, 110, 210, 420)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          vibrator.vibrate(VibrationEffect.createWaveform(pattern, 0))
        } else {
          @Suppress("DEPRECATION")
          vibrator.vibrate(pattern, 0)
        }
      }
    }
  }

  /**
   * Generates a crisp, bright double-pulse harmonic alert chime (~760ms):
   * Pulse 1 (587Hz + 1174Hz bell) -> short gap -> Pulse 2 (784Hz + 1568Hz harmonic rise)
   */
  private fun buildDoublePulseBeat(): ShortArray {
    val sampleRate = 44_100
    val pulse1Samples = synthesizeChordPulse(freqs = doubleArrayOf(587.33, 880.0, 1174.66), durationMs = 175, amplitude = 0.42)
    val gapSamples = ShortArray((sampleRate * 95) / 1000)
    val pulse2Samples = synthesizeChordPulse(freqs = doubleArrayOf(783.99, 1046.50, 1567.98), durationMs = 220, amplitude = 0.46)
    val tailGap = ShortArray((sampleRate * 270) / 1000)
    return pulse1Samples + gapSamples + pulse2Samples + tailGap
  }

  private fun synthesizeChordPulse(
    freqs: DoubleArray,
    durationMs: Int,
    amplitude: Double,
  ): ShortArray {
    val sampleRate = 44_100
    val count = (sampleRate * durationMs) / 1000
    val out = ShortArray(count)
    val weights = doubleArrayOf(0.56, 0.28, 0.16)
    for (i in 0 until count) {
      val t = i.toDouble() / count.toDouble()
      val timeSec = i.toDouble() / sampleRate.toDouble()
      val attack = (i / (sampleRate * 0.005)).coerceAtMost(1.0)
      val decay = exp(-3.6 * t)
      var mixed = 0.0
      freqs.forEachIndexed { idx, f ->
        val w = weights.getOrElse(idx) { 0.12 }
        mixed += sin(2.0 * PI * f * timeSec) * w
      }
      val sample = mixed * amplitude * attack * decay
      out[i] = (sample * Short.MAX_VALUE).toInt().coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
    }
    return out
  }
}
