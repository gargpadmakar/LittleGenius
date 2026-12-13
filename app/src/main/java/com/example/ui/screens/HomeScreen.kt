package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.slideInVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AudioEngine
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.MascotMood
import com.example.ui.components.BabyElephantMascot
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.SoundWaveIndicator
import com.example.ui.theme.*
import kotlinx.coroutines.delay

private data class HomeCategoryTile(
    val id: String,
    val title: String,
    val subtitle: String,
    val badge: String,
    val illustrationKey: String,
    val containerColor: Color,
    val accentColor: Color,
    val isHindi: Boolean = false,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    stats: LearningDashboardStats,
    continueLearning: ContinueLearningInfo,
    voiceEnabled: Boolean,
    audioEngine: AudioEngine,
    onToggleVoice: () -> Unit,
    onContinueLearning: (ContinueLearningInfo) -> Unit,
    onOpenEnglishAbcd: () -> Unit,
    onOpenHindiVarnamala: () -> Unit,
    onOpenNumbers: () -> Unit,
    onOpenFruitsVeggies: () -> Unit,
    onOpenAnimalsBirds: () -> Unit,
    onOpenColorsShapes: () -> Unit,
    onOpenMyBody: () -> Unit,
    onOpenMultiplicationTables: () -> Unit,
    onOpenGames: () -> Unit,
    onOpenMyStars: () -> Unit,
    onOpenParentDashboard: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val animationsActive = LocalAnimationsActive.current
    val reducedMotion = LocalReducedMotion.current
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var mascotMood by remember { mutableStateOf(MascotMood.WELCOME) }
    var stageMascot by remember { mutableStateOf(reducedMotion) }
    var stageGreeting by remember { mutableStateOf(reducedMotion) }
    var stageContinue by remember { mutableStateOf(reducedMotion) }
    var stageGrid by remember { mutableStateOf(reducedMotion) }

    LaunchedEffect(Unit) {
        audioEngine.speakEnglish("Hello Little Star! What shall we learn today?")
        if (!reducedMotion) {
            stageMascot = true
            delay(80L)
            stageGreeting = true
            delay(90L)
            stageContinue = true
            delay(80L)
            stageGrid = true
        }
        delay(1600L)
        if (mascotMood == MascotMood.WELCOME) {
            mascotMood = MascotMood.IDLE
        }
    }

    val mascotEnterScale by animateFloatAsState(
        targetValue = if (stageMascot) 1f else 0.65f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessLow),
        label = "home_mascot_enter"
    )

    val infinite = rememberInfiniteTransition(label = "continue_emphasis")
    val continueScale by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 1f,
            targetValue = 1.015f,
            animationSpec = infiniteRepeatable(
                animation = tween(1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "continue_pulse"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    val categoryTiles = remember(stats.totalStars, colors) {
        listOf(
            HomeCategoryTile(
                id = "english_abcd",
                title = "English ABCD",
                subtitle = "A to Z Cards",
                badge = "A a",
                illustrationKey = "apple",
                containerColor = colors.secondaryContainer,
                accentColor = colors.secondary,
                onClick = onOpenEnglishAbcd
            ),
            HomeCategoryTile(
                id = "hindi_varnamala",
                title = "Hindi वर्णमाला",
                subtitle = "स्वर और व्यंजन",
                badge = "अ क",
                illustrationKey = "anar",
                containerColor = colors.lavenderContainer,
                accentColor = colors.lavender,
                isHindi = true,
                onClick = onOpenHindiVarnamala
            ),
            HomeCategoryTile(
                id = "numbers",
                title = "Numbers",
                subtitle = "1–20 & १–२०",
                badge = "1 2 3",
                illustrationKey = "ball",
                containerColor = colors.infoContainer,
                accentColor = colors.info,
                onClick = onOpenNumbers
            ),
            HomeCategoryTile(
                id = "fruits_veggies",
                title = "Fruits & Vegetables",
                subtitle = "Yummy Healthy Foods",
                badge = "",
                illustrationKey = "mango",
                containerColor = colors.tertiaryContainer,
                accentColor = colors.tertiary,
                onClick = onOpenFruitsVeggies
            ),
            HomeCategoryTile(
                id = "animals_birds",
                title = "Animals & Birds",
                subtitle = "Sounds & Friends",
                badge = "",
                illustrationKey = "rabbit",
                containerColor = colors.highlightContainer,
                accentColor = colors.highlight,
                onClick = onOpenAnimalsBirds
            ),
            HomeCategoryTile(
                id = "colors_shapes",
                title = "Colors & Shapes",
                subtitle = "Rainbow & Shapes",
                badge = "",
                illustrationKey = "shape_star",
                containerColor = colors.primaryContainer,
                accentColor = colors.primary,
                onClick = onOpenColorsShapes
            ),
            HomeCategoryTile(
                id = "my_body",
                title = "My Body",
                subtitle = "Body & Face Parts",
                badge = "24",
                illustrationKey = "body_hero",
                containerColor = colors.secondaryContainer,
                accentColor = colors.secondary,
                onClick = onOpenMyBody
            ),
            HomeCategoryTile(
                id = "multiplication_tables",
                title = "Multiplication Tables",
                subtitle = "Tables 1 to 10",
                badge = "1–10",
                illustrationKey = "math_blocks",
                containerColor = colors.infoContainer,
                accentColor = colors.info,
                onClick = onOpenMultiplicationTables
            ),
            HomeCategoryTile(
                id = "learning_games",
                title = "Learning Games",
                subtitle = "6 Gentle Activities",
                badge = "",
                illustrationKey = "kite",
                containerColor = colors.successContainer,
                accentColor = colors.success,
                onClick = onOpenGames
            ),
            HomeCategoryTile(
                id = "my_stars",
                title = "My Learning Stars",
                subtitle = "${stats.totalStars} Stars Earned",
                badge = "",
                illustrationKey = "star",
                containerColor = colors.berryContainer,
                accentColor = colors.berry,
                onClick = onOpenMyStars
            )
        )
    }

    val columns = windowInfo.homeGridColumns

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background),
        contentAlignment = Alignment.TopCenter
    ) {
        LazyVerticalGrid(
            columns = GridCells.Fixed(columns),
            contentPadding = PaddingValues(
                horizontal = windowInfo.horizontalPadding,
                vertical = AppSpacing.sm
            ),
            horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = windowInfo.maxReadableWidth)
        ) {
            item(span = { GridItemSpan(columns) }) {
                HomeUtilityHeader(
                    starsCount = stats.totalStars,
                    voiceEnabled = voiceEnabled,
                    isSmallPhone = windowInfo.isSmallPhone,
                    onStarsClick = {
                        audioEngine.playTap()
                        onOpenMyStars()
                    },
                    onToggleVoice = onToggleVoice,
                    onParentClick = {
                        audioEngine.playTap()
                        onOpenParentDashboard()
                    }
                )
            }

            item(span = { GridItemSpan(columns) }) {
                if (windowInfo.useTwoPane) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WelcomeMascotCard(
                            mascotMood = mascotMood,
                            mascotSize = windowInfo.mascotHeaderSize,
                            mascotEnterScale = mascotEnterScale,
                            stageGreeting = stageGreeting,
                            isSpeaking = isSpeaking,
                            isSmallPhone = false,
                            onTapMascot = {
                                audioEngine.playStar()
                                mascotMood = MascotMood.WAVING
                                audioEngine.speakEnglish("Hello Little Star! I am Bobo! Tap any card to play and learn!")
                            },
                            modifier = Modifier.weight(1.35f)
                        )
                        AnimatedVisibility(
                            visible = stageContinue,
                            enter = fadeIn(tween(360)) + slideInVertically(tween(360)) { it / 4 },
                            modifier = Modifier.weight(1f)
                        ) {
                            ContinueLearningSpotlightCard(
                                continueLearning = continueLearning,
                                scale = continueScale,
                                isTwoPane = true,
                                onClick = {
                                    audioEngine.playStar()
                                    onContinueLearning(continueLearning)
                                }
                            )
                        }
                    }
                } else {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        WelcomeMascotCard(
                            mascotMood = mascotMood,
                            mascotSize = windowInfo.mascotHeaderSize,
                            mascotEnterScale = mascotEnterScale,
                            stageGreeting = stageGreeting,
                            isSpeaking = isSpeaking,
                            isSmallPhone = windowInfo.isSmallPhone,
                            onTapMascot = {
                                audioEngine.playStar()
                                mascotMood = MascotMood.WAVING
                                audioEngine.speakEnglish("Hello Little Star! I am Bobo! Tap any card to play and learn!")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                        AnimatedVisibility(
                            visible = stageContinue,
                            enter = fadeIn(tween(360)) + slideInVertically(tween(360)) { it / 4 }
                        ) {
                            ContinueLearningSpotlightCard(
                                continueLearning = continueLearning,
                                scale = continueScale,
                                isTwoPane = false,
                                onClick = {
                                    audioEngine.playStar()
                                    onContinueLearning(continueLearning)
                                }
                            )
                        }
                    }
                }
            }

            item(span = { GridItemSpan(columns) }) {
                AnimatedVisibility(
                    visible = stageGrid,
                    enter = fadeIn(tween(300))
                ) {
                    Text(
                        text = "Explore & Play",
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
            }

            items(
                items = categoryTiles,
                key = { it.id },
                span = { tile ->
                    when {
                        columns == 2 && (tile.id == "numbers" || tile.id == "colors_shapes") -> GridItemSpan(2)
                        columns == 3 && tile.id == "my_stars" -> GridItemSpan(3)
                        else -> GridItemSpan(1)
                    }
                }
            ) { tile ->
                val isWideSpan = (columns == 2 && (tile.id == "numbers" || tile.id == "colors_shapes")) ||
                    (columns == 3 && tile.id == "my_stars")
                AnimatedVisibility(
                    visible = stageGrid,
                    enter = fadeIn(tween(360)) + slideInVertically(tween(360)) { it / 4 }
                ) {
                    if (isWideSpan) {
                        MontessoriWideCard(
                            title = tile.title,
                            subtitle = tile.subtitle,
                            illustrationKey = tile.illustrationKey,
                            containerColor = tile.containerColor,
                            accentColor = tile.accentColor,
                            onClick = {
                                audioEngine.playTap()
                                tile.onClick()
                            },
                            testTag = "home_tile_${tile.id}"
                        )
                    } else {
                        MontessoriTileCard(
                            title = tile.title,
                            subtitle = tile.subtitle,
                            badge = tile.badge,
                            illustrationKey = tile.illustrationKey,
                            containerColor = tile.containerColor,
                            accentColor = tile.accentColor,
                            isHindi = tile.isHindi,
                            isSmallPhone = windowInfo.isSmallPhone,
                            isTablet = windowInfo.isTabletWidth,
                            onClick = {
                                audioEngine.playTap()
                                tile.onClick()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(
                                    min = when {
                                        windowInfo.isSmallPhone -> 150.dp
                                        windowInfo.isTabletWidth -> 196.dp
                                        else -> 178.dp
                                    }
                                ),
                            testTag = "home_tile_${tile.id}"
                        )
                    }
                }
            }

            item(span = { GridItemSpan(columns) }) {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@Composable
private fun HomeUtilityHeader(
    starsCount: Int,
    voiceEnabled: Boolean,
    isSmallPhone: Boolean,
    onStarsClick: () -> Unit,
    onToggleVoice: () -> Unit,
    onParentClick: () -> Unit
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Surface(
            onClick = onStarsClick,
            shape = RoundedCornerShape(50),
            color = colors.highlightContainer,
            border = BorderStroke(1.5.dp, colors.highlight.copy(alpha = 0.6f)),
            shadowElevation = LittleGeniusElevation.subtle,
            modifier = Modifier
                .height(48.dp)
                .testTag("home_stars_pill")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = if (isSmallPhone) 10.dp else 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "My Learning Stars",
                    tint = colors.highlight,
                    modifier = Modifier.size(22.dp)
                )
                Text(
                    text = "$starsCount Stars",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (isSmallPhone) 15.sp else 17.sp
                    ),
                    color = colors.textPrimary,
                    maxLines = 1
                )
            }
        }

        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onToggleVoice,
                shape = CircleShape,
                color = if (voiceEnabled) colors.infoContainer else colors.surface,
                border = BorderStroke(
                    1.5.dp,
                    if (voiceEnabled) colors.info.copy(alpha = 0.55f) else colors.outline
                ),
                shadowElevation = LittleGeniusElevation.subtle,
                modifier = Modifier
                    .size(48.dp)
                    .testTag("home_audio_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = if (voiceEnabled) {
                            Icons.AutoMirrored.Rounded.VolumeUp
                        } else {
                            Icons.AutoMirrored.Rounded.VolumeOff
                        },
                        contentDescription = "Toggle audio",
                        tint = if (voiceEnabled) colors.textPrimary else colors.textSecondary
                    )
                }
            }

            Surface(
                onClick = onParentClick,
                shape = RoundedCornerShape(50),
                color = colors.surface,
                border = BorderStroke(1.5.dp, colors.outline),
                shadowElevation = LittleGeniusElevation.subtle,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("parent_dashboard_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = if (isSmallPhone) 10.dp else 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Parent Dashboard",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = "Parents",
                        style = MaterialTheme.typography.labelLarge,
                        color = colors.textSecondary,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
private fun WelcomeMascotCard(
    mascotMood: MascotMood,
    mascotSize: androidx.compose.ui.unit.Dp,
    mascotEnterScale: Float,
    stageGreeting: Boolean,
    isSpeaking: Boolean,
    isSmallPhone: Boolean,
    onTapMascot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.outline),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = if (isSmallPhone) 12.dp else 18.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            BabyElephantMascot(
                mood = mascotMood,
                onTap = onTapMascot,
                modifier = Modifier
                    .size(mascotSize)
                    .graphicsLayer {
                        scaleX = mascotEnterScale
                        scaleY = mascotEnterScale
                    }
                    .testTag("home_mascot_elephant")
            )

            AnimatedVisibility(
                visible = stageGreeting,
                enter = fadeIn(tween(380)),
                modifier = Modifier.weight(1f)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    Text(
                        text = stringResource(id = R.string.home_welcome_title),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (isSmallPhone) 21.sp else 26.sp,
                            lineHeight = if (isSmallPhone) 26.sp else 32.sp
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = stringResource(id = R.string.home_welcome_subtitle),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = if (isSmallPhone) 14.sp else 16.sp
                        ),
                        color = colors.textSecondary
                    )
                    Surface(
                        onClick = onTapMascot,
                        shape = RoundedCornerShape(50),
                        color = colors.infoContainer.copy(alpha = 0.72f),
                        modifier = Modifier.padding(top = 2.dp)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            if (isSpeaking) {
                                SoundWaveIndicator(isPlaying = true, color = colors.info)
                            } else {
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Hear Bobo",
                                    tint = colors.info,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                            Text(
                                text = "Tap Bobo",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textPrimary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ContinueLearningSpotlightCard(
    continueLearning: ContinueLearningInfo,
    scale: Float,
    isTwoPane: Boolean,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = colors.highlightContainer,
        border = BorderStroke(2.dp, colors.highlight.copy(alpha = 0.7f)),
        shadowElevation = LittleGeniusElevation.floating,
        modifier = Modifier
            .fillMaxWidth()
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .testTag("start_learning_button")
    ) {
        if (isTwoPane) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = CircleShape,
                        color = colors.surface,
                        shadowElevation = 2.dp,
                        modifier = Modifier.size(48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Continue Learning",
                                tint = colors.highlight,
                                modifier = Modifier.size(30.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(24.dp)
                    )
                }
                Text(
                    text = stringResource(id = R.string.home_start_learning),
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${continueLearning.category.title} • ${continueLearning.lastItemLabel}",
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = if (continueLearning.category == LearningCategory.HINDI_SWAR ||
                            continueLearning.category == LearningCategory.HINDI_VYANJAN
                        ) {
                            DevanagariFontFamily
                        } else {
                            NunitoFontFamily
                        }
                    ),
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
        } else {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = CircleShape,
                    color = colors.surface,
                    shadowElevation = 2.dp,
                    modifier = Modifier.size(50.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Continue Learning",
                            tint = colors.highlight,
                            modifier = Modifier.size(32.dp)
                        )
                    }
                }

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = stringResource(id = R.string.home_start_learning),
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${continueLearning.category.title} • ${continueLearning.lastItemLabel}",
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = if (continueLearning.category == LearningCategory.HINDI_SWAR ||
                                continueLearning.category == LearningCategory.HINDI_VYANJAN
                            ) {
                                DevanagariFontFamily
                            } else {
                                NunitoFontFamily
                            }
                        ),
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                    contentDescription = null,
                    tint = colors.textPrimary,
                    modifier = Modifier.size(24.dp)
                )
            }
        }
    }
}

@Composable
private fun MontessoriTileCard(
    title: String,
    subtitle: String,
    badge: String,
    illustrationKey: String,
    containerColor: Color,
    accentColor: Color,
    isHindi: Boolean,
    isSmallPhone: Boolean,
    isTablet: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = containerColor,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.42f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier.then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(if (isSmallPhone) 12.dp else 14.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                CartoonIllustration(
                    illustrationKey = illustrationKey,
                    accentColor = accentColor,
                    modifier = Modifier.size(
                        when {
                            isSmallPhone -> 68.dp
                            isTablet -> 88.dp
                            else -> 76.dp
                        }
                    )
                )
                if (badge.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = colors.surface.copy(alpha = 0.92f),
                        modifier = Modifier.align(Alignment.TopStart)
                    ) {
                        Text(
                            text = badge,
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontFamily = if (isHindi) DevanagariFontFamily else FredokaFontFamily,
                                fontSize = 12.sp
                            ),
                            color = accentColor,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 3.dp)
                        )
                    }
                }
            }

            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = if (isHindi) DevanagariFontFamily else FredokaFontFamily,
                        fontSize = if (isSmallPhone) 17.sp else 18.sp
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = if (isHindi) DevanagariFontFamily else NunitoFontFamily
                    ),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun MontessoriWideCard(
    title: String,
    subtitle: String,
    illustrationKey: String,
    containerColor: Color,
    accentColor: Color,
    onClick: () -> Unit,
    testTag: String
) {
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = containerColor,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.42f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 104.dp)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CartoonIllustration(
                illustrationKey = illustrationKey,
                accentColor = accentColor,
                modifier = Modifier.size(74.dp)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge,
                    color = colors.textSecondary,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.surface.copy(alpha = 0.88f),
                modifier = Modifier.size(44.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = accentColor
                    )
                }
            }
        }
    }
}
