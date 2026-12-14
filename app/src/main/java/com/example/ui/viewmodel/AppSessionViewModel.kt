package com.example.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.data.local.ItemProgressEntity
import com.example.data.local.LearningSessionEntity
import com.example.data.local.StoryProgressEntity
import com.example.data.repository.LearningRepository
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.DailyJourneyStep
import com.example.domain.model.GardenRewardStatus
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.ParentSettings
import com.example.domain.model.RevisionRecommendation
import com.example.domain.model.SmartRevisionQuestion
import com.example.domain.model.SpeechSpeed
import com.example.domain.usecase.AchievementGardenUseCase
import com.example.domain.usecase.DailyLearningJourneyUseCase
import com.example.domain.usecase.SmartRevisionUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class AppSessionViewModel(
    private val repository: LearningRepository,
    val audioEngine: AudioEngine,
    private val smartRevisionUseCase: SmartRevisionUseCase,
    private val achievementGardenUseCase: AchievementGardenUseCase,
    private val dailyLearningJourneyUseCase: DailyLearningJourneyUseCase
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

    val storyProgressMap: StateFlow<Map<String, StoryProgressEntity>> = repository.storyProgressMap
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyMap()
        )

    val recentSessions: StateFlow<List<LearningSessionEntity>> = repository.recentSessions
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = emptyList()
        )

    val totalSessionsCount: StateFlow<Int> = repository.totalSessionsCount
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0
        )

    val todayLearningSeconds: StateFlow<Long> = repository.todayLearningSeconds
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = 0L
        )

    val continueLearningInfo: StateFlow<ContinueLearningInfo> = repository.continueLearningInfo
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = ContinueLearningInfo()
        )

    val revisionRecommendations: StateFlow<List<RevisionRecommendation>> = combine(
        dashboardStats,
        itemProgressMap,
        storyProgressMap
    ) { stats, progress, stories ->
        smartRevisionUseCase.buildRecommendations(stats, progress, stories)
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val gardenRewards: StateFlow<List<GardenRewardStatus>> = combine(
        dashboardStats,
        itemProgressMap,
        storyProgressMap,
        repository.unlockedGardenRewardsMap
    ) { stats, progress, stories, unlocked ->
        val evaluated = achievementGardenUseCase.evaluateRewards(stats, progress, stories, unlocked)
        val newlyUnlockedIds = evaluated
            .filter { it.isUnlocked && !unlocked.containsKey(it.spec.id) }
            .map { it.spec.id }
        if (newlyUnlockedIds.isNotEmpty()) {
            viewModelScope.launch {
                repository.persistUnlockedGardenRewards(newlyUnlockedIds)
            }
        }
        evaluated
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = emptyList()
    )

    val dailyJourneySteps: StateFlow<List<DailyJourneyStep>> = repository.todayCompletedJourneySteps
        .map { completed -> dailyLearningJourneyUseCase.buildTodaySteps(completed) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5_000),
            initialValue = dailyLearningJourneyUseCase.buildTodaySteps(emptySet())
        )

    private var isForegroundActive = true
    private var activeSecondsInSession = 0L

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
                    activeSecondsInSession += 10L
                    repository.addLearningSeconds(10L)
                }
            }
        }
    }

    fun getActiveSessionMinutes(): Int = (activeSecondsInSession / 60L).toInt()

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

    fun buildSmartRevisionSession(recentlyAskedIds: Set<String> = emptySet()): List<SmartRevisionQuestion> =
        smartRevisionUseCase.generateSmartRevisionSession(itemProgressMap.value, recentlyAskedIds)

    fun toggleStoryFavorite(storyId: String) {
        viewModelScope.launch { repository.toggleStoryFavorite(storyId) }
    }

    fun recordStoryPageRead(storyId: String, pageIndex: Int, completedStory: Boolean) {
        viewModelScope.launch {
            repository.recordStoryPageRead(storyId, pageIndex, completedStory)
        }
    }

    fun completeJourneyStep(stepId: String) {
        viewModelScope.launch { repository.markJourneyStepCompleted(stepId) }
    }

    fun logCustomSession(category: LearningCategory, label: String, durationSeconds: Long = 45L) {
        viewModelScope.launch { repository.logCustomSession(category, label, durationSeconds) }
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

    fun setVoiceActivitiesEnabled(enabled: Boolean) {
        viewModelScope.launch { repository.setVoiceActivitiesEnabled(enabled) }
    }

    fun setAudioVolumePercent(percent: Int) {
        viewModelScope.launch { repository.setAudioVolumePercent(percent) }
    }

    fun setDailyTimeLimitMinutes(minutes: Int) {
        viewModelScope.launch { repository.setDailyTimeLimitMinutes(minutes) }
    }

    fun setCategoryHidden(categoryId: String, hidden: Boolean) {
        viewModelScope.launch { repository.setCategoryHidden(categoryId, hidden) }
    }

    fun resetProgress() {
        viewModelScope.launch {
            activeSecondsInSession = 0L
            repository.resetAllProgress()
        }
    }

    override fun onCleared() {
        super.onCleared()
        audioEngine.stopSpeaking()
    }
}
