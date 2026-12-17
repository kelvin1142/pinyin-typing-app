package com.example.pinyintyping.data.db

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "progress")
data class ProgressEntity(
    @PrimaryKey val id: Int = 1,
    val currentDay: Int = 1,
    val completedLessons: Int = 0,
    val totalCorrect: Int = 0,
    val totalAttempts: Int = 0,
    val streakDays: Int = 0
)

@Entity(tableName = "mistakes")
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val exerciseType: String,
    val mistakeType: String,
    val reviewCount: Int = 0,
    val mastered: Boolean = false
)

@Entity(tableName = "attempts")
data class AttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val exerciseId: String,
    val userInput: String,
    val isCorrect: Boolean,
    val createdAt: Long = System.currentTimeMillis()
)
