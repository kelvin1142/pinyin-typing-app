package com.example.pinyintyping.data.model

/**
 * 首周课程种子数据。
 * 正式上线时应把音频、汉字、拼音交由内容团队审校后替换为 JSON/数据库资源。
 */
object SeedData {

    fun lessons(): List<Lesson> = listOf(
        Lesson(
            day = 1,
            title = "拼音是什么",
            objective = "认识 xuexi = 学习",
            exercises = listOf(
                Exercise(
                    id = "d1-listen-xuexi",
                    type = ExerciseType.LISTEN_CHOICE,
                    prompt = "听音频，选择对应拼音",
                    audioText = "学习",
                    answer = "xuexi",
                    meaning = "学习",
                    breakdown = "xué / xí",
                    options = listOf("xuexi", "xuesheng", "jiaoshi")
                ),
                Exercise(
                    id = "d1-type-xuexi",
                    type = ExerciseType.PINYIN_INPUT,
                    prompt = "请拼出：学习",
                    audioText = "学习",
                    answer = "xuexi",
                    meaning = "学习",
                    breakdown = "xue = x + ue；xi = x + i",
                    hint = "输入时不打声调"
                ),
                Exercise(
                    id = "d1-ime-xuexi",
                    type = ExerciseType.REAL_IME,
                    prompt = "切换到讯飞拼音，输入：学习",
                    audioText = "学习",
                    answer = "学习",
                    meaning = "学习",
                    pinyinHint = "xuexi"
                ),
                Exercise(
                    id = "d1-record-xuexi",
                    type = ExerciseType.RECORD_COMPARE,
                    prompt = "跟读并对比：学习",
                    audioText = "学习",
                    answer = "学习",
                    meaning = "学习"
                )
            )
        ),
        Lesson(
            day = 2,
            title = "键盘与字母",
            objective = "熟悉拼音字母位置，理解无需打声调",
            exercises = listOf(
                Exercise(
                    id = "d2-type-b",
                    type = ExerciseType.PINYIN_INPUT,
                    prompt = "拼音字母：b",
                    answer = "b",
                    audioText = "波",
                    hint = "声母 b"
                ),
                Exercise(
                    id = "d2-type-a",
                    type = ExerciseType.PINYIN_INPUT,
                    prompt = "拼音字母：a",
                    answer = "a",
                    audioText = "啊",
                    hint = "单韵母 a"
                ),
                Exercise(
                    id = "d2-ime-mama",
                    type = ExerciseType.REAL_IME,
                    prompt = "切换到讯飞拼音，输入：妈妈",
                    answer = "妈妈",
                    audioText = "妈妈",
                    pinyinHint = "mama"
                )
            )
        ),
        Lesson(
            day = 3,
            title = "高频声母 z / zh",
            objective = "区分 z 与 zh",
            exercises = listOf(
                Exercise(
                    id = "d3-listen-zhi",
                    type = ExerciseType.LISTEN_CHOICE,
                    prompt = "听音频：知",
                    answer = "zhi",
                    audioText = "知",
                    options = listOf("zhi", "zi", "chi")
                ),
                Exercise(
                    id = "d3-listen-zi",
                    type = ExerciseType.LISTEN_CHOICE,
                    prompt = "听音频：资",
                    answer = "zi",
                    audioText = "资",
                    options = listOf("zi", "zhi", "ci")
                ),
                Exercise(
                    id = "d3-type-zhishi",
                    type = ExerciseType.PINYIN_INPUT,
                    prompt = "请拼出：知识",
                    answer = "zhishi",
                    audioText = "知识",
                    breakdown = "zhi = zh + i；shi = sh + i"
                ),
                Exercise(
                    id = "d3-ime-zhishi",
                    type = ExerciseType.REAL_IME,
                    prompt = "切换到讯飞拼音，输入：知识",
                    answer = "知识",
                    audioText = "知识",
                    pinyinHint = "zhishi"
                )
            )
        ),
        Lesson(
            day = 4,
            title = "高频韵母",
            objective = "认识 a / o / e / i / u / ü",
            exercises = listOf(
                Exercise(
                    id = "d4-listen-e",
                    type = ExerciseType.LISTEN_CHOICE,
                    prompt = "听音频：鹅",
                    answer = "e",
                    audioText = "鹅",
                    options = listOf("e", "o", "a")
                ),
                Exercise(
                    id = "d4-type-xue",
                    type = ExerciseType.PINYIN_INPUT,
                    prompt = "请拼出：学",
                    answer = "xue",
                    audioText = "学",
                    hint = "x 后面的 u 实际接近 ü，但输入写 u"
                ),
                Exercise(
                    id = "d4-ime-xuesheng",
                    type = ExerciseType.REAL_IME,
                    prompt = "切换到讯飞拼音，输入：学生",
                    answer = "学生",
                    audioText = "学生",
                    pinyinHint = "xuesheng"
                )
            )
        ),
        Lesson(
            day = 5,
            title = "简单拼读",
            objective = "练习声母 + 韵母，例如 b-a → ba",
            exercises = listOf(
                Exercise(
                    id = "d5-type-ba",
                    type = ExerciseType.PINYIN_INPUT,
                    prompt = "请拼出：八",
                    answer = "ba",
                    audioText = "八",
                    breakdown = "b + a → ba"
                ),
                Exercise(
                    id = "d5-ime-baba",
                    type = ExerciseType.REAL_IME,
                    prompt = "切换到讯飞拼音，输入：爸爸",
                    answer = "爸爸",
                    audioText = "爸爸",
                    pinyinHint = "baba"
                )
            )
        ),
        Lesson(
            day = 6,
            title = "看汉字打拼音",
            objective = "用高频词练习拼音输入",
            exercises = listOf(
                Exercise(
                    id = "d6-type-pinyin",
                    type = ExerciseType.PINYIN_INPUT,
                    prompt = "请拼出：拼音",
                    answer = "pinyin",
                    audioText = "拼音"
                ),
                Exercise(
                    id = "d6-ime-shurufa",
                    type = ExerciseType.REAL_IME,
                    prompt = "切换到讯飞拼音，输入：输入法",
                    answer = "输入法",
                    audioText = "输入法",
                    pinyinHint = "shurufa"
                )
            )
        ),
        Lesson(
            day = 7,
            title = "综合小测",
            objective = "完成听音、拼写、真实输入综合练习",
            exercises = listOf(
                Exercise(
                    id = "d7-listen-xuexi",
                    type = ExerciseType.LISTEN_CHOICE,
                    prompt = "听音频：学习",
                    answer = "xuexi",
                    audioText = "学习",
                    options = listOf("xuexi", "xuesheng", "zhishi")
                ),
                Exercise(
                    id = "d7-type-xuexi",
                    type = ExerciseType.PINYIN_INPUT,
                    prompt = "请拼出：学习",
                    answer = "xuexi",
                    audioText = "学习"
                ),
                Exercise(
                    id = "d7-ime-xuexi",
                    type = ExerciseType.REAL_IME,
                    prompt = "切换到讯飞拼音，输入：学习",
                    answer = "学习",
                    audioText = "学习",
                    pinyinHint = "xuexi"
                )
            )
        )
    )

    fun lesson(day: Int): Lesson =
        lessons().firstOrNull { it.day == day } ?: lessons().first()

    /**
     * 題流模式：把所有課的題目攤平成一個題庫。
     * 去重（同一 id 只留一題），避免題流裡反覆出現完全相同的題。
     */
    fun allExercises(): List<Exercise> =
        lessons().flatMap { it.exercises }
            // 去重：同一「題型 + 答案」只保留一題（例如 Day1 同 Day7 都練「學習」聽音，只留一次）
            // 同一詞嘅不同題型（聽／打／選／讀）會保留，因為練嘅能力唔同
            .distinctBy { "${it.type}_${it.answer.trim().lowercase()}" }

    fun diagnosticExercises(): List<Exercise> = listOf(
        lessons()[0].exercises[0],
        lessons()[0].exercises[1],
        lessons()[2].exercises[0],
        lessons()[3].exercises[0]
    )
}
