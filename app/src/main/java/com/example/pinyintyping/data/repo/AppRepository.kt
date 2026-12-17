package com.example.pinyintyping.data.repo

import com.example.pinyintyping.data.db.AppDao
import com.example.pinyintyping.data.db.AttemptEntity
import com.example.pinyintyping.data.db.MistakeEntity
import com.example.pinyintyping.data.db.ProgressEntity
import kotlinx.coroutines.flow.firstOrNull

class AppRepository(private val dao: AppDao) {

    fun observeProgress() = dao.observeProgress()

    fun observeOpenMistakes() = dao.observeOpenMistakes()

    suspend fun openMistakesOnce() = dao.openMistakesOnce()

    suspend fun attemptedExerciseIds(): Set<String> = dao.attemptedExerciseIds().toSet()

    suspend fun ensureProgress() {
        if (dao.progressOnce() == null) {
            dao.upsertProgress(ProgressEntity())
        }
    }

    suspend fun setCurrentDay(day: Int) {
        ensureProgress()
        dao.updateCurrentDay(day)
    }

    suspend fun resetProgress() {
        dao.clearProgress()
        dao.clearMistakes()
        dao.clearAttempts()
        ensureProgress()
    }

    suspend fun recordAnswer(
        exerciseId: String,
        exerciseType: String,
        mistakeType: String,
        userInput: String,
        isCorrect: Boolean
    ) {
        ensureProgress()
        dao.insertAttempt(
            AttemptEntity(
                exerciseId = exerciseId,
                userInput = userInput,
                isCorrect = isCorrect
            )
        )
        dao.addAttempt(if (isCorrect) 1 else 0)

        if (!isCorrect) {
            val existing = dao.findOpenMistake(exerciseId)
            if (existing == null) {
                dao.insertMistake(
                    MistakeEntity(
                        exerciseId = exerciseId,
                        exerciseType = exerciseType,
                        mistakeType = mistakeType
                    )
                )
            } else {
                dao.increaseReviewCount(existing.id)
            }
        }
    }

    suspend fun markLessonCompleted() {
        ensureProgress()
        dao.markLessonCompleted()
    }

    suspend fun markMistakeMastered(id: Long) {
        dao.markMistakeMastered(id)
    }

    suspend fun markMistakeMasteredByExerciseId(exerciseId: String) {
        dao.markMistakeMasteredByExerciseId(exerciseId)
    }
}
