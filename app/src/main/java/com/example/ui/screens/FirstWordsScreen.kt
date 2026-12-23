package com.example.ui.screens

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
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.AdvancedCurriculumCatalog
import com.example.data.local.ItemProgressEntity
import com.example.domain.model.FirstWordCategory
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.SimpleSentenceItem
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class FirstWordsTab(val id: String, val label: String) {
    WORDS("words", "Words & Actions"),
    SENTENCES("sentences", "Build Sentences"),
    MATCH_QUIZ("match", "Match & Play"),
    REVISE("revise", "Revise")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FirstWordsScreen(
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

    var activeTab by remember { mutableStateOf(FirstWordsTab.WORDS) }
    var selectedCategory by remember { mutableStateOf<FirstWordCategory?>(null) }
    var wordIndex by remember { mutableIntStateOf(initialIndex.coerceAtLeast(0)) }
    var sentenceIndex by remember { mutableIntStateOf(0) }
    var celebrate by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("Tap any word or build happy sentences together!") }
    var refreshKey by remember { mutableIntStateOf(0) }

    val visibleWords = remember(selectedCategory) {
        if (selectedCategory == null) AdvancedCurriculumCatalog.firstWords
        else AdvancedCurriculumCatalog.firstWords.filter { it.wordCategory == selectedCategory }
    }
    val activeWord = visibleWords[wordIndex.coerceIn(0, visibleWords.lastIndex)]
    val sentences = AdvancedCurriculumCatalog.simpleSentences
    val activeSentence = sentences[sentenceIndex % sentences.size]

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.FIRST_WORDS)
    }

    DisposableEffect(Unit) {
        onDispose { audioEngine.stopSpeaking() }
    }

    LaunchedEffect(activeTab, wordIndex, selectedCategory) {
        if (activeTab == FirstWordsTab.WORDS) {
            onCardViewed(activeWord.id, LearningCategory.FIRST_WORDS, activeWord.englishWord, wordIndex)
            mascotMessage = "${activeWord.englishWord} (${activeWord.hindiWord}) – ${activeWord.examplePhrase}"
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish(activeWord.spokenEnglish)
            }
        }
    }

    val matchPairs = remember(refreshKey, colors) {
        AdvancedCurriculumCatalog.firstWords.shuffled().take(3).map { w ->
            ReusableMatchPair(
                id = w.id,
                promptLabel = "${w.englishWord}\n${w.hindiWord}",
                illustrationKey = w.illustrationKey,
                spokenLabel = w.englishWord,
                accentColor = colors.flashcardAccent(w.accentColor),
                cardColor = colors.flashcardTint(w.cardColor, w.accentColor)
            )
        }
    }

    val revisionDeck = remember(colors) {
        AdvancedCurriculumCatalog.firstWords.map { w ->
            ReusableRevisionItem(
                id = w.id,
                englishTitle = w.englishWord,
                hindiTitle = w.hindiWord,
                detailHint = w.examplePhrase,
                illustrationKey = w.illustrationKey,
                spokenEnglish = w.spokenEnglish,
                spokenHindi = w.spokenHindi,
                accentColor = colors.flashcardAccent(w.accentColor),
                cardColor = colors.flashcardTint(w.cardColor, w.accentColor)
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
                title = "First Words",
                starsCount = starsCount,
                voiceEnabled = voiceEnabled,
                onBackClick = onBack,
                onToggleVoice = onToggleVoice,
                onStarsClick = onOpenStars
            )

            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = windowInfo.horizontalPadding, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = windowInfo.maxReadableWidth)
                ) {
                    itemsIndexed(FirstWordsTab.entries) { _, tab ->
                        val selected = tab == activeTab
                        Surface(
                            onClick = {
                                audioEngine.playTap()
                                activeTab = tab
                            },
                            shape = RoundedCornerShape(50),
                            color = if (selected) colors.primary else colors.surface,
                            border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                            modifier = Modifier
                                .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                                .platformFocusRing(colors.primary, RoundedCornerShape(50))
                                .testTag("firstwords_tab_${tab.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge.copy(lineHeight = 20.sp),
                                    color = if (selected) colors.onPrimary else colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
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
                })
                    .widthIn(max = windowInfo.maxReadableWidth)
                    .align(Alignment.CenterHorizontally)
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MascotSpeechBanner(
                    message = mascotMessage,
                    mood = if (celebrate) MascotMood.CELEBRATING else MascotMood.HAPPY_JUMP,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(mascotMessage)
                    }
                )

                when (activeTab) {
                    FirstWordsTab.WORDS -> {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedCategory == null,
                                    onClick = {
                                        audioEngine.playTap()
                                        selectedCategory = null
                                        wordIndex = 0
                                    },
                                    label = { Text("All", maxLines = 1, softWrap = false) },
                                    modifier = Modifier.heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                                )
                            }
                            itemsIndexed(FirstWordCategory.entries) { _, cat ->
                                FilterChip(
                                    selected = selectedCategory == cat,
                                    onClick = {
                                        audioEngine.playTap()
                                        selectedCategory = cat
                                        wordIndex = 0
                                    },
                                    label = { Text(cat.label, maxLines = 1, softWrap = false) },
                                    modifier = Modifier.heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                                )
                            }
                        }

                        ReusableListenCard(
                            englishTitle = activeWord.englishWord,
                            hindiTitle = activeWord.hindiWord,
                            subtitle = "${activeWord.wordCategory.label} · ${activeWord.examplePhrase}",
                            illustrationKey = activeWord.illustrationKey,
                            spokenEnglish = activeWord.spokenEnglish,
                            spokenHindi = activeWord.spokenHindi,
                            cardAccent = colors.flashcardAccent(activeWord.accentColor),
                            cardFill = colors.flashcardTint(activeWord.cardColor, activeWord.accentColor),
                            audioEngine = audioEngine,
                            isSpeaking = isSpeaking,
                            onNextItem = {
                                wordIndex = (wordIndex + 1) % visibleWords.size
                            },
                            onPreviousItem = {
                                wordIndex = if (wordIndex > 0) wordIndex - 1 else visibleWords.lastIndex
                            },
                            testTagPrefix = "firstwords_listen"
                        )
                    }

                    FirstWordsTab.SENTENCES -> {
                        SentenceBuilderCard(
                            sentence = activeSentence,
                            audioEngine = audioEngine,
                            onSentenceBuilt = {
                                celebrate = true
                                mascotMessage = "Super sentence! ${activeSentence.fullSentence}"
                                onQuizAttempt(activeSentence.id, LearningCategory.FIRST_WORDS, true)
                                onActivityCompleted(LearningCategory.FIRST_WORDS)
                                scope.launch {
                                    delay(1500L)
                                    celebrate = false
                                    sentenceIndex = (sentenceIndex + 1) % sentences.size
                                }
                            }
                        )
                        val fontScale = LocalDensity.current.fontScale
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val stackNavBtns = windowInfo.isUltraCompact || maxWidth < 310.dp || fontScale > 1.25f
                            val prevBtn: @Composable (Modifier) -> Unit = { btnMod ->
                                OutlinedButton(
                                    onClick = {
                                        audioEngine.playNext()
                                        sentenceIndex = if (sentenceIndex > 0) sentenceIndex - 1 else sentences.lastIndex
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = btnMod.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = "← Prev Sentence",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            val nextBtn: @Composable (Modifier) -> Unit = { btnMod ->
                                FilledTonalButton(
                                    onClick = {
                                        audioEngine.playNext()
                                        sentenceIndex = (sentenceIndex + 1) % sentences.size
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = btnMod.heightIn(min = 48.dp)
                                ) {
                                    Text(
                                        text = "Next Sentence →",
                                        maxLines = 1,
                                        softWrap = false,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            if (stackNavBtns) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    prevBtn(Modifier.fillMaxWidth())
                                    nextBtn(Modifier.fillMaxWidth())
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    prevBtn(Modifier.weight(1f))
                                    nextBtn(Modifier.weight(1f))
                                }
                            }
                        }
                    }

                    FirstWordsTab.MATCH_QUIZ -> {
                        ReusableWordPictureMatchBoard(
                            category = LearningCategory.FIRST_WORDS,
                            pairs = matchPairs,
                            audioEngine = audioEngine,
                            onPairMatched = { id, cat -> onQuizAttempt(id, cat, true) },
                            onBoardCompleted = onActivityCompleted,
                            onRefreshBoard = { refreshKey++ },
                            onCelebrateChange = { celebrate = it },
                            onMascotFeedback = { mascotMessage = it },
                            testTagPrefix = "firstwords_match"
                        )
                    }

                    FirstWordsTab.REVISE -> {
                        ReusableRevisionDeck(
                            category = LearningCategory.FIRST_WORDS,
                            allItems = revisionDeck,
                            progressMap = itemProgressMap,
                            audioEngine = audioEngine,
                            onMarkRevised = onRevisionCompleted,
                            onCelebrateChange = { celebrate = it },
                            onMascotFeedback = { mascotMessage = it },
                            testTagPrefix = "firstwords_revise"
                        )
                    }
                }
                Spacer(Modifier.height(12.dp))
            }
        }

        ConfettiAndStarsBurst(active = celebrate, modifier = Modifier.fillMaxSize())
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun SentenceBuilderCard(
    sentence: SimpleSentenceItem,
    audioEngine: AudioEngine,
    onSentenceBuilt: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val accent = colors.flashcardAccent(sentence.accentColor)
    val fill = colors.flashcardTint(sentence.cardColor, sentence.accentColor)

    val shuffledWords = remember(sentence.id) {
        sentence.sentenceWords.mapIndexed { idx, w -> idx to w }.shuffled()
    }
    var selectedIndices by remember(sentence.id) { mutableStateOf<List<Int>>(emptyList()) }
    var solved by remember(sentence.id) { mutableStateOf(false) }

    val builtPhrase = selectedIndices.joinToString(" ") { idx -> shuffledWords[idx].second }

    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("sentence_builder_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(fill)
                .padding(if (windowInfo.isSmallPhone) 14.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            CartoonIllustration(
                illustrationKey = sentence.illustrationKey,
                accentColor = accent,
                modifier = Modifier.size(if (windowInfo.isWearOs) 76.dp else if (windowInfo.isSmallPhone) 96.dp else 116.dp)
            )
            Text(
                text = "Tap the word tiles in order!",
                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 22.sp),
                color = colors.textSecondary,
                textAlign = TextAlign.Center
            )
            val fullSentenceSize = if (windowInfo.isWearOs) 18.sp else if (windowInfo.isSmallPhone) 21.sp else 24.sp
            Text(
                text = sentence.fullSentence,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = fullSentenceSize,
                    lineHeight = fullSentenceSize * 1.26f
                ),
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )
            val hindiSentSize = if (windowInfo.isWearOs) 15.sp else if (windowInfo.isSmallPhone) 17.sp else 19.sp
            Surface(
                onClick = {
                    audioEngine.playTap()
                    audioEngine.speakHindiAlwaysIfVoiceOn(sentence.spokenHindi)
                },
                shape = RoundedCornerShape(14.dp),
                color = colors.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.25.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "हिन्दी सुनें",
                        tint = colors.secondary,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "हिन्दी: ${sentence.hindiTranslation}",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = DevanagariFontFamily,
                            fontSize = hindiSentSize,
                            lineHeight = hindiSentSize * 1.46f
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Answer slot preview
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = if (solved) colors.successContainer else colors.surface,
                border = BorderStroke(1.5.dp, if (solved) colors.success else accent.copy(alpha = 0.5f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 56.dp)
            ) {
                Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
                    val slotSize = if (windowInfo.isSmallPhone) 17.sp else 20.sp
                    Text(
                        text = if (builtPhrase.isBlank()) "Tap words below to build sentence..." else builtPhrase,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = slotSize,
                            lineHeight = slotSize * 1.30f
                        ),
                        color = if (builtPhrase.isBlank()) colors.textSecondary else colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(10.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                shuffledWords.forEachIndexed { tileIdx, (_, word) ->
                    val alreadyPicked = tileIdx in selectedIndices
                    Surface(
                        onClick = {
                            if (!solved && !alreadyPicked) {
                                audioEngine.playTap()
                                audioEngine.speakEnglish(word)
                                val nextList = selectedIndices + tileIdx
                                val expectedWord = sentence.sentenceWords[nextList.size - 1]
                                if (word == expectedWord) {
                                    selectedIndices = nextList
                                    if (nextList.size == sentence.sentenceWords.size) {
                                        solved = true
                                        audioEngine.playStar()
                                        audioEngine.speakEnglish(sentence.spokenEnglish)
                                        onSentenceBuilt()
                                    }
                                } else {
                                    audioEngine.playGentleHint()
                                    audioEngine.speakEnglish("Start with ${expectedWord}!")
                                }
                            }
                        },
                        shape = RoundedCornerShape(16.dp),
                        color = if (alreadyPicked) colors.highlightContainer else colors.surface,
                        border = BorderStroke(1.5.dp, if (alreadyPicked) colors.highlight else accent),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .testTag("sentence_tile_${tileIdx}")
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp)) {
                            Text(
                                text = word,
                                style = MaterialTheme.typography.titleMedium.copy(lineHeight = 24.sp),
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }

            val minTouch = windowInfo.minTouchTarget.coerceAtLeast(48.dp)
            val fontScale = LocalDensity.current.fontScale
            val resetBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                OutlinedButton(
                    onClick = {
                        audioEngine.playTap()
                        selectedIndices = emptyList()
                        solved = false
                    },
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = btnModifier.heightIn(min = minTouch)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Reset", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis, textAlign = TextAlign.Center)
                }
            }
            val hearSentenceBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                BouncyPillButton(
                    text = "Hear Sentence",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    containerColor = accent,
                    contentColor = colors.contrastContentOn(accent),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    maxLines = 1,
                    softWrap = false,
                    onClick = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(sentence.spokenEnglish)
                    },
                    modifier = btnModifier
                )
            }
            val hearHindiSentenceBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                BouncyPillButton(
                    text = "हिन्दी सुनें",
                    icon = Icons.AutoMirrored.Rounded.VolumeUp,
                    containerColor = colors.secondaryContainer,
                    contentColor = colors.onSecondaryContainer,
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    maxLines = 1,
                    softWrap = false,
                    onClick = {
                        audioEngine.playTap()
                        audioEngine.speakHindiAlwaysIfVoiceOn(sentence.spokenHindi)
                    },
                    modifier = btnModifier
                )
            }
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackAudioBtns = windowInfo.isUltraCompact || maxWidth < 330.dp || fontScale > 1.15f
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (stackAudioBtns) {
                        hearSentenceBtn(Modifier.fillMaxWidth())
                        hearHindiSentenceBtn(Modifier.fillMaxWidth())
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            hearSentenceBtn(Modifier.weight(1.1f))
                            hearHindiSentenceBtn(Modifier.weight(1f))
                        }
                    }
                    resetBtn(Modifier.fillMaxWidth())
                }
            }
        }
    }
}
