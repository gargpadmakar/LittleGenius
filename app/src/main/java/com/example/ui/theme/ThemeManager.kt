package com.example.ui.theme

import com.example.data.local.SettingsDataStore
import com.example.domain.model.AppThemeOption
import com.example.domain.model.AppearanceMode
import com.example.domain.model.ThemePreference
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.runBlocking
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withTimeoutOrNull
import java.util.concurrent.atomic.AtomicInteger

/**
 * Centralized ThemeManager backed by SettingsDataStore as the single source of truth.
 * Preloads saved theme preferences before initial composition to prevent startup flickering
 * and serializes writes so rapid theme + mode selections remain strictly consistent.
 */
class ThemeManager(
    private val settingsDataStore: SettingsDataStore,
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO
) {
    private val scope = CoroutineScope(SupervisorJob() + dispatcher)
    private val writeMutex = Mutex()
    private val pendingWrites = AtomicInteger(0)

    private val _themeState = MutableStateFlow(ThemePreference())
    val themeState: StateFlow<ThemePreference> = _themeState.asStateFlow()

    private val _isLoaded = MutableStateFlow(false)
    val isLoaded: StateFlow<Boolean> = _isLoaded.asStateFlow()

    @Volatile
    private var lastRegularTheme: AppThemeOption = AppThemeOption.LITTLE_SUNSHINE

    init {
        scope.launch {
            settingsDataStore.themePreferenceFlow.collect { pref ->
                if (pref.themeOption != AppThemeOption.EYE_COMFORT) {
                    lastRegularTheme = pref.themeOption
                }
                if (pendingWrites.get() == 0) {
                    _themeState.value = pref
                }
                _isLoaded.value = true
            }
        }
    }

    fun preloadSync() {
        if (_isLoaded.value) return
        val initial = runBlocking(dispatcher) {
            withTimeoutOrNull(45L) {
                settingsDataStore.readInitialThemePreference()
            }
        }
        if (initial != null) {
            if (initial.themeOption != AppThemeOption.EYE_COMFORT) {
                lastRegularTheme = initial.themeOption
            }
            if (pendingWrites.get() == 0) {
                _themeState.value = initial
            }
        }
        _isLoaded.value = true
    }

    fun selectTheme(themeOption: AppThemeOption) {
        if (themeOption != AppThemeOption.EYE_COMFORT) {
            lastRegularTheme = themeOption
        }
        _themeState.value = _themeState.value.copy(themeOption = themeOption)
        pendingWrites.incrementAndGet()
        scope.launch {
            try {
                writeMutex.withLock {
                    settingsDataStore.setSelectedTheme(themeOption)
                }
            } finally {
                pendingWrites.decrementAndGet()
            }
        }
    }

    fun setEyeComfortEnabled(enabled: Boolean) {
        val target = if (enabled) AppThemeOption.EYE_COMFORT else lastRegularTheme
        selectTheme(target)
    }

    fun toggleEyeComfort() {
        val isActive = _themeState.value.themeOption == AppThemeOption.EYE_COMFORT
        setEyeComfortEnabled(!isActive)
    }

    fun setAppearanceMode(mode: AppearanceMode) {
        _themeState.value = _themeState.value.copy(appearanceMode = mode)
        pendingWrites.incrementAndGet()
        scope.launch {
            try {
                writeMutex.withLock {
                    settingsDataStore.setAppearanceMode(mode)
                }
            } finally {
                pendingWrites.decrementAndGet()
            }
        }
    }

    fun resetToDefault() {
        lastRegularTheme = AppThemeOption.LITTLE_SUNSHINE
        _themeState.value = ThemePreference(
            themeOption = AppThemeOption.LITTLE_SUNSHINE,
            appearanceMode = AppearanceMode.SYSTEM
        )
        pendingWrites.incrementAndGet()
        scope.launch {
            try {
                writeMutex.withLock {
                    settingsDataStore.resetThemeDefaults()
                }
            } finally {
                pendingWrites.decrementAndGet()
            }
        }
    }
}
