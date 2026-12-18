package com.example.domain.model

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

// --- 1. Draw & Trace Studio ---

enum class TraceGroup(val id: String, val label: String) {
    ENGLISH_AZ("english_az", "English A–Z"),
    HINDI_SWAR("hindi_swar", "Hindi स्वर"),
    HINDI_VYANJAN("hindi_vyanjan", "Hindi व्यंजन"),
    NUMBERS("numbers", "Numbers 0–20"),
    SHAPES("shapes", "Shapes"),
    SIMPLE_DRAWING("simple_drawing", "Drawings"),
    FREE_DRAW("free_draw", "Free Draw")
}

data class TracePoint(val x: Float, val y: Float)

data class TraceStrokeGuide(
    val points: List<TracePoint>,
    val hintText: String = "Start at the glowing dot and follow the arrow!"
)

data class TraceTemplateItem(
    val id: String,
    val group: TraceGroup,
    val label: String,
    val hindiLabel: String = "",
    val spokenPrompt: String,
    val strokes: List<TraceStrokeGuide>,
    val cardColor: Color,
    val accentColor: Color
)

// --- 2. Maths & Basic Operations ---

enum class MathsTopicTab(val id: String, val label: String) {
    RECOGNITION("recognition", "0–20"),
    COUNTING("counting", "Count"),
    ADDITION("addition", "Add (+)"),
    SUBTRACTION("subtraction", "Take Away (-)"),
    COMPARISON("comparison", "Compare"),
    SEQUENCES("sequences", "Missing #"),
    GROUPS("groups", "Groups")
}

data class MathsObjectProblem(
    val id: String,
    val topic: MathsTopicTab,
    val title: String,
    val hindiTitle: String,
    val equationLabel: String,
    val leftCount: Int,
    val rightCount: Int = 0,
    val answerValue: Int,
    val comparisonSymbol: String = "",
    val sequenceValues: List<Int?> = emptyList(),
    val illustrationKey: String,
    val spokenEnglish: String,
    val cardColor: Color,
    val accentColor: Color
)

// --- 3. Story Time ---

enum class StoryCategory(val id: String, val label: String) {
    MORAL("moral", "Moral"),
    ANIMAL("animal", "Animal"),
    ENGLISH("english", "English"),
    HINDI("hindi", "Hindi"),
    BEDTIME("bedtime", "Bedtime"),
    EVERYDAY("everyday", "Everyday")
}

data class StoryPageItem(
    val pageNumber: Int,
    val illustrationKey: String,
    val englishText: String,
    val hindiText: String,
    val spokenEnglish: String,
    val spokenHindi: String,
    val questionPrompt: String? = null,
    val questionOptions: List<String> = emptyList(),
    val correctOptionIndex: Int = 0,
    val questionPraise: String = "Wonderful listening, Little Star!"
)

@Immutable
data class StoryBookItem(
    val id: String,
    val englishTitle: String,
    val hindiTitle: String,
    val categories: Set<StoryCategory>,
    val moralLesson: String,
    val hindiMoralLesson: String,
    val coverIllustrationKey: String,
    val pages: List<StoryPageItem>,
    val cardColor: Color,
    val accentColor: Color
)

// --- 5. First Words & Sentences ---

enum class FirstWordCategory(val id: String, val label: String) {
    HOUSEHOLD("household", "Home"),
    SCHOOL("school", "School"),
    FOOD("food", "Food"),
    CLOTHES("clothes", "Clothes"),
    TOYS("toys", "Toys"),
    PLACES("places", "Places"),
    ACTIONS("actions", "Actions")
}

data class FirstWordItem(
    val id: String,
    val wordCategory: FirstWordCategory,
    val englishWord: String,
    val hindiWord: String,
    val examplePhrase: String,
    val spokenEnglish: String,
    val spokenHindi: String,
    val illustrationKey: String,
    val cardColor: Color,
    val accentColor: Color
)

data class SimpleSentenceItem(
    val id: String,
    val sentenceWords: List<String>,
    val fullSentence: String,
    val hindiTranslation: String,
    val spokenEnglish: String,
    val spokenHindi: String,
    val illustrationKey: String,
    val cardColor: Color,
    val accentColor: Color
)

// --- 6. Smart Revision System ---

@Immutable
data class RevisionRecommendation(
    val id: String,
    val category: LearningCategory,
    val title: String,
    val reason: String,
    val priorityScore: Int
)

@Immutable
data class SmartRevisionQuestion(
    val itemId: String,
    val category: LearningCategory,
    val promptTitle: String,
    val promptSubtitle: String,
    val spokenPrompt: String,
    val illustrationKey: String?,
    val correctOptionId: String,
    val optionIds: List<String>,
    val optionTitles: List<String>,
    val optionSubtitles: List<String>,
    val optionIllustrations: List<String?>,
    val gentleHint: String,
    val isHindiPrompt: Boolean = false
)

// --- 7. Achievement Garden ---

enum class GardenRewardKind(val label: String) {
    FLOWER("Flower"),
    DECORATION("Garden Friend"),
    BADGE("Milestone Badge")
}

data class GardenRewardSpec(
    val id: String,
    val title: String,
    val description: String,
    val kind: GardenRewardKind,
    val illustrationKey: String,
    val unlockHint: String,
    val color: Color
)

@Immutable
data class GardenRewardStatus(
    val spec: GardenRewardSpec,
    val isUnlocked: Boolean,
    val unlockedAtMs: Long = 0L
)

// --- 9. Daily Learning Journey ---

@Immutable
data class DailyJourneyStep(
    val id: String,
    val stepNumber: Int,
    val title: String,
    val subtitle: String,
    val category: LearningCategory,
    val illustrationKey: String,
    val starReward: Int,
    val isCompletedToday: Boolean
)
