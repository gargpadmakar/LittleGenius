package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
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
import com.example.domain.model.MultiplicationFact
import com.example.domain.model.MultiplicationTableConfig
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.ConfettiAndStarsBurst
import com.example.ui.components.FlashcardControlsBar
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.ToddlerTopBar
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class TableMode(val id: String, val label: String) {
    LEARN("learn", "Learn Table"),
    MATCH("match", "Match Pairs"),
    QUIZ("quiz", "Fun Quiz")
}

@Composable
fun MultiplicationTablesScreen(
    initialIndex: Int = 0,
    tables: List<MultiplicationTableConfig> = CurriculumCatalog.defaultMultiplicationTables,
    starsCount: Int,
    voiceEnabled: Boolean,
    autoSpeakOnCard: Boolean,
    audioEngine: AudioEngine,
    onCardViewed: (String, LearningCategory, String, Int) -> Unit,
    onEarnStar: (String, LearningCategory, Int) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()
    val tableRowState = rememberLazyListState()

    var activeMode by remember { mutableStateOf(TableMode.LEARN) }
    var tableIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, tables.lastIndex)) }
    val currentTable = tables[tableIndex]
    val facts = remember(currentTable) { currentTable.facts }
    var activeStepIndex by remember(tableIndex) { mutableIntStateOf(0) }
    var isAutoPlayingTable by remember { mutableStateOf(false) }

    // Match Pairs state
    var matchPairs by remember(tableIndex) { mutableStateOf(buildMatchRound(facts)) }
    var selectedFactKey by remember(tableIndex) { mutableStateOf<Int?>(null) }
    var matchedKeys by remember(tableIndex) { mutableStateOf<Set<Int>>(emptySet()) }
    var matchFeedback by remember(tableIndex) { mutableStateOf<String?>(null) }

    // Visual Quiz state
    var quizQuestions by remember(tableIndex) { mutableStateOf(buildTableQuizRound(currentTable)) }
    var quizIndex by remember(tableIndex) { mutableIntStateOf(0) }
    var quizSolved by remember(tableIndex) { mutableStateOf(false) }
    var quizHintValues by remember(tableIndex) { mutableStateOf<Set<Int>>(emptySet()) }
    var quizFeedback by remember(tableIndex) { mutableStateOf<String?>(null) }

    var celebrateBurst by remember { mutableStateOf(false) }

    val tableAccent = colors.flashcardAccent(currentTable.accentColor)
    val tableFill = colors.flashcardTint(currentTable.cardColor, currentTable.accentColor)

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stopSpeaking()
        }
    }

    LaunchedEffect(tableIndex, activeMode) {
        if (activeMode == TableMode.LEARN) {
            onCardViewed(
                currentTable.id,
                LearningCategory.MULTIPLICATION_TABLES,
                "Table of ${currentTable.tableNumber}",
                tableIndex
            )
            if (autoSpeakOnCard) {
                val firstFact = facts.firstOrNull()
                if (firstFact != null) {
                    audioEngine.speakEnglish("Table of ${currentTable.tableNumber}! ${firstFact.spokenEnglish}")
                }
            }
            scope.launch { tableRowState.animateScrollToItem(tableIndex) }
        } else if (activeMode == TableMode.QUIZ) {
            val q = quizQuestions.getOrNull(quizIndex)
            if (q != null) {
                audioEngine.speakEnglish("What is ${q.fact.multiplier} times ${q.fact.multiplicand}?")
            }
        } else if (activeMode == TableMode.MATCH) {
            audioEngine.speakEnglish("Match each ${currentTable.tableNumber} times card with its number!")
        }
    }

    LaunchedEffect(isAutoPlayingTable, tableIndex, activeMode) {
        if (isAutoPlayingTable && activeMode == TableMode.LEARN) {
            for (idx in activeStepIndex..facts.lastIndex) {
                if (!isAutoPlayingTable) break
                activeStepIndex = idx
                val fact = facts[idx]
                audioEngine.speakEnglish(fact.spokenEnglish)
                delay(1800L)
            }
            isAutoPlayingTable = false
        }
    }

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
            title = "Tables 1 to ${tables.lastOrNull()?.tableNumber ?: 10}",
            starsCount = starsCount,
            voiceEnabled = voiceEnabled,
            onBackClick = {
                isAutoPlayingTable = false
                audioEngine.playTap()
                audioEngine.stopSpeaking()
                onBack()
            },
            onToggleVoice = onToggleVoice,
            onStarsClick = onOpenStars
        )

        // Mode Tabs (Learn Table | Match Pairs | Fun Quiz)
        @Composable
        fun TableModeTabChip(mode: TableMode, chipModifier: Modifier) {
            val selected = activeMode == mode
            Surface(
                onClick = {
                    isAutoPlayingTable = false
                    audioEngine.playTap()
                    celebrateBurst = false
                    activeMode = mode
                },
                shape = RoundedCornerShape(50),
                color = if (selected) tableAccent else colors.surface,
                border = BorderStroke(1.5.dp, if (selected) tableAccent else colors.outline),
                shadowElevation = if (selected) LittleGeniusElevation.card else 0.dp,
                modifier = chipModifier
                    .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                    .testTag("table_mode_${mode.id}")
            ) {
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = mode.label,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontSize = if (windowInfo.isSmallPhone) 13.sp else 14.sp
                        ),
                        color = if (selected) colors.contrastContentOn(tableAccent) else colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        }

        if (windowInfo.isUltraCompact) {
            Column(
                verticalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 4.dp)
            ) {
                TableMode.entries.forEach { mode ->
                    TableModeTabChip(mode = mode, chipModifier = Modifier.fillMaxWidth())
                }
            }
        } else {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = windowInfo.maxReadableWidth)
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 4.dp)
                    .align(Alignment.CenterHorizontally)
            ) {
                TableMode.entries.forEach { mode ->
                    TableModeTabChip(mode = mode, chipModifier = Modifier.weight(1f))
                }
            }
        }

        // Table Number Selector Strip (1 to 10)
        LazyRow(
            state = tableRowState,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            contentPadding = PaddingValues(horizontal = windowInfo.horizontalPadding, vertical = 6.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = windowInfo.maxReadableWidth)
                .align(Alignment.CenterHorizontally)
        ) {
            itemsIndexed(tables) { idx, config ->
                val selected = idx == tableIndex
                val chipAccent = colors.flashcardAccent(config.accentColor)
                Surface(
                    onClick = {
                        isAutoPlayingTable = false
                        audioEngine.playTap()
                        celebrateBurst = false
                        tableIndex = idx
                    },
                    shape = CircleShape,
                    color = if (selected) chipAccent else colors.surface,
                    border = BorderStroke(1.5.dp, if (selected) chipAccent else colors.outline),
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("table_chip_${config.tableNumber}")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(
                            text = "${config.tableNumber}×",
                            style = MaterialTheme.typography.titleMedium,
                            color = if (selected) colors.contrastContentOn(chipAccent) else colors.textPrimary
                        )
                    }
                }
            }
        }

        Box(modifier = if (scrollChrome) Modifier.fillMaxWidth() else Modifier.weight(1f)) {
            Column(
                modifier = (if (scrollChrome) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                }).padding(horizontal = windowInfo.horizontalPadding, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 8.dp else 12.dp)
            ) {
                val activeFact = facts[activeStepIndex.coerceIn(0, facts.lastIndex)]
                val bannerText = when (activeMode) {
                    TableMode.LEARN -> "Table of ${currentTable.tableNumber}: ${activeFact.multiplicand} groups of ${activeFact.multiplier} = ${activeFact.product}!"
                    TableMode.MATCH -> matchFeedback ?: "Tap a ${currentTable.tableNumber}× card, then tap its matching answer!"
                    TableMode.QUIZ -> quizFeedback ?: "Count the ${currentTable.objectPlural.lowercase()} to solve the puzzle!"
                }
                val bannerMood = when {
                    celebrateBurst || quizSolved -> MascotMood.CELEBRATING
                    matchFeedback != null || quizFeedback != null -> MascotMood.ENCOURAGING
                    activeMode == TableMode.LEARN -> MascotMood.HAPPY_JUMP
                    else -> MascotMood.THINKING
                }

                MascotSpeechBanner(
                    message = bannerText,
                    mood = bannerMood,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        when (activeMode) {
                            TableMode.LEARN -> audioEngine.speakEnglish("${activeFact.spokenEnglish}! ${activeFact.multiplicand} groups of ${activeFact.multiplier} ${currentTable.objectPlural}!")
                            TableMode.MATCH -> audioEngine.speakEnglish("Tap a multiplication card and match it with the right number!")
                            TableMode.QUIZ -> {
                                val q = quizQuestions.getOrNull(quizIndex)
                                if (q != null) audioEngine.speakEnglish("What is ${q.fact.multiplier} times ${q.fact.multiplicand}?")
                            }
                        }
                    },
                    modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
                )

                when (activeMode) {
                    TableMode.LEARN -> {
                        val visualSpotlight: @Composable (Modifier) -> Unit = { mod ->
                            RepeatedCountingCard(
                                table = currentTable,
                                fact = activeFact,
                                tableAccent = tableAccent,
                                cardFill = tableFill,
                                isAutoPlaying = isAutoPlayingTable,
                                isSmallPhone = windowInfo.isSmallPhone,
                                onToggleAutoPlay = {
                                    audioEngine.playTap()
                                    if (isAutoPlayingTable) {
                                        isAutoPlayingTable = false
                                        audioEngine.stopSpeaking()
                                    } else {
                                        if (activeStepIndex >= facts.lastIndex) activeStepIndex = 0
                                        isAutoPlayingTable = true
                                    }
                                },
                                onSpeakFact = {
                                    isAutoPlayingTable = false
                                    audioEngine.playTap()
                                    audioEngine.speakEnglish(activeFact.spokenEnglish)
                                },
                                modifier = mod
                            )
                        }

                        val tableRowsCard: @Composable (Modifier) -> Unit = { mod ->
                            TableGridRowsCard(
                                facts = facts,
                                activeStepIndex = activeStepIndex,
                                tableAccent = tableAccent,
                                isSmallPhone = windowInfo.isSmallPhone,
                                onFactClick = { idx, fact ->
                                    isAutoPlayingTable = false
                                    activeStepIndex = idx
                                    audioEngine.playTap()
                                    audioEngine.speakEnglish(fact.spokenEnglish)
                                },
                                modifier = mod
                            )
                        }

                        if (windowInfo.useTwoPane) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = windowInfo.maxReadableWidth),
                                horizontalArrangement = Arrangement.spacedBy(16.dp),
                                verticalAlignment = Alignment.Top
                            ) {
                                visualSpotlight(Modifier.weight(1f))
                                tableRowsCard(Modifier.weight(1.05f))
                            }
                        } else {
                            visualSpotlight(
                                Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = windowInfo.maxReadableWidth)
                            )
                            tableRowsCard(
                                Modifier
                                    .fillMaxWidth()
                                    .widthIn(max = windowInfo.maxReadableWidth)
                            )
                        }
                    }

                    TableMode.MATCH -> {
                        TableMatchActivityCard(
                            table = currentTable,
                            pairs = matchPairs,
                            selectedFactKey = selectedFactKey,
                            matchedKeys = matchedKeys,
                            tableAccent = tableAccent,
                            cardFill = tableFill,
                            onSelectFact = { key ->
                                if (key !in matchedKeys) {
                                    audioEngine.playTap()
                                    selectedFactKey = key
                                    val fact = matchPairs.leftFacts.firstOrNull { it.multiplicand == key }
                                    if (fact != null) audioEngine.speakEnglish(fact.expressionText)
                                }
                            },
                            onSelectProduct = { productFact ->
                                val pickedLeft = selectedFactKey
                                if (pickedLeft == null) {
                                    audioEngine.playGentleHint()
                                    matchFeedback = "First tap a ${currentTable.tableNumber}× card on the left!"
                                } else if (productFact.multiplicand == pickedLeft) {
                                    val updated = matchedKeys + pickedLeft
                                    matchedKeys = updated
                                    selectedFactKey = null
                                    audioEngine.playStar()
                                    audioEngine.speakEnglish("${productFact.spokenEnglish}! Yay!")
                                    onEarnStar("${currentTable.id}_match", LearningCategory.MULTIPLICATION_TABLES, 2)
                                    if (updated.size == matchPairs.leftFacts.size) {
                                        celebrateBurst = true
                                        matchFeedback = "All pairs matched! Super job!"
                                        audioEngine.playCelebrate()
                                    } else {
                                        matchFeedback = "Great match! ${productFact.equationText}"
                                    }
                                } else {
                                    audioEngine.playGentleHint()
                                    matchFeedback = "Oops! Try another answer for ${currentTable.tableNumber} × $pickedLeft!"
                                    audioEngine.speakEnglish("Try another number!")
                                }
                            },
                            onResetRound = {
                                audioEngine.playTap()
                                celebrateBurst = false
                                matchPairs = buildMatchRound(facts)
                                selectedFactKey = null
                                matchedKeys = emptySet()
                                matchFeedback = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = windowInfo.maxReadableWidth)
                        )
                    }

                    TableMode.QUIZ -> {
                        val currentQ = quizQuestions[quizIndex % quizQuestions.size]
                        TableQuizCard(
                            table = currentTable,
                            question = currentQ,
                            tableAccent = tableAccent,
                            cardFill = tableFill,
                            solved = quizSolved,
                            hintedValues = quizHintValues,
                            useTwoPane = windowInfo.useTwoPane,
                            onOptionClick = { value ->
                                if (!quizSolved) {
                                    if (value == currentQ.fact.product) {
                                        quizSolved = true
                                        celebrateBurst = true
                                        quizFeedback = "Yay! ${currentQ.fact.equationText}!"
                                        audioEngine.playStar()
                                        audioEngine.speakEnglish("Correct! ${currentQ.fact.spokenEnglish}!")
                                        onEarnStar("${currentTable.id}_quiz", LearningCategory.MULTIPLICATION_TABLES, 2)
                                        scope.launch {
                                            delay(1500L)
                                            celebrateBurst = false
                                            quizSolved = false
                                            quizHintValues = emptySet()
                                            quizFeedback = null
                                            if (quizIndex + 1 >= quizQuestions.size) {
                                                quizQuestions = buildTableQuizRound(currentTable)
                                                quizIndex = 0
                                            } else {
                                                quizIndex++
                                            }
                                        }
                                    } else {
                                        audioEngine.playGentleHint()
                                        quizHintValues = quizHintValues + value
                                        quizFeedback = "Try counting the ${currentQ.fact.multiplicand} groups of ${currentQ.fact.multiplier}!"
                                        audioEngine.speakEnglish("Try again! Count all the ${currentTable.objectPlural.lowercase()}!")
                                    }
                                }
                            },
                            onNewQuiz = {
                                audioEngine.playTap()
                                celebrateBurst = false
                                quizQuestions = buildTableQuizRound(currentTable)
                                quizIndex = 0
                                quizSolved = false
                                quizHintValues = emptySet()
                                quizFeedback = null
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .widthIn(max = windowInfo.maxReadableWidth)
                        )
                    }
                }
            }

            ConfettiAndStarsBurst(
                active = celebrateBurst,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (activeMode == TableMode.LEARN) {
            FlashcardControlsBar(
                onPrevious = {
                    isAutoPlayingTable = false
                    audioEngine.playNext()
                    tableIndex = if (tableIndex == 0) tables.lastIndex else tableIndex - 1
                },
                onRepeat = {
                    isAutoPlayingTable = false
                    val fact = facts[activeStepIndex.coerceIn(0, facts.lastIndex)]
                    audioEngine.playTap()
                    audioEngine.speakEnglish("Table of ${currentTable.tableNumber}! ${fact.spokenEnglish}")
                },
                onNext = {
                    isAutoPlayingTable = false
                    audioEngine.playNext()
                    tableIndex = if (tableIndex == tables.lastIndex) 0 else tableIndex + 1
                },
                accentColor = tableAccent,
                isSpeaking = isSpeaking
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RepeatedCountingCard(
    table: MultiplicationTableConfig,
    fact: MultiplicationFact,
    tableAccent: Color,
    cardFill: Color,
    isAutoPlaying: Boolean,
    isSmallPhone: Boolean,
    onToggleAutoPlay: () -> Unit,
    onSpeakFact: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, tableAccent.copy(alpha = 0.48f)),
        shadowElevation = LittleGeniusElevation.floating,
        modifier = modifier.testTag("table_spotlight_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(cardFill)
                .padding(if (isSmallPhone) 14.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = colors.surface.copy(alpha = 0.9f)
                ) {
                    Text(
                        text = "Table of ${table.tableNumber}",
                        style = MaterialTheme.typography.titleMedium,
                        color = tableAccent,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
                FilledTonalButton(
                    onClick = onToggleAutoPlay,
                    modifier = Modifier
                        .heightIn(min = 48.dp)
                        .testTag("table_autoplay_button")
                ) {
                    Icon(
                        imageVector = if (isAutoPlaying) Icons.Rounded.Stop else Icons.Rounded.PlayArrow,
                        contentDescription = if (isAutoPlaying) "Stop reading table" else "Read table aloud"
                    )
                    Spacer(Modifier.width(4.dp))
                    Text(if (isAutoPlaying) "Stop" else "Read All")
                }
            }

            Surface(
                onClick = onSpeakFact,
                shape = RoundedCornerShape(LittleGeniusRadii.card),
                color = colors.surface,
                border = BorderStroke(1.5.dp, tableAccent.copy(alpha = 0.45f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("table_active_equation")
            ) {
                AnimatedContent(targetState = fact, label = "table_fact_anim") { currentFact ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 16.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = currentFact.equationText,
                            style = MaterialTheme.typography.displayMedium.copy(
                                fontSize = if (isSmallPhone) 32.sp else 38.sp
                            ),
                            color = tableAccent,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(Modifier.width(12.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Speak equation",
                            tint = tableAccent,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                }
            }

            // Repeated Counting Explanation with Visual Toy Groups
            Surface(
                shape = RoundedCornerShape(LittleGeniusRadii.card),
                color = colors.surface.copy(alpha = 0.92f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    val repeatedSum = (1..fact.multiplicand).joinToString(" + ") { fact.multiplier.toString() }
                    Text(
                        text = if (fact.multiplicand <= 5) {
                            "Repeated Counting: $repeatedSum = ${fact.product}"
                        } else {
                            "${fact.multiplicand} groups of ${fact.multiplier} ${table.objectPlural} = ${fact.product}"
                        },
                        style = MaterialTheme.typography.bodyLarge,
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    // Render visual groups (caps tiny icons per group at 5 with "+N" badge if huge)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val groupsToShow = fact.multiplicand.coerceAtMost(6)
                        for (g in 1..groupsToShow) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = cardFill,
                                border = BorderStroke(1.dp, tableAccent.copy(alpha = 0.4f))
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 6.dp, vertical = 5.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(2.dp)
                                ) {
                                    val itemsPerGroup = fact.multiplier.coerceAtMost(4)
                                    for (i in 1..itemsPerGroup) {
                                        CartoonIllustration(
                                            illustrationKey = table.visualIllustrationKey,
                                            accentColor = tableAccent,
                                            animateSubject = false,
                                            modifier = Modifier.size(22.dp)
                                        )
                                    }
                                    if (fact.multiplier > 4) {
                                        Text(
                                            text = "×${fact.multiplier}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = tableAccent,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                        if (fact.multiplicand > 6) {
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = colors.highlightContainer
                            ) {
                                Text(
                                    text = "+${fact.multiplicand - 6} more groups",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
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
private fun TableGridRowsCard(
    facts: List<MultiplicationFact>,
    activeStepIndex: Int,
    tableAccent: Color,
    isSmallPhone: Boolean,
    onFactClick: (Int, MultiplicationFact) -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val rowAccentPool = listOf(
        colors.primary,
        colors.secondary,
        colors.tertiary,
        colors.info,
        colors.highlight
    )
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.outline),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text(
                text = "Tap any step to hear & count",
                style = MaterialTheme.typography.titleMedium,
                color = colors.textSecondary,
                modifier = Modifier.padding(horizontal = 4.dp)
            )
            facts.chunked(2).forEachIndexed { rowIdx, pair ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    pair.forEach { fact ->
                        val stepIdx = fact.multiplicand - 1
                        val isActive = stepIdx == activeStepIndex
                        val pillAccent = rowAccentPool[stepIdx % rowAccentPool.size]
                        Surface(
                            onClick = { onFactClick(stepIdx, fact) },
                            shape = RoundedCornerShape(16.dp),
                            color = if (isActive) tableAccent else colors.surfaceElevated,
                            border = BorderStroke(
                                width = if (isActive) 2.dp else 1.5.dp,
                                color = if (isActive) tableAccent else pillAccent.copy(alpha = 0.4f)
                            ),
                            shadowElevation = if (isActive) LittleGeniusElevation.card else 0.dp,
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                                .heightIn(min = 54.dp)
                                .testTag("table_row_${fact.multiplicand}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = fact.equationText,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontFamily = FredokaFontFamily,
                                        fontSize = if (isSmallPhone) 16.sp else 18.sp
                                    ),
                                    color = if (isActive) colors.contrastContentOn(tableAccent) else colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Speak ${fact.equationText}",
                                    tint = if (isActive) colors.contrastContentOn(tableAccent) else pillAccent,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                    if (pair.size < 2) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

private data class MatchRound(
    val leftFacts: List<MultiplicationFact>,
    val rightShuffled: List<MultiplicationFact>
)

private fun buildMatchRound(facts: List<MultiplicationFact>): MatchRound {
    val picked = facts.shuffled().take(4).sortedBy { it.multiplicand }
    return MatchRound(
        leftFacts = picked,
        rightShuffled = picked.shuffled()
    )
}

@Composable
private fun TableMatchActivityCard(
    table: MultiplicationTableConfig,
    pairs: MatchRound,
    selectedFactKey: Int?,
    matchedKeys: Set<Int>,
    tableAccent: Color,
    cardFill: Color,
    onSelectFact: (Int) -> Unit,
    onSelectProduct: (MultiplicationFact) -> Unit,
    onResetRound: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, tableAccent.copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier.testTag("table_match_card")
    ) {
        Column(
            modifier = Modifier
                .background(cardFill.copy(alpha = 0.4f))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "Match Table of ${table.tableNumber}",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pairs.leftFacts.forEach { fact ->
                        val isMatched = fact.multiplicand in matchedKeys
                        val isSelected = selectedFactKey == fact.multiplicand
                        Surface(
                            onClick = { onSelectFact(fact.multiplicand) },
                            shape = RoundedCornerShape(LittleGeniusRadii.button),
                            color = when {
                                isMatched -> colors.successContainer
                                isSelected -> tableAccent
                                else -> colors.surface
                            },
                            border = BorderStroke(
                                2.dp,
                                when {
                                    isMatched -> colors.success
                                    isSelected -> tableAccent
                                    else -> colors.outline
                                }
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .testTag("match_left_${fact.multiplicand}")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Text(
                                    text = fact.expressionText,
                                    style = MaterialTheme.typography.titleLarge,
                                    color = if (isSelected && !isMatched) {
                                        colors.contrastContentOn(tableAccent)
                                    } else {
                                        colors.textPrimary
                                    },
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    pairs.rightShuffled.forEach { fact ->
                        val isMatched = fact.multiplicand in matchedKeys
                        Surface(
                            onClick = { onSelectProduct(fact) },
                            shape = RoundedCornerShape(LittleGeniusRadii.button),
                            color = if (isMatched) colors.successContainer else colors.surface,
                            border = BorderStroke(
                                2.dp,
                                if (isMatched) colors.success else tableAccent.copy(alpha = 0.45f)
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = 58.dp)
                                .testTag("match_right_${fact.product}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.Center
                            ) {
                                Text(
                                    text = fact.product.toString(),
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                if (isMatched) {
                                    Spacer(Modifier.width(6.dp))
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Matched",
                                        tint = colors.success,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            OutlinedButton(
                onClick = onResetRound,
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Play New Match")
            }
        }
    }
}

private data class TableQuizQuestion(
    val fact: MultiplicationFact,
    val options: List<Int>
)

private fun buildTableQuizRound(table: MultiplicationTableConfig): List<TableQuizQuestion> {
    val pool = table.facts.shuffled().take(5)
    return pool.map { target ->
        val distractors = table.facts
            .map { it.product }
            .filter { it != target.product }
            .shuffled()
            .take(2)
        TableQuizQuestion(
            fact = target,
            options = (listOf(target.product) + distractors).distinct().shuffled()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TableQuizCard(
    table: MultiplicationTableConfig,
    question: TableQuizQuestion,
    tableAccent: Color,
    cardFill: Color,
    solved: Boolean,
    hintedValues: Set<Int>,
    useTwoPane: Boolean,
    onOptionClick: (Int) -> Unit,
    onNewQuiz: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, tableAccent.copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier.testTag("table_quiz_card")
    ) {
        val promptBlock: @Composable (Modifier) -> Unit = { mod ->
            Column(
                modifier = mod
                    .background(cardFill, RoundedCornerShape(LittleGeniusRadii.card))
                    .padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "${question.fact.expressionText} = ?",
                    style = MaterialTheme.typography.displayMedium,
                    color = tableAccent,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${question.fact.multiplicand} groups of ${question.fact.multiplier} ${table.objectPlural}",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val groups = question.fact.multiplicand.coerceAtMost(5)
                    for (g in 1..groups) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.surface
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 4.dp),
                                horizontalArrangement = Arrangement.spacedBy(2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                val count = question.fact.multiplier.coerceAtMost(4)
                                for (i in 1..count) {
                                    CartoonIllustration(
                                        illustrationKey = table.visualIllustrationKey,
                                        accentColor = tableAccent,
                                        animateSubject = false,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                if (question.fact.multiplier > 4) {
                                    Text(
                                        text = "×${question.fact.multiplier}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = tableAccent
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        val optionsBlock: @Composable (Modifier) -> Unit = { mod ->
            Column(
                modifier = mod,
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                question.options.forEach { value ->
                    val isCorrect = solved && value == question.fact.product
                    val isHinted = value in hintedValues
                    Surface(
                        onClick = { onOptionClick(value) },
                        shape = RoundedCornerShape(LittleGeniusRadii.button),
                        color = when {
                            isCorrect -> colors.successContainer
                            isHinted -> colors.surfaceVariant
                            else -> colors.surfaceElevated
                        },
                        border = BorderStroke(
                            2.dp,
                            if (isCorrect) colors.success else tableAccent.copy(alpha = 0.5f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 60.dp)
                            .testTag("table_quiz_option_$value")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 18.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = value.toString(),
                                style = MaterialTheme.typography.headlineMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            if (isCorrect) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Correct",
                                    tint = colors.success
                                )
                            }
                        }
                    }
                }
                OutlinedButton(
                    onClick = onNewQuiz,
                    modifier = Modifier.heightIn(min = 48.dp)
                ) {
                    Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("New Quiz Set")
                }
            }
        }

        if (useTwoPane) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                promptBlock(Modifier.weight(1f))
                optionsBlock(Modifier.weight(1f))
            }
        } else {
            Column(
                modifier = Modifier.padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                promptBlock(Modifier.fillMaxWidth())
                optionsBlock(Modifier.fillMaxWidth())
            }
        }
    }
}
