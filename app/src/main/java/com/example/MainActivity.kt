package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.clearAndSetSemantics
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.ui.navigation.LittleGeniusNavHost
import com.example.ui.screens.AnimatedSplashScreen
import com.example.ui.theme.AppTheme
import com.example.ui.theme.ThemeManager
import com.example.ui.viewmodel.AppSessionViewModel
import org.koin.android.ext.android.inject
import org.koin.androidx.compose.koinViewModel

class MainActivity : ComponentActivity() {

    private val themeManager: ThemeManager by inject()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        themeManager.preloadSync()

        setContent {
            val themePreference by themeManager.themeState.collectAsStateWithLifecycle()

            AppTheme(
                themeOption = themePreference.themeOption,
                appearanceMode = themePreference.appearanceMode
            ) {
                val sessionViewModel: AppSessionViewModel = koinViewModel()
                val lifecycleOwner = LocalLifecycleOwner.current
                var showSplash by rememberSaveable { mutableStateOf(true) }
                val restoreLightBars = !AppTheme.colors.isDark

                DisposableEffect(lifecycleOwner, sessionViewModel) {
                    val observer = LifecycleEventObserver { _, event ->
                        when (event) {
                            Lifecycle.Event.ON_RESUME -> sessionViewModel.setForegroundActive(true)
                            Lifecycle.Event.ON_PAUSE,
                            Lifecycle.Event.ON_STOP -> sessionViewModel.setForegroundActive(false)
                            else -> Unit
                        }
                    }
                    lifecycleOwner.lifecycle.addObserver(observer)
                    onDispose {
                        lifecycleOwner.lifecycle.removeObserver(observer)
                        sessionViewModel.setForegroundActive(false)
                    }
                }

                Box(modifier = Modifier.fillMaxSize()) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .then(if (showSplash) Modifier.clearAndSetSemantics {} else Modifier)
                    ) {
                        LittleGeniusNavHost(
                            sessionViewModel = sessionViewModel,
                            themeManager = themeManager,
                            splashFinished = !showSplash
                        )
                    }

                    if (showSplash) {
                        AnimatedSplashScreen(
                            audioEngine = sessionViewModel.audioEngine,
                            restoreLightSystemBars = restoreLightBars,
                            onFinished = { showSplash = false }
                        )
                    }
                }
            }
        }
    }
}
