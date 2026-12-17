package com.example.ui.screens

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.animateIntAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.MascotMood
import com.example.ui.components.BabyElephantMascot
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.ConfettiAndStarsBurst
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.ToddlerTopBar
import com.example.ui.components.platformFocusRing
import com.example.ui.theme.*
import kotlinx.coroutines.delay

private data class StarStickerBadge(
    val id: String,
    val title: String,
    val requirementText: String,
    val illustrationKey: String,
    val color: Color,
    val unlocked: Boolean
)

@Composable
fun MyStarsScreen(
    stats: LearningDashboardStats,
    voiceEnabled: Boolean,
    audioEngine: AudioEngine,
    onToggleVoice: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    var sparkleTrigger by remember { mutableStateOf(false) }
    val animatedStars by animateIntAsState(
        targetValue = stats.totalStars,
        animationSpec = tween(durationMillis = 650),
        label = "stars_count_up"
    )

    LaunchedEffect(stats.totalStars) {
        sparkleTrigger = true
        audioEngine.speakEnglish("You have ${stats.totalStars} shiny stars! Great job Little Star!")
    }

    val summaryByCat = stats.categorySummaries.associateBy { it.category }
    val stickers = remember(stats, colors) {
        listOf(
            StarStickerBadge(
                id = "first_star",
                title = "First Star",
                requirementText = "Earn 1 star",
                illustrationKey = "star",
                color = colors.highlight,
                unlocked = stats.totalStars >= 1
            ),
            StarStickerBadge(
                id = "abcd_pal",
                title = "ABCD Explorer",
                requirementText = "View 5 ABCD cards",
                illustrationKey = "apple",
                color = colors.berry,
                unlocked = (summaryByCat[LearningCategory.ENGLISH_ABCD]?.introducedCount ?: 0) >= 5
            ),
            StarStickerBadge(
                id = "hindi_hero",
                title = "Hindi Star",
                requirementText = "View 5 Hindi letters",
                illustrationKey = "anar",
                color = colors.secondary,
                unlocked = ((summaryByCat[LearningCategory.HINDI_SWAR]?.introducedCount ?: 0) +
                    (summaryByCat[LearningCategory.HINDI_VYANJAN]?.introducedCount ?: 0)) >= 5
            ),
            StarStickerBadge(
                id = "number_champ",
                title = "Counting Champ",
                requirementText = "Count 5 numbers",
                illustrationKey = "ball",
                color = colors.info,
                unlocked = (summaryByCat[LearningCategory.NUMBERS]?.introducedCount ?: 0) >= 5
            ),
            StarStickerBadge(
                id = "animal_friend",
                title = "Animal Friend",
                requirementText = "Meet 4 animals",
                illustrationKey = "lion",
                color = colors.tertiary,
                unlocked = (summaryByCat[LearningCategory.ANIMALS_BIRDS]?.introducedCount ?: 0) >= 4
            ),
            StarStickerBadge(
                id = "body_explorer",
                title = "Body Explorer",
                requirementText = "Learn 5 body parts",
                illustrationKey = "body_hero",
                color = colors.secondary,
                unlocked = (summaryByCat[LearningCategory.MY_BODY]?.introducedCount ?: 0) >= 5
            ),
            StarStickerBadge(
                id = "tables_whiz",
                title = "Tables Explorer",
                requirementText = "Practice 3 tables",
                illustrationKey = "math_blocks",
                color = colors.info,
                unlocked = (summaryByCat[LearningCategory.MULTIPLICATION_TABLES]?.introducedCount ?: 0) >= 3
            ),
            StarStickerBadge(
                id = "family_heart",
                title = "Family Heart",
                requirementText = "Meet 4 family members",
                illustrationKey = "family_hero",
                color = colors.secondary,
                unlocked = (summaryByCat[LearningCategory.MY_FAMILY]?.introducedCount ?: 0) >= 4
            ),
            StarStickerBadge(
                id = "vehicle_driver",
                title = "Transport Explorer",
                requirementText = "Explore 5 vehicles",
                illustrationKey = "car",
                color = colors.info,
                unlocked = (summaryByCat[LearningCategory.VEHICLES_TRANSPORT]?.introducedCount ?: 0) >= 5
            ),
            StarStickerBadge(
                id = "good_habits",
                title = "Habit Hero",
                requirementText = "Learn 5 habits & routines",
                illustrationKey = "habit_kind",
                color = colors.tertiary,
                unlocked = (summaryByCat[LearningCategory.DAILY_ACTIVITIES_HABITS]?.introducedCount ?: 0) >= 5
            ),
            StarStickerBadge(
                id = "feelings_friend",
                title = "Feelings Friend",
                requirementText = "Explore 4 emotions",
                illustrationKey = "emotion_happy",
                color = colors.highlight,
                unlocked = (summaryByCat[LearningCategory.FEELINGS_EMOTIONS]?.introducedCount ?: 0) >= 4
            ),
            StarStickerBadge(
                id = "phonics_pro",
                title = "Phonics Star",
                requirementText = "Practice 6 letter sounds",
                illustrationKey = "phonics_hero",
                color = colors.lavender,
                unlocked = (summaryByCat[LearningCategory.PHONICS_SOUNDS]?.introducedCount ?: 0) >= 6
            ),
            StarStickerBadge(
                id = "super_genius",
                title = "Super Star",
                requirementText = "Collect 25 stars",
                illustrationKey = "crown",
                color = colors.primary,
                unlocked = stats.totalStars >= 25
            )
        )
    }

    val columns = windowInfo.gamesGridColumns
    val stickerMinHeight = when {
        windowInfo.isWearOs -> 124.dp
        windowInfo.isSmallPhone -> 146.dp
        windowInfo.isTabletWidth -> 182.dp
        else -> 164.dp
    }
    val stickerIconSize = when {
        windowInfo.isWearOs -> 50.dp
        windowInfo.isSmallPhone -> 64.dp
        windowInfo.isTabletWidth -> 82.dp
        else -> 72.dp
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            ToddlerTopBar(
                title = "My Learning Stars",
                starsCount = stats.totalStars,
                voiceEnabled = voiceEnabled,
                onBackClick = {
                    audioEngine.playTap()
                    audioEngine.stopSpeaking()
                    onBack()
                },
                onToggleVoice = onToggleVoice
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
                        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                            Surface(
                                shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                                color = colors.highlightContainer.copy(alpha = 0.85f),
                                border = BorderStroke(2.dp, colors.highlight.copy(alpha = 0.7f)),
                                shadowElevation = LittleGeniusElevation.card,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                if (windowInfo.useTwoPane) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                                    ) {
                                        BabyElephantMascot(
                                            mood = MascotMood.CELEBRATING,
                                            onTap = {
                                                audioEngine.playStar()
                                                sparkleTrigger = !sparkleTrigger
                                            },
                                            modifier = Modifier.size(if (windowInfo.isCompactHeight) 92.dp else 118.dp)
                                        )

                                        Column(
                                            modifier = Modifier.weight(1f),
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Star,
                                                    contentDescription = null,
                                                    tint = colors.highlight,
                                                    modifier = Modifier.size(38.dp)
                                                )
                                                Text(
                                                    text = "$animatedStars Shiny Stars",
                                                    style = MaterialTheme.typography.headlineLarge,
                                                    color = colors.textPrimary
                                                )
                                            }
                                            Text(
                                                text = "Every card and game helps your star collection grow!",
                                                style = MaterialTheme.typography.titleMedium,
                                                color = colors.textSecondary
                                            )
                                        }
                                    }
                                } else {
                                    Column(
                                        modifier = Modifier.padding(if (windowInfo.isSmallPhone) 14.dp else 18.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        BabyElephantMascot(
                                            mood = MascotMood.CELEBRATING,
                                            onTap = {
                                                audioEngine.playStar()
                                                sparkleTrigger = !sparkleTrigger
                                            },
                                            modifier = Modifier.size(
                                                when {
                                                    windowInfo.isWearOs -> 72.dp
                                                    windowInfo.isSmallPhone -> 96.dp
                                                    else -> 124.dp
                                                }
                                            )
                                        )

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Rounded.Star,
                                                contentDescription = null,
                                                tint = colors.highlight,
                                                modifier = Modifier.size(if (windowInfo.isSmallPhone) 30.dp else 40.dp)
                                            )
                                            Text(
                                                text = "$animatedStars Shiny Stars",
                                                style = MaterialTheme.typography.headlineLarge.copy(
                                                    fontSize = when {
                                                        windowInfo.isUltraCompact -> 19.sp
                                                        windowInfo.isSmallPhone -> 24.sp
                                                        else -> 28.sp
                                                    }
                                                ),
                                                color = colors.textPrimary,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            if (!windowInfo.useTwoPane) {
                                MascotSpeechBanner(
                                    message = "Every card and game helps your star collection grow!",
                                    mood = MascotMood.HAPPY_JUMP,
                                    compact = true,
                                    onMascotTap = {
                                        audioEngine.playStar()
                                        audioEngine.speakEnglish("Keep learning to unlock every shiny sticker!")
                                    }
                                )
                            }
                        }
                    }

                    itemsIndexed(stickers, key = { _, item -> item.id }) { idx, sticker ->
                        var appeared by remember { mutableStateOf(false) }
                        LaunchedEffect(Unit) {
                            delay(idx * 55L)
                            appeared = true
                        }
                        val cardScale by animateFloatAsState(
                            targetValue = if (appeared) 1f else 0.85f,
                            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                            label = "sticker_pop_${sticker.id}"
                        )

                        Surface(
                            onClick = {
                                if (sticker.unlocked) {
                                    audioEngine.playStar()
                                    audioEngine.speakEnglish("${sticker.title} unlocked!")
                                } else {
                                    audioEngine.playTap()
                                    audioEngine.speakEnglish(sticker.requirementText)
                                }
                            },
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = if (sticker.unlocked) colors.surface else colors.surfaceElevated,
                            border = BorderStroke(
                                2.dp,
                                if (sticker.unlocked) sticker.color else colors.outline
                            ),
                            shadowElevation = if (sticker.unlocked) LittleGeniusElevation.card else 0.dp,
                            modifier = Modifier
                                .fillMaxWidth()
                                .heightIn(min = stickerMinHeight)
                                .scale(cardScale)
                                .alpha(if (sticker.unlocked) 1f else 0.74f)
                                .platformFocusRing(if (sticker.unlocked) sticker.color else colors.outline)
                                .testTag("sticker_${sticker.id}")
                        ) {
                            Column(
                                modifier = Modifier.padding(if (windowInfo.isWearOs) 10.dp else 14.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.SpaceBetween
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    CartoonIllustration(
                                        illustrationKey = sticker.illustrationKey,
                                        accentColor = sticker.color,
                                        animateSubject = sticker.unlocked,
                                        modifier = Modifier.size(stickerIconSize)
                                    )
                                    if (!sticker.unlocked) {
                                        Surface(
                                            shape = RoundedCornerShape(50),
                                            color = colors.surface.copy(alpha = 0.92f),
                                            modifier = Modifier.size(32.dp)
                                        ) {
                                            Box(contentAlignment = Alignment.Center) {
                                                Icon(
                                                    imageVector = Icons.Rounded.Lock,
                                                    contentDescription = "Locked",
                                                    tint = colors.textSecondary,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Text(
                                    text = sticker.title,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Text(
                                    text = if (sticker.unlocked) "Unlocked!" else sticker.requirementText,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = if (sticker.unlocked) sticker.color else colors.textSecondary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }
        }

        ConfettiAndStarsBurst(
            active = sparkleTrigger,
            modifier = Modifier.fillMaxSize()
        )
    }
}
