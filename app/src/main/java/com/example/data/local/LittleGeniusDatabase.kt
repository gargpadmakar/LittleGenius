package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [ItemProgressEntity::class, ModuleProgressEntity::class, LearningStatsEntity::class],
    version = 2,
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
    }
}
