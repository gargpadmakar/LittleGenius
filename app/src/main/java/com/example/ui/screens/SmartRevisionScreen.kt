package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AudioEngine
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.RevisionRecommendation
import com.example.domain.model.SmartRevisionQuestion
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun SmartRevisionScreen(
    starsCount: Int,
    voiceEnabled: Boolean,
    audioEngine: AudioEngine,
    recommendations: List<RevisionRecommendation>,
    onBuildSession: (Set<String>) -> List<SmartRevisionQuestion>,
    onQuizAttempt: (String, LearningCategory, Boolean) -> Unit,
    onRevisionCompleted: (String, LearningCategory) -> Unit,
    onActivityCompleted: (LearningCategory) -> Unit,
    onOpenCategory: (LearningCategory) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var recentlyAskedIds by remember { mutableStateOf(emptySet<String>()) }
    var sessionSeed by remember { mutableIntStateOf(0) }
    var celebrate by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("Let's do a fun mixed recap to remember what we learned!") }

    val sessionQuestions = remember(sessionSeed) {
        onBuildSession(recentlyAskedIds)
    }

    DisposableEffect(Unit) {
        onDispose { audioEngine.stopSpeaking() }
    }

    val quizPrompts = remember(sessionQuestions, colors) {
        sessionQuestions.map { q ->
            ReusableQuizPrompt(
                targetItemId = q.itemId,
                promptTitle = q.promptTitle,
                promptSubtitle = q.promptSubtitle,
                spokenPrompt = q.spokenPrompt,
                promptIllustrationKey = q.illustrationKey,
                showIllustrationOnPrompt = false,
                correctOptionId = q.correctOptionId,
                options = q.optionIds.mapIndexed { idx, optId ->
                    val palette = listOf(colors.primary, colors.secondary, colors.info)
                    val tints = listOf(colors.primaryContainer, colors.secondaryContainer, colors.infoContainer)
                    ReusableOptionItem(
                        id = optId,
                        title = q.optionTitles[idx],
                        subtitle = q.optionSubtitles[idx],
                        illustrationKey = q.optionIllustrations[idx],
                        accentColor = palette[idx % palette.size],
                        cardColor = tints[idx % tints.size],
                        isHindiSubtitle = q.optionSubtitles[idx].containsDevanagari() ||
                            q.category == LearningCategory.HINDI_SWAR ||
                            q.category == LearningCategory.HINDI_VYANJAN
                    )
                },
                gentleHintText = q.gentleHint,
                isHindiPrompt = q.isHindiPrompt
            )
        }
    }

    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

    @Composable
    fun RevisionRecommendationCard(rec: RevisionRecommendation, modifier: Modifier = Modifier) {
        Surface(
            onClick = {
                audioEngine.playTap()
                onOpenCategory(rec.category)
            },
            shape = RoundedCornerShape(LittleGeniusRadii.card),
            color = colors.surface,
            border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.35f)),
            modifier = modifier
                .platformFocusRing(colors.primary)
                .testTag("revision_rec_${rec.id}")
        ) {
            Row(
                modifier = Modifier.padding(if (windowInfo.isWearOs) 10.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.highlight)
                Column(modifier = Modifier.weight(1f)) {
                    Text(rec.title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                    Text(
                        text = rec.reason,
                        style = if (windowInfo.isWearOs) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, contentDescription = "Open", tint = colors.primary)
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
                title = "Smart Revision",
                starsCount = starsCount,
                voiceEnabled = voiceEnabled,
                onBackClick = onBack,
                onToggleVoice = onToggleVoice,
                onStarsClick = onOpenStars
            )

            val contentModifier = if (scrollChrome) {
                Modifier
                    .fillMaxWidth()
                    .widthIn(max = windowInfo.maxReadableWidth)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 8.dp)
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .widthIn(max = windowInfo.maxReadableWidth)
                    .align(Alignment.CenterHorizontally)
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 8.dp)
            }

            Column(
                modifier = contentModifier,
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MascotSpeechBanner(
                    message = mascotMessage,
                    mood = if (celebrate) MascotMood.CELEBRATING else MascotMood.THINKING,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(mascotMessage)
                    }
                )

                ReusableQuizBoard(
                    category = LearningCategory.ENGLISH_ABCD,
                    prompts = quizPrompts,
                    audioEngine = audioEngine,
                    isSpeaking = isSpeaking,
                    onQuizAttempt = { itemId, _, isCorrect ->
                        val matchedCategory = sessionQuestions.firstOrNull { it.itemId == itemId }?.category
                            ?: LearningCategory.ENGLISH_ABCD
                        onQuizAttempt(itemId, matchedCategory, isCorrect)
                        if (isCorrect) {
                            onRevisionCompleted(itemId, matchedCategory)
                        }
                    },
                    onActivityCompleted = {
                        onActivityCompleted(LearningCategory.ENGLISH_ABCD)
                    },
                    onRefreshSet = {
                        recentlyAskedIds = (recentlyAskedIds + sessionQuestions.map { it.itemId }).take(18).toSet()
                        sessionSeed++
                    },
                    onCelebrateChange = { celebrate = it },
                    onMascotFeedback = { msg, _ -> mascotMessage = msg },
                    testTagPrefix = "smart_revision"
                )

                if (recommendations.isNotEmpty()) {
                    Text(
                        text = "Suggested Quick Practice",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp)
                    )

                    if (windowInfo.useTwoPane) {
                        recommendations.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(IntrinsicSize.Max),
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                pair.forEach { rec ->
                                    RevisionRecommendationCard(
                                        rec = rec,
                                        modifier = Modifier
                                            .weight(1f)
                                            .fillMaxHeight()
                                    )
                                }
                                if (pair.size == 1) {
                                    Spacer(modifier = Modifier.weight(1f))
                                }
                            }
                        }
                    } else {
                        recommendations.forEach { rec ->
                            RevisionRecommendationCard(rec = rec, modifier = Modifier.fillMaxWidth())
                        }
                    }
                }

                Spacer(Modifier.height(12.dp))
            }
        }

        ConfettiAndStarsBurst(active = celebrate, modifier = Modifier.fillMaxSize())
    }
}
