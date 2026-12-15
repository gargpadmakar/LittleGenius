package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.AlphabetCard
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.FlashcardControlsBar
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.SoundWaveIndicator
import com.example.ui.components.ToddlerTopBar
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun EnglishAbcdScreen(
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
    val cards = CurriculumCatalog.englishAlphabets
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, cards.lastIndex)) }
    val currentCard = cards[currentIndex]
    val rowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var mascotMood by remember { mutableStateOf(MascotMood.IDLE) }
    var letterPulse by remember { mutableStateOf(false) }
    var objectTapCount by remember { mutableIntStateOf(0) }
    var lowercaseVisible by remember { mutableStateOf(false) }

    val letterScale by animateFloatAsState(
        targetValue = if (letterPulse) 1.16f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "letter_spring"
    )

    LaunchedEffect(currentIndex) {
        onCardViewed(
            currentCard.id,
            LearningCategory.ENGLISH_ABCD,
            "${currentCard.uppercase} – ${currentCard.word}",
            currentIndex
        )
        lowercaseVisible = false
        delay(80L)
        lowercaseVisible = true
        if (autoSpeakOnCard) {
            audioEngine.speakEnglish(currentCard.spokenPhrase)
        }
        scope.launch { rowState.animateScrollToItem(currentIndex) }
    }

    LaunchedEffect(letterPulse) {
        if (letterPulse) {
            delay(260L)
            letterPulse = false
        }
    }

    val activeCardAccent = colors.flashcardAccent(currentCard.accentColor)
    val scrollChrome = windowInfo.isWearOs || (windowInfo.isUltraCompact && windowInfo.isCompactHeight)

    Column(
        modifier = if (scrollChrome) {
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
                .padding(vertical = windowInfo.roundVerticalPadding)
        } else {
            Modifier
                .fillMaxSize()
                .background(colors.background)
        }
    ) {
        ToddlerTopBar(
            title = "English ABCD",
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

        Column(
            modifier = (if (scrollChrome) {
                Modifier.fillMaxWidth()
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            }).padding(horizontal = windowInfo.horizontalPadding),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 8.dp else 12.dp)
        ) {
            MascotSpeechBanner(
                message = "${currentCard.uppercase} for ${currentCard.word}! Tap ${currentCard.uppercase} or ${currentCard.word}!",
                mood = mascotMood,
                compact = true,
                isSpeaking = isSpeaking,
                onMascotTap = {
                    audioEngine.playTap()
                    mascotMood = MascotMood.WAVING
                    audioEngine.speakEnglish(currentCard.spokenPhrase)
                },
                modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
            )

            AnimatedContent(
                targetState = currentCard,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.92f, animationSpec = tween(280))) togetherWith
                        fadeOut(tween(180))
                },
                label = "abcd_card",
                modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
            ) { card ->
                val cardAccent = colors.flashcardAccent(card.accentColor)
                val cardFill = colors.flashcardTint(card.cardColor, card.accentColor)
                val cardPadding = when {
                    windowInfo.isSmallPhone -> 14.dp
                    windowInfo.isCompactHeight -> 16.dp
                    windowInfo.useTwoPane -> 24.dp
                    else -> 20.dp
                }
                val upperFontSize = when {
                    windowInfo.isSmallPhone -> 68.sp
                    windowInfo.isCompactHeight -> 68.sp
                    windowInfo.isTabletWidth -> 96.sp
                    else -> 86.sp
                }
                val lowerFontSize = when {
                    windowInfo.isSmallPhone -> 56.sp
                    windowInfo.isCompactHeight -> 56.sp
                    windowInfo.isTabletWidth -> 78.sp
                    else -> 72.sp
                }
                val wordFontSize = when {
                    windowInfo.isSmallPhone -> 26.sp
                    windowInfo.isCompactHeight -> 26.sp
                    windowInfo.isTabletWidth -> 36.sp
                    else -> 32.sp
                }

                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                    color = colors.surface,
                    border = BorderStroke(2.dp, cardAccent.copy(alpha = 0.45f)),
                    shadowElevation = LittleGeniusElevation.floating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("abcd_flashcard")
                ) {
                    if (windowInfo.useTwoPane) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(cardFill)
                                .padding(cardPadding),
                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .weight(0.95f)
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(LittleGeniusRadii.card),
                                    color = colors.surface.copy(alpha = 0.85f),
                                    border = BorderStroke(1.5.dp, cardAccent.copy(alpha = 0.28f)),
                                    modifier = Modifier
                                        .size(windowInfo.flashcardIllustrationSize + 28.dp)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            objectTapCount++
                                            mascotMood = MascotMood.CELEBRATING
                                            audioEngine.playStar()
                                            audioEngine.speakEnglish(card.word)
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        CartoonIllustration(
                                            illustrationKey = card.illustrationKey,
                                            accentColor = cardAccent,
                                            tapPulseTrigger = objectTapCount,
                                            modifier = Modifier.fillMaxSize()
                                        )
                                    }
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1.1f),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 8.dp else 14.dp)
                            ) {
                                AbcdCardTopRow(
                                    indexText = "${currentIndex + 1} / ${cards.size}",
                                    card = card,
                                    cardAccent = cardAccent,
                                    isSpeaking = isSpeaking,
                                    onListenClick = {
                                        audioEngine.playTap()
                                        mascotMood = MascotMood.HAPPY_JUMP
                                        audioEngine.speakEnglish(card.spokenPhrase)
                                    }
                                )

                                AbcdLetterPair(
                                    card = card,
                                    cardAccent = cardAccent,
                                    lowercaseVisible = lowercaseVisible,
                                    letterScale = letterScale,
                                    upperFontSize = upperFontSize,
                                    lowerFontSize = lowerFontSize,
                                    onLetterTap = {
                                        letterPulse = true
                                        mascotMood = MascotMood.HAPPY_JUMP
                                        audioEngine.playTap()
                                        audioEngine.speakEnglish("${card.uppercase}! ${card.uppercase} for ${card.word}!")
                                    }
                                )

                                Text(
                                    text = "${card.uppercase} for ${card.word}",
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = wordFontSize),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.surface.copy(alpha = 0.9f)
                                ) {
                                    Text(
                                        text = card.phoneticHint,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = cardAccent,
                                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                    )
                                }
                            }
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
                            AbcdCardTopRow(
                                indexText = "${currentIndex + 1} / ${cards.size}",
                                card = card,
                                cardAccent = cardAccent,
                                isSpeaking = isSpeaking,
                                onListenClick = {
                                    audioEngine.playTap()
                                    mascotMood = MascotMood.HAPPY_JUMP
                                    audioEngine.speakEnglish(card.spokenPhrase)
                                }
                            )

                            AbcdLetterPair(
                                card = card,
                                cardAccent = cardAccent,
                                lowercaseVisible = lowercaseVisible,
                                letterScale = letterScale,
                                upperFontSize = upperFontSize,
                                lowerFontSize = lowerFontSize,
                                onLetterTap = {
                                    letterPulse = true
                                    mascotMood = MascotMood.HAPPY_JUMP
                                    audioEngine.playTap()
                                    audioEngine.speakEnglish("${card.uppercase}! ${card.uppercase} for ${card.word}!")
                                }
                            )

                            Box(
                                modifier = Modifier
                                    .size(windowInfo.flashcardIllustrationSize)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        objectTapCount++
                                        mascotMood = MascotMood.CELEBRATING
                                        audioEngine.playStar()
                                        audioEngine.speakEnglish(card.word)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                CartoonIllustration(
                                    illustrationKey = card.illustrationKey,
                                    accentColor = cardAccent,
                                    tapPulseTrigger = objectTapCount,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Text(
                                text = "${card.uppercase} for ${card.word}",
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = wordFontSize),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.surface.copy(alpha = 0.9f)
                            ) {
                                Text(
                                    text = card.phoneticHint,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = cardAccent,
                                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                )
                            }
                        }
                    }
                }
            }

            LazyRow(
                state = rowState,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
            ) {
                itemsIndexed(cards) { index, item ->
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
                            .size(48.dp)
                            .testTag("abcd_chip_${item.uppercase}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = item.uppercase,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (selected) colors.contrastContentOn(chipAccent) else colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        FlashcardControlsBar(
            onPrevious = {
                audioEngine.playNext()
                currentIndex = if (currentIndex == 0) cards.lastIndex else currentIndex - 1
            },
            onRepeat = {
                audioEngine.playTap()
                letterPulse = true
                audioEngine.speakEnglish(currentCard.spokenPhrase)
            },
            onNext = {
                audioEngine.playNext()
                currentIndex = if (currentIndex == cards.lastIndex) 0 else currentIndex + 1
            },
            accentColor = activeCardAccent,
            isSpeaking = isSpeaking
        )
    }
}

@Composable
private fun AbcdCardTopRow(
    indexText: String,
    card: AlphabetCard,
    cardAccent: Color,
    isSpeaking: Boolean,
    onListenClick: () -> Unit
) {
    val colors = AppTheme.colors
    val buttonContentColor = colors.contrastContentOn(cardAccent)
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Surface(
            shape = RoundedCornerShape(50),
            color = colors.surface.copy(alpha = 0.92f)
        ) {
            Text(
                text = indexText,
                style = MaterialTheme.typography.labelLarge,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Surface(
            onClick = onListenClick,
            shape = RoundedCornerShape(50),
            color = cardAccent,
            modifier = Modifier
                .heightIn(min = 48.dp)
                .testTag("abcd_pronounce_button")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (isSpeaking) {
                    SoundWaveIndicator(isPlaying = true, color = buttonContentColor)
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Pronounce ${card.word}",
                        tint = buttonContentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "Listen",
                    style = MaterialTheme.typography.labelLarge,
                    color = buttonContentColor
                )
            }
        }
    }
}

@Composable
private fun AbcdLetterPair(
    card: AlphabetCard,
    cardAccent: Color,
    lowercaseVisible: Boolean,
    letterScale: Float,
    upperFontSize: androidx.compose.ui.unit.TextUnit,
    lowerFontSize: androidx.compose.ui.unit.TextUnit,
    onLetterTap: () -> Unit
) {
    val colors = AppTheme.colors
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(18.dp),
        modifier = Modifier
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = onLetterTap
            )
            .padding(horizontal = 12.dp, vertical = 2.dp)
    ) {
        Text(
            text = card.uppercase,
            style = MaterialTheme.typography.displayLarge.copy(fontSize = upperFontSize),
            color = cardAccent,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.graphicsLayer {
                scaleX = letterScale
                scaleY = letterScale
            }
        )
        AnimatedVisibility(
            visible = lowercaseVisible,
            enter = slideInHorizontally(
                initialOffsetX = { it / 2 },
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy)
            ) + fadeIn()
        ) {
            Text(
                text = card.lowercase,
                style = MaterialTheme.typography.displayLarge.copy(fontSize = lowerFontSize),
                color = colors.textPrimary,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier.graphicsLayer {
                    scaleX = letterScale
                    scaleY = letterScale
                }
            )
        }
    }
}
