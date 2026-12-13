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
}
