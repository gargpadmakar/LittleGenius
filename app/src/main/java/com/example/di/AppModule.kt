package com.example.di

import androidx.room.Room
import com.example.audio.AudioEngine
import com.example.data.local.LittleGeniusDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.LearningRepository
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
            .addMigrations(LittleGeniusDatabase.MIGRATION_1_2)
            .build()
    }

    single { get<LittleGeniusDatabase>().progressDao() }
    single { SettingsDataStore(androidContext()) }
    single { ThemeManager(get()) }
    single { LearningRepository(get(), get()) }
    single { AudioEngine(androidContext()) }

    viewModel { AppSessionViewModel(get(), get()) }
    viewModel { GameViewModel(get(), get()) }
}
