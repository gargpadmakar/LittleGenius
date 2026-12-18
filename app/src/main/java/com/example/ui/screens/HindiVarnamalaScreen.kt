package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.HindiGroup
import com.example.domain.model.HindiVarnamalaCard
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
fun HindiVarnamalaScreen(
    initialGroup: HindiGroup = HindiGroup.SWAR,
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
    var selectedGroup by remember { mutableStateOf(initialGroup) }
    val cards = remember(selectedGroup) {
        if (selectedGroup == HindiGroup.SWAR) {
            CurriculumCatalog.hindiSwar
        } else {
            CurriculumCatalog.hindiVyanjan
        }
    }
    var currentIndex by remember(selectedGroup) {
        mutableIntStateOf(
            if (selectedGroup == initialGroup) initialIndex.coerceIn(0, cards.lastIndex) else 0
        )
    }
    val currentCard = cards[currentIndex]
    val rowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var mascotMood by remember { mutableStateOf(MascotMood.IDLE) }
    var letterPulse by remember { mutableStateOf(false) }
    var objectTapCount by remember { mutableIntStateOf(0) }

    val letterScale by animateFloatAsState(
        targetValue = if (letterPulse) 1.14f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "hindi_letter_scale"
    )

    LaunchedEffect(selectedGroup, currentIndex) {
        val cat = if (selectedGroup == HindiGroup.SWAR) {
            LearningCategory.HINDI_SWAR
        } else {
            LearningCategory.HINDI_VYANJAN
        }
        onCardViewed(
            currentCard.id,
            cat,
            "${currentCard.character} – ${currentCard.word}",
            currentIndex
        )
        if (autoSpeakOnCard) {
            audioEngine.speakHindiAlwaysIfVoiceOn(currentCard.spokenHindi)
        }
        scope.launch { rowState.animateScrollToItem(currentIndex) }
    }

    LaunchedEffect(letterPulse) {
        if (letterPulse) {
            delay(250L)
            letterPulse = false
        }
    }

    val activeCardAccent = colors.flashcardAccent(currentCard.accentColor)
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
            title = "Hindi वर्णमाला",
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

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = windowInfo.maxReadableWidth)
                .align(Alignment.CenterHorizontally)
                .padding(
                    horizontal = windowInfo.horizontalPadding,
                    vertical = if (windowInfo.isCompactHeight) 2.dp else 4.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 8.dp else 12.dp)
        ) {
            HindiGroup.entries.forEach { group ->
                val isSelected = selectedGroup == group
                Surface(
                    onClick = {
                        audioEngine.playTap()
                        selectedGroup = group
                    },
                    shape = RoundedCornerShape(LittleGeniusRadii.button),
                    color = if (isSelected) colors.secondary else colors.surface,
                    border = BorderStroke(1.5.dp, if (isSelected) colors.secondary else colors.outline),
                    shadowElevation = if (isSelected) LittleGeniusElevation.card else LittleGeniusElevation.subtle,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = if (windowInfo.isCompactHeight || windowInfo.isSmallPhone) 48.dp else 52.dp)
                        .testTag("hindi_tab_${group.name}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = if (group == HindiGroup.SWAR) "स्वर (अ–अः)" else "व्यंजन (क–ज्ञ)",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = DevanagariFontFamily,
                                fontSize = if (windowInfo.isSmallPhone) 14.sp else 17.sp
                            ),
                            color = if (isSelected) colors.onSecondary else colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Column(
            modifier = (if (scrollChrome) {
                Modifier.fillMaxWidth()
            } else {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
            }).padding(
                horizontal = windowInfo.horizontalPadding,
                vertical = if (windowInfo.isCompactHeight) 4.dp else 6.dp
            ),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 8.dp else 10.dp)
        ) {
            MascotSpeechBanner(
                message = "${currentCard.character} से ${currentCard.word} (${currentCard.wordEnglish})! Tap to hear!",
                mood = mascotMood,
                compact = true,
                isSpeaking = isSpeaking,
                onMascotTap = {
                    audioEngine.playTap()
                    mascotMood = MascotMood.WAVING
                    audioEngine.speakHindiAlwaysIfVoiceOn(currentCard.spokenHindi)
                },
                modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
            )

            AnimatedContent(
                targetState = currentCard,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.92f, animationSpec = tween(280))) togetherWith
                        fadeOut(tween(180))
                },
                label = "hindi_card",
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
                val charFontSize = when {
                    windowInfo.isSmallPhone -> 72.sp
                    windowInfo.isCompactHeight -> 72.sp
                    windowInfo.isTabletWidth -> 96.sp
                    else -> 86.sp
                }
                val charLineHeight = when {
                    windowInfo.isSmallPhone -> 92.sp
                    windowInfo.isCompactHeight -> 92.sp
                    windowInfo.isTabletWidth -> 118.sp
                    else -> 108.sp
                }
                val wordFontSize = when {
                    windowInfo.isSmallPhone -> 30.sp
                    windowInfo.isCompactHeight -> 30.sp
                    windowInfo.isTabletWidth -> 40.sp
                    else -> 36.sp
                }

                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                    color = colors.surface,
                    border = BorderStroke(2.dp, cardAccent.copy(alpha = 0.45f)),
                    shadowElevation = LittleGeniusElevation.floating,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("hindi_flashcard")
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
                                        .size(windowInfo.flashcardIllustrationSize + 24.dp)
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            objectTapCount++
                                            mascotMood = MascotMood.CELEBRATING
                                            audioEngine.playStar()
                                            audioEngine.speakHindiAlwaysIfVoiceOn(if (card.word.contains("खाली")) card.spokenHindi else card.word)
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
                                verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 6.dp else 10.dp)
                            ) {
                                HindiCardHeaderRow(
                                    badgeText = "${card.group.label} • ${currentIndex + 1}/${cards.size}",
                                    card = card,
                                    cardAccent = cardAccent,
                                    isSpeaking = isSpeaking,
                                    onListenClick = {
                                        audioEngine.playTap()
                                        mascotMood = MascotMood.HAPPY_JUMP
                                        audioEngine.speakHindiAlwaysIfVoiceOn(card.spokenHindi)
                                    }
                                )

                                Text(
                                    text = card.character,
                                    style = MaterialTheme.typography.displayLarge.copy(
                                        fontFamily = DevanagariFontFamily,
                                        fontSize = charFontSize,
                                        lineHeight = charLineHeight
                                    ),
                                    color = cardAccent,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier
                                        .graphicsLayer {
                                            scaleX = letterScale
                                            scaleY = letterScale
                                        }
                                        .clickable(
                                            interactionSource = remember { MutableInteractionSource() },
                                            indication = null
                                        ) {
                                            letterPulse = true
                                            mascotMood = MascotMood.HAPPY_JUMP
                                            audioEngine.playTap()
                                            audioEngine.speakHindiAlwaysIfVoiceOn(card.spokenHindi)
                                        }
                                )

                                Text(
                                    text = card.word,
                                    style = MaterialTheme.typography.displayMedium.copy(
                                        fontFamily = DevanagariFontFamily,
                                        fontSize = wordFontSize,
                                        lineHeight = wordFontSize * 1.40f
                                    ),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.surface.copy(alpha = 0.94f),
                                    border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.35f))
                                ) {
                                    Text(
                                        text = "${card.wordEnglish} • \"${card.transliteration}\"",
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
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
                            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 8.dp else 10.dp)
                        ) {
                            HindiCardHeaderRow(
                                badgeText = "${card.group.label} • ${currentIndex + 1}/${cards.size}",
                                card = card,
                                cardAccent = cardAccent,
                                isSpeaking = isSpeaking,
                                onListenClick = {
                                    audioEngine.playTap()
                                    mascotMood = MascotMood.HAPPY_JUMP
                                    audioEngine.speakHindiAlwaysIfVoiceOn(card.spokenHindi)
                                }
                            )

                            Text(
                                text = card.character,
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = charFontSize,
                                    lineHeight = charLineHeight
                                ),
                                color = cardAccent,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier
                                    .graphicsLayer {
                                        scaleX = letterScale
                                        scaleY = letterScale
                                    }
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        letterPulse = true
                                        mascotMood = MascotMood.HAPPY_JUMP
                                        audioEngine.playTap()
                                        audioEngine.speakHindiAlwaysIfVoiceOn(card.spokenHindi)
                                    }
                            )

                            Box(
                                modifier = Modifier
                                    .size(windowInfo.flashcardIllustrationSize - 10.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        objectTapCount++
                                        mascotMood = MascotMood.CELEBRATING
                                        audioEngine.playStar()
                                        audioEngine.speakHindiAlwaysIfVoiceOn(if (card.word.contains("खाली")) card.spokenHindi else card.word)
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
                                text = card.word,
                                style = MaterialTheme.typography.displayMedium.copy(
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = wordFontSize,
                                    lineHeight = wordFontSize * 1.40f
                                ),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.surface.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, cardAccent.copy(alpha = 0.35f))
                            ) {
                                Text(
                                    text = "${card.wordEnglish} • \"${card.transliteration}\"",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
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
                            .testTag("hindi_chip_${item.id}")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = item.character,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = DevanagariFontFamily,
                                    fontSize = 18.sp,
                                    lineHeight = 24.sp
                                ),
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
                audioEngine.speakHindiAlwaysIfVoiceOn(currentCard.spokenHindi)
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
private fun HindiCardHeaderRow(
    badgeText: String,
    card: HindiVarnamalaCard,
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
                text = badgeText,
                style = MaterialTheme.typography.labelLarge.copy(
                    fontFamily = DevanagariFontFamily,
                    lineHeight = 22.sp
                ),
                color = colors.textPrimary.copy(alpha = 0.88f),
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
            )
        }

        Surface(
            onClick = onListenClick,
            shape = RoundedCornerShape(50),
            color = cardAccent,
            modifier = Modifier.heightIn(min = 48.dp)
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
                        contentDescription = "Speak ${card.word}",
                        tint = buttonContentColor,
                        modifier = Modifier.size(22.dp)
                    )
                }
                Text(
                    text = "सुनें",
                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariFontFamily),
                    color = buttonContentColor
                )
            }
        }
    }
}
