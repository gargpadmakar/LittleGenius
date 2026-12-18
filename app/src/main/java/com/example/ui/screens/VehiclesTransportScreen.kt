package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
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
import androidx.compose.material.icons.rounded.MusicNote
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
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningStage
import com.example.domain.model.MascotMood
import com.example.domain.model.TransportCategory
import com.example.domain.model.VehicleItem
import com.example.ui.components.*
import com.example.ui.theme.*

private enum class VehiclePlayMode(val label: String) {
    SORT("Sort by Land, Air, Water & Rail"),
    MATCH("Match Vehicles")
}

@Composable
fun VehiclesTransportScreen(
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

    val allVehicles = CurriculumCatalog.vehicles
    var selectedTransportFilter by remember { mutableStateOf<TransportCategory?>(null) }
    val filteredVehicles = remember(selectedTransportFilter) {
        selectedTransportFilter?.let { cat -> allVehicles.filter { it.transportCategory == cat } }
            ?: allVehicles
    }

    var activeStage by remember { mutableStateOf(LearningStage.LEARN) }
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, filteredVehicles.lastIndex)) }
    var playMode by remember { mutableStateOf(VehiclePlayMode.SORT) }

    var celebrateBurst by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("Tap any vehicle to hear how it zooms and rolls!") }
    var mascotMood by remember { mutableStateOf(MascotMood.HAPPY_JUMP) }

    var quizRoundKey by remember { mutableIntStateOf(0) }
    var sortRoundKey by remember { mutableIntStateOf(0) }
    var matchRoundKey by remember { mutableIntStateOf(0) }

    val activeVehicle = filteredVehicles[currentIndex.coerceIn(0, filteredVehicles.lastIndex)]
    val activeAccent = colors.flashcardAccent(activeVehicle.accentColor)
    val activeFill = colors.flashcardTint(activeVehicle.cardColor, activeVehicle.accentColor)

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.VEHICLES_TRANSPORT)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stopSpeaking()
        }
    }

    LaunchedEffect(activeStage, currentIndex, selectedTransportFilter) {
        if (activeStage == LearningStage.LEARN || activeStage == LearningStage.LISTEN) {
            onCardViewed(
                activeVehicle.id,
                LearningCategory.VEHICLES_TRANSPORT,
                "${activeVehicle.englishName} – ${activeVehicle.hindiName}",
                currentIndex
            )
            mascotMessage = "${activeVehicle.englishName} (${activeVehicle.transportCategory.label}) goes ${activeVehicle.soundDescription}!"
            mascotMood = MascotMood.HAPPY_JUMP
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish(activeVehicle.spokenEnglish)
            }
        }
    }

    val quizPrompts = remember(quizRoundKey, colors) {
        buildVehicleQuizPrompts(allVehicles, colors)
    }
    val sortItems = remember(sortRoundKey, colors) {
        allVehicles.shuffled().take(6).map { vehicle ->
            ReusableSortItem(
                id = vehicle.id,
                title = vehicle.englishName,
                hindiTitle = vehicle.hindiName,
                illustrationKey = vehicle.illustrationKey,
                correctBucketId = vehicle.transportCategory.name,
                spokenText = vehicle.spokenEnglish,
                accentColor = colors.flashcardAccent(vehicle.accentColor),
                cardColor = colors.flashcardTint(vehicle.cardColor, vehicle.accentColor)
            )
        }
    }
    val sortBuckets = remember(colors) {
        listOf(
            ReusableSortBucket(TransportCategory.ROAD.name, "Road", "सड़क", colors.secondary, colors.secondaryContainer),
            ReusableSortBucket(TransportCategory.AIR.name, "Air", "हवा", colors.info, colors.infoContainer),
            ReusableSortBucket(TransportCategory.WATER.name, "Water", "पानी", colors.tertiary, colors.tertiaryContainer),
            ReusableSortBucket(TransportCategory.RAILWAY.name, "Railway", "पटरी", colors.lavender, colors.lavenderContainer)
        )
    }
    val matchPairs = remember(matchRoundKey, colors) {
        allVehicles.shuffled().take(3).map { v ->
            ReusableMatchPair(
                id = v.id,
                promptLabel = "${v.englishName}\n${v.hindiName}",
                illustrationKey = v.illustrationKey,
                spokenLabel = v.englishName,
                accentColor = colors.flashcardAccent(v.accentColor),
                cardColor = colors.flashcardTint(v.cardColor, v.accentColor)
            )
        }
    }
    val revisionItems = remember(colors) {
        allVehicles.map { v ->
            ReusableRevisionItem(
                id = v.id,
                englishTitle = v.englishName,
                hindiTitle = v.hindiName,
                detailHint = "${v.transportCategory.label} • ${v.soundDescription}",
                illustrationKey = v.illustrationKey,
                spokenEnglish = v.spokenEnglish,
                spokenHindi = v.spokenHindi,
                vehicleSfxKey = v.vehicleSfxKey,
                accentColor = colors.flashcardAccent(v.accentColor),
                cardColor = colors.flashcardTint(v.cardColor, v.accentColor)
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
                title = "Vehicles & Transport",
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
                testTagPrefix = "vehicles",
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
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            item {
                                FilterChip(
                                    selected = selectedTransportFilter == null,
                                    onClick = {
                                        audioEngine.playTap()
                                        selectedTransportFilter = null
                                        currentIndex = 0
                                    },
                                    label = { Text("All (${allVehicles.size})") },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                            itemsIndexed(TransportCategory.entries) { _, cat ->
                                FilterChip(
                                    selected = selectedTransportFilter == cat,
                                    onClick = {
                                        audioEngine.playTap()
                                        selectedTransportFilter = cat
                                        currentIndex = 0
                                    },
                                    label = { Text(cat.label) },
                                    modifier = Modifier.heightIn(min = 48.dp)
                                )
                            }
                        }
                    }

                    when (activeStage) {
                        LearningStage.LEARN -> {
                            AnimatedContent(targetState = activeVehicle, label = "vehicle_card") { vehicle ->
                                val vAccent = colors.flashcardAccent(vehicle.accentColor)
                                val vFill = colors.flashcardTint(vehicle.cardColor, vehicle.accentColor)
                                val btnContent = colors.contrastContentOn(vAccent)

                                Surface(
                                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                                    color = colors.surface,
                                    border = BorderStroke(2.dp, vAccent.copy(alpha = 0.48f)),
                                    shadowElevation = LittleGeniusElevation.floating,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("vehicle_flashcard_${vehicle.id}")
                                ) {
                                    Column(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .background(vFill)
                                            .padding(if (windowInfo.isSmallPhone) 16.dp else 20.dp),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.SpaceBetween,
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = colors.surface.copy(alpha = 0.92f)
                                            ) {
                                                Text(
                                                    text = "${vehicle.transportCategory.label} • ${vehicle.transportCategory.hindiLabel}",
                                                    style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariFontFamily),
                                                    color = vAccent,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                            Surface(
                                                shape = RoundedCornerShape(50),
                                                color = colors.highlightContainer
                                            ) {
                                                Text(
                                                    text = vehicle.soundDescription,
                                                    style = MaterialTheme.typography.labelLarge,
                                                    color = colors.textPrimary,
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                                )
                                            }
                                        }

                                        CartoonIllustration(
                                            illustrationKey = vehicle.illustrationKey,
                                            accentColor = vAccent,
                                            modifier = Modifier.size(if (windowInfo.isSmallPhone) 140.dp else 172.dp)
                                        )

                                        Text(
                                            text = vehicle.englishName,
                                            style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp),
                                            color = colors.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                        Surface(
                                            shape = RoundedCornerShape(16.dp),
                                            color = colors.surface.copy(alpha = 0.94f),
                                            border = BorderStroke(1.25.dp, vAccent.copy(alpha = 0.40f))
                                        ) {
                                            Text(
                                                text = vehicle.hindiName,
                                                style = MaterialTheme.typography.headlineMedium.copy(
                                                    fontFamily = DevanagariFontFamily,
                                                    fontSize = 23.sp,
                                                    lineHeight = 32.sp
                                                ),
                                                color = colors.textPrimary,
                                                fontWeight = FontWeight.Bold,
                                                textAlign = TextAlign.Center,
                                                modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
                                            )
                                        }
                                        Text(
                                            text = vehicle.funFact,
                                            style = MaterialTheme.typography.bodyLarge,
                                            color = colors.textSecondary,
                                            textAlign = TextAlign.Center
                                        )

                                        BouncyPillButton(
                                            text = "Hear Sound (${vehicle.soundDescription})",
                                            icon = Icons.Rounded.MusicNote,
                                            containerColor = colors.highlightContainer,
                                            contentColor = colors.textPrimary,
                                            onClick = {
                                                audioEngine.playVehicleSound(vehicle.vehicleSfxKey)
                                            },
                                            modifier = Modifier.fillMaxWidth(),
                                            testTag = "vehicle_sfx_${vehicle.id}"
                                        )

                                        Row(
                                            modifier = Modifier.fillMaxWidth(),
                                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                                        ) {
                                            Surface(
                                                onClick = {
                                                    audioEngine.playTap()
                                                    audioEngine.speakEnglish(vehicle.spokenEnglish)
                                                },
                                                shape = RoundedCornerShape(LittleGeniusRadii.button),
                                                color = vAccent,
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
                                                    audioEngine.speakHindiAlwaysIfVoiceOn(vehicle.spokenHindi)
                                                },
                                                shape = RoundedCornerShape(LittleGeniusRadii.button),
                                                color = colors.surface,
                                                border = BorderStroke(1.5.dp, vAccent),
                                                modifier = Modifier
                                                    .weight(1f)
                                                    .heightIn(min = 50.dp)
                                            ) {
                                                Row(
                                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                                    horizontalArrangement = Arrangement.Center,
                                                    verticalAlignment = Alignment.CenterVertically
                                                ) {
                                                    Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear Hindi", tint = vAccent)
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
                                englishTitle = activeVehicle.englishName,
                                hindiTitle = activeVehicle.hindiName,
                                subtitle = "${activeVehicle.transportCategory.label} • ${activeVehicle.funFact}",
                                illustrationKey = activeVehicle.illustrationKey,
                                spokenEnglish = activeVehicle.spokenEnglish,
                                spokenHindi = activeVehicle.spokenHindi,
                                cardAccent = activeAccent,
                                cardFill = activeFill,
                                audioEngine = audioEngine,
                                isSpeaking = isSpeaking,
                                extraAudioLabel = "Hear Vehicle Sound (${activeVehicle.soundDescription})",
                                onExtraAudioClick = { audioEngine.playVehicleSound(activeVehicle.vehicleSfxKey) },
                                onNextItem = { currentIndex = (currentIndex + 1) % filteredVehicles.size },
                                onPreviousItem = { currentIndex = if (currentIndex == 0) filteredVehicles.lastIndex else currentIndex - 1 },
                                testTagPrefix = "vehicles"
                            )
                        }

                        LearningStage.IDENTIFY -> {
                            ReusableQuizBoard(
                                category = LearningCategory.VEHICLES_TRANSPORT,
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
                                testTagPrefix = "vehicles"
                            )
                        }

                        LearningStage.PLAY -> {
                            val minTouch = windowInfo.minTouchTarget.coerceAtLeast(48.dp)
                            val modeChip: @Composable (VehiclePlayMode, Modifier) -> Unit = { mode, chipModifier ->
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
                                    VehiclePlayMode.entries.forEach { mode ->
                                        modeChip(mode, Modifier.fillMaxWidth())
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    VehiclePlayMode.entries.forEach { mode ->
                                        modeChip(mode, Modifier.weight(1f))
                                    }
                                }
                            }

                            if (playMode == VehiclePlayMode.SORT) {
                                ReusableCategorySortingBoard(
                                    category = LearningCategory.VEHICLES_TRANSPORT,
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
                                    testTagPrefix = "vehicles"
                                )
                            } else {
                                ReusableMemoryMatchBoard(
                                    category = LearningCategory.VEHICLES_TRANSPORT,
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
                                    testTagPrefix = "vehicles"
                                )
                            }
                        }

                        LearningStage.REVISE -> {
                            ReusableRevisionDeck(
                                category = LearningCategory.VEHICLES_TRANSPORT,
                                allItems = revisionItems,
                                progressMap = itemProgressMap,
                                audioEngine = audioEngine,
                                onMarkRevised = onRevisionCompleted,
                                onCelebrateChange = { celebrateBurst = it },
                                onMascotFeedback = { msg ->
                                    mascotMessage = msg
                                    mascotMood = MascotMood.CELEBRATING
                                },
                                testTagPrefix = "vehicles"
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
                        currentIndex = if (currentIndex == 0) filteredVehicles.lastIndex else currentIndex - 1
                    },
                    onRepeat = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(activeVehicle.spokenEnglish)
                    },
                    onNext = {
                        audioEngine.playNext()
                        currentIndex = (currentIndex + 1) % filteredVehicles.size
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

private fun buildVehicleQuizPrompts(
    list: List<VehicleItem>,
    colors: AppColors
): List<ReusableQuizPrompt> {
    val selected = list.shuffled().take(5)
    return selected.mapIndexed { idx, target ->
        val distractors = list.filter { it.id != target.id }.shuffled().take(2)
        val options = (listOf(target) + distractors).shuffled().map { v ->
            ReusableOptionItem(
                id = v.id,
                title = v.englishName,
                subtitle = v.hindiName,
                illustrationKey = v.illustrationKey,
                accentColor = colors.flashcardAccent(v.accentColor),
                cardColor = colors.flashcardTint(v.cardColor, v.accentColor),
                isHindiSubtitle = true
            )
        }
        val isSoundPrompt = idx % 2 == 0
        ReusableQuizPrompt(
            targetItemId = target.id,
            promptTitle = if (isSoundPrompt) "Which vehicle makes this sound?" else "Guess the Vehicle!",
            promptSubtitle = if (isSoundPrompt) "${target.soundDescription} — Listen and tap!" else target.funFact,
            spokenPrompt = if (isSoundPrompt) {
                "Which vehicle makes the sound ${target.soundDescription}?"
            } else {
                "Which vehicle is this? ${target.funFact}"
            },
            promptIllustrationKey = if (isSoundPrompt) null else target.illustrationKey,
            vehicleSfxKey = if (isSoundPrompt) target.vehicleSfxKey else null,
            showIllustrationOnPrompt = false,
            correctOptionId = target.id,
            options = options,
            gentleHintText = "Listen closely! ${target.englishName} goes ${target.soundDescription}!"
        )
    }
}
