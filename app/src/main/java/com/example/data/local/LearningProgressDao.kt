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

    @Query("DELETE FROM item_progress")
    suspend fun clearAllProgress()

    @Query("DELETE FROM module_progress")
    suspend fun clearAllModuleProgress()

    @Query("DELETE FROM learning_stats")
    suspend fun clearGlobalStats()
}
