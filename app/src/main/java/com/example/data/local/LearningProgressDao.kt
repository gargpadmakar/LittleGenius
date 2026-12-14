package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface LearningProgressDao {

    @Query("SELECT * FROM item_progress")
    fun observeAllProgress(): Flow<List<ItemProgressEntity>>

    @Query("SELECT * FROM item_progress WHERE itemId = :itemId LIMIT 1")
    suspend fun getProgressForItem(itemId: String): ItemProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertItemProgress(progress: ItemProgressEntity)

    @Query("SELECT * FROM module_progress")
    fun observeAllModuleProgress(): Flow<List<ModuleProgressEntity>>

    @Query("SELECT * FROM module_progress WHERE categoryId = :categoryId LIMIT 1")
    suspend fun getModuleProgress(categoryId: String): ModuleProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertModuleProgress(progress: ModuleProgressEntity)

    @Query("SELECT * FROM learning_stats WHERE `key` = 'global' LIMIT 1")
    fun observeGlobalStats(): Flow<LearningStatsEntity?>

    @Query("SELECT * FROM learning_stats WHERE `key` = 'global' LIMIT 1")
    suspend fun getGlobalStats(): LearningStatsEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGlobalStats(stats: LearningStatsEntity)

    // Story Progress
    @Query("SELECT * FROM story_progress")
    fun observeAllStoryProgress(): Flow<List<StoryProgressEntity>>

    @Query("SELECT * FROM story_progress WHERE storyId = :storyId LIMIT 1")
    suspend fun getStoryProgress(storyId: String): StoryProgressEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertStoryProgress(storyProgress: StoryProgressEntity)

    // Achievement Garden
    @Query("SELECT * FROM garden_rewards")
    fun observeGardenRewards(): Flow<List<GardenRewardEntity>>

    @Query("SELECT * FROM garden_rewards WHERE rewardId = :rewardId LIMIT 1")
    suspend fun getGardenReward(rewardId: String): GardenRewardEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertGardenReward(reward: GardenRewardEntity)

    // Learning Sessions History
    @Query("SELECT * FROM learning_sessions ORDER BY timestampMs DESC LIMIT 20")
    fun observeRecentSessions(): Flow<List<LearningSessionEntity>>

    @Query("SELECT COUNT(*) FROM learning_sessions")
    fun observeTotalSessionsCount(): Flow<Int>

    @Query("SELECT COALESCE(SUM(durationSeconds), 0) FROM learning_sessions WHERE dateKey = :dateKey")
    fun observeLearningSecondsForDate(dateKey: String): Flow<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertLearningSession(session: LearningSessionEntity)

    // Daily Journey
    @Query("SELECT * FROM daily_journey WHERE dateKey = :dateKey LIMIT 1")
    fun observeDailyJourney(dateKey: String): Flow<DailyJourneyEntity?>

    @Query("SELECT * FROM daily_journey WHERE dateKey = :dateKey LIMIT 1")
    suspend fun getDailyJourney(dateKey: String): DailyJourneyEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyJourney(journey: DailyJourneyEntity)

    // Clear All
    @Query("DELETE FROM item_progress")
    suspend fun clearAllProgress()

    @Query("DELETE FROM module_progress")
    suspend fun clearAllModuleProgress()

    @Query("DELETE FROM learning_stats")
    suspend fun clearGlobalStats()

    @Query("DELETE FROM story_progress")
    suspend fun clearStoryProgress()

    @Query("DELETE FROM garden_rewards")
    suspend fun clearGardenRewards()

    @Query("DELETE FROM learning_sessions")
    suspend fun clearLearningSessions()

    @Query("DELETE FROM daily_journey")
    suspend fun clearDailyJourney()
}
