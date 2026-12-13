package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.AppThemeOption
import com.example.domain.model.AppearanceMode
import com.example.domain.model.CategoryProgressSummary
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.GameType
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.ThemePreference
import com.example.domain.model.TopicSubGroup
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.LittleSunshineLightColors
import com.example.ui.theme.WindowWidthTier
import com.example.ui.theme.appColorsFor
import com.example.ui.theme.computeWindowAdaptiveInfo
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import kotlin.math.max
import kotlin.math.min

class ExampleUnitTest {

    private fun contrastRatio(a: Color, b: Color): Float {
        val la = a.luminance()
        val lb = b.luminance()
        val lighter = max(la, lb)
        val darker = min(la, lb)
        return (lighter + 0.05f) / (darker + 0.05f)
    }

    @Test
    fun `english alphabet has all 26 letters A to Z`() {
        val letters = CurriculumCatalog.englishAlphabets
        assertEquals(26, letters.size)
        assertEquals("A", letters.first().uppercase)
        assertEquals("a", letters.first().lowercase)
        assertEquals("Apple", letters.first().word)
        assertEquals("Z", letters.last().uppercase)
        assertEquals("Zebra", letters.last().word)
    }

    @Test
    fun `hindi varnamala contains complete swar and vyanjan`() {
        val swar = CurriculumCatalog.hindiSwar
        val vyanjan = CurriculumCatalog.hindiVyanjan
        assertEquals(13, swar.size)
        assertEquals("अ", swar.first().character)
        assertEquals("अनार", swar.first().word)
        assertEquals(36, vyanjan.size)
        assertEquals("क", vyanjan.first().character)
        assertEquals("कबूतर", vyanjan.first().word)
    }

    @Test
    fun `numbers cover 1 to 20 in english and hindi`() {
        val numbers = CurriculumCatalog.numbers
        assertEquals(20, numbers.size)
        assertEquals(1, numbers.first().value)
        assertEquals("१", numbers.first().hindiNumeral)
        assertEquals(20, numbers.last().value)
        assertEquals("२०", numbers.last().hindiNumeral)
    }

    @Test
    fun `topics and games cover all required preschool categories`() {
        val fruits = CurriculumCatalog.fruitsAndVeggies.filter { it.subGroup == TopicSubGroup.FRUIT }
        assertTrue(fruits.size >= 6)
        assertTrue(CurriculumCatalog.animalsAndBirds.filter { it.subGroup == TopicSubGroup.ANIMAL }.size >= 8)
        assertEquals(8, CurriculumCatalog.colors.size)
        assertEquals(5, CurriculumCatalog.shapes.size)
        assertEquals(6, GameType.entries.size)
    }

    @Test
    fun `category progress summary calculates completion accurately`() {
        val partial = CategoryProgressSummary(
            category = LearningCategory.ENGLISH_ABCD,
            introducedCount = 13,
            recognizedCount = 5,
            totalCount = 26,
            starsEarned = 20
        )
        assertFalse(partial.isCompleted)
        assertEquals(0.5f, partial.progressFraction, 0.001f)

        val complete = partial.copy(introducedCount = 26)
        assertTrue(complete.isCompleted)
        assertEquals(1.0f, complete.progressFraction, 0.001f)
    }

    @Test
    fun `mascot supports all required moods and continue learning defaults cleanly`() {
        val moods = MascotMood.entries.toSet()
        assertTrue(
            moods.containsAll(
                listOf(
                    MascotMood.WELCOME,
                    MascotMood.IDLE,
                    MascotMood.HAPPY_JUMP,
                    MascotMood.THINKING,
                    MascotMood.WAVING,
                    MascotMood.CELEBRATING,
                    MascotMood.ENCOURAGING,
                    MascotMood.SLEEPING
                )
            )
        )
        val continueInfo = ContinueLearningInfo()
        assertEquals(LearningCategory.ENGLISH_ABCD, continueInfo.category)
        assertEquals(0, continueInfo.itemIndex)
    }

    @Test
    fun `responsive window info adapts across phone, tablet, and landscape breakpoints`() {
        val smallPhone = computeWindowAdaptiveInfo(widthDp = 320.dp, heightDp = 640.dp)
        assertEquals(WindowWidthTier.SMALL_PHONE, smallPhone.widthTier)
        assertTrue(smallPhone.isSmallPhone)
        assertFalse(smallPhone.useTwoPane)
        assertEquals(1, smallPhone.homeGridColumns)
        assertEquals(1, smallPhone.gamesGridColumns)

        val standardPhone = computeWindowAdaptiveInfo(widthDp = 412.dp, heightDp = 915.dp)
        assertEquals(WindowWidthTier.STANDARD_PHONE, standardPhone.widthTier)
        assertFalse(standardPhone.isSmallPhone)
        assertFalse(standardPhone.useTwoPane)
        assertEquals(2, standardPhone.homeGridColumns)
        assertEquals(2, standardPhone.gamesGridColumns)

        val phoneLandscape = computeWindowAdaptiveInfo(widthDp = 780.dp, heightDp = 360.dp)
        assertTrue(phoneLandscape.isLandscape)
        assertTrue(phoneLandscape.isCompactHeight)
        assertTrue(phoneLandscape.useTwoPane)
        assertEquals(3, phoneLandscape.homeGridColumns)

        val compactTablet = computeWindowAdaptiveInfo(widthDp = 768.dp, heightDp = 1024.dp)
        assertEquals(WindowWidthTier.COMPACT_TABLET, compactTablet.widthTier)
        assertTrue(compactTablet.isTabletWidth)
        assertTrue(compactTablet.useTwoPane)
        assertEquals(3, compactTablet.homeGridColumns)
        assertEquals(3, compactTablet.gamesGridColumns)

        val largeTablet = computeWindowAdaptiveInfo(widthDp = 1024.dp, heightDp = 768.dp)
        assertEquals(WindowWidthTier.LARGE_TABLET, largeTablet.widthTier)
        assertTrue(largeTablet.isTabletWidth)
        assertTrue(largeTablet.useTwoPane)
        assertEquals(940.dp, largeTablet.maxReadableWidth)
    }

    @Test
    fun `theme options and appearance modes parse and default cleanly`() {
        val defaultPref = ThemePreference()
        assertEquals(AppThemeOption.LITTLE_SUNSHINE, defaultPref.themeOption)
        assertEquals(AppearanceMode.SYSTEM, defaultPref.appearanceMode)

        assertEquals(AppThemeOption.LITTLE_SUNSHINE, AppThemeOption.fromId(null))
        assertEquals(AppThemeOption.LITTLE_SUNSHINE, AppThemeOption.fromId("unknown_id"))
        assertEquals(AppearanceMode.SYSTEM, AppearanceMode.fromId(null))
        assertEquals(AppearanceMode.SYSTEM, AppearanceMode.fromId("invalid"))

        AppThemeOption.entries.forEach { option ->
            assertEquals(option, AppThemeOption.fromId(option.id))
        }
        AppearanceMode.entries.forEach { mode ->
            assertEquals(mode, AppearanceMode.fromId(mode.id))
        }
    }

    @Test
    fun `little sunshine default matches specification colors`() {
        assertEquals(Color(0xFFFFF9F0), LittleSunshineLightColors.background)
        assertEquals(Color(0xFFFFE49A), LittleSunshineLightColors.highlightContainer)
        assertEquals(Color(0xFFC5E8D1), LittleSunshineLightColors.tertiaryContainer)
        assertEquals(Color(0xFFFFD3BE), LittleSunshineLightColors.secondaryContainer)
        assertEquals(Color(0xFF343434), LittleSunshineLightColors.textPrimary)
    }

    @Test
    fun `all themes in light and dark modes maintain distinct palettes and accessible contrast`() {
        val lightBackgrounds = mutableSetOf<Color>()
        val darkBackgrounds = mutableSetOf<Color>()

        AppThemeOption.entries.forEach { option ->
            val light = appColorsFor(option, isDark = false)
            val dark = appColorsFor(option, isDark = true)

            assertFalse(light.isDark)
            assertTrue(dark.isDark)
            lightBackgrounds += light.background
            darkBackgrounds += dark.background

            assertEquals(5, light.previewSwatches.size)
            assertEquals(5, dark.previewSwatches.size)

            // Contrast checks for readable typography on background and surface
            assertTrue(contrastRatio(light.textPrimary, light.background) >= 7.0f)
            assertTrue(contrastRatio(light.textPrimary, light.surface) >= 7.0f)
            assertTrue(contrastRatio(dark.textPrimary, dark.background) >= 7.0f)
            assertTrue(contrastRatio(dark.textPrimary, dark.surface) >= 7.0f)

            // Cozy child-friendly dark mode (not harsh #000000 void, not blinding bright)
            assertTrue(dark.background != Color.Black)
            assertTrue(dark.background.luminance() in 0.008f..0.06f)
            assertTrue(dark.surface.luminance() > dark.background.luminance())

            // Flashcard helper functions adapt cleanly without bright glare in dark mode
            val lightCard = light.flashcardTint(Color(0xFFFFE49A), Color(0xFFF0AD3C))
            val darkCard = dark.flashcardTint(Color(0xFFFFE49A), Color(0xFFF0AD3C))
            assertTrue(lightCard.luminance() > 0.7f)
            assertTrue(darkCard.luminance() < 0.2f)

            val onLightChip = light.contrastContentOn(Color(0xFFFFE49A))
            val onDarkChip = dark.contrastContentOn(Color(0xFF2E244D))
            assertTrue(contrastRatio(onLightChip, Color(0xFFFFE49A)) >= 4.5f)
            assertTrue(contrastRatio(onDarkChip, Color(0xFF2E244D)) >= 4.5f)

            // Material ColorScheme mapping matches AppColors tokens
            val lightScheme = light.toMaterialColorScheme()
            val darkScheme = dark.toMaterialColorScheme()
            assertEquals(light.primary, lightScheme.primary)
            assertEquals(light.background, lightScheme.background)
            assertEquals(dark.primary, darkScheme.primary)
            assertEquals(dark.background, darkScheme.background)
        }

        // All 4 themes have distinct visual backgrounds in both light and dark modes
        assertEquals(4, lightBackgrounds.size)
        assertEquals(4, darkBackgrounds.size)
        assertTrue(AppSpacing.md == 16.dp)
        assertTrue(AppShapes.medium != AppShapes.small)
    }

    @Test
    fun `body parts catalog includes all external and face parts with valid hindi translations and anchors`() {
        val external = CurriculumCatalog.externalBodyParts
        val face = CurriculumCatalog.faceParts

        assertEquals(20, external.size)
        assertEquals(10, face.size)
        assertEquals(24, CurriculumCatalog.allBodyParts.size)
        assertEquals(24, LearningCategory.MY_BODY.totalItems)

        val expectedExternal = setOf(
            "Head", "Hair", "Eyes", "Ears", "Nose", "Mouth", "Teeth", "Tongue",
            "Neck", "Shoulders", "Hands", "Fingers", "Arms", "Elbows", "Chest",
            "Stomach", "Legs", "Knees", "Feet", "Toes"
        )
        assertEquals(expectedExternal, external.map { it.englishName }.toSet())

        val expectedFace = setOf(
            "Eyes", "Eyebrows", "Ears", "Nose", "Mouth", "Lips", "Teeth", "Tongue", "Cheeks", "Chin"
        )
        assertEquals(expectedFace, face.map { it.englishName }.toSet())

        val byName = CurriculumCatalog.allBodyParts.associateBy { it.englishName }
        assertEquals("आँखें", byName["Eyes"]?.hindiName)
        assertEquals("नाक", byName["Nose"]?.hindiName)
        assertEquals("कान", byName["Ears"]?.hindiName)
        assertEquals("हाथ", byName["Hands"]?.hindiName)
        assertEquals("पैर", byName["Feet"]?.hindiName)

        CurriculumCatalog.allBodyParts.forEach { part ->
            assertTrue(part.hindiName.isNotBlank())
            assertTrue(part.spokenEnglish.isNotBlank())
            assertTrue(part.touchPrompt.isNotBlank())
            assertTrue(part.bodyAnchorX in 0f..1f && part.bodyAnchorY in 0f..1f)
            assertTrue(part.faceAnchorX in 0f..1f && part.faceAnchorY in 0f..1f)
        }
    }

    @Test
    fun `multiplication tables cover 1 to 10 accurately and scale cleanly up to 20`() {
        val defaultTables = CurriculumCatalog.defaultMultiplicationTables
        assertEquals(10, defaultTables.size)
        assertEquals(10, LearningCategory.MULTIPLICATION_TABLES.totalItems)

        defaultTables.forEachIndexed { idx, config ->
            val n = idx + 1
            assertEquals(n, config.tableNumber)
            val facts = config.facts
            assertEquals(10, facts.size)
            facts.forEachIndexed { stepIdx, fact ->
                val k = stepIdx + 1
                assertEquals(n, fact.multiplier)
                assertEquals(k, fact.multiplicand)
                assertEquals(n * k, fact.product)
            }
        }

        val tableOf2 = defaultTables[1].facts
        assertEquals("2 × 1 = 2", tableOf2.first().equationText)
        assertEquals("2 × 2 = 4", tableOf2[1].equationText)
        assertEquals("2 × 3 = 6", tableOf2[2].equationText)
        assertEquals("2 × 10 = 20", tableOf2.last().equationText)

        // Scalable to 20 tables without architectural changes
        val extendedTables = CurriculumCatalog.multiplicationTables(range = 1..20)
        assertEquals(20, extendedTables.size)
        assertEquals(20, extendedTables.last().tableNumber)
        assertEquals(200, extendedTables.last().facts.last().product)
    }

    @Test
    fun `family catalog covers all 10 relationships with hindi meanings and variations`() {
        val family = CurriculumCatalog.familyMembers
        assertEquals(10, family.size)
        assertEquals(10, LearningCategory.MY_FAMILY.totalItems)

        val expected = setOf(
            "Mother", "Father", "Brother", "Sister", "Baby",
            "Grandmother", "Grandfather", "Uncle", "Aunt", "Family"
        )
        assertEquals(expected, family.map { it.englishName }.toSet())

        val byName = family.associateBy { it.englishName }
        assertEquals("माँ", byName["Mother"]?.hindiName)
        assertEquals("पिता", byName["Father"]?.hindiName)
        assertEquals("भाई", byName["Brother"]?.hindiName)
        assertEquals("बहन", byName["Sister"]?.hindiName)
        assertEquals("दादी / नानी", byName["Grandmother"]?.hindiName)
        assertEquals("दादा / नाना", byName["Grandfather"]?.hindiName)
        assertEquals("चाचा / मामा", byName["Uncle"]?.hindiName)
        assertEquals("चाची / बुआ / मौसी", byName["Aunt"]?.hindiName)
        assertEquals("परिवार", byName["Family"]?.hindiName)

        family.forEach { member ->
            assertTrue(member.hindiName.isNotBlank())
            assertTrue(member.hindiVariationsNote.isNotBlank())
            assertTrue(member.whoQuestion.isNotBlank())
            assertTrue(member.spokenEnglish.isNotBlank())
        }
    }

    @Test
    fun `vehicles catalog covers road air water and railway transport with hindi and sfx`() {
        val vehicles = CurriculumCatalog.vehicles
        assertEquals(16, vehicles.size)
        assertEquals(16, LearningCategory.VEHICLES_TRANSPORT.totalItems)

        assertEquals(8, vehicles.count { it.transportCategory == com.example.domain.model.TransportCategory.ROAD })
        assertEquals(3, vehicles.count { it.transportCategory == com.example.domain.model.TransportCategory.AIR })
        assertEquals(3, vehicles.count { it.transportCategory == com.example.domain.model.TransportCategory.WATER })
        assertEquals(2, vehicles.count { it.transportCategory == com.example.domain.model.TransportCategory.RAILWAY })

        vehicles.forEach { v ->
            assertTrue(v.hindiName.isNotBlank())
            assertTrue(v.soundDescription.isNotBlank())
            assertTrue(v.vehicleSfxKey.isNotBlank())
            assertTrue(v.spokenEnglish.isNotBlank())
        }
    }

    @Test
    fun `daily activities and good habits catalog covers 11 routines and 8 habits`() {
        val all = CurriculumCatalog.dailyActivitiesAndHabits
        val activities = CurriculumCatalog.dailyActivitiesOnly
        val habits = CurriculumCatalog.goodHabitsOnly

        assertEquals(11, activities.size)
        assertEquals(8, habits.size)
        assertEquals(19, all.size)
        assertEquals(19, LearningCategory.DAILY_ACTIVITIES_HABITS.totalItems)

        assertEquals((1..11).toList(), activities.map { it.sequenceOrder })
        assertTrue(activities.any { it.englishTitle == "Wake Up" })
        assertTrue(activities.any { it.englishTitle == "Brush Teeth" })
        assertTrue(activities.any { it.englishTitle == "Sleep" })
        assertTrue(habits.any { it.englishTitle == "Say Please" })
        assertTrue(habits.any { it.englishTitle == "Share Toys" })
        assertTrue(habits.any { it.englishTitle == "Be Kind" })

        all.forEach { item ->
            assertTrue(item.hindiTitle.isNotBlank())
            assertTrue(item.simpleExplanation.isNotBlank())
            assertTrue(item.spokenEnglish.isNotBlank())
        }
    }

    @Test
    fun `emotions catalog covers all 10 feelings with supportive child-safe tips`() {
        val emotions = CurriculumCatalog.emotions
        assertEquals(10, emotions.size)
        assertEquals(10, LearningCategory.FEELINGS_EMOTIONS.totalItems)

        val expected = setOf(
            "Happy", "Sad", "Angry", "Excited", "Surprised",
            "Scared", "Sleepy", "Confused", "Calm", "Proud"
        )
        assertEquals(expected, emotions.map { it.englishName }.toSet())

        emotions.forEach { e ->
            assertTrue(e.hindiName.isNotBlank())
            assertTrue(e.supportiveExplanation.isNotBlank())
            assertTrue(e.lifeSituation.isNotBlank())
            assertTrue(e.comfortingTip.isNotBlank())
        }
    }

    @Test
    fun `phonics catalog covers all 26 A to Z sounds distinct from letter names`() {
        val phonics = CurriculumCatalog.phonicsSounds
        assertEquals(26, phonics.size)
        assertEquals(26, LearningCategory.PHONICS_SOUNDS.totalItems)

        assertEquals("A", phonics.first().uppercase)
        assertEquals("Apple", phonics.first().exampleWord)
        assertEquals("H", phonics[7].uppercase)
        assertEquals("Hat", phonics[7].exampleWord)
        assertEquals("X", phonics[23].uppercase)
        assertEquals("Xylophone", phonics[23].exampleWord)
        assertEquals("Z", phonics.last().uppercase)
        assertEquals("Zebra", phonics.last().exampleWord)

        phonics.forEach { p ->
            assertTrue(p.ipaSymbol.isNotBlank())
            assertTrue(p.phonemeLabel.isNotBlank())
            assertTrue(p.phonemeSpoken.isNotBlank())
            assertEquals(p.exampleWord, p.uppercase + p.highlightedRestOfWord)
        }
    }

    @Test
    fun `all 14 learning categories expose valid totals and dashboard metrics`() {
        assertEquals(14, LearningCategory.entries.size)
        LearningCategory.entries.forEach { cat ->
            assertTrue(cat.title.isNotBlank())
            assertTrue(cat.totalItems > 0)
        }
        val summary = CategoryProgressSummary(
            category = LearningCategory.PHONICS_SOUNDS,
            introducedCount = 6,
            recognizedCount = 4,
            totalCount = 26,
            starsEarned = 14,
            visited = true,
            activitiesCompleted = 2,
            quizAttempts = 5,
            quizCorrect = 4,
            revisionsCompleted = 3
        )
        assertTrue(summary.visited)
        assertEquals(2, summary.activitiesCompleted)
        assertEquals(5, summary.quizAttempts)
        assertEquals(4, summary.quizCorrect)
        assertEquals(3, summary.revisionsCompleted)
    }
}
