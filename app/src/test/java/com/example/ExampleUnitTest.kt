package com.example

import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.unit.dp
import com.example.audio.AudioEngine
import com.example.audio.VoiceRecognitionHelper
import com.example.data.curriculum.AdvancedCurriculumCatalog
import com.example.data.curriculum.BodySafetyCatalog
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.curriculum.ExtendedCurriculumCatalog
import com.example.data.local.ItemProgressEntity
import com.example.data.local.StoryProgressEntity
import com.example.domain.model.AppThemeOption
import com.example.domain.model.AppearanceMode
import com.example.domain.model.CategoryProgressSummary
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.FirstWordCategory
import com.example.domain.model.GameType
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.MascotMood
import com.example.domain.model.MathsTopicTab
import com.example.domain.model.ParentSettings
import com.example.domain.model.StoryCategory
import com.example.domain.model.ThemePreference
import com.example.domain.model.TopicSubGroup
import com.example.domain.usecase.AchievementGardenUseCase
import com.example.domain.usecase.DailyLearningJourneyUseCase
import com.example.domain.usecase.SmartRevisionUseCase
import com.example.ui.theme.AppShapes
import com.example.ui.theme.AppSpacing
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.DeviceFormFactor
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LittleSunshineLightColors
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.WindowWidthTier
import com.example.ui.theme.appColorsFor
import com.example.ui.theme.computeWindowAdaptiveInfo
import com.example.ui.theme.containsDevanagari
import com.example.ui.theme.fontFamilyFor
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

        // All 5 themes have distinct visual backgrounds in both light and dark modes
        assertEquals(5, lightBackgrounds.size)
        assertEquals(5, darkBackgrounds.size)
        assertTrue(AppSpacing.md == 16.dp)
        assertTrue(AppShapes.medium != AppShapes.small)
    }

    @Test
    fun `eye comfort theme reduces blue light glare for baby eyes in light and dark modes`() {
        val eyeLight = appColorsFor(AppThemeOption.EYE_COMFORT, isDark = false)
        val eyeDark = appColorsFor(AppThemeOption.EYE_COMFORT, isDark = true)

        assertTrue(eyeLight.isEyeComfort)
        assertTrue(eyeDark.isEyeComfort)
        assertTrue(eyeLight.eyeShieldTint.alpha > 0f)
        assertTrue(eyeDark.eyeShieldTint.alpha > 0f)

        // Warm low-blue-light spectrum: red channel leads blue channel in surfaces
        assertTrue(eyeLight.background.red > eyeLight.background.blue)
        assertTrue(eyeLight.surface.red > eyeLight.surface.blue)
        assertTrue(eyeDark.background.red > eyeDark.background.blue)
        assertTrue(eyeDark.surface.red > eyeDark.surface.blue)

        // Comfortable high readability without stark #FFFFFF glare
        assertTrue(eyeLight.surface != Color.White)
        assertTrue(contrastRatio(eyeLight.textPrimary, eyeLight.background) >= 7.0f)
        assertTrue(contrastRatio(eyeDark.textPrimary, eyeDark.background) >= 7.0f)

        // Other themes do not activate the warm amber eye-shield tint
        val regularLight = appColorsFor(AppThemeOption.LITTLE_SUNSHINE, isDark = false)
        assertFalse(regularLight.isEyeComfort)
        assertEquals(Color.Transparent, regularLight.eyeShieldTint)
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

        // Verify external body anchors and face anchors remain well-separated for accurate tapping
        for (i in external.indices) {
            for (j in i + 1 until external.size) {
                val a = external[i]
                val b = external[j]
                val dist = kotlin.math.hypot(a.bodyAnchorX - b.bodyAnchorX, a.bodyAnchorY - b.bodyAnchorY)
                assertTrue("Body anchors too close: ${a.englishName} & ${b.englishName}", dist >= 0.022f)
            }
        }
        for (i in face.indices) {
            for (j in i + 1 until face.size) {
                val a = face[i]
                val b = face[j]
                val dist = kotlin.math.hypot(a.faceAnchorX - b.faceAnchorX, a.faceAnchorY - b.faceAnchorY)
                assertTrue("Face anchors too close: ${a.englishName} & ${b.englishName}", dist >= 0.042f)
            }
        }
    }

    @Test
    fun `body safety catalog includes swimsuit zones, 3 safety rules, and balanced good vs bad touch scenarios`() {
        val zones = CurriculumCatalog.bodySafetyZones
        assertEquals(7, zones.size)
        assertTrue(zones.any { it.zoneLevel == com.example.domain.model.BodySafetyZoneLevel.SAFE })
        assertTrue(zones.any { it.zoneLevel == com.example.domain.model.BodySafetyZoneLevel.ASK_FIRST })
        assertEquals(2, zones.count { it.zoneLevel == com.example.domain.model.BodySafetyZoneLevel.PRIVATE_NO_TOUCH })
        zones.forEach { z ->
            assertTrue(z.hindiTitle.isNotBlank())
            assertTrue(z.ruleSummary.isNotBlank())
            assertTrue(z.hindiSummary.isNotBlank())
            assertTrue(z.anchorX in 0f..1f && z.anchorY in 0f..1f)
        }

        val rules = CurriculumCatalog.bodySafetyRules
        assertEquals(3, rules.size)
        assertEquals(listOf(1, 2, 3), rules.map { it.stepNumber })
        rules.forEach { r ->
            assertTrue(r.hindiTitle.isNotBlank())
            assertTrue(r.spokenEnglish.isNotBlank())
            assertTrue(r.spokenHindi.isNotBlank())
        }

        val scenarios = CurriculumCatalog.safeTouchScenarios
        assertEquals(8, scenarios.size)
        assertEquals(4, scenarios.count { it.safetyType == com.example.domain.model.TouchSafetyType.GOOD_TOUCH })
        assertEquals(4, scenarios.count { it.safetyType == com.example.domain.model.TouchSafetyType.BAD_TOUCH })
        scenarios.forEach { s ->
            assertTrue(s.hindiTitle.isNotBlank())
            assertTrue(s.situation.isNotBlank())
            assertTrue(s.hindiSituation.isNotBlank())
            assertTrue(s.actionAdvice.isNotBlank())
            assertTrue(s.hindiActionAdvice.isNotBlank())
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
    fun `all 18 learning categories expose valid totals and dashboard metrics`() {
        assertEquals(18, LearningCategory.entries.size)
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
        assertEquals("Practicing", summary.statusLabel)

        val defaultParent = ParentSettings()
        assertEquals(100, defaultParent.audioVolumePercent)
        assertTrue(defaultParent.voiceActivitiesEnabled)
        assertEquals(0, defaultParent.dailyTimeLimitMinutes)
        assertTrue(defaultParent.hiddenCategoryIds.isEmpty())
    }

    @Test
    fun `draw and trace templates cover english, hindi swar and vyanjan, numbers 0 to 20, shapes and drawings`() {
        assertEquals(26, AdvancedCurriculumCatalog.englishTraceItems.size)
        assertEquals(13, AdvancedCurriculumCatalog.hindiSwarTraceItems.size)
        assertEquals(36, AdvancedCurriculumCatalog.hindiVyanjanTraceItems.size)
        assertEquals(21, AdvancedCurriculumCatalog.numberTraceItems.size)
        assertEquals(5, AdvancedCurriculumCatalog.shapeTraceItems.size)
        assertEquals(4, AdvancedCurriculumCatalog.simpleDrawingTraceItems.size)
        assertEquals(105, AdvancedCurriculumCatalog.allTraceTemplates.size)

        AdvancedCurriculumCatalog.allTraceTemplates.forEach { template ->
            assertTrue(template.strokes.isNotEmpty())
            assertTrue(template.spokenPrompt.isNotBlank())
            template.strokes.forEach { stroke ->
                assertTrue(stroke.points.size >= 2)
                assertTrue(stroke.points.all { it.x in 0f..1f && it.y in 0f..1f })
            }
        }
    }

    @Test
    fun `maths and basic operations catalog covers counting, addition, subtraction, comparison, sequences and groups`() {
        assertEquals((0..20).toList(), AdvancedCurriculumCatalog.mathsRecognitionRange)
        val problems = AdvancedCurriculumCatalog.mathsOperationProblems
        assertTrue(problems.any { it.topic == MathsTopicTab.COUNTING })
        assertTrue(problems.any { it.topic == MathsTopicTab.ADDITION && it.leftCount + it.rightCount == it.answerValue })
        assertTrue(problems.any { it.topic == MathsTopicTab.SUBTRACTION && it.leftCount - it.rightCount == it.answerValue })
        assertTrue(problems.any { it.topic == MathsTopicTab.COMPARISON && it.comparisonSymbol in listOf(">", "<", "=") })
        assertTrue(problems.any { it.topic == MathsTopicTab.SEQUENCES && it.sequenceValues.contains(null) })
        assertTrue(problems.any { it.topic == MathsTopicTab.GROUPS && it.leftCount * it.rightCount == it.answerValue })
    }

    @Test
    fun `story time catalog provides 6 offline bilingual stories with reflection questions`() {
        val stories = AdvancedCurriculumCatalog.stories
        assertEquals(6, stories.size)
        assertTrue(stories.any { it.englishTitle == "The Thirsty Crow" })
        assertTrue(stories.any { it.englishTitle == "The Lion and the Mouse" })
        assertTrue(stories.any { StoryCategory.BEDTIME in it.categories })

        stories.forEach { story ->
            assertTrue(story.englishTitle.isNotBlank())
            assertTrue(story.hindiTitle.isNotBlank())
            assertTrue(story.moralLesson.isNotBlank())
            assertTrue(story.pages.size >= 3)
            story.pages.forEach { page ->
                assertTrue(page.englishText.isNotBlank())
                assertTrue(page.hindiText.isNotBlank())
                assertTrue(page.spokenEnglish.isNotBlank())
                assertTrue(page.spokenHindi.isNotBlank())
            }
        }
    }

    @Test
    fun `first words and sentences include all action words and buildable sentences`() {
        val words = AdvancedCurriculumCatalog.firstWords
        assertTrue(words.any { it.wordCategory == FirstWordCategory.HOUSEHOLD })
        assertTrue(words.any { it.wordCategory == FirstWordCategory.SCHOOL })
        assertTrue(words.any { it.wordCategory == FirstWordCategory.FOOD })
        assertTrue(words.any { it.wordCategory == FirstWordCategory.CLOTHES })
        assertTrue(words.any { it.wordCategory == FirstWordCategory.TOYS })
        assertTrue(words.any { it.wordCategory == FirstWordCategory.PLACES })

        val actionTitles = words.filter { it.wordCategory == FirstWordCategory.ACTIONS }
            .map { it.englishWord }
            .toSet()
        val requiredActions = setOf(
            "Run", "Walk", "Eat", "Drink", "Sleep",
            "Read", "Write", "Play", "Jump", "Dance"
        )
        assertEquals(requiredActions, actionTitles)

        AdvancedCurriculumCatalog.simpleSentences.forEach { sentence ->
            assertTrue(sentence.sentenceWords.size >= 3)
            assertTrue(sentence.hindiTranslation.isNotBlank())
        }
    }

    @Test
    fun `voice recognition matcher identifies child spoken target words accurately`() {
        assertTrue(VoiceRecognitionHelper.matchesTargetWord("Apple!", listOf("Apple")))
        assertTrue(VoiceRecognitionHelper.matchesTargetWord("I said red apple", listOf("Apple")))
        assertTrue(VoiceRecognitionHelper.matchesTargetWord("lion", listOf("Lion", "Tiger")))
        assertFalse(VoiceRecognitionHelper.matchesTargetWord("banana", listOf("Apple")))
        assertFalse(VoiceRecognitionHelper.matchesTargetWord("", listOf("Apple")))
    }

    @Test
    fun `smart revision prioritizes unrevised or missed items without repeating recent questions`() {
        val useCase = SmartRevisionUseCase()
        val stats = LearningDashboardStats(
            totalStars = 12,
            lettersIntroduced = 15,
            modulesVisitedCount = 3,
            totalLearningSeconds = 420L,
            categorySummaries = listOf(
                CategoryProgressSummary(
                    category = LearningCategory.ENGLISH_ABCD,
                    introducedCount = 4,
                    recognizedCount = 2,
                    totalCount = 26,
                    starsEarned = 8,
                    visited = true,
                    quizAttempts = 4,
                    quizCorrect = 2
                )
            )
        )
        val progress = mapOf(
            "alpha_a" to ItemProgressEntity("alpha_a", LearningCategory.ENGLISH_ABCD.id, introducedCount = 1, attemptCount = 3, correctCount = 1, revisedCount = 0)
        )

        val recommendations = useCase.buildRecommendations(stats, progress, emptyMap())
        assertTrue(recommendations.isNotEmpty())
        assertTrue(recommendations.any { it.category == LearningCategory.ENGLISH_ABCD })

        val session1 = useCase.generateSmartRevisionSession(progress, recentlyAskedIds = emptySet(), questionCount = 6)
        assertEquals(6, session1.size)
        assertEquals("alpha_a", session1.first().itemId)

        val session2 = useCase.generateSmartRevisionSession(progress, recentlyAskedIds = session1.map { it.itemId }.toSet(), questionCount = 6)
        assertEquals(6, session2.size)
        assertTrue(session2.none { q -> session1.any { it.itemId == q.itemId } })
    }

    @Test
    fun `achievement garden unlocks milestone badges and daily journey tracks 5 daily steps`() {
        val gardenUseCase = AchievementGardenUseCase()
        val progress = (1..5).associate { i ->
            val id = "eng_$i"
            id to ItemProgressEntity(id, LearningCategory.ENGLISH_ABCD.id, introducedCount = 1)
        }
        val stories = mapOf(
            "story_thirsty_crow" to StoryProgressEntity("story_thirsty_crow", completedCount = 1, lastPageIndex = 3)
        )
        val stats = LearningDashboardStats(totalStars = 12, modulesVisitedCount = 3)
        val rewards = gardenUseCase.evaluateRewards(stats, progress, stories, emptyMap())
        val unlockedIds = rewards.filter { it.isUnlocked }.map { it.spec.id }.toSet()

        assertTrue("badge_alphabet_explorer" in unlockedIds)
        assertTrue("badge_story_explorer" in unlockedIds)
        assertTrue("decor_butterfly_buddy" in unlockedIds)
        assertFalse("badge_learning_champion" in unlockedIds)

        val journeyUseCase = DailyLearningJourneyUseCase()
        val steps = journeyUseCase.buildTodaySteps(completedIds = setOf("journey_english_letters", "journey_story"))
        assertEquals(5, steps.size)
        assertTrue(steps.first { it.id == "journey_english_letters" }.isCompletedToday)
        assertTrue(steps.first { it.id == "journey_story" }.isCompletedToday)
        assertFalse(steps.first { it.id == "journey_animals" }.isCompletedToday)
    }

    @Test
    fun `window adaptive info supports Wear OS, phones, large screens, TV, Car, and XR form factors`() {
        val wearSquare = computeWindowAdaptiveInfo(210.dp, 210.dp, isRoundScreen = false)
        assertEquals(DeviceFormFactor.WEAR_OS, wearSquare.formFactor)
        assertTrue(wearSquare.isWearOs)
        assertTrue(wearSquare.isUltraCompact)
        assertFalse(wearSquare.useTwoPane)
        assertEquals(1, wearSquare.homeGridColumns)
        assertEquals(10.dp, wearSquare.horizontalPadding)
        assertEquals(0.dp, wearSquare.roundVerticalPadding)
        assertEquals(48.dp, wearSquare.minTouchTarget)

        val wearRound = computeWindowAdaptiveInfo(210.dp, 210.dp, isRoundScreen = true)
        assertTrue(wearRound.isWearOs)
        assertTrue(wearRound.isRoundScreen)
        assertEquals(18.dp, wearRound.horizontalPadding)
        assertEquals(18.dp, wearRound.roundVerticalPadding)

        val smallPhone = computeWindowAdaptiveInfo(320.dp, 640.dp)
        assertEquals(DeviceFormFactor.PHONE_SMALL, smallPhone.formFactor)
        assertEquals(1, smallPhone.homeGridColumns)
        assertEquals(12.dp, smallPhone.horizontalPadding)
        assertEquals(48.dp, smallPhone.minTouchTarget)

        val standardPhone = computeWindowAdaptiveInfo(412.dp, 915.dp)
        assertEquals(DeviceFormFactor.PHONE_STANDARD, standardPhone.formFactor)
        assertEquals(2, standardPhone.homeGridColumns)
        assertEquals(16.dp, standardPhone.horizontalPadding)
        assertEquals(52.dp, standardPhone.minTouchTarget)

        val largeScreen = computeWindowAdaptiveInfo(900.dp, 1200.dp)
        assertEquals(DeviceFormFactor.LARGE_SCREEN, largeScreen.formFactor)
        assertTrue(largeScreen.useTwoPane)
        assertEquals(3, largeScreen.homeGridColumns)
        assertEquals(940.dp, largeScreen.maxReadableWidth)
        assertEquals(56.dp, largeScreen.minTouchTarget)

        val tv = computeWindowAdaptiveInfo(1280.dp, 720.dp, formFactorOverride = DeviceFormFactor.TELEVISION)
        assertTrue(tv.isTv)
        assertTrue(tv.isWideLayout)
        assertTrue(tv.isLandscape)
        assertEquals(4, tv.homeGridColumns)
        assertEquals(48.dp, tv.horizontalPadding)
        assertEquals(24.dp, tv.tvOverscanVerticalPadding)
        assertEquals(60.dp, tv.minTouchTarget)
        assertEquals(1240.dp, tv.maxReadableWidth)

        val tvCompact = computeWindowAdaptiveInfo(960.dp, 540.dp, formFactorOverride = DeviceFormFactor.TELEVISION)
        assertTrue(tvCompact.isTv)
        assertTrue(tvCompact.isCompactHeight)
        assertEquals(4, tvCompact.homeGridColumns)

        val car = computeWindowAdaptiveInfo(1024.dp, 600.dp, formFactorOverride = DeviceFormFactor.CAR)
        assertTrue(car.isCar)
        assertTrue(car.isWideLayout)
        assertTrue(car.isCompactHeight)
        assertEquals(3, car.homeGridColumns)
        assertEquals(32.dp, car.horizontalPadding)
        assertEquals(64.dp, car.minTouchTarget)
        assertEquals(1100.dp, car.maxReadableWidth)

        val xr = computeWindowAdaptiveInfo(1100.dp, 800.dp, formFactorOverride = DeviceFormFactor.XR)
        assertTrue(xr.isXr)
        assertTrue(xr.isWideLayout)
        assertEquals(4, xr.homeGridColumns)
        assertEquals(28.dp, xr.horizontalPadding)
        assertEquals(56.dp, xr.minTouchTarget)
        assertEquals(1100.dp, xr.maxReadableWidth)
    }

    @Test
    fun `devanagari helper selects DevanagariFontFamily for pure and mixed Hindi strings`() {
        assertTrue("हिन्दी अनुवाद".containsDevanagari())
        assertTrue("1–20 & १–२०".containsDevanagari())
        assertTrue("Hindi स्वर • अ – अनार".containsDevanagari())
        assertFalse("English ABCD".containsDevanagari())

        assertEquals(DevanagariFontFamily, fontFamilyFor("हिन्दी अनुवाद", FredokaFontFamily))
        assertEquals(DevanagariFontFamily, fontFamilyFor("Hindi वर्णमाला", FredokaFontFamily))
        assertEquals(NunitoFontFamily, fontFamilyFor("A to Z Cards", NunitoFontFamily))
        assertEquals(FredokaFontFamily, fontFamilyFor("English ABCD", FredokaFontFamily))
    }

    @Test
    fun `hindi translations across stories, vehicles, emotions, habits, and safety are clear and complete`() {
        // Stories: no CJK period, fixed typos, complete Hindi pages & morals
        AdvancedCurriculumCatalog.stories.forEach { story ->
            assertTrue(story.hindiTitle.containsDevanagari())
            assertTrue(story.hindiMoralLesson.containsDevanagari())
            assertTrue(story.pages.isNotEmpty())
            story.pages.forEach { page ->
                assertTrue(page.hindiText.containsDevanagari())
                assertTrue(page.spokenHindi.containsDevanagari())
                assertFalse("Unexpected CJK period in story ${story.id}", page.hindiText.contains('。'))
                assertFalse("Unexpected CJK period in spokenHindi ${story.id}", page.spokenHindi.contains('。'))
                assertFalse("Expected भौंकने instead of भोंकने", page.hindiText.contains("भोंकने"))
            }
        }
        val dogStory = AdvancedCurriculumCatalog.stories.first { it.id == "story_greedy_dog" }
        assertTrue(dogStory.pages[1].hindiText.contains("परछाईं"))
        assertTrue(dogStory.pages[2].hindiText.contains("भौंकने"))

        // Vehicles & emotions: natural Hindi translations & full spoken phrases
        val balloon = ExtendedCurriculumCatalog.vehicles.first { it.id == "veh_hot_air_balloon" }
        assertEquals("गर्म हवा का गुब्बारा", balloon.hindiName)
        assertFalse(balloon.hindiName.contains("हॉट एयर बलून"))
        ExtendedCurriculumCatalog.vehicles.forEach { v ->
            assertTrue(v.hindiName.containsDevanagari())
            assertTrue(v.spokenHindi.containsDevanagari())
        }

        val proud = ExtendedCurriculumCatalog.emotions.first { it.id == "emo_proud" }
        assertEquals("गर्व", proud.hindiName)
        ExtendedCurriculumCatalog.emotions.forEach { e ->
            assertTrue(e.hindiName.containsDevanagari())
            assertTrue(e.spokenHindi.containsDevanagari())
        }

        // Daily habits & body safety: rich Hindi explanations and descriptions exposed in UI
        ExtendedCurriculumCatalog.dailyActivitiesAndHabits.forEach { item ->
            assertTrue(item.hindiTitle.containsDevanagari())
            assertTrue(item.hindiExplanation.containsDevanagari())
            assertTrue(item.spokenHindi.containsDevanagari())
        }

        BodySafetyCatalog.bodySafetyZones.forEach { zone ->
            assertTrue(zone.hindiTitle.containsDevanagari())
            assertTrue(zone.hindiSummary.containsDevanagari())
            assertTrue(zone.spokenHindi.containsDevanagari())
        }
        BodySafetyCatalog.bodySafetyRules.forEach { rule ->
            assertTrue(rule.hindiTitle.containsDevanagari())
            assertTrue(rule.hindiDescription.containsDevanagari())
            assertTrue(rule.spokenHindi.containsDevanagari())
        }
        BodySafetyCatalog.safeTouchScenarios.forEach { scenario ->
            assertTrue(scenario.hindiTitle.containsDevanagari())
            assertTrue(scenario.hindiSituation.containsDevanagari())
            assertTrue(scenario.hindiActionAdvice.containsDevanagari())
            assertTrue(scenario.spokenHindi.containsDevanagari())
        }

        // Maths object problems: explicit Hindi titles
        AdvancedCurriculumCatalog.mathsOperationProblems.forEach { problem ->
            assertTrue(problem.hindiTitle.containsDevanagari())
        }

        // Core catalogs: Hindi labels and warm spokenHindi phrases
        CurriculumCatalog.hindiSwar.forEach { card ->
            assertTrue(card.character.containsDevanagari())
            assertTrue(card.word.containsDevanagari())
            assertTrue(card.spokenHindi.containsDevanagari())
        }
        CurriculumCatalog.hindiVyanjan.forEach { card ->
            assertTrue(card.character.containsDevanagari())
            assertTrue(card.word.containsDevanagari())
            assertTrue(card.spokenHindi.containsDevanagari())
        }
        CurriculumCatalog.fruitsAndVeggies.forEach { item ->
            assertTrue(item.hindiTitle.containsDevanagari())
            assertTrue(item.spokenHindi.containsDevanagari())
        }
        CurriculumCatalog.animalsAndBirds.forEach { item ->
            assertTrue(item.hindiTitle.containsDevanagari())
            assertTrue(item.spokenHindi.containsDevanagari())
        }
        CurriculumCatalog.colors.forEach { item ->
            assertTrue(item.hindiTitle.containsDevanagari())
            assertTrue(item.spokenHindi.containsDevanagari())
        }
        CurriculumCatalog.shapes.forEach { item ->
            assertTrue(item.hindiTitle.containsDevanagari())
            assertTrue(item.spokenHindi.containsDevanagari())
        }
    }

    @Test
    fun `hindi voice normalization, fallback transliteration, and recognition preserve devanagari`() {
        val normalized = AudioEngine.normalizeHindiSpeechText("अः (खाली) • अनार — सेब!")
        assertFalse(normalized.contains("•"))
        assertFalse(normalized.contains("("))
        assertFalse(normalized.contains("—"))
        assertTrue(normalized.contains("अः"))
        assertTrue(normalized.contains("अनार"))

        val transliterated = AudioEngine.transliterateDevanagariFallback("अ से अनार")
        assertTrue(transliterated.contains("a se anar", ignoreCase = true) || transliterated.contains("a se anaar", ignoreCase = true))

        assertTrue(VoiceRecognitionHelper.matchesTargetWord("बिल्ली", listOf("बिल्ली")))
        assertTrue(VoiceRecognitionHelper.matchesTargetWord("यह मेरी गेंद है", listOf("गेंद")))
        assertTrue(VoiceRecognitionHelper.matchesTargetWord("आँखें", listOf("आँखें")))
        assertFalse(VoiceRecognitionHelper.matchesTargetWord("गाड़ी", listOf("बिल्ली")))
    }

    @Test
    fun `spoken hindi phrases across body parts, first words, varnamala, tracing, and smart revision are rich and natural`() {
        CurriculumCatalog.allBodyParts.forEach { part ->
            assertTrue(part.spokenHindi.containsDevanagari())
            assertTrue("Expected multi-word Hindi phrase for ${part.id}", part.spokenHindi.contains(" "))
        }
        AdvancedCurriculumCatalog.firstWords.forEach { word ->
            assertTrue(word.spokenHindi.containsDevanagari())
            assertTrue("Expected multi-word Hindi phrase for ${word.id}", word.spokenHindi.contains(" "))
        }
        (CurriculumCatalog.hindiSwar + CurriculumCatalog.hindiVyanjan).forEach { card ->
            if (card.word.contains("खाली")) {
                assertTrue(card.spokenHindi.contains("खाली अक्षर"))
            } else {
                assertTrue(card.spokenHindi.contains("से"))
            }
        }
        (AdvancedCurriculumCatalog.hindiSwarTraceItems + AdvancedCurriculumCatalog.hindiVyanjanTraceItems).forEach { trace ->
            assertTrue(trace.spokenPrompt.containsDevanagari())
        }
        val questions = SmartRevisionUseCase().generateSmartRevisionSession(emptyMap(), questionCount = 25)
        val hindiQuestions = questions.filter { it.category == LearningCategory.HINDI_SWAR }
        hindiQuestions.forEach { q ->
            assertTrue("Hindi revision question should flag isHindiPrompt", q.isHindiPrompt)
            assertTrue(q.spokenPrompt.containsDevanagari())
        }
    }
}
