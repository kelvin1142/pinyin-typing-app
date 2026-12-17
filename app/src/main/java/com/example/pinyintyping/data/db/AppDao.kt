package com.example.pinyintyping.data.db

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {

    @Query("SELECT * FROM progress WHERE id = 1")
    fun observeProgress(): Flow<ProgressEntity?>

    @Query("SELECT * FROM progress WHERE id = 1")
    suspend fun progressOnce(): ProgressEntity?

    @Upsert
    suspend fun upsertProgress(progress: ProgressEntity)

    @Query("UPDATE progress SET currentDay = :day WHERE id = 1")
    suspend fun updateCurrentDay(day: Int)

    @Query("UPDATE progress SET completedLessons = completedLessons + 1, streakDays = 1 WHERE id = 1")
    suspend fun markLessonCompleted()

    @Query("UPDATE progress SET totalAttempts = totalAttempts + 1, totalCorrect = totalCorrect + :correct WHERE id = 1")
    suspend fun addAttempt(correct: Int)

    @Insert
    suspend fun insertMistake(mistake: MistakeEntity)

    @Insert
    suspend fun insertAttempt(attempt: AttemptEntity)

    @Query("SELECT * FROM mistakes WHERE mastered = 0 ORDER BY id DESC")
    fun observeOpenMistakes(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE mastered = 0")
    suspend fun openMistakesOnce(): List<MistakeEntity>

    @Query("SELECT DISTINCT exerciseId FROM attempts")
    suspend fun attemptedExerciseIds(): List<String>

    @Query("SELECT * FROM mistakes WHERE exerciseId = :exerciseId AND mastered = 0 LIMIT 1")
    suspend fun findOpenMistake(exerciseId: String): MistakeEntity?

    @Query("UPDATE mistakes SET reviewCount = reviewCount + 1 WHERE id = :id")
    suspend fun increaseReviewCount(id: Long)

    @Query("UPDATE mistakes SET mastered = 1 WHERE id = :id")
    suspend fun markMistakeMastered(id: Long)

    @Query("UPDATE mistakes SET mastered = 1 WHERE exerciseId = :exerciseId AND mastered = 0")
    suspend fun markMistakeMasteredByExerciseId(exerciseId: String)

    @Query("DELETE FROM progress")
    suspend fun clearProgress()

    @Query("DELETE FROM mistakes")
    suspend fun clearMistakes()

    @Query("DELETE FROM attempts")
    suspend fun clearAttempts()
}
