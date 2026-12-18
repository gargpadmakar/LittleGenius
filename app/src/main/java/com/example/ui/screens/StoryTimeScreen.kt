package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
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
import com.example.data.curriculum.AdvancedCurriculumCatalog
import com.example.data.local.StoryProgressEntity
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.StoryBookItem
import com.example.domain.model.StoryCategory
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class StoryLanguageMode(val label: String) {
    ENGLISH("English"),
    HINDI("हिन्दी"),
    BOTH("Both")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun StoryTimeScreen(
    starsCount: Int,
    voiceEnabled: Boolean,
    audioEngine: AudioEngine,
    storyProgressMap: Map<String, StoryProgressEntity>,
    onModuleVisited: (LearningCategory) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onStoryPageRead: (storyId: String, pageIndex: Int, completed: Boolean) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var filterId by remember { mutableStateOf("all") }
    var activeStory by remember { mutableStateOf<StoryBookItem?>(null) }
    var pageIndex by remember { mutableIntStateOf(0) }
    var languageMode by remember { mutableStateOf(StoryLanguageMode.BOTH) }
    var isPlayingNarration by remember { mutableStateOf(false) }
    var celebration by remember { mutableStateOf(false) }
    var answeredQuizPage by remember { mutableStateOf<Int?>(null) }

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.STORY_TIME)
    }

    DisposableEffect(Unit) {
        onDispose { audioEngine.stopSpeaking() }
    }

    val currentStory = activeStory
    if (currentStory != null) {
        BackHandler {
            isPlayingNarration = false
            audioEngine.stopSpeaking()
            activeStory = null
        }

        val pages = currentStory.pages
        val page = pages[pageIndex.coerceIn(0, pages.lastIndex)]
        val isLastPage = pageIndex == pages.lastIndex
        val storyAccent = colors.flashcardAccent(currentStory.accentColor)
        val storyFill = colors.flashcardTint(currentStory.cardColor, currentStory.accentColor)
        val isFavorite = storyProgressMap[currentStory.id]?.isFavorite == true

        fun speakPage() {
            isPlayingNarration = true
            when (languageMode) {
                StoryLanguageMode.HINDI -> {
                    audioEngine.speakHindiWithCallback(page.spokenHindi) { isPlayingNarration = false }
                }
                StoryLanguageMode.ENGLISH -> {
                    audioEngine.speakEnglishWithCallback(page.spokenEnglish) { isPlayingNarration = false }
                }
                StoryLanguageMode.BOTH -> {
                    audioEngine.speakEnglishWithCallback(page.spokenEnglish) {
                        if (isPlayingNarration) {
                            audioEngine.speakHindiWithCallback(page.spokenHindi) {
                                isPlayingNarration = false
                            }
                        }
                    }
                }
            }
        }

        LaunchedEffect(currentStory.id, pageIndex) {
            onStoryPageRead(currentStory.id, pageIndex, isLastPage)
            if (isLastPage) {
                celebration = true
                audioEngine.playCelebrate()
                scope.launch {
                    delay(1500L)
                    celebration = false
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
                    title = currentStory.englishTitle,
                    starsCount = starsCount,
                    voiceEnabled = voiceEnabled,
                    onBackClick = {
                        isPlayingNarration = false
                        audioEngine.stopSpeaking()
                        activeStory = null
                    },
                    onToggleVoice = onToggleVoice,
                    onStarsClick = onOpenStars
                )

                val readerBodyModifier = if (scrollChrome) {
                    Modifier
                        .fillMaxWidth()
                        .widthIn(max = windowInfo.maxReadableWidth)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = windowInfo.horizontalPadding, vertical = 8.dp)
                } else {
                    Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = windowInfo.maxReadableWidth)
                        .align(Alignment.CenterHorizontally)
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = windowInfo.horizontalPadding, vertical = 8.dp)
                }

                Column(
                    modifier = readerBodyModifier,
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Language switch + Favorite toggle
                    FlowRow(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            StoryLanguageMode.entries.forEach { mode ->
                                val selected = mode == languageMode
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        audioEngine.playTap()
                                        languageMode = mode
                                    },
                                    label = {
                                        Text(
                                            text = mode.label,
                                            fontFamily = DevanagariFontFamily,
                                            textAlign = TextAlign.Center
                                        )
                                    },
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .platformFocusRing(storyAccent, RoundedCornerShape(12.dp))
                                )
                            }
                        }

                        IconButton(
                            onClick = {
                                audioEngine.playStar()
                                onToggleFavorite(currentStory.id)
                            },
                            modifier = Modifier
                                .size(windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                                .platformFocusRing(colors.danger)
                                .testTag("story_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = if (isFavorite) "Remove favorite" else "Add favorite",
                                tint = if (isFavorite) colors.danger else colors.textSecondary
                            )
                        }
                    }

                    // Illustrated Story Page Card (2-pane storybook spread on Tablet/TV/Car/XR)
                    Surface(
                        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                        color = colors.surface,
                        border = BorderStroke(2.dp, storyAccent.copy(alpha = 0.45f)),
                        shadowElevation = LittleGeniusElevation.floating,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        val narrationControls: @Composable () -> Unit = {
                            if (windowInfo.isUltraCompact) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    BouncyPillButton(
                                        text = if (isPlayingNarration || isSpeaking) "Pause Story" else "Read Aloud",
                                        icon = if (isPlayingNarration || isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        containerColor = storyAccent,
                                        contentColor = colors.contrastContentOn(storyAccent),
                                        onClick = {
                                            if (isPlayingNarration || isSpeaking) {
                                                isPlayingNarration = false
                                                audioEngine.stopSpeaking()
                                            } else {
                                                speakPage()
                                            }
                                        },
                                        modifier = Modifier.fillMaxWidth(),
                                        testTag = "story_play_pause"
                                    )

                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            speakPage()
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                            .platformFocusRing(storyAccent, RoundedCornerShape(50))
                                            .testTag("story_replay")
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Replay", textAlign = TextAlign.Center)
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    BouncyPillButton(
                                        text = if (isPlayingNarration || isSpeaking) "Pause Story" else "Read Aloud",
                                        icon = if (isPlayingNarration || isSpeaking) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                        containerColor = storyAccent,
                                        contentColor = colors.contrastContentOn(storyAccent),
                                        onClick = {
                                            if (isPlayingNarration || isSpeaking) {
                                                isPlayingNarration = false
                                                audioEngine.stopSpeaking()
                                            } else {
                                                speakPage()
                                            }
                                        },
                                        modifier = Modifier.weight(1.25f),
                                        testTag = "story_play_pause"
                                    )

                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            speakPage()
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                            .platformFocusRing(storyAccent, RoundedCornerShape(50))
                                            .testTag("story_replay")
                                    ) {
                                        Icon(Icons.Rounded.Replay, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(4.dp))
                                        Text("Replay", textAlign = TextAlign.Center)
                                    }
                                }
                            }
                        }

                        if (windowInfo.useTwoPane) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(storyFill)
                                    .padding(if (windowInfo.isCompactHeight) 16.dp else 24.dp),
                                horizontalArrangement = Arrangement.spacedBy(22.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(
                                    modifier = Modifier.weight(0.95f),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    Surface(shape = RoundedCornerShape(50), color = colors.surface.copy(alpha = 0.88f)) {
                                        Text(
                                            text = "Page ${pageIndex + 1} of ${pages.size}",
                                            style = MaterialTheme.typography.labelLarge,
                                            color = storyAccent,
                                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                        )
                                    }

                                    CartoonIllustration(
                                        illustrationKey = page.illustrationKey,
                                        accentColor = storyAccent,
                                        modifier = Modifier.size(if (windowInfo.isCompactHeight) 144.dp else 188.dp)
                                    )

                                    narrationControls()
                                }

                                Column(
                                    modifier = Modifier.weight(1.05f),
                                    horizontalAlignment = Alignment.Start,
                                    verticalArrangement = Arrangement.spacedBy(12.dp)
                                ) {
                                    if (languageMode == StoryLanguageMode.ENGLISH || languageMode == StoryLanguageMode.BOTH) {
                                        Text(
                                            text = page.englishText,
                                            style = MaterialTheme.typography.titleLarge.copy(
                                                fontSize = if (windowInfo.isTv) 24.sp else 22.sp,
                                                lineHeight = 32.sp
                                            ),
                                            color = colors.textPrimary
                                        )
                                    }

                                    if (languageMode == StoryLanguageMode.HINDI || languageMode == StoryLanguageMode.BOTH) {
                                        val hindiSize = if (windowInfo.isTv) 22.sp else 20.sp
                                        Surface(
                                            shape = RoundedCornerShape(18.dp),
                                            color = colors.surface.copy(alpha = 0.95f),
                                            border = BorderStroke(1.25.dp, storyAccent.copy(alpha = 0.35f)),
                                            modifier = Modifier.fillMaxWidth()
                                        ) {
                                            Column(
                                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                if (languageMode == StoryLanguageMode.BOTH) {
                                                    Row(
                                                        modifier = Modifier.fillMaxWidth(),
                                                        horizontalArrangement = Arrangement.SpaceBetween,
                                                        verticalAlignment = Alignment.CenterVertically
                                                    ) {
                                                        Surface(
                                                            shape = RoundedCornerShape(50),
                                                            color = storyAccent.copy(alpha = 0.14f)
                                                        ) {
                                                            Text(
                                                                text = "हिन्दी अनुवाद",
                                                                style = MaterialTheme.typography.labelLarge.copy(
                                                                    fontFamily = DevanagariFontFamily,
                                                                    lineHeight = 20.sp
                                                                ),
                                                                color = colors.textPrimary,
                                                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                            )
                                                        }
                                                        TextButton(
                                                            onClick = {
                                                                isPlayingNarration = true
                                                                audioEngine.speakHindiWithCallback(page.spokenHindi) {
                                                                    isPlayingNarration = false
                                                                }
                                                            },
                                                            modifier = Modifier.heightIn(min = 48.dp)
                                                        ) {
                                                            Text(
                                                                text = "हिन्दी सुनें",
                                                                style = MaterialTheme.typography.labelLarge.copy(
                                                                    fontFamily = DevanagariFontFamily,
                                                                    lineHeight = 20.sp
                                                                ),
                                                                color = storyAccent
                                                            )
                                                        }
                                                    }
                                                }
                                                Text(
                                                    text = page.hindiText,
                                                    style = MaterialTheme.typography.titleMedium.copy(
                                                        fontFamily = DevanagariFontFamily,
                                                        fontSize = hindiSize,
                                                        lineHeight = hindiSize * 1.48f
                                                    ),
                                                    color = colors.textPrimary
                                                )
                                            }
                                        }
                                    }
                                }
                            }
                        } else {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(storyFill)
                                    .padding(if (windowInfo.isWearOs) 12.dp else if (windowInfo.isSmallPhone) 16.dp else 22.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Surface(shape = RoundedCornerShape(50), color = colors.surface.copy(alpha = 0.88f)) {
                                    Text(
                                        text = "Page ${pageIndex + 1} of ${pages.size}",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = storyAccent,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                    )
                                }

                                CartoonIllustration(
                                    illustrationKey = page.illustrationKey,
                                    accentColor = storyAccent,
                                    modifier = Modifier.size(
                                        when {
                                            windowInfo.isWearOs -> 92.dp
                                            windowInfo.isSmallPhone -> 136.dp
                                            else -> 172.dp
                                        }
                                    )
                                )

                                if (languageMode == StoryLanguageMode.ENGLISH || languageMode == StoryLanguageMode.BOTH) {
                                    Text(
                                        text = page.englishText,
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontSize = if (windowInfo.isWearOs) 16.sp else if (windowInfo.isSmallPhone) 19.sp else 22.sp,
                                            lineHeight = if (windowInfo.isWearOs) 22.sp else 30.sp
                                        ),
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                }

                                if (languageMode == StoryLanguageMode.HINDI || languageMode == StoryLanguageMode.BOTH) {
                                    val hindiSize = if (windowInfo.isWearOs) 15.sp else if (windowInfo.isSmallPhone) 18.sp else 20.sp
                                    Surface(
                                        shape = RoundedCornerShape(18.dp),
                                        color = colors.surface.copy(alpha = 0.95f),
                                        border = BorderStroke(1.25.dp, storyAccent.copy(alpha = 0.35f)),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        Column(
                                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            if (languageMode == StoryLanguageMode.BOTH) {
                                                Row(
                                                    modifier = Modifier.fillMaxWidth(),
                                                    horizontalArrangement = Arrangement.SpaceBetween,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Surface(
                                                        shape = RoundedCornerShape(50),
                                                        color = storyAccent.copy(alpha = 0.14f)
                                                    ) {
                                                        Text(
                                                            text = "हिन्दी अनुवाद",
                                                            style = MaterialTheme.typography.labelLarge.copy(
                                                                fontFamily = DevanagariFontFamily,
                                                                fontSize = if (windowInfo.isWearOs) 11.sp else 13.sp,
                                                                lineHeight = 19.sp
                                                            ),
                                                            color = colors.textPrimary,
                                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                                        )
                                                    }
                                                    TextButton(
                                                        onClick = {
                                                            isPlayingNarration = true
                                                            audioEngine.speakHindiWithCallback(page.spokenHindi) {
                                                                isPlayingNarration = false
                                                            }
                                                        },
                                                        modifier = Modifier.heightIn(min = 48.dp)
                                                    ) {
                                                        Text(
                                                            text = "हिन्दी सुनें",
                                                            style = MaterialTheme.typography.labelLarge.copy(
                                                                fontFamily = DevanagariFontFamily,
                                                                fontSize = if (windowInfo.isWearOs) 11.sp else 13.sp,
                                                                lineHeight = 19.sp
                                                            ),
                                                            color = storyAccent
                                                        )
                                                    }
                                                }
                                            }
                                            Text(
                                                text = page.hindiText,
                                                style = MaterialTheme.typography.titleMedium.copy(
                                                    fontFamily = DevanagariFontFamily,
                                                    fontSize = hindiSize,
                                                    lineHeight = hindiSize * 1.48f
                                                ),
                                                color = colors.textPrimary,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }

                                narrationControls()
                            }
                        }
                    }

                    // Mid-story interactive reflection question
                    if (page.questionPrompt != null && page.questionOptions.isNotEmpty()) {
                        Surface(
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = colors.highlightContainer.copy(alpha = 0.72f),
                            border = BorderStroke(1.5.dp, colors.highlight),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Story Question: ${page.questionPrompt}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                page.questionOptions.forEachIndexed { oIdx, optionText ->
                                    val isCorrect = oIdx == page.correctOptionIndex
                                    val solvedHere = answeredQuizPage == pageIndex && isCorrect
                                    Surface(
                                        onClick = {
                                            if (isCorrect) {
                                                answeredQuizPage = pageIndex
                                                celebration = true
                                                audioEngine.playStar()
                                                audioEngine.speakEnglish(page.questionPraise)
                                                scope.launch {
                                                    delay(1300L)
                                                    celebration = false
                                                }
                                            } else {
                                                audioEngine.playGentleHint()
                                                audioEngine.speakEnglish("Listen to the page again — you've got this!")
                                            }
                                        },
                                        shape = RoundedCornerShape(16.dp),
                                        color = if (solvedHere) colors.successContainer else colors.surface,
                                        border = BorderStroke(1.5.dp, if (solvedHere) colors.success else colors.outline),
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Box(contentAlignment = Alignment.CenterStart, modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)) {
                                            Text(optionText, style = MaterialTheme.typography.bodyLarge, color = colors.textPrimary)
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Story completion moral banner on last page
                    if (isLastPage) {
                        Surface(
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = colors.successContainer,
                            border = BorderStroke(1.5.dp, colors.success),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(16.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Rounded.Star, contentDescription = null, tint = colors.highlight)
                                    Text("Story Complete! +3 Stars", style = MaterialTheme.typography.titleLarge, color = colors.textPrimary, fontWeight = FontWeight.Bold)
                                }
                                Text(
                                    text = "Moral: ${currentStory.moralLesson}",
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = currentStory.hindiMoralLesson,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = DevanagariFontFamily,
                                        lineHeight = 25.sp,
                                        fontWeight = FontWeight.Medium
                                    ),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    // Page-by-page navigation
                    if (windowInfo.isUltraCompact) {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isPlayingNarration = false
                                    audioEngine.stopSpeaking()
                                    audioEngine.playNext()
                                    if (pageIndex > 0) pageIndex-- else activeStory = null
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("story_prev_page")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (pageIndex > 0) "Prev Page" else "Library", textAlign = TextAlign.Center)
                            }

                            FilledTonalButton(
                                onClick = {
                                    isPlayingNarration = false
                                    audioEngine.stopSpeaking()
                                    audioEngine.playNext()
                                    if (!isLastPage) {
                                        pageIndex++
                                    } else {
                                        activeStory = null
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                                    .testTag("story_next_page")
                            ) {
                                Text(if (!isLastPage) "Next Page →" else "Finish Story ★", textAlign = TextAlign.Center)
                            }
                        }
                    } else {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    isPlayingNarration = false
                                    audioEngine.stopSpeaking()
                                    audioEngine.playNext()
                                    if (pageIndex > 0) pageIndex-- else activeStory = null
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("story_prev_page")
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = null, modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(4.dp))
                                Text(if (pageIndex > 0) "Prev Page" else "Library", textAlign = TextAlign.Center)
                            }

                            FilledTonalButton(
                                onClick = {
                                    isPlayingNarration = false
                                    audioEngine.stopSpeaking()
                                    audioEngine.playNext()
                                    if (!isLastPage) {
                                        pageIndex++
                                    } else {
                                        activeStory = null
                                    }
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .heightIn(min = 48.dp)
                                    .testTag("story_next_page")
                            ) {
                                Text(if (!isLastPage) "Next Page →" else "Finish Story ★", textAlign = TextAlign.Center)
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                }
            }

            ConfettiAndStarsBurst(active = celebration, modifier = Modifier.fillMaxSize())
        }
        return
    }

    // Story Library Browser
    val filteredStories = remember(filterId, storyProgressMap) {
        when (filterId) {
            "all" -> AdvancedCurriculumCatalog.stories
            "favorites" -> AdvancedCurriculumCatalog.stories.filter { storyProgressMap[it.id]?.isFavorite == true }
            else -> AdvancedCurriculumCatalog.stories.filter { s -> s.categories.any { it.id == filterId } }
        }
    }

    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp
    val filterItems = remember {
        listOf("all" to "All Stories", "favorites" to "Favorites ♥") +
            StoryCategory.entries.map { it.id to it.label }
    }

    @Composable
    fun StoryFilterBar() {
        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
            LazyRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(
                    horizontal = if (scrollChrome) 0.dp else windowInfo.horizontalPadding,
                    vertical = 4.dp
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = windowInfo.maxReadableWidth)
            ) {
                itemsIndexed(filterItems) { _, (id, label) ->
                    val selected = filterId == id
                    Surface(
                        onClick = {
                            audioEngine.playTap()
                            filterId = id
                        },
                        shape = RoundedCornerShape(50),
                        color = if (selected) colors.primary else colors.surface,
                        border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .platformFocusRing(colors.primary, RoundedCornerShape(50))
                            .testTag("story_filter_$id")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.onPrimary else colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }

    @Composable
    fun StoryLibraryCard(story: StoryBookItem, modifier: Modifier = Modifier) {
        val accent = colors.flashcardAccent(story.accentColor)
        val tint = colors.flashcardTint(story.cardColor, story.accentColor)
        val prog = storyProgressMap[story.id]
        val isFav = prog?.isFavorite == true
        val doneTimes = prog?.completedCount ?: 0

        Surface(
            onClick = {
                audioEngine.playTap()
                activeStory = story
                pageIndex = 0
                answeredQuizPage = null
            },
            shape = RoundedCornerShape(LittleGeniusRadii.card),
            color = colors.surface,
            border = BorderStroke(1.5.dp, accent.copy(alpha = 0.45f)),
            shadowElevation = LittleGeniusElevation.card,
            modifier = modifier
                .platformFocusRing(accent)
                .testTag("story_card_${story.id}")
        ) {
            if (windowInfo.isWearOs) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tint)
                        .padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        CartoonIllustration(
                            illustrationKey = story.coverIllustrationKey,
                            accentColor = accent,
                            animateSubject = false,
                            modifier = Modifier.size(44.dp)
                        )
                        IconButton(
                            onClick = {
                                audioEngine.playStar()
                                onToggleFavorite(story.id)
                            },
                            modifier = Modifier.size(48.dp)
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                                contentDescription = "Favorite story",
                                tint = if (isFav) colors.danger else colors.textSecondary
                            )
                        }
                    }
                    Text(
                        text = story.englishTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = story.hindiTitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = DevanagariFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            lineHeight = 21.sp
                        ),
                        color = colors.textPrimary.copy(alpha = 0.90f)
                    )
                    Text(
                        text = "${story.pages.size} pages · ${if (doneTimes > 0) "Read ${doneTimes}x ★" else story.moralLesson}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(tint)
                        .padding(if (windowInfo.isSmallPhone) 12.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    CartoonIllustration(
                        illustrationKey = story.coverIllustrationKey,
                        accentColor = accent,
                        animateSubject = false,
                        modifier = Modifier.size(if (windowInfo.isSmallPhone) 54.dp else 68.dp)
                    )
                    Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = story.englishTitle,
                            style = MaterialTheme.typography.titleLarge.copy(
                                fontSize = if (windowInfo.isSmallPhone) 18.sp else 20.sp
                            ),
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = story.hindiTitle,
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.SemiBold,
                                lineHeight = 26.sp
                            ),
                            color = colors.textPrimary.copy(alpha = 0.90f)
                        )
                        Text(
                            text = "${story.pages.size} pages · ${if (doneTimes > 0) "Read ${doneTimes}x ★" else story.moralLesson}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                    IconButton(
                        onClick = {
                            audioEngine.playStar()
                            onToggleFavorite(story.id)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .platformFocusRing(colors.danger)
                    ) {
                        Icon(
                            imageVector = if (isFav) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                            contentDescription = "Favorite story",
                            tint = if (isFav) colors.danger else colors.textSecondary
                        )
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (!scrollChrome) {
            ToddlerTopBar(
                title = "Story Time",
                starsCount = starsCount,
                voiceEnabled = voiceEnabled,
                onBackClick = onBack,
                onToggleVoice = onToggleVoice,
                onStarsClick = onOpenStars
            )
            StoryFilterBar()
        }

        val storyListModifier = if (scrollChrome) {
            Modifier
                .fillMaxSize()
                .widthIn(max = windowInfo.maxReadableWidth)
                .align(Alignment.CenterHorizontally)
        } else {
            Modifier
                .weight(1f)
                .fillMaxWidth()
                .widthIn(max = windowInfo.maxReadableWidth)
                .align(Alignment.CenterHorizontally)
        }

        LazyColumn(
            modifier = storyListModifier,
            contentPadding = PaddingValues(horizontal = windowInfo.horizontalPadding, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (scrollChrome) {
                item {
                    ToddlerTopBar(
                        title = "Story Time",
                        starsCount = starsCount,
                        voiceEnabled = voiceEnabled,
                        onBackClick = onBack,
                        onToggleVoice = onToggleVoice,
                        onStarsClick = onOpenStars
                    )
                }
                item {
                    StoryFilterBar()
                }
            }

            item {
                MascotSpeechBanner(
                    message = "Pick a cozy English & Hindi story! Tap ♥ to save your favorites!",
                    mood = MascotMood.WELCOME,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish("Pick a cozy story to read and listen together!")
                    }
                )
            }

            if (filteredStories.isEmpty()) {
                item {
                    Surface(
                        shape = RoundedCornerShape(LittleGeniusRadii.card),
                        color = colors.surface,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "No favorite stories yet! Tap the heart on any story to save it here.",
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
            } else if (windowInfo.useTwoPane) {
                val pairedStories = filteredStories.chunked(2)
                items(pairedStories, key = { row -> row.joinToString("_") { it.id } }) { pair ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(IntrinsicSize.Max),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        pair.forEach { story ->
                            StoryLibraryCard(
                                story = story,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxHeight()
                            )
                        }
                        if (pair.size == 1) {
                            Spacer(modifier = Modifier.weight(1f))
                        }
                    }
                }
            } else {
                items(filteredStories, key = { it.id }) { story ->
                    StoryLibraryCard(story = story, modifier = Modifier.fillMaxWidth())
                }
            }
        }
    }
}
