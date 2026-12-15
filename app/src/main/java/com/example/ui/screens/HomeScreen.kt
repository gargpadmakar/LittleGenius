package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.AudioEngine
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.ui.components.BabyElephantMascot
import com.example.ui.components.CartoonIllustration
import com.example.ui.components.SoundWaveIndicator
import com.example.ui.theme.*
import kotlinx.coroutines.delay

private data class HomeCategoryTile(
    val id: String,
    val categoryId: String? = null,
    val title: String,
    val subtitle: String,
    val badge: String,
    val illustrationKey: String,
    val containerColor: Color,
    val accentColor: Color,
    val isHindi: Boolean = false,
    val onClick: () -> Unit
)

private data class QuickAdventureShortcut(
    val id: String,
    val title: String,
    val subtitle: String,
    val icon: ImageVector,
    val containerColor: Color,
    val accentColor: Color,
    val onClick: () -> Unit
)

@Composable
fun HomeScreen(
    starsCount: Int,
    continueLearning: ContinueLearningInfo,
    voiceEnabled: Boolean,
    voiceActivitiesEnabled: Boolean = true,
    isEyeComfortActive: Boolean = false,
    hiddenCategoryIds: Set<String> = emptySet(),
    journeyCompletedCount: Int = 0,
    journeyTotalCount: Int = 5,
    gardenUnlockedCount: Int = 0,
    audioEngine: AudioEngine,
    onToggleVoice: () -> Unit,
    onToggleEyeComfort: () -> Unit = {},
    onContinueLearning: (ContinueLearningInfo) -> Unit,
    onOpenEnglishAbcd: () -> Unit,
    onOpenHindiVarnamala: () -> Unit,
    onOpenNumbers: () -> Unit,
    onOpenFruitsVeggies: () -> Unit,
    onOpenAnimalsBirds: () -> Unit,
    onOpenColorsShapes: () -> Unit,
    onOpenMyBody: () -> Unit,
    onOpenMultiplicationTables: () -> Unit,
    onOpenMyFamily: () -> Unit,
    onOpenVehiclesTransport: () -> Unit,
    onOpenDailyActivitiesHabits: () -> Unit,
    onOpenFeelingsEmotions: () -> Unit,
    onOpenPhonicsSounds: () -> Unit,
    onOpenDrawTrace: () -> Unit = {},
    onOpenMathsOperations: () -> Unit = {},
    onOpenStoryTime: () -> Unit = {},
    onOpenFirstWords: () -> Unit = {},
    onOpenVoiceLearning: () -> Unit = {},
    onOpenSmartRevision: () -> Unit = {},
    onOpenAchievementGarden: () -> Unit = {},
    onOpenDailyJourney: () -> Unit = {},
    onOpenGames: () -> Unit,
    onOpenMyStars: () -> Unit,
    onOpenParentDashboard: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors

    var mascotMood by remember { mutableStateOf(MascotMood.WELCOME) }

    LaunchedEffect(Unit) {
        audioEngine.speakEnglish("Hello Little Star! What shall we learn today?")
        delay(1500L)
        if (mascotMood == MascotMood.WELCOME) {
            mascotMood = MascotMood.IDLE
        }
    }

    val quickShortcuts = remember(journeyCompletedCount, gardenUnlockedCount, voiceActivitiesEnabled, colors) {
        buildList {
            add(
                QuickAdventureShortcut(
                    id = "daily_journey",
                    title = "Daily Journey",
                    subtitle = "$journeyCompletedCount/$journeyTotalCount steps",
                    icon = Icons.Rounded.Explore,
                    containerColor = colors.secondaryContainer,
                    accentColor = colors.secondary,
                    onClick = onOpenDailyJourney
                )
            )
            add(
                QuickAdventureShortcut(
                    id = "smart_revision",
                    title = "Smart Revision",
                    subtitle = "Quick fun recap",
                    icon = Icons.Rounded.AutoAwesome,
                    containerColor = colors.highlightContainer,
                    accentColor = colors.highlight,
                    onClick = onOpenSmartRevision
                )
            )
            add(
                QuickAdventureShortcut(
                    id = "achievement_garden",
                    title = "My Garden",
                    subtitle = "$gardenUnlockedCount blooming",
                    icon = Icons.Rounded.Spa,
                    containerColor = colors.tertiaryContainer,
                    accentColor = colors.tertiary,
                    onClick = onOpenAchievementGarden
                )
            )
            if (voiceActivitiesEnabled) {
                add(
                    QuickAdventureShortcut(
                        id = "voice_play",
                        title = "Voice Play",
                        subtitle = "Listen & speak",
                        icon = Icons.Rounded.Mic,
                        containerColor = colors.infoContainer,
                        accentColor = colors.info,
                        onClick = onOpenVoiceLearning
                    )
                )
            }
        }
    }

    val categoryTiles = remember(hiddenCategoryIds, colors) {
        listOf(
            HomeCategoryTile(
                id = "english_abcd",
                categoryId = LearningCategory.ENGLISH_ABCD.id,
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
                categoryId = LearningCategory.HINDI_SWAR.id,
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
                categoryId = LearningCategory.NUMBERS.id,
                title = "Numbers",
                subtitle = "1–20 & १–२०",
                badge = "1 2 3",
                illustrationKey = "ball",
                containerColor = colors.infoContainer,
                accentColor = colors.info,
                onClick = onOpenNumbers
            ),
            HomeCategoryTile(
                id = "draw_trace",
                categoryId = LearningCategory.DRAW_TRACE.id,
                title = "Draw & Trace",
                subtitle = "Letters, Numbers & Art",
                badge = "Draw",
                illustrationKey = "draw_palette",
                containerColor = colors.primaryContainer,
                accentColor = colors.primary,
                onClick = onOpenDrawTrace
            ),
            HomeCategoryTile(
                id = "maths_operations",
                categoryId = LearningCategory.MATHS_OPERATIONS.id,
                title = "Maths & Numbers",
                subtitle = "Count, Add & Compare",
                badge = "2+1",
                illustrationKey = "maths_abacus",
                containerColor = colors.highlightContainer,
                accentColor = colors.highlight,
                onClick = onOpenMathsOperations
            ),
            HomeCategoryTile(
                id = "story_time",
                categoryId = LearningCategory.STORY_TIME.id,
                title = "Story Time",
                subtitle = "English & Hindi Tales",
                badge = "6 Tales",
                illustrationKey = "story_book",
                containerColor = colors.lavenderContainer,
                accentColor = colors.lavender,
                onClick = onOpenStoryTime
            ),
            HomeCategoryTile(
                id = "first_words",
                categoryId = LearningCategory.FIRST_WORDS.id,
                title = "First Words",
                subtitle = "Words, Actions & Sentences",
                badge = "Words",
                illustrationKey = "fw_action_jump",
                containerColor = colors.tertiaryContainer,
                accentColor = colors.tertiary,
                onClick = onOpenFirstWords
            ),
            HomeCategoryTile(
                id = "fruits_veggies",
                categoryId = LearningCategory.FRUITS_VEGGIES.id,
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
                categoryId = LearningCategory.ANIMALS_BIRDS.id,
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
                categoryId = LearningCategory.COLORS_SHAPES.id,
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
                categoryId = LearningCategory.MY_BODY.id,
                title = "My Body",
                subtitle = "Parts & Safe Touch",
                badge = "24",
                illustrationKey = "body_hero",
                containerColor = colors.secondaryContainer,
                accentColor = colors.secondary,
                onClick = onOpenMyBody
            ),
            HomeCategoryTile(
                id = "multiplication_tables",
                categoryId = LearningCategory.MULTIPLICATION_TABLES.id,
                title = "Multiplication Tables",
                subtitle = "Tables 1 to 10",
                badge = "1–10",
                illustrationKey = "math_blocks",
                containerColor = colors.infoContainer,
                accentColor = colors.info,
                onClick = onOpenMultiplicationTables
            ),
            HomeCategoryTile(
                id = "my_family",
                categoryId = LearningCategory.MY_FAMILY.id,
                title = "My Family",
                subtitle = "मेरा परिवार • Loved Ones",
                badge = "10",
                illustrationKey = "family_hero",
                containerColor = colors.secondaryContainer,
                accentColor = colors.secondary,
                onClick = onOpenMyFamily
            ),
            HomeCategoryTile(
                id = "vehicles_transport",
                categoryId = LearningCategory.VEHICLES_TRANSPORT.id,
                title = "Vehicles & Transport",
                subtitle = "Road, Air, Water & Rail",
                badge = "16",
                illustrationKey = "car",
                containerColor = colors.infoContainer,
                accentColor = colors.info,
                onClick = onOpenVehiclesTransport
            ),
            HomeCategoryTile(
                id = "daily_activities_habits",
                categoryId = LearningCategory.DAILY_ACTIVITIES_HABITS.id,
                title = "Activities & Habits",
                subtitle = "Routines & Kindness",
                badge = "19",
                illustrationKey = "habit_kind",
                containerColor = colors.tertiaryContainer,
                accentColor = colors.tertiary,
                onClick = onOpenDailyActivitiesHabits
            ),
            HomeCategoryTile(
                id = "feelings_emotions",
                categoryId = LearningCategory.FEELINGS_EMOTIONS.id,
                title = "Feelings & Emotions",
                subtitle = "भावनाएँ • Happy to Calm",
                badge = "10",
                illustrationKey = "emotion_happy",
                containerColor = colors.highlightContainer,
                accentColor = colors.highlight,
                onClick = onOpenFeelingsEmotions
            ),
            HomeCategoryTile(
                id = "phonics_sounds",
                categoryId = LearningCategory.PHONICS_SOUNDS.id,
                title = "Phonics & Sounds",
                subtitle = "A–Z Beginning Sounds",
                badge = "/a/",
                illustrationKey = "phonics_hero",
                containerColor = colors.lavenderContainer,
                accentColor = colors.lavender,
                onClick = onOpenPhonicsSounds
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
                subtitle = "Stars Earned",
                badge = "",
                illustrationKey = "star",
                containerColor = colors.berryContainer,
                accentColor = colors.berry,
                onClick = onOpenMyStars
            )
        ).filter { tile ->
            tile.categoryId == null || tile.categoryId !in hiddenCategoryIds
        }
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
                start = windowInfo.horizontalPadding,
                end = windowInfo.horizontalPadding,
                top = AppSpacing.sm + windowInfo.tvOverscanVerticalPadding + windowInfo.roundVerticalPadding,
                bottom = AppSpacing.md + windowInfo.tvOverscanVerticalPadding + windowInfo.roundVerticalPadding
            ),
            horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 10.dp else 14.dp),
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = windowInfo.maxReadableWidth)
        ) {
            item(
                span = { GridItemSpan(columns) },
                contentType = "header"
            ) {
                HomeUtilityHeader(
                    starsCount = starsCount,
                    voiceEnabled = voiceEnabled,
                    isEyeComfortActive = isEyeComfortActive,
                    windowInfo = windowInfo,
                    onStarsClick = {
                        audioEngine.playTap()
                        onOpenMyStars()
                    },
                    onToggleEyeComfort = {
                        audioEngine.playTap()
                        onToggleEyeComfort()
                    },
                    onToggleVoice = onToggleVoice,
                    onParentClick = {
                        audioEngine.playTap()
                        onOpenParentDashboard()
                    }
                )
            }

            if (windowInfo.useTwoPane) {
                item(
                    span = { GridItemSpan(columns) },
                    contentType = "hero"
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        WelcomeMascotCard(
                            mascotMood = mascotMood,
                            mascotSize = windowInfo.mascotHeaderSize,
                            audioEngine = audioEngine,
                            isSmallPhone = false,
                            isUltraCompact = false,
                            onTapMascot = {
                                audioEngine.playStar()
                                mascotMood = MascotMood.WAVING
                                audioEngine.speakEnglish("Hello Little Star! I am Bobo! Tap any card to play and learn!")
                            },
                            modifier = Modifier.weight(1.35f)
                        )
                        Box(modifier = Modifier.weight(1f)) {
                            ContinueLearningSpotlightCard(
                                continueLearning = continueLearning,
                                isTwoPane = true,
                                onClick = {
                                    audioEngine.playStar()
                                    onContinueLearning(continueLearning)
                                }
                            )
                        }
                    }
                }
            } else {
                item(
                    span = { GridItemSpan(columns) },
                    contentType = "hero_mascot"
                ) {
                    WelcomeMascotCard(
                        mascotMood = mascotMood,
                        mascotSize = windowInfo.mascotHeaderSize,
                        audioEngine = audioEngine,
                        isSmallPhone = windowInfo.isSmallPhone,
                        isUltraCompact = windowInfo.isUltraCompact,
                        onTapMascot = {
                            audioEngine.playStar()
                            mascotMood = MascotMood.WAVING
                            audioEngine.speakEnglish("Hello Little Star! I am Bobo! Tap any card to play and learn!")
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                item(
                    span = { GridItemSpan(columns) },
                    contentType = "hero_spotlight"
                ) {
                    ContinueLearningSpotlightCard(
                        continueLearning = continueLearning,
                        isTwoPane = false,
                        onClick = {
                            audioEngine.playStar()
                            onContinueLearning(continueLearning)
                        }
                    )
                }
            }

            item(
                span = { GridItemSpan(columns) },
                contentType = "quick_adventures"
            ) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    items(quickShortcuts, key = { it.id }) { shortcut ->
                        Surface(
                            onClick = {
                                audioEngine.playTap()
                                shortcut.onClick()
                            },
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = shortcut.containerColor,
                            border = BorderStroke(1.5.dp, shortcut.accentColor.copy(alpha = 0.45f)),
                            shadowElevation = LittleGeniusElevation.subtle,
                            modifier = Modifier
                                .heightIn(min = 66.dp)
                                .widthIn(max = if (windowInfo.isUltraCompact) 180.dp else 260.dp)
                                .testTag("home_shortcut_${shortcut.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Surface(
                                    shape = CircleShape,
                                    color = colors.surface.copy(alpha = 0.9f),
                                    modifier = Modifier.size(38.dp)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(
                                            imageVector = shortcut.icon,
                                            contentDescription = null,
                                            tint = shortcut.accentColor,
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                                Column {
                                    Text(
                                        text = shortcut.title,
                                        style = MaterialTheme.typography.titleMedium,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = shortcut.subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }
            }

            item(
                span = { GridItemSpan(columns) },
                contentType = "section_title"
            ) {
                Text(
                    text = "Explore & Play",
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            items(
                items = categoryTiles,
                key = { it.id },
                contentType = { tile ->
                    if (columns == 2 && tile.id == "my_stars") "wide_tile" else "tile"
                },
                span = { tile ->
                    when {
                        columns == 2 && tile.id == "my_stars" -> GridItemSpan(2)
                        else -> GridItemSpan(1)
                    }
                }
            ) { tile ->
                val resolvedSubtitle = if (tile.id == "my_stars") "$starsCount Stars Earned" else tile.subtitle
                val isWideSpan = columns == 2 && tile.id == "my_stars"
                if (isWideSpan) {
                    MontessoriWideCard(
                        title = tile.title,
                        subtitle = resolvedSubtitle,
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
                        subtitle = resolvedSubtitle,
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
                                    windowInfo.isWearOs -> 128.dp
                                    windowInfo.isSmallPhone -> 150.dp
                                    windowInfo.isTabletWidth -> 196.dp
                                    else -> 178.dp
                                }
                            ),
                        testTag = "home_tile_${tile.id}"
                    )
                }
            }

            item(
                span = { GridItemSpan(columns) },
                contentType = "spacer"
            ) {
                Spacer(modifier = Modifier.height(14.dp))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun HomeUtilityHeader(
    starsCount: Int,
    voiceEnabled: Boolean,
    isEyeComfortActive: Boolean,
    windowInfo: WindowAdaptiveInfo,
    onStarsClick: () -> Unit,
    onToggleEyeComfort: () -> Unit,
    onToggleVoice: () -> Unit,
    onParentClick: () -> Unit
) {
    val colors = AppTheme.colors
    val buttonSize = windowInfo.minTouchTarget
    val isCompact = windowInfo.isSmallPhone || windowInfo.isUltraCompact
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Surface(
            onClick = onStarsClick,
            shape = RoundedCornerShape(50),
            color = colors.highlightContainer,
            border = BorderStroke(1.5.dp, colors.highlight.copy(alpha = 0.6f)),
            shadowElevation = LittleGeniusElevation.subtle,
            modifier = Modifier
                .heightIn(min = buttonSize)
                .testTag("home_stars_pill")
        ) {
            Row(
                modifier = Modifier.padding(
                    horizontal = if (isCompact) 10.dp else 14.dp,
                    vertical = 8.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Star,
                    contentDescription = "My Learning Stars",
                    tint = colors.highlight,
                    modifier = Modifier.size(20.dp)
                )
                Text(
                    text = if (isCompact) "$starsCount" else "$starsCount Stars",
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (isCompact) 15.sp else 17.sp
                    ),
                    color = colors.textPrimary
                )
            }
        }

        FlowRow(
            horizontalArrangement = Arrangement.spacedBy(if (isCompact) 6.dp else 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Surface(
                onClick = onToggleEyeComfort,
                shape = CircleShape,
                color = if (isEyeComfortActive) colors.tertiaryContainer else colors.surface,
                border = BorderStroke(
                    1.5.dp,
                    if (isEyeComfortActive) colors.tertiary else colors.outline
                ),
                shadowElevation = LittleGeniusElevation.subtle,
                modifier = Modifier
                    .size(buttonSize)
                    .testTag("home_eye_comfort_toggle")
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Rounded.Visibility,
                        contentDescription = if (isEyeComfortActive) {
                            "Baby Eye Comfort Theme active, tap to switch"
                        } else {
                            "Enable Baby Eye Comfort Theme"
                        },
                        tint = if (isEyeComfortActive) colors.tertiary else colors.textSecondary
                    )
                }
            }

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
                    .size(buttonSize)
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
                    .heightIn(min = buttonSize)
                    .testTag("parent_dashboard_button")
            ) {
                Row(
                    modifier = Modifier.padding(
                        horizontal = if (isCompact) 10.dp else 14.dp,
                        vertical = 8.dp
                    ),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(5.dp)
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
                        color = colors.textSecondary
                    )
                }
            }
        }
    }
}

@Composable
private fun TapBoboPill(
    audioEngine: AudioEngine,
    onTapMascot: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    val isSpeaking by audioEngine.isSpeaking.collectAsStateWithLifecycle()
    Surface(
        onClick = onTapMascot,
        shape = RoundedCornerShape(50),
        color = colors.infoContainer.copy(alpha = 0.72f),
        modifier = modifier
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

@Composable
private fun WelcomeMascotCard(
    mascotMood: MascotMood,
    mascotSize: androidx.compose.ui.unit.Dp,
    audioEngine: AudioEngine,
    isSmallPhone: Boolean,
    isUltraCompact: Boolean,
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
        if (isUltraCompact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                BabyElephantMascot(
                    mood = mascotMood,
                    onTap = onTapMascot,
                    modifier = Modifier
                        .size(mascotSize)
                        .testTag("home_mascot_elephant")
                )
                Text(
                    text = stringResource(id = R.string.home_welcome_title),
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 18.sp),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(id = R.string.home_welcome_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                TapBoboPill(
                    audioEngine = audioEngine,
                    onTapMascot = onTapMascot
                )
            }
        } else {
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
                        .testTag("home_mascot_elephant")
                )

                Column(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(5.dp)
                ) {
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
                    TapBoboPill(
                        audioEngine = audioEngine,
                        onTapMascot = onTapMascot,
                        modifier = Modifier.padding(top = 2.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ContinueLearningSpotlightCard(
    continueLearning: ContinueLearningInfo,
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
                    color = colors.textSecondary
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
                        color = colors.textSecondary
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
                    animateSubject = false,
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

            Spacer(modifier = Modifier.height(6.dp))

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontFamily = if (isHindi) DevanagariFontFamily else FredokaFontFamily,
                        fontSize = if (isSmallPhone) 16.sp else 18.sp
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontFamily = if (isHindi) DevanagariFontFamily else NunitoFontFamily
                    ),
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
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
                animateSubject = false,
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
                    color = colors.textSecondary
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
