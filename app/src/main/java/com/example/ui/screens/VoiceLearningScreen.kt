package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.AudioEngine
import com.example.data.curriculum.AdvancedCurriculumCatalog
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class VoiceLearningTab(val id: String, val label: String) {
    LISTEN_SELECT("listen_select", "Listen & Pick"),
    AUDIO_QUIZ("audio_quiz", "Audio Quiz"),
    SPOKEN_PRACTICE("spoken", "Speak & Practice")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VoiceLearningScreen(
    starsCount: Int,
    voiceEnabled: Boolean,
    voiceActivitiesEnabled: Boolean,
    audioEngine: AudioEngine,
    onQuizAttempt: (String, LearningCategory, Boolean) -> Unit,
    onActivityCompleted: (LearningCategory) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var activeTab by remember { mutableStateOf(VoiceLearningTab.LISTEN_SELECT) }
    var celebrate by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("Tap Hear Word, listen closely, and play with cheerful voices!") }
    var refreshKey by remember { mutableIntStateOf(0) }
    var spokenIndex by remember { mutableIntStateOf(0) }

    DisposableEffect(Unit) {
        onDispose { audioEngine.stopSpeaking() }
    }

    val listenPrompts = remember(refreshKey, colors) {
        val sample = CurriculumCatalog.animalsAndBirds.shuffled().take(4)
        sample.map { card ->
            val distractors = CurriculumCatalog.animalsAndBirds.filter { it.id != card.id }.shuffled().take(2)
            val opts = (listOf(card) + distractors).shuffled().map {
                ReusableOptionItem(
                    id = it.id,
                    title = it.title,
                    subtitle = it.hindiTitle,
                    illustrationKey = it.illustrationKey,
                    accentColor = colors.flashcardAccent(it.accentColor),
                    cardColor = colors.flashcardTint(it.cardColor, it.accentColor),
                    isHindiSubtitle = true
                )
            }
            ReusableQuizPrompt(
                targetItemId = card.id,
                promptTitle = "Listen & Pick the Picture!",
                promptSubtitle = "Tap Hear Question, then tap the matching friend",
                spokenPrompt = "Can you find the ${card.title}?",
                promptIllustrationKey = null,
                showIllustrationOnPrompt = false,
                correctOptionId = card.id,
                options = opts,
                gentleHintText = "Listen again! We are looking for ${card.title}!"
            )
        }
    }

    val audioQuizPrompts = remember(refreshKey, colors) {
        val sample = CurriculumCatalog.fruitsAndVeggies.shuffled().take(4)
        sample.map { card ->
            val distractors = CurriculumCatalog.fruitsAndVeggies.filter { it.id != card.id }.shuffled().take(2)
            val opts = (listOf(card) + distractors).shuffled().map {
                ReusableOptionItem(
                    id = it.id,
                    title = it.title,
                    subtitle = it.hindiTitle,
                    illustrationKey = it.illustrationKey,
                    accentColor = colors.flashcardAccent(it.accentColor),
                    cardColor = colors.flashcardTint(it.cardColor, it.accentColor),
                    isHindiSubtitle = true
                )
            }
            ReusableQuizPrompt(
                targetItemId = card.id,
                promptTitle = "Yummy Audio Quiz!",
                promptSubtitle = "Tap to hear which yummy fruit or veggie to pick!",
                spokenPrompt = "Tap the ${card.title}!",
                promptIllustrationKey = null,
                showIllustrationOnPrompt = false,
                correctOptionId = card.id,
                options = opts,
                gentleHintText = "That's okay! Listen for ${card.title}!"
            )
        }
    }

    val speakWords = AdvancedCurriculumCatalog.firstWords
    val activeSpeakWord = speakWords[spokenIndex % speakWords.size]
    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

    @Composable
    fun VoiceTabsRow() {
        FlowRow(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = windowInfo.maxReadableWidth)
                .padding(horizontal = if (scrollChrome) 0.dp else windowInfo.horizontalPadding, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VoiceLearningTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Surface(
                    onClick = {
                        audioEngine.playTap()
                        activeTab = tab
                    },
                    shape = RoundedCornerShape(50),
                    color = if (selected) colors.primary else colors.surface,
                    border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                    modifier = Modifier
                        .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                        .platformFocusRing(colors.primary, RoundedCornerShape(50))
                        .testTag("voice_tab_${tab.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = tab.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.onPrimary else colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = if (scrollChrome) {
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxSize()
            }
        ) {
            ToddlerTopBar(
                title = "Voice Play",
                starsCount = starsCount,
                voiceEnabled = voiceEnabled,
                onBackClick = onBack,
                onToggleVoice = onToggleVoice,
                onStarsClick = onOpenStars
            )

            if (!scrollChrome) {
                Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                    VoiceTabsRow()
                }
            }

            val contentModifier = if (scrollChrome) {
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = windowInfo.maxReadableWidth)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 10.dp)
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = windowInfo.maxReadableWidth)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 10.dp)
            }

            Column(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                if (scrollChrome) {
                    VoiceTabsRow()
                }

                MascotSpeechBanner(
                    message = mascotMessage,
                    mood = if (celebrate) MascotMood.CELEBRATING else MascotMood.HAPPY_JUMP,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(mascotMessage)
                    }
                )

                when (activeTab) {
                    VoiceLearningTab.LISTEN_SELECT -> {
                        ReusableQuizBoard(
                            category = LearningCategory.ANIMALS_BIRDS,
                            prompts = listenPrompts,
                            audioEngine = audioEngine,
                            isSpeaking = isSpeaking,
                            onQuizAttempt = onQuizAttempt,
                            onActivityCompleted = onActivityCompleted,
                            onRefreshSet = { refreshKey++ },
                            onCelebrateChange = { celebrate = it },
                            onMascotFeedback = { msg, _ -> mascotMessage = msg },
                            testTagPrefix = "voice_listen"
                        )
                    }
                    VoiceLearningTab.AUDIO_QUIZ -> {
                        ReusableQuizBoard(
                            category = LearningCategory.FRUITS_VEGGIES,
                            prompts = audioQuizPrompts,
                            audioEngine = audioEngine,
                            isSpeaking = isSpeaking,
                            onQuizAttempt = onQuizAttempt,
                            onActivityCompleted = onActivityCompleted,
                            onRefreshSet = { refreshKey++ },
                            onCelebrateChange = { celebrate = it },
                            onMascotFeedback = { msg, _ -> mascotMessage = msg },
                            testTagPrefix = "voice_quiz"
                        )
                    }
                    VoiceLearningTab.SPOKEN_PRACTICE -> {
                        ReusableVoiceActivityBoard(
                            promptItemId = activeSpeakWord.id,
                            category = LearningCategory.FIRST_WORDS,
                            promptTitle = "Say: ${activeSpeakWord.englishWord}",
                            spokenTargetPhrase = "${activeSpeakWord.englishWord}! ${activeSpeakWord.examplePhrase}",
                            expectedVoiceWords = listOf(activeSpeakWord.englishWord),
                            illustrationKey = activeSpeakWord.illustrationKey,
                            cardAccent = activeSpeakWord.accentColor,
                            voiceActivitiesEnabled = voiceActivitiesEnabled,
                            audioEngine = audioEngine,
                            isSpeaking = isSpeaking,
                            onSuccess = { id, cat ->
                                onQuizAttempt(id, cat, true)
                                celebrate = true
                                mascotMessage = "Super speaking, Little Star!"
                            },
                            onNextItem = {
                                celebrate = false
                                spokenIndex = (spokenIndex + 1) % speakWords.size
                            },
                            testTagPrefix = "voice_spoken"
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        ConfettiAndStarsBurst(active = celebrate, modifier = Modifier.fillMaxSize())
    }
}
