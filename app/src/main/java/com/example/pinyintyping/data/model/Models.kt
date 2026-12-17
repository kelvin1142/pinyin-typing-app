package com.example.pinyintyping.data.model

/**
 * 练习类型：
 * - LISTEN_CHOICE：听音选拼音
 * - PINYIN_INPUT：App 内建键盘拼写
 * - REAL_IME：调用系统输入法，检查最终汉字
 * - RECORD_COMPARE：录音与标准音频对比
 */
enum class ExerciseType {
    LISTEN_CHOICE,
    PINYIN_INPUT,
    REAL_IME,
    RECORD_COMPARE
}

data class Exercise(
    val id: String,
    val type: ExerciseType,
    val prompt: String,
    val answer: String,
    val audioText: String = answer,
    val meaning: String? = null,
    val breakdown: String? = null,
    val hint: String? = null,
    val options: List<String> = emptyList(),
    /** 真實輸入題嘅拼音提示（例如「学习」→ xuexi），用嚟教用戶下次點打 */
    val pinyinHint: String = ""
)

data class Lesson(
    val day: Int,
    val title: String,
    val objective: String,
    val exercises: List<Exercise>
)
