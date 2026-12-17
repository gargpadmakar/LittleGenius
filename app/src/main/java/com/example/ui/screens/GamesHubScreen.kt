package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.domain.model.GameType
import com.example.domain.model.MascotMood
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.ToddlerTopBar
import com.example.ui.components.platformFocusRing
import com.example.ui.theme.*
import kotlinx.coroutines.delay

private data class GameTileVisual(
    val gameType: GameType,
    val illustrationKey: String,
    val containerColor: Color,
    val accentColor: Color
)

@Composable
fun GamesHubScreen(
    starsCount: Int,
    voiceEnabled: Boolean,
    audioEngine: AudioEngine,
    onToggleVoice: () -> Unit,
    onSelectGame: (GameType) -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val isSpeaking by audioEngine.isSpeaking.collectAsState()
    val reducedMotion = LocalReducedMotion.current

    LaunchedEffect(Unit) {
        audioEngine.speakEnglish("Pick a fun game to earn shiny stars!")
    }

    val games = remember(colors) {
        listOf(
            GameTileVisual(GameType.FIND_ALPHABET, "book", colors.secondaryContainer, colors.secondary),
            GameTileVisual(GameType.MATCH_PICTURE_LETTER, "apple", colors.infoContainer, colors.info),
            GameTileVisual(GameType.IDENTIFY_COLOR, "color_splash", colors.lavenderContainer, colors.lavender),
            GameTileVisual(GameType.COUNT_OBJECTS, "star", colors.highlightContainer, colors.highlight),
            GameTileVisual(GameType.ANIMAL_SOUND, "lion", colors.tertiaryContainer, colors.tertiary),
            GameTileVisual(GameType.HINDI_LETTER, "anar", colors.berryContainer, colors.berry)
        )
    }

    val columns = windowInfo.gamesGridColumns
    val tileMinHeight = when {
        windowInfo.isWearOs -> 122.dp
        windowInfo.isCar -> 170.dp
        windowInfo.isTv || windowInfo.isXr -> 160.dp
        windowInfo.isCompactHeight -> 148.dp
        windowInfo.isSmallPhone -> 158.dp
        windowInfo.isTabletWidth -> 196.dp
        else -> 178.dp
    }
    val illustrationSize = when {
        windowInfo.isWearOs -> 50.dp
        windowInfo.isSmallPhone -> 64.dp
        windowInfo.isCar -> 78.dp
        windowInfo.isTv || windowInfo.isXr -> 72.dp
        windowInfo.isTabletWidth -> 86.dp
        else -> 76.dp
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        ToddlerTopBar(
            title = "Learning Games",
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

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(
                    start = windowInfo.horizontalPadding,
                    end = windowInfo.horizontalPadding,
                    top = if (windowInfo.isCompactHeight) 8.dp else 14.dp,
                    bottom = if (windowInfo.isCompactHeight) 8.dp else 14.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 14.dp),
                verticalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = windowInfo.maxReadableWidth)
            ) {
                item(span = { GridItemSpan(columns) }) {
                    MascotSpeechBanner(
                        message = "No timers, no rush! Tap any game to play and earn stars!",
                        mood = MascotMood.WELCOME,
                        compact = true,
                        isSpeaking = isSpeaking,
                        onMascotTap = {
                            audioEngine.playTap()
                            audioEngine.speakEnglish("No rush! Pick any fun game to play!")
                        }
                    )
                }

                itemsIndexed(games, key = { _, item -> item.gameType.id }) { idx, item ->
                    var appeared by remember { mutableStateOf(reducedMotion) }
                    LaunchedEffect(Unit) {
                        if (!reducedMotion) {
                            delay(idx * 45L)
                            appeared = true
                        }
                    }
                    val scale by animateFloatAsState(
                        targetValue = if (appeared) 1f else 0.88f,
                        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                        label = "game_tile_${item.gameType.id}"
                    )

                    Surface(
                        onClick = {
                            audioEngine.playTap()
                            onSelectGame(item.gameType)
                        },
                        shape = RoundedCornerShape(LittleGeniusRadii.card),
                        color = item.containerColor,
                        border = BorderStroke(1.5.dp, item.accentColor.copy(alpha = 0.42f)),
                        shadowElevation = LittleGeniusElevation.card,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = tileMinHeight)
                            .scale(scale)
                            .platformFocusRing(item.accentColor)
                            .testTag("game_card_${item.gameType.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(if (windowInfo.isWearOs) 10.dp else if (windowInfo.isSmallPhone) 12.dp else 16.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            CartoonIllustration(
                                illustrationKey = item.illustrationKey,
                                accentColor = item.accentColor,
                                swatchColor = if (item.gameType == GameType.IDENTIFY_COLOR) colors.berry else null,
                                modifier = Modifier.size(illustrationSize)
                            )
                            Text(
                                text = item.gameType.title,
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = if (windowInfo.isSmallPhone) 17.sp else 20.sp
                                ),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = item.gameType.subtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}
