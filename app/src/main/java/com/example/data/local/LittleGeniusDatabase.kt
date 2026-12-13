package com.example.data.local

import androidx.room.Database
import androidx.room.RoomDatabase

@Database(
    entities = [ItemProgressEntity::class, LearningStatsEntity::class],
    version = 1,
    exportSchema = false
)
abstract class LittleGeniusDatabase : RoomDatabase() {
    abstract fun progressDao(): LearningProgressDao
}
