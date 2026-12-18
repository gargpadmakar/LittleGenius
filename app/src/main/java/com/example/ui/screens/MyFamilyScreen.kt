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
import com.example.domain.model.FamilyMemberItem
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningStage
import com.example.domain.model.MascotMood
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.launch

@Composable
fun MyFamilyScreen(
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
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    val familyList = CurriculumCatalog.familyMembers
    var activeStage by remember { mutableStateOf(LearningStage.LEARN) }
    var currentIndex by remember { mutableIntStateOf(initialIndex.coerceIn(0, familyList.lastIndex)) }
    var celebrateBurst by remember { mutableStateOf(false) }
    var mascotMessage by remember { mutableStateOf("Tap any family member to meet and learn!") }
    var mascotMood by remember { mutableStateOf(MascotMood.HAPPY_JUMP) }

    var quizRoundKey by remember { mutableIntStateOf(0) }
    var matchRoundKey by remember { mutableIntStateOf(0) }

    val activeMember = familyList[currentIndex]
    val activeAccent = colors.flashcardAccent(activeMember.accentColor)
    val activeFill = colors.flashcardTint(activeMember.cardColor, activeMember.accentColor)
    val stripState = rememberLazyListState()

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.MY_FAMILY)
    }

    DisposableEffect(Unit) {
        onDispose {
            audioEngine.stopSpeaking()
        }
    }

    LaunchedEffect(activeStage, currentIndex) {
        if (activeStage == LearningStage.LEARN || activeStage == LearningStage.LISTEN) {
            onCardViewed(
                activeMember.id,
                LearningCategory.MY_FAMILY,
                "${activeMember.englishName} – ${activeMember.hindiName}",
                currentIndex
            )
            mascotMessage = "${activeMember.englishName} (${activeMember.hindiName})! ${activeMember.warmDescription}"
            mascotMood = MascotMood.HAPPY_JUMP
            if (autoSpeakOnCard) {
                audioEngine.speakEnglish(activeMember.spokenEnglish)
            }
            scope.launch {
                stripState.animateScrollToItem(currentIndex)
            }
        }
    }

    val quizPrompts = remember(quizRoundKey, colors) {
        buildFamilyQuizPrompts(familyList, colors)
    }
    val matchPairs = remember(matchRoundKey, colors) {
        familyList.shuffled().take(3).map { member ->
            ReusableMatchPair(
                id = member.id,
                promptLabel = "${member.englishName}\n${member.hindiName}",
                illustrationKey = member.illustrationKey,
                spokenLabel = member.englishName,
                accentColor = colors.flashcardAccent(member.accentColor),
                cardColor = colors.flashcardTint(member.cardColor, member.accentColor)
            )
        }
    }
    val revisionItems = remember(colors) {
        familyList.map { member ->
            ReusableRevisionItem(
                id = member.id,
                englishTitle = member.englishName,
                hindiTitle = member.hindiName,
                detailHint = member.hindiVariationsNote,
                illustrationKey = member.illustrationKey,
                spokenEnglish = member.spokenEnglish,
                spokenHindi = member.spokenHindi,
                accentColor = colors.flashcardAccent(member.accentColor),
                cardColor = colors.flashcardTint(member.cardColor, member.accentColor)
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
                title = "My Family",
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
                    mascotMood = when (stage) {
                        LearningStage.IDENTIFY -> MascotMood.THINKING
                        LearningStage.PLAY -> MascotMood.WAVING
                        else -> MascotMood.HAPPY_JUMP
                    }
                },
                accentColor = activeAccent,
                testTagPrefix = "family",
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

                    when (activeStage) {
                        LearningStage.LEARN -> {
                            // Highlighted member selector strip (one member highlighted at a time)
                            LazyRow(
                                state = stripState,
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                contentPadding = PaddingValues(vertical = 2.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                itemsIndexed(familyList) { index, member ->
                                    val selected = index == currentIndex
                                    val mAccent = colors.flashcardAccent(member.accentColor)
                                    val mFill = colors.flashcardTint(member.cardColor, member.accentColor)
                                    Surface(
                                        onClick = {
                                            audioEngine.playTap()
                                            currentIndex = index
                                        },
                                        shape = RoundedCornerShape(LittleGeniusRadii.card),
                                        color = if (selected) mAccent else mFill,
                                        border = BorderStroke(
                                            if (selected) 2.5.dp else 1.5.dp,
                                            if (selected) mAccent else mAccent.copy(alpha = 0.45f)
                                        ),
                                        shadowElevation = if (selected) LittleGeniusElevation.card else 0.dp,
                                        modifier = Modifier
                                            .widthIn(min = 96.dp)
                                            .testTag("family_selector_${member.id}")
                                    ) {
                                        val txtColor = if (selected) colors.contrastContentOn(mAccent) else colors.textPrimary
                                        Column(
                                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(4.dp)
                                        ) {
                                            CartoonIllustration(
                                                illustrationKey = member.illustrationKey,
                                                accentColor = mAccent,
                                                animateSubject = selected,
                                                modifier = Modifier.size(44.dp)
                                            )
                                            Text(
                                                text = member.englishName,
                                                style = MaterialTheme.typography.labelLarge,
                                                color = txtColor,
                                                textAlign = TextAlign.Center
                                            )
                                        }
                                    }
                                }
                            }

                            AnimatedContent(targetState = activeMember, label = "family_card") { member ->
                                val memberAccent = colors.flashcardAccent(member.accentColor)
                                val memberFill = colors.flashcardTint(member.cardColor, member.accentColor)
                                val btnContent = colors.contrastContentOn(memberAccent)

                                Surface(
                                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                                    color = colors.surface,
                                    border = BorderStroke(2.dp, memberAccent.copy(alpha = 0.48f)),
                                    shadowElevation = LittleGeniusElevation.floating,
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .testTag("family_flashcard_${member.id}")
                                ) {
                                    if (windowInfo.useTwoPane) {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(memberFill)
                                                .padding(22.dp),
                                            horizontalArrangement = Arrangement.spacedBy(24.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            CartoonIllustration(
                                                illustrationKey = member.illustrationKey,
                                                accentColor = memberAccent,
                                                modifier = Modifier.size(190.dp)
                                            )
                                            Column(
                                                modifier = Modifier.weight(1f),
                                                verticalArrangement = Arrangement.spacedBy(10.dp)
                                            ) {
                                                FamilyMemberDetailsBlock(
                                                    member = member,
                                                    memberAccent = memberAccent,
                                                    btnContent = btnContent,
                                                    audioEngine = audioEngine,
                                                    centered = false
                                                )
                                            }
                                        }
                                    } else {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .background(memberFill)
                                                .padding(if (windowInfo.isSmallPhone) 16.dp else 20.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                            verticalArrangement = Arrangement.spacedBy(12.dp)
                                        ) {
                                            CartoonIllustration(
                                                illustrationKey = member.illustrationKey,
                                                accentColor = memberAccent,
                                                modifier = Modifier.size(if (windowInfo.isSmallPhone) 142.dp else 172.dp)
                                            )
                                            FamilyMemberDetailsBlock(
                                                member = member,
                                                memberAccent = memberAccent,
                                                btnContent = btnContent,
                                                audioEngine = audioEngine,
                                                centered = true
                                            )
                                        }
                                    }
                                }
                            }
                        }

                        LearningStage.LISTEN -> {
                            ReusableListenCard(
                                englishTitle = activeMember.englishName,
                                hindiTitle = activeMember.hindiName,
                                subtitle = "${activeMember.hindiVariationsNote}\n${activeMember.warmDescription}",
                                illustrationKey = activeMember.illustrationKey,
                                spokenEnglish = activeMember.spokenEnglish,
                                spokenHindi = activeMember.spokenHindi,
                                cardAccent = activeAccent,
                                cardFill = activeFill,
                                audioEngine = audioEngine,
                                isSpeaking = isSpeaking,
                                onNextItem = { currentIndex = (currentIndex + 1) % familyList.size },
                                onPreviousItem = { currentIndex = if (currentIndex == 0) familyList.lastIndex else currentIndex - 1 },
                                testTagPrefix = "family"
                            )
                        }

                        LearningStage.IDENTIFY -> {
                            ReusableQuizBoard(
                                category = LearningCategory.MY_FAMILY,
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
                                testTagPrefix = "family"
                            )
                        }

                        LearningStage.PLAY -> {
                            ReusableMemoryMatchBoard(
                                category = LearningCategory.MY_FAMILY,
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
                                testTagPrefix = "family"
                            )
                        }

                        LearningStage.REVISE -> {
                            ReusableRevisionDeck(
                                category = LearningCategory.MY_FAMILY,
                                allItems = revisionItems,
                                progressMap = itemProgressMap,
                                audioEngine = audioEngine,
                                onMarkRevised = onRevisionCompleted,
                                onCelebrateChange = { celebrateBurst = it },
                                onMascotFeedback = { msg ->
                                    mascotMessage = msg
                                    mascotMood = MascotMood.CELEBRATING
                                },
                                testTagPrefix = "family"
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
                        currentIndex = if (currentIndex == 0) familyList.lastIndex else currentIndex - 1
                    },
                    onRepeat = {
                        audioEngine.playTap()
                        audioEngine.speakEnglish(activeMember.spokenEnglish)
                    },
                    onNext = {
                        audioEngine.playNext()
                        currentIndex = (currentIndex + 1) % familyList.size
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

@Composable
private fun FamilyMemberDetailsBlock(
    member: FamilyMemberItem,
    memberAccent: androidx.compose.ui.graphics.Color,
    btnContent: androidx.compose.ui.graphics.Color,
    audioEngine: AudioEngine,
    centered: Boolean
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val align = if (centered) TextAlign.Center else TextAlign.Start

    Text(
        text = member.englishName,
        style = MaterialTheme.typography.displayMedium.copy(fontSize = 34.sp),
        color = colors.textPrimary,
        textAlign = align
    )
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = colors.surface.copy(alpha = 0.94f),
        border = BorderStroke(1.25.dp, memberAccent.copy(alpha = 0.40f))
    ) {
        Text(
            text = member.hindiName,
            style = MaterialTheme.typography.headlineMedium.copy(
                fontFamily = DevanagariFontFamily,
                fontSize = 25.sp,
                lineHeight = 34.sp
            ),
            color = colors.textPrimary,
            fontWeight = FontWeight.Bold,
            textAlign = align,
            modifier = Modifier.padding(horizontal = 16.dp, vertical = 6.dp)
        )
    }
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.button),
        color = colors.surface.copy(alpha = 0.92f),
        border = BorderStroke(1.dp, memberAccent.copy(alpha = 0.35f))
    ) {
        Text(
            text = member.hindiVariationsNote,
            style = MaterialTheme.typography.bodyLarge.copy(
                fontFamily = DevanagariFontFamily,
                lineHeight = 24.sp
            ),
            color = colors.textPrimary.copy(alpha = 0.90f),
            textAlign = align,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
    Text(
        text = member.warmDescription,
        style = MaterialTheme.typography.bodyLarge,
        color = colors.textPrimary,
        textAlign = align
    )

    val minTouch = windowInfo.minTouchTarget.coerceAtLeast(50.dp)
    val englishButton: @Composable (Modifier) -> Unit = { btnModifier ->
        Surface(
            onClick = {
                audioEngine.playTap()
                audioEngine.speakEnglish(member.spokenEnglish)
            },
            shape = RoundedCornerShape(LittleGeniusRadii.button),
            color = memberAccent,
            modifier = btnModifier
                .heightIn(min = minTouch)
                .testTag("family_speak_en_${member.id}")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear English", tint = btnContent)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "English",
                    style = MaterialTheme.typography.titleMedium,
                    color = btnContent,
                    textAlign = TextAlign.Center
                )
            }
        }
    }
    val hindiButton: @Composable (Modifier) -> Unit = { btnModifier ->
        Surface(
            onClick = {
                audioEngine.playTap()
                audioEngine.speakHindiAlwaysIfVoiceOn(member.spokenHindi)
            },
            shape = RoundedCornerShape(LittleGeniusRadii.button),
            color = colors.surface,
            border = BorderStroke(1.5.dp, memberAccent),
            modifier = btnModifier
                .heightIn(min = minTouch)
                .testTag("family_speak_hi_${member.id}")
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = "Hear Hindi", tint = memberAccent)
                Spacer(Modifier.width(6.dp))
                Text(
                    text = "हिन्दी",
                    style = MaterialTheme.typography.titleMedium.copy(fontFamily = DevanagariFontFamily),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center
                )
            }
        }
    }

    if (windowInfo.isUltraCompact) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            englishButton(Modifier.fillMaxWidth())
            hindiButton(Modifier.fillMaxWidth())
        }
    } else {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            englishButton(Modifier.weight(1f))
            hindiButton(Modifier.weight(1f))
        }
    }
}

private fun buildFamilyQuizPrompts(
    list: List<FamilyMemberItem>,
    colors: AppColors
): List<ReusableQuizPrompt> {
    val selected = list.shuffled().take(5)
    return selected.mapIndexed { idx, target ->
        val distractors = list.filter { it.id != target.id }.shuffled().take(2)
        val options = (listOf(target) + distractors).shuffled().map { member ->
            ReusableOptionItem(
                id = member.id,
                title = member.englishName,
                subtitle = member.hindiName,
                illustrationKey = if (idx % 2 == 0) member.illustrationKey else null,
                accentColor = colors.flashcardAccent(member.accentColor),
                cardColor = colors.flashcardTint(member.cardColor, member.accentColor),
                isHindiSubtitle = true
            )
        }
        val showPicturePrompt = idx % 2 == 1
        ReusableQuizPrompt(
            targetItemId = target.id,
            promptTitle = if (showPicturePrompt) "Who is this in our family?" else target.whoQuestion,
            promptSubtitle = if (showPicturePrompt) "Tap the matching name!" else "Who is this? (${target.hindiName})",
            spokenPrompt = if (showPicturePrompt) "Who is this family member?" else target.whoQuestion,
            promptIllustrationKey = if (showPicturePrompt) target.illustrationKey else null,
            showIllustrationOnPrompt = showPicturePrompt,
            correctOptionId = target.id,
            options = options,
            gentleHintText = "Look closely! That is ${target.englishName}, ${target.hindiName}!"
        )
    }
}
