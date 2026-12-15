package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.TopicCard
import com.example.domain.model.TopicSubGroup
import com.example.ui.components.BouncyPillButton
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.FlashcardControlsBar
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.SoundWaveIndicator
import com.example.ui.components.ToddlerTopBar
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

@Composable
fun TopicExplorerScreen(
    screenTitle: String,
    category: LearningCategory,
    allCards: List<TopicCard>,
    tabOptions: List<Pair<TopicSubGroup, String>>,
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
    var selectedTab by remember { mutableStateOf(tabOptions.first().first) }
    val filteredCards = remember(allCards, selectedTab) {
        allCards.filter { it.subGroup == selectedTab }
    }
    var currentIndex by remember(selectedTab) { mutableIntStateOf(0) }
    val currentCard = filteredCards[currentIndex]
    val rowState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var mascotMood by remember { mutableStateOf(MascotMood.IDLE) }
    var objectTapCount by remember { mutableIntStateOf(0) }

    LaunchedEffect(selectedTab, currentIndex) {
        onCardViewed(currentCard.id, category, currentCard.title, currentIndex)
        if (autoSpeakOnCard) {
            if (currentCard.animalSfxKey != null) {
                audioEngine.playAnimalSound(currentCard.animalSfxKey)
                delay(550L)
            }
            audioEngine.speakEnglish(currentCard.spokenEnglish)
        }
        scope.launch { rowState.animateScrollToItem(currentIndex) }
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
            title = screenTitle,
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
            tabOptions.forEach { (group, label) ->
                val isSelected = selectedTab == group
                Surface(
                    onClick = {
                        audioEngine.playTap()
                        selectedTab = group
                    },
                    shape = RoundedCornerShape(LittleGeniusRadii.button),
                    color = if (isSelected) colors.primary else colors.surface,
                    border = BorderStroke(1.5.dp, if (isSelected) colors.primary else colors.outline),
                    shadowElevation = if (isSelected) LittleGeniusElevation.card else LittleGeniusElevation.subtle,
                    modifier = Modifier
                        .weight(1f)
                        .heightIn(min = if (windowInfo.isCompactHeight || windowInfo.isSmallPhone) 48.dp else 50.dp)
                        .testTag("topic_tab_${group.name}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp)
                    ) {
                        Text(
                            text = label,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (windowInfo.isSmallPhone) 14.sp else 18.sp
                            ),
                            color = if (isSelected) colors.onPrimary else colors.textPrimary,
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
                message = "Look! It's ${currentCard.title} (${currentCard.hindiTitle})! Tap to play!",
                mood = mascotMood,
                compact = true,
                isSpeaking = isSpeaking,
                onMascotTap = {
                    audioEngine.playTap()
                    mascotMood = MascotMood.WAVING
                    audioEngine.speakEnglish(currentCard.spokenEnglish)
                },
                modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
            )

            AnimatedContent(
                targetState = currentCard,
                transitionSpec = {
                    (fadeIn(tween(260)) + scaleIn(initialScale = 0.92f, animationSpec = tween(280))) togetherWith
                        fadeOut(tween(180))
                },
                label = "topic_card",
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
                val titleFontSize = when {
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
                        .testTag("topic_flashcard")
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
                                            if (card.animalSfxKey != null) {
                                                audioEngine.playAnimalSound(card.animalSfxKey)
                                            } else {
                                                audioEngine.playStar()
                                            }
                                            audioEngine.speakEnglish(card.spokenEnglish)
                                        }
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(14.dp)
                                    ) {
                                        CartoonIllustration(
                                            illustrationKey = card.illustrationKey,
                                            accentColor = cardAccent,
                                            swatchColor = card.swatchColor,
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
                                TopicCardHeaderRow(
                                    badgeText = card.soundLabel.ifEmpty { "${currentIndex + 1} / ${filteredCards.size}" },
                                    card = card,
                                    cardAccent = cardAccent,
                                    isSpeaking = isSpeaking,
                                    onListenClick = {
                                        audioEngine.playTap()
                                        mascotMood = MascotMood.HAPPY_JUMP
                                        audioEngine.speakEnglish(card.spokenEnglish)
                                    }
                                )

                                Text(
                                    text = card.title,
                                    style = MaterialTheme.typography.displayMedium.copy(fontSize = titleFontSize),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )

                                TopicHindiPill(
                                    card = card,
                                    cardAccent = cardAccent,
                                    onClick = {
                                        audioEngine.playTap()
                                        mascotMood = MascotMood.HAPPY_JUMP
                                        audioEngine.speakHindiAlwaysIfVoiceOn(card.spokenHindi)
                                    }
                                )

                                if (card.animalSfxKey != null) {
                                    BouncyPillButton(
                                        text = "Hear Animal Sound!",
                                        icon = Icons.Rounded.MusicNote,
                                        containerColor = cardAccent,
                                        contentColor = colors.contrastContentOn(cardAccent),
                                        onClick = {
                                            objectTapCount++
                                            mascotMood = MascotMood.HAPPY_JUMP
                                            audioEngine.playAnimalSound(card.animalSfxKey)
                                        },
                                        testTag = "hear_animal_sound_button"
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
                            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 12.dp)
                        ) {
                            TopicCardHeaderRow(
                                badgeText = card.soundLabel.ifEmpty { "${currentIndex + 1} / ${filteredCards.size}" },
                                card = card,
                                cardAccent = cardAccent,
                                isSpeaking = isSpeaking,
                                onListenClick = {
                                    audioEngine.playTap()
                                    mascotMood = MascotMood.HAPPY_JUMP
                                    audioEngine.speakEnglish(card.spokenEnglish)
                                }
                            )

                            Box(
                                modifier = Modifier
                                    .size(windowInfo.flashcardIllustrationSize + 8.dp)
                                    .clickable(
                                        interactionSource = remember { MutableInteractionSource() },
                                        indication = null
                                    ) {
                                        objectTapCount++
                                        mascotMood = MascotMood.CELEBRATING
                                        if (card.animalSfxKey != null) {
                                            audioEngine.playAnimalSound(card.animalSfxKey)
                                        } else {
                                            audioEngine.playStar()
                                        }
                                        audioEngine.speakEnglish(card.spokenEnglish)
                                    },
                                contentAlignment = Alignment.Center
                            ) {
                                CartoonIllustration(
                                    illustrationKey = card.illustrationKey,
                                    accentColor = cardAccent,
                                    swatchColor = card.swatchColor,
                                    tapPulseTrigger = objectTapCount,
                                    modifier = Modifier.fillMaxSize()
                                )
                            }

                            Text(
                                text = card.title,
                                style = MaterialTheme.typography.displayMedium.copy(fontSize = titleFontSize),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )

                            TopicHindiPill(
                                card = card,
                                cardAccent = cardAccent,
                                onClick = {
                                    audioEngine.playTap()
                                    mascotMood = MascotMood.HAPPY_JUMP
                                    audioEngine.speakHindiAlwaysIfVoiceOn(card.spokenHindi)
                                }
                            )

                            if (card.animalSfxKey != null) {
                                BouncyPillButton(
                                    text = "Hear Animal Sound!",
                                    icon = Icons.Rounded.MusicNote,
                                    containerColor = cardAccent,
                                    contentColor = colors.contrastContentOn(cardAccent),
                                    onClick = {
                                        objectTapCount++
                                        mascotMood = MascotMood.HAPPY_JUMP
                                        audioEngine.playAnimalSound(card.animalSfxKey)
                                    },
                                    testTag = "hear_animal_sound_button"
                                )
                            }
                        }
                    }
                }
            }

            LazyRow(
                state = rowState,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                contentPadding = PaddingValues(vertical = 4.dp),
                modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
            ) {
                itemsIndexed(filteredCards) { index, item ->
                    val selected = index == currentIndex
                    val itemAccent = colors.flashcardAccent(item.accentColor)
                    Surface(
                        onClick = {
                            audioEngine.playTap()
                            currentIndex = index
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.chip),
                        color = if (selected) colors.flashcardTint(item.cardColor, item.accentColor) else colors.surface,
                        border = BorderStroke(1.5.dp, if (selected) itemAccent else colors.outline),
                        modifier = Modifier
                            .heightIn(min = 52.dp)
                            .testTag("topic_chip_${item.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            CartoonIllustration(
                                illustrationKey = item.illustrationKey,
                                accentColor = itemAccent,
                                swatchColor = item.swatchColor,
                                animateSubject = false,
                                modifier = Modifier.size(30.dp)
                            )
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }

        FlashcardControlsBar(
            onPrevious = {
                audioEngine.playNext()
                currentIndex = if (currentIndex == 0) filteredCards.lastIndex else currentIndex - 1
            },
            onRepeat = {
                audioEngine.playTap()
                objectTapCount++
                if (currentCard.animalSfxKey != null) {
                    audioEngine.playAnimalSound(currentCard.animalSfxKey)
                }
                audioEngine.speakEnglish(currentCard.spokenEnglish)
            },
            onNext = {
                audioEngine.playNext()
                currentIndex = if (currentIndex == filteredCards.lastIndex) 0 else currentIndex + 1
            },
            accentColor = activeCardAccent,
            isSpeaking = isSpeaking
        )
    }
}

@Composable
private fun TopicCardHeaderRow(
    badgeText: String,
    card: TopicCard,
    cardAccent: Color,
    isSpeaking: Boolean,
    onListenClick: () -> Unit
) {
    val colors = AppTheme.colors
    val iconTint = colors.contrastContentOn(cardAccent)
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
                style = MaterialTheme.typography.labelLarge,
                color = cardAccent,
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
            )
        }

        Surface(
            onClick = onListenClick,
            shape = CircleShape,
            color = cardAccent,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                if (isSpeaking) {
                    SoundWaveIndicator(isPlaying = true, color = iconTint)
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Hear ${card.title}",
                        tint = iconTint,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun TopicHindiPill(
    card: TopicCard,
    cardAccent: Color,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(50),
        color = colors.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.5.dp, cardAccent.copy(alpha = 0.38f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = "Hindi: ${card.hindiTitle}",
                style = MaterialTheme.typography.titleMedium.copy(
                    fontFamily = DevanagariFontFamily,
                    lineHeight = 26.sp
                ),
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                contentDescription = "Hear Hindi name",
                tint = cardAccent,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}
