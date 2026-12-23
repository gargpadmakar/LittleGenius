package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.ItemProgressEntity
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningStage
import com.example.domain.model.MascotMood
import com.example.domain.model.PhonicsSoundItem
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PhonicsSoundsScreen(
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
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    val phonicsList = CurriculumCatalog.phonicsSounds
    var activeStage by remember { mutableStateOf(LearningStage.LEARN) }
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, phonicsList.lastIndex)) }
    var celebrateBurst by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("Letters have special sounds! Tap Play Sound to hear each phoneme!") }
    var mascotMood by remember { mutableStateOf(MascotMood.HAPPY_JUMP) }

    var quizRoundKey by remember { mutableIntStateOf(0) }
    var matchRoundKey by remember { mutableIntStateOf(0) }

    val activeItem = phonicsList[currentIndex]
    val activeAccent = colors.flashcardAccent(activeItem.accentColor)
    val activeFill = colors.flashcardTint(activeItem.cardColor, activeItem.accentColor)
    val letterStripState = rememberLazyListState()

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.PHONICS_SOUNDS)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stopSpeaking()
        }
    }

    LaunchedEffect(activeStage, currentIndex) {
        if (activeStage == LearningStage.LEARN || activeStage == LearningStage.LISTEN) {
            onCardViewed(
                activeItem.id,
                LearningCategory.PHONICS_SOUNDS,
                "${activeItem.uppercase} (${activeItem.phonemeLabel}) – ${activeItem.exampleWord}",
                currentIndex
            )
            mascotMessage = "${activeItem.uppercase} says ${activeItem.phonemeLabel}, like ${activeItem.exampleWord}! ${activeItem.phonicsTip}"
            mascotMood = MascotMood.HAPPY_JUMP
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish(activeItem.spokenFull)
            }
            scope.launch {
                letterStripState.animateScrollToItem(currentIndex)
            }
        }
    }

    val quizPrompts = remember(quizRoundKey, colors) {
        buildPhonicsQuizPrompts(phonicsList, colors)
    }
    val matchPairs = remember(matchRoundKey, colors) {
        phonicsList.shuffled().take(3).map { item ->
            ReusableMatchPair(
                id = item.id,
                promptLabel = "${item.uppercase} ${item.lowercase}\n${item.phonemeLabel}",
                illustrationKey = item.illustrationKey,
                spokenLabel = "${item.phonemeSpoken}, ${item.exampleWord}",
                accentColor = colors.flashcardAccent(item.accentColor),
                cardColor = colors.flashcardTint(item.cardColor, item.accentColor)
            )
        }
    }
    val revisionItems = remember(colors) {
        phonicsList.map { item ->
            ReusableRevisionItem(
                id = item.id,
                englishTitle = "${item.uppercase} ${item.lowercase} → ${item.exampleWord}",
                hindiTitle = "${item.ipaSymbol} • ${item.phonemeLabel}",
                detailHint = item.phonicsTip,
                illustrationKey = item.illustrationKey,
                spokenEnglish = item.spokenFull,
                spokenHindi = "",
                accentColor = colors.flashcardAccent(item.accentColor),
                cardColor = colors.flashcardTint(item.cardColor, item.accentColor)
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
                title = "Phonics & Sounds",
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
                testTagPrefix = "phonics",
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
                                state = letterStripState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(phonicsList) { index, p ->
                                    val selected = index == currentIndex
                                    val pAccent = colors.flashcardAccent(p.accentColor)
                                    val pFill = colors.flashcardTint(p.cardColor, p.accentColor)
                                    Surface(
                                        onClick = {
                                            audioEngine.playTap()
                                            currentIndex = index
                                        },
                                        shape = RoundedCornerShape(LittleGeniusRadii.button),
                                        color = if (selected) pAccent else pFill,
                                        border = BorderStroke(1.5.dp, pAccent.copy(alpha = 0.55f)),
                                        modifier = Modifier
                                            .size(48.dp)
                                            .testTag("phonics_letter_${p.uppercase}")
                                    ) {
                                        Box(contentAlignment = Alignment.Center) {
                                            Text(
                                                text = p.uppercase,
                                                style = MaterialTheme.typography.titleLarge,
                                                color = if (selected) colors.contrastContentOn(pAccent) else colors.textPrimary,
                                                fontWeight = FontWeight.Bold
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedContent(targetState = activeItem, label = "phonics_card") { item ->
                                val pAccent = colors.flashcardAccent(item.accentColor)
                                val pFill = colors.flashcardTint(item.cardColor, item.accentColor)
                                val btnContent = colors.contrastContentOn(pAccent)

                                Surface(
                                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                                    color = colors.surface,
                                    border = BorderStroke(2.dp, pAccent.copy(alpha = 0.48f)),
                                    shadowElevation = LittleGeniusElevation.floating,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("phonics_flashcard_${item.uppercase}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(pFill)
                                            .padding(if (windowInfo.isSmallPhone) 16.dp else 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        FlowRow(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = colors.surface.copy(alpha = 0.92f)
                                            ) {
                                                Text(
                                                    text = "Letter ${item.uppercase} • Sound ${item.ipaSymbol}",
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = pAccent,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = colors.highlightContainer
                                            ) {
                                                Text(
                                                    text = item.phonemeLabel,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = colors.textPrimary,
                                                    maxLines = 1,
                                                    softWrap = false,
                                                    overflow = TextOverflow.Ellipsis,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }

                                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                            val stackVisuals = windowInfo.isUltraCompact || maxWidth < 250.dp
                                            val letterSize = when {
                                                stackVisuals -> 48.sp
                                                windowInfo.isSmallPhone || maxWidth < 310.dp -> 50.sp
                                                else -> 64.sp
                                            }
                                            val illuSize = when {
                                                stackVisuals -> 104.dp
                                                windowInfo.isSmallPhone || maxWidth < 310.dp -> 108.dp
                                                else -> 144.dp
                                            }
                                            if (stackVisuals) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalAlignment = Alignment.CenterHorizontally,
                                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = "${item.uppercase} ${item.lowercase}",
                                                        style = MaterialTheme.typography.displayLarge.copy(fontSize = letterSize),
                                                        color = pAccent
                                                    )
                                                    CartoonIllustration(
                                                        illustrationKey = item.illustrationKey,
                                                        accentColor = pAccent,
                                                        modifier = Modifier.size(illuSize)
                                                    )
                                                }
                                            } else {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.SpaceEvenly
                                                ) {
                                                    Text(
                                                        text = "${item.uppercase} ${item.lowercase}",
                                                        style = MaterialTheme.typography.displayLarge.copy(fontSize = letterSize),
                                                        color = pAccent
                                                    )
                                                    CartoonIllustration(
                                                        illustrationKey = item.illustrationKey,
                                                        accentColor = pAccent,
                                                        modifier = Modifier.size(illuSize)
                                                    )
                                                }
                                            }
                                        }

                                        // Highlighted starting letter in example word
                                        val firstLetter = item.exampleWord.take(1)
                                        val highlightedWord = buildAnnotatedString {
                                            withStyle(
                                                SpanStyle(
                                                    color = pAccent,
                                                    fontWeight = FontWeight.ExtraBold,
                                                    fontSize = 38.sp
                                                )
                                            ) {
                                                append(firstLetter)
                                            }
                                            append(item.highlightedRestOfWord)
                                        }
                                        Text(
                                            text = highlightedWord,
                                            style = MaterialTheme.typography.headlineLarge.copy(fontSize = 34.sp),
                                            color = colors.textPrimary,
                                            textAlign = TextAlign.Center
                                        )

                                        Text(
                                            text = item.phonicsTip,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = colors.textSecondary,
                                            textAlign = TextAlign.Center
                                        )

                                        val minTouch = windowInfo.minTouchTarget.coerceAtLeast(52.dp)
                                        val fontScale = LocalDensity.current.fontScale
                                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                            val stackButtons = windowInfo.isUltraCompact || maxWidth < 310.dp || fontScale > 1.15f
                                            val btnFontSize = if (maxWidth < 360.dp) 15.sp else 16.sp
                                            val playSoundBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                                                Surface(
                                                    onClick = {
                                                        audioEngine.playTap()
                                                        audioEngine.speakEnglish(item.phonemeSpoken)
                                                    },
                                                    shape = RoundedCornerShape(LittleGeniusRadii.button),
                                                    color = pAccent,
                                                    modifier = btnModifier
                                                        .heightIn(min = minTouch)
                                                        .testTag("phonics_play_sound_${item.uppercase}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 10.dp, vertical = 12.dp),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.MusicNote,
                                                            contentDescription = "Play phoneme sound",
                                                            tint = btnContent,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(
                                                            text = "Play Sound",
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                fontSize = btnFontSize,
                                                                lineHeight = 20.sp
                                                            ),
                                                            color = btnContent,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            overflow = TextOverflow.Ellipsis,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }
                                            val playWordBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                                                Surface(
                                                    onClick = {
                                                        audioEngine.playTap()
                                                        audioEngine.speakEnglish(item.exampleWord)
                                                    },
                                                    shape = RoundedCornerShape(LittleGeniusRadii.button),
                                                    color = colors.surface,
                                                    border = BorderStroke(1.5.dp, pAccent),
                                                    modifier = btnModifier
                                                        .heightIn(min = minTouch)
                                                        .testTag("phonics_play_word_${item.uppercase}")
                                                ) {
                                                    Row(
                                                        modifier = Modifier
                                                            .fillMaxWidth()
                                                            .padding(horizontal = 10.dp, vertical = 12.dp),
                                                        horizontalArrangement = Arrangement.Center,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Icon(
                                                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                                            contentDescription = "Play example word",
                                                            tint = pAccent,
                                                            modifier = Modifier.size(20.dp)
                                                        )
                                                        Spacer(Modifier.width(6.dp))
                                                        Text(
                                                            text = "Play Word",
                                                            style = MaterialTheme.typography.titleMedium.copy(
                                                                fontSize = btnFontSize,
                                                                lineHeight = 20.sp
                                                            ),
                                                            color = colors.textPrimary,
                                                            maxLines = 1,
                                                            softWrap = false,
                                                            overflow = TextOverflow.Ellipsis,
                                                            textAlign = TextAlign.Center
                                                        )
                                                    }
                                                }
                                            }

                                            if (stackButtons) {
                                                Column(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                                ) {
                                                    playSoundBtn(Modifier.fillMaxWidth())
                                                    playWordBtn(Modifier.fillMaxWidth())
                                                }
                                            } else {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    playSoundBtn(Modifier.weight(1f))
                                                    playWordBtn(Modifier.weight(1f))
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        LearningStage.LISTEN -> {
                            ReusableListenCard(
                                englishTitle = "${activeItem.uppercase} ${activeItem.lowercase} • ${activeItem.phonemeLabel}",
                                hindiTitle = "",
                                subtitle = "${activeItem.exampleWord} — ${activeItem.phonicsTip}",
                                illustrationKey = activeItem.illustrationKey,
                                spokenEnglish = activeItem.phonemeSpoken,
                                spokenHindi = "",
                                cardAccent = activeAccent,
                                cardFill = activeFill,
                                audioEngine = audioEngine,
                                isSpeaking = isSpeaking,
                                extraAudioLabel = "Hear Word: ${activeItem.exampleWord}",
                                onExtraAudioClick = { audioEngine.speakEnglish(activeItem.exampleWord) },
                                onNextItem = { currentIndex = (currentIndex + 1) % phonicsList.size },
                                onPreviousItem = { currentIndex = if (currentIndex == 0) phonicsList.lastIndex else currentIndex - 1 },
                                testTagPrefix = "phonics"
                            )
                        }

                        LearningStage.IDENTIFY -> {
                            ReusableQuizBoard(
                                category = LearningCategory.PHONICS_SOUNDS,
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
                                testTagPrefix = "phonics"
                            )
                        }

                        LearningStage.PLAY -> {
                            ReusableMemoryMatchBoard(
                                category = LearningCategory.PHONICS_SOUNDS,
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
                                testTagPrefix = "phonics"
                            )
                        }

                        LearningStage.REVISE -> {
                            ReusableRevisionDeck(
                                category = LearningCategory.PHONICS_SOUNDS,
                                allItems = revisionItems,
                                progressMap = itemProgressMap,
                                audioEngine = audioEngine,
                                onMarkRevised = onRevisionCompleted,
                                onCelebrateChange = { celebrateBurst = it },
                                onMascotFeedback = { msg ->
                                    mascotMessage = msg
                                    mascotMood = MascotMood.CELEBRATING
                                },
                                testTagPrefix = "phonics"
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
                        currentIndex = if (currentIndex == 0) phonicsList.lastIndex else currentIndex - 1
                    },
                    onRepeat = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(activeItem.spokenFull)
                    },
                    onNext = {
                        audioEngine.playNext()
                        currentIndex = (currentIndex + 1) % phonicsList.size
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

private fun buildPhonicsQuizPrompts(
    list: List<PhonicsSoundItem>,
    colors: AppColors
): List<ReusableQuizPrompt> {
    val selected = list.shuffled().take(5)
    return selected.map { target ->
        val distractors = list.filter { it.id != target.id }.shuffled().take(2)
        val options = (listOf(target) + distractors).shuffled().map { p ->
            ReusableOptionItem(
                id = p.id,
                title = p.exampleWord,
                subtitle = "Starts with ${p.uppercase} (${p.phonemeLabel})",
                illustrationKey = p.illustrationKey,
                accentColor = colors.flashcardAccent(p.accentColor),
                cardColor = colors.flashcardTint(p.cardColor, p.accentColor)
            )
        }
        ReusableQuizPrompt(
            targetItemId = target.id,
            promptTitle = "Which word starts with ${target.uppercase}?",
            promptSubtitle = "Sound: ${target.phonemeLabel} ${target.ipaSymbol}",
            spokenPrompt = "Which word starts with ${target.phonemeSpoken}?",
            promptBadge = "${target.uppercase} ${target.lowercase}",
            showIllustrationOnPrompt = false,
            correctOptionId = target.id,
            options = options,
            gentleHintText = "Say the sound ${target.phonemeLabel}! ${target.exampleWord} starts with ${target.uppercase}!"
        )
    }
}
