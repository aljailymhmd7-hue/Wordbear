package com.example.utils

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

class TTSManager(context: Context) {
  private var tts: TextToSpeech? = null
  private var ready = false
  var enabled: Boolean = true

  init {
    try {
      tts = TextToSpeech(context.applicationContext) { status ->
        if (status == TextToSpeech.SUCCESS) {
          val res = tts?.setLanguage(Locale.US)
          ready = res != TextToSpeech.LANG_MISSING_DATA && res != TextToSpeech.LANG_NOT_SUPPORTED
          tts?.setPitch(1.22f)
          tts?.setSpeechRate(0.95f)
        }
      }
    } catch (_: Throwable) {
      ready = false
    }
  }

  fun speak(text: String, flush: Boolean = true) {
    if (!enabled || !ready || text.isBlank()) return
    try {
      val mode = if (flush) TextToSpeech.QUEUE_FLUSH else TextToSpeech.QUEUE_ADD
      tts?.speak(text, mode, null, "wb_tts_${System.currentTimeMillis()}")
    } catch (_: Throwable) {}
  }

  fun stop() {
    try {
      tts?.stop()
    } catch (_: Throwable) {}
  }

  fun shutdown() {
    try {
      tts?.stop()
      tts?.shutdown()
    } catch (_: Throwable) {}
  }
}
