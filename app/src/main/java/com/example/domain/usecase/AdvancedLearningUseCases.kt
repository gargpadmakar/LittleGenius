package com.example.domain.usecase

import com.example.data.curriculum.AdvancedCurriculumCatalog
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.ItemProgressEntity
import com.example.data.local.StoryProgressEntity
import com.example.domain.model.DailyJourneyStep
import com.example.domain.model.GardenRewardStatus
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.RevisionRecommendation
import com.example.domain.model.SmartRevisionQuestion
import kotlin.math.abs

class SmartRevisionUseCase {

    fun buildRecommendations(
        stats: LearningDashboardStats,
        progressMap: Map<String, ItemProgressEntity>,
        storyProgressMap: Map<String, StoryProgressEntity>
    ): List<RevisionRecommendation> {
        val recommendations = mutableListOf<RevisionRecommendation>()
        val summaryByCategory = stats.categorySummaries.associateBy { it.category }

        fun accuracyScore(cat: LearningCategory): Float {
            val s = summaryByCategory[cat] ?: return 0f
            return if (s.quizAttempts == 0) 1f else s.quizCorrect.toFloat() / s.quizAttempts.toFloat()
        }

        // 1. Check items needing extra practice (attempted with low correct rate)
        val weakByCategory = progressMap.values
            .filter { it.attemptCount > it.correctCount }
            .groupBy { it.categoryId }

        // English Letters
        val engSummary = summaryByCategory[LearningCategory.ENGLISH_ABCD]
        if (engSummary == null || !engSummary.visited || engSummary.introducedCount < 10 || !weakByCategory[LearningCategory.ENGLISH_ABCD.id].isNullOrEmpty() || accuracyScore(LearningCategory.ENGLISH_ABCD) < 0.75f) {
            recommendations += RevisionRecommendation(
                id = "rec_english",
                category = LearningCategory.ENGLISH_ABCD,
                title = "Practice English letters",
                reason = if (!weakByCategory[LearningCategory.ENGLISH_ABCD.id].isNullOrEmpty()) {
                    "A few A–Z letters are ready for a friendly recap!"
                } else {
                    "Explore more bright A–Z cards together."
                },
                priorityScore = 95
            )
        }

        // Hindi Swar
        val swarSummary = summaryByCategory[LearningCategory.HINDI_SWAR]
        if (swarSummary == null || !swarSummary.visited || swarSummary.revisionsCompleted == 0 || !weakByCategory[LearningCategory.HINDI_SWAR.id].isNullOrEmpty()) {
            recommendations += RevisionRecommendation(
                id = "rec_hindi_swar",
                category = LearningCategory.HINDI_SWAR,
                title = "Revise Hindi Swar",
                reason = "Keep अ से अः fresh with cheerful sounds!",
                priorityScore = 88
            )
        }

        // Number recognition / Maths
        val numSummary = summaryByCategory[LearningCategory.NUMBERS]
        val mathSummary = summaryByCategory[LearningCategory.MATHS_OPERATIONS]
        if ((numSummary?.introducedCount ?: 0) < 10 || (mathSummary?.activitiesCompleted ?: 0) == 0 || !weakByCategory[LearningCategory.NUMBERS.id].isNullOrEmpty()) {
            recommendations += RevisionRecommendation(
                id = "rec_numbers",
                category = LearningCategory.MATHS_OPERATIONS,
                title = "Practice number recognition",
                reason = "Count apples & play 0–20 number games!",
                priorityScore = 84
            )
        }

        // Body Parts
        val bodySummary = summaryByCategory[LearningCategory.MY_BODY]
        if (bodySummary == null || !bodySummary.visited || bodySummary.revisionsCompleted == 0) {
            recommendations += RevisionRecommendation(
                id = "rec_body",
                category = LearningCategory.MY_BODY,
                title = "Revise body parts",
                reason = "Play Touch Your Nose & face parts match!",
                priorityScore = 76
            )
        }

        // Story Time
        val completedStories = storyProgressMap.values.count { it.completedCount > 0 }
        if (completedStories < AdvancedCurriculumCatalog.stories.size) {
            recommendations += RevisionRecommendation(
                id = "rec_story",
                category = LearningCategory.STORY_TIME,
                title = "Try a new story",
                reason = if (completedStories == 0) {
                    "Read The Thirsty Crow in English & Hindi!"
                } else {
                    "${AdvancedCurriculumCatalog.stories.size - completedStories} cozy stories waiting!"
                },
                priorityScore = 72
            )
        }

        // Add any stale visited modules needing revision
        stats.categorySummaries
            .filter { it.visited && it.revisionsCompleted == 0 && recommendations.none { r -> r.category == it.category } }
            .take(2)
            .forEachIndexed { idx, summary ->
                recommendations += RevisionRecommendation(
                    id = "rec_stale_${summary.category.id}",
                    category = summary.category,
                    title = "Revise ${summary.category.title}",
                    reason = "Explored ${summary.introducedCount}/${summary.totalCount} items — quick 2-min recap!",
                    priorityScore = 65 - idx
                )
            }

        return recommendations.sortedByDescending { it.priorityScore }.take(5)
    }

    fun generateSmartRevisionSession(
        progressMap: Map<String, ItemProgressEntity>,
        recentlyAskedIds: Set<String> = emptySet(),
        questionCount: Int = 6
    ): List<SmartRevisionQuestion> {
        val pool = buildQuestionPool()
        // Score each question: unseen/weak concepts & unrevised items get highest priority, avoid repeating recentlyAskedIds
        val scored = pool.map { q ->
            val progress = progressMap[q.itemId]
            var priority = 10
            if (progress != null) {
                if (progress.attemptCount > progress.correctCount) priority += 40 // missed earlier
                if (progress.introducedCount > 0 && progress.revisedCount == 0) priority += 25 // learned, not revised
                if (progress.correctCount >= 2 && progress.revisedCount > 0) priority -= 12 // already strong
            } else {
                priority += 15 // gentle discovery mix
            }
            if (q.itemId in recentlyAskedIds) priority -= 100
            priority to q
        }

        val sorted = scored.sortedWith(compareByDescending<Pair<Int, SmartRevisionQuestion>> { it.first })
        val chosen = mutableListOf<SmartRevisionQuestion>()
        val usedCategories = mutableSetOf<LearningCategory>()

        // Pass 1: diversify across categories first so session feels fresh and engaging
        for ((_, q) in sorted) {
            if (chosen.size >= questionCount) break
            if (q.category !in usedCategories) {
                chosen += q
                usedCategories += q.category
            }
        }
        // Pass 2: fill remaining slots if needed
        for ((_, q) in sorted) {
            if (chosen.size >= questionCount) break
            if (chosen.none { it.itemId == q.itemId }) {
                chosen += q
            }
        }
        return chosen
    }

    private fun buildQuestionPool(): List<SmartRevisionQuestion> {
        val list = mutableListOf<SmartRevisionQuestion>()

        // English Letters sample
        CurriculumCatalog.englishAlphabets.take(8).forEachIndexed { idx, card ->
            val distractors = CurriculumCatalog.englishAlphabets.filter { it.id != card.id }.shuffled(kotlin.random.Random(idx + 11)).take(2)
            val opts = (listOf(card) + distractors).shuffled(kotlin.random.Random(idx + 3))
            list += SmartRevisionQuestion(
                itemId = card.id,
                category = LearningCategory.ENGLISH_ABCD,
                promptTitle = "Find letter ${card.uppercase}!",
                promptSubtitle = "${card.uppercase} is for ${card.word}",
                spokenPrompt = "Can you tap the letter ${card.uppercase} for ${card.word}?",
                illustrationKey = card.illustrationKey,
                correctOptionId = card.id,
                optionIds = opts.map { it.id },
                optionTitles = opts.map { "${it.uppercase} – ${it.word}" },
                optionSubtitles = opts.map { it.phoneticHint },
                optionIllustrations = opts.map { it.illustrationKey },
                gentleHint = "Listen closely: ${card.uppercase} makes ${card.word}!"
            )
        }

        // Hindi Swar sample
        CurriculumCatalog.hindiSwar.take(6).forEachIndexed { idx, card ->
            val distractors = CurriculumCatalog.hindiSwar.filter { it.id != card.id }.shuffled(kotlin.random.Random(idx + 23)).take(2)
            val opts = (listOf(card) + distractors).shuffled(kotlin.random.Random(idx + 7))
            list += SmartRevisionQuestion(
                itemId = card.id,
                category = LearningCategory.HINDI_SWAR,
                promptTitle = "अक्षर ${card.character} पहचानो!",
                promptSubtitle = "${card.character} से ${card.word} (${card.wordEnglish})",
                spokenPrompt = card.spokenHindi,
                illustrationKey = card.illustrationKey,
                correctOptionId = card.id,
                optionIds = opts.map { it.id },
                optionTitles = opts.map { "${it.character} – ${it.word}" },
                optionSubtitles = opts.map { it.wordEnglish },
                optionIllustrations = opts.map { it.illustrationKey },
                gentleHint = "${card.character}! ${card.character} से ${card.word} ढूँढो!",
                isHindiPrompt = true
            )
        }

        // Numbers sample
        CurriculumCatalog.numbers.take(6).forEachIndexed { idx, card ->
            val distractors = CurriculumCatalog.numbers.filter { it.id != card.id }.shuffled(kotlin.random.Random(idx + 31)).take(2)
            val opts = (listOf(card) + distractors).shuffled(kotlin.random.Random(idx + 5))
            list += SmartRevisionQuestion(
                itemId = card.id,
                category = LearningCategory.NUMBERS,
                promptTitle = "Tap Number ${card.value}!",
                promptSubtitle = "${card.englishWord} · ${card.hindiWord}",
                spokenPrompt = "Can you find number ${card.value}, ${card.englishWord}?",
                illustrationKey = card.illustrationKey,
                correctOptionId = card.id,
                optionIds = opts.map { it.id },
                optionTitles = opts.map { "${it.value} (${it.englishWord})" },
                optionSubtitles = opts.map { "${it.hindiNumeral} · ${it.hindiWord}" },
                optionIllustrations = opts.map { it.illustrationKey },
                gentleHint = "Look for the big number ${card.value}!"
            )
        }

        // Animals sample
        CurriculumCatalog.animalsAndBirds.take(5).forEachIndexed { idx, card ->
            val distractors = CurriculumCatalog.animalsAndBirds.filter { it.id != card.id }.shuffled(kotlin.random.Random(idx + 41)).take(2)
            val opts = (listOf(card) + distractors).shuffled(kotlin.random.Random(idx + 9))
            list += SmartRevisionQuestion(
                itemId = card.id,
                category = LearningCategory.ANIMALS_BIRDS,
                promptTitle = "Where is the ${card.title}?",
                promptSubtitle = card.hindiTitle,
                spokenPrompt = "Can you tap the ${card.title}?",
                illustrationKey = card.illustrationKey,
                correctOptionId = card.id,
                optionIds = opts.map { it.id },
                optionTitles = opts.map { it.title },
                optionSubtitles = opts.map { it.hindiTitle },
                optionIllustrations = opts.map { it.illustrationKey },
                gentleHint = "That friend says ${card.soundLabel} — look for ${card.title}!"
            )
        }

        // Body parts sample
        CurriculumCatalog.externalBodyParts.take(4).forEachIndexed { idx, part ->
            val distractors = CurriculumCatalog.externalBodyParts.filter { it.id != part.id }.shuffled(kotlin.random.Random(idx + 51)).take(2)
            val opts = (listOf(part) + distractors).shuffled(kotlin.random.Random(idx + 13))
            list += SmartRevisionQuestion(
                itemId = part.id,
                category = LearningCategory.MY_BODY,
                promptTitle = "Find ${part.englishName}!",
                promptSubtitle = part.hindiName,
                spokenPrompt = "Tap the card that says ${part.englishName}!",
                illustrationKey = "body_hero",
                correctOptionId = part.id,
                optionIds = opts.map { it.id },
                optionTitles = opts.map { it.englishName },
                optionSubtitles = opts.map { it.hindiName },
                optionIllustrations = opts.map { "body_hero" },
                gentleHint = "${part.touchPrompt}!"
            )
        }

        // First Words sample
        AdvancedCurriculumCatalog.firstWords.take(5).forEachIndexed { idx, word ->
            val distractors = AdvancedCurriculumCatalog.firstWords.filter { it.id != word.id }.shuffled(kotlin.random.Random(idx + 61)).take(2)
            val opts = (listOf(word) + distractors).shuffled(kotlin.random.Random(idx + 17))
            list += SmartRevisionQuestion(
                itemId = word.id,
                category = LearningCategory.FIRST_WORDS,
                promptTitle = "Which picture shows ${word.englishWord}?",
                promptSubtitle = word.hindiWord,
                spokenPrompt = "Find ${word.englishWord}!",
                illustrationKey = word.illustrationKey,
                correctOptionId = word.id,
                optionIds = opts.map { it.id },
                optionTitles = opts.map { it.englishWord },
                optionSubtitles = opts.map { it.hindiWord },
                optionIllustrations = opts.map { it.illustrationKey },
                gentleHint = "Look closely for ${word.englishWord}!"
            )
        }

        return list
    }

    fun formatDuration(seconds: Long): String {
        val mins = seconds / 60
        return when {
            mins < 1 -> "${seconds}s"
            mins < 60 -> "${mins}m"
            else -> "${mins / 60}h ${mins % 60}m"
        }
    }

    fun categoryPriorityTag(index: Int): Int = abs(index)
}

class AchievementGardenUseCase {

    fun evaluateRewards(
        stats: LearningDashboardStats,
        progressMap: Map<String, ItemProgressEntity>,
        storyProgressMap: Map<String, StoryProgressEntity>,
        persistedUnlockedIds: Map<String, Long>
    ): List<GardenRewardStatus> {
        val byCat = progressMap.values.groupBy { it.categoryId }

        fun countIntroduced(vararg categories: LearningCategory): Int =
            categories.sumOf { cat -> byCat[cat.id].orEmpty().count { it.introducedCount > 0 } }

        val unlockedCheck: (String) -> Boolean = { rewardId ->
            when (rewardId) {
                "badge_alphabet_explorer" ->
                    countIntroduced(LearningCategory.ENGLISH_ABCD, LearningCategory.PHONICS_SOUNDS) >= 5
                "badge_number_star" ->
                    countIntroduced(LearningCategory.NUMBERS, LearningCategory.MATHS_OPERATIONS) >= 5 ||
                        (stats.categorySummaries.firstOrNull { it.category == LearningCategory.MATHS_OPERATIONS }?.activitiesCompleted ?: 0) >= 2
                "badge_little_artist" ->
                    countIntroduced(LearningCategory.DRAW_TRACE) >= 3 ||
                        (stats.categorySummaries.firstOrNull { it.category == LearningCategory.DRAW_TRACE }?.activitiesCompleted ?: 0) >= 2
                "badge_story_explorer" ->
                    storyProgressMap.values.any { it.completedCount > 0 } ||
                        countIntroduced(LearningCategory.STORY_TIME) >= 1
                "badge_nature_friend" ->
                    countIntroduced(LearningCategory.FRUITS_VEGGIES, LearningCategory.ANIMALS_BIRDS) >= 6
                "badge_bilingual_star" ->
                    countIntroduced(LearningCategory.HINDI_SWAR, LearningCategory.HINDI_VYANJAN, LearningCategory.FIRST_WORDS) >= 5
                "decor_butterfly_buddy" ->
                    stats.totalStars >= 10
                "flower_kindness_rose" ->
                    countIntroduced(LearningCategory.DAILY_ACTIVITIES_HABITS, LearningCategory.MY_FAMILY, LearningCategory.FEELINGS_EMOTIONS) >= 3
                "badge_learning_champion" ->
                    stats.totalStars >= 25 && stats.modulesVisitedCount >= 4
                else -> false
            }
        }

        return AdvancedCurriculumCatalog.gardenRewards.map { spec ->
            val persistedAt = persistedUnlockedIds[spec.id]
            val unlocked = persistedAt != null || unlockedCheck(spec.id)
            GardenRewardStatus(
                spec = spec,
                isUnlocked = unlocked,
                unlockedAtMs = persistedAt ?: 0L
            )
        }
    }
}

class DailyLearningJourneyUseCase {

    fun buildTodaySteps(completedIds: Set<String>): List<DailyJourneyStep> {
        val raw = listOf(
            DailyJourneyStep(
                id = "journey_english_letters",
                stepNumber = 1,
                title = "Learn 2 English Letters",
                subtitle = "Explore ABCs with cheerful phonics",
                category = LearningCategory.ENGLISH_ABCD,
                illustrationKey = "apple",
                starReward = 2,
                isCompletedToday = "journey_english_letters" in completedIds
            ),
            DailyJourneyStep(
                id = "journey_animals",
                stepNumber = 2,
                title = "Practice 3 Animal Friends",
                subtitle = "Listen to fun animal & bird sounds",
                category = LearningCategory.ANIMALS_BIRDS,
                illustrationKey = "lion",
                starReward = 2,
                isCompletedToday = "journey_animals" in completedIds
            ),
            DailyJourneyStep(
                id = "journey_maths_count",
                stepNumber = 3,
                title = "Count Objects & Numbers",
                subtitle = "Play gentle counting & number maths",
                category = LearningCategory.MATHS_OPERATIONS,
                illustrationKey = "star",
                starReward = 2,
                isCompletedToday = "journey_maths_count" in completedIds
            ),
            DailyJourneyStep(
                id = "journey_body_parts",
                stepNumber = 4,
                title = "1 Body Parts Activity",
                subtitle = "Try Touch Your Nose or Face Parts",
                category = LearningCategory.MY_BODY,
                illustrationKey = "body_hero",
                starReward = 2,
                isCompletedToday = "journey_body_parts" in completedIds
            ),
            DailyJourneyStep(
                id = "journey_story",
                stepNumber = 5,
                title = "Read 1 Short Story",
                subtitle = "Cozy English & Hindi Story Time",
                category = LearningCategory.STORY_TIME,
                illustrationKey = "story_book",
                starReward = 3,
                isCompletedToday = "journey_story" in completedIds
            )
        )
        return raw
    }
}
