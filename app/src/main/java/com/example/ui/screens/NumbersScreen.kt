package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.NumberCard
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.ConfettiAndStarsBurst
import com.example.ui.components.FlashcardControlsBar
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.ToddlerTopBar
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun hindiNumberSpokenPhrase(card: NumberCard): String {
    val objectHindi = when (card.objectName) {
        "Apple" -> "सेब"
        "Star" -> if (card.value == 1) "तारा" else "तारे"
        "Ball" -> if (card.value == 1) "गेंद" else "गेंदें"
        "Butterfly" -> if (card.value == 1) "तितली" else "तितलियाँ"
        "Flower" -> "फूल"
        else -> ""
    }
    return if (objectHindi.isNotBlank()) {
        "${card.hindiWord}! ${card.hindiWord} $objectHindi!"
    } else {
        "${card.hindiWord}!"
    }
}

@Composable
fun NumbersScreen(
    initialIndex: Int = 0,
    starsCount: Int,
    voiceEnabled: Boolean,
    autoSpeakOnCard: Boolean,
    audioEngine: AudioEngine,
    onCardViewed: (String, LearningCategory, String, Int) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val numbers = CurriculumCatalog.numbers
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, numbers.lastIndex)) }
    val currentCard = numbers[currentIndex]
    var visibleObjectCount by remember { mutableIntStateOf(0) }
    var celebrateCount by remember { mutableStateOf(false) }
    var tappedObjectIndex by remember { mutableIntStateOf(0) }
    val rowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    LaunchedEffect(currentIndex) {
        onCardViewed(
            currentCard.id,
            LearningCategory.NUMBERS,
            "${currentCard.value} – ${currentCard.englishWord}",
            currentIndex
        )
        celebrateCount = false
        if (autoSpeakOnCard) {
            audioEngine.speakEnglish("${currentCard.value}! ${currentCard.value} ${currentCard.objectPlural}!")
        }
        visibleObjectCount = 0
        for (i in 1..currentCard.value) {
            delay(75L)
            visibleObjectCount = i
        }
        celebrateCount = true
        scope.launch { rowState.animateScrollToItem(currentIndex) }
    }

    val cardAccent = colors.flashcardAccent(currentCard.accentColor)
    val cardFill = colors.flashcardTint(currentCard.cardColor, currentCard.accentColor)

    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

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
            title = "Numbers 1–20",
            starsCount = starsCount,
            voiceEnabled = voiceEnabled,
            onBackClick = {
                audioEngine.playTap()
                audioEngine.stopSpeaking()
                onBack()
            },
            onToggleVoice = onToggleVoice,
            onStarsClick = onOpenStars
        )

        Box(modifier = if (scrollChrome) Modifier.fillMaxWidth() else Modifier.weight(1f)) {
            Column(
                modifier = (if (scrollChrome) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                }).padding(horizontal = windowInfo.horizontalPadding),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 8.dp else 12.dp)
            ) {
                MascotSpeechBanner(
                    message = "Let's count ${currentCard.value} ${currentCard.objectPlural}! Tap any toy to count!",
                    mood = if (celebrateCount) MascotMood.HAPPY_JUMP else MascotMood.IDLE,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish("${currentCard.englishWord}! ${currentCard.value} ${currentCard.objectPlural}!")
                    },
                    modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
                )

                val cardPadding = when {
                    windowInfo.isSmallPhone -> 14.dp
                    windowInfo.isCompactHeight -> 16.dp
                    windowInfo.useTwoPane -> 22.dp
                    else -> 20.dp
                }
                val numeralFontSize = when {
                    windowInfo.isSmallPhone -> 46.sp
                    windowInfo.isCompactHeight -> 48.sp
                    windowInfo.isTabletWidth -> 64.sp
                    else -> 58.sp
                }

                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                    color = colors.surface,
                    border = BorderStroke(2.dp, cardAccent.copy(alpha = 0.45f)),
                    shadowElevation = LittleGeniusElevation.floating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = windowInfo.maxReadableWidth)
                        .testTag("number_flashcard")
                ) {
                    if (windowInfo.useTwoPane) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardFill)
                                .padding(cardPadding),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(
                                modifier = Modifier.weight(0.95f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                NumberLanguageTile(
                                    numeralText = currentCard.value.toString(),
                                    wordText = currentCard.englishWord,
                                    accentColor = cardAccent,
                                    isDevanagari = false,
                                    numeralFontSize = numeralFontSize,
                                    horizontalLayout = true,
                                    contentDesc = "Speak English number",
                                    onClick = {
                                        audioEngine.playTap()
                                        audioEngine.speakEnglish("${currentCard.value}! ${currentCard.englishWord}!")
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("number_english_pill")
                                )
                                NumberLanguageTile(
                                    numeralText = currentCard.hindiNumeral,
                                    wordText = currentCard.hindiWord,
                                    accentColor = colors.secondary,
                                    isDevanagari = true,
                                    numeralFontSize = numeralFontSize,
                                    horizontalLayout = true,
                                    contentDesc = "Speak Hindi number",
                                    onClick = {
                                        audioEngine.playTap()
                                        audioEngine.speakHindiAlwaysIfVoiceOn(hindiNumberSpokenPhrase(currentCard))
                                    },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("number_hindi_pill")
                                )
                            }

                            CountingObjectsStage(
                                card = currentCard,
                                cardAccent = cardAccent,
                                visibleObjectCount = visibleObjectCount,
                                tappedObjectIndex = tappedObjectIndex,
                                isTabletWidth = windowInfo.isTabletWidth,
                                onObjectTap = { idx ->
                                    tappedObjectIndex = idx
                                    audioEngine.playTap()
                                    audioEngine.speakEnglish(idx.toString())
                                },
                                modifier = Modifier.weight(1.25f)
                            )
                        }
                    } else {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardFill)
                                .padding(cardPadding),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 14.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 8.dp else 12.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                NumberLanguageTile(
                                    numeralText = currentCard.value.toString(),
                                    wordText = currentCard.englishWord,
                                    accentColor = cardAccent,
                                    isDevanagari = false,
                                    numeralFontSize = numeralFontSize,
                                    horizontalLayout = false,
                                    contentDesc = "Speak English number",
                                    onClick = {
                                        audioEngine.playTap()
                                        audioEngine.speakEnglish("${currentCard.value}! ${currentCard.englishWord}!")
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("number_english_pill")
                                )

                                NumberLanguageTile(
                                    numeralText = currentCard.hindiNumeral,
                                    wordText = currentCard.hindiWord,
                                    accentColor = colors.secondary,
                                    isDevanagari = true,
                                    numeralFontSize = numeralFontSize,
                                    horizontalLayout = false,
                                    contentDesc = "Speak Hindi number",
                                    onClick = {
                                        audioEngine.playTap()
                                        audioEngine.speakHindiAlwaysIfVoiceOn(hindiNumberSpokenPhrase(currentCard))
                                    },
                                    modifier = Modifier
                                        .weight(1f)
                                        .testTag("number_hindi_pill")
                                )
                            }

                            CountingObjectsStage(
                                card = currentCard,
                                cardAccent = cardAccent,
                                visibleObjectCount = visibleObjectCount,
                                tappedObjectIndex = tappedObjectIndex,
                                isTabletWidth = windowInfo.isTabletWidth,
                                onObjectTap = { idx ->
                                    tappedObjectIndex = idx
                                    audioEngine.playTap()
                                    audioEngine.speakEnglish(idx.toString())
                                },
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }

                LazyRow(
                    state = rowState,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 4.dp),
                    modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
                ) {
                    itemsIndexed(numbers) { index, item ->
                        val selected = index == currentIndex
                        val chipAccent = colors.flashcardAccent(item.accentColor)
                        Surface(
                            onClick = {
                                audioEngine.playTap()
                                currentIndex = index
                            },
                            shape = CircleShape,
                            color = if (selected) chipAccent else colors.surface,
                            border = BorderStroke(1.5.dp, if (selected) chipAccent else colors.outline),
                            modifier = Modifier
                                .size(50.dp)
                                .testTag("number_chip_${item.value}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = item.value.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = if (selected) colors.contrastContentOn(chipAccent) else colors.textPrimary
                                )
                            }
                        }
                    }
                }
            }

            ConfettiAndStarsBurst(
                active = celebrateCount,
                modifier = Modifier.fillMaxSize()
            )
        }

        FlashcardControlsBar(
            onPrevious = {
                audioEngine.playNext()
                currentIndex = if (currentIndex == 0) numbers.lastIndex else currentIndex - 1
            },
            onRepeat = {
                audioEngine.playTap()
                audioEngine.speakEnglish("${currentCard.englishWord}! ${currentCard.value} ${currentCard.objectPlural}!")
            },
            onNext = {
                audioEngine.playNext()
                currentIndex = if (currentIndex == numbers.lastIndex) 0 else currentIndex + 1
            },
            accentColor = cardAccent,
            isSpeaking = isSpeaking
        )
    }
}

@Composable
private fun NumberLanguageTile(
    numeralText: String,
    wordText: String,
    accentColor: Color,
    isDevanagari: Boolean,
    numeralFontSize: androidx.compose.ui.unit.TextUnit,
    horizontalLayout: Boolean,
    contentDesc: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = colors.surface,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.42f)),
        modifier = modifier
    ) {
        if (horizontalLayout) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = numeralText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = if (isDevanagari) DevanagariFontFamily else FredokaFontFamily,
                        fontSize = numeralFontSize,
                        lineHeight = numeralFontSize * 1.25f
                    ),
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = wordText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = if (isDevanagari) DevanagariFontFamily else FredokaFontFamily,
                            lineHeight = if (isDevanagari) 29.sp else 26.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.End
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = contentDesc,
                        tint = accentColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
        } else {
            Column(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = numeralText,
                    style = MaterialTheme.typography.displayLarge.copy(
                        fontFamily = if (isDevanagari) DevanagariFontFamily else FredokaFontFamily,
                        fontSize = numeralFontSize,
                        lineHeight = numeralFontSize * 1.25f
                    ),
                    color = accentColor,
                    fontWeight = FontWeight.Bold
                )
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Text(
                        text = wordText,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = if (isDevanagari) DevanagariFontFamily else FredokaFontFamily,
                            fontSize = 18.sp,
                            lineHeight = if (isDevanagari) 26.sp else 23.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = contentDesc,
                        tint = accentColor,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CountingObjectsStage(
    card: NumberCard,
    cardAccent: Color,
    visibleObjectCount: Int,
    tappedObjectIndex: Int,
    isTabletWidth: Boolean,
    onObjectTap: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val illustrationSize = if (isTabletWidth) 48.dp else 42.dp
    val hitBoxSize = if (isTabletWidth) 52.dp else 48.dp

    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = colors.surface.copy(alpha = 0.92f),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "${card.value} ${card.objectPlural}",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textSecondary
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                for (idx in 1..card.value) {
                    val visible = idx <= visibleObjectCount
                    val scale by animateFloatAsState(
                        targetValue = if (visible) 1f else 0f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "count_obj_$idx"
                    )
                    Box(
                        modifier = Modifier
                            .size(hitBoxSize)
                            .scale(scale)
                            .clickable { onObjectTap(idx) },
                        contentAlignment = Alignment.Center
                    ) {
                        CartoonIllustration(
                            illustrationKey = card.illustrationKey,
                            accentColor = cardAccent,
                            animateSubject = false,
                            tapPulseTrigger = if (tappedObjectIndex == idx) idx else 0,
                            modifier = Modifier.size(illustrationSize)
                        )
                    }
                }
            }
        }
    }
}
