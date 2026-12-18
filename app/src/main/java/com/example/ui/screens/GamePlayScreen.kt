package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.domain.model.GameType
import com.example.domain.model.MascotMood
import com.example.ui.components.BabyElephantMascot
import com.example.ui.components.BouncyPillButton
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.ConfettiAndStarsBurst
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.SoundWaveIndicator
import com.example.ui.components.ToddlerTopBar
import com.example.ui.components.platformFocusRing
import com.example.ui.theme.*
import com.example.ui.viewmodel.GameOption
import com.example.ui.viewmodel.GameQuestion
import com.example.ui.viewmodel.GameViewModel
import org.koin.androidx.compose.koinViewModel

@Composable
fun GamePlayScreen(
    gameType: GameType,
    totalStarsCount: Int,
    voiceEnabled: Boolean,
    audioEngine: AudioEngine,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit,
    gameViewModel: GameViewModel = koinViewModel()
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val state by gameViewModel.uiState.collectAsState()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    LaunchedEffect(gameType) {
        gameViewModel.startGame(gameType)
    }

    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

    @Composable
    fun GameTopBar() {
        ToddlerTopBar(
            title = gameType.title,
            starsCount = totalStarsCount,
            voiceEnabled = voiceEnabled,
            onBackClick = {
                audioEngine.playTap()
                audioEngine.stopSpeaking()
                onBack()
            },
            onToggleVoice = onToggleVoice,
            onStarsClick = onOpenStars
        )
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            if (!scrollChrome) {
                GameTopBar()
            }

            if (state.roundFinished) {
                GameCelebrationContent(
                    starsEarned = state.roundStars,
                    showTopBar = scrollChrome,
                    topBar = { GameTopBar() },
                    onPlayAgain = {
                        audioEngine.playTap()
                        gameViewModel.startGame(gameType)
                    },
                    onBackToGames = {
                        audioEngine.playTap()
                        onBack()
                    },
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                )
            } else {
                AnimatedContent(
                    targetState = state.currentIndex,
                    transitionSpec = {
                        (slideInHorizontally(tween(300)) { it / 3 } + fadeIn(tween(260))) togetherWith
                            (slideOutHorizontally(tween(220)) { -it / 3 } + fadeOut(tween(180)))
                    },
                    label = "game_question_transition",
                    modifier = Modifier.weight(1f)
                ) { _ ->
                    val question = state.currentQuestion
                    if (question != null) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .verticalScroll(rememberScrollState())
                                .padding(
                                    horizontal = windowInfo.horizontalPadding,
                                    vertical = if (windowInfo.isCompactHeight) 4.dp else 8.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 8.dp else 14.dp)
                        ) {
                            if (scrollChrome) {
                                GameTopBar()
                            }
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                modifier = Modifier.padding(top = 2.dp)
                            ) {
                                state.questions.forEachIndexed { idx, _ ->
                                    val isDone = idx < state.currentIndex || (idx == state.currentIndex && state.solvedCurrent)
                                    val isCurrent = idx == state.currentIndex
                                    Surface(
                                        shape = CircleShape,
                                        color = when {
                                            isDone -> colors.highlight
                                            isCurrent -> colors.primary
                                            else -> colors.outline
                                        },
                                        modifier = Modifier.size(if (isCurrent) 16.dp else 12.dp)
                                    ) {}
                                }
                            }

                            if (windowInfo.useTwoPane) {
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = windowInfo.maxReadableWidth),
                                    horizontalArrangement = Arrangement.spacedBy(20.dp),
                                    verticalAlignment = Alignment.Top
                                ) {
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        MascotSpeechBanner(
                                            message = state.mascotMessage,
                                            mood = state.mascotMood,
                                            compact = true,
                                            isSpeaking = isSpeaking,
                                            onMascotTap = { gameViewModel.repeatQuestionPrompt() }
                                        )

                                        QuestionPromptStage(
                                            question = question,
                                            isSpeaking = isSpeaking,
                                            windowInfo = windowInfo,
                                            onHearPrompt = { gameViewModel.repeatQuestionPrompt() }
                                        )
                                    }

                                    Column(
                                        modifier = Modifier.weight(0.95f),
                                        verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 10.dp else 14.dp)
                                    ) {
                                        question.options.forEach { option ->
                                            val isHinted = state.hintedOptionIds.contains(option.id)
                                            val isSolvedCorrect = state.solvedCurrent && option.id == question.correctOptionId
                                            GameOptionButton(
                                                option = option,
                                                isHinted = isHinted,
                                                isSolvedCorrect = isSolvedCorrect,
                                                windowInfo = windowInfo,
                                                onClick = { gameViewModel.selectOption(option) }
                                            )
                                        }
                                    }
                                }
                            } else {
                                MascotSpeechBanner(
                                    message = state.mascotMessage,
                                    mood = state.mascotMood,
                                    compact = true,
                                    isSpeaking = isSpeaking,
                                    onMascotTap = { gameViewModel.repeatQuestionPrompt() },
                                    modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
                                )

                                QuestionPromptStage(
                                    question = question,
                                    isSpeaking = isSpeaking,
                                    windowInfo = windowInfo,
                                    onHearPrompt = { gameViewModel.repeatQuestionPrompt() },
                                    modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
                                )

                                Column(
                                    verticalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 12.dp),
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .widthIn(max = windowInfo.maxReadableWidth)
                                ) {
                                    question.options.forEach { option ->
                                        val isHinted = state.hintedOptionIds.contains(option.id)
                                        val isSolvedCorrect = state.solvedCurrent && option.id == question.correctOptionId
                                        GameOptionButton(
                                            option = option,
                                            isHinted = isHinted,
                                            isSolvedCorrect = isSolvedCorrect,
                                            windowInfo = windowInfo,
                                            onClick = { gameViewModel.selectOption(option) }
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        ConfettiAndStarsBurst(
            active = state.solvedCurrent || state.roundFinished,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@Composable
private fun QuestionPromptStage(
    question: GameQuestion,
    isSpeaking: Boolean,
    windowInfo: WindowAdaptiveInfo,
    onHearPrompt: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val illustrationSize = when {
        windowInfo.isWearOs -> 76.dp
        windowInfo.isCompactHeight -> 98.dp
        windowInfo.isSmallPhone -> 108.dp
        windowInfo.isTabletWidth -> 152.dp
        else -> 124.dp
    }
    val promptFontSize = when {
        windowInfo.isWearOs -> 17.sp
        windowInfo.isSmallPhone -> 21.sp
        windowInfo.isTabletWidth -> 28.sp
        else -> 25.sp
    }

    Surface(
        onClick = onHearPrompt,
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.38f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier
            .fillMaxWidth()
            .platformFocusRing(colors.primary)
            .testTag("game_prompt_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(if (windowInfo.isWearOs || windowInfo.isSmallPhone || windowInfo.isCompactHeight) 12.dp else 18.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            val promptDeva = question.isHindiPrompt || question.promptText.containsDevanagari()
            Text(
                text = question.promptText,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontFamily = if (promptDeva) DevanagariFontFamily else FredokaFontFamily,
                    fontSize = promptFontSize,
                    lineHeight = promptFontSize * (if (promptDeva) 1.38f else 1.25f)
                ),
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )

            if (question.countValue != null && question.visualHintIllustrationKey != null) {
                @OptIn(ExperimentalLayoutApi::class)
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    repeat(question.countValue) {
                        CartoonIllustration(
                            illustrationKey = question.visualHintIllustrationKey,
                            accentColor = colors.highlight,
                            animateSubject = false,
                            modifier = Modifier.size(if (windowInfo.isSmallPhone) 46.dp else 54.dp)
                        )
                    }
                }
            } else if (question.visualHintIllustrationKey != null) {
                CartoonIllustration(
                    illustrationKey = question.visualHintIllustrationKey,
                    accentColor = colors.primary,
                    modifier = Modifier.size(illustrationSize)
                )
            }

            Surface(
                shape = RoundedCornerShape(50),
                color = colors.primaryContainer.copy(alpha = 0.78f),
                modifier = Modifier.testTag("game_listen_again_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (isSpeaking) {
                        SoundWaveIndicator(isPlaying = true, color = colors.primary)
                    } else {
                        Icon(
                            imageVector = if (question.animalSfxKey != null) {
                                Icons.Rounded.MusicNote
                            } else {
                                Icons.AutoMirrored.Rounded.VolumeUp
                            },
                            contentDescription = "Listen again",
                            tint = colors.primary,
                            modifier = Modifier.size(22.dp)
                        )
                    }
                    Text(
                        text = if (question.animalSfxKey != null) "Hear Sound Again" else "Listen Again",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textPrimary
                    )
                }
            }
        }
    }
}

@Composable
private fun GameOptionButton(
    option: GameOption,
    isHinted: Boolean,
    isSolvedCorrect: Boolean,
    windowInfo: WindowAdaptiveInfo,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    val scale by animateFloatAsState(
        targetValue = if (isSolvedCorrect) 1.04f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "opt_scale"
    )
    val bgColor = when {
        isSolvedCorrect -> colors.successContainer
        isHinted -> colors.secondaryContainer.copy(alpha = 0.55f)
        else -> colors.surface
    }
    val borderColor = when {
        isSolvedCorrect -> colors.success
        isHinted -> colors.secondary.copy(alpha = 0.42f)
        else -> colors.primary.copy(alpha = 0.42f)
    }
    val minHeight = when {
        windowInfo.isWearOs -> 58.dp
        windowInfo.isCompactHeight -> 68.dp
        windowInfo.isSmallPhone -> 72.dp
        windowInfo.isTabletWidth -> 92.dp
        else -> 84.dp
    }
    val labelSize = when {
        windowInfo.isWearOs -> 18.sp
        windowInfo.isSmallPhone -> 23.sp
        windowInfo.isCompactHeight -> 24.sp
        windowInfo.isTabletWidth -> 30.sp
        else -> 28.sp
    }

    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LittleGeniusRadii.button),
        color = bgColor,
        border = BorderStroke(2.dp, borderColor),
        shadowElevation = if (isHinted) 1.dp else LittleGeniusElevation.card,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .scale(scale)
            .alpha(if (isHinted) 0.64f else 1f)
            .platformFocusRing(borderColor, RoundedCornerShape(LittleGeniusRadii.button))
            .testTag("game_option_${option.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (windowInfo.isWearOs) 10.dp else if (windowInfo.isSmallPhone) 14.dp else 20.dp,
                    vertical = if (windowInfo.isWearOs) 8.dp else if (windowInfo.isCompactHeight) 10.dp else 14.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center
        ) {
            if (option.swatchColor != null) {
                Surface(
                    shape = CircleShape,
                    color = option.swatchColor,
                    border = BorderStroke(2.dp, colors.outline),
                    modifier = Modifier.size(if (windowInfo.isWearOs) 34.dp else if (windowInfo.isSmallPhone) 44.dp else 52.dp)
                ) {}
                Spacer(modifier = Modifier.width(if (windowInfo.isWearOs) 10.dp else 14.dp))
            } else if (option.illustrationKey != null) {
                CartoonIllustration(
                    illustrationKey = option.illustrationKey,
                    accentColor = colors.primary,
                    animateSubject = false,
                    modifier = Modifier.size(if (windowInfo.isWearOs) 36.dp else if (windowInfo.isSmallPhone) 46.dp else 56.dp)
                )
                Spacer(modifier = Modifier.width(if (windowInfo.isWearOs) 10.dp else 14.dp))
            }

            Column(
                horizontalAlignment = if (option.swatchColor != null || option.illustrationKey != null) {
                    Alignment.Start
                } else {
                    Alignment.CenterHorizontally
                }
            ) {
                val labelDeva = option.isHindiText || option.label.containsDevanagari()
                Text(
                    text = option.label,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = if (labelDeva) DevanagariFontFamily else FredokaFontFamily,
                        fontSize = labelSize,
                        lineHeight = labelSize * (if (labelDeva) 1.38f else 1.25f)
                    ),
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                if (option.subLabel.isNotEmpty()) {
                    val subDeva = option.isHindiText || option.subLabel.containsDevanagari()
                    Text(
                        text = option.subLabel,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = if (subDeva) DevanagariFontFamily else NunitoFontFamily,
                            lineHeight = if (subDeva) 24.sp else 20.sp
                        ),
                        color = if (subDeva) colors.textPrimary.copy(alpha = 0.88f) else colors.textSecondary
                    )
                }
            }

            if (isSolvedCorrect) {
                Spacer(modifier = Modifier.width(14.dp))
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = "Correct",
                    tint = colors.success,
                    modifier = Modifier.size(32.dp)
                )
            }
        }
    }
}

@Composable
private fun GameCelebrationContent(
    starsEarned: Int,
    showTopBar: Boolean = false,
    topBar: @Composable () -> Unit = {},
    onPlayAgain: () -> Unit,
    onBackToGames: () -> Unit,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors

    Column(
        modifier = modifier
            .verticalScroll(rememberScrollState())
            .padding(windowInfo.horizontalPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = if (showTopBar) Arrangement.spacedBy(10.dp) else Arrangement.Center
    ) {
        if (showTopBar) {
            topBar()
        }
        Surface(
            shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
            color = colors.surface,
            border = BorderStroke(2.5.dp, colors.highlight),
            shadowElevation = LittleGeniusElevation.floating,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = if (windowInfo.useTwoPane) 720.dp else 520.dp)
                .testTag("game_celebration_card")
        ) {
            if (windowInfo.useTwoPane) {
                Row(
                    modifier = Modifier
                        .background(colors.highlightContainer.copy(alpha = 0.38f))
                        .padding(24.dp),
                    horizontalArrangement = Arrangement.spacedBy(24.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(
                        modifier = Modifier.weight(1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BabyElephantMascot(
                            mood = MascotMood.CELEBRATING,
                            modifier = Modifier.size(if (windowInfo.isCompactHeight) 110.dp else 142.dp)
                        )
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            repeat(3) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = null,
                                    tint = colors.highlight,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }
                    }

                    Column(
                        modifier = Modifier.weight(1.1f),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Text(
                            text = "Hooray! Little Genius!",
                            style = MaterialTheme.typography.headlineLarge,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "You earned +$starsEarned shiny stars!",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.primary,
                            textAlign = TextAlign.Center
                        )
                        BouncyPillButton(
                            text = "Play Again",
                            icon = Icons.Rounded.Refresh,
                            containerColor = colors.primary,
                            contentColor = colors.onPrimary,
                            onClick = onPlayAgain,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "game_play_again_button"
                        )
                        BouncyPillButton(
                            text = "More Games",
                            icon = null,
                            containerColor = colors.highlightContainer,
                            contentColor = colors.textPrimary,
                            onClick = onBackToGames,
                            modifier = Modifier.fillMaxWidth(),
                            testTag = "game_more_games_button"
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier
                        .background(colors.highlightContainer.copy(alpha = 0.38f))
                        .padding(if (windowInfo.isSmallPhone) 16.dp else 22.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    BabyElephantMascot(
                        mood = MascotMood.CELEBRATING,
                        modifier = Modifier.size(if (windowInfo.isSmallPhone) 112.dp else 142.dp)
                    )

                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        repeat(3) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = colors.highlight,
                                modifier = Modifier.size(38.dp)
                            )
                        }
                    }

                    Text(
                        text = "Hooray! Little Genius!",
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (windowInfo.isSmallPhone) 24.sp else 28.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )

                    Text(
                        text = "You earned +$starsEarned shiny stars!",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.primary,
                        textAlign = TextAlign.Center
                    )

                    BouncyPillButton(
                        text = "Play Again",
                        icon = Icons.Rounded.Refresh,
                        containerColor = colors.primary,
                        contentColor = colors.onPrimary,
                        onClick = onPlayAgain,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "game_play_again_button"
                    )

                    BouncyPillButton(
                        text = "More Games",
                        icon = null,
                        containerColor = colors.highlightContainer,
                        contentColor = colors.textPrimary,
                        onClick = onBackToGames,
                        modifier = Modifier.fillMaxWidth(),
                        testTag = "game_more_games_button"
                    )
                }
            }
        }
    }
}
