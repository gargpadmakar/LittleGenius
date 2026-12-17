package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.audio.AudioEngine
import com.example.domain.model.GardenRewardStatus
import com.example.domain.model.MascotMood
import com.example.ui.components.*
import com.example.ui.theme.*

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AchievementGardenScreen(
    starsCount: Int,
    rewards: List<GardenRewardStatus>,
    voiceEnabled: Boolean,
    audioEngine: AudioEngine,
    onToggleVoice: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    val unlockedCount = rewards.count { it.isUnlocked }
    var celebrate by remember { mutableStateOf(false) }
    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp
    val slotSize = when {
        windowInfo.isWearOs -> 60.dp
        windowInfo.isCompactHeight -> 72.dp
        else -> 82.dp
    }

    DisposableEffect(Unit) {
        onDispose { audioEngine.stopSpeaking() }
    }

    @Composable
    fun GardenRewardCard(status: GardenRewardStatus, modifier: Modifier = Modifier) {
        val accent = colors.flashcardAccent(status.spec.color)
        Surface(
            onClick = {
                audioEngine.playTap()
                audioEngine.speakEnglish(
                    if (status.isUnlocked) "${status.spec.title}! ${status.spec.description}"
                    else status.spec.unlockHint
                )
            },
            shape = RoundedCornerShape(LittleGeniusRadii.card),
            color = if (status.isUnlocked) colors.surface else colors.surfaceVariant.copy(alpha = 0.45f),
            border = BorderStroke(1.5.dp, if (status.isUnlocked) accent.copy(alpha = 0.55f) else colors.outline),
            modifier = modifier
                .platformFocusRing(if (status.isUnlocked) accent else colors.outline)
                .testTag("garden_card_${status.spec.id}")
        ) {
            if (windowInfo.isWearOs) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CartoonIllustration(
                            illustrationKey = status.spec.illustrationKey,
                            accentColor = accent,
                            animateSubject = false,
                            modifier = Modifier
                                .size(38.dp)
                                .alpha(if (status.isUnlocked) 1f else 0.45f)
                        )
                        Surface(shape = RoundedCornerShape(50), color = colors.highlightContainer) {
                            Text(
                                text = status.spec.kind.label,
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textPrimary,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                            )
                        }
                        Icon(
                            imageVector = if (status.isUnlocked) Icons.Rounded.Star else Icons.Rounded.LockOpen,
                            contentDescription = if (status.isUnlocked) "Unlocked" else "How to unlock",
                            tint = if (status.isUnlocked) colors.highlight else colors.textSecondary
                        )
                    }
                    Text(
                        text = status.spec.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = if (status.isUnlocked) status.spec.description else "To bloom: ${status.spec.unlockHint}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            } else {
                Row(
                    modifier = Modifier.padding(if (windowInfo.isSmallPhone) 12.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CartoonIllustration(
                        illustrationKey = status.spec.illustrationKey,
                        accentColor = accent,
                        animateSubject = false,
                        modifier = Modifier
                            .size(if (windowInfo.isSmallPhone) 46.dp else 54.dp)
                            .alpha(if (status.isUnlocked) 1f else 0.45f)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(3.dp)) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = status.spec.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(shape = RoundedCornerShape(50), color = colors.highlightContainer) {
                                Text(
                                    text = status.spec.kind.label,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                )
                            }
                        }
                        Text(
                            text = if (status.isUnlocked) status.spec.description else "To bloom: ${status.spec.unlockHint}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    Icon(
                        imageVector = if (status.isUnlocked) Icons.Rounded.Star else Icons.Rounded.LockOpen,
                        contentDescription = if (status.isUnlocked) "Unlocked" else "How to unlock",
                        tint = if (status.isUnlocked) colors.highlight else colors.textSecondary
                    )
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
                title = "Achievement Garden",
                starsCount = starsCount,
                voiceEnabled = voiceEnabled,
                onBackClick = onBack,
                onToggleVoice = onToggleVoice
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
                verticalArrangement = Arrangement.spacedBy(14.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MascotSpeechBanner(
                    message = if (unlockedCount == 0) {
                        "Your garden grows a new flower or badge whenever you explore & play!"
                    } else {
                        "Look! Your happy garden has $unlockedCount blooming rewards!"
                    },
                    mood = if (unlockedCount > 0) MascotMood.CELEBRATING else MascotMood.HAPPY_JUMP,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish("Your achievement garden has $unlockedCount unlocked rewards!")
                    }
                )

                // Illustrated Meadow Stage
                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                    color = colors.secondaryContainer.copy(alpha = 0.65f),
                    border = BorderStroke(2.dp, colors.secondary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("garden_meadow_stage")
                ) {
                    Column(
                        modifier = Modifier.padding(if (windowInfo.isWearOs) 12.dp else 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(4.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(Icons.Rounded.Spa, contentDescription = null, tint = colors.secondary)
                            Text(
                                text = "My Achievement Garden ($unlockedCount / ${rewards.size})",
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isWearOs) 8.dp else 12.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isWearOs) 8.dp else 12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            rewards.forEach { status ->
                                val itemColor = colors.flashcardAccent(status.spec.color)
                                Surface(
                                    onClick = {
                                        audioEngine.playTap()
                                        if (status.isUnlocked) {
                                            celebrate = true
                                            audioEngine.playStar()
                                            audioEngine.speakEnglish("${status.spec.title}! ${status.spec.description}")
                                        } else {
                                            audioEngine.speakEnglish("${status.spec.title}. ${status.spec.unlockHint}")
                                        }
                                    },
                                    shape = CircleShape,
                                    color = if (status.isUnlocked) colors.surface else colors.surfaceVariant.copy(alpha = 0.55f),
                                    border = BorderStroke(
                                        2.dp,
                                        if (status.isUnlocked) itemColor else colors.outline.copy(alpha = 0.5f)
                                    ),
                                    modifier = Modifier
                                        .size(slotSize)
                                        .alpha(if (status.isUnlocked) 1f else 0.45f)
                                        .platformFocusRing(itemColor, CircleShape)
                                        .testTag("garden_slot_${status.spec.id}")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(if (windowInfo.isWearOs) 8.dp else 10.dp)) {
                                        CartoonIllustration(
                                            illustrationKey = status.spec.illustrationKey,
                                            accentColor = itemColor,
                                            animateSubject = status.isUnlocked,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Reward Details List (2 columns on wide screens)
                if (windowInfo.useTwoPane) {
                    rewards.chunked(2).forEach { pair ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(IntrinsicSize.Max),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            pair.forEach { status ->
                                GardenRewardCard(
                                    status = status,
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
                    rewards.forEach { status ->
                        GardenRewardCard(status = status, modifier = Modifier.fillMaxWidth())
                    }
                }

                Text(
                    text = "Every tiny step helps your garden grow with joy!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(bottom = 16.dp)
                )
            }
        }

        ConfettiAndStarsBurst(active = celebrate, modifier = Modifier.fillMaxSize())
    }
}
