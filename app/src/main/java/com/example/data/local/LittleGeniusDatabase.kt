package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ItemProgressEntity::class,
        ModuleProgressEntity::class,
        LearningStatsEntity::class,
        StoryProgressEntity::class,
        GardenRewardEntity::class,
        LearningSessionEntity::class,
        DailyJourneyEntity::class
    ],
    version = 3,
    exportSchema = false
)
abstract class LittleGeniusDatabase : RoomDatabase() {
    abstract fun progressDao(): LearningProgressDao

    companion object {
        val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE item_progress ADD COLUMN attemptCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE item_progress ADD COLUMN revisedCount INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `module_progress` (
                        `categoryId` TEXT NOT NULL,
                        `visitedCount` INTEGER NOT NULL,
                        `activitiesCompleted` INTEGER NOT NULL,
                        `quizAttempts` INTEGER NOT NULL,
                        `quizCorrect` INTEGER NOT NULL,
                        `revisionsCompleted` INTEGER NOT NULL,
                        `lastVisitedMs` INTEGER NOT NULL,
                        PRIMARY KEY(`categoryId`)
                    )
                    """.trimIndent()
                )
            }
        }

        val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE module_progress ADD COLUMN lastRevisedMs INTEGER NOT NULL DEFAULT 0")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `story_progress` (
                        `storyId` TEXT NOT NULL,
                        `isFavorite` INTEGER NOT NULL,
                        `completedCount` INTEGER NOT NULL,
                        `lastPageIndex` INTEGER NOT NULL,
                        `lastReadMs` INTEGER NOT NULL,
                        PRIMARY KEY(`storyId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `garden_rewards` (
                        `rewardId` TEXT NOT NULL,
                        `unlockedAtMs` INTEGER NOT NULL,
                        `placedInGarden` INTEGER NOT NULL,
                        PRIMARY KEY(`rewardId`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `learning_sessions` (
                        `sessionId` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `activityLabel` TEXT NOT NULL,
                        `durationSeconds` INTEGER NOT NULL,
                        `dateKey` TEXT NOT NULL,
                        `timestampMs` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `daily_journey` (
                        `dateKey` TEXT NOT NULL,
                        `completedStepIdsCsv` TEXT NOT NULL,
                        `updatedMs` INTEGER NOT NULL,
                        PRIMARY KEY(`dateKey`)
                    )
                    """.trimIndent()
                )
            }
        }
    }
}
