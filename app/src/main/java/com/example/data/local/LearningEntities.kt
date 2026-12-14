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
    val lastPracticedMs: Long = System.currentTimeMillis(),
    val attemptCount: Int = 0,
    val revisedCount: Int = 0
)

@Entity(tableName = "module_progress")
data class ModuleProgressEntity(
    @PrimaryKey val categoryId: String,
    val visitedCount: Int = 0,
    val activitiesCompleted: Int = 0,
    val quizAttempts: Int = 0,
    val quizCorrect: Int = 0,
    val revisionsCompleted: Int = 0,
    val lastVisitedMs: Long = System.currentTimeMillis(),
    val lastRevisedMs: Long = 0L
)

@Entity(tableName = "learning_stats")
data class LearningStatsEntity(
    @PrimaryKey val key: String = "global",
    val totalLearningSeconds: Long = 0L,
    val gamesCompleted: Int = 0,
    val bonusStars: Int = 0
)

@Entity(tableName = "story_progress")
data class StoryProgressEntity(
    @PrimaryKey val storyId: String,
    val isFavorite: Boolean = false,
    val completedCount: Int = 0,
    val lastPageIndex: Int = 0,
    val lastReadMs: Long = 0L
)

@Entity(tableName = "garden_rewards")
data class GardenRewardEntity(
    @PrimaryKey val rewardId: String,
    val unlockedAtMs: Long = System.currentTimeMillis(),
    val placedInGarden: Boolean = true
)

@Entity(tableName = "learning_sessions")
data class LearningSessionEntity(
    @PrimaryKey(autoGenerate = true) val sessionId: Long = 0L,
    val categoryId: String,
    val activityLabel: String,
    val durationSeconds: Long = 0L,
    val dateKey: String,
    val timestampMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_journey")
data class DailyJourneyEntity(
    @PrimaryKey val dateKey: String,
    val completedStepIdsCsv: String = "",
    val updatedMs: Long = System.currentTimeMillis()
)
