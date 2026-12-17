package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.audio.AudioEngine
import com.example.domain.model.DailyJourneyStep
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun DailyJourneyScreen(
    starsCount: Int,
    steps: List<DailyJourneyStep>,
    voiceEnabled: Boolean,
    audioEngine: AudioEngine,
    onOpenCategory: (LearningCategory) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val isSpeaking by audioEngine.isSpeaking.collectAsState()
    val completedCount = steps.count { it.isCompletedToday }
    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

    DisposableEffect(Unit) {
        onDispose { audioEngine.stopSpeaking() }
    }

    @Composable
    fun JourneyStepCard(step: DailyJourneyStep, modifier: Modifier = Modifier) {
        val done = step.isCompletedToday
        Surface(
            onClick = {
                audioEngine.playTap()
                onOpenCategory(step.category)
            },
            shape = RoundedCornerShape(LittleGeniusRadii.card),
            color = if (done) colors.successContainer else colors.surface,
            border = BorderStroke(2.dp, if (done) colors.success else colors.primary.copy(alpha = 0.4f)),
            shadowElevation = LittleGeniusElevation.card,
            modifier = modifier
                .platformFocusRing(if (done) colors.success else colors.primary)
                .testTag("journey_step_${step.id}")
        ) {
            Row(
                modifier = Modifier.padding(if (windowInfo.isWearOs) 10.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isWearOs) 10.dp else 12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = if (done) colors.success else colors.primaryContainer,
                    modifier = Modifier.size(if (windowInfo.isWearOs) 36.dp else 44.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        if (done) {
                            Icon(
                                Icons.Rounded.CheckCircle,
                                contentDescription = "Completed",
                                tint = colors.contrastContentOn(colors.success)
                            )
                        } else {
                            Text(
                                text = step.stepNumber.toString(),
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.onPrimaryContainer,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                if (!windowInfo.isWearOs) {
                    CartoonIllustration(
                        illustrationKey = step.illustrationKey,
                        accentColor = colors.primary,
                        animateSubject = false,
                        modifier = Modifier.size(if (windowInfo.isSmallPhone) 46.dp else 54.dp)
                    )
                }

                Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                    Text(
                        text = step.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = step.subtitle,
                        style = if (windowInfo.isWearOs) MaterialTheme.typography.bodySmall else MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = "Go to ${step.title}",
                    tint = if (done) colors.success else colors.primary
                )
            }
        }
    }

    Column(
        modifier = if (scrollChrome) {
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
        } else {
            Modifier
                .fillMaxSize()
                .background(colors.background)
        }
    ) {
        ToddlerTopBar(
            title = "My Learning Journey",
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
            MascotSpeechBanner(
                message = if (completedCount >= steps.size) {
                    "Hooray! You finished today's entire learning adventure!"
                } else {
                    "Pick any step you feel like playing today — no rush, just fun!"
                },
                mood = if (completedCount >= steps.size) MascotMood.CELEBRATING else MascotMood.WELCOME,
                compact = true,
                isSpeaking = isSpeaking,
                onMascotTap = {
                    audioEngine.playTap()
                    audioEngine.speakEnglish("Pick any step on your daily learning journey!")
                }
            )

            Surface(
                shape = RoundedCornerShape(LittleGeniusRadii.card),
                color = colors.highlightContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.5.dp, colors.highlight),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(if (windowInfo.isWearOs) 12.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(Icons.Rounded.Explore, contentDescription = null, tint = colors.primary, modifier = Modifier.size(30.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Today's Flexible Adventure", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                        Text(
                            text = "$completedCount of ${steps.size} gentle steps explored today",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            }

            if (windowInfo.useTwoPane) {
                steps.chunked(2).forEach { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { step ->
                            JourneyStepCard(
                                step = step,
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
                steps.forEach { step ->
                    JourneyStepCard(step = step, modifier = Modifier.fillMaxWidth())
                }
            }
            Spacer(Modifier.height(12.dp))
        }
    }
}
