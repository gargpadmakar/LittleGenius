package com.example.di

import androidx.room.Room
import com.example.audio.AudioEngine
import com.example.data.local.LittleGeniusDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.LearningRepository
import com.example.domain.usecase.AchievementGardenUseCase
import com.example.domain.usecase.DailyLearningJourneyUseCase
import com.example.domain.usecase.SmartRevisionUseCase
import com.example.ui.theme.ThemeManager
import com.example.ui.viewmodel.AppSessionViewModel
import com.example.ui.viewmodel.GameViewModel
import org.koin.android.ext.koin.androidContext
import org.koin.core.module.dsl.viewModel
import org.koin.dsl.module

val appModule = module {
    single {
        Room.databaseBuilder(
            androidContext(),
            LittleGeniusDatabase::class.java,
            "little_genius_db"
        )
            .setJournalMode(androidx.room.RoomDatabase.JournalMode.WRITE_AHEAD_LOGGING)
            .addMigrations(
                LittleGeniusDatabase.MIGRATION_1_2,
                LittleGeniusDatabase.MIGRATION_2_3
            )
            .build()
    }

    single { get<LittleGeniusDatabase>().progressDao() }
    single { SettingsDataStore(androidContext()) }
    single { ThemeManager(get()) }
    single { LearningRepository(get(), get()) }
    single { AudioEngine(androidContext()) }
    single { SmartRevisionUseCase() }
    single { AchievementGardenUseCase() }
    single { DailyLearningJourneyUseCase() }

    viewModel { AppSessionViewModel(get(), get(), get(), get(), get()) }
    viewModel { GameViewModel(get(), get()) }
}
