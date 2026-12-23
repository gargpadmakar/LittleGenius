package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.CurriculumCatalog
import com.example.domain.model.BodyPartItem
import com.example.domain.model.BodySafetyZoneLevel
import com.example.domain.model.BodySection
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.TouchSafetyType
import com.example.ui.components.ConfettiAndStarsBurst
import com.example.ui.components.FlashcardControlsBar
import com.example.ui.components.HumanBodyIllustration
import com.example.ui.components.MascotSpeechBanner
import com.example.ui.components.ToddlerTopBar
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private enum class MyBodyMode(val id: String, val label: String) {
    EXPLORE_BODY("explore_body", "Body Parts"),
    EXPLORE_FACE("explore_face", "Face Parts"),
    SAFE_TOUCH("safe_touch", "Good & Bad Touch"),
    TOUCH_GAME("touch_game", "Touch & Play"),
    QUIZ("quiz", "Body Quiz")
}

@Composable
fun MyBodyScreen(
    initialIndex: Int = 0,
    starsCount: Int,
    voiceEnabled: Boolean,
    autoSpeakOnCard: Boolean,
    audioEngine: AudioEngine,
    onCardViewed: (String, LearningCategory, String, Int) -> Unit,
    onEarnStar: (String, LearningCategory, Int) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    val bodyParts = CurriculumCatalog.externalBodyParts
    val faceParts = CurriculumCatalog.faceParts

    var activeMode by remember { mutableStateOf(MyBodyMode.EXPLORE_BODY) }
    var bodyIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, bodyParts.lastIndex)) }
    var faceIndex by remember { mutableIntStateOf(0) }

    // Interactive Touch & Play state ("Touch Your Nose!", "Touch Your Head!")
    var touchChallenges by remember { mutableStateOf(buildTouchChallenges()) }
    var touchStepIndex by remember { mutableIntStateOf(0) }
    var touchSolved by remember { mutableStateOf(false) }
    var touchHintMessage by remember { mutableStateOf<String?>(null) }

    // Visual Quiz state
    var quizQuestions by remember { mutableStateOf(buildBodyQuizQuestions()) }
    var quizIndex by remember { mutableIntStateOf(0) }
    var quizSolved by remember { mutableStateOf(false) }
    var quizHintIds by remember { mutableStateOf(emptySet<String>()) }
    var quizFeedback by remember { mutableStateOf<String?>(null) }

    // Safe Touch (Good Touch & Bad Touch) state
    val safetyZones = CurriculumCatalog.bodySafetyZones
    val safetyRules = CurriculumCatalog.bodySafetyRules
    val safeTouchScenarios = CurriculumCatalog.safeTouchScenarios
    var safetySubTab by remember { mutableStateOf(SafeTouchSubTab.BODY_ZONES) }
    var safetyZoneIndex by remember { mutableIntStateOf(0) }
    var scenarioIndex by remember { mutableIntStateOf(0) }
    var safetyQuizQuestions by remember { mutableStateOf(safeTouchScenarios.shuffled()) }
    var safetyQuizIndex by remember { mutableIntStateOf(0) }
    var safetyQuizSolved by remember { mutableStateOf(false) }
    var safetyQuizWrongAttempted by remember { mutableStateOf(false) }

    var celebrateBurst by remember { mutableStateOf(false) }

    val rowState = rememberLazyListState()

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stopSpeaking()
        }
    }

    val exploreItems = if (activeMode == MyBodyMode.EXPLORE_FACE) faceParts else bodyParts
    val exploreIndex = if (activeMode == MyBodyMode.EXPLORE_FACE) faceIndex else bodyIndex
    val activeExploreItem = exploreItems[exploreIndex.coerceIn(0, exploreItems.lastIndex)]

    LaunchedEffect(activeMode, bodyIndex, faceIndex) {
        if (activeMode == MyBodyMode.EXPLORE_BODY || activeMode == MyBodyMode.EXPLORE_FACE) {
            onCardViewed(
                activeExploreItem.id,
                LearningCategory.MY_BODY,
                "${activeExploreItem.englishName} – ${activeExploreItem.hindiName}",
                exploreIndex
            )
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish(activeExploreItem.spokenEnglish)
            }
            scope.launch {
                rowState.animateScrollToItem(exploreIndex.coerceIn(0, exploreItems.lastIndex))
            }
        }
    }

    LaunchedEffect(activeMode, touchSolved, touchStepIndex) {
        if (activeMode == MyBodyMode.TOUCH_GAME && touchSolved) {
            delay(1450L)
            celebrateBurst = false
            touchSolved = false
            touchHintMessage = null
            touchStepIndex = (touchStepIndex + 1) % touchChallenges.size
        }
    }

    LaunchedEffect(activeMode, quizSolved, quizIndex) {
        if (activeMode == MyBodyMode.QUIZ && quizSolved) {
            delay(1450L)
            celebrateBurst = false
            quizSolved = false
            quizHintIds = emptySet()
            quizFeedback = null
            if (quizIndex + 1 >= quizQuestions.size) {
                quizQuestions = buildBodyQuizQuestions()
                quizIndex = 0
            } else {
                quizIndex++
            }
        }
    }

    LaunchedEffect(activeMode, touchStepIndex) {
        if (activeMode == MyBodyMode.TOUCH_GAME && !touchSolved) {
            val target = touchChallenges[touchStepIndex % touchChallenges.size]
            audioEngine.speakEnglish("${target.touchPrompt} Tap it on our friend!")
        }
    }

    LaunchedEffect(activeMode, safetyQuizSolved, safetyQuizIndex, safetySubTab) {
        if (activeMode == MyBodyMode.SAFE_TOUCH &&
            safetySubTab == SafeTouchSubTab.SAFETY_QUIZ &&
            safetyQuizSolved
        ) {
            delay(1500L)
            celebrateBurst = false
            safetyQuizSolved = false
            safetyQuizWrongAttempted = false
            if (safetyQuizIndex + 1 >= safetyQuizQuestions.size) {
                safetyQuizQuestions = safeTouchScenarios.shuffled()
                safetyQuizIndex = 0
            } else {
                safetyQuizIndex++
            }
        }
    }

    LaunchedEffect(activeMode) {
        if (activeMode == MyBodyMode.SAFE_TOUCH && autoSpeakOnCard) {
            audioEngine.speakEnglish("Let's learn Good Touch and Bad Touch! Tap any zone on our friend!")
        }
    }

    LaunchedEffect(activeMode, safetySubTab, safetyQuizIndex) {
        if (activeMode == MyBodyMode.SAFE_TOUCH &&
            safetySubTab == SafeTouchSubTab.SAFETY_QUIZ &&
            !safetyQuizSolved
        ) {
            val question = safetyQuizQuestions[safetyQuizIndex % safetyQuizQuestions.size]
            audioEngine.speakEnglish("${question.situation} Is this Good Touch or Bad Touch?")
        }
    }

    LaunchedEffect(activeMode, quizIndex) {
        if (activeMode == MyBodyMode.QUIZ && !quizSolved) {
            audioEngine.speakEnglish("Which body part is glowing?")
        }
    }

    val currentSection = when (activeMode) {
        MyBodyMode.EXPLORE_FACE -> BodySection.FACE_PARTS
        MyBodyMode.TOUCH_GAME -> {
            val target = touchChallenges[touchStepIndex % touchChallenges.size]
            if (target.inFaceParts && !target.inExternalBody) BodySection.FACE_PARTS else BodySection.EXTERNAL_BODY
        }
        MyBodyMode.QUIZ -> {
            val target = quizQuestions[quizIndex % quizQuestions.size].target
            if (target.inFaceParts && !target.inExternalBody) BodySection.FACE_PARTS else BodySection.EXTERNAL_BODY
        }
        MyBodyMode.EXPLORE_BODY, MyBodyMode.SAFE_TOUCH -> BodySection.EXTERNAL_BODY
    }

    val highlightedItem: BodyPartItem? = when (activeMode) {
        MyBodyMode.EXPLORE_BODY, MyBodyMode.EXPLORE_FACE -> activeExploreItem
        MyBodyMode.TOUCH_GAME -> if (touchSolved) touchChallenges[touchStepIndex % touchChallenges.size] else null
        MyBodyMode.QUIZ -> quizQuestions[quizIndex % quizQuestions.size].target
        MyBodyMode.SAFE_TOUCH -> null
    }

    val showCalloutOnBody = when (activeMode) {
        MyBodyMode.EXPLORE_BODY, MyBodyMode.EXPLORE_FACE -> true
        MyBodyMode.SAFE_TOUCH -> safetySubTab == SafeTouchSubTab.BODY_ZONES
        MyBodyMode.TOUCH_GAME -> touchSolved
        MyBodyMode.QUIZ -> quizSolved
    }

    val activeAccent = when (activeMode) {
        MyBodyMode.EXPLORE_BODY, MyBodyMode.EXPLORE_FACE -> colors.flashcardAccent(activeExploreItem.accentColor)
        MyBodyMode.SAFE_TOUCH -> when (safetySubTab) {
            SafeTouchSubTab.BODY_ZONES -> {
                val activeZone = safetyZones[safetyZoneIndex % safetyZones.size]
                when (activeZone.zoneLevel) {
                    BodySafetyZoneLevel.SAFE -> colors.success
                    BodySafetyZoneLevel.ASK_FIRST -> colors.warning
                    BodySafetyZoneLevel.PRIVATE_NO_TOUCH -> colors.danger
                }
            }
            SafeTouchSubTab.SCENARIO_CARDS -> {
                val activeScenario = safeTouchScenarios[scenarioIndex % safeTouchScenarios.size]
                if (activeScenario.safetyType == TouchSafetyType.GOOD_TOUCH) colors.success else colors.danger
            }
            SafeTouchSubTab.SAFETY_QUIZ -> colors.secondary
        }
        MyBodyMode.TOUCH_GAME -> colors.secondary
        MyBodyMode.QUIZ -> colors.primary
    }

    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

    Column(
        modifier = if (scrollChrome) {
            Modifier
                .fillMaxSize()
                .background(colors.background)
                .verticalScroll(rememberScrollState())
        } else {
            Modifier
                .fillMaxSize()
                .background(colors.background)
        }
    ) {
        ToddlerTopBar(
            title = "My Body",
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

        // 4 Mode Selector Pills (Body Parts | Face Parts | Touch & Play | Body Quiz)
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(8.dp, Alignment.CenterHorizontally),
            contentPadding = PaddingValues(horizontal = windowInfo.horizontalPadding, vertical = 4.dp),
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = windowInfo.maxReadableWidth)
                .align(Alignment.CenterHorizontally)
        ) {
            itemsIndexed(MyBodyMode.entries) { _, mode ->
                val selected = activeMode == mode
                Surface(
                    onClick = {
                        audioEngine.playTap()
                        celebrateBurst = false
                        touchSolved = false
                        touchHintMessage = null
                        quizSolved = false
                        quizHintIds = emptySet()
                        quizFeedback = null
                        safetyQuizSolved = false
                        safetyQuizWrongAttempted = false
                        activeMode = mode
                    },
                    shape = RoundedCornerShape(50),
                    color = if (selected) colors.primary else colors.surface,
                    border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                    shadowElevation = if (selected) LittleGeniusElevation.card else 0.dp,
                    modifier = Modifier
                        .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                        .testTag("body_mode_${mode.id}")
                ) {
                    Box(
                        contentAlignment = Alignment.Center,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = mode.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (selected) colors.onPrimary else colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        }

        Box(modifier = if (scrollChrome) Modifier.fillMaxWidth() else Modifier.weight(1f)) {
            Column(
                modifier = (if (scrollChrome) {
                    Modifier.fillMaxWidth()
                } else {
                    Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                }).padding(horizontal = windowInfo.horizontalPadding, vertical = 6.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(if (windowInfo.isCompactHeight) 8.dp else 12.dp)
            ) {
                val bannerMessage = when (activeMode) {
                    MyBodyMode.EXPLORE_BODY -> "${activeExploreItem.englishName} (${activeExploreItem.hindiName}) — Tap any part on our friend!"
                    MyBodyMode.EXPLORE_FACE -> "${activeExploreItem.englishName} (${activeExploreItem.hindiName}) — Tap any face part!"
                    MyBodyMode.SAFE_TOUCH -> when (safetySubTab) {
                        SafeTouchSubTab.BODY_ZONES -> {
                            val zone = safetyZones[safetyZoneIndex % safetyZones.size]
                            "${zone.englishTitle} (${zone.hindiTitle}) — ${zone.zoneLevel.englishLabel}!"
                        }
                        SafeTouchSubTab.SCENARIO_CARDS -> {
                            val card = safeTouchScenarios[scenarioIndex % safeTouchScenarios.size]
                            "${card.safetyType.englishLabel}: ${card.englishTitle}"
                        }
                        SafeTouchSubTab.SAFETY_QUIZ -> {
                            if (safetyQuizSolved) {
                                "Super smart! You know how to stay safe!"
                            } else if (safetyQuizWrongAttempted) {
                                "Think gently: Does it feel happy & safe, or private & uncomfortable?"
                            } else {
                                "Listen & decide: Is it Good Touch or Bad Touch?"
                            }
                        }
                    }
                    MyBodyMode.TOUCH_GAME -> {
                        val target = touchChallenges[touchStepIndex % touchChallenges.size]
                        touchHintMessage ?: target.touchPrompt
                    }
                    MyBodyMode.QUIZ -> {
                        quizFeedback ?: "Look at the glowing ring! Which body part is it?"
                    }
                }

                val bannerMood = when {
                    touchSolved || quizSolved || safetyQuizSolved -> MascotMood.CELEBRATING
                    touchHintMessage != null || quizFeedback != null || safetyQuizWrongAttempted -> MascotMood.ENCOURAGING
                    activeMode == MyBodyMode.TOUCH_GAME || activeMode == MyBodyMode.QUIZ ||
                        (activeMode == MyBodyMode.SAFE_TOUCH && safetySubTab == SafeTouchSubTab.SAFETY_QUIZ) -> MascotMood.THINKING
                    else -> MascotMood.HAPPY_JUMP
                }

                MascotSpeechBanner(
                    message = bannerMessage,
                    mood = bannerMood,
                    compact = true,
                    isSpeaking = isSpeaking,
                    onMascotTap = {
                        audioEngine.playTap()
                        when (activeMode) {
                            MyBodyMode.EXPLORE_BODY, MyBodyMode.EXPLORE_FACE ->
                                audioEngine.speakEnglish("${activeExploreItem.spokenEnglish} ${activeExploreItem.funActionPrompt}")
                            MyBodyMode.SAFE_TOUCH -> when (safetySubTab) {
                                SafeTouchSubTab.BODY_ZONES ->
                                    audioEngine.speakEnglish(safetyZones[safetyZoneIndex % safetyZones.size].spokenEnglish)
                                SafeTouchSubTab.SCENARIO_CARDS -> {
                                    val card = safeTouchScenarios[scenarioIndex % safeTouchScenarios.size]
                                    audioEngine.speakEnglish("${card.spokenEnglish} ${card.actionAdvice}")
                                }
                                SafeTouchSubTab.SAFETY_QUIZ -> {
                                    val q = safetyQuizQuestions[safetyQuizIndex % safetyQuizQuestions.size]
                                    audioEngine.speakEnglish("${q.situation} Is this Good Touch or Bad Touch?")
                                }
                            }
                            MyBodyMode.TOUCH_GAME -> {
                                val target = touchChallenges[touchStepIndex % touchChallenges.size]
                                audioEngine.speakEnglish(target.touchPrompt)
                            }
                            MyBodyMode.QUIZ -> audioEngine.speakEnglish("Tap the matching body part name below!")
                        }
                    },
                    modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
                )

                val interactivePool = when (currentSection) {
                    BodySection.FACE_PARTS -> faceParts
                    BodySection.EXTERNAL_BODY -> bodyParts
                }

                val illustrationCard: @Composable (Modifier) -> Unit = { mod ->
                    Surface(
                        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                        color = colors.surface,
                        border = BorderStroke(2.dp, activeAccent.copy(alpha = 0.45f)),
                        shadowElevation = LittleGeniusElevation.floating,
                        modifier = mod.testTag("body_character_card")
                    ) {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(colors.surfaceElevated)
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            val illHintText = when (activeMode) {
                                MyBodyMode.EXPLORE_BODY, MyBodyMode.EXPLORE_FACE -> "Tap any glowing dot or body part"
                                MyBodyMode.SAFE_TOUCH -> if (safetySubTab == SafeTouchSubTab.BODY_ZONES) {
                                    "Green = Safe · Yellow = Ask First · Red = Swimsuit Private"
                                } else {
                                    "Your body is special & safe!"
                                }
                                MyBodyMode.TOUCH_GAME -> "Find & tap: ${touchChallenges[touchStepIndex % touchChallenges.size].englishName}"
                                MyBodyMode.QUIZ -> "Spot the glowing ring, then tap the answer!"
                            }
                            Surface(
                                shape = RoundedCornerShape(50),
                                color = colors.surface.copy(alpha = 0.85f),
                                border = BorderStroke(1.dp, activeAccent.copy(alpha = 0.30f))
                            ) {
                                Text(
                                    text = illHintText,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textSecondary,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                                )
                            }
                            val illHeight = when {
                                windowInfo.useTwoPane && currentSection == BodySection.EXTERNAL_BODY -> 370.dp
                                windowInfo.useTwoPane -> 315.dp
                                windowInfo.isSmallPhone && currentSection == BodySection.EXTERNAL_BODY -> 285.dp
                                windowInfo.isSmallPhone -> 245.dp
                                currentSection == BodySection.EXTERNAL_BODY -> 340.dp
                                else -> 280.dp
                            }
                            val isSafetyOverlayVisible = activeMode == MyBodyMode.SAFE_TOUCH &&
                                safetySubTab == SafeTouchSubTab.BODY_ZONES
                            HumanBodyIllustration(
                                section = currentSection,
                                interactiveParts = interactivePool,
                                highlightedPart = highlightedItem,
                                highlightAccent = activeAccent,
                                showHotspotDots = activeMode != MyBodyMode.QUIZ && activeMode != MyBodyMode.SAFE_TOUCH,
                                showLabelCallout = showCalloutOnBody,
                                safetyZones = if (isSafetyOverlayVisible) safetyZones else emptyList(),
                                highlightedSafetyZone = if (isSafetyOverlayVisible) {
                                    safetyZones[safetyZoneIndex % safetyZones.size]
                                } else {
                                    null
                                },
                                onSafetyZoneTapped = if (isSafetyOverlayVisible) { tappedZone ->
                                    audioEngine.playTap()
                                    val idx = safetyZones.indexOfFirst { it.id == tappedZone.id }
                                    if (idx >= 0) {
                                        safetyZoneIndex = idx
                                        audioEngine.speakEnglish(tappedZone.spokenEnglish)
                                    }
                                } else {
                                    null
                                },
                                onPartTapped = when (activeMode) {
                                    MyBodyMode.EXPLORE_BODY -> { tapped ->
                                        audioEngine.playTap()
                                        val idx = bodyParts.indexOfFirst { it.id == tapped.id }
                                        if (idx >= 0) {
                                            if (bodyIndex == idx || !autoSpeakOnCard) {
                                                audioEngine.speakEnglish("${tapped.spokenEnglish} ${tapped.funActionPrompt}")
                                            }
                                            bodyIndex = idx
                                        }
                                    }
                                    MyBodyMode.EXPLORE_FACE -> { tapped ->
                                        audioEngine.playTap()
                                        val idx = faceParts.indexOfFirst { it.id == tapped.id }
                                        if (idx >= 0) {
                                            if (faceIndex == idx || !autoSpeakOnCard) {
                                                audioEngine.speakEnglish("${tapped.spokenEnglish} ${tapped.funActionPrompt}")
                                            }
                                            faceIndex = idx
                                        }
                                    }
                                    MyBodyMode.SAFE_TOUCH -> null
                                    MyBodyMode.TOUCH_GAME -> { tapped ->
                                        if (!touchSolved) {
                                            val target = touchChallenges[touchStepIndex % touchChallenges.size]
                                            if (tapped.id == target.id) {
                                                touchSolved = true
                                                touchHintMessage = "Yay! You found ${target.englishName} (${target.hindiName})!"
                                                celebrateBurst = true
                                                audioEngine.playStar()
                                                audioEngine.speakEnglish("Yay! ${target.englishName}! Great job!")
                                                onEarnStar(target.id, LearningCategory.MY_BODY, 2)
                                            } else {
                                                audioEngine.playGentleHint()
                                                touchHintMessage = "That's ${tapped.englishName}! Can you ${target.touchPrompt.lowercase()}"
                                                audioEngine.speakEnglish("That is ${tapped.englishName}. ${target.touchPrompt}")
                                            }
                                        }
                                    }
                                    MyBodyMode.QUIZ -> { _ ->
                                        audioEngine.playTap()
                                        quizFeedback = "Tap the matching answer card below!"
                                    }
                                },
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(illHeight)
                            )
                        }
                    }
                }

                val detailOrActivityPane: @Composable (Modifier) -> Unit = { mod ->
                    when (activeMode) {
                        MyBodyMode.EXPLORE_BODY, MyBodyMode.EXPLORE_FACE -> {
                            BodyPartDetailCard(
                                item = activeExploreItem,
                                cardAccent = activeAccent,
                                cardFill = colors.flashcardTint(activeExploreItem.cardColor, activeExploreItem.accentColor),
                                isSmallPhone = windowInfo.isSmallPhone,
                                onSpeakEnglish = {
                                    audioEngine.playTap()
                                    audioEngine.speakEnglish("${activeExploreItem.spokenEnglish} ${activeExploreItem.funActionPrompt}")
                                },
                                onSpeakHindi = {
                                    audioEngine.playTap()
                                    audioEngine.speakHindiAlwaysIfVoiceOn(activeExploreItem.spokenHindi)
                                },
                                modifier = mod
                            )
                        }

                        MyBodyMode.SAFE_TOUCH -> {
                            SafeTouchLearningPane(
                                activeSubTab = safetySubTab,
                                onSubTabSelected = { newTab ->
                                    safetySubTab = newTab
                                    celebrateBurst = false
                                    safetyQuizSolved = false
                                    safetyQuizWrongAttempted = false
                                    if (newTab == SafeTouchSubTab.BODY_ZONES && autoSpeakOnCard) {
                                        audioEngine.speakEnglish(safetyZones[safetyZoneIndex % safetyZones.size].spokenEnglish)
                                    } else if (newTab == SafeTouchSubTab.SCENARIO_CARDS && autoSpeakOnCard) {
                                        audioEngine.speakEnglish(safeTouchScenarios[scenarioIndex % safeTouchScenarios.size].spokenEnglish)
                                    }
                                },
                                safetyZones = safetyZones,
                                selectedZoneIndex = safetyZoneIndex,
                                onZoneSelected = { idx -> safetyZoneIndex = idx },
                                safetyRules = safetyRules,
                                scenarios = safeTouchScenarios,
                                scenarioIndex = scenarioIndex,
                                onScenarioIndexChanged = { idx ->
                                    scenarioIndex = idx
                                    if (autoSpeakOnCard) {
                                        audioEngine.speakEnglish(safeTouchScenarios[idx % safeTouchScenarios.size].spokenEnglish)
                                    }
                                },
                                quizQuestions = safetyQuizQuestions,
                                quizIndex = safetyQuizIndex,
                                quizSolved = safetyQuizSolved,
                                quizWrongAttempted = safetyQuizWrongAttempted,
                                onQuizAnswer = { selectedType ->
                                    val question = safetyQuizQuestions[safetyQuizIndex % safetyQuizQuestions.size]
                                    if (selectedType == question.safetyType) {
                                        safetyQuizSolved = true
                                        safetyQuizWrongAttempted = false
                                        celebrateBurst = true
                                        audioEngine.playStar()
                                        audioEngine.speakEnglish("Great job! ${question.actionAdvice}")
                                        onEarnStar(question.id, LearningCategory.MY_BODY, 2)
                                    } else {
                                        safetyQuizWrongAttempted = true
                                        audioEngine.playGentleHint()
                                        audioEngine.speakEnglish("Think gently and try again!")
                                    }
                                },
                                onRestartQuiz = {
                                    safetyQuizQuestions = safeTouchScenarios.shuffled()
                                    safetyQuizIndex = 0
                                    safetyQuizSolved = false
                                    safetyQuizWrongAttempted = false
                                    celebrateBurst = false
                                },
                                isSmallPhone = windowInfo.isSmallPhone,
                                audioEngine = audioEngine,
                                modifier = mod
                            )
                        }

                        MyBodyMode.TOUCH_GAME -> {
                            val target = touchChallenges[touchStepIndex % touchChallenges.size]
                            Surface(
                                shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                                color = if (touchSolved) colors.successContainer else colors.secondaryContainer,
                                border = BorderStroke(2.dp, if (touchSolved) colors.success else colors.secondary),
                                shadowElevation = LittleGeniusElevation.card,
                                modifier = mod.testTag("body_touch_prompt_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(18.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = target.touchPrompt,
                                        style = MaterialTheme.typography.headlineLarge.copy(
                                            fontSize = if (windowInfo.isSmallPhone) 24.sp else 28.sp
                                        ),
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "${target.englishName} – ${target.hindiName}",
                                        style = MaterialTheme.typography.titleLarge.copy(
                                            fontFamily = DevanagariFontFamily,
                                            lineHeight = 30.sp
                                        ),
                                        color = colors.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                    Text(
                                        text = "Tap the matching part right on our friendly character!",
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textSecondary,
                                        textAlign = TextAlign.Center
                                    )
                                    val fontScale = LocalDensity.current.fontScale
                                    BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                        val stackTouchBtns = maxWidth < 310.dp || fontScale > 1.2f
                                        val hearBtn: @Composable (Modifier) -> Unit = { m ->
                                            FilledTonalButton(
                                                onClick = {
                                                    audioEngine.playTap()
                                                    audioEngine.speakEnglish(target.touchPrompt)
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                modifier = m.heightIn(min = 48.dp)
                                            ) {
                                                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                                Spacer(Modifier.width(6.dp))
                                                Text("Hear Prompt", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        val nextBtn: @Composable (Modifier) -> Unit = { m ->
                                            OutlinedButton(
                                                onClick = {
                                                    audioEngine.playNext()
                                                    touchHintMessage = null
                                                    touchSolved = false
                                                    touchStepIndex = (touchStepIndex + 1) % touchChallenges.size
                                                },
                                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                                modifier = m.heightIn(min = 48.dp)
                                            ) {
                                                Text("Next Part", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                            }
                                        }
                                        if (stackTouchBtns) {
                                            Column(
                                                modifier = Modifier.fillMaxWidth(),
                                                verticalArrangement = Arrangement.spacedBy(8.dp)
                                            ) {
                                                hearBtn(Modifier.fillMaxWidth())
                                                nextBtn(Modifier.fillMaxWidth())
                                            }
                                        } else {
                                            Row(
                                                modifier = Modifier.fillMaxWidth(),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                hearBtn(Modifier.weight(1.2f))
                                                nextBtn(Modifier.weight(1f))
                                            }
                                        }
                                    }
                                }
                            }
                        }

                        MyBodyMode.QUIZ -> {
                            val currentQuiz = quizQuestions[quizIndex % quizQuestions.size]
                            Surface(
                                shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                                color = colors.surface,
                                border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.45f)),
                                shadowElevation = LittleGeniusElevation.card,
                                modifier = mod.testTag("body_quiz_card")
                            ) {
                                Column(
                                    modifier = Modifier.padding(16.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Text(
                                        text = "Which part is glowing?",
                                        style = MaterialTheme.typography.titleLarge,
                                        color = colors.textPrimary
                                    )
                                    currentQuiz.options.forEach { option ->
                                        val isCorrect = quizSolved && option.id == currentQuiz.target.id
                                        val isHinted = option.id in quizHintIds
                                        Surface(
                                            onClick = {
                                                if (!quizSolved) {
                                                    if (option.id == currentQuiz.target.id) {
                                                        quizSolved = true
                                                        celebrateBurst = true
                                                        quizFeedback = "Woohoo! ${option.englishName} (${option.hindiName})!"
                                                        audioEngine.playStar()
                                                        audioEngine.speakEnglish("Yay! ${option.englishName}!")
                                                        onEarnStar(option.id, LearningCategory.MY_BODY, 2)
                                                    } else {
                                                        audioEngine.playGentleHint()
                                                        quizHintIds = quizHintIds + option.id
                                                        quizFeedback = "Almost! Try another body part!"
                                                        audioEngine.speakEnglish("Try again! Look at the glowing ring!")
                                                    }
                                                }
                                            },
                                            shape = RoundedCornerShape(LittleGeniusRadii.button),
                                            color = when {
                                                isCorrect -> colors.successContainer
                                                isHinted -> colors.surfaceVariant
                                                else -> colors.flashcardTint(option.cardColor, option.accentColor)
                                            },
                                            border = BorderStroke(
                                                2.dp,
                                                if (isCorrect) colors.success else colors.flashcardAccent(option.accentColor).copy(alpha = 0.6f)
                                            ),
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .heightIn(min = 58.dp)
                                                .testTag("body_quiz_option_${option.id}")
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .padding(horizontal = 16.dp, vertical = 10.dp),
                                                verticalAlignment = Alignment.CenterVertically,
                                                horizontalArrangement = Arrangement.SpaceBetween
                                            ) {
                                                Text(
                                                    text = option.englishName,
                                                    style = MaterialTheme.typography.titleLarge,
                                                    color = colors.textPrimary,
                                                    fontWeight = FontWeight.Bold
                                                )
                                                Row(
                                                    verticalAlignment = Alignment.CenterVertically,
                                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                                ) {
                                                    Text(
                                                        text = option.hindiName,
                                                        style = MaterialTheme.typography.titleMedium.copy(
                                                            fontFamily = DevanagariFontFamily,
                                                            lineHeight = 25.sp
                                                        ),
                                                        color = colors.textPrimary.copy(alpha = 0.88f)
                                                    )
                                                    if (isCorrect) {
                                                        Icon(
                                                            imageVector = Icons.Rounded.CheckCircle,
                                                            contentDescription = "Correct",
                                                            tint = colors.success
                                                        )
                                                    }
                                                }
                                            }
                                        }
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            quizQuestions = buildBodyQuizQuestions()
                                            quizIndex = 0
                                            quizSolved = false
                                            quizHintIds = emptySet()
                                            quizFeedback = null
                                        },
                                        modifier = Modifier.heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("New Quiz Set")
                                    }
                                }
                            }
                        }
                    }
                }

                if (windowInfo.useTwoPane) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .widthIn(max = windowInfo.maxReadableWidth),
                        horizontalArrangement = Arrangement.spacedBy(16.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        illustrationCard(Modifier.weight(1.05f))
                        detailOrActivityPane(Modifier.weight(1f))
                    }
                } else {
                    illustrationCard(
                        Modifier
                            .fillMaxWidth()
                            .widthIn(max = windowInfo.maxReadableWidth)
                    )
                    detailOrActivityPane(
                        Modifier
                            .fillMaxWidth()
                            .widthIn(max = windowInfo.maxReadableWidth)
                    )
                }

                // Quick part chips for Explore modes
                if (activeMode == MyBodyMode.EXPLORE_BODY || activeMode == MyBodyMode.EXPLORE_FACE) {
                    LazyRow(
                        state = rowState,
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        contentPadding = PaddingValues(vertical = 4.dp),
                        modifier = Modifier.widthIn(max = windowInfo.maxReadableWidth)
                    ) {
                        itemsIndexed(exploreItems) { index, item ->
                            val selected = index == exploreIndex
                            val chipAccent = colors.flashcardAccent(item.accentColor)
                            Surface(
                                onClick = {
                                    audioEngine.playTap()
                                    if (activeMode == MyBodyMode.EXPLORE_FACE) {
                                        faceIndex = index
                                    } else {
                                        bodyIndex = index
                                    }
                                },
                                shape = RoundedCornerShape(16.dp),
                                color = if (selected) chipAccent else colors.surface,
                                border = BorderStroke(1.5.dp, if (selected) chipAccent else colors.outline),
                                modifier = Modifier
                                    .heightIn(min = 48.dp)
                                    .testTag("body_chip_${item.id}")
                            ) {
                                Box(
                                    contentAlignment = Alignment.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
                                ) {
                                    Text(
                                        text = "${item.englishName} · ${item.hindiName}",
                                        style = MaterialTheme.typography.titleMedium.copy(
                                            fontFamily = DevanagariFontFamily,
                                            fontSize = 15.sp
                                        ),
                                        color = if (selected) colors.contrastContentOn(chipAccent) else colors.textPrimary,
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }
                    }
                }
            }

            ConfettiAndStarsBurst(
                active = celebrateBurst,
                modifier = Modifier.fillMaxSize()
            )
        }

        if (activeMode == MyBodyMode.EXPLORE_BODY || activeMode == MyBodyMode.EXPLORE_FACE) {
            FlashcardControlsBar(
                onPrevious = {
                    audioEngine.playNext()
                    if (activeMode == MyBodyMode.EXPLORE_FACE) {
                        faceIndex = if (faceIndex == 0) faceParts.lastIndex else faceIndex - 1
                    } else {
                        bodyIndex = if (bodyIndex == 0) bodyParts.lastIndex else bodyIndex - 1
                    }
                },
                onRepeat = {
                    audioEngine.playTap()
                    audioEngine.speakEnglish("${activeExploreItem.spokenEnglish} ${activeExploreItem.funActionPrompt}")
                },
                onNext = {
                    audioEngine.playNext()
                    if (activeMode == MyBodyMode.EXPLORE_FACE) {
                        faceIndex = if (faceIndex == faceParts.lastIndex) 0 else faceIndex + 1
                    } else {
                        bodyIndex = if (bodyIndex == bodyParts.lastIndex) 0 else bodyIndex + 1
                    }
                },
                accentColor = activeAccent,
                isSpeaking = isSpeaking
            )
        }
    }
}

@Composable
private fun BodyPartDetailCard(
    item: BodyPartItem,
    cardAccent: Color,
    cardFill: Color,
    isSmallPhone: Boolean,
    onSpeakEnglish: () -> Unit,
    onSpeakHindi: () -> Unit,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
        color = colors.surface,
        border = BorderStroke(2.dp, cardAccent.copy(alpha = 0.45f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier.testTag("body_detail_card")
    ) {
        AnimatedContent(targetState = item, label = "body_detail_anim") { part ->
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(cardFill)
                    .padding(if (isSmallPhone) 14.dp else 18.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (windowInfo.isUltraCompact) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onSpeakEnglish,
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = colors.surface,
                            border = BorderStroke(1.5.dp, cardAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("body_english_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "English",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = part.englishName,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = 20.sp
                                    ),
                                    color = cardAccent,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Speak English",
                                    tint = cardAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = onSpeakHindi,
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = colors.surface,
                            border = BorderStroke(1.5.dp, colors.secondary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("body_hindi_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "हिन्दी",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = DevanagariFontFamily,
                                        lineHeight = 21.sp
                                    ),
                                    color = colors.textPrimary.copy(alpha = 0.82f)
                                )
                                Text(
                                    text = part.hindiName,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = DevanagariFontFamily,
                                        fontSize = 20.sp,
                                        lineHeight = 28.sp
                                    ),
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Speak Hindi",
                                    tint = colors.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            onClick = onSpeakEnglish,
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = colors.surface,
                            border = BorderStroke(1.5.dp, cardAccent.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("body_english_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "English",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textSecondary
                                )
                                Text(
                                    text = part.englishName,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontSize = if (isSmallPhone) 21.sp else 25.sp
                                    ),
                                    color = cardAccent,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Speak English",
                                    tint = cardAccent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Surface(
                            onClick = onSpeakHindi,
                            shape = RoundedCornerShape(LittleGeniusRadii.card),
                            color = colors.surface,
                            border = BorderStroke(1.5.dp, colors.secondary.copy(alpha = 0.45f)),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("body_hindi_button")
                        ) {
                            Column(
                                modifier = Modifier.padding(12.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Text(
                                    text = "हिन्दी",
                                    style = MaterialTheme.typography.labelLarge.copy(
                                        fontFamily = DevanagariFontFamily,
                                        lineHeight = 21.sp
                                    ),
                                    color = colors.textPrimary.copy(alpha = 0.82f)
                                )
                                val detailHiSize = if (isSmallPhone) 21.sp else 25.sp
                                Text(
                                    text = part.hindiName,
                                    style = MaterialTheme.typography.headlineMedium.copy(
                                        fontFamily = DevanagariFontFamily,
                                        fontSize = detailHiSize,
                                        lineHeight = detailHiSize * 1.38f
                                    ),
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center
                                )
                                Icon(
                                    imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                    contentDescription = "Speak Hindi",
                                    tint = colors.secondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = colors.surface.copy(alpha = 0.88f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = null,
                            tint = colors.highlight,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = part.funActionPrompt,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary
                        )
                    }
                }
            }
        }
    }
}

private data class BodyQuizQuestion(
    val target: BodyPartItem,
    val options: List<BodyPartItem>
)

private fun buildTouchChallenges(): List<BodyPartItem> {
    val priorityIds = listOf(
        "body_nose", "body_head", "body_eyes", "body_ears",
        "body_hands", "body_fingers", "body_elbows", "body_knees",
        "body_feet", "body_toes", "body_stomach", "body_shoulders",
        "body_cheeks", "body_eyebrows", "body_chin"
    )
    val mapped = priorityIds.mapNotNull { id ->
        CurriculumCatalog.allBodyParts.firstOrNull { it.id == id }
    }
    return mapped.ifEmpty { CurriculumCatalog.externalBodyParts }
}

private fun buildBodyQuizQuestions(): List<BodyQuizQuestion> {
    val bodyTargets = CurriculumCatalog.externalBodyParts.shuffled().take(4)
    val faceOnlyTargets = CurriculumCatalog.faceParts.filter { !it.inExternalBody }.shuffled().take(2)
    val pool = (bodyTargets + faceOnlyTargets).shuffled()
    return pool.map { target ->
        val candidatePool = if (target.inFaceParts && !target.inExternalBody) {
            CurriculumCatalog.faceParts
        } else {
            CurriculumCatalog.externalBodyParts
        }
        val distractors = candidatePool
            .filter { it.id != target.id }
            .shuffled()
            .take(2)
        BodyQuizQuestion(
            target = target,
            options = (listOf(target) + distractors).shuffled()
        )
    }
}
