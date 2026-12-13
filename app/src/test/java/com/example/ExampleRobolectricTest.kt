package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createAndroidComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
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
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Hello Little Star!").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_learning_button").assertIsDisplayed().performClick()
        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithTag("abcd_flashcard").assertIsDisplayed()
        composeTestRule.onNodeWithText("Apple").assertIsDisplayed()
    }
}
