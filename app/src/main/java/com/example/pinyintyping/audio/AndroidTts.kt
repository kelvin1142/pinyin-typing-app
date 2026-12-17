package com.example.pinyintyping.audio

import android.content.Context
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * 项目骨架阶段用系统 TTS 作为标准音频降级方案。
 * 正式版本应替换为随包内置的真人普通话音频资源。
 */
class AndroidTts(context: Context) {

    private var tts: TextToSpeech? = null
    private var ready = false

    init {
        tts = TextToSpeech(context.applicationContext) { status ->
            ready = status == TextToSpeech.SUCCESS
            if (ready) {
                tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
            }
        }
    }

    fun speak(text: String, slow: Boolean = false) {
        if (!ready || text.isBlank()) return
        tts?.setSpeechRate(if (slow) 0.6f else 1.0f)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pinyin_utterance")
    }

    fun shutdown() {
        tts?.shutdown()
        tts = null
        ready = false
    }
}
