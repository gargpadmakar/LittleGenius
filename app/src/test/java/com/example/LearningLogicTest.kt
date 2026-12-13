package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.audio.AudioEngine
import com.example.data.local.LittleGeniusDatabase
import com.example.data.local.SettingsDataStore
import com.example.data.repository.LearningRepository
import com.example.domain.model.GameType
import com.example.domain.model.LearningCategory
import com.example.ui.viewmodel.GameViewModel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class LearningLogicTest {

    private lateinit var database: LittleGeniusDatabase
    private lateinit var repository: LearningRepository
    private lateinit var audioEngine: AudioEngine

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        database = Room.inMemoryDatabaseBuilder(context, LittleGeniusDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = LearningRepository(database.progressDao(), SettingsDataStore(context))
        audioEngine = AudioEngine(context)
    }

    @After
    fun tearDown() {
        audioEngine.release()
        database.close()
    }

    @Test
    fun `progress tracking records introduced letters and repeated recognition`() = runTest {
        repository.recordItemIntroduced("alpha_a", LearningCategory.ENGLISH_ABCD)
        repository.recordGameCorrect("alpha_a", LearningCategory.ENGLISH_ABCD, starsToAdd = 2)
        repository.recordGameCorrect("alpha_a", LearningCategory.ENGLISH_ABCD, starsToAdd = 2)
        repository.addLearningSeconds(75L)

        val stats = repository.dashboardStats.first()
        assertEquals(1, stats.lettersIntroduced)
        assertEquals(1, stats.itemsRepeatedlyRecognized)
        assertEquals(5, stats.totalStars)
        assertEquals(75L, stats.totalLearningSeconds)
    }

    @Test
    fun `all 6 learning games generate 5 questions with 3 options and gentle hints`() = runTest {
        val gameVm = GameViewModel(repository, audioEngine)
        for (gameType in GameType.entries) {
            gameVm.startGame(gameType)
            val state = gameVm.uiState.value
            assertEquals(5, state.questions.size)
            val q = state.currentQuestion!!
            assertEquals(3, q.options.size)

            // Tapping wrong option gives a gentle hint without ending or punishing
            val wrongOpt = q.options.first { it.id != q.correctOptionId }
            gameVm.selectOption(wrongOpt)
            val afterWrong = gameVm.uiState.value
            assertFalse(afterWrong.solvedCurrent)
            assertTrue(afterWrong.hintedOptionIds.contains(wrongOpt.id))
        }
    }
}
