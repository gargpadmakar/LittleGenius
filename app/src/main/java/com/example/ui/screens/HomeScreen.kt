package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.GridItemSpan
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.grid.rememberLazyGridState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.automirrored.rounded.MenuBook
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
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.audio.AudioEngine
import com.example.domain.model.ContinueLearningInfo
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.ui.components.BabyElephantMascot
import com.example.ui.components.PlayfulGridIconBadge
import com.example.ui.components.SoundWaveIndicator
import com.example.ui.components.platformFocusRing
import com.example.ui.components.playfulGridCardBackdrop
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
    onOpenParentDashboard: () -> Unit,
    playGreeting: Boolean = true
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors

    var mascotMood by remember { mutableStateOf(MascotMood.WELCOME) }

    LaunchedEffect(playGreeting) {
        if (!playGreeting) return@LaunchedEffect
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
                badge = "A–Z",
                illustrationKey = "english_abcd_hero",
                containerColor = colors.secondaryContainer,
                accentColor = colors.secondary,
                onClick = onOpenEnglishAbcd
            ),
            HomeCategoryTile(
                id = "hindi_varnamala",
                categoryId = LearningCategory.HINDI_SWAR.id,
                title = "Hindi वर्णमाला",
                subtitle = "स्वर और व्यंजन",
                badge = "अ–ज्ञ",
                illustrationKey = "hindi_varnamala_hero",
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
                subtitle = "Actions & Sentences",
                badge = "34",
                illustrationKey = "first_words_hero",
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
    val isCompactHero = windowInfo.isCompactHeight || windowInfo.isTv || windowInfo.isCar || windowInfo.isXr
    val showCarRail = windowInfo.isCar && windowInfo.widthDp >= 720.dp

    Row(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (showCarRail) {
            CarQuickNavigationRail(
                voiceEnabled = voiceEnabled,
                onStoryTime = {
                    audioEngine.playTap()
                    onOpenStoryTime()
                },
                onDailyJourney = {
                    audioEngine.playTap()
                    onOpenDailyJourney()
                },
                onGames = {
                    audioEngine.playTap()
                    onOpenGames()
                },
                onStars = {
                    audioEngine.playTap()
                    onOpenMyStars()
                },
                onToggleVoice = onToggleVoice,
                onParent = {
                    audioEngine.playTap()
                    onOpenParentDashboard()
                }
            )
        }

        BoxWithConstraints(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight(),
            contentAlignment = Alignment.TopCenter
        ) {
            val gridGap = when {
                windowInfo.isWearOs -> 8.dp
                windowInfo.isSmallPhone -> 10.dp
                windowInfo.isTv || windowInfo.isXr -> 16.dp
                else -> 14.dp
            }
            val hStart = if (showCarRail) 18.dp else windowInfo.horizontalPadding
            val hEnd = windowInfo.horizontalPadding
            val containerWidth = maxWidth.coerceAtMost(windowInfo.maxReadableWidth)
            val cellWidth = ((containerWidth - hStart - hEnd - gridGap * (columns - 1)) / columns).coerceAtLeast(110.dp)
            val fontScaleBoost = LocalDensity.current.fontScale.coerceIn(1f, 1.45f)
            val extraTextHeight = ((fontScaleBoost - 1f) * 44f).dp
            val baseTileHeight = when {
                windowInfo.isWearOs -> 124.dp
                columns == 1 -> 146.dp
                windowInfo.isTv || windowInfo.isCar || windowInfo.isXr ->
                    (cellWidth * 0.76f).coerceIn(178.dp, 208.dp)
                windowInfo.isCompactHeight ->
                    (cellWidth * 0.84f).coerceIn(172.dp, 200.dp)
                columns == 2 ->
                    (cellWidth * 1.18f).coerceIn(192.dp, 222.dp)
                else ->
                    (cellWidth * 0.92f).coerceIn(190.dp, 222.dp)
            }
            val tileHeight = baseTileHeight + extraTextHeight
            val tileIllustrationSize = when {
                windowInfo.isWearOs -> 50.dp
                columns == 1 -> 62.dp
                else -> (cellWidth * 0.40f).coerceIn(60.dp, 86.dp)
            }

            val gridState = rememberLazyGridState()
            val shortcutHeight = (if (isCompactHero) 60.dp else 68.dp) + ((fontScaleBoost - 1f) * 26f).dp
            LazyVerticalGrid(
                state = gridState,
                columns = GridCells.Fixed(columns),
                contentPadding = PaddingValues(
                    start = hStart,
                    end = hEnd,
                    top = if (isCompactHero) AppSpacing.xs else AppSpacing.sm,
                    bottom = AppSpacing.md
                ),
                horizontalArrangement = Arrangement.spacedBy(gridGap),
                verticalArrangement = Arrangement.spacedBy(gridGap),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = windowInfo.maxReadableWidth)
            ) {
                item(
                    key = "header",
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
                        key = "hero",
                        span = { GridItemSpan(columns) },
                        contentType = "hero"
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            WelcomeMascotCard(
                                mascotMood = mascotMood,
                                mascotSize = windowInfo.mascotHeaderSize,
                                audioEngine = audioEngine,
                                isSmallPhone = false,
                                isUltraCompact = false,
                                isCompactHero = isCompactHero,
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
                                    isUltraCompact = false,
                                    isCompactHero = isCompactHero,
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
                        key = "hero_mascot",
                        span = { GridItemSpan(columns) },
                        contentType = "hero_mascot"
                    ) {
                        WelcomeMascotCard(
                            mascotMood = mascotMood,
                            mascotSize = if (windowInfo.widthTier == WindowWidthTier.STANDARD_PHONE && !isCompactHero) 88.dp else windowInfo.mascotHeaderSize,
                            audioEngine = audioEngine,
                            isSmallPhone = windowInfo.isSmallPhone,
                            isUltraCompact = windowInfo.isUltraCompact,
                            isCompactHero = isCompactHero,
                            onTapMascot = {
                                audioEngine.playStar()
                                mascotMood = MascotMood.WAVING
                                audioEngine.speakEnglish("Hello Little Star! I am Bobo! Tap any card to play and learn!")
                            },
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                    item(
                        key = "hero_spotlight",
                        span = { GridItemSpan(columns) },
                        contentType = "hero_spotlight"
                    ) {
                        ContinueLearningSpotlightCard(
                            continueLearning = continueLearning,
                            isTwoPane = false,
                            isUltraCompact = windowInfo.isUltraCompact,
                            isCompactHero = isCompactHero,
                            onClick = {
                                audioEngine.playStar()
                                onContinueLearning(continueLearning)
                            }
                        )
                    }
                }

                item(
                    key = "quick_adventures",
                    span = { GridItemSpan(columns) },
                    contentType = "quick_adventures"
                ) {
                    when {
                        windowInfo.isWearOs -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                quickShortcuts.forEach { shortcut ->
                                    QuickShortcutCard(
                                        shortcut = shortcut,
                                        compact = true,
                                        isCompactHero = isCompactHero,
                                        audioEngine = audioEngine,
                                        modifier = Modifier.fillMaxWidth()
                                    )
                                }
                            }
                        }
                        windowInfo.useTwoPane -> {
                            Row(
                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                quickShortcuts.forEach { shortcut ->
                                    QuickShortcutCard(
                                        shortcut = shortcut,
                                        compact = false,
                                        isCompactHero = isCompactHero,
                                        audioEngine = audioEngine,
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(shortcutHeight + 4.dp)
                                    )
                                }
                            }
                        }
                        else -> {
                            Column(
                                verticalArrangement = Arrangement.spacedBy(10.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                quickShortcuts.chunked(2).forEach { pair ->
                                    Row(
                                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                                        modifier = Modifier.fillMaxWidth()
                                    ) {
                                        pair.forEach { shortcut ->
                                            QuickShortcutCard(
                                                shortcut = shortcut,
                                                compact = true,
                                                isCompactHero = isCompactHero,
                                                audioEngine = audioEngine,
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .height(shortcutHeight)
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }

                item(
                    key = "section_title",
                    span = { GridItemSpan(columns) },
                    contentType = "section_title"
                ) {
                    Text(
                        text = "Explore & Play",
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontSize = if (windowInfo.isWearOs) 17.sp else if (windowInfo.isTv) 22.sp else 20.sp
                        ),
                        color = colors.textPrimary,
                        modifier = Modifier.padding(top = 2.dp)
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
                            illustrationSize = tileIllustrationSize,
                            containerColor = tile.containerColor,
                            accentColor = tile.accentColor,
                            isHindi = tile.isHindi,
                            windowInfo = windowInfo,
                            onClick = {
                                audioEngine.playTap()
                                tile.onClick()
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(tileHeight),
                            testTag = "home_tile_${tile.id}"
                        )
                    }
                }

                item(
                    key = "bottom_spacer",
                    span = { GridItemSpan(columns) },
                    contentType = "spacer"
                ) {
                    Spacer(modifier = Modifier.height(14.dp))
                }
            }
        }
    }
}

@Composable
private fun CarQuickNavigationRail(
    voiceEnabled: Boolean,
    onStoryTime: () -> Unit,
    onDailyJourney: () -> Unit,
    onGames: () -> Unit,
    onStars: () -> Unit,
    onToggleVoice: () -> Unit,
    onParent: () -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        color = colors.surfaceElevated,
        border = BorderStroke(1.dp, colors.outline),
        modifier = Modifier
            .width(84.dp)
            .fillMaxHeight()
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 14.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.SpaceBetween,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CarRailButton(
                    icon = Icons.Rounded.Home,
                    label = "Home",
                    containerColor = colors.primaryContainer,
                    tint = colors.primary,
                    onClick = {},
                    modifier = Modifier.testTag("car_rail_home")
                )
                CarRailButton(
                    icon = Icons.AutoMirrored.Rounded.MenuBook,
                    label = "Stories",
                    containerColor = colors.lavenderContainer,
                    tint = colors.lavender,
                    onClick = onStoryTime,
                    modifier = Modifier.testTag("car_rail_stories")
                )
                CarRailButton(
                    icon = Icons.Rounded.Explore,
                    label = "Journey",
                    containerColor = colors.secondaryContainer,
                    tint = colors.secondary,
                    onClick = onDailyJourney,
                    modifier = Modifier.testTag("car_rail_journey")
                )
                CarRailButton(
                    icon = Icons.Rounded.Star,
                    label = "Stars",
                    containerColor = colors.highlightContainer,
                    tint = colors.highlight,
                    onClick = onStars,
                    modifier = Modifier.testTag("car_rail_stars")
                )
            }
            Column(
                verticalArrangement = Arrangement.spacedBy(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                CarRailButton(
                    icon = if (voiceEnabled) Icons.AutoMirrored.Rounded.VolumeUp else Icons.AutoMirrored.Rounded.VolumeOff,
                    label = "Audio",
                    containerColor = if (voiceEnabled) colors.infoContainer else colors.surface,
                    tint = colors.info,
                    onClick = onToggleVoice,
                    modifier = Modifier.testTag("car_rail_audio")
                )
                CarRailButton(
                    icon = Icons.Rounded.Lock,
                    label = "Parent",
                    containerColor = colors.surface,
                    tint = colors.textSecondary,
                    onClick = onParent,
                    modifier = Modifier.testTag("car_rail_parent")
                )
            }
        }
    }
}

@Composable
private fun CarRailButton(
    icon: ImageVector,
    label: String,
    containerColor: Color,
    tint: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(18.dp),
        color = containerColor,
        border = BorderStroke(1.5.dp, tint.copy(alpha = 0.45f)),
        modifier = modifier
            .size(64.dp)
            .platformFocusRing(tint, RoundedCornerShape(18.dp))
    ) {
        Column(
            modifier = Modifier.fillMaxSize().padding(4.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(imageVector = icon, contentDescription = label, tint = tint, modifier = Modifier.size(24.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = colors.textPrimary,
                textAlign = TextAlign.Center
            )
        }
    }
}

@Composable
private fun QuickShortcutCard(
    shortcut: QuickAdventureShortcut,
    compact: Boolean,
    isCompactHero: Boolean,
    audioEngine: AudioEngine,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        onClick = {
            audioEngine.playTap()
            shortcut.onClick()
        },
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = shortcut.containerColor,
        border = BorderStroke(1.5.dp, shortcut.accentColor.copy(alpha = 0.45f)),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
        modifier = modifier
            .heightIn(min = if (compact || isCompactHero) 54.dp else 66.dp)
            .platformFocusRing(shortcut.accentColor)
            .testTag("home_shortcut_${shortcut.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(
                    horizontal = if (compact) 10.dp else 14.dp,
                    vertical = if (compact || isCompactHero) 8.dp else 10.dp
                ),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(if (compact) 8.dp else 10.dp)
        ) {
            Surface(
                shape = CircleShape,
                color = colors.surface.copy(alpha = 0.9f),
                modifier = Modifier.size(if (compact || isCompactHero) 32.dp else 38.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = shortcut.icon,
                        contentDescription = null,
                        tint = shortcut.accentColor,
                        modifier = Modifier.size(if (compact || isCompactHero) 17.dp else 20.dp)
                    )
                }
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = shortcut.title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontSize = if (compact) 14.sp else 16.sp
                    ),
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = shortcut.subtitle,
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = if (compact) 12.sp else 13.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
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
    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
        val singleRow = !windowInfo.isWearOs && maxWidth >= 280.dp
        val tightPhone = maxWidth < 430.dp
        val ultraTight = maxWidth < 312.dp
        val buttonSize = if (windowInfo.isWearOs || tightPhone) 48.dp else windowInfo.minTouchTarget
        val hPillPad = if (windowInfo.isWearOs || tightPhone) 10.dp else 14.dp
        val actionGap = if (windowInfo.isWearOs || tightPhone) 6.dp else 8.dp

        @Composable
        fun StarsPill() {
            Surface(
                onClick = onStarsClick,
                shape = RoundedCornerShape(50),
                color = colors.highlightContainer,
                border = BorderStroke(1.5.dp, colors.highlight.copy(alpha = 0.6f)),
                shadowElevation = LittleGeniusElevation.subtle,
                modifier = Modifier
                    .heightIn(min = buttonSize)
                    .platformFocusRing(colors.highlight, RoundedCornerShape(50))
                    .testTag("home_stars_pill")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = hPillPad, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "My Learning Stars",
                        tint = colors.highlight,
                        modifier = Modifier.size(if (tightPhone) 18.dp else 20.dp)
                    )
                    Text(
                        text = if (windowInfo.isWearOs || ultraTight) "$starsCount" else "$starsCount Stars",
                        style = MaterialTheme.typography.titleMedium.copy(
                            fontSize = if (windowInfo.isWearOs || tightPhone) 14.sp else 17.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }
        }

        @Composable
        fun EyeButton() {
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
                    .platformFocusRing(colors.tertiary, CircleShape)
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
                        tint = if (isEyeComfortActive) colors.tertiary else colors.textSecondary,
                        modifier = Modifier.size(if (tightPhone) 21.dp else 24.dp)
                    )
                }
            }
        }

        @Composable
        fun AudioButton() {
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
                    .platformFocusRing(colors.info, CircleShape)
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
                        tint = if (voiceEnabled) colors.textPrimary else colors.textSecondary,
                        modifier = Modifier.size(if (tightPhone) 21.dp else 24.dp)
                    )
                }
            }
        }

        @Composable
        fun ParentsPill() {
            Surface(
                onClick = onParentClick,
                shape = RoundedCornerShape(50),
                color = colors.surface,
                border = BorderStroke(1.5.dp, colors.outline),
                shadowElevation = LittleGeniusElevation.subtle,
                modifier = Modifier
                    .heightIn(min = buttonSize)
                    .platformFocusRing(colors.primary, RoundedCornerShape(50))
                    .testTag("parent_dashboard_button")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = hPillPad, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Lock,
                        contentDescription = "Parent Dashboard",
                        tint = colors.textSecondary,
                        modifier = Modifier.size(if (tightPhone) 16.dp else 18.dp)
                    )
                    if (!windowInfo.isWearOs && !ultraTight) {
                        Text(
                            text = "Parents",
                            style = MaterialTheme.typography.labelLarge.copy(
                                fontSize = if (tightPhone) 13.sp else 14.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        if (singleRow) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                StarsPill()
                Row(
                    horizontalArrangement = Arrangement.spacedBy(actionGap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    EyeButton()
                    AudioButton()
                    ParentsPill()
                }
            }
        } else {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                StarsPill()
                EyeButton()
                AudioButton()
                ParentsPill()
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
    isCompactHero: Boolean,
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
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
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
                    style = MaterialTheme.typography.titleLarge.copy(fontSize = 17.sp),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
                Text(
                    text = stringResource(id = R.string.home_welcome_subtitle),
                    style = MaterialTheme.typography.bodySmall,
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
                    .padding(
                        horizontal = if (isSmallPhone) 12.dp else 14.dp,
                        vertical = if (isCompactHero) 10.dp else 12.dp
                    ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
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
                    verticalArrangement = Arrangement.spacedBy(if (isCompactHero) 3.dp else 4.dp)
                ) {
                    Text(
                        text = stringResource(id = R.string.home_welcome_title),
                        style = MaterialTheme.typography.headlineLarge.copy(
                            fontSize = if (isSmallPhone || isCompactHero) 20.sp else 22.sp,
                            lineHeight = if (isSmallPhone || isCompactHero) 25.sp else 28.sp
                        ),
                        color = colors.textPrimary
                    )
                    Text(
                        text = stringResource(id = R.string.home_welcome_subtitle),
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontSize = if (isSmallPhone || isCompactHero) 14.sp else 15.sp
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
    isUltraCompact: Boolean,
    isCompactHero: Boolean,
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
            .platformFocusRing(colors.highlight)
            .testTag("start_learning_button")
    ) {
        if (isTwoPane || isUltraCompact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(
                        when {
                            isUltraCompact -> 12.dp
                            isCompactHero -> 12.dp
                            else -> 18.dp
                        }
                    ),
                verticalArrangement = Arrangement.spacedBy(if (isUltraCompact || isCompactHero) 6.dp else 10.dp),
                horizontalAlignment = if (isUltraCompact) Alignment.CenterHorizontally else Alignment.Start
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
                        modifier = Modifier.size(if (isUltraCompact) 36.dp else if (isCompactHero) 40.dp else 48.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.Rounded.PlayArrow,
                                contentDescription = "Continue Learning",
                                tint = colors.highlight,
                                modifier = Modifier.size(if (isUltraCompact) 22.dp else 28.dp)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                        contentDescription = null,
                        tint = colors.textPrimary,
                        modifier = Modifier.size(if (isUltraCompact) 20.dp else 24.dp)
                    )
                }
                Text(
                    text = stringResource(id = R.string.home_start_learning),
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontSize = if (isUltraCompact) 16.sp else if (isCompactHero) 18.sp else 20.sp
                    ),
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold,
                    textAlign = if (isUltraCompact) TextAlign.Center else TextAlign.Start
                )
                val detailText = "${continueLearning.category.title} • ${continueLearning.lastItemLabel}"
                val detailSize = if (isUltraCompact) 13.sp else 15.sp
                Text(
                    text = detailText,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontSize = detailSize,
                        lineHeight = detailSize * (if (detailText.containsDevanagari()) 1.42f else 1.30f),
                        fontFamily = fontFamilyFor(detailText, NunitoFontFamily)
                    ),
                    color = colors.textPrimary.copy(alpha = 0.88f),
                    textAlign = if (isUltraCompact) TextAlign.Center else TextAlign.Start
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
                    val detailText = "${continueLearning.category.title} • ${continueLearning.lastItemLabel}"
                    Text(
                        text = detailText,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            fontFamily = fontFamilyFor(detailText, NunitoFontFamily),
                            lineHeight = if (detailText.containsDevanagari()) 23.sp else 20.sp
                        ),
                        color = colors.textPrimary.copy(alpha = 0.88f)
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
    illustrationSize: androidx.compose.ui.unit.Dp,
    containerColor: Color,
    accentColor: Color,
    isHindi: Boolean,
    windowInfo: WindowAdaptiveInfo,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = ""
) {
    val colors = AppTheme.colors
    val compactCard = windowInfo.isWearOs || windowInfo.isSmallPhone
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.48f)),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
        modifier = modifier
            .platformFocusRing(accentColor)
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .playfulGridCardBackdrop(containerColor = containerColor, accentColor = accentColor)
                .padding(
                    start = if (windowInfo.isWearOs) 8.dp else if (windowInfo.isSmallPhone) 10.dp else 12.dp,
                    end = if (windowInfo.isWearOs) 8.dp else if (windowInfo.isSmallPhone) 10.dp else 12.dp,
                    top = if (windowInfo.isWearOs) 8.dp else 11.dp,
                    bottom = if (windowInfo.isWearOs) 10.dp else 13.dp
                )
        ) {
            if (badge.isNotEmpty()) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = accentColor,
                    modifier = Modifier.align(Alignment.TopEnd)
                ) {
                    Text(
                        text = badge,
                        style = MaterialTheme.typography.labelLarge.copy(
                            fontFamily = if (isHindi || badge.containsDevanagari()) DevanagariFontFamily else FredokaFontFamily,
                            fontSize = if (windowInfo.isWearOs) 9.sp else 11.sp,
                            lineHeight = if (windowInfo.isWearOs) 13.sp else 16.sp
                        ),
                        color = colors.contrastContentOn(accentColor),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp),
                        maxLines = 1,
                        softWrap = false
                    )
                }
            }

            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.SpaceBetween
            ) {
                PlayfulGridIconBadge(
                    illustrationKey = illustrationKey,
                    accentColor = accentColor,
                    badgeSize = illustrationSize,
                    animateSubject = false,
                    modifier = Modifier.padding(top = if (badge.isNotEmpty() && !windowInfo.isWearOs) 10.dp else 0.dp)
                )

                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 4.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(2.dp)
                ) {
                    val titleSize = when {
                        windowInfo.isWearOs -> 13.sp
                        compactCard -> 15.sp
                        windowInfo.isCar -> 18.sp
                        else -> 16.sp
                    }
                    val titleIsDeva = isHindi || title.containsDevanagari()
                    val subtitleIsDeva = isHindi || subtitle.containsDevanagari()
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge.copy(
                            fontFamily = if (titleIsDeva) DevanagariFontFamily else FredokaFontFamily,
                            fontSize = titleSize,
                            lineHeight = titleSize * (if (titleIsDeva) 1.32f else 1.18f)
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Bold,
                        maxLines = if (windowInfo.isWearOs) 1 else 2,
                        overflow = TextOverflow.Ellipsis
                    )
                    val subtitleSize = if (windowInfo.isWearOs) 11.sp else 13.sp
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = if (subtitleIsDeva) DevanagariFontFamily else NunitoFontFamily,
                            fontSize = subtitleSize,
                            lineHeight = if (subtitleIsDeva) {
                                if (windowInfo.isWearOs) 16.sp else 19.sp
                            } else {
                                if (windowInfo.isWearOs) 14.sp else 16.sp
                            }
                        ),
                        color = if (subtitleIsDeva) colors.textPrimary.copy(alpha = 0.84f) else colors.textSecondary,
                        textAlign = TextAlign.Center,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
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
        color = Color.Transparent,
        border = BorderStroke(1.5.dp, accentColor.copy(alpha = 0.48f)),
        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 108.dp)
            .platformFocusRing(accentColor)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .playfulGridCardBackdrop(containerColor = containerColor, accentColor = accentColor)
                .padding(horizontal = 16.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            PlayfulGridIconBadge(
                illustrationKey = illustrationKey,
                accentColor = accentColor,
                badgeSize = 72.dp,
                animateSubject = false
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = fontFamilyFor(title, FredokaFontFamily)
                    ),
                    color = colors.textPrimary
                )
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.bodyLarge.copy(
                        fontFamily = fontFamilyFor(subtitle, NunitoFontFamily),
                        lineHeight = if (subtitle.containsDevanagari()) 23.sp else 22.sp
                    ),
                    color = if (subtitle.containsDevanagari()) colors.textPrimary.copy(alpha = 0.86f) else colors.textSecondary
                )
            }
            Surface(
                shape = CircleShape,
                color = colors.surface.copy(alpha = 0.92f),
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
