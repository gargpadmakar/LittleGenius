package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.data.local.ItemProgressEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.ParentSettings
import com.example.domain.model.SpeechSpeed
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AppSessionViewModel(
    private val repository: LearningRepository,
    val audioEngine: AudioEngine
) : ViewModel() {

    val settings: StateFlow<ParentSettings> = repository.parentSettings
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = ParentSettings()
        )

    val dashboardStats: StateFlow<LearningDashboardStats> = repository.dashboardStats
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = LearningDashboardStats()
        )

    val itemProgressMap: StateFlow<Map<String, ItemProgressEntity>> = repository.itemProgressMap
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap()
        )

    val continueLearningInfo: StateFlow<ContinueLearningInfo> = repository.continueLearningInfo
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ContinueLearningInfo()
        )

    private var isForegroundActive = true

    init {
        viewModelScope.launch {
            settings.collectLatest { current ->
                audioEngine.updateSettings(current)
            }
        }

        // Accumulate active learning time locally every 10 seconds while in foreground
        viewModelScope.launch {
            while (isActive) {
                delay(10_000L)
                if (isForegroundActive) {
                    repository.addLearningSeconds(10L)
                }
            }
        }
    }

    fun setForegroundActive(active: Boolean) {
        isForegroundActive = active
        if (!active) {
            audioEngine.stopSpeaking()
        }
    }

    fun recordModuleVisited(category: LearningCategory) {
        viewModelScope.launch {
            repository.recordModuleVisited(category)
        }
    }

    fun recordCardViewed(
        itemId: String,
        category: LearningCategory,
        displayLabel: String = "",
        itemIndex: Int = 0
    ) {
        viewModelScope.launch {
            repository.recordItemIntroduced(itemId, category)
            if (displayLabel.isNotBlank()) {
                repository.updateLastLearningActivity(category, displayLabel, itemIndex)
            }
        }
    }

    fun recordActivityStar(
        itemId: String,
        category: LearningCategory,
        starsToAdd: Int = 2
    ) {
        viewModelScope.launch {
            repository.recordGameCorrect(itemId, category, starsToAdd)
        }
    }

    fun recordQuizAttempt(
        itemId: String,
        category: LearningCategory,
        isCorrect: Boolean,
        starsToAdd: Int = 2
    ) {
        viewModelScope.launch {
            repository.recordQuizAttempt(itemId, category, isCorrect, starsToAdd)
        }
    }

    fun recordActivityCompleted(category: LearningCategory, bonusStars: Int = 2) {
        viewModelScope.launch {
            repository.recordActivityCompleted(category, bonusStars)
        }
    }

    fun recordRevisionCompleted(
        itemId: String,
        category: LearningCategory,
        starsToAdd: Int = 1
    ) {
        viewModelScope.launch {
            repository.recordRevisionCompleted(itemId, category, starsToAdd)
        }
    }

    fun setVoiceEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setVoiceEnabled(enabled) }
    }

    fun setSoundEffectsEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setSoundEffectsEnabled(enabled) }
    }

    fun setAutoSpeakOnCard(enabled: Boolean) {
        viewModelScope.launch { repository.setAutoSpeakOnCard(enabled) }
    }

    fun setSpeechSpeed(speed: SpeechSpeed) {
        viewModelScope.launch { repository.setSpeechSpeed(speed) }
    }

    fun setHindiPromptEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setHindiPromptEnabled(enabled) }
    }

    fun resetProgress() {
        viewModelScope.launch { repository.resetAllProgress() }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stopSpeaking()
    }
}
