package com.example.ui.components

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import com.example.audio.AudioEngine
import com.example.audio.VoiceListenState
import com.example.audio.VoiceRecognitionHelper
import com.example.data.local.ItemProgressEntity
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningStage
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import java.util.Locale

data class ReusableOptionItem(
    val id: String,
    val title: String,
    val subtitle: String = "",
    val illustrationKey: String? = null,
    val badgeText: String = "",
    val accentColor: Color,
    val cardColor: Color,
    val isHindiSubtitle: Boolean = false
)

data class ReusableQuizPrompt(
    val targetItemId: String,
    val promptTitle: String,
    val promptSubtitle: String = "",
    val spokenPrompt: String,
    val promptIllustrationKey: String? = null,
    val promptBadge: String = "",
    val vehicleSfxKey: String? = null,
    val showIllustrationOnPrompt: Boolean = true,
    val correctOptionId: String,
    val options: List<ReusableOptionItem>,
    val gentleHintText: String,
    val isHindiPrompt: Boolean = false
)

data class ReusableMatchPair(
    val id: String,
    val promptLabel: String,
    val illustrationKey: String?,
    val spokenLabel: String,
    val accentColor: Color,
    val cardColor: Color
)

data class ReusableSortItem(
    val id: String,
    val title: String,
    val hindiTitle: String,
    val illustrationKey: String,
    val correctBucketId: String,
    val spokenText: String,
    val accentColor: Color,
    val cardColor: Color
)

data class ReusableSortBucket(
    val id: String,
    val label: String,
    val hindiLabel: String = "",
    val accentColor: Color,
    val containerColor: Color
)

data class ReusableRevisionItem(
    val id: String,
    val englishTitle: String,
    val hindiTitle: String,
    val detailHint: String,
    val illustrationKey: String,
    val badgeText: String = "",
    val spokenEnglish: String,
    val spokenHindi: String,
    val vehicleSfxKey: String? = null,
    val accentColor: Color,
    val cardColor: Color
)

@Composable
fun LearningStageBar(
    selectedStage: LearningStage,
    onSelectStage: (LearningStage) -> Unit,
    accentColor: Color,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val activeBg = colors.flashcardAccent(accentColor)
    val activeContent = colors.contrastContentOn(activeBg)

    LazyRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
        contentPadding = PaddingValues(horizontal = windowInfo.horizontalPadding, vertical = 4.dp),
        modifier = modifier
            .fillMaxWidth()
            .widthIn(max = windowInfo.maxReadableWidth)
    ) {
        itemsIndexed(LearningStage.entries) { _, stage ->
            val selected = stage == selectedStage
            Surface(
                onClick = { onSelectStage(stage) },
                shape = RoundedCornerShape(50),
                color = if (selected) activeBg else colors.surface,
                border = BorderStroke(1.5.dp, if (selected) activeBg else colors.outline),
                shadowElevation = if (selected) LittleGeniusElevation.card else 0.dp,
                modifier = Modifier
                    .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                    .platformFocusRing(activeBg, RoundedCornerShape(50))
                    .testTag("${testTagPrefix}_stage_${stage.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(
                        horizontal = if (windowInfo.isWearOs) 10.dp else if (windowInfo.isSmallPhone) 12.dp else 16.dp,
                        vertical = 8.dp
                    )
                ) {
                    Text(
                        text = stage.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = if (windowInfo.isWearOs || windowInfo.isSmallPhone) 13.sp else 15.sp
                        ),
                        color = if (selected) activeContent else colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }
    }
}

@Composable
fun ReusableListenCard(
    englishTitle: String,
    hindiTitle: String,
    subtitle: String,
    illustrationKey: String,
    spokenEnglish: String,
    spokenHindi: String,
    cardAccent: Color,
    cardFill: Color,
    audioEngine: AudioEngine,
    isSpeaking: Boolean,
    extraAudioLabel: String? = null,
    onExtraAudioClick: (() -> Unit)? = null,
    onNextItem: () -> Unit,
    onPreviousItem: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    var tapCount by remember { mutableIntStateOf(0) }
    val buttonContent = colors.contrastContentOn(cardAccent)

    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, cardAccent.copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.floating,
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_listen_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardFill)
                .padding(if (windowInfo.isSmallPhone) 14.dp else 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CartoonIllustration(
                illustrationKey = illustrationKey,
                accentColor = cardAccent,
                tapPulseTrigger = tapCount,
                modifier = Modifier.size(if (windowInfo.isSmallPhone) 118.dp else 148.dp)
            )

            val englishTitleSize = if (windowInfo.isSmallPhone) 24.sp else 30.sp
            Text(
                text = englishTitle,
                style = MaterialTheme.typography.headlineLarge.copy(
                    fontSize = englishTitleSize,
                    lineHeight = englishTitleSize * 1.22f
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            if (hindiTitle.isNotBlank()) {
                val hindiTitleSize = if (windowInfo.isSmallPhone) 19.sp else 23.sp
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surface.copy(alpha = 0.94f),
                    border = BorderStroke(1.25.dp, cardAccent.copy(alpha = 0.42f))
                ) {
                    Text(
                        text = "हिन्दी: $hindiTitle",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = DevanagariFontFamily,
                            fontSize = hindiTitleSize,
                            lineHeight = hindiTitleSize * 1.44f
                        ),
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                    )
                }
            }

            if (subtitle.isNotBlank()) {
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
            }

            val fontScale = LocalDensity.current.fontScale
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackAudioButtons = windowInfo.isUltraCompact || maxWidth < 330.dp || fontScale > 1.2f
                val btnTextSize = if (windowInfo.isSmallPhone || maxWidth < 360.dp) 14.sp else 16.sp
                val englishBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                    Surface(
                        onClick = {
                            tapCount++
                            audioEngine.playTap()
                            audioEngine.speakEnglish(spokenEnglish)
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.button),
                        color = cardAccent,
                        modifier = btnModifier
                            .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(52.dp))
                            .testTag("${testTagPrefix}_listen_english")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            if (isSpeaking) {
                                SoundWaveIndicator(isPlaying = true, color = buttonContent)
                            } else {
                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear English", tint = buttonContent)
                            }
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "English Audio",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = btnTextSize,
                                    lineHeight = btnTextSize * 1.25f
                                ),
                                color = buttonContent,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
                val hindiBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                    Surface(
                        onClick = {
                            tapCount++
                            audioEngine.playTap()
                            audioEngine.speakHindiAlwaysIfVoiceOn(spokenHindi)
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.button),
                        color = colors.surface,
                        border = BorderStroke(1.5.dp, colors.secondary),
                        modifier = btnModifier
                            .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(52.dp))
                            .testTag("${testTagPrefix}_listen_hindi")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear Hindi", tint = colors.secondary)
                            Spacer(Modifier.width(5.dp))
                            Text(
                                text = "हिन्दी सुनें",
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = btnTextSize,
                                    lineHeight = btnTextSize * 1.35f
                                ),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                                maxLines = 1,
                                softWrap = false,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                if (stackAudioButtons) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        englishBtn(Modifier.fillMaxWidth())
                        if (spokenHindi.isNotBlank()) {
                            hindiBtn(Modifier.fillMaxWidth())
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        englishBtn(Modifier.weight(1f))
                        if (spokenHindi.isNotBlank()) {
                            hindiBtn(Modifier.weight(1f))
                        }
                    }
                }
            }

            if (extraAudioLabel != null && onExtraAudioClick != null) {
                BouncyPillButton(
                    text = extraAudioLabel,
                    icon = Icons.Rounded.MusicNote,
                    containerColor = colors.highlightContainer,
                    contentColor = colors.textPrimary,
                    onClick = {
                        tapCount++
                        onExtraAudioClick()
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "${testTagPrefix}_listen_extra"
                )
            }

            if (windowInfo.isUltraCompact) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            audioEngine.playNext()
                            onPreviousItem()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Prev Sound", textAlign = TextAlign.Center)
                    }
                    FilledTonalButton(
                        onClick = {
                            audioEngine.playNext()
                            onNextItem()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Next Sound", textAlign = TextAlign.Center)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            audioEngine.playNext()
                            onPreviousItem()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Prev Sound", textAlign = TextAlign.Center)
                    }
                    FilledTonalButton(
                        onClick = {
                            audioEngine.playNext()
                            onNextItem()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Next Sound", textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

@Composable
fun ReusableQuizBoard(
    category: LearningCategory,
    prompts: List<ReusableQuizPrompt>,
    audioEngine: AudioEngine,
    isSpeaking: Boolean,
    onQuizAttempt: (itemId: String, category: LearningCategory, isCorrect: Boolean) -> Unit,
    onActivityCompleted: (LearningCategory) -> Unit,
    onRefreshSet: () -> Unit,
    onCelebrateChange: (Boolean) -> Unit,
    onMascotFeedback: (String, Boolean) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()

    var currentIndex by remember(prompts) { mutableIntStateOf(0) }
    var hintedIds by remember(prompts) { mutableStateOf(emptySet<String>()) }
    var solvedCurrent by remember(prompts) { mutableStateOf(false) }
    var roundComplete by remember(prompts) { mutableStateOf(false) }

    val currentPrompt = prompts.getOrNull(currentIndex)

    LaunchedEffect(prompts, currentIndex) {
        if (!roundComplete && currentPrompt != null) {
            onMascotFeedback(currentPrompt.promptTitle, false)
            if (currentPrompt.vehicleSfxKey != null) {
                audioEngine.playVehicleSound(currentPrompt.vehicleSfxKey)
                delay(650L)
            }
            if (currentPrompt.isHindiPrompt) {
                audioEngine.speakHindiAlwaysIfVoiceOn(currentPrompt.spokenPrompt)
            } else {
                audioEngine.speakAuto(currentPrompt.spokenPrompt)
            }
        }
    }

    if (roundComplete) {
        Surface(
            shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
            color = colors.highlightContainer.copy(alpha = 0.65f),
            border = BorderStroke(2.dp, colors.highlight),
            modifier = modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_quiz_complete")
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    repeat(3) {
                        Icon(Icons.Rounded.Star, contentDescription = null, tint = colors.highlight, modifier = Modifier.size(34.dp))
                    }
                }
                Text(
                    text = "Awesome Job, Little Star!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = "You practiced all ${prompts.size} questions with Bobo!",
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                BouncyPillButton(
                    text = "Play Again",
                    icon = Icons.Rounded.Refresh,
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    onClick = {
                        audioEngine.playTap()
                        onCelebrateChange(false)
                        onRefreshSet()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    if (currentPrompt == null) return

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Soft dot progress
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            prompts.forEachIndexed { idx, _ ->
                val done = idx < currentIndex || (idx == currentIndex && solvedCurrent)
                Surface(
                    shape = CircleShape,
                    color = when {
                        done -> colors.highlight
                        idx == currentIndex -> colors.primary
                        else -> colors.outline
                    },
                    modifier = Modifier.size(if (idx == currentIndex) 14.dp else 10.dp)
                ) {}
            }
        }

        val quizPromptCard: @Composable (Modifier) -> Unit = { promptModifier ->
            Surface(
                onClick = {
                    audioEngine.playTap()
                    if (currentPrompt.vehicleSfxKey != null) {
                        audioEngine.playVehicleSound(currentPrompt.vehicleSfxKey)
                    } else if (currentPrompt.isHindiPrompt) {
                        audioEngine.speakHindiAlwaysIfVoiceOn(currentPrompt.spokenPrompt)
                    } else {
                        audioEngine.speakAuto(currentPrompt.spokenPrompt)
                    }
                },
                shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                color = colors.surface,
                border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.42f)),
                shadowElevation = LittleGeniusElevation.card,
                modifier = promptModifier
                    .platformFocusRing(colors.primary)
                    .testTag("${testTagPrefix}_quiz_prompt")
            ) {
                Column(
                    modifier = Modifier.padding(if (windowInfo.isWearOs) 12.dp else 16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (currentPrompt.promptBadge.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(50),
                            color = colors.primaryContainer
                        ) {
                            val badgeSize = if (windowInfo.isWearOs) 30.sp else if (windowInfo.isSmallPhone) 38.sp else 46.sp
                            Text(
                                text = currentPrompt.promptBadge,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = fontFamilyFor(currentPrompt.promptBadge, FredokaFontFamily),
                                    fontSize = badgeSize,
                                    lineHeight = badgeSize * (if (currentPrompt.promptBadge.containsDevanagari()) 1.38f else 1.18f)
                                ),
                                color = colors.onPrimaryContainer,
                                modifier = Modifier.padding(horizontal = if (windowInfo.isWearOs) 16.dp else 24.dp, vertical = 6.dp)
                            )
                        }
                    }
                    if (currentPrompt.showIllustrationOnPrompt && currentPrompt.promptIllustrationKey != null) {
                        CartoonIllustration(
                            illustrationKey = currentPrompt.promptIllustrationKey,
                            accentColor = colors.primary,
                            modifier = Modifier.size(if (windowInfo.isWearOs) 76.dp else if (windowInfo.isSmallPhone) 98.dp else 120.dp)
                        )
                    }
                    val pTitleSize = if (windowInfo.isWearOs) 17.sp else if (windowInfo.isSmallPhone) 20.sp else 24.sp
                    val pTitleDeva = currentPrompt.promptTitle.containsDevanagari()
                    Text(
                        text = currentPrompt.promptTitle,
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontFamily = if (pTitleDeva) DevanagariFontFamily else FredokaFontFamily,
                            fontSize = pTitleSize,
                            lineHeight = pTitleSize * (if (pTitleDeva) 1.40f else 1.24f)
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    if (currentPrompt.promptSubtitle.isNotBlank()) {
                        val pSubDeva = currentPrompt.promptSubtitle.containsDevanagari()
                        val pSubStyle = if (windowInfo.isWearOs) MaterialTheme.typography.bodyMedium else MaterialTheme.typography.bodyLarge
                        Text(
                            text = currentPrompt.promptSubtitle,
                            style = pSubStyle.copy(
                                fontFamily = if (pSubDeva) DevanagariFontFamily else pSubStyle.fontFamily,
                                lineHeight = pSubStyle.fontSize * (if (pSubDeva) 1.44f else 1.30f)
                            ),
                            color = if (pSubDeva) colors.textPrimary.copy(alpha = 0.88f) else colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.primaryContainer.copy(alpha = 0.72f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSpeaking) {
                                SoundWaveIndicator(isPlaying = true, color = colors.primary)
                            } else {
                                Icon(
                                    imageVector = if (currentPrompt.vehicleSfxKey != null) Icons.Rounded.MusicNote else Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Hear prompt",
                                    tint = colors.primary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Text(
                                text = if (currentPrompt.vehicleSfxKey != null) "Hear Vehicle Sound" else "Hear Question",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        val quizOptionsList: @Composable (Modifier) -> Unit = { listModifier ->
            Column(
                modifier = listModifier,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                currentPrompt.options.forEach { opt ->
                    val isCorrect = solvedCurrent && opt.id == currentPrompt.correctOptionId
                    val isHinted = opt.id in hintedIds
                    val optAccent = colors.flashcardAccent(opt.accentColor)
                    val optFill = colors.flashcardTint(opt.cardColor, opt.accentColor)

                    Surface(
                        onClick = {
                            if (!solvedCurrent) {
                                if (opt.id == currentPrompt.correctOptionId) {
                                    solvedCurrent = true
                                    onCelebrateChange(true)
                                    onQuizAttempt(currentPrompt.targetItemId, category, true)
                                    audioEngine.playStar()
                                    val praise = if (currentPrompt.isHindiPrompt) {
                                        val label = if (opt.subtitle.containsDevanagari()) opt.subtitle else opt.title
                                        "शाबाश! $label!"
                                    } else {
                                        "Yay! ${opt.title}!"
                                    }
                                    onMascotFeedback(praise, true)
                                    audioEngine.speakAuto(praise)
                                    scope.launch {
                                        delay(1450L)
                                        onCelebrateChange(false)
                                        solvedCurrent = false
                                        hintedIds = emptySet()
                                        if (currentIndex + 1 >= prompts.size) {
                                            roundComplete = true
                                            audioEngine.playCelebrate()
                                            onActivityCompleted(category)
                                        } else {
                                            currentIndex++
                                        }
                                    }
                                } else {
                                    audioEngine.playGentleHint()
                                    hintedIds = hintedIds + opt.id
                                    onQuizAttempt(currentPrompt.targetItemId, category, false)
                                    onMascotFeedback(currentPrompt.gentleHintText, false)
                                    audioEngine.speakAuto(currentPrompt.gentleHintText)
                                }
                            }
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.button),
                        color = when {
                            isCorrect -> colors.successContainer
                            isHinted -> colors.surfaceVariant
                            else -> optFill
                        },
                        border = BorderStroke(
                            2.dp,
                            if (isCorrect) colors.success else optAccent.copy(alpha = 0.55f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = if (windowInfo.isWearOs) 58.dp else if (windowInfo.isSmallPhone) 68.dp else 78.dp)
                            .alpha(if (isHinted) 0.62f else 1f)
                            .platformFocusRing(if (isCorrect) colors.success else optAccent, RoundedCornerShape(LittleGeniusRadii.button))
                            .testTag("${testTagPrefix}_opt_${opt.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(
                                    horizontal = if (windowInfo.isWearOs) 10.dp else 14.dp,
                                    vertical = if (windowInfo.isWearOs) 8.dp else 10.dp
                                ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isWearOs) 8.dp else 12.dp)
                        ) {
                            if (opt.illustrationKey != null) {
                                CartoonIllustration(
                                    illustrationKey = opt.illustrationKey,
                                    accentColor = optAccent,
                                    animateSubject = false,
                                    modifier = Modifier.size(if (windowInfo.isWearOs) 38.dp else if (windowInfo.isSmallPhone) 46.dp else 54.dp)
                                )
                            } else if (opt.badgeText.isNotBlank()) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.surface,
                                    modifier = Modifier.size(if (windowInfo.isWearOs) 38.dp else 48.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(
                                            text = opt.badgeText,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontFamily = fontFamilyFor(opt.badgeText, FredokaFontFamily)
                                            ),
                                            color = optAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                            Column(modifier = Modifier.weight(1f)) {
                                val optTitleSize = if (windowInfo.isWearOs) 16.sp else if (windowInfo.isSmallPhone) 18.sp else 21.sp
                                val optTitleDeva = opt.title.containsDevanagari()
                                Text(
                                    text = opt.title,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = if (optTitleDeva) DevanagariFontFamily else FredokaFontFamily,
                                        fontSize = optTitleSize,
                                        lineHeight = optTitleSize * (if (optTitleDeva) 1.38f else 1.24f)
                                    ),
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (opt.subtitle.isNotBlank()) {
                                    val optSubDeva = opt.isHindiSubtitle || opt.subtitle.containsDevanagari()
                                    val optSubSize = if (windowInfo.isWearOs) 13.sp else 16.sp
                                    Text(
                                        text = opt.subtitle,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = if (optSubDeva) DevanagariFontFamily else NunitoFontFamily,
                                            fontSize = optSubSize,
                                            lineHeight = optSubSize * (if (optSubDeva) 1.44f else 1.30f)
                                        ),
                                        color = if (optSubDeva) colors.textPrimary.copy(alpha = 0.88f) else colors.textSecondary
                                    )
                                }
                            }
                            if (isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = colors.success,
                                    modifier = Modifier.size(if (windowInfo.isWearOs) 24.dp else 30.dp)
                                )
                            }
                        }
                    }
                }
            }
        }

        if (windowInfo.useTwoPane) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(18.dp),
                verticalAlignment = Alignment.Top
            ) {
                quizPromptCard(Modifier.weight(0.95f))
                quizOptionsList(Modifier.weight(1.05f))
            }
        } else {
            quizPromptCard(Modifier.fillMaxWidth())
            quizOptionsList(Modifier.fillMaxWidth())
        }
    }
}

private data class MemoryTileModel(
    val uniqueKey: String,
    val pairId: String,
    val label: String,
    val illustrationKey: String?,
    val isPictureSide: Boolean,
    val accentColor: Color,
    val cardColor: Color
)

@Composable
fun ReusableMemoryMatchBoard(
    category: LearningCategory,
    pairs: List<ReusableMatchPair>,
    audioEngine: AudioEngine,
    onPairMatched: (String, LearningCategory) -> Unit,
    onBoardCompleted: (LearningCategory) -> Unit,
    onRefreshBoard: () -> Unit,
    onCelebrateChange: (Boolean) -> Unit,
    onMascotFeedback: (String) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()

    val deck = remember(pairs) {
        pairs.take(3).flatMap { pair ->
            listOf(
                MemoryTileModel(
                    uniqueKey = "pic_${pair.id}",
                    pairId = pair.id,
                    label = pair.promptLabel,
                    illustrationKey = pair.illustrationKey,
                    isPictureSide = true,
                    accentColor = pair.accentColor,
                    cardColor = pair.cardColor
                ),
                MemoryTileModel(
                    uniqueKey = "lbl_${pair.id}",
                    pairId = pair.id,
                    label = pair.promptLabel,
                    illustrationKey = null,
                    isPictureSide = false,
                    accentColor = pair.accentColor,
                    cardColor = pair.cardColor
                )
            )
        }.shuffled()
    }

    var matchedIds by remember(pairs) { mutableStateOf(emptySet<String>()) }
    var selectedPicKey by remember(pairs) { mutableStateOf<String?>(null) }
    var selectedLblKey by remember(pairs) { mutableStateOf<String?>(null) }

    val picTiles = remember(deck) { deck.filter { it.isPictureSide } }
    val lblTiles = remember(deck) { deck.filter { !it.isPictureSide }.shuffled() }

    LaunchedEffect(selectedPicKey, selectedLblKey) {
        val pKey = selectedPicKey
        val lKey = selectedLblKey
        if (pKey != null && lKey != null) {
            val pTile = picTiles.firstOrNull { it.uniqueKey == pKey }
            val lTile = lblTiles.firstOrNull { it.uniqueKey == lKey }
            if (pTile != null && lTile != null) {
                if (pTile.pairId == lTile.pairId) {
                    val newMatched = matchedIds + pTile.pairId
                    matchedIds = newMatched
                    onPairMatched(pTile.pairId, category)
                    audioEngine.playStar()
                    audioEngine.speakEnglish("Great match! ${pTile.label}!")
                    onMascotFeedback("Woohoo! Matched ${pTile.label}!")
                    if (newMatched.size >= picTiles.size) {
                        onCelebrateChange(true)
                        audioEngine.playCelebrate()
                        onBoardCompleted(category)
                    }
                    selectedPicKey = null
                    selectedLblKey = null
                } else {
                    audioEngine.playGentleHint()
                    onMascotFeedback("Try another pair! You can do it!")
                    delay(500L)
                    selectedPicKey = null
                    selectedLblKey = null
                }
            }
        }
    }

    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.42f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_match_board")
    ) {
        Column(
            modifier = Modifier.padding(if (windowInfo.isWearOs) 10.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Tap a picture, then tap its matching name!",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            val minRowHeight = if (windowInfo.isWearOs) 72.dp else if (windowInfo.isSmallPhone) 96.dp else 108.dp
            val rowCount = maxOf(picTiles.size, lblTiles.size)
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                for (rowIdx in 0 until rowCount) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isWearOs) 8.dp else 12.dp)
                    ) {
                        val pTile = picTiles.getOrNull(rowIdx)
                        if (pTile != null) {
                            val matched = pTile.pairId in matchedIds
                            val selected = pTile.uniqueKey == selectedPicKey
                            val accent = colors.flashcardAccent(pTile.accentColor)
                            Surface(
                                onClick = {
                                    if (!matched) {
                                        audioEngine.playTap()
                                        selectedPicKey = pTile.uniqueKey
                                    }
                                },
                                shape = RoundedCornerShape(LittleGeniusRadii.card),
                                color = when {
                                    matched -> colors.successContainer
                                    selected -> colors.highlightContainer
                                    else -> colors.flashcardTint(pTile.cardColor, pTile.accentColor)
                                },
                                border = BorderStroke(
                                    2.dp,
                                    when {
                                        matched -> colors.success
                                        selected -> colors.highlight
                                        else -> accent.copy(alpha = 0.5f)
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = minRowHeight)
                                    .platformFocusRing(accent)
                                    .testTag("${testTagPrefix}_match_pic_${pTile.pairId}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(if (windowInfo.isWearOs) 6.dp else 8.dp)
                                ) {
                                    if (pTile.illustrationKey != null) {
                                        CartoonIllustration(
                                            illustrationKey = pTile.illustrationKey,
                                            accentColor = accent,
                                            animateSubject = false,
                                            modifier = Modifier.size(if (windowInfo.isWearOs) 42.dp else if (windowInfo.isSmallPhone) 54.dp else 64.dp)
                                        )
                                    }
                                }
                            }
                        }

                        val lTile = lblTiles.getOrNull(rowIdx)
                        if (lTile != null) {
                            val matched = lTile.pairId in matchedIds
                            val selected = lTile.uniqueKey == selectedLblKey
                            val lines = lTile.label.split("\n").filter { it.isNotBlank() }
                            val engSize = when {
                                windowInfo.isUltraCompact -> 12.sp
                                windowInfo.isSmallPhone -> 15.sp
                                else -> 17.sp
                            }
                            val hiSize = when {
                                windowInfo.isUltraCompact -> 11.sp
                                windowInfo.isSmallPhone -> 14.sp
                                else -> 16.sp
                            }
                            Surface(
                                onClick = {
                                    if (!matched) {
                                        audioEngine.playTap()
                                        audioEngine.speakEnglish(lTile.label.replace("\n", " "))
                                        selectedLblKey = lTile.uniqueKey
                                    }
                                },
                                shape = RoundedCornerShape(LittleGeniusRadii.card),
                                color = when {
                                    matched -> colors.successContainer
                                    selected -> colors.highlightContainer
                                    else -> colors.surfaceElevated
                                },
                                border = BorderStroke(
                                    2.dp,
                                    when {
                                        matched -> colors.success
                                        selected -> colors.highlight
                                        else -> colors.outline
                                    }
                                ),
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                                    .heightIn(min = minRowHeight)
                                    .platformFocusRing(colors.primary)
                                    .testTag("${testTagPrefix}_match_lbl_${lTile.pairId}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = if (windowInfo.isWearOs) 6.dp else 10.dp, vertical = 8.dp)
                                ) {
                                    Column(
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(4.dp)
                                    ) {
                                        Text(
                                            text = lines.firstOrNull().orEmpty(),
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontSize = engSize,
                                                lineHeight = engSize * 1.25f
                                            ),
                                            color = colors.textPrimary,
                                            fontWeight = FontWeight.Bold,
                                            textAlign = TextAlign.Center
                                        )
                                        if (lines.size > 1) {
                                            Text(
                                                text = lines[1],
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = DevanagariFontFamily,
                                                    fontSize = hiSize,
                                                    lineHeight = hiSize * 1.42f
                                                ),
                                                color = colors.primary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = {
                    audioEngine.playTap()
                    onCelebrateChange(false)
                    onRefreshBoard()
                },
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text(if (matchedIds.size >= picTiles.size) "Play New Pairs" else "Shuffle Pairs")
            }
        }
    }
}

@Composable
fun ReusableCategorySortingBoard(
    category: LearningCategory,
    items: List<ReusableSortItem>,
    buckets: List<ReusableSortBucket>,
    audioEngine: AudioEngine,
    onSortedCorrect: (String, LearningCategory) -> Unit,
    onCompleted: (LearningCategory) -> Unit,
    onRefreshSet: () -> Unit,
    onCelebrateChange: (Boolean) -> Unit,
    onMascotFeedback: (String) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()

    var index by remember(items) { mutableIntStateOf(0) }
    var solved by remember(items) { mutableStateOf(false) }
    var finished by remember(items) { mutableStateOf(false) }

    val currentItem = items.getOrNull(index)

    if (finished || currentItem == null) {
        Surface(
            shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
            color = colors.highlightContainer.copy(alpha = 0.7f),
            border = BorderStroke(2.dp, colors.highlight),
            modifier = modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(22.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "Super Sorting Star!",
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                BouncyPillButton(
                    text = "Sort More",
                    icon = Icons.Rounded.Refresh,
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary,
                    onClick = {
                        audioEngine.playTap()
                        onCelebrateChange(false)
                        onRefreshSet()
                    },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
        return
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
            color = colors.flashcardTint(currentItem.cardColor, currentItem.accentColor),
            border = BorderStroke(2.dp, colors.flashcardAccent(currentItem.accentColor).copy(alpha = 0.55f)),
            modifier = Modifier.fillMaxWidth()
        ) {
            Column(
                modifier = Modifier.padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "Where does ${currentItem.title} belong?",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                CartoonIllustration(
                    illustrationKey = currentItem.illustrationKey,
                    accentColor = colors.flashcardAccent(currentItem.accentColor),
                    modifier = Modifier.size(if (windowInfo.isSmallPhone) 98.dp else 118.dp)
                )
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.surface.copy(alpha = 0.92f)
                ) {
                    Text(
                        text = "${currentItem.title} · ${currentItem.hindiTitle}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = DevanagariFontFamily,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }
        }

        val bucketCols = if (windowInfo.useTwoPane) buckets.size.coerceIn(2, 4) else 2
        buckets.chunked(bucketCols).forEach { rowBuckets ->
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(IntrinsicSize.Max),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                rowBuckets.forEach { bucket ->
                    val bAccent = colors.flashcardAccent(bucket.accentColor)
                    val isWinner = solved && bucket.id == currentItem.correctBucketId
                    Surface(
                        onClick = {
                            if (!solved) {
                                if (bucket.id == currentItem.correctBucketId) {
                                    solved = true
                                    onCelebrateChange(true)
                                    onSortedCorrect(currentItem.id, category)
                                    audioEngine.playStar()
                                    val msg = "Yes! ${currentItem.title} goes in ${bucket.label}!"
                                    onMascotFeedback(msg)
                                    audioEngine.speakEnglish(msg)
                                    scope.launch {
                                        delay(1400L)
                                        onCelebrateChange(false)
                                        solved = false
                                        if (index + 1 >= items.size) {
                                            finished = true
                                            audioEngine.playCelebrate()
                                            onCompleted(category)
                                        } else {
                                            index++
                                        }
                                    }
                                } else {
                                    audioEngine.playGentleHint()
                                    val hint = "Try another group for ${currentItem.title}!"
                                    onMascotFeedback(hint)
                                    audioEngine.speakEnglish(hint)
                                }
                            }
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.button),
                        color = if (isWinner) colors.successContainer else colors.flashcardTint(bucket.containerColor, bucket.accentColor),
                        border = BorderStroke(2.dp, if (isWinner) colors.success else bAccent.copy(alpha = 0.55f)),
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .heightIn(min = 68.dp)
                            .testTag("${testTagPrefix}_sort_${bucket.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(12.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Center
                        ) {
                            Text(
                                text = bucket.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                            if (bucket.hindiLabel.isNotBlank()) {
                                Text(
                                    text = bucket.hindiLabel,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = DevanagariFontFamily,
                                        lineHeight = 21.sp
                                    ),
                                    color = colors.textPrimary.copy(alpha = 0.88f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReusableRevisionDeck(
    category: LearningCategory,
    allItems: List<ReusableRevisionItem>,
    progressMap: Map<String, ItemProgressEntity>,
    audioEngine: AudioEngine,
    onMarkRevised: (itemId: String, category: LearningCategory) -> Unit,
    onCelebrateChange: (Boolean) -> Unit,
    onMascotFeedback: (String) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()

    val orderedDeck = remember(allItems, progressMap) {
        val seenFirst = allItems.filter { (progressMap[it.id]?.introducedCount ?: 0) > 0 }
        val unseen = allItems.filter { (progressMap[it.id]?.introducedCount ?: 0) == 0 }
        (seenFirst + unseen).ifEmpty { allItems }
    }

    var revIndex by remember { mutableIntStateOf(0) }
    val activeItem = orderedDeck[revIndex % orderedDeck.size]
    val accent = colors.flashcardAccent(activeItem.accentColor)
    val fill = colors.flashcardTint(activeItem.cardColor, activeItem.accentColor)
    val revisedTimes = progressMap[activeItem.id]?.revisedCount ?: 0

    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_revise_card")
    ) {
        AnimatedContent(targetState = activeItem, label = "revise_deck_anim") { item ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(fill)
                    .padding(if (windowInfo.isSmallPhone) 14.dp else 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(shape = RoundedCornerShape(50), color = colors.surface.copy(alpha = 0.9f)) {
                        Text(
                            text = "Revision ${(revIndex % orderedDeck.size) + 1} / ${orderedDeck.size}",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textSecondary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                    Surface(shape = RoundedCornerShape(50), color = colors.highlightContainer) {
                        Text(
                            text = if (revisedTimes > 0) "Revised ${revisedTimes}x" else "Let's Review!",
                            style = MaterialTheme.typography.labelLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                }

                CartoonIllustration(
                    illustrationKey = item.illustrationKey,
                    accentColor = accent,
                    modifier = Modifier.size(if (windowInfo.isSmallPhone) 114.dp else 140.dp)
                )

                val revEngSize = if (windowInfo.isSmallPhone) 24.sp else 28.sp
                Text(
                    text = item.englishTitle,
                    style = MaterialTheme.typography.headlineLarge.copy(
                        fontSize = revEngSize,
                        lineHeight = revEngSize * 1.22f
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                if (item.hindiTitle.isNotBlank()) {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = colors.surface.copy(alpha = 0.94f),
                        border = BorderStroke(1.25.dp, accent.copy(alpha = 0.40f))
                    ) {
                        Text(
                            text = "हिन्दी: ${item.hindiTitle}",
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontFamily = DevanagariFontFamily,
                                lineHeight = 31.sp
                            ),
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                        )
                    }
                }
                if (item.detailHint.isNotBlank()) {
                    Text(
                        text = item.detailHint,
                        style = MaterialTheme.typography.bodyLarge.copy(lineHeight = 22.sp),
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }

                val fontScale = LocalDensity.current.fontScale
                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                    val stackRevBtns = windowInfo.isUltraCompact || maxWidth < 310.dp || fontScale > 1.25f
                    val hearAgainBtn: @Composable (Modifier) -> Unit = { btnMod ->
                        OutlinedButton(
                            onClick = {
                                audioEngine.playTap()
                                if (item.vehicleSfxKey != null) {
                                    audioEngine.playVehicleSound(item.vehicleSfxKey)
                                } else {
                                    audioEngine.speakEnglish(item.spokenEnglish)
                                }
                            },
                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                            modifier = btnMod.heightIn(min = 52.dp)
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear Again")
                            Spacer(Modifier.width(5.dp))
                            Text("Hear Again", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                        }
                    }
                    val knowBtn: @Composable (Modifier) -> Unit = { btnMod ->
                        BouncyPillButton(
                            text = "I Know This!",
                            icon = Icons.Rounded.Star,
                            containerColor = accent,
                            contentColor = colors.contrastContentOn(accent),
                            onClick = {
                                onMarkRevised(item.id, category)
                                audioEngine.playStar()
                                onCelebrateChange(true)
                                onMascotFeedback("Awesome memory! ${item.englishTitle}!")
                                audioEngine.speakEnglish("Awesome! ${item.englishTitle}!")
                                scope.launch {
                                    delay(950L)
                                    onCelebrateChange(false)
                                    revIndex = (revIndex + 1) % orderedDeck.size
                                }
                            },
                            modifier = btnMod,
                            testTag = "${testTagPrefix}_revise_know_button"
                        )
                    }
                    if (stackRevBtns) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            hearAgainBtn(Modifier.fillMaxWidth())
                            knowBtn(Modifier.fillMaxWidth())
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            hearAgainBtn(Modifier.weight(1f))
                            knowBtn(Modifier.weight(1.15f))
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReusableNumberCountingBoard(
    category: LearningCategory,
    targetCount: Int,
    illustrationKey: String,
    title: String,
    accentColor: Color,
    audioEngine: AudioEngine,
    onSolved: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val windowInfo = rememberWindowAdaptiveInfo()
    var tappedIndices by remember(targetCount, illustrationKey) { mutableStateOf(emptySet<Int>()) }
    var answeredCorrect by remember(targetCount, illustrationKey) { mutableStateOf(false) }

    val options = remember(targetCount) {
        val set = linkedSetOf(targetCount)
        if (targetCount > 1) set += targetCount - 1 else set += targetCount + 2
        set += targetCount + 1
        set.shuffled()
    }

    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, colors.flashcardAccent(accentColor).copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_counting_board")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Tap each picture to count together! (${tappedIndices.size} / $targetCount)",
                style = MaterialTheme.typography.bodyMedium,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                repeat(targetCount) { index ->
                    val tapped = index in tappedIndices
                    Surface(
                        onClick = {
                            if (!tapped) {
                                val next = tappedIndices + index
                                tappedIndices = next
                                audioEngine.playTap()
                                audioEngine.speakEnglish("${next.size}")
                            } else {
                                audioEngine.playTap()
                            }
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.card),
                        color = if (tapped) colors.highlightContainer else colors.surfaceElevated,
                        border = BorderStroke(1.5.dp, if (tapped) colors.highlight else colors.outline),
                        modifier = Modifier.size(if (windowInfo.isSmallPhone) 58.dp else 68.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(6.dp)) {
                            CartoonIllustration(
                                illustrationKey = illustrationKey,
                                accentColor = colors.flashcardAccent(accentColor),
                                animateSubject = false,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                options.forEach { num ->
                    val isWinner = answeredCorrect && num == targetCount
                    Surface(
                        onClick = {
                            if (!answeredCorrect) {
                                if (num == targetCount) {
                                    answeredCorrect = true
                                    audioEngine.playStar()
                                    audioEngine.speakEnglish("Yay! $num!")
                                    onSolved()
                                } else {
                                    audioEngine.playGentleHint()
                                    audioEngine.speakEnglish("Let's count the pictures together!")
                                }
                            }
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.button),
                        color = if (isWinner) colors.successContainer else colors.primaryContainer,
                        border = BorderStroke(2.dp, if (isWinner) colors.success else colors.primary.copy(alpha = 0.45f)),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(54.dp))
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = num.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReusableWordPictureMatchBoard(
    category: LearningCategory,
    pairs: List<ReusableMatchPair>,
    audioEngine: AudioEngine,
    onPairMatched: (String, LearningCategory) -> Unit,
    onBoardCompleted: (LearningCategory) -> Unit,
    onRefreshBoard: () -> Unit,
    onCelebrateChange: (Boolean) -> Unit,
    onMascotFeedback: (String) -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    ReusableMemoryMatchBoard(
        category = category,
        pairs = pairs,
        audioEngine = audioEngine,
        onPairMatched = onPairMatched,
        onBoardCompleted = onBoardCompleted,
        onRefreshBoard = onRefreshBoard,
        onCelebrateChange = onCelebrateChange,
        onMascotFeedback = onMascotFeedback,
        testTagPrefix = testTagPrefix,
        modifier = modifier
    )
}

@Composable
fun ReusableVoiceActivityBoard(
    promptItemId: String,
    category: LearningCategory,
    promptTitle: String,
    spokenTargetPhrase: String,
    expectedVoiceWords: List<String>,
    illustrationKey: String,
    cardAccent: Color,
    voiceActivitiesEnabled: Boolean,
    audioEngine: AudioEngine,
    isSpeaking: Boolean,
    onSuccess: (itemId: String, category: LearningCategory) -> Unit,
    onNextItem: () -> Unit,
    testTagPrefix: String,
    modifier: Modifier = Modifier,
    hindiTitle: String = "",
    spokenHindi: String = "",
    expectedHindiWords: List<String> = emptyList(),
    practiceInHindi: Boolean = false
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val context = LocalContext.current
    val colors = AppTheme.colors
    val helper = remember(context) { VoiceRecognitionHelper(context) }
    val listenState by helper.state.collectAsState()
    var showParentMicDisclosure by remember { mutableStateOf(false) }

    val useHindiRecognition = practiceInHindi && expectedHindiWords.isNotEmpty()
    val activeExpectedWords = if (useHindiRecognition) expectedHindiWords else expectedVoiceWords
    val activeListenLocale = if (useHindiRecognition) Locale("hi", "IN") else Locale.US

    val hasPermission = remember {
        mutableStateOf(
            ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) ==
                PackageManager.PERMISSION_GRANTED
        )
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        hasPermission.value = granted
        if (granted) {
            helper.startListening(expectedWords = activeExpectedWords, locale = activeListenLocale)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            helper.stopListening()
        }
    }

    LaunchedEffect(listenState) {
        val current = listenState
        if (current is VoiceListenState.Result) {
            if (current.isMatch) {
                audioEngine.playStar()
                if (useHindiRecognition) {
                    audioEngine.speakHindiAlwaysIfVoiceOn("शाबाश! आपने ${activeExpectedWords.firstOrNull().orEmpty()} बिल्कुल सही बोला!")
                } else {
                    audioEngine.speakEnglish("Wonderful! You said ${activeExpectedWords.firstOrNull().orEmpty()}!")
                }
                onSuccess(promptItemId, category)
            } else {
                audioEngine.playGentleHint()
                if (useHindiRecognition) {
                    audioEngine.speakHindiAlwaysIfVoiceOn("अच्छी कोशिश! आइए साथ में ${activeExpectedWords.firstOrNull().orEmpty()} बोलें!")
                } else {
                    audioEngine.speakEnglish("Good try! Let's say ${activeExpectedWords.firstOrNull().orEmpty()} together!")
                }
            }
        }
    }

    if (showParentMicDisclosure) {
        AlertDialog(
            onDismissRequest = { showParentMicDisclosure = false },
            containerColor = colors.surface,
            title = { Text("Optional Voice Practice", color = colors.textPrimary) },
            text = {
                Text(
                    text = "Little Genius listens ONLY when the microphone button is tapped so your child can practice saying words aloud. No audio is ever recorded, saved, or uploaded. You can always play without a microphone using the tap buttons.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showParentMicDisclosure = false
                        permissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    }
                ) {
                    Text("Allow Mic")
                }
            },
            dismissButton = {
                TextButton(onClick = { showParentMicDisclosure = false }) {
                    Text("Use Tap Mode", color = colors.textSecondary)
                }
            }
        )
    }

    val accent = colors.flashcardAccent(cardAccent)
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier
            .fillMaxWidth()
            .testTag("${testTagPrefix}_voice_board")
    ) {
        Column(
            modifier = Modifier.padding(if (windowInfo.isWearOs) 12.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CartoonIllustration(
                illustrationKey = illustrationKey,
                accentColor = accent,
                modifier = Modifier.size(if (windowInfo.isWearOs) 78.dp else if (windowInfo.isCompactHeight) 92.dp else 120.dp)
            )
            Text(
                text = promptTitle,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = fontFamilyFor(promptTitle, FredokaFontFamily),
                    lineHeight = if (promptTitle.containsDevanagari()) 36.sp else 32.sp
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            if (hindiTitle.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = colors.secondaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, colors.secondary.copy(alpha = 0.35f))
                ) {
                    Text(
                        text = "हिन्दी: $hindiTitle",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = DevanagariFontFamily,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                    )
                }
            }

            BouncyPillButton(
                text = if (isSpeaking) "Listening..." else "Hear English Word",
                icon = Icons.AutoMirrored.Rounded.VolumeUp,
                containerColor = colors.primaryContainer,
                contentColor = colors.onPrimaryContainer,
                onClick = {
                    audioEngine.playTap()
                    audioEngine.speakEnglish(spokenTargetPhrase)
                },
                modifier = Modifier.fillMaxWidth(),
                testTag = "${testTagPrefix}_hear_word"
            )

            if (spokenHindi.isNotBlank()) {
                BouncyPillButton(
                    text = "हिन्दी सुनें",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                    onClick = {
                        audioEngine.playTap()
                        audioEngine.speakHindiAlwaysIfVoiceOn(spokenHindi)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "${testTagPrefix}_hear_hindi"
                )
            }

            if (voiceActivitiesEnabled) {
                val isListening = listenState is VoiceListenState.Listening
                BouncyPillButton(
                    text = when {
                        isListening -> "Listening... Tap to Stop"
                        useHindiRecognition -> "माइक दबाएँ और बोलें!"
                        else -> "Tap Mic & Say It!"
                    },
                    icon = if (isListening) Icons.Rounded.Stop else Icons.Rounded.Mic,
                    containerColor = if (isListening) colors.highlight else accent,
                    contentColor = colors.contrastContentOn(if (isListening) colors.highlight else accent),
                    onClick = {
                        if (isListening) {
                            helper.stopListening()
                        } else if (hasPermission.value) {
                            helper.startListening(expectedWords = activeExpectedWords, locale = activeListenLocale)
                        } else {
                            showParentMicDisclosure = true
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    testTag = "${testTagPrefix}_mic_button"
                )
            }

            when (val st = listenState) {
                is VoiceListenState.Result -> {
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (st.isMatch) colors.successContainer else colors.highlightContainer,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = if (st.isMatch) {
                                "Yay! You said \"${st.spokenText}\"!"
                            } else {
                                "Nice try (\"${st.spokenText}\")! Tap Mic to try again or tap I Said It!"
                            },
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
                is VoiceListenState.Error -> {
                    Text(
                        text = st.friendlyMessage,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        textAlign = TextAlign.Center
                    )
                }
                else -> {}
            }

            if (windowInfo.isUltraCompact) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            helper.resetState()
                            audioEngine.playStar()
                            audioEngine.speakEnglish("Great practice!")
                            onSuccess(promptItemId, category)
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_touch_fallback")
                    ) {
                        Text("I Said It! ★", textAlign = TextAlign.Center)
                    }
                    FilledTonalButton(
                        onClick = {
                            helper.stopListening()
                            helper.resetState()
                            audioEngine.playNext()
                            onNextItem()
                        },
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Next →", textAlign = TextAlign.Center)
                    }
                }
            } else {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            helper.resetState()
                            audioEngine.playStar()
                            audioEngine.speakEnglish("Great practice!")
                            onSuccess(promptItemId, category)
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .testTag("${testTagPrefix}_touch_fallback")
                    ) {
                        Text("I Said It! ★", textAlign = TextAlign.Center)
                    }
                    FilledTonalButton(
                        onClick = {
                            helper.stopListening()
                            helper.resetState()
                            audioEngine.playNext()
                            onNextItem()
                        },
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                    ) {
                        Text("Next →", textAlign = TextAlign.Center)
                    }
                }
            }
        }
    }
}

