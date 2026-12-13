package com.example

import android.app.Application
import com.example.audio.AudioEngine
import com.example.di.appModule
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.startKoin

class LittleGeniusApp : Application() {
    override fun onCreate() {
        super.onCreate()
        startKoin {
            androidContext(this@LittleGeniusApp)
            modules(appModule)
        }
    }

    override fun onTerminate() {
        runCatching { getKoin().getOrNull<AudioEngine>()?.release() }
        super.onTerminate()
    }
}
