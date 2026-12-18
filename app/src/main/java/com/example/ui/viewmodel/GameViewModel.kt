package com.example.ui.viewmodel

import androidx.compose.ui.graphics.Color
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.AudioEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.repository.LearningRepository
import com.example.domain.model.GameType
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class GameOption(
    val id: String,
    val label: String,
    val subLabel: String = "",
    val illustrationKey: String? = null,
    val swatchColor: Color? = null,
    val isHindiText: Boolean = false
)

data class GameQuestion(
    val targetItemId: String,
    val category: LearningCategory,
    val promptText: String,
    val spokenPrompt: String,
    val isHindiPrompt: Boolean = false,
    val animalSfxKey: String? = null,
    val visualHintIllustrationKey: String? = null,
    val countValue: Int? = null,
    val correctOptionId: String,
    val options: List<GameOption>,
    val gentleHintText: String
)

data class GameUiState(
    val gameType: GameType = GameType.FIND_ALPHABET,
    val questions: List<GameQuestion> = emptyList(),
    val currentIndex: Int = 0,
    val roundStars: Int = 0,
    val mascotMood: MascotMood = MascotMood.THINKING,
    val mascotMessage: String = "",
    val hintedOptionIds: Set<String> = emptySet(),
    val solvedCurrent: Boolean = false,
    val roundFinished: Boolean = false
) {
    val currentQuestion: GameQuestion?
        get() = questions.getOrNull(currentIndex)
}

class GameViewModel(
    private val repository: LearningRepository,
    private val audioEngine: AudioEngine
) : ViewModel() {

    private val _uiState = MutableStateFlow(GameUiState())
    val uiState: StateFlow<GameUiState> = _uiState.asStateFlow()

    private val praiseMessages = listOf(
        "Yay! You got it, Little Star!",
        "Super duper! Great job!",
        "Woohoo! You are so smart!",
        "Bravo! Shining bright like a star!",
        "Hooray! Keep going!"
    )

    fun startGame(gameType: GameType) {
        val questions = buildQuestionsFor(gameType)
        _uiState.value = GameUiState(
            gameType = gameType,
            questions = questions,
            currentIndex = 0,
            roundStars = 0,
            mascotMood = MascotMood.THINKING,
            mascotMessage = gameType.mascotIntro,
            hintedOptionIds = emptySet(),
            solvedCurrent = false,
            roundFinished = false
        )
        questions.firstOrNull()?.let { speakQuestion(it) }
    }

    fun repeatQuestionPrompt() {
        val q = _uiState.value.currentQuestion ?: return
        audioEngine.playTap()
        speakQuestion(q)
    }

    private fun speakQuestion(question: GameQuestion) {
        if (question.animalSfxKey != null) {
            audioEngine.playAnimalSound(question.animalSfxKey)
            viewModelScope.launch {
                delay(700L)
                audioEngine.speakEnglish(question.spokenPrompt)
            }
        } else if (question.isHindiPrompt) {
            audioEngine.speakHindiAlwaysIfVoiceOn(question.spokenPrompt)
        } else {
            audioEngine.speakEnglish(question.spokenPrompt)
        }
    }

    fun selectOption(option: GameOption) {
        val state = _uiState.value
        val question = state.currentQuestion ?: return
        if (state.solvedCurrent || state.roundFinished) return

        if (option.id == question.correctOptionId) {
            audioEngine.playStar()
            val praise = if (question.isHindiPrompt) {
                "शाबाश! बिल्कुल सही!"
            } else {
                praiseMessages.random()
            }
            _uiState.update {
                it.copy(
                    solvedCurrent = true,
                    roundStars = it.roundStars + 2,
                    mascotMood = MascotMood.CELEBRATING,
                    mascotMessage = praise
                )
            }
            audioEngine.speakAuto(praise)

            viewModelScope.launch {
                repository.recordGameCorrect(question.targetItemId, question.category, starsToAdd = 2)
                delay(1450L)
                advanceToNextQuestion()
            }
        } else {
            // Toddler-friendly: no punishment, gentle hint, keep trying!
            audioEngine.playGentleHint()
            _uiState.update {
                it.copy(
                    hintedOptionIds = it.hintedOptionIds + option.id,
                    mascotMood = MascotMood.ENCOURAGING,
                    mascotMessage = question.gentleHintText
                )
            }
            audioEngine.speakAuto(question.gentleHintText)
            viewModelScope.launch {
                repository.recordQuizAttempt(question.targetItemId, question.category, isCorrect = false, starsToAdd = 0)
            }
        }
    }

    private suspend fun advanceToNextQuestion() {
        val state = _uiState.value
        val nextIndex = state.currentIndex + 1
        if (nextIndex >= state.questions.size) {
            repository.recordGameRoundCompleted(bonusStars = 3)
            audioEngine.playCelebrate()
            val finishMsg = "Amazing! You earned ${state.roundStars + 3} shiny stars!"
            _uiState.update {
                it.copy(
                    roundStars = it.roundStars + 3,
                    roundFinished = true,
                    mascotMood = MascotMood.CELEBRATING,
                    mascotMessage = finishMsg
                )
            }
            audioEngine.speakEnglish(finishMsg)
        } else {
            val nextQuestion = state.questions[nextIndex]
            _uiState.update {
                it.copy(
                    currentIndex = nextIndex,
                    hintedOptionIds = emptySet(),
                    solvedCurrent = false,
                    mascotMood = MascotMood.THINKING,
                    mascotMessage = nextQuestion.promptText
                )
            }
            delay(200L)
            speakQuestion(nextQuestion)
        }
    }

    private fun buildQuestionsFor(gameType: GameType): List<GameQuestion> {
        val totalQuestions = 5
        return when (gameType) {
            GameType.FIND_ALPHABET -> {
                val pool = CurriculumCatalog.englishAlphabets.shuffled().take(totalQuestions)
                pool.map { target ->
                    val distractors = CurriculumCatalog.englishAlphabets
                        .filter { it.id != target.id }
                        .shuffled()
                        .take(2)
                    val options = (listOf(target) + distractors).shuffled().map {
                        GameOption(
                            id = it.id,
                            label = "${it.uppercase} ${it.lowercase}",
                            subLabel = it.word
                        )
                    }
                    GameQuestion(
                        targetItemId = target.id,
                        category = LearningCategory.ENGLISH_ABCD,
                        promptText = "Tap the letter ${target.uppercase}",
                        spokenPrompt = "Find the letter ${target.uppercase}! ${target.uppercase} for ${target.word}!",
                        correctOptionId = target.id,
                        options = options,
                        gentleHintText = "Almost! Look for ${target.uppercase} for ${target.word}!"
                    )
                }
            }

            GameType.MATCH_PICTURE_LETTER -> {
                val pool = CurriculumCatalog.englishAlphabets.shuffled().take(totalQuestions)
                pool.map { target ->
                    val distractors = CurriculumCatalog.englishAlphabets
                        .filter { it.id != target.id }
                        .shuffled()
                        .take(2)
                    val options = (listOf(target) + distractors).shuffled().map {
                        GameOption(
                            id = it.id,
                            label = it.uppercase,
                            subLabel = it.lowercase
                        )
                    }
                    GameQuestion(
                        targetItemId = target.id,
                        category = LearningCategory.ENGLISH_ABCD,
                        promptText = "${target.word} starts with which letter?",
                        spokenPrompt = "Which letter starts ${target.word}?",
                        visualHintIllustrationKey = target.illustrationKey,
                        correctOptionId = target.id,
                        options = options,
                        gentleHintText = "Try again! ${target.word} starts with ${target.uppercase}!"
                    )
                }
            }

            GameType.IDENTIFY_COLOR -> {
                val pool = CurriculumCatalog.colors.shuffled().take(totalQuestions)
                pool.map { target ->
                    val distractors = CurriculumCatalog.colors
                        .filter { it.id != target.id }
                        .shuffled()
                        .take(2)
                    val options = (listOf(target) + distractors).shuffled().map {
                        GameOption(
                            id = it.id,
                            label = it.title,
                            swatchColor = it.swatchColor
                        )
                    }
                    GameQuestion(
                        targetItemId = target.id,
                        category = LearningCategory.COLORS_SHAPES,
                        promptText = "Tap the ${target.title} color!",
                        spokenPrompt = "Can you find the color ${target.title}?",
                        correctOptionId = target.id,
                        options = options,
                        gentleHintText = "Nice try! Find the bright ${target.title} splash!"
                    )
                }
            }

            GameType.COUNT_OBJECTS -> {
                // Friendly toddler range 1 to 6 for quick visual counting
                val pool = CurriculumCatalog.numbers.take(6).shuffled().take(totalQuestions)
                pool.map { target ->
                    val distractors = CurriculumCatalog.numbers.take(6)
                        .filter { it.id != target.id }
                        .shuffled()
                        .take(2)
                    val options = (listOf(target) + distractors).shuffled().map {
                        GameOption(
                            id = it.id,
                            label = it.value.toString(),
                            subLabel = it.hindiNumeral
                        )
                    }
                    GameQuestion(
                        targetItemId = target.id,
                        category = LearningCategory.NUMBERS,
                        promptText = "How many ${target.objectPlural}?",
                        spokenPrompt = "Count the ${target.objectPlural}! How many do you see?",
                        visualHintIllustrationKey = target.illustrationKey,
                        countValue = target.value,
                        correctOptionId = target.id,
                        options = options,
                        gentleHintText = "Let's count slowly together! There are ${target.value}!"
                    )
                }
            }

            GameType.ANIMAL_SOUND -> {
                val soundAnimals = CurriculumCatalog.animalsAndBirds
                    .filter { it.animalSfxKey != null }
                    .shuffled()
                    .take(totalQuestions)
                soundAnimals.map { target ->
                    val distractors = CurriculumCatalog.animalsAndBirds
                        .filter { it.id != target.id }
                        .shuffled()
                        .take(2)
                    val options = (listOf(target) + distractors).shuffled().map {
                        GameOption(
                            id = it.id,
                            label = it.title,
                            subLabel = it.hindiTitle,
                            illustrationKey = it.illustrationKey
                        )
                    }
                    GameQuestion(
                        targetItemId = target.id,
                        category = LearningCategory.ANIMALS_BIRDS,
                        promptText = "Who says \"${target.soundLabel}\"?",
                        spokenPrompt = "Who says ${target.soundLabel}?",
                        animalSfxKey = target.animalSfxKey,
                        correctOptionId = target.id,
                        options = options,
                        gentleHintText = "Listen closely! ${target.title} says ${target.soundLabel}!"
                    )
                }
            }

            GameType.HINDI_LETTER -> {
                val hindiPool = (CurriculumCatalog.hindiSwar.take(8) + CurriculumCatalog.hindiVyanjan.take(10))
                    .shuffled()
                    .take(totalQuestions)
                hindiPool.map { target ->
                    val allPool = CurriculumCatalog.hindiSwar + CurriculumCatalog.hindiVyanjan
                    val distractors = allPool
                        .filter { it.id != target.id }
                        .shuffled()
                        .take(2)
                    val options = (listOf(target) + distractors).shuffled().map {
                        GameOption(
                            id = it.id,
                            label = it.character,
                            subLabel = it.word,
                            isHindiText = true
                        )
                    }
                    val category = if (target.id.startsWith("swar")) {
                        LearningCategory.HINDI_SWAR
                    } else {
                        LearningCategory.HINDI_VYANJAN
                    }
                    GameQuestion(
                        targetItemId = target.id,
                        category = category,
                        promptText = "अक्षर ${target.character} पहचानो (${target.word})",
                        spokenPrompt = target.spokenHindi,
                        isHindiPrompt = true,
                        visualHintIllustrationKey = target.illustrationKey,
                        correctOptionId = target.id,
                        options = options,
                        gentleHintText = "कोई बात नहीं! ${target.character}, ${target.character} से ${target.word} ढूँढो!"
                    )
                }
            }
        }
    }
}
