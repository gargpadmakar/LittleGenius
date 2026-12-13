package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "item_progress")
data class ItemProgressEntity(
    @PrimaryKey val itemId: String,
    val categoryId: String,
    val introducedCount: Int = 0,
    val correctCount: Int = 0,
    val starsEarned: Int = 0,
    val lastPracticedMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "learning_stats")
data class LearningStatsEntity(
    @PrimaryKey val key: String = "global",
    val totalLearningSeconds: Long = 0L,
    val gamesCompleted: Int = 0,
    val bonusStars: Int = 0
)
