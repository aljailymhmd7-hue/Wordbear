package com.example.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import com.example.utils.TTSManager
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.util.Locale
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Manages short, kid-friendly audio clips ('plop.mp3', 'ding.mp3', 'oops.mp3'),
 * ambient bee buzzes, TextToSpeech prompts, and 50ms haptic feedback.
 */
class SoundManager(private val context: Context) {

  companion object {
    const val CLIP_PLOP = "plop.mp3"
    const val CLIP_DING = "ding.mp3"
    const val CLIP_OOPS = "oops.mp3"
    const val CLIP_BEAR_LAUGH = "bear_laugh.mp3"
    const val CLIP_BEES_BZZ = "bees_bzz.mp3"
    const val MAX_AUDIO_STREAMS = 4
  }

  private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
  private val ttsManager = TTSManager(context)
  private val activeStreams = java.util.concurrent.atomic.AtomicInteger(0)
  private var soundEnabled = true
  private var beesJob: Job? = null

  private val sampleRate = 22050

  fun setSoundEnabled(enabled: Boolean) {
    soundEnabled = enabled
    ttsManager.enabled = enabled
    if (enabled) {
      startBeesBuzz()
    } else {
      stopBeesBuzz()
      ttsManager.stop()
    }
  }

  /**
   * Plays a named short clip ('plop.mp3', 'ding.mp3', 'oops.mp3', etc.) from assets if bundled,
   * falling back seamlessly to crisp synthesized kawaii PCM audio.
   */
  fun playSound(clipName: String) {
    if (!soundEnabled) return
    if (tryPlayAssetClip(clipName)) return

    scope.launch {
      val samples = when (clipName) {
        CLIP_PLOP -> generatePlopSamples()
        CLIP_DING -> generateDingSamples()
        CLIP_OOPS -> generateOopsSamples()
        CLIP_BEAR_LAUGH -> generateBearLaughSamples()
        else -> generateDingSamples()
      }
      playToneBuffer(samples)
    }
  }

  fun playHoneyDrip() = playSound(CLIP_PLOP)

  fun playCorrectAnswer() = playSound(CLIP_DING)

  fun playError() {
    playSound(CLIP_OOPS)
    speak("Oops! Try again!", interrupt = true)
  }

  fun playPlop() = playHoneyDrip()

  fun playOops() = playError()

  fun playCorrectFeedback(spokenPhrase: String) {
    vibrateSuccess()
    if (!soundEnabled) return
    scope.launch {
      playSound(CLIP_DING)
      delay(95)
      playSound(CLIP_PLOP)
      delay(115)
      playSound(CLIP_BEAR_LAUGH)
    }
    speak(spokenPhrase, interrupt = true)
  }

  fun playCelebration(spokenPhrase: String? = null) {
    vibrateSuccess()
    if (!soundEnabled) return
    scope.launch { playToneBuffer(generateCelebrationSamples()) }
    if (!spokenPhrase.isNullOrBlank()) {
      speak(spokenPhrase, interrupt = true)
    }
  }

  fun speak(text: String, interrupt: Boolean = true) {
    if (!soundEnabled) return
    ttsManager.speak(text, flush = interrupt)
  }

  fun vibrateSuccess() {
    try {
      if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
        val vm = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? VibratorManager
        vm?.defaultVibrator?.vibrate(
          VibrationEffect.createOneShot(50L, VibrationEffect.DEFAULT_AMPLITUDE)
        )
      } else {
        @Suppress("DEPRECATION")
        val v = context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
          v?.vibrate(VibrationEffect.createOneShot(50L, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
          @Suppress("DEPRECATION")
          v?.vibrate(50L)
        }
      }
    } catch (_: Throwable) {}
  }

  fun startBeesBuzz() {
    if (!soundEnabled || beesJob?.isActive == true) return
    beesJob = scope.launch {
      val durationSec = 2.0
      val count = (sampleRate * durationSec).toInt()
      val samples = ShortArray(count)
      for (i in 0 until count) {
        val t = i.toDouble() / sampleRate
        val lfo = 0.55 + 0.45 * sin(2.0 * PI * 1.5 * t)
        val wave = sin(2.0 * PI * 165.0 * t) + 0.35 * sin(2.0 * PI * 330.0 * t)
        val envFade = when {
          i < 1200 -> i / 1200.0
          i > count - 1200 -> (count - i) / 1200.0
          else -> 1.0
        }
        samples[i] = (wave * lfo * envFade * 420.0).toInt().coerceIn(-32767, 32767).toShort()
      }
      while (isActive && soundEnabled) {
        playToneBuffer(samples)
        delay(900)
      }
    }
  }

  fun stopBeesBuzz() {
    beesJob?.cancel()
    beesJob = null
  }

  fun release() {
    stopBeesBuzz()
    scope.cancel()
    ttsManager.shutdown()
  }

  private fun tryPlayAssetClip(clipName: String): Boolean {
    val candidates = listOf("sounds/$clipName", clipName)
    for (path in candidates) {
      try {
        val afd = context.assets.openFd(path)
        val mp = MediaPlayer()
        mp.setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()
        )
        mp.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
        afd.close()
        mp.setOnCompletionListener { player -> player.release() }
        mp.setOnErrorListener { player, _, _ ->
          player.release()
          true
        }
        mp.prepare()
        mp.start()
        return true
      } catch (_: Throwable) {
        // Asset not bundled; use synthesized PCM fallback
      }
    }
    return false
  }

  private fun generatePlopSamples(): ShortArray {
    val count = (sampleRate * 0.16).toInt()
    return ShortArray(count) { i ->
      val p = i.toDouble() / count
      val freq = 270.0 + 540.0 * (p * p)
      val env = sin(PI * p) * exp(-1.8 * p)
      (sin(2.0 * PI * freq * i / sampleRate) * env * 13000.0)
        .toInt()
        .coerceIn(-32767, 32767)
        .toShort()
    }
  }

  private fun generateDingSamples(): ShortArray {
    val count = (sampleRate * 0.24).toInt()
    return ShortArray(count) { i ->
      val t = i.toDouble() / sampleRate
      val env = exp(-8.5 * t)
      val tone = sin(2.0 * PI * 880.0 * t) + 0.5 * sin(2.0 * PI * 1318.5 * t)
      (tone * env * 9500.0).toInt().coerceIn(-32767, 32767).toShort()
    }
  }

  private fun generateBearLaughSamples(): ShortArray {
    val count = (sampleRate * 0.28).toInt()
    return ShortArray(count) { i ->
      val p = i.toDouble() / count
      val pulse1 = if (p < 0.45) sin(PI * (p / 0.45)) else 0.0
      val pulse2 = if (p > 0.52) sin(PI * ((p - 0.52) / 0.48)) else 0.0
      val freq = if (p < 0.5) 520.0 + 180.0 * p else 600.0 + 220.0 * p
      val env = pulse1 + pulse2
      (sin(2.0 * PI * freq * i / sampleRate) * env * 10500.0)
        .toInt()
        .coerceIn(-32767, 32767)
        .toShort()
    }
  }

  private fun generateOopsSamples(): ShortArray {
    val count = (sampleRate * 0.22).toInt()
    return ShortArray(count) { i ->
      val p = i.toDouble() / count
      val freq = 380.0 - 150.0 * p
      val env = sin(PI * p) * 0.85
      (sin(2.0 * PI * freq * i / sampleRate) * env * 9500.0)
        .toInt()
        .coerceIn(-32767, 32767)
        .toShort()
    }
  }

  private fun generateCelebrationSamples(): ShortArray {
    val notes = listOf(523.25, 659.25, 783.99, 1046.50)
    val noteSamples = (sampleRate * 0.12).toInt()
    val total = noteSamples * notes.size
    return ShortArray(total) { i ->
      val noteIdx = (i / noteSamples).coerceAtMost(notes.lastIndex)
      val localI = i % noteSamples
      val t = localI.toDouble() / sampleRate
      val env = exp(-5.0 * t) * sin(PI * localI.toDouble() / noteSamples)
      val freq = notes[noteIdx]
      val wave = sin(2.0 * PI * freq * t) + 0.35 * sin(2.0 * PI * freq * 2.0 * t)
      (wave * env * 11500.0).toInt().coerceIn(-32767, 32767).toShort()
    }
  }

  private fun playToneBuffer(samples: ShortArray) {
    if (activeStreams.get() >= MAX_AUDIO_STREAMS) return
    activeStreams.incrementAndGet()
    var track: AudioTrack? = null
    try {
      val byteSize = samples.size * 2
      track = AudioTrack.Builder()
        .setAudioAttributes(
          AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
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
        .setBufferSizeInBytes(byteSize)
        .setTransferMode(AudioTrack.MODE_STATIC)
        .build()

      track.write(samples, 0, samples.size)
      track.play()
      val durationMs = (samples.size * 1000L) / sampleRate + 40L
      Thread.sleep(durationMs)
    } catch (_: Throwable) {
      // Safe no-op on devices without audio output
    } finally {
      activeStreams.decrementAndGet()
      try {
        track?.stop()
        track?.release()
      } catch (_: Throwable) {}
    }
  }
}
