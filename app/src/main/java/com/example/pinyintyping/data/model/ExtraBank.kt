package com.example.pinyintyping.data.model

/** 額外題庫：v0.3.0 起擴充到 100 題（82 題 + 原有 18 題）。由腳本生成，內容可再人手審校。 */
object ExtraBank {
    fun exercises(): List<Exercise> = listOf(
        Exercise(
            id = "e001",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：学生",
            answer = "xuesheng",
            audioText = "学生",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e002",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：老师",
            answer = "老师",
            audioText = "老师",
            pinyinHint = "laoshi"
        ),
        Exercise(
            id = "e003",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：老师",
            answer = "老师",
            audioText = "老师",
            pinyinHint = "laoshi"
        ),
        Exercise(
            id = "e004",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：同学",
            answer = "同学",
            audioText = "同学",
            pinyinHint = "tongxue"
        ),
        Exercise(
            id = "e005",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：同学",
            answer = "tongxue",
            audioText = "同学",
            options = listOf("tongxue", "taiyang", "tianqi")
        ),
        Exercise(
            id = "e006",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：中文",
            answer = "zhongwen",
            audioText = "中文",
            options = listOf("zhongwen", "zhishi", "zuotian")
        ),
        Exercise(
            id = "e007",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：中文",
            answer = "zhongwen",
            audioText = "中文",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e008",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：中国",
            answer = "zhongguo",
            audioText = "中国",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e009",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：中国",
            answer = "中国",
            audioText = "中国",
            pinyinHint = "zhongguo"
        ),
        Exercise(
            id = "e010",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：拼音",
            answer = "拼音",
            audioText = "拼音",
            pinyinHint = "pinyin"
        ),
        Exercise(
            id = "e011",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：拼音",
            answer = "拼音",
            audioText = "拼音",
            pinyinHint = "pinyin"
        ),
        Exercise(
            id = "e012",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：输入法",
            answer = "输入法",
            audioText = "输入法",
            pinyinHint = "shurufa"
        ),
        Exercise(
            id = "e013",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：输入法",
            answer = "shurufa",
            audioText = "输入法",
            options = listOf("shurufa", "shijie", "shuijiao")
        ),
        Exercise(
            id = "e014",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：知识",
            answer = "zhishi",
            audioText = "知识",
            options = listOf("zhishi", "zhongguo", "zaoshang")
        ),
        Exercise(
            id = "e015",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：认识",
            answer = "renshi",
            audioText = "认识",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e016",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：认识",
            answer = "认识",
            audioText = "认识",
            pinyinHint = "renshi"
        ),
        Exercise(
            id = "e017",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：谢谢",
            answer = "谢谢",
            audioText = "谢谢",
            pinyinHint = "xiexie"
        ),
        Exercise(
            id = "e018",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：谢谢",
            answer = "谢谢",
            audioText = "谢谢",
            pinyinHint = "xiexie"
        ),
        Exercise(
            id = "e019",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：你好",
            answer = "你好",
            audioText = "你好",
            pinyinHint = "nihao"
        ),
        Exercise(
            id = "e020",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：你好",
            answer = "nihao",
            audioText = "你好",
            options = listOf("nihao", "nuli", "renshi")
        ),
        Exercise(
            id = "e021",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：妈妈",
            answer = "mama",
            audioText = "妈妈",
            options = listOf("mama", "mingtian", "meimei")
        ),
        Exercise(
            id = "e022",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：妈妈",
            answer = "mama",
            audioText = "妈妈",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e023",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：爸爸",
            answer = "baba",
            audioText = "爸爸",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e024",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：哥哥",
            answer = "哥哥",
            audioText = "哥哥",
            pinyinHint = "gege"
        ),
        Exercise(
            id = "e025",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：哥哥",
            answer = "哥哥",
            audioText = "哥哥",
            pinyinHint = "gege"
        ),
        Exercise(
            id = "e026",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：姐姐",
            answer = "姐姐",
            audioText = "姐姐",
            pinyinHint = "jiejie"
        ),
        Exercise(
            id = "e027",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：姐姐",
            answer = "jiejie",
            audioText = "姐姐",
            options = listOf("jiejie", "jiayou", "jianpan")
        ),
        Exercise(
            id = "e028",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：弟弟",
            answer = "didi",
            audioText = "弟弟",
            options = listOf("didi", "dazi", "dianying")
        ),
        Exercise(
            id = "e029",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：弟弟",
            answer = "didi",
            audioText = "弟弟",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e030",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：妹妹",
            answer = "meimei",
            audioText = "妹妹",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e031",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：妹妹",
            answer = "妹妹",
            audioText = "妹妹",
            pinyinHint = "meimei"
        ),
        Exercise(
            id = "e032",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：朋友",
            answer = "朋友",
            audioText = "朋友",
            pinyinHint = "pengyou"
        ),
        Exercise(
            id = "e033",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：朋友",
            answer = "朋友",
            audioText = "朋友",
            pinyinHint = "pengyou"
        ),
        Exercise(
            id = "e034",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：工作",
            answer = "工作",
            audioText = "工作",
            pinyinHint = "gongzuo"
        ),
        Exercise(
            id = "e035",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：工作",
            answer = "gongzuo",
            audioText = "工作",
            options = listOf("gongzuo", "guangzhou", "gege")
        ),
        Exercise(
            id = "e036",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：生活",
            answer = "shenghuo",
            audioText = "生活",
            options = listOf("shenghuo", "shijian", "shuohua")
        ),
        Exercise(
            id = "e037",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：生活",
            answer = "shenghuo",
            audioText = "生活",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e038",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：时间",
            answer = "shijian",
            audioText = "时间",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e039",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：时间",
            answer = "时间",
            audioText = "时间",
            pinyinHint = "shijian"
        ),
        Exercise(
            id = "e040",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：今天",
            answer = "今天",
            audioText = "今天",
            pinyinHint = "jintian"
        ),
        Exercise(
            id = "e041",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：今天",
            answer = "今天",
            audioText = "今天",
            pinyinHint = "jintian"
        ),
        Exercise(
            id = "e042",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：明天",
            answer = "明天",
            audioText = "明天",
            pinyinHint = "mingtian"
        ),
        Exercise(
            id = "e043",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：明天",
            answer = "mingtian",
            audioText = "明天",
            options = listOf("mingtian", "meimei", "mama")
        ),
        Exercise(
            id = "e044",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：昨天",
            answer = "zuotian",
            audioText = "昨天",
            options = listOf("zuotian", "zaoshang", "zhongguo")
        ),
        Exercise(
            id = "e045",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：昨天",
            answer = "zuotian",
            audioText = "昨天",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e046",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：早上",
            answer = "zaoshang",
            audioText = "早上",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e047",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：早上",
            answer = "早上",
            audioText = "早上",
            pinyinHint = "zaoshang"
        ),
        Exercise(
            id = "e048",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：晚上",
            answer = "晚上",
            audioText = "晚上",
            pinyinHint = "wanshang"
        ),
        Exercise(
            id = "e049",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：晚上",
            answer = "晚上",
            audioText = "晚上",
            pinyinHint = "wanshang"
        ),
        Exercise(
            id = "e050",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：吃饭",
            answer = "吃饭",
            audioText = "吃饭",
            pinyinHint = "chifan"
        ),
        Exercise(
            id = "e051",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：吃饭",
            answer = "chifan",
            audioText = "吃饭",
            options = listOf("chifan", "chengshi", "xuesheng")
        ),
        Exercise(
            id = "e052",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：喝水",
            answer = "heshui",
            audioText = "喝水",
            options = listOf("heshui", "huida", "hanzi")
        ),
        Exercise(
            id = "e053",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：喝水",
            answer = "heshui",
            audioText = "喝水",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e054",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：睡觉",
            answer = "shuijiao",
            audioText = "睡觉",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e055",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：睡觉",
            answer = "睡觉",
            audioText = "睡觉",
            pinyinHint = "shuijiao"
        ),
        Exercise(
            id = "e056",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：看书",
            answer = "看书",
            audioText = "看书",
            pinyinHint = "kanshu"
        ),
        Exercise(
            id = "e057",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：看书",
            answer = "看书",
            audioText = "看书",
            pinyinHint = "kanshu"
        ),
        Exercise(
            id = "e058",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：写字",
            answer = "写字",
            audioText = "写字",
            pinyinHint = "xiezi"
        ),
        Exercise(
            id = "e059",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：写字",
            answer = "xiezi",
            audioText = "写字",
            options = listOf("xiezi", "xiexie", "xuexi")
        ),
        Exercise(
            id = "e060",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：说话",
            answer = "shuohua",
            audioText = "说话",
            options = listOf("shuohua", "shanghai", "shijie")
        ),
        Exercise(
            id = "e061",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：说话",
            answer = "shuohua",
            audioText = "说话",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e062",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：打电话",
            answer = "dadianhua",
            audioText = "打电话",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e063",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：打电话",
            answer = "打电话",
            audioText = "打电话",
            pinyinHint = "dadianhua"
        ),
        Exercise(
            id = "e064",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：电脑",
            answer = "电脑",
            audioText = "电脑",
            pinyinHint = "diannao"
        ),
        Exercise(
            id = "e065",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：电脑",
            answer = "电脑",
            audioText = "电脑",
            pinyinHint = "diannao"
        ),
        Exercise(
            id = "e066",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：手机",
            answer = "手机",
            audioText = "手机",
            pinyinHint = "shouji"
        ),
        Exercise(
            id = "e067",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：手机",
            answer = "shouji",
            audioText = "手机",
            options = listOf("shouji", "shurufa", "shanghai")
        ),
        Exercise(
            id = "e068",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：音乐",
            answer = "yinyue",
            audioText = "音乐",
            options = listOf("yinyue", "yuyan", "yueliang")
        ),
        Exercise(
            id = "e069",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：音乐",
            answer = "yinyue",
            audioText = "音乐",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e070",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：电影",
            answer = "dianying",
            audioText = "电影",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e071",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：电影",
            answer = "电影",
            audioText = "电影",
            pinyinHint = "dianying"
        ),
        Exercise(
            id = "e072",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：上海",
            answer = "上海",
            audioText = "上海",
            pinyinHint = "shanghai"
        ),
        Exercise(
            id = "e073",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：上海",
            answer = "上海",
            audioText = "上海",
            pinyinHint = "shanghai"
        ),
        Exercise(
            id = "e074",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：北京",
            answer = "北京",
            audioText = "北京",
            pinyinHint = "beijing"
        ),
        Exercise(
            id = "e075",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：北京",
            answer = "beijing",
            audioText = "北京",
            options = listOf("beijing", "baba", "guangzhou")
        ),
        Exercise(
            id = "e076",
            type = ExerciseType.LISTEN_CHOICE,
            prompt = "听音频：城市",
            answer = "chengshi",
            audioText = "城市",
            options = listOf("chengshi", "chifan", "guangzhou")
        ),
        Exercise(
            id = "e077",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：城市",
            answer = "chengshi",
            audioText = "城市",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e078",
            type = ExerciseType.PINYIN_INPUT,
            prompt = "请拼出：天气",
            answer = "tianqi",
            audioText = "天气",
            hint = "输入时不打声调"
        ),
        Exercise(
            id = "e079",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：天气",
            answer = "天气",
            audioText = "天气",
            pinyinHint = "tianqi"
        ),
        Exercise(
            id = "e080",
            type = ExerciseType.REAL_IME,
            prompt = "打拼音或選字：下雨",
            answer = "下雨",
            audioText = "下雨",
            pinyinHint = "xiayu"
        ),
        Exercise(
            id = "e081",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：下雨",
            answer = "下雨",
            audioText = "下雨",
            pinyinHint = "xiayu"
        ),
        Exercise(
            id = "e082",
            type = ExerciseType.RECORD_COMPARE,
            prompt = "跟读并对比：太阳",
            answer = "太阳",
            audioText = "太阳",
            pinyinHint = "taiyang"
        ),
    )
}
