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
import androidx.compose.material.icons.rounded.Calculate
import androidx.compose.material.icons.rounded.Refresh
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
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.MathsObjectProblem
import com.example.domain.model.MathsTopicTab
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private fun hindiMathSpokenPhrase(problem: MathsObjectProblem): String =
    problem.hindiTitle
        .replace("+", " और ")
        .replace("−", " में से घटाओ ")
        .replace("-", " में से घटाओ ")
        .replace("= ?", ", कितने हुए?")
        .replace("?", "")
        .replace(Regex("\\s+"), " ")
        .trim()

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MathsOperationsScreen(
    starsCount: Int,
    voiceEnabled: Boolean,
    autoSpeakOnCard: Boolean,
    audioEngine: AudioEngine,
    onModuleVisited: (LearningCategory) -> Unit,
    onCardViewed: (String, LearningCategory, String, Int) -> Unit,
    onQuizAttempt: (String, LearningCategory, Boolean) -> Unit,
    onActivityCompleted: (LearningCategory) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var activeTab by remember { mutableStateOf(MathsTopicTab.RECOGNITION) }
    var recognitionNumIndex by remember { mutableIntStateOf(0) }
    var problemIndex by remember(activeTab) { mutableIntStateOf(0) }
    var celebrate by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("Let's explore 0 to 20, counting, adding & taking away!") }
    var mascotMood by remember { mutableStateOf(MascotMood.HAPPY_JUMP) }

    val tabProblems = remember(activeTab) {
        AdvancedCurriculumCatalog.mathsOperationProblems.filter { it.topic == activeTab }
    }
    val currentProblem = tabProblems.getOrNull(problemIndex.coerceIn(0, maxOf(0, tabProblems.lastIndex)))
    val currentNumberValue = AdvancedCurriculumCatalog.mathsRecognitionRange[recognitionNumIndex]

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.MATHS_OPERATIONS)
    }

    DisposableEffect(Unit) {
        onDispose { audioEngine.stopSpeaking() }
    }

    LaunchedEffect(activeTab, recognitionNumIndex, problemIndex) {
        if (activeTab == MathsTopicTab.RECOGNITION) {
            onCardViewed("math_rec_$currentNumberValue", LearningCategory.MATHS_OPERATIONS, "Number $currentNumberValue", recognitionNumIndex)
            mascotMessage = "This is number $currentNumberValue! Tap objects below to count!"
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish("Number $currentNumberValue")
            }
        } else if (currentProblem != null) {
            onCardViewed(currentProblem.id, LearningCategory.MATHS_OPERATIONS, currentProblem.title, problemIndex)
            mascotMessage = currentProblem.title
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish(currentProblem.spokenEnglish)
            }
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
                title = "Maths & Numbers",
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
                    itemsIndexed(MathsTopicTab.entries) { _, tab ->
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
                                .testTag("maths_tab_${tab.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = tab.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colors.onPrimary else colors.textPrimary,
                                    textAlign = TextAlign.Center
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
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 10.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                MascotSpeechBanner(
                    message = mascotMessage,
                    mood = if (celebrate) MascotMood.CELEBRATING else mascotMood,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(mascotMessage)
                    }
                )

                when (activeTab) {
                    MathsTopicTab.RECOGNITION -> {
                        val numberCard = CurriculumCatalog.numbers.firstOrNull { it.value == currentNumberValue }
                        val illustrationKey = numberCard?.illustrationKey ?: "star"
                        val cardAccent = colors.flashcardAccent(numberCard?.accentColor ?: colors.primary)
                        val cardTint = colors.flashcardTint(numberCard?.cardColor ?: colors.primaryContainer, cardAccent)

                        Surface(
                            shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                            color = colors.surface,
                            border = BorderStroke(2.dp, cardAccent.copy(alpha = 0.5f)),
                            shadowElevation = LittleGeniusElevation.card,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(cardTint)
                                    .padding(18.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = currentNumberValue.toString(),
                                    style = MaterialTheme.typography.displayLarge.copy(fontSize = 68.sp),
                                    color = cardAccent,
                                    fontWeight = FontWeight.ExtraBold
                                )
                                Text(
                                    text = if (currentNumberValue == 0) "Zero · शून्य (Empty basket!)"
                                    else "${numberCard?.englishWord.orEmpty()} · ${numberCard?.hindiNumeral.orEmpty()} (${numberCard?.hindiWord.orEmpty()})",
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = DevanagariFontFamily,
                                        lineHeight = 32.sp
                                    ),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                val fontScale = LocalDensity.current.fontScale
                                BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                    val stackLangBtns = maxWidth < 290.dp || fontScale > 1.2f
                                    val engBtn: @Composable (Modifier) -> Unit = { m ->
                                        FilledTonalButton(
                                            onClick = {
                                                audioEngine.playTap()
                                                audioEngine.speakEnglish(if (currentNumberValue == 0) "Zero! Zero means none." else "$currentNumberValue! ${numberCard?.englishWord.orEmpty()}")
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                            modifier = m.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Speak number in English", tint = cardAccent, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text("English", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                        }
                                    }
                                    val hindiBtn: @Composable (Modifier) -> Unit = { m ->
                                        FilledTonalButton(
                                            onClick = {
                                                audioEngine.playTap()
                                                val hindiSpeech = if (currentNumberValue == 0) {
                                                    "शून्य! शून्य मतलब कुछ नहीं!"
                                                } else {
                                                    "${numberCard?.hindiWord.orEmpty()}! गिनती ${numberCard?.hindiWord.orEmpty()}!"
                                                }
                                                audioEngine.speakHindiAlwaysIfVoiceOn(hindiSpeech)
                                            },
                                            contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                            modifier = m.heightIn(min = 48.dp)
                                        ) {
                                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "हिन्दी सुनें", tint = colors.secondary, modifier = Modifier.size(18.dp))
                                            Spacer(Modifier.width(6.dp))
                                            Text(
                                                text = "हिन्दी सुनें",
                                                style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariFontFamily),
                                                maxLines = 1,
                                                softWrap = false,
                                                overflow = TextOverflow.Ellipsis
                                            )
                                        }
                                    }
                                    if (stackLangBtns) {
                                        Column(
                                            modifier = Modifier.fillMaxWidth(),
                                            verticalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            engBtn(Modifier.fillMaxWidth())
                                            hindiBtn(Modifier.fillMaxWidth())
                                        }
                                    } else {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            engBtn(Modifier.weight(1f))
                                            hindiBtn(Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }

                        if (currentNumberValue in 1..10) {
                            ReusableNumberCountingBoard(
                                category = LearningCategory.MATHS_OPERATIONS,
                                targetCount = currentNumberValue,
                                illustrationKey = illustrationKey,
                                title = "Count $currentNumberValue ${numberCard?.objectPlural ?: "Stars"}!",
                                accentColor = cardAccent,
                                audioEngine = audioEngine,
                                onSolved = {
                                    celebrate = true
                                    onQuizAttempt("math_rec_$currentNumberValue", LearningCategory.MATHS_OPERATIONS, true)
                                    onActivityCompleted(LearningCategory.MATHS_OPERATIONS)
                                    scope.launch {
                                        delay(1400L)
                                        celebrate = false
                                    }
                                },
                                testTagPrefix = "maths_rec_$currentNumberValue"
                            )
                        }

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            AdvancedCurriculumCatalog.mathsRecognitionRange.forEachIndexed { idx, value ->
                                val selected = idx == recognitionNumIndex
                                Surface(
                                    onClick = {
                                        audioEngine.playTap()
                                        recognitionNumIndex = idx
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) colors.primary else colors.surface,
                                    border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                                    modifier = Modifier
                                        .sizeIn(minWidth = 48.dp, minHeight = 48.dp)
                                        .testTag("maths_num_chip_$value")
                                ) {
                                    Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 10.dp)) {
                                        Text(
                                            text = value.toString(),
                                            style = MaterialTheme.typography.titleMedium,
                                            color = if (selected) colors.onPrimary else colors.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    MathsTopicTab.COUNTING -> {
                        val problem = currentProblem ?: tabProblems.first()
                        ReusableNumberCountingBoard(
                            category = LearningCategory.MATHS_OPERATIONS,
                            targetCount = problem.answerValue,
                            illustrationKey = problem.illustrationKey,
                            title = "${problem.title} (${problem.hindiTitle})",
                            accentColor = problem.accentColor,
                            audioEngine = audioEngine,
                            onSolved = {
                                celebrate = true
                                onQuizAttempt(problem.id, LearningCategory.MATHS_OPERATIONS, true)
                                onActivityCompleted(LearningCategory.MATHS_OPERATIONS)
                                scope.launch {
                                    delay(1400L)
                                    celebrate = false
                                    problemIndex = (problemIndex + 1) % tabProblems.size
                                }
                            },
                            testTagPrefix = "maths_count"
                        )
                    }

                    else -> {
                        val problem = currentProblem ?: tabProblems.first()
                        VisualMathOperationBoard(
                            problem = problem,
                            audioEngine = audioEngine,
                            onCorrect = {
                                celebrate = true
                                mascotMood = MascotMood.CELEBRATING
                                mascotMessage = "Super Maths! ${problem.equationLabel}!"
                                onQuizAttempt(problem.id, LearningCategory.MATHS_OPERATIONS, true)
                                onActivityCompleted(LearningCategory.MATHS_OPERATIONS)
                                scope.launch {
                                    delay(1500L)
                                    celebrate = false
                                    mascotMood = MascotMood.HAPPY_JUMP
                                    problemIndex = (problemIndex + 1) % tabProblems.size
                                }
                            },
                            onGentleHint = {
                                mascotMood = MascotMood.ENCOURAGING
                                mascotMessage = "Let's count the pictures slowly together!"
                                onQuizAttempt(problem.id, LearningCategory.MATHS_OPERATIONS, false)
                            }
                        )
                    }
                }

                if (activeTab != MathsTopicTab.RECOGNITION && tabProblems.isNotEmpty()) {
                    val fontScale = LocalDensity.current.fontScale
                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                        val stackNavBtns = maxWidth < 300.dp || fontScale > 1.2f
                        val prevBtn: @Composable (Modifier) -> Unit = { m ->
                            OutlinedButton(
                                onClick = {
                                    audioEngine.playNext()
                                    problemIndex = if (problemIndex > 0) problemIndex - 1 else tabProblems.lastIndex
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = m.heightIn(min = 48.dp)
                            ) {
                                Text("← Previous", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                            }
                        }
                        val nextBtn: @Composable (Modifier) -> Unit = { m ->
                            FilledTonalButton(
                                onClick = {
                                    audioEngine.playNext()
                                    problemIndex = (problemIndex + 1) % tabProblems.size
                                },
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                modifier = m.heightIn(min = 48.dp)
                            ) {
                                Text("Next Puzzle →", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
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

                Spacer(Modifier.height(12.dp))
            }
        }

        ConfettiAndStarsBurst(
            active = celebrate,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun VisualMathOperationBoard(
    problem: MathsObjectProblem,
    audioEngine: AudioEngine,
    onCorrect: () -> Unit,
    onGentleHint: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val accent = colors.flashcardAccent(problem.accentColor)
    val fill = colors.flashcardTint(problem.cardColor, problem.accentColor)
    var solved by remember(problem.id) { mutableStateOf(false) }

    val answerOptions: List<String> = remember(problem.id) {
        if (problem.topic == MathsTopicTab.COMPARISON) {
            listOf(">", "<", "=")
        } else {
            val base = problem.answerValue
            val nums = linkedSetOf(base)
            if (base > 1) nums += base - 1 else nums += base + 2
            nums += base + 1
            nums.shuffled().map { it.toString() }
        }
    }
    val expectedLabel = if (problem.topic == MathsTopicTab.COMPARISON) problem.comparisonSymbol else problem.answerValue.toString()

    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, accent.copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("maths_op_board_${problem.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(fill)
                .padding(if (windowInfo.isUltraCompact) 12.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Rounded.Calculate, contentDescription = null, tint = accent)
                Text(
                    text = problem.title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            Surface(
                onClick = {
                    audioEngine.playTap()
                    audioEngine.speakHindiAlwaysIfVoiceOn(hindiMathSpokenPhrase(problem))
                },
                shape = RoundedCornerShape(50),
                color = colors.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.25.dp, accent.copy(alpha = 0.45f)),
                modifier = Modifier.heightIn(min = 48.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "हिन्दी सुनें",
                        tint = colors.secondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = problem.hindiTitle,
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontFamily = DevanagariFontFamily,
                            lineHeight = 26.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }

            // Visual representation per topic
            when (problem.topic) {
                MathsTopicTab.ADDITION, MathsTopicTab.COMPARISON -> {
                    val opLabel = if (problem.topic == MathsTopicTab.ADDITION) "+" else "vs"
                    if (windowInfo.isUltraCompact) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ObjectGroupBox(
                                count = problem.leftCount,
                                illustrationKey = problem.illustrationKey,
                                accent = accent,
                                modifier = Modifier.fillMaxWidth()
                            )
                            Surface(shape = RoundedCornerShape(50), color = colors.surface) {
                                Text(
                                    text = opLabel,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            ObjectGroupBox(
                                count = problem.rightCount,
                                illustrationKey = problem.illustrationKey,
                                accent = accent,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ObjectGroupBox(
                                count = problem.leftCount,
                                illustrationKey = problem.illustrationKey,
                                accent = accent,
                                modifier = Modifier.weight(1f)
                            )
                            Surface(shape = RoundedCornerShape(50), color = colors.surface) {
                                Text(
                                    text = opLabel,
                                    style = MaterialTheme.typography.headlineMedium,
                                    color = accent,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                )
                            }
                            ObjectGroupBox(
                                count = problem.rightCount,
                                illustrationKey = problem.illustrationKey,
                                accent = accent,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
                MathsTopicTab.SUBTRACTION -> {
                    Surface(
                        shape = RoundedCornerShape(18.dp),
                        color = colors.surface.copy(alpha = 0.8f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                            verticalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.padding(12.dp)
                        ) {
                            repeat(problem.leftCount) { idx ->
                                val takenAway = idx >= (problem.leftCount - problem.rightCount)
                                Box(contentAlignment = Alignment.Center) {
                                    CartoonIllustration(
                                        illustrationKey = problem.illustrationKey,
                                        accentColor = accent,
                                        animateSubject = false,
                                        modifier = Modifier.size(44.dp)
                                    )
                                    if (takenAway) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = colors.danger.copy(alpha = 0.85f)
                                        ) {
                                            Text(
                                                text = "−",
                                                style = MaterialTheme.typography.labelLarge,
                                                color = colors.contrastContentOn(colors.danger),
                                                modifier = Modifier.padding(horizontal = 6.dp)
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                MathsTopicTab.SEQUENCES -> {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        problem.sequenceValues.forEach { v ->
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = if (v == null) colors.highlightContainer else colors.surface,
                                border = BorderStroke(2.dp, if (v == null) colors.highlight else accent.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 58.dp)
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Text(
                                        text = v?.toString() ?: "?",
                                        style = MaterialTheme.typography.headlineMedium,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
                MathsTopicTab.GROUPS -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
                        verticalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        repeat(problem.leftCount) {
                            ObjectGroupBox(
                                count = problem.rightCount,
                                illustrationKey = problem.illustrationKey,
                                accent = accent,
                                modifier = Modifier.widthIn(min = 96.dp)
                            )
                        }
                    }
                }
                else -> {}
            }

            IconButton(
                onClick = {
                    audioEngine.playTap()
                    audioEngine.speakEnglish(problem.spokenEnglish)
                },
                modifier = Modifier.size(48.dp)
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear puzzle", tint = accent)
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                answerOptions.forEach { optionLabel ->
                    val isWinner = solved && optionLabel == expectedLabel
                    Surface(
                        onClick = {
                            if (!solved) {
                                if (optionLabel == expectedLabel) {
                                    solved = true
                                    audioEngine.playStar()
                                    audioEngine.speakEnglish("Awesome! ${problem.equationLabel}!")
                                    onCorrect()
                                } else {
                                    audioEngine.playGentleHint()
                                    audioEngine.speakEnglish("Good try! Count gently and try again!")
                                    onGentleHint()
                                }
                            }
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.button),
                        color = if (isWinner) colors.successContainer else colors.surface,
                        border = BorderStroke(2.dp, if (isWinner) colors.success else accent),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(56.dp))
                            .testTag("maths_answer_$optionLabel")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(
                                text = optionLabel,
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ObjectGroupBox(
    count: Int,
    illustrationKey: String,
    accent: androidx.compose.ui.graphics.Color,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = colors.surface.copy(alpha = 0.85f),
        border = BorderStroke(1.5.dp, accent.copy(alpha = 0.3f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(4.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                repeat(count) {
                    CartoonIllustration(
                        illustrationKey = illustrationKey,
                        accentColor = accent,
                        animateSubject = false,
                        modifier = Modifier.size(34.dp)
                    )
                }
            }
            Text(
                text = count.toString(),
                style = MaterialTheme.typography.titleLarge,
                color = accent,
                fontWeight = FontWeight.ExtraBold
            )
        }
    }
}
