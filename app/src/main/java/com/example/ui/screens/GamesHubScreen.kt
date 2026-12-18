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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.domain.model.GameType
import com.example.domain.model.MascotMood
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.PlayfulGridIconBadge
import com.example.ui.components.ToddlerTopBar
import com.example.ui.components.platformFocusRing
import com.example.ui.components.playfulGridCardBackdrop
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

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.TopCenter
        ) {
            val gridGap = when {
                windowInfo.isWearOs -> 8.dp
                windowInfo.isSmallPhone -> 10.dp
                windowInfo.isTv || windowInfo.isXr -> 16.dp
                else -> 14.dp
            }
            val hPad = windowInfo.horizontalPadding
            val containerWidth = maxWidth.coerceAtMost(windowInfo.maxReadableWidth)
            val cellWidth = ((containerWidth - hPad * 2 - gridGap * (columns - 1)) / columns).coerceAtLeast(110.dp)
            val tileHeight = when {
                windowInfo.isWearOs -> 124.dp
                columns == 1 -> 144.dp
                windowInfo.isTv || windowInfo.isCar || windowInfo.isXr ->
                    (cellWidth * 0.74f).coerceIn(170.dp, 202.dp)
                windowInfo.isCompactHeight ->
                    (cellWidth * 0.80f).coerceIn(166.dp, 194.dp)
                columns == 2 ->
                    (cellWidth * 1.12f).coerceIn(180.dp, 210.dp)
                else ->
                    (cellWidth * 0.90f).coerceIn(182.dp, 214.dp)
            }
            val illustrationSize = when {
                windowInfo.isWearOs -> 52.dp
                columns == 1 -> 64.dp
                else -> (cellWidth * 0.44f).coerceIn(66.dp, 90.dp)
            }

            LazyVerticalGrid(
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(
                    start = hPad,
                    end = hPad,
                    top = if (windowInfo.isCompactHeight) 8.dp else 14.dp,
                    bottom = if (windowInfo.isCompactHeight) 8.dp else 14.dp
                ),
                horizontalArrangement = Arrangement.spacedBy(gridGap),
                verticalArrangement = Arrangement.spacedBy(gridGap),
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
                        color = Color.Transparent,
                        border = BorderStroke(1.5.dp, item.accentColor.copy(alpha = 0.48f)),
                        shadowElevation = LittleGeniusElevation.card,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(tileHeight)
                            .scale(scale)
                            .platformFocusRing(item.accentColor)
                            .testTag("game_card_${item.gameType.id}")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .playfulGridCardBackdrop(containerColor = item.containerColor, accentColor = item.accentColor)
                                .padding(
                                    start = if (windowInfo.isWearOs) 8.dp else if (windowInfo.isSmallPhone) 10.dp else 12.dp,
                                    end = if (windowInfo.isWearOs) 8.dp else if (windowInfo.isSmallPhone) 10.dp else 12.dp,
                                    top = if (windowInfo.isWearOs) 8.dp else 11.dp,
                                    bottom = if (windowInfo.isWearOs) 10.dp else 13.dp
                                ),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            PlayfulGridIconBadge(
                                illustrationKey = item.illustrationKey,
                                accentColor = item.accentColor,
                                badgeSize = illustrationSize,
                                swatchColor = if (item.gameType == GameType.IDENTIFY_COLOR) colors.berry else null,
                                animateSubject = false
                            )
                            Column(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                val titleSize = when {
                                    windowInfo.isWearOs -> 14.sp
                                    windowInfo.isSmallPhone -> 16.sp
                                    else -> 18.sp
                                }
                                Text(
                                    text = item.gameType.title,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontSize = titleSize,
                                        lineHeight = titleSize * 1.18f
                                    ),
                                    color = colors.textPrimary,
                                    textAlign = TextAlign.Center,
                                    fontWeight = FontWeight.Bold,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = item.gameType.subtitle,
                                    style = MaterialTheme.typography.bodyMedium.copy(
                                        fontSize = if (windowInfo.isWearOs) 11.sp else 13.sp,
                                        lineHeight = if (windowInfo.isWearOs) 14.sp else 16.sp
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
            }
        }
    }
}
