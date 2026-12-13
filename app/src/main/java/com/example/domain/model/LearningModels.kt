package com.example.domain.model

import androidx.compose.ui.graphics.Color

enum class LearningCategory(
    val id: String,
    val title: String,
    val subtitle: String,
    val totalItems: Int
) {
    ENGLISH_ABCD("english_abcd", "English ABCD", "A to Z Letters", 26),
    HINDI_SWAR("hindi_swar", "Hindi स्वर", "अ से अः", 13),
    HINDI_VYANJAN("hindi_vyanjan", "Hindi व्यंजन", "क से ज्ञ", 36),
    NUMBERS("numbers", "Numbers", "1–20 & १–२०", 20),
    FRUITS_VEGGIES("fruits_veggies", "Fruits & Veggies", "Yummy Healthy Foods", 10),
    ANIMALS_BIRDS("animals_birds", "Animals & Birds", "Friends & Sounds", 12),
    COLORS_SHAPES("colors_shapes", "Colors & Shapes", "Bright & Fun", 13),
    MY_BODY("my_body", "My Body", "Body & Face Parts", 24),
    MULTIPLICATION_TABLES("multiplication_tables", "Multiplication Tables", "Tables 1 to 10", 10)
}

enum class HindiGroup(val label: String) {
    SWAR("स्वर"),
    VYANJAN("व्यंजन")
}

enum class TopicSubGroup {
    FRUIT,
    VEGETABLE,
    ANIMAL,
    BIRD,
    COLOR,
    SHAPE
}

data class AlphabetCard(
    val id: String,
    val uppercase: String,
    val lowercase: String,
    val word: String,
    val phoneticHint: String,
    val spokenPhrase: String,
    val illustrationKey: String,
    val cardColor: Color,
    val accentColor: Color
)

data class HindiVarnamalaCard(
    val id: String,
    val character: String,
    val group: HindiGroup,
    val transliteration: String,
    val word: String,
    val wordEnglish: String,
    val spokenHindi: String,
    val illustrationKey: String,
    val cardColor: Color,
    val accentColor: Color
)

data class NumberCard(
    val id: String,
    val value: Int,
    val englishWord: String,
    val hindiNumeral: String,
    val hindiWord: String,
    val objectName: String,
    val objectPlural: String,
    val illustrationKey: String,
    val cardColor: Color,
    val accentColor: Color
)

data class TopicCard(
    val id: String,
    val category: LearningCategory,
    val subGroup: TopicSubGroup,
    val title: String,
    val hindiTitle: String,
    val spokenEnglish: String,
    val spokenHindi: String,
    val soundLabel: String = "",
    val animalSfxKey: String? = null,
    val illustrationKey: String,
    val swatchColor: Color? = null,
    val cardColor: Color,
    val accentColor: Color
)

enum class GameType(
    val id: String,
    val title: String,
    val subtitle: String,
    val mascotIntro: String
) {
    FIND_ALPHABET(
        id = "find_alphabet",
        title = "Find the Letter",
        subtitle = "Tap the matching A-Z letter",
        mascotIntro = "Can you find the letter I say?"
    ),
    MATCH_PICTURE_LETTER(
        id = "match_picture",
        title = "Picture Match",
        subtitle = "Match the picture to its letter",
        mascotIntro = "Which letter starts this picture?"
    ),
    IDENTIFY_COLOR(
        id = "identify_color",
        title = "Color Explorer",
        subtitle = "Tap the happy color splash",
        mascotIntro = "Let's spot the bright color!"
    ),
    COUNT_OBJECTS(
        id = "count_objects",
        title = "Count With Me",
        subtitle = "Count the cute toys",
        mascotIntro = "Let's count together, Little Star!"
    ),
    ANIMAL_SOUND(
        id = "animal_sound",
        title = "Animal Sounds",
        subtitle = "Who makes this fun sound?",
        mascotIntro = "Listen closely! Which friend is that?"
    ),
    HINDI_LETTER(
        id = "hindi_letter",
        title = "Hindi अक्षर",
        subtitle = "Find the Hindi Varnamala letter",
        mascotIntro = "Chalo! Let's find the Hindi letter!"
    )
}

enum class MascotMood {
    WELCOME,
    IDLE,
    HAPPY_JUMP,
    THINKING,
    WAVING,
    CELEBRATING,
    ENCOURAGING,
    SLEEPING
}

data class ContinueLearningInfo(
    val category: LearningCategory = LearningCategory.ENGLISH_ABCD,
    val lastItemLabel: String = "A – Apple",
    val itemIndex: Int = 0
)

enum class SpeechSpeed(val rate: Float, val label: String) {
    SLOW(0.76f, "Gentle & Slow"),
    NORMAL(0.90f, "Normal Toddler Pace")
}

data class ParentSettings(
    val voiceEnabled: Boolean = true,
    val soundEffectsEnabled: Boolean = true,
    val autoSpeakOnCard: Boolean = true,
    val speechSpeed: SpeechSpeed = SpeechSpeed.NORMAL,
    val hindiPromptEnabled: Boolean = true
)

data class CategoryProgressSummary(
    val category: LearningCategory,
    val introducedCount: Int,
    val recognizedCount: Int,
    val totalCount: Int,
    val starsEarned: Int
) {
    val isCompleted: Boolean get() = introducedCount >= totalCount && totalCount > 0
    val progressFraction: Float get() = if (totalCount == 0) 0f else (introducedCount.toFloat() / totalCount).coerceIn(0f, 1f)
}

data class LearningDashboardStats(
    val totalStars: Int = 0,
    val lettersIntroduced: Int = 0,
    val itemsRepeatedlyRecognized: Int = 0,
    val categoriesCompleted: Int = 0,
    val totalCategories: Int = LearningCategory.entries.size,
    val totalLearningSeconds: Long = 0L,
    val categorySummaries: List<CategoryProgressSummary> = emptyList()
)

enum class AppThemeOption(
    val id: String,
    val title: String,
    val subtitle: String
) {
    LITTLE_SUNSHINE(
        id = "little_sunshine",
        title = "Little Sunshine",
        subtitle = "Warm cream, sunshine yellow & mint"
    ),
    SKY_DREAM(
        id = "sky_dream",
        title = "Sky Dream",
        subtitle = "Soft sky blue, cloud white & lavender"
    ),
    PEACH_BLOSSOM(
        id = "peach_blossom",
        title = "Peach Blossom",
        subtitle = "Warm peach, soft pink & coral"
    ),
    NATURE_GARDEN(
        id = "nature_garden",
        title = "Nature Garden",
        subtitle = "Mint green, leaf green & warm yellow"
    );

    companion object {
        fun fromId(id: String?): AppThemeOption =
            entries.firstOrNull { it.id == id } ?: LITTLE_SUNSHINE
    }
}

enum class AppearanceMode(
    val id: String,
    val label: String,
    val description: String
) {
    SYSTEM(
        id = "system",
        label = "System",
        description = "Follow device setting"
    ),
    LIGHT(
        id = "light",
        label = "Light",
        description = "Bright daytime colors"
    ),
    DARK(
        id = "dark",
        label = "Dark",
        description = "Gentle cozy night colors"
    );

    companion object {
        fun fromId(id: String?): AppearanceMode =
            entries.firstOrNull { it.id == id } ?: SYSTEM
    }
}

data class ThemePreference(
    val themeOption: AppThemeOption = AppThemeOption.LITTLE_SUNSHINE,
    val appearanceMode: AppearanceMode = AppearanceMode.SYSTEM
)

enum class BodySection(val label: String) {
    EXTERNAL_BODY("Body Parts"),
    FACE_PARTS("Face Parts")
}

data class BodyPartItem(
    val id: String,
    val englishName: String,
    val hindiName: String,
    val funActionPrompt: String,
    val spokenEnglish: String,
    val spokenHindi: String,
    val touchPrompt: String,
    val inExternalBody: Boolean,
    val inFaceParts: Boolean,
    val bodyAnchorX: Float,
    val bodyAnchorY: Float,
    val faceAnchorX: Float,
    val faceAnchorY: Float,
    val cardColor: Color,
    val accentColor: Color
)

data class MultiplicationFact(
    val multiplier: Int,
    val multiplicand: Int,
    val product: Int
) {
    val equationText: String get() = "$multiplier × $multiplicand = $product"
    val expressionText: String get() = "$multiplier × $multiplicand"
    val spokenEnglish: String get() = "$multiplier times $multiplicand equals $product"
}

data class MultiplicationTableConfig(
    val tableNumber: Int,
    val maxMultiplicand: Int = 10,
    val visualIllustrationKey: String,
    val objectSingular: String,
    val objectPlural: String,
    val cardColor: Color,
    val accentColor: Color
) {
    val id: String get() = "table_$tableNumber"
    val facts: List<MultiplicationFact>
        get() = (1..maxMultiplicand).map { step ->
            MultiplicationFact(
                multiplier = tableNumber,
                multiplicand = step,
                product = tableNumber * step
            )
        }
}

