package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.ItemProgressEntity
import com.example.domain.model.EmotionItem
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningStage
import com.example.domain.model.MascotMood
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class FeelingsPlayMode(val label: String) {
    CHECK_IN("How Are You Feeling?"),
    MATCH("Match Expressions")
}

@Composable
fun FeelingsEmotionsScreen(
    initialIndex: Int = 0,
    starsCount: Int,
    voiceEnabled: Boolean,
    autoSpeakOnCard: Boolean,
    audioEngine: AudioEngine,
    itemProgressMap: Map<String, ItemProgressEntity>,
    onModuleVisited: (LearningCategory) -> Unit,
    onCardViewed: (String, LearningCategory, String, Int) -> Unit,
    onQuizAttempt: (String, LearningCategory, Boolean) -> Unit,
    onActivityCompleted: (LearningCategory) -> Unit,
    onRevisionCompleted: (String, LearningCategory) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    val emotions = CurriculumCatalog.emotions
    var activeStage by remember { mutableStateOf(LearningStage.LEARN) }
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, emotions.lastIndex)) }
    var playMode by remember { mutableStateOf(FeelingsPlayMode.CHECK_IN) }
    var selectedCheckIn by remember { mutableStateOf<EmotionItem?>(null) }

    var celebrateBurst by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("All feelings are normal! Let's explore them kindly together.") }
    var mascotMood by remember { mutableStateOf(MascotMood.HAPPY_JUMP) }

    var quizRoundKey by remember { mutableIntStateOf(0) }
    var matchRoundKey by remember { mutableIntStateOf(0) }

    val activeEmotion = emotions[currentIndex]
    val activeAccent = colors.flashcardAccent(activeEmotion.accentColor)
    val activeFill = colors.flashcardTint(activeEmotion.cardColor, activeEmotion.accentColor)

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.FEELINGS_EMOTIONS)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stopSpeaking()
        }
    }

    LaunchedEffect(activeStage, currentIndex) {
        if (activeStage == LearningStage.LEARN || activeStage == LearningStage.LISTEN) {
            onCardViewed(
                activeEmotion.id,
                LearningCategory.FEELINGS_EMOTIONS,
                "${activeEmotion.englishName} – ${activeEmotion.hindiName}",
                currentIndex
            )
            mascotMessage = "${activeEmotion.englishName} (${activeEmotion.hindiName}) — ${activeEmotion.supportiveExplanation}"
            mascotMood = MascotMood.HAPPY_JUMP
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish(activeEmotion.spokenEnglish)
            }
        }
    }

    val quizPrompts = remember(quizRoundKey, colors) {
        buildEmotionsQuizPrompts(emotions, colors)
    }
    val matchPairs = remember(matchRoundKey, colors) {
        emotions.shuffled().take(3).map { e ->
            ReusableMatchPair(
                id = e.id,
                promptLabel = "${e.englishName}\n${e.hindiName}",
                illustrationKey = e.illustrationKey,
                spokenLabel = e.englishName,
                accentColor = colors.flashcardAccent(e.accentColor),
                cardColor = colors.flashcardTint(e.cardColor, e.accentColor)
            )
        }
    }
    val revisionItems = remember(colors) {
        emotions.map { e ->
            ReusableRevisionItem(
                id = e.id,
                englishTitle = e.englishName,
                hindiTitle = e.hindiName,
                detailHint = e.comfortingTip,
                illustrationKey = e.illustrationKey,
                spokenEnglish = e.spokenEnglish,
                spokenHindi = e.spokenHindi,
                accentColor = colors.flashcardAccent(e.accentColor),
                cardColor = colors.flashcardTint(e.cardColor, e.accentColor)
            )
        }
    }

    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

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
                title = "Feelings & Emotions",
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

            LearningStageBar(
                selectedStage = activeStage,
                onSelectStage = { stage ->
                    audioEngine.playTap()
                    celebrateBurst = false
                    activeStage = stage
                },
                accentColor = activeAccent,
                testTagPrefix = "feelings",
                modifier = Modifier.align(Alignment.CenterHorizontally)
            )

            Box(
                modifier = (if (scrollChrome) Modifier else Modifier.weight(1f))
                    .fillMaxWidth(),
                contentAlignment = Alignment.TopCenter
            ) {
                Column(
                    modifier = (if (scrollChrome) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                    })
                        .widthIn(max = windowInfo.maxReadableWidth)
                        .padding(horizontal = windowInfo.horizontalPadding, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    MascotSpeechBanner(
                        message = mascotMessage,
                        mood = mascotMood,
                        compact = true,
                        isSpeaking = isSpeaking,
                        onMascotTap = {
                            audioEngine.playTap()
                            audioEngine.speakEnglish(mascotMessage)
                        }
                    )

                    when (activeStage) {
                        LearningStage.LEARN -> {
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(emotions) { index, emotion ->
                                    val selected = index == currentIndex
                                    val eAccent = colors.flashcardAccent(emotion.accentColor)
                                    val eFill = colors.flashcardTint(emotion.cardColor, emotion.accentColor)
                                    Surface(
                                        onClick = {
                                            audioEngine.playTap()
                                            currentIndex = index
                                        },
                                        shape = RoundedCornerShape(LittleGeniusRadii.card),
                                        color = if (selected) eAccent else eFill,
                                        border = BorderStroke(1.5.dp, eAccent.copy(alpha = 0.5f)),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            CartoonIllustration(
                                                illustrationKey = emotion.illustrationKey,
                                                accentColor = eAccent,
                                                animateSubject = selected,
                                                modifier = Modifier.size(34.dp)
                                            )
                                            Text(
                                                text = emotion.englishName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) colors.contrastContentOn(eAccent) else colors.textPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedContent(targetState = activeEmotion, label = "emotion_card") { emotion ->
                                val eAccent = colors.flashcardAccent(emotion.accentColor)
                                val eFill = colors.flashcardTint(emotion.cardColor, emotion.accentColor)
                                val btnContent = colors.contrastContentOn(eAccent)

                                Surface(
                                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                                    color = colors.surface,
                                    border = BorderStroke(2.dp, eAccent.copy(alpha = 0.48f)),
                                    shadowElevation = LittleGeniusElevation.floating,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("emotion_flashcard_${emotion.id}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(eFill)
                                            .padding(if (windowInfo.isSmallPhone) 16.dp else 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = colors.surface.copy(alpha = 0.9f)
                                        ) {
                                            Text(
                                                text = "All feelings are normal & safe",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = eAccent,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }

                                        CartoonIllustration(
                                            illustrationKey = emotion.illustrationKey,
                                            accentColor = eAccent,
                                            modifier = Modifier.size(if (windowInfo.isSmallPhone) 140.dp else 172.dp)
                                        )

                                        Text(
                                            text = emotion.englishName,
                                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp),
                                            color = colors.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = colors.surface.copy(alpha = 0.94f),
                                            border = BorderStroke(1.25.dp, eAccent.copy(alpha = 0.40f))
                                        ) {
                                            Text(
                                                text = emotion.hindiName,
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = DevanagariFontFamily,
                                                    fontSize = 23.sp,
                                                    lineHeight = 32.sp
                                                ),
                                                color = colors.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                            )
                                        }

                                        Surface(
                                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                                            color = colors.surface.copy(alpha = 0.88f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(12.dp),
                                                verticalArrangement = Arrangement.spacedBy(4.dp)
                                            ) {
                                                Text(
                                                    text = emotion.supportiveExplanation,
                                                    style = MaterialTheme.typography.bodyLarge,
                                                    color = colors.textPrimary
                                                )
                                                Text(
                                                    text = "Moment: ${emotion.lifeSituation}",
                                                    style = MaterialTheme.typography.bodyMedium,
                                                    color = colors.textSecondary
                                                )
                                                Text(
                                                    text = "Cozy Tip: ${emotion.comfortingTip}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = eAccent
                                                )
                                            }
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                onClick = {
                                                    audioEngine.playTap()
                                                    audioEngine.speakEnglish(emotion.spokenEnglish)
                                                },
                                                shape = RoundedCornerShape(LittleGeniusRadii.button),
                                                color = eAccent,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 50.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear English", tint = btnContent)
                                                    Spacer(Modifier.width(6.dp))
                                                    Text("English", style = MaterialTheme.typography.titleMedium, color = btnContent)
                                                }
                                            }
                                            Surface(
                                                onClick = {
                                                    audioEngine.playTap()
                                                    audioEngine.speakHindiAlwaysIfVoiceOn(emotion.spokenHindi)
                                                },
                                                shape = RoundedCornerShape(LittleGeniusRadii.button),
                                                color = colors.surface,
                                                border = BorderStroke(1.5.dp, eAccent),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 50.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear Hindi", tint = eAccent)
                                                    Spacer(Modifier.width(6.dp))
                                                    Text(
                                                        text = "हिन्दी",
                                                        style = MaterialTheme.typography.titleMedium.copy(fontFamily = DevanagariFontFamily),
                                                        color = colors.textPrimary
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        LearningStage.LISTEN -> {
                            ReusableListenCard(
                                englishTitle = activeEmotion.englishName,
                                hindiTitle = activeEmotion.hindiName,
                                subtitle = activeEmotion.supportiveExplanation,
                                illustrationKey = activeEmotion.illustrationKey,
                                spokenEnglish = activeEmotion.spokenEnglish,
                                spokenHindi = activeEmotion.spokenHindi,
                                cardAccent = activeAccent,
                                cardFill = activeFill,
                                audioEngine = audioEngine,
                                isSpeaking = isSpeaking,
                                onNextItem = { currentIndex = (currentIndex + 1) % emotions.size },
                                onPreviousItem = { currentIndex = if (currentIndex == 0) emotions.lastIndex else currentIndex - 1 },
                                testTagPrefix = "feelings"
                            )
                        }

                        LearningStage.IDENTIFY -> {
                            ReusableQuizBoard(
                                category = LearningCategory.FEELINGS_EMOTIONS,
                                prompts = quizPrompts,
                                audioEngine = audioEngine,
                                isSpeaking = isSpeaking,
                                onQuizAttempt = onQuizAttempt,
                                onActivityCompleted = onActivityCompleted,
                                onRefreshSet = { quizRoundKey++ },
                                onCelebrateChange = { celebrateBurst = it },
                                onMascotFeedback = { msg, happy ->
                                    mascotMessage = msg
                                    mascotMood = if (happy) MascotMood.CELEBRATING else MascotMood.ENCOURAGING
                                },
                                testTagPrefix = "feelings"
                            )
                        }

                        LearningStage.PLAY -> {
                            val minTouch = windowInfo.minTouchTarget.coerceAtLeast(48.dp)
                            val modeChip: @Composable (FeelingsPlayMode, Modifier) -> Unit = { mode, chipModifier ->
                                FilterChip(
                                    selected = playMode == mode,
                                    onClick = {
                                        audioEngine.playTap()
                                        celebrateBurst = false
                                        playMode = mode
                                    },
                                    label = {
                                        Text(
                                            text = mode.label,
                                            textAlign = TextAlign.Center,
                                            modifier = Modifier.padding(vertical = 4.dp)
                                        )
                                    },
                                    modifier = chipModifier.heightIn(min = minTouch)
                                )
                            }
                            if (windowInfo.isUltraCompact) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FeelingsPlayMode.entries.forEach { mode ->
                                        modeChip(mode, Modifier.fillMaxWidth())
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FeelingsPlayMode.entries.forEach { mode ->
                                        modeChip(mode, Modifier.weight(1f))
                                    }
                                }
                            }

                            if (playMode == FeelingsPlayMode.CHECK_IN) {
                                EmotionCheckInBoard(
                                    emotions = emotions,
                                    selectedEmotion = selectedCheckIn,
                                    onSelectEmotion = { picked ->
                                        selectedCheckIn = picked
                                        onQuizAttempt(picked.id, LearningCategory.FEELINGS_EMOTIONS, true)
                                        audioEngine.playStar()
                                        val response = "Thank you for sharing that you feel ${picked.englishName}. ${picked.comfortingTip}"
                                        mascotMessage = response
                                        mascotMood = MascotMood.ENCOURAGING
                                        audioEngine.speakEnglish(response)
                                    }
                                )
                            } else {
                                ReusableMemoryMatchBoard(
                                    category = LearningCategory.FEELINGS_EMOTIONS,
                                    pairs = matchPairs,
                                    audioEngine = audioEngine,
                                    onPairMatched = { id, cat -> onQuizAttempt(id, cat, true) },
                                    onBoardCompleted = onActivityCompleted,
                                    onRefreshBoard = { matchRoundKey++ },
                                    onCelebrateChange = { celebrateBurst = it },
                                    onMascotFeedback = { msg ->
                                        mascotMessage = msg
                                        mascotMood = MascotMood.HAPPY_JUMP
                                    },
                                    testTagPrefix = "feelings"
                                )
                            }
                        }

                        LearningStage.REVISE -> {
                            ReusableRevisionDeck(
                                category = LearningCategory.FEELINGS_EMOTIONS,
                                allItems = revisionItems,
                                progressMap = itemProgressMap,
                                audioEngine = audioEngine,
                                onMarkRevised = onRevisionCompleted,
                                onCelebrateChange = { celebrateBurst = it },
                                onMascotFeedback = { msg ->
                                    mascotMessage = msg
                                    mascotMood = MascotMood.CELEBRATING
                                },
                                testTagPrefix = "feelings"
                            )
                        }
                    }

                    Spacer(Modifier.height(8.dp))
                }
            }

            if (activeStage == LearningStage.LEARN) {
                FlashcardControlsBar(
                    onPrevious = {
                        audioEngine.playNext()
                        currentIndex = if (currentIndex == 0) emotions.lastIndex else currentIndex - 1
                    },
                    onRepeat = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(activeEmotion.spokenEnglish)
                    },
                    onNext = {
                        audioEngine.playNext()
                        currentIndex = (currentIndex + 1) % emotions.size
                    },
                    accentColor = activeAccent,
                    isSpeaking = isSpeaking
                )
            }
        }

        ConfettiAndStarsBurst(
            active = celebrateBurst,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun EmotionCheckInBoard(
    emotions: List<EmotionItem>,
    selectedEmotion: EmotionItem?,
    onSelectEmotion: (EmotionItem) -> Unit
) {
    val colors = AppTheme.colors
    val windowInfo = rememberWindowAdaptiveInfo()
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.42f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("feelings_checkin_board")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "How are you feeling today?",
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
            Text(
                text = "Tap any face to tell Bobo. Every feeling is welcome!",
                style = MaterialTheme.typography.bodyLarge,
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )

            val emotionCols = when {
                windowInfo.isWearOs -> 1
                windowInfo.isWideLayout -> 4
                windowInfo.useTwoPane -> 3
                else -> 2
            }
            emotions.chunked(emotionCols).forEach { pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pair.forEach { emotion ->
                        val picked = selectedEmotion?.id == emotion.id
                        val eAccent = colors.flashcardAccent(emotion.accentColor)
                        val eFill = colors.flashcardTint(emotion.cardColor, emotion.accentColor)
                        Surface(
                            onClick = { onSelectEmotion(emotion) },
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = if (picked) colors.highlightContainer else eFill,
                            border = BorderStroke(if (picked) 2.5.dp else 1.5.dp, eAccent),
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 96.dp)
                                .platformFocusRing(eAccent)
                                .testTag("checkin_${emotion.id}")
                        ) {
                            Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .playfulGridCardBackdrop(
                                    containerColor = if (picked) colors.highlightContainer else eFill,
                                    accentColor = eAccent
                                )
                                .padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                PlayfulGridIconBadge(
                                    illustrationKey = emotion.illustrationKey,
                                    accentColor = eAccent,
                                    badgeSize = if (windowInfo.isWearOs) 50.dp else 62.dp,
                                    animateSubject = picked
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = emotion.englishName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = emotion.hindiName,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontFamily = DevanagariFontFamily,
                                        lineHeight = 22.sp,
                                        fontWeight = FontWeight.SemiBold
                                    ),
                                    color = colors.textPrimary.copy(alpha = 0.90f),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                    repeat(emotionCols - pair.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }

            if (selectedEmotion != null) {
                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.card),
                    color = colors.successContainer,
                    border = BorderStroke(1.5.dp, colors.success),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(
                            text = "You shared: ${selectedEmotion.englishName} (${selectedEmotion.hindiName})",
                            style = MaterialTheme.typography.titleMedium.copy(fontFamily = DevanagariFontFamily),
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = selectedEmotion.comfortingTip,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }
    }
}

private fun buildEmotionsQuizPrompts(
    list: List<EmotionItem>,
    colors: AppColors
): List<ReusableQuizPrompt> {
    val selected = list.shuffled().take(5)
    return selected.mapIndexed { idx, target ->
        val distractors = list.filter { it.id != target.id }.shuffled().take(2)
        val options = (listOf(target) + distractors).shuffled().map { e ->
            ReusableOptionItem(
                id = e.id,
                title = e.englishName,
                subtitle = e.hindiName,
                illustrationKey = if (idx % 2 == 0) e.illustrationKey else null,
                accentColor = colors.flashcardAccent(e.accentColor),
                cardColor = colors.flashcardTint(e.cardColor, e.accentColor),
                isHindiSubtitle = true
            )
        }
        val showFacePrompt = idx % 2 == 1
        ReusableQuizPrompt(
            targetItemId = target.id,
            promptTitle = if (showFacePrompt) "Which feeling is this expression?" else "How might you feel?",
            promptSubtitle = if (showFacePrompt) "Tap the matching feeling name!" else target.lifeSituation,
            spokenPrompt = if (showFacePrompt) {
                "Look at this friendly face. Which feeling is it?"
            } else {
                "${target.lifeSituation} How might someone feel?"
            },
            promptIllustrationKey = if (showFacePrompt) target.illustrationKey else null,
            showIllustrationOnPrompt = showFacePrompt,
            correctOptionId = target.id,
            options = options,
            gentleHintText = "All feelings are okay! This one is ${target.englishName}, ${target.hindiName}."
        )
    }
}
