package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.data.local.ItemProgressEntity
import com.example.domain.model.ActivityHabitGroup
import com.example.domain.model.DailyActivityHabitItem
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningStage
import com.example.domain.model.MascotMood
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class HabitPlayMode(val label: String) {
    SORT("Routine vs Good Habit"),
    MATCH("Memory Match")
}

@Composable
fun DailyActivitiesHabitsScreen(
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

    val activitiesOnly = CurriculumCatalog.dailyActivitiesOnly
    val habitsOnly = CurriculumCatalog.goodHabitsOnly
    val allItems = CurriculumCatalog.dailyActivitiesAndHabits

    var selectedGroup by remember { mutableStateOf(ActivityHabitGroup.DAILY_ACTIVITY) }
    val activeList = if (selectedGroup == ActivityHabitGroup.DAILY_ACTIVITY) activitiesOnly else habitsOnly

    var activeStage by remember { mutableStateOf(LearningStage.LEARN) }
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, activeList.lastIndex)) }
    var playMode by remember { mutableStateOf(HabitPlayMode.SORT) }

    var celebrateBurst by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("Every healthy routine makes us shine bright!") }
    var mascotMood by remember { mutableStateOf(MascotMood.HAPPY_JUMP) }

    var quizRoundKey by remember { mutableIntStateOf(0) }
    var sortRoundKey by remember { mutableIntStateOf(0) }
    var matchRoundKey by remember { mutableIntStateOf(0) }

    val activeItem = activeList[currentIndex.coerceIn(0, activeList.lastIndex)]
    val activeAccent = colors.flashcardAccent(activeItem.accentColor)
    val activeFill = colors.flashcardTint(activeItem.cardColor, activeItem.accentColor)

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.DAILY_ACTIVITIES_HABITS)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stopSpeaking()
        }
    }

    LaunchedEffect(activeStage, currentIndex, selectedGroup) {
        if (activeStage == LearningStage.LEARN || activeStage == LearningStage.LISTEN) {
            onCardViewed(
                activeItem.id,
                LearningCategory.DAILY_ACTIVITIES_HABITS,
                "${activeItem.englishTitle} – ${activeItem.hindiTitle}",
                currentIndex
            )
            mascotMessage = "${activeItem.englishTitle}! ${activeItem.simpleExplanation}"
            mascotMood = MascotMood.HAPPY_JUMP
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish(activeItem.spokenEnglish)
            }
        }
    }

    val quizPrompts = remember(quizRoundKey, colors) {
        buildDailyRoutineAndHabitQuizPrompts(activitiesOnly, habitsOnly, colors)
    }
    val sortItems = remember(sortRoundKey, colors) {
        allItems.shuffled().take(6).map { item ->
            ReusableSortItem(
                id = item.id,
                title = item.englishTitle,
                hindiTitle = item.hindiTitle,
                illustrationKey = item.illustrationKey,
                correctBucketId = item.group.name,
                spokenText = item.spokenEnglish,
                accentColor = colors.flashcardAccent(item.accentColor),
                cardColor = colors.flashcardTint(item.cardColor, item.accentColor)
            )
        }
    }
    val sortBuckets = remember(colors) {
        listOf(
            ReusableSortBucket(
                id = ActivityHabitGroup.DAILY_ACTIVITY.name,
                label = "Daily Routine",
                hindiLabel = "दिनचर्या",
                accentColor = colors.info,
                containerColor = colors.infoContainer
            ),
            ReusableSortBucket(
                id = ActivityHabitGroup.GOOD_HABIT.name,
                label = "Good Habit",
                hindiLabel = "अच्छी आदत",
                accentColor = colors.success,
                containerColor = colors.successContainer
            )
        )
    }
    val matchPairs = remember(matchRoundKey, colors) {
        allItems.shuffled().take(3).map { item ->
            ReusableMatchPair(
                id = item.id,
                promptLabel = "${item.englishTitle}\n${item.hindiTitle}",
                illustrationKey = item.illustrationKey,
                spokenLabel = item.englishTitle,
                accentColor = colors.flashcardAccent(item.accentColor),
                cardColor = colors.flashcardTint(item.cardColor, item.accentColor)
            )
        }
    }
    val revisionItems = remember(colors) {
        allItems.map { item ->
            ReusableRevisionItem(
                id = item.id,
                englishTitle = item.englishTitle,
                hindiTitle = item.hindiTitle,
                detailHint = item.simpleExplanation,
                illustrationKey = item.illustrationKey,
                spokenEnglish = item.spokenEnglish,
                spokenHindi = item.spokenHindi,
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
                title = "Activities & Habits",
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
                testTagPrefix = "habits",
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

                    if (activeStage == LearningStage.LEARN || activeStage == LearningStage.LISTEN) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            ActivityHabitGroup.entries.forEach { grp ->
                                FilterChip(
                                    selected = selectedGroup == grp,
                                    onClick = {
                                        audioEngine.playTap()
                                        selectedGroup = grp
                                        currentIndex = 0
                                    },
                                    label = { Text(grp.label) },
                                    modifier = Modifier
                                        .weight(1f)
                                        .heightIn(min = 48.dp)
                                        .testTag("habits_group_${grp.name.lowercase()}")
                                )
                            }
                        }
                    }

                    when (activeStage) {
                        LearningStage.LEARN -> {
                            // Sequence strip for daily routines or quick picker for habits
                            LazyRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(activeList) { index, item ->
                                    val selected = index == currentIndex
                                    val iAccent = colors.flashcardAccent(item.accentColor)
                                    val iFill = colors.flashcardTint(item.cardColor, item.accentColor)
                                    Surface(
                                        onClick = {
                                            audioEngine.playTap()
                                            currentIndex = index
                                        },
                                        shape = RoundedCornerShape(50),
                                        color = if (selected) iAccent else iFill,
                                        border = BorderStroke(1.5.dp, iAccent.copy(alpha = 0.5f)),
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Surface(
                                                shape = CircleShape,
                                                color = colors.surface.copy(alpha = 0.9f),
                                                modifier = Modifier.size(24.dp)
                                            ) {
                                                Box(contentAlignment = Alignment.Center) {
                                                    Text(
                                                        text = "${index + 1}",
                                                        style = MaterialTheme.typography.labelMedium,
                                                        color = iAccent,
                                                        fontWeight = FontWeight.Bold
                                                    )
                                                }
                                            }
                                            Text(
                                                text = item.englishTitle,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = if (selected) colors.contrastContentOn(iAccent) else colors.textPrimary
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedContent(targetState = activeItem, label = "habit_card") { item ->
                                val hAccent = colors.flashcardAccent(item.accentColor)
                                val hFill = colors.flashcardTint(item.cardColor, item.accentColor)
                                val btnContent = colors.contrastContentOn(hAccent)

                                Surface(
                                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                                    color = colors.surface,
                                    border = BorderStroke(2.dp, hAccent.copy(alpha = 0.48f)),
                                    shadowElevation = LittleGeniusElevation.floating,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("habit_flashcard_${item.id}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(hFill)
                                            .padding(if (windowInfo.isSmallPhone) 16.dp else 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = colors.surface.copy(alpha = 0.92f)
                                        ) {
                                            Text(
                                                text = if (item.group == ActivityHabitGroup.DAILY_ACTIVITY) {
                                                    "Daily Step ${item.sequenceOrder} of ${activitiesOnly.size}"
                                                } else {
                                                    "Kind & Good Habit #${item.sequenceOrder}"
                                                },
                                                style = MaterialTheme.typography.labelLarge,
                                                color = hAccent,
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                            )
                                        }

                                        CartoonIllustration(
                                            illustrationKey = item.illustrationKey,
                                            accentColor = hAccent,
                                            modifier = Modifier.size(if (windowInfo.isSmallPhone) 140.dp else 170.dp)
                                        )

                                        Text(
                                            text = item.englishTitle,
                                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 30.sp),
                                            color = colors.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = colors.surface.copy(alpha = 0.94f),
                                            border = BorderStroke(1.25.dp, hAccent.copy(alpha = 0.40f))
                                        ) {
                                            Text(
                                                text = item.hindiTitle,
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = DevanagariFontFamily,
                                                    fontSize = 22.sp,
                                                    lineHeight = 32.sp
                                                ),
                                                color = colors.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                            )
                                        }
                                        Text(
                                            text = item.simpleExplanation,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = colors.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(14.dp),
                                            color = colors.surface.copy(alpha = 0.90f),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Text(
                                                text = item.hindiExplanation,
                                                style = MaterialTheme.typography.bodyLarge.copy(
                                                    fontFamily = DevanagariFontFamily,
                                                    lineHeight = 24.sp
                                                ),
                                                color = colors.textPrimary.copy(alpha = 0.92f),
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                            )
                                        }

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                onClick = {
                                                    audioEngine.playTap()
                                                    audioEngine.speakEnglish(item.spokenEnglish)
                                                },
                                                shape = RoundedCornerShape(LittleGeniusRadii.button),
                                                color = hAccent,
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
                                                    audioEngine.speakHindiAlwaysIfVoiceOn(item.spokenHindi)
                                                },
                                                shape = RoundedCornerShape(LittleGeniusRadii.button),
                                                color = colors.surface,
                                                border = BorderStroke(1.5.dp, hAccent),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 50.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear Hindi", tint = hAccent)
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
                                englishTitle = activeItem.englishTitle,
                                hindiTitle = activeItem.hindiTitle,
                                subtitle = activeItem.simpleExplanation,
                                illustrationKey = activeItem.illustrationKey,
                                spokenEnglish = activeItem.spokenEnglish,
                                spokenHindi = activeItem.spokenHindi,
                                cardAccent = activeAccent,
                                cardFill = activeFill,
                                audioEngine = audioEngine,
                                isSpeaking = isSpeaking,
                                onNextItem = { currentIndex = (currentIndex + 1) % activeList.size },
                                onPreviousItem = { currentIndex = if (currentIndex == 0) activeList.lastIndex else currentIndex - 1 },
                                testTagPrefix = "habits"
                            )
                        }

                        LearningStage.IDENTIFY -> {
                            ReusableQuizBoard(
                                category = LearningCategory.DAILY_ACTIVITIES_HABITS,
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
                                testTagPrefix = "habits"
                            )
                        }

                        LearningStage.PLAY -> {
                            val minTouch = windowInfo.minTouchTarget.coerceAtLeast(48.dp)
                            val modeChip: @Composable (HabitPlayMode, Modifier) -> Unit = { mode, chipModifier ->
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
                                    HabitPlayMode.entries.forEach { mode ->
                                        modeChip(mode, Modifier.fillMaxWidth())
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    HabitPlayMode.entries.forEach { mode ->
                                        modeChip(mode, Modifier.weight(1f))
                                    }
                                }
                            }

                            if (playMode == HabitPlayMode.SORT) {
                                ReusableCategorySortingBoard(
                                    category = LearningCategory.DAILY_ACTIVITIES_HABITS,
                                    items = sortItems,
                                    buckets = sortBuckets,
                                    audioEngine = audioEngine,
                                    onSortedCorrect = { id, cat -> onQuizAttempt(id, cat, true) },
                                    onCompleted = onActivityCompleted,
                                    onRefreshSet = { sortRoundKey++ },
                                    onCelebrateChange = { celebrateBurst = it },
                                    onMascotFeedback = { msg ->
                                        mascotMessage = msg
                                        mascotMood = MascotMood.HAPPY_JUMP
                                    },
                                    testTagPrefix = "habits"
                                )
                            } else {
                                ReusableMemoryMatchBoard(
                                    category = LearningCategory.DAILY_ACTIVITIES_HABITS,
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
                                    testTagPrefix = "habits"
                                )
                            }
                        }

                        LearningStage.REVISE -> {
                            ReusableRevisionDeck(
                                category = LearningCategory.DAILY_ACTIVITIES_HABITS,
                                allItems = revisionItems,
                                progressMap = itemProgressMap,
                                audioEngine = audioEngine,
                                onMarkRevised = onRevisionCompleted,
                                onCelebrateChange = { celebrateBurst = it },
                                onMascotFeedback = { msg ->
                                    mascotMessage = msg
                                    mascotMood = MascotMood.CELEBRATING
                                },
                                testTagPrefix = "habits"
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
                        currentIndex = if (currentIndex == 0) activeList.lastIndex else currentIndex - 1
                    },
                    onRepeat = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(activeItem.spokenEnglish)
                    },
                    onNext = {
                        audioEngine.playNext()
                        currentIndex = (currentIndex + 1) % activeList.size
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

private fun buildDailyRoutineAndHabitQuizPrompts(
    activities: List<DailyActivityHabitItem>,
    habits: List<DailyActivityHabitItem>,
    colors: AppColors
): List<ReusableQuizPrompt> {
    val all = activities + habits
    val sequencePairs = (0 until activities.lastIndex).shuffled().take(3)
    val sequencePrompts = sequencePairs.map { idx ->
        val currentStep = activities[idx]
        val nextStep = activities[idx + 1]
        val distractors = all.filter { it.id != nextStep.id && it.id != currentStep.id }.shuffled().take(2)
        val options = (listOf(nextStep) + distractors).shuffled().map { item ->
            ReusableOptionItem(
                id = item.id,
                title = item.englishTitle,
                subtitle = item.hindiTitle,
                illustrationKey = item.illustrationKey,
                accentColor = colors.flashcardAccent(item.accentColor),
                cardColor = colors.flashcardTint(item.cardColor, item.accentColor),
                isHindiSubtitle = true
            )
        }
        ReusableQuizPrompt(
            targetItemId = nextStep.id,
            promptTitle = "What Comes Next?",
            promptSubtitle = "After ${currentStep.englishTitle}, what comes next?",
            spokenPrompt = "After you ${currentStep.englishTitle}, what comes next?",
            promptIllustrationKey = currentStep.illustrationKey,
            showIllustrationOnPrompt = true,
            correctOptionId = nextStep.id,
            options = options,
            gentleHintText = "Think about your happy day! Next is ${nextStep.englishTitle}!"
        )
    }

    val habitPrompts = habits.shuffled().take(2).map { target ->
        val distractors = all.filter { it.id != target.id }.shuffled().take(2)
        val options = (listOf(target) + distractors).shuffled().map { item ->
            ReusableOptionItem(
                id = item.id,
                title = item.englishTitle,
                subtitle = item.hindiTitle,
                illustrationKey = item.illustrationKey,
                accentColor = colors.flashcardAccent(item.accentColor),
                cardColor = colors.flashcardTint(item.cardColor, item.accentColor),
                isHindiSubtitle = true
            )
        }
        ReusableQuizPrompt(
            targetItemId = target.id,
            promptTitle = "Find the Good Habit!",
            promptSubtitle = target.simpleExplanation,
            spokenPrompt = "Which good habit is this? ${target.simpleExplanation}",
            showIllustrationOnPrompt = false,
            correctOptionId = target.id,
            options = options,
            gentleHintText = "You are doing great! The habit is ${target.englishTitle}!"
        )
    }

    return sequencePrompts + habitPrompts
}
