package com.example.pinyintyping.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pinyintyping.audio.AudioPlayer
import com.example.pinyintyping.audio.AudioRecorder
import com.example.pinyintyping.data.db.AppDatabase
import com.example.pinyintyping.data.model.Exercise
import com.example.pinyintyping.data.model.ExerciseType
import com.example.pinyintyping.data.model.SeedData
import com.example.pinyintyping.data.repo.AppRepository
import com.example.pinyintyping.data.repo.SettingsRepository
import com.example.pinyintyping.update.ApkInstaller
import com.example.pinyintyping.update.DownloadProgress
import com.example.pinyintyping.update.UpdateRepository
import com.example.pinyintyping.update.UpdateResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * 題流引擎（取代舊「每日一課 / Day 1-7」）：
 * - 打開即過題，無選課、無通關
 * - 答啱 → 自動滑入下一題
 * - 答錯 → 抖動 + 揭示答案，題目重新入隊尾，稍後再遇
 */
data class FlowState(
    val current: Exercise? = null,
    val qNo: Int = 0,              // 已呈現題數（含重複）
    val done: Int = 0,             // 已作答題數
    val right: Int = 0,
    val streak: Int = 0,
    val best: Int = 0,
    val answered: Boolean = false,
    val isCorrect: Boolean = false,
    val typed: String = "",        // 拼寫題已輸入
    val realImeInput: String = "",
    val selectedOption: String? = null,   // 選擇題實際撳咗邊個選項
    val retrying: Boolean = false,         // 聽音題答錯後再試（唔重複計分）
    val feedback: String = "答啱自動過題；答錯會喺稍後再出現。",
    val slowAudio: Boolean = false,
    val traditional: Boolean = true,
    val isRecording: Boolean = false,
    val recordingPath: String? = null
) {
    val accText: String get() = if (done == 0) "—" else "${right * 100 / done}%"
}

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val appContext = app.applicationContext
    private val repository = AppRepository(AppDatabase.get(app).dao())
    private val settings = SettingsRepository(app)
    private val audioPlayer = AudioPlayer(app)
    private val recorder = AudioRecorder(app)
    private val updateRepo = UpdateRepository(app)

    private var queue: MutableList<Exercise> = mutableListOf()

    // ---- 自動升級狀態 ----
    private val _updateResult = MutableStateFlow<UpdateResult>(UpdateResult.Skipped)
    val updateResult: StateFlow<UpdateResult> = _updateResult.asStateFlow()
    private val _download = MutableStateFlow(DownloadProgress(false, 0))
    val download: StateFlow<DownloadProgress> = _download.asStateFlow()
    private val _updateDismissed = MutableStateFlow(false)
    val updateDismissed: StateFlow<Boolean> = _updateDismissed.asStateFlow()

    val mistakes = repository.observeOpenMistakes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _ui = MutableStateFlow(
        FlowState(
            slowAudio = settings.slowAudio,
            traditional = settings.traditional
        )
    )
    val ui: StateFlow<FlowState> = _ui.asStateFlow()

    init {
        resetFlow()
    }

    /**
     * 題流初始化（v0.3.0）：
     * 1. 錯題重溫行先（DB 未掌握錯題）
     * 2. 未做過題目優先（attempts 未出現過）
     * 3. 已做過題目排最後
     * 同答案唔會連續出現。
     */
    fun resetFlow() {
        viewModelScope.launch {
            repository.ensureProgress()
            val all = SeedData.allExercises()
            val openMistakes = repository.openMistakesOnce()
            val attempted = repository.attemptedExerciseIds()
            val wrongIds = openMistakes.map { it.exerciseId }.toSet()
            val byId = all.associateBy { it.id }

            val wrongQueue = openMistakes.mapNotNull { byId[it.exerciseId] }.shuffled()
            val unseen = all.filter { it.id !in attempted && it.id !in wrongIds }.shuffled()
            val seen = all.filter { it.id in attempted && it.id !in wrongIds }.shuffled()

            queue = (wrongQueue + unseen + seen).toMutableList()
            _ui.value = FlowState(
                slowAudio = settings.slowAudio,
                traditional = settings.traditional
            )
            nextQuestion()
        }
    }

    fun nextQuestion() {
        val prevAnswer = _ui.value.current?.answer?.trim()?.lowercase()
        if (queue.isEmpty()) queue = SeedData.allExercises().shuffled().toMutableList()
        // 避免連續兩題同一個詞（即使題型唔同），減少「好似重複」嘅感覺
        var pickIndex = 0
        if (prevAnswer != null) {
            val alt = queue.indexOfFirst { it.answer.trim().lowercase() != prevAnswer }
            if (alt > 0) pickIndex = alt
        }
        val next = queue.removeAt(pickIndex)
        _ui.value = _ui.value.copy(
            current = next,
            qNo = _ui.value.qNo + 1,
            answered = false,
            isCorrect = false,
            typed = "",
            realImeInput = "",
            selectedOption = null,
            retrying = false,
            feedback = "答啱自動過題；答錯會喺稍後再出現。",
            recordingPath = null,
            isRecording = false
        )
        playStandardAudio()
    }

    fun onKey(key: String) {
        if (_ui.value.answered) return
        val typed = when (key) {
            "del" -> _ui.value.typed.dropLast(1)
            "go" -> {
                submitPinyin()
                return
            }
            else -> _ui.value.typed + key.lowercase()
        }
        _ui.value = _ui.value.copy(typed = typed)
    }

    fun onRealImeChange(value: String) {
        if (_ui.value.answered) return
        _ui.value = _ui.value.copy(realImeInput = value)
    }

    fun submitChoice(value: String) {
        val q = _ui.value.current ?: return
        _ui.value = _ui.value.copy(selectedOption = value)
        val correct = value == q.answer.trim()
        if (_ui.value.retrying) {
            // 答錯後再試：唔再改 done/right/streak，只更新顯示同批改
            _ui.value = _ui.value.copy(
                answered = true,
                isCorrect = correct,
                feedback = if (correct) "正確。${q.answer}" else "仍未答啱。正確答案：${q.answer}。"
            )
            if (correct) {
                viewModelScope.launch { repository.markMistakeMasteredByExerciseId(q.id) }
                playStandardAudio()
            }
            return
        }
        judge(value, correct)
    }

    /** 聽音題答錯後，允許即刻再試一次（第一次答錯已記錄）。 */
    fun retryChoice() {
        val q = _ui.value.current ?: return
        if (q.type != ExerciseType.LISTEN_CHOICE) return
        if (!_ui.value.answered || _ui.value.isCorrect) return
        _ui.value = _ui.value.copy(
            answered = false,
            isCorrect = false,
            selectedOption = null,
            retrying = true,
            feedback = "再試一次：聽清楚，再揀一次。"
        )
    }

    fun submitPinyin() {
        val q = _ui.value.current ?: return
        val value = _ui.value.typed.trim().lowercase()
        if (value.isEmpty()) return
        judge(value, value == q.answer.trim().lowercase())
    }

    fun submitRealIme() {
        val q = _ui.value.current ?: return
        val value = _ui.value.realImeInput.trim()
        if (value.isEmpty()) return
        // 接受「打拼音」或「選字」兩種玩法：
        // mama 或 妈妈 都當啱，符合「打拼音 → 系統判斷 → 錯就更正」
        val normalized = value.lowercase().replace(" ", "")
        val pinyin = q.pinyinHint.trim().lowercase()
        val correct = value == q.answer.trim() || (pinyin.isNotBlank() && normalized == pinyin)
        judge(value, correct)
    }

    private fun judge(userInput: String, correct: Boolean) {
        val q = _ui.value.current ?: return
        if (_ui.value.answered) return

        val done = _ui.value.done + 1
        val right = _ui.value.right + if (correct) 1 else 0
        val streak = if (correct) _ui.value.streak + 1 else 0
        val best = maxOf(_ui.value.best, streak)

        viewModelScope.launch {
            repository.recordAnswer(
                exerciseId = q.id,
                exerciseType = q.type.name,
                mistakeType = mistakeType(q.type),
                userInput = userInput,
                isCorrect = correct
            )
            // 錯題答啱就自動喺錯題本清走
            if (correct) repository.markMistakeMasteredByExerciseId(q.id)
        }

        val feedback = if (correct) {
            if (q.pinyinHint.isNotBlank()) "正確。${q.answer}（${q.pinyinHint}）" else "正確。${q.answer}"
        } else {
            // 錯題重新入隊尾，稍後再遇
            queue.add(q)
            when (q.type) {
                ExerciseType.PINYIN_INPUT -> "拼錯咗。正確拼音：${q.answer}。已重新排入題流。"
                ExerciseType.REAL_IME -> "打錯咗。正確答案：${q.answer}；下次打 ${q.pinyinHint.ifBlank { q.answer }} 就得。"
                else -> "答錯咗。正確答案：${q.answer}。已重新排入題流。"
            }
        }

        _ui.value = _ui.value.copy(
            done = done,
            right = right,
            streak = streak,
            best = best,
            answered = true,
            isCorrect = correct,
            feedback = feedback
        )

        if (correct) playStandardAudio()
    }

    fun playStandardAudio() {
        val q = _ui.value.current ?: return
        val text = q.audioText.ifBlank { q.answer }
        // 優先播 res/raw 內置音頻，TTS 只作後備
        val ok = audioPlayer.play(q.id, text, settings.slowAudio)
        if (!ok) {
            _ui.value = _ui.value.copy(feedback = "音頻播放失敗：請確認媒體音量，或再試一次")
        }
    }

    fun toggleSlowAudio() {
        settings.slowAudio = !settings.slowAudio
        _ui.value = _ui.value.copy(slowAudio = settings.slowAudio)
    }

    fun toggleLanguage() {
        settings.traditional = !settings.traditional
        _ui.value = _ui.value.copy(traditional = settings.traditional)
    }

    fun toggleRecording() {
        if (recorder.isRecording()) {
            recorder.stop()
            _ui.value = _ui.value.copy(isRecording = false, feedback = "錄音已保存到本機，可播放對比")
        } else {
            val path = recorder.start()
            _ui.value = _ui.value.copy(isRecording = true, recordingPath = path, feedback = "正在錄音，再次點擊結束")
        }
    }

    fun playRecording() {
        _ui.value.recordingPath?.let { recorder.play(it) }
    }

    fun completeRecording() {
        val q = _ui.value.current ?: return
        viewModelScope.launch {
            repository.recordAnswer(
                exerciseId = q.id,
                exerciseType = q.type.name,
                mistakeType = "發音待練",
                userInput = _ui.value.recordingPath ?: "",
                isCorrect = true
            )
        }
        _ui.value = _ui.value.copy(feedback = "跟讀已完成。", answered = true, isCorrect = true)
    }

    fun markMistakeMastered(id: Long) {
        viewModelScope.launch { repository.markMistakeMastered(id) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            settings.clear()
        }
        resetFlow()
    }

    // ---- 自動升級 ----
    fun checkUpdate(force: Boolean = false) {
        if (!force && _updateDismissed.value) return
        viewModelScope.launch {
            _updateResult.value = updateRepo.checkUpdate()
        }
    }

    fun dismissUpdate() {
        _updateDismissed.value = true
    }

    fun downloadAndInstall(url: String) {
        if (_download.value.isDownloading) return
        viewModelScope.launch {
            _download.value = DownloadProgress(true, 0)
            try {
                val apk = updateRepo.downloadApk(url) { pct ->
                    _download.value = DownloadProgress(true, pct)
                }
                _download.value = DownloadProgress(false, 100, done = true)
                ApkInstaller.install(appContext, apk)   // 拉起系統安裝畫面
            } catch (e: Exception) {
                _download.value = DownloadProgress(false, 0, error = e.message ?: "下載失敗")
            }
        }
    }

    private fun mistakeType(type: ExerciseType): String = when (type) {
        ExerciseType.LISTEN_CHOICE -> "聽音混淆"
        ExerciseType.PINYIN_INPUT -> "拼寫錯誤"
        ExerciseType.REAL_IME -> "選字錯誤"
        ExerciseType.RECORD_COMPARE -> "發音待練"
    }

    override fun onCleared() {
        audioPlayer.release()
        recorder.release()
        super.onCleared()
    }
}
