package com.example.data.repository

import com.example.data.local.ItemProgressEntity
import com.example.data.local.LearningProgressDao
import com.example.data.local.LearningStatsEntity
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
        progressDao.observeGlobalStats()
    ) { progressList, globalStats ->
        val byCategory = progressList.groupBy { it.categoryId }
        val categorySummaries = LearningCategory.entries.map { category ->
            val items = byCategory[category.id].orEmpty()
            val introduced = items.count { it.introducedCount > 0 }
            val recognized = items.count { it.correctCount >= 2 }
            val stars = items.sumOf { it.starsEarned }
            CategoryProgressSummary(
                category = category,
                introducedCount = introduced,
                recognizedCount = recognized,
                totalCount = category.totalItems,
                starsEarned = stars
            )
        }

        val itemStars = progressList.sumOf { it.starsEarned }
        val bonusStars = globalStats?.bonusStars ?: 0
        val lettersIntroduced = progressList.count {
            it.introducedCount > 0 && (
                it.categoryId == LearningCategory.ENGLISH_ABCD.id ||
                    it.categoryId == LearningCategory.HINDI_SWAR.id ||
                    it.categoryId == LearningCategory.HINDI_VYANJAN.id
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
            categorySummaries = categorySummaries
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
    }

    suspend fun recordGameCorrect(itemId: String, category: LearningCategory, starsToAdd: Int = 2) {
        val existing = progressDao.getProgressForItem(itemId)
        val updated = if (existing == null) {
            ItemProgressEntity(
                itemId = itemId,
                categoryId = category.id,
                introducedCount = 1,
                correctCount = 1,
                starsEarned = starsToAdd,
                lastPracticedMs = System.currentTimeMillis()
            )
        } else {
            existing.copy(
                introducedCount = maxOf(1, existing.introducedCount),
                correctCount = existing.correctCount + 1,
                starsEarned = existing.starsEarned + starsToAdd,
                lastPracticedMs = System.currentTimeMillis()
            )
        }
        progressDao.upsertItemProgress(updated)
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
