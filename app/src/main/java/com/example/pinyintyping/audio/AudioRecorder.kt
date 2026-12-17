package com.example.pinyintyping.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.MediaRecorder
import java.io.File

/**
 * 本机录音与播放，不上传。
 * 正式版本可在此基础上增加波形与 A/B 对比 UI。
 */
class AudioRecorder(private val context: Context) {

    private var recorder: MediaRecorder? = null
    private var player: MediaPlayer? = null

    fun start(fileName: String = "recording_${System.currentTimeMillis()}.3gp"): String {
        val file = File(context.filesDir, fileName)
        recorder?.release()
        recorder = MediaRecorder(context.applicationContext).apply {
            setAudioSource(MediaRecorder.AudioSource.MIC)
            setOutputFormat(MediaRecorder.OutputFormat.THREE_GPP)
            setAudioEncoder(MediaRecorder.AudioEncoder.AMR_NB)
            setOutputFile(file.absolutePath)
            prepare()
            start()
        }
        return file.absolutePath
    }

    fun stop() {
        runCatching { recorder?.stop() }
        recorder?.release()
        recorder = null
    }

    fun play(path: String) {
        stopPlayback()
        player = MediaPlayer().apply {
            setDataSource(path)
            prepare()
            start()
        }
    }

    fun stopPlayback() {
        runCatching { player?.stop() }
        player?.release()
        player = null
    }

    fun release() {
        stop()
        stopPlayback()
    }

    fun isRecording(): Boolean = recorder != null
}
