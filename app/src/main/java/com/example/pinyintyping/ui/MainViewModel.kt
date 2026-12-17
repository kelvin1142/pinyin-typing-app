package com.example.pinyintyping.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.pinyintyping.audio.AndroidTts
import com.example.pinyintyping.audio.AudioRecorder
import com.example.pinyintyping.data.db.AppDatabase
import com.example.pinyintyping.data.model.Exercise
import com.example.pinyintyping.data.model.ExerciseType
import com.example.pinyintyping.data.model.Lesson
import com.example.pinyintyping.data.model.SeedData
import com.example.pinyintyping.data.repo.AppRepository
import com.example.pinyintyping.data.repo.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

data class LessonUiState(
    val lesson: Lesson? = null,
    val index: Int = 0,
    val input: String = "",
    val realImeInput: String = "",
    val feedback: String? = null,
    val isCorrect: Boolean? = null,
    val finished: Boolean = false,
    val slowAudio: Boolean = false,
    val traditional: Boolean = true,
    val isRecording: Boolean = false,
    val recordingPath: String? = null
)

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val repository = AppRepository(AppDatabase.get(app).dao())
    private val settings = SettingsRepository(app)
    private val tts = AndroidTts(app)
    private val recorder = AudioRecorder(app)

    val progress = repository.observeProgress()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val mistakes = repository.observeOpenMistakes()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    private val _ui = MutableStateFlow(
        LessonUiState(
            slowAudio = settings.slowAudio,
            traditional = settings.traditional
        )
    )
    val ui: StateFlow<LessonUiState> = _ui.asStateFlow()

    init {
        viewModelScope.launch { repository.ensureProgress() }
    }

    fun startLesson(day: Int) {
        val lesson = SeedData.lesson(day)
        viewModelScope.launch { repository.setCurrentDay(day) }
        _ui.value = LessonUiState(
            lesson = lesson,
            slowAudio = settings.slowAudio,
            traditional = settings.traditional
        )
    }

    private fun currentExercise(): Exercise? =
        _ui.value.lesson?.exercises?.getOrNull(_ui.value.index)

    fun onInputChange(value: String) {
        _ui.value = _ui.value.copy(input = value, feedback = null, isCorrect = null)
    }

    fun onRealImeChange(value: String) {
        _ui.value = _ui.value.copy(realImeInput = value, feedback = null, isCorrect = null)
    }

    fun onKeyPress(key: String) {
        if (key == "del") {
            _ui.value = _ui.value.copy(input = _ui.value.input.dropLast(1))
        } else {
            _ui.value = _ui.value.copy(input = _ui.value.input + key.lowercase())
        }
    }

    fun submitChoice(option: String) {
        val exercise = currentExercise() ?: return
        val correct = option == exercise.answer
        submit(exercise, option, correct)
    }

    fun submitPinyin() {
        val exercise = currentExercise() ?: return
        val value = _ui.value.input.trim().lowercase()
        if (value.isBlank()) {
            _ui.value = _ui.value.copy(feedback = "请先输入拼音", isCorrect = null)
            return
        }
        submit(exercise, value, value == exercise.answer.trim().lowercase())
    }

    fun submitRealIme() {
        val exercise = currentExercise() ?: return
        val value = _ui.value.realImeInput.trim()
        if (value.isBlank()) {
            _ui.value = _ui.value.copy(feedback = "请先用拼音输入法输入词语", isCorrect = null)
            return
        }
        submit(exercise, value, value == exercise.answer.trim())
    }

    private fun submit(exercise: Exercise, userInput: String, correct: Boolean) {
        viewModelScope.launch {
            repository.recordAnswer(
                exerciseId = exercise.id,
                exerciseType = exercise.type.name,
                mistakeType = mistakeType(exercise.type),
                userInput = userInput,
                isCorrect = correct
            )
        }

        val feedback = if (correct) {
            "正确。${exercise.breakdown?.let { "拆解：$it" } ?: ""}".trim()
        } else {
            "再试一次。正确答案：${exercise.answer}${exercise.hint?.let { "。提示：$it" } ?: ""}"
        }

        _ui.value = _ui.value.copy(feedback = feedback, isCorrect = correct)
    }

    fun nextExercise() {
        val lesson = _ui.value.lesson ?: return
        val nextIndex = _ui.value.index + 1
        if (nextIndex < lesson.exercises.size) {
            _ui.value = _ui.value.copy(
                index = nextIndex,
                input = "",
                realImeInput = "",
                feedback = null,
                isCorrect = null,
                isRecording = false,
                recordingPath = null
            )
        } else {
            viewModelScope.launch {
                repository.markLessonCompleted()
                repository.setCurrentDay((lesson.day % 7) + 1)
            }
            _ui.value = _ui.value.copy(
                finished = true,
                feedback = "本课完成，明天继续。"
            )
        }
    }

    fun playStandardAudio(slow: Boolean? = null) {
        val exercise = currentExercise() ?: return
        val text = exercise.audioText.ifBlank { exercise.answer }
        tts.speak(text, slow ?: settings.slowAudio)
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
            _ui.value = _ui.value.copy(isRecording = false, feedback = "录音已保存到本机，可播放对比")
        } else {
            val path = recorder.start()
            _ui.value = _ui.value.copy(
                isRecording = true,
                recordingPath = path,
                feedback = "正在录音，再次点击结束"
            )
        }
    }

    fun playRecording() {
        _ui.value.recordingPath?.let { recorder.play(it) }
    }

    fun completeRecording() {
        currentExercise()?.let { exercise ->
            viewModelScope.launch {
                repository.recordAnswer(
                    exerciseId = exercise.id,
                    exerciseType = exercise.type.name,
                    mistakeType = "发音待练",
                    userInput = _ui.value.recordingPath ?: "",
                    isCorrect = true
                )
            }
        }
        _ui.value = _ui.value.copy(
            feedback = "跟读已完成，可继续下一题",
            isCorrect = true
        )
    }

    fun markMistakeMastered(id: Long) {
        viewModelScope.launch { repository.markMistakeMastered(id) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            repository.resetProgress()
            settings.clear()
            _ui.value = LessonUiState(
                slowAudio = false,
                traditional = true
            )
        }
    }

    private fun mistakeType(type: ExerciseType): String = when (type) {
        ExerciseType.LISTEN_CHOICE -> "听音混淆"
        ExerciseType.PINYIN_INPUT -> "拼写错误"
        ExerciseType.REAL_IME -> "选字错误"
        ExerciseType.RECORD_COMPARE -> "发音待练"
    }

    override fun onCleared() {
        tts.shutdown()
        recorder.release()
        super.onCleared()
    }
}
