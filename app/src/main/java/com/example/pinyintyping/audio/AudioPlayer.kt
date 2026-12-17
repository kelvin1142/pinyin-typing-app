package com.example.pinyintyping.audio

import android.content.Context
import android.media.AudioAttributes
import android.media.AudioFocusRequest
import android.media.AudioManager
import android.media.MediaPlayer
import android.speech.tts.TextToSpeech
import android.util.Log
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

/**
 * 音頻播放器（v0.2.4 加固）：
 * 1) 首選 res/raw 內置普通話 WAV（已於 build.gradle 設 noCompress，確保 openRawResourceFd 可讀）
 * 2) 若 raw fd 開唔到，退一步複製到 cacheDir 再播（解決壓縮資源問題）
 * 3) 最後才用系統 TTS（只作後備）
 * 明確使用 USAGE_MEDIA + CONTENT_TYPE_SPEECH，並請求 AudioFocus。
 */
class AudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private var tts: TextToSpeech? = null
    private var ttsReady = false
    private var pendingText: String? = null
    private var pendingSlow = false

    private val audioManager =
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager

    private val audioAttributes: AudioAttributes = AudioAttributes.Builder()
        .setUsage(AudioAttributes.USAGE_MEDIA)
        .setContentType(AudioAttributes.CONTENT_TYPE_SPEECH)
        .build()

    private var focusRequest: AudioFocusRequest? = null

    fun play(exerciseId: String, fallbackText: String, slow: Boolean = false): Boolean {
        releaseMediaPlayer()
        val resName = exerciseId.replace('-', '_')
        val resId = context.resources.getIdentifier(resName, "raw", context.packageName)
        Log.d(TAG, "play id=$exerciseId resName=$resName resId=$resId slow=$slow")

        if (resId != 0) {
            if (playRawViaFd(resId, slow)) return true
            if (playRawViaCache(resId, resName, slow)) return true
            Log.w(TAG, "raw playback failed for $resName，fallback 去 TTS")
        } else {
            Log.w(TAG, "raw resource not found: $resName")
        }
        return speakWithTts(fallbackText, slow)
    }

    /** 方法 1：openRawResourceFd + 明確 AudioAttributes */
    private fun playRawViaFd(resId: Int, slow: Boolean): Boolean {
        val mp = buildPlayer { player ->
            context.resources.openRawResourceFd(resId).use { afd ->
                if (afd == null) throw IllegalStateException("openRawResourceFd returned null")
                player.setDataSource(afd.fileDescriptor, afd.startOffset, afd.length)
            }
        } ?: return false
        return startPlayer(mp, slow)
    }

    /** 方法 2：複製 res/raw 到 cache 檔案再播（繞過壓縮 raw 的問題） */
    private fun playRawViaCache(resId: Int, resName: String, slow: Boolean): Boolean {
        val file = File(context.cacheDir, "audio_$resName.wav")
        val copied = runCatching {
            if (!file.exists() || file.length() == 0L) {
                context.resources.openRawResource(resId).use { input ->
                    FileOutputStream(file).use { out -> input.copyTo(out) }
                }
            }
            file.length() > 0
        }.getOrDefault(false)
        if (!copied) {
            Log.w(TAG, "copy raw to cache failed: $resName")
            return false
        }
        val mp = buildPlayer { player ->
            player.setDataSource(file.absolutePath)
        } ?: return false
        return startPlayer(mp, slow)
    }

    private fun buildPlayer(configure: (MediaPlayer) -> Unit): MediaPlayer? {
        val mp = MediaPlayer()
        return try {
            mp.setAudioAttributes(audioAttributes)
            configure(mp)
            mp.prepare()
            mp
        } catch (t: Throwable) {
            Log.w(TAG, "MediaPlayer prepare failed: ${t.message}", t)
            runCatching { mp.release() }
            null
        }
    }

    private fun startPlayer(mp: MediaPlayer, slow: Boolean): Boolean {
        return try {
            requestAudioFocus()
            mp.setVolume(1f, 1f)
            mp.setOnCompletionListener { finished ->
                finished.release()
                if (mediaPlayer === finished) mediaPlayer = null
            }
            mp.start()
            if (slow) {
                // 0.78x 慢速；個別機型唔支援就照正常速度
                runCatching {
                    mp.playbackParams = mp.playbackParams.setSpeed(0.78f)
                }
            }
            mediaPlayer = mp
            true
        } catch (t: Throwable) {
            Log.w(TAG, "MediaPlayer start failed: ${t.message}", t)
            runCatching { mp.release() }
            false
        }
    }

    private fun requestAudioFocus() {
        val request = AudioFocusRequest.Builder(AudioManager.AUDIOFOCUS_GAIN_TRANSIENT_MAY_DUCK)
            .setAudioAttributes(audioAttributes)
            .setAcceptsDelayedFocusGain(false)
            .setWillPauseWhenDucked(false)
            .build()
        focusRequest = request
        audioManager.requestAudioFocus(request)
    }

    private fun abandonAudioFocus() {
        focusRequest?.let { audioManager.abandonAudioFocusRequest(it) }
        focusRequest = null
    }

    // ---------- 後備：系統 TTS ----------
    private fun speakWithTts(text: String, slow: Boolean): Boolean {
        if (text.isBlank()) return false
        pendingText = text
        pendingSlow = slow
        if (tts == null) {
            tts = TextToSpeech(context.applicationContext) { status ->
                ttsReady = status == TextToSpeech.SUCCESS
                if (ttsReady) {
                    val lang = tts?.setLanguage(Locale.SIMPLIFIED_CHINESE)
                    if (lang == TextToSpeech.LANG_MISSING_DATA ||
                        lang == TextToSpeech.LANG_NOT_SUPPORTED
                    ) {
                        ttsReady = false
                        Log.w(TAG, "TTS 無中文語音包，fallback 亦不可用")
                    }
                }
                if (ttsReady) flushPendingTts()
            }
            return true // 初始化中；若成功會自動讀 pendingText
        }
        if (ttsReady) {
            flushPendingTts()
            return true
        }
        return false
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
        abandonAudioFocus()
    }

    fun release() {
        releaseMediaPlayer()
        tts?.shutdown()
        tts = null
        ttsReady = false
        pendingText = null
    }

    private companion object {
        const val TAG = "AudioPlayer"
    }
}
