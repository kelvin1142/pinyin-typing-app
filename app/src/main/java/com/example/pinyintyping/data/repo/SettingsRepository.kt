package com.example.pinyintyping.data.repo

import android.content.Context

/**
 * MVP 阶段设置只存本机 SharedPreferences。
 * traditional = true 表示繁体界面；false 表示简体界面。
 */
class SettingsRepository(context: Context) {

    private val sp = context.applicationContext.getSharedPreferences(
        "pinyin_typing_settings",
        Context.MODE_PRIVATE
    )

    var traditional: Boolean
        get() = sp.getBoolean(KEY_TRADITIONAL, true)
        set(value) = sp.edit().putBoolean(KEY_TRADITIONAL, value).apply()

    var slowAudio: Boolean
        get() = sp.getBoolean(KEY_SLOW_AUDIO, false)
        set(value) = sp.edit().putBoolean(KEY_SLOW_AUDIO, value).apply()

    fun clear() {
        sp.edit().clear().apply()
    }

    private companion object {
        const val KEY_TRADITIONAL = "traditional"
        const val KEY_SLOW_AUDIO = "slow_audio"
    }
}
