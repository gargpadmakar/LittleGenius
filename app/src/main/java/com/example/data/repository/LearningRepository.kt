package com.example.data.repository

import com.example.data.local.DailyJourneyEntity
import com.example.data.local.GardenRewardEntity
import com.example.data.local.ItemProgressEntity
import com.example.data.local.LearningProgressDao
import com.example.data.local.LearningSessionEntity
import com.example.data.local.LearningStatsEntity
import com.example.data.local.ModuleProgressEntity
import com.example.data.local.SettingsDataStore
import com.example.data.local.StoryProgressEntity
import com.example.domain.model.CategoryProgressSummary
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.ParentSettings
import com.example.domain.model.SpeechSpeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class LearningRepository(
    private val progressDao: LearningProgressDao,
    private val settingsDataStore: SettingsDataStore
) {

    private fun currentDateKey(): String =
        SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

    val parentSettings: Flow<ParentSettings> = settingsDataStore.settingsFlow
    val continueLearningInfo: Flow<ContinueLearningInfo> = settingsDataStore.continueLearningFlow

    val itemProgressMap: Flow<Map<String, ItemProgressEntity>> =
        progressDao.observeAllProgress().map { list ->
            list.associateBy { it.itemId }
        }

    val storyProgressMap: Flow<Map<String, StoryProgressEntity>> =
        progressDao.observeAllStoryProgress().map { list ->
            list.associateBy { it.storyId }
        }

    val unlockedGardenRewardsMap: Flow<Map<String, Long>> =
        progressDao.observeGardenRewards().map { list ->
            list.associate { it.rewardId to it.unlockedAtMs }
        }

    val recentSessions: Flow<List<LearningSessionEntity>> =
        progressDao.observeRecentSessions()

    val totalSessionsCount: Flow<Int> =
        progressDao.observeTotalSessionsCount()

    val todayLearningSeconds: Flow<Long> =
        progressDao.observeLearningSecondsForDate(currentDateKey())

    val todayCompletedJourneySteps: Flow<Set<String>> =
        progressDao.observeDailyJourney(currentDateKey()).map { entity ->
            entity?.completedStepIdsCsv
                ?.split(',')
                ?.map { it.trim() }
                ?.filter { it.isNotEmpty() }
                ?.toSet()
                ?: emptySet()
        }

    val dashboardStats: Flow<LearningDashboardStats> = combine(
        progressDao.observeAllProgress(),
        progressDao.observeAllModuleProgress(),
        progressDao.observeGlobalStats()
    ) { progressList, moduleList, globalStats ->
        val byCategory = progressList.groupBy { it.categoryId }
        val moduleByCategory = moduleList.associateBy { it.categoryId }
        val categorySummaries = LearningCategory.entries.map { category ->
            val items = byCategory[category.id].orEmpty()
            val module = moduleByCategory[category.id]
            val introduced = items.count { it.introducedCount > 0 }
            val recognized = items.count { it.correctCount >= 2 }
            val stars = items.sumOf { it.starsEarned }
            CategoryProgressSummary(
                category = category,
                introducedCount = introduced,
                recognizedCount = recognized,
                totalCount = category.totalItems,
                starsEarned = stars,
                visited = (module?.visitedCount ?: 0) > 0 || introduced > 0,
                activitiesCompleted = module?.activitiesCompleted ?: 0,
                quizAttempts = module?.quizAttempts ?: 0,
                quizCorrect = module?.quizCorrect ?: 0,
                revisionsCompleted = module?.revisionsCompleted ?: 0,
                lastVisitedMs = module?.lastVisitedMs ?: 0L,
                lastRevisedMs = module?.lastRevisedMs ?: 0L
            )
        }

        val itemStars = progressList.sumOf { it.starsEarned }
        val bonusStars = globalStats?.bonusStars ?: 0
        val lettersIntroduced = progressList.count {
            it.introducedCount > 0 && (
                it.categoryId == LearningCategory.ENGLISH_ABCD.id ||
                    it.categoryId == LearningCategory.HINDI_SWAR.id ||
                    it.categoryId == LearningCategory.HINDI_VYANJAN.id ||
                    it.categoryId == LearningCategory.PHONICS_SOUNDS.id
                )
        }
        val itemsRepeatedlyRecognized = progressList.count { it.correctCount >= 2 }
        val categoriesCompleted = categorySummaries.count { it.isCompleted }

        LearningDashboardStats(
            totalStars = itemStars + bonusStars,
            lettersIntroduced = lettersIntroduced,
            itemsRepeatedlyRecognized = itemsRepeatedlyRecognized,
            categoriesCompleted = categoriesCompleted,
            totalCategories = LearningCategory.entries.size,
            totalLearningSeconds = globalStats?.totalLearningSeconds ?: 0L,
            modulesVisitedCount = categorySummaries.count { it.visited },
            totalActivitiesCompleted = categorySummaries.sumOf { it.activitiesCompleted } + (globalStats?.gamesCompleted ?: 0),
            totalQuizAttempts = categorySummaries.sumOf { it.quizAttempts },
            totalQuizCorrect = categorySummaries.sumOf { it.quizCorrect },
            totalRevisionsCompleted = categorySummaries.sumOf { it.revisionsCompleted },
            categorySummaries = categorySummaries
        )
    }

    suspend fun recordModuleVisited(category: LearningCategory) {
        val now = System.currentTimeMillis()
        val current = progressDao.getModuleProgress(category.id)
        val updated = current?.copy(
            visitedCount = current.visitedCount + 1,
            lastVisitedMs = now
        ) ?: ModuleProgressEntity(
            categoryId = category.id,
            visitedCount = 1,
            lastVisitedMs = now
        )
        progressDao.upsertModuleProgress(updated)
        progressDao.insertLearningSession(
            LearningSessionEntity(
                categoryId = category.id,
                activityLabel = "Explored ${category.title}",
                durationSeconds = 30L,
                dateKey = currentDateKey(),
                timestampMs = now
            )
        )
    }

    suspend fun recordItemIntroduced(itemId: String, category: LearningCategory) {
        val existing = progressDao.getProgressForItem(itemId)
        val isFirstView = existing == null || existing.introducedCount == 0
        val updated = if (existing == null) {
            ItemProgressEntity(
                itemId = itemId,
                categoryId = category.id,
                introducedCount = 1,
                correctCount = 0,
                starsEarned = 1,
                lastPracticedMs = System.currentTimeMillis()
            )
        } else {
            existing.copy(
                introducedCount = existing.introducedCount + 1,
                starsEarned = if (isFirstView) existing.starsEarned + 1 else existing.starsEarned,
                lastPracticedMs = System.currentTimeMillis()
            )
        }
        progressDao.upsertItemProgress(updated)
        if (progressDao.getModuleProgress(category.id) == null) {
            recordModuleVisited(category)
        }
        maybeMarkJourneyFromCategory(category)
    }

    suspend fun recordQuizAttempt(
        itemId: String,
        category: LearningCategory,
        isCorrect: Boolean,
        starsToAdd: Int = 2
    ) {
        val now = System.currentTimeMillis()
        val existingItem = progressDao.getProgressForItem(itemId)
        val updatedItem = if (existingItem == null) {
            ItemProgressEntity(
                itemId = itemId,
                categoryId = category.id,
                introducedCount = 1,
                correctCount = if (isCorrect) 1 else 0,
                starsEarned = if (isCorrect) starsToAdd else 0,
                lastPracticedMs = now,
                attemptCount = 1
            )
        } else {
            existingItem.copy(
                introducedCount = maxOf(1, existingItem.introducedCount),
                correctCount = existingItem.correctCount + (if (isCorrect) 1 else 0),
                starsEarned = existingItem.starsEarned + (if (isCorrect) starsToAdd else 0),
                lastPracticedMs = now,
                attemptCount = existingItem.attemptCount + 1
            )
        }
        progressDao.upsertItemProgress(updatedItem)

        val currentModule = progressDao.getModuleProgress(category.id) ?: ModuleProgressEntity(
            categoryId = category.id,
            visitedCount = 1
        )
        progressDao.upsertModuleProgress(
            currentModule.copy(
                visitedCount = maxOf(1, currentModule.visitedCount),
                quizAttempts = currentModule.quizAttempts + 1,
                quizCorrect = currentModule.quizCorrect + (if (isCorrect) 1 else 0),
                lastVisitedMs = now
            )
        )
        if (isCorrect) {
            maybeMarkJourneyFromCategory(category)
        }
    }

    suspend fun recordActivityCompleted(category: LearningCategory, bonusStars: Int = 2) {
        val now = System.currentTimeMillis()
        val currentModule = progressDao.getModuleProgress(category.id) ?: ModuleProgressEntity(
            categoryId = category.id,
            visitedCount = 1
        )
        progressDao.upsertModuleProgress(
            currentModule.copy(
                visitedCount = maxOf(1, currentModule.visitedCount),
                activitiesCompleted = currentModule.activitiesCompleted + 1,
                lastVisitedMs = now
            )
        )
        if (bonusStars > 0) {
            val stats = progressDao.getGlobalStats() ?: LearningStatsEntity()
            progressDao.upsertGlobalStats(
                stats.copy(bonusStars = stats.bonusStars + bonusStars)
            )
        }
        progressDao.insertLearningSession(
            LearningSessionEntity(
                categoryId = category.id,
                activityLabel = "Completed ${category.title} activity",
                durationSeconds = 60L,
                dateKey = currentDateKey(),
                timestampMs = now
            )
        )
        maybeMarkJourneyFromCategory(category)
    }

    suspend fun recordRevisionCompleted(itemId: String, category: LearningCategory, starsToAdd: Int = 1) {
        val now = System.currentTimeMillis()
        val existingItem = progressDao.getProgressForItem(itemId)
        val updatedItem = if (existingItem == null) {
            ItemProgressEntity(
                itemId = itemId,
                categoryId = category.id,
                introducedCount = 1,
                correctCount = 1,
                starsEarned = starsToAdd,
                lastPracticedMs = now,
                revisedCount = 1
            )
        } else {
            existingItem.copy(
                introducedCount = maxOf(1, existingItem.introducedCount),
                correctCount = existingItem.correctCount + 1,
                starsEarned = existingItem.starsEarned + starsToAdd,
                lastPracticedMs = now,
                revisedCount = existingItem.revisedCount + 1
            )
        }
        progressDao.upsertItemProgress(updatedItem)

        val currentModule = progressDao.getModuleProgress(category.id) ?: ModuleProgressEntity(
            categoryId = category.id,
            visitedCount = 1
        )
        progressDao.upsertModuleProgress(
            currentModule.copy(
                visitedCount = maxOf(1, currentModule.visitedCount),
                revisionsCompleted = currentModule.revisionsCompleted + 1,
                lastVisitedMs = now,
                lastRevisedMs = now
            )
        )
    }

    suspend fun recordGameCorrect(itemId: String, category: LearningCategory, starsToAdd: Int = 2) {
        recordQuizAttempt(itemId, category, isCorrect = true, starsToAdd = starsToAdd)
    }

    suspend fun addLearningSeconds(seconds: Long) {
        if (seconds <= 0L) return
        val current = progressDao.getGlobalStats() ?: LearningStatsEntity()
        progressDao.upsertGlobalStats(
            current.copy(totalLearningSeconds = current.totalLearningSeconds + seconds)
        )
    }

    suspend fun recordGameRoundCompleted(bonusStars: Int = 3) {
        val current = progressDao.getGlobalStats() ?: LearningStatsEntity()
        progressDao.upsertGlobalStats(
            current.copy(
                gamesCompleted = current.gamesCompleted + 1,
                bonusStars = current.bonusStars + bonusStars
            )
        )
    }

    // Story Time
    suspend fun toggleStoryFavorite(storyId: String) {
        val current = progressDao.getStoryProgress(storyId) ?: StoryProgressEntity(storyId = storyId)
        progressDao.upsertStoryProgress(current.copy(isFavorite = !current.isFavorite))
    }

    suspend fun recordStoryPageRead(storyId: String, pageIndex: Int, completedStory: Boolean) {
        val now = System.currentTimeMillis()
        val current = progressDao.getStoryProgress(storyId) ?: StoryProgressEntity(storyId = storyId)
        progressDao.upsertStoryProgress(
            current.copy(
                lastPageIndex = pageIndex,
                lastReadMs = now,
                completedCount = if (completedStory) current.completedCount + 1 else current.completedCount
            )
        )
        recordItemIntroduced(storyId, LearningCategory.STORY_TIME)
        if (completedStory) {
            recordActivityCompleted(LearningCategory.STORY_TIME, bonusStars = 3)
            markJourneyStepCompleted("journey_story")
        }
    }

    // Achievement Garden
    suspend fun persistUnlockedGardenRewards(rewardIds: List<String>) {
        val now = System.currentTimeMillis()
        rewardIds.forEach { id ->
            if (progressDao.getGardenReward(id) == null) {
                progressDao.upsertGardenReward(GardenRewardEntity(rewardId = id, unlockedAtMs = now))
            }
        }
    }

    // Daily Learning Journey
    suspend fun markJourneyStepCompleted(stepId: String) {
        val dateKey = currentDateKey()
        val existing = progressDao.getDailyJourney(dateKey)
        val currentSet = existing?.completedStepIdsCsv
            ?.split(',')
            ?.map { it.trim() }
            ?.filter { it.isNotEmpty() }
            ?.toMutableSet()
            ?: mutableSetOf()
        if (currentSet.add(stepId)) {
            progressDao.upsertDailyJourney(
                DailyJourneyEntity(
                    dateKey = dateKey,
                    completedStepIdsCsv = currentSet.joinToString(","),
                    updatedMs = System.currentTimeMillis()
                )
            )
        }
    }

    private suspend fun maybeMarkJourneyFromCategory(category: LearningCategory) {
        val stepId = when (category) {
            LearningCategory.ENGLISH_ABCD -> "journey_english_letters"
            LearningCategory.ANIMALS_BIRDS -> "journey_animals"
            LearningCategory.MATHS_OPERATIONS, LearningCategory.NUMBERS -> "journey_maths_count"
            LearningCategory.MY_BODY -> "journey_body_parts"
            LearningCategory.STORY_TIME -> "journey_story"
            else -> null
        }
        if (stepId != null) {
            markJourneyStepCompleted(stepId)
        }
    }

    suspend fun logCustomSession(category: LearningCategory, activityLabel: String, durationSeconds: Long = 45L) {
        progressDao.insertLearningSession(
            LearningSessionEntity(
                categoryId = category.id,
                activityLabel = activityLabel,
                durationSeconds = durationSeconds,
                dateKey = currentDateKey(),
                timestampMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun resetAllProgress() {
        progressDao.clearAllProgress()
        progressDao.clearAllModuleProgress()
        progressDao.clearGlobalStats()
        progressDao.clearStoryProgress()
        progressDao.clearGardenRewards()
        progressDao.clearLearningSessions()
        progressDao.clearDailyJourney()
    }

    suspend fun setVoiceEnabled(enabled: Boolean) = settingsDataStore.setVoiceEnabled(enabled)
    suspend fun setSoundEffectsEnabled(enabled: Boolean) = settingsDataStore.setSoundEffectsEnabled(enabled)
    suspend fun setAutoSpeakOnCard(enabled: Boolean) = settingsDataStore.setAutoSpeakOnCard(enabled)
    suspend fun setSpeechSpeed(speed: SpeechSpeed) = settingsDataStore.setSpeechSpeed(speed)
    suspend fun setHindiPromptEnabled(enabled: Boolean) = settingsDataStore.setHindiPromptEnabled(enabled)
    suspend fun setVoiceActivitiesEnabled(enabled: Boolean) = settingsDataStore.setVoiceActivitiesEnabled(enabled)
    suspend fun setAudioVolumePercent(percent: Int) = settingsDataStore.setAudioVolumePercent(percent)
    suspend fun setDailyTimeLimitMinutes(minutes: Int) = settingsDataStore.setDailyTimeLimitMinutes(minutes)
    suspend fun setCategoryHidden(categoryId: String, hidden: Boolean) = settingsDataStore.setCategoryHidden(categoryId, hidden)
    suspend fun updateLastLearningActivity(category: LearningCategory, itemLabel: String, itemIndex: Int) =
        settingsDataStore.setLastLearningActivity(category, itemLabel, itemIndex)
}
