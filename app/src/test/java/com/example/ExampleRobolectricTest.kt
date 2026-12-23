package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasScrollToNodeAction
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.ui.test.onFirst
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToNode
import androidx.test.core.app.ApplicationProvider
import com.example.data.curriculum.CurriculumCatalog
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeTestRule = createAndroidComposeRule<MainActivity>()

    private fun dismissSplashIfVisible() {
        composeTestRule.waitForIdle()
        if (composeTestRule.onAllNodesWithTag("splash_screen_root").fetchSemanticsNodes().isNotEmpty()) {
            composeTestRule.onNodeWithTag("splash_screen_root").performClick()
            composeTestRule.mainClock.advanceTimeBy(800L)
            composeTestRule.waitForIdle()
        }
    }

    @Test
    fun `animated splash screen dismisses on tap to reveal home`() {
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("splash_screen_root").assertIsDisplayed().performClick()
        composeTestRule.mainClock.advanceTimeBy(800L)
        composeTestRule.waitForIdle()
        assertTrue(
            composeTestRule.onAllNodesWithTag("splash_screen_root").fetchSemanticsNodes().isEmpty()
        )
        composeTestRule.onNodeWithText("Hello Little Star!").assertIsDisplayed()
    }

    @Test
    fun `read app_name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Little Genius", appName)
    }

    @Test
    fun `curriculum catalog contains complete offline syllabus`() {
        assertEquals(26, CurriculumCatalog.englishAlphabets.size)
        assertEquals(13, CurriculumCatalog.hindiSwar.size)
        assertEquals(36, CurriculumCatalog.hindiVyanjan.size)
        assertEquals(20, CurriculumCatalog.numbers.size)
        assertTrue(CurriculumCatalog.fruitsAndVeggies.size >= 6)
        assertTrue(CurriculumCatalog.animalsAndBirds.size >= 8)
        assertEquals(8, CurriculumCatalog.colors.size)
        assertEquals(5, CurriculumCatalog.shapes.size)
    }

    @Test
    fun `home screen renders greeting and navigates to English ABCD`() {
        dismissSplashIfVisible()
        composeTestRule.onNodeWithText("Hello Little Star!").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_learning_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("abcd_flashcard").assertIsDisplayed()
        composeTestRule.onNodeWithText("A for Apple").performScrollTo().assertIsDisplayed()
    }

    @Test
    fun `my body screen displays good touch and bad touch interactive tabs`() {
        dismissSplashIfVisible()
        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("home_tile_my_body"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_tile_my_body").performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("body_mode_safe_touch").performScrollTo().performClick()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("safe_touch_pane").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("safety_zone_detail_card").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("safety_three_rules_card").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("safety_tab_cards").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("safe_touch_scenario_card").performScrollTo().assertIsDisplayed()

        composeTestRule.onNodeWithTag("safety_tab_quiz").performScrollTo().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("safety_quiz_good_button").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithTag("safety_quiz_bad_button").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w220dp-h220dp-round")
    fun `wear os round ultra-compact display renders home and english alphabet without truncation`() {
        dismissSplashIfVisible()
        composeTestRule.onNodeWithText("Hello Little Star!").performScrollTo().assertIsDisplayed()
        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("home_tile_english_abcd"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_tile_english_abcd").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("abcd_flashcard").performScrollTo().assertIsDisplayed()
        composeTestRule.onNodeWithText("A for Apple").performScrollTo().assertIsDisplayed()
    }

    @Test
    @Config(sdk = [36], qualifiers = "w1280dp-h720dp-television", fontScale = 1.4f)
    fun `television viewport with large font scale renders home and safe touch controls cleanly`() {
        dismissSplashIfVisible()
        composeTestRule.onNodeWithText("Hello Little Star!").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_learning_button").assertIsDisplayed()
        composeTestRule.onAllNodes(hasScrollToNodeAction()).onFirst()
            .performScrollToNode(hasTestTag("home_tile_my_body"))
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("home_tile_my_body").performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("body_mode_safe_touch").performScrollTo().assertIsDisplayed()
    }
}
