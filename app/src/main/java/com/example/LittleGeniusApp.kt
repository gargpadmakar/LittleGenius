package com.example

import android.app.Application
import com.example.audio.AudioEngine
import com.example.di.appModule
import org.koin.android.ext.android.getKoin
import org.koin.android.ext.koin.androidContext
import org.koin.core.context.GlobalContext
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin

class LittleGeniusApp : Application() {
    override fun onCreate() {
        super.onCreate()
        if (GlobalContext.getOrNull() == null) {
            startKoin {
                androidContext(this@LittleGeniusApp)
                modules(appModule)
            }
        }
    }

    override fun onTerminate() {
        runCatching { getKoin().getOrNull<AudioEngine>()?.release() }
        runCatching { stopKoin() }
        super.onTerminate()
    }
}
