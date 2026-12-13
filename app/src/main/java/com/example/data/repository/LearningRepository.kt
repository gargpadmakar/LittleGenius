package com.example.data.repository

import com.example.data.local.ItemProgressEntity
import com.example.data.local.LearningProgressDao
import com.example.data.local.LearningStatsEntity
import com.example.data.local.ModuleProgressEntity
import com.example.data.local.SettingsDataStore
import com.example.domain.model.CategoryProgressSummary
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.ParentSettings
import com.example.domain.model.SpeechSpeed
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map

class LearningRepository(
    private val progressDao: LearningProgressDao,
    private val settingsDataStore: SettingsDataStore
) {

    val parentSettings: Flow<ParentSettings> = settingsDataStore.settingsFlow
    val continueLearningInfo: Flow<ContinueLearningInfo> = settingsDataStore.continueLearningFlow

    val itemProgressMap: Flow<Map<String, ItemProgressEntity>> =
        progressDao.observeAllProgress().map { list ->
            list.associateBy { it.itemId }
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
                revisionsCompleted = module?.revisionsCompleted ?: 0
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
        val current = progressDao.getModuleProgress(category.id)
        val updated = current?.copy(
            visitedCount = current.visitedCount + 1,
            lastVisitedMs = System.currentTimeMillis()
        ) ?: ModuleProgressEntity(
            categoryId = category.id,
            visitedCount = 1,
            lastVisitedMs = System.currentTimeMillis()
        )
        progressDao.upsertModuleProgress(updated)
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
    }

    suspend fun recordQuizAttempt(
        itemId: String,
        category: LearningCategory,
        isCorrect: Boolean,
        starsToAdd: Int = 2
    ) {
        val existingItem = progressDao.getProgressForItem(itemId)
        val updatedItem = if (existingItem == null) {
            ItemProgressEntity(
                itemId = itemId,
                categoryId = category.id,
                introducedCount = 1,
                correctCount = if (isCorrect) 1 else 0,
                starsEarned = if (isCorrect) starsToAdd else 0,
                lastPracticedMs = System.currentTimeMillis(),
                attemptCount = 1
            )
        } else {
            existingItem.copy(
                introducedCount = maxOf(1, existingItem.introducedCount),
                correctCount = existingItem.correctCount + (if (isCorrect) 1 else 0),
                starsEarned = existingItem.starsEarned + (if (isCorrect) starsToAdd else 0),
                lastPracticedMs = System.currentTimeMillis(),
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
                lastVisitedMs = System.currentTimeMillis()
            )
        )
    }

    suspend fun recordActivityCompleted(category: LearningCategory, bonusStars: Int = 2) {
        val currentModule = progressDao.getModuleProgress(category.id) ?: ModuleProgressEntity(
            categoryId = category.id,
            visitedCount = 1
        )
        progressDao.upsertModuleProgress(
            currentModule.copy(
                visitedCount = maxOf(1, currentModule.visitedCount),
                activitiesCompleted = currentModule.activitiesCompleted + 1,
                lastVisitedMs = System.currentTimeMillis()
            )
        )
        if (bonusStars > 0) {
            val stats = progressDao.getGlobalStats() ?: LearningStatsEntity()
            progressDao.upsertGlobalStats(
                stats.copy(bonusStars = stats.bonusStars + bonusStars)
            )
        }
    }

    suspend fun recordRevisionCompleted(itemId: String, category: LearningCategory, starsToAdd: Int = 1) {
        val existingItem = progressDao.getProgressForItem(itemId)
        val updatedItem = if (existingItem == null) {
            ItemProgressEntity(
                itemId = itemId,
                categoryId = category.id,
                introducedCount = 1,
                correctCount = 1,
                starsEarned = starsToAdd,
                lastPracticedMs = System.currentTimeMillis(),
                revisedCount = 1
            )
        } else {
            existingItem.copy(
                introducedCount = maxOf(1, existingItem.introducedCount),
                correctCount = existingItem.correctCount + 1,
                starsEarned = existingItem.starsEarned + starsToAdd,
                lastPracticedMs = System.currentTimeMillis(),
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
                lastVisitedMs = System.currentTimeMillis()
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

    suspend fun resetAllProgress() {
        progressDao.clearAllProgress()
        progressDao.clearAllModuleProgress()
        progressDao.clearGlobalStats()
    }

    suspend fun setVoiceEnabled(enabled: Boolean) = settingsDataStore.setVoiceEnabled(enabled)
    suspend fun setSoundEffectsEnabled(enabled: Boolean) = settingsDataStore.setSoundEffectsEnabled(enabled)
    suspend fun setAutoSpeakOnCard(enabled: Boolean) = settingsDataStore.setAutoSpeakOnCard(enabled)
    suspend fun setSpeechSpeed(speed: SpeechSpeed) = settingsDataStore.setSpeechSpeed(speed)
    suspend fun setHindiPromptEnabled(enabled: Boolean) = settingsDataStore.setHindiPromptEnabled(enabled)
    suspend fun updateLastLearningActivity(category: LearningCategory, itemLabel: String, itemIndex: Int) =
        settingsDataStore.setLastLearningActivity(category, itemLabel, itemIndex)
}
