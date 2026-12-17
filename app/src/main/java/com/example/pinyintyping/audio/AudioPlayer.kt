package com.example.pinyintyping.audio

import android.content.Context
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import java.util.Locale

/**
 * 音頻播放器（v0.2.3 起）：
 * - 首選：APK 內置普通話音頻（res/raw/<exerciseId>.m4a），離線可用，唔依賴系統 TTS
 * - 後備：系統 TTS（只喺資源缺失時用；部分手機冇中文語音包，所以唔可以當主力）
 * - 慢速：MediaPlayer playbackParams 調到 0.78x
 */
class AudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingText: String? = null
    private var pendingSlow = false

    /**
     * @param exerciseId 例如 d1-listen-xuexi → 對應 res/raw/d1_listen_xuexi.m4a
     * @param fallbackText 資源缺失時用 TTS 讀嘅文字
     */
    fun play(exerciseId: String, fallbackText: String, slow: Boolean = false): Boolean {
        releaseMediaPlayer()
        val resName = exerciseId.replace('-', '_')
        val resId = context.resources.getIdentifier(resName, "raw", context.packageName)

        if (resId != 0) {
            val played = runCatching {
                val mp = MediaPlayer.create(context.applicationContext, resId)
                    ?: return@runCatching false
                mp.setOnCompletionListener { finished ->
                    finished.release()
                    if (mediaPlayer === finished) mediaPlayer = null
                }
                mp.start()
                if (slow) {
                    // 0.78x 慢速；部分裝置唔支援 playbackParams 就照正常速度播
                    runCatching {
                        mp.playbackParams = mp.playbackParams.setSpeed(0.78f)
                    }
                }
                mediaPlayer = mp
                true
            }.getOrDefault(false)
            if (played) return true
        }

        // 後備：系統 TTS
        return speakWithTts(fallbackText, slow)
    }

    private fun speakWithTts(text: String, slow: Boolean): Boolean {
        if (text.isBlank()) return false
        pendingText = text
        pendingSlow = slow
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    val langResult = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    if (langResult == TextToSpeech.LANG_MISSING_DATA ||
                        langResult == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        ttsReady = false
                    }
                }
                if (ttsReady) flushPendingTts()
            }
            return true
        }
        if (ttsReady) flushPendingTts()
        return ttsReady
    }

    private fun flushPendingTts() {
        val text = pendingText ?: return
        pendingText = null
        tts?.setSpeechRate(if (pendingSlow) 0.6f else 1.0f)
        tts?.speak(text, TextToSpeech.QUEUE_FLUSH, null, "pinyin_utterance")
    }

    private fun releaseMediaPlayer() {
        mediaPlayer?.let { mp ->
            runCatching { mp.stop() }
            runCatching { mp.release() }
        }
        mediaPlayer = null
    }

    fun release() {
        releaseMediaPlayer()
        tts?.shutdown()
        tts = null
        ttsReady = false
        pendingText = null
    }
}
