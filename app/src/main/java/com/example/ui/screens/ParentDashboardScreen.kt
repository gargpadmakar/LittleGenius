package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.*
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
import com.example.R
import com.example.data.local.LearningSessionEntity
import com.example.domain.model.AppThemeOption
import com.example.domain.model.CategoryProgressSummary
import com.example.domain.model.GardenRewardStatus
import com.example.domain.model.LearningCategory
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.ParentSettings
import com.example.domain.model.RevisionRecommendation
import com.example.domain.model.SpeechSpeed
import com.example.domain.model.StoryBookItem
import com.example.domain.model.ThemePreference
import com.example.ui.components.platformFocusRing
import com.example.ui.theme.*
import kotlin.math.roundToInt
import kotlin.random.Random

@Composable
fun ParentGateDialog(
    onSuccess: () -> Unit,
    onDismiss: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val challenge = remember {
        val a = Random.nextInt(4, 9)
        val b = Random.nextInt(2, 7)
        val answer = a + b
        val options = (setOf(answer, answer + 2, answer - 1, answer + 4)).toList().shuffled()
        Triple("$a + $b = ?", answer, options)
    }
    var wrongAttempt by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.surface,
        shape = RoundedCornerShape(28.dp),
        icon = {
            Icon(
                imageVector = Icons.Rounded.Lock,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = stringResource(id = R.string.parent_gate_title),
                style = MaterialTheme.typography.headlineMedium,
                color = colors.textPrimary
            )
        },
        text = {
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = stringResource(id = R.string.parent_gate_subtitle),
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary,
                    textAlign = TextAlign.Center
                )
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = colors.primaryContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = challenge.first,
                        style = MaterialTheme.typography.headlineLarge,
                        color = colors.onPrimaryContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 12.dp)
                    )
                }

                if (wrongAttempt) {
                    Text(
                        text = "Not quite — please check the sum and try again.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.danger
                    )
                }

                if (windowInfo.isSmallPhone) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        challenge.third.chunked(2).forEach { pair ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                pair.forEach { num ->
                                    ParentGateOptionButton(
                                        num = num,
                                        onClick = {
                                            if (num == challenge.second) onSuccess() else wrongAttempt = true
                                        },
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        challenge.third.forEach { num ->
                            ParentGateOptionButton(
                                num = num,
                                onClick = {
                                    if (num == challenge.second) onSuccess() else wrongAttempt = true
                                },
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        },
        confirmButton = {},
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier.testTag("parent_gate_cancel")
            ) {
                Text("Back to Kids Mode", color = colors.textSecondary)
            }
        }
    )
}

@Composable
private fun ParentGateOptionButton(
    num: Int,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(16.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.primary,
            contentColor = colors.onPrimary
        ),
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp),
        modifier = modifier
            .heightIn(min = 48.dp)
            .platformFocusRing(colors.primary, RoundedCornerShape(16.dp))
            .testTag("parent_gate_opt_$num")
    ) {
        Text(
            text = num.toString(),
            style = MaterialTheme.typography.titleMedium
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentDashboardScreen(
    stats: LearningDashboardStats,
    settings: ParentSettings,
    themePreference: ThemePreference,
    totalSessionsCount: Int = 0,
    recentSessions: List<LearningSessionEntity> = emptyList(),
    recommendations: List<RevisionRecommendation> = emptyList(),
    gardenRewards: List<GardenRewardStatus> = emptyList(),
    favoriteStories: List<StoryBookItem> = emptyList(),
    onOpenThemeSettings: () -> Unit,
    onSetEyeComfortEnabled: (Boolean) -> Unit = {},
    onStartRevisionSession: () -> Unit = {},
    onSetVoiceEnabled: (Boolean) -> Unit,
    onSetSoundEffectsEnabled: (Boolean) -> Unit,
    onSetAutoSpeakOnCard: (Boolean) -> Unit,
    onSetSpeechSpeed: (SpeechSpeed) -> Unit,
    onSetHindiPromptEnabled: (Boolean) -> Unit,
    onSetVoiceActivitiesEnabled: (Boolean) -> Unit = {},
    onSetAudioVolumePercent: (Int) -> Unit = {},
    onSetDailyTimeLimitMinutes: (Int) -> Unit = {},
    onSetCategoryHidden: (String, Boolean) -> Unit = { _, _ -> },
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    var showResetConfirm by remember { mutableStateOf(false) }
    var showCategoryManager by remember { mutableStateOf(false) }
    val dashboardMaxWidth = windowInfo.maxReadableWidth
    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

    if (showResetConfirm) {
        AlertDialog(
            onDismissRequest = { showResetConfirm = false },
            containerColor = colors.surface,
            title = {
                Text(
                    text = "Reset Learning Progress?",
                    color = colors.textPrimary
                )
            },
            text = {
                Text(
                    text = "This clears all saved stars, garden badges, stories, and category progress stored locally on this device.",
                    color = colors.textSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onResetProgress()
                        showResetConfirm = false
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = colors.danger,
                        contentColor = colors.contrastContentOn(colors.danger)
                    )
                ) {
                    Text("Reset")
                }
            },
            dismissButton = {
                TextButton(onClick = { showResetConfirm = false }) {
                    Text("Cancel", color = colors.textSecondary)
                }
            }
        )
    }

    @Composable
    fun DashboardTopBar(horizontalPad: androidx.compose.ui.unit.Dp) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dashboardMaxWidth)
                    .padding(horizontal = horizontalPad, vertical = if (windowInfo.isCompactHeight) 8.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(50),
                    color = colors.surface,
                    border = BorderStroke(2.dp, colors.outline),
                    modifier = Modifier
                        .size(windowInfo.minTouchTarget)
                        .platformFocusRing(colors.primary, RoundedCornerShape(50))
                        .testTag("parent_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (windowInfo.isWearOs) "Parents" else "Parent Learning Dashboard",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = if (windowInfo.isUltraCompact) 17.sp else if (windowInfo.isSmallPhone) 20.sp else 24.sp
                        ),
                        color = colors.textPrimary
                    )
                    if (!windowInfo.isWearOs) {
                        Text(
                            text = "Insights, Smart Revision & Child Safety Controls",
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary
                        )
                    }
                }
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        if (!scrollChrome) {
            DashboardTopBar(horizontalPad = windowInfo.horizontalPadding)
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = windowInfo.horizontalPadding,
                    vertical = if (windowInfo.isCompactHeight) 8.dp else 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = dashboardMaxWidth)
            ) {
                if (scrollChrome) {
                    item {
                        DashboardTopBar(horizontalPad = 0.dp)
                    }
                }
                item {
                    val mins = stats.totalLearningSeconds / 60
                    val secs = stats.totalLearningSeconds % 60
                    val formattedTime = if (mins > 0) "${mins}m ${secs}s" else "${secs}s"
                    val displayedSessions = maxOf(totalSessionsCount, stats.modulesVisitedCount)

                    if (windowInfo.isUltraCompact) {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            StatMetricCard(
                                label = "Total Sessions",
                                value = displayedSessions.toString(),
                                icon = Icons.Rounded.History,
                                color = colors.primary,
                                bgColor = colors.primaryContainer,
                                isSmallPhone = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            StatMetricCard(
                                label = "Recognized",
                                value = stats.itemsRepeatedlyRecognized.toString(),
                                icon = Icons.Rounded.Verified,
                                color = colors.tertiary,
                                bgColor = colors.tertiaryContainer,
                                isSmallPhone = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            StatMetricCard(
                                label = "Categories Completed",
                                value = "${stats.categoriesCompleted}/${stats.totalCategories}",
                                icon = Icons.Rounded.EmojiEvents,
                                color = colors.highlight,
                                bgColor = colors.highlightContainer,
                                isSmallPhone = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                            StatMetricCard(
                                label = "Learning Time",
                                value = formattedTime,
                                icon = Icons.Rounded.Timer,
                                color = colors.info,
                                bgColor = colors.infoContainer,
                                isSmallPhone = true,
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    } else if (windowInfo.widthDp >= 720.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatMetricCard(
                                label = "Sessions",
                                value = displayedSessions.toString(),
                                icon = Icons.Rounded.History,
                                color = colors.primary,
                                bgColor = colors.primaryContainer,
                                isSmallPhone = false,
                                modifier = Modifier.weight(1f)
                            )
                            StatMetricCard(
                                label = "Recognized",
                                value = stats.itemsRepeatedlyRecognized.toString(),
                                icon = Icons.Rounded.Verified,
                                color = colors.tertiary,
                                bgColor = colors.tertiaryContainer,
                                isSmallPhone = false,
                                modifier = Modifier.weight(1f)
                            )
                            StatMetricCard(
                                label = "Completed",
                                value = "${stats.categoriesCompleted}/${stats.totalCategories}",
                                icon = Icons.Rounded.EmojiEvents,
                                color = colors.highlight,
                                bgColor = colors.highlightContainer,
                                isSmallPhone = false,
                                modifier = Modifier.weight(1f)
                            )
                            StatMetricCard(
                                label = "Learning Time",
                                value = formattedTime,
                                icon = Icons.Rounded.Timer,
                                color = colors.info,
                                bgColor = colors.infoContainer,
                                isSmallPhone = false,
                                modifier = Modifier.weight(1f)
                            )
                        }
                    } else {
                        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatMetricCard(
                                    label = "Total Sessions",
                                    value = displayedSessions.toString(),
                                    icon = Icons.Rounded.History,
                                    color = colors.primary,
                                    bgColor = colors.primaryContainer,
                                    isSmallPhone = windowInfo.isSmallPhone,
                                    modifier = Modifier.weight(1f)
                                )
                                StatMetricCard(
                                    label = "Recognized",
                                    value = stats.itemsRepeatedlyRecognized.toString(),
                                    icon = Icons.Rounded.Verified,
                                    color = colors.tertiary,
                                    bgColor = colors.tertiaryContainer,
                                    isSmallPhone = windowInfo.isSmallPhone,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                StatMetricCard(
                                    label = "Categories Completed",
                                    value = "${stats.categoriesCompleted}/${stats.totalCategories}",
                                    icon = Icons.Rounded.EmojiEvents,
                                    color = colors.highlight,
                                    bgColor = colors.highlightContainer,
                                    isSmallPhone = windowInfo.isSmallPhone,
                                    modifier = Modifier.weight(1f)
                                )
                                StatMetricCard(
                                    label = "Learning Time",
                                    value = formattedTime,
                                    icon = Icons.Rounded.Timer,
                                    color = colors.info,
                                    bgColor = colors.infoContainer,
                                    isSmallPhone = windowInfo.isSmallPhone,
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }

                // Revision Recommendations + Launch Button
                item {
                    RevisionRecommendationsCard(
                        recommendations = recommendations,
                        onStartRevisionSession = onStartRevisionSession
                    )
                }

                // Visual Progress Chart + Garden & Favorite Stories Summary
                item {
                    val unlockedBadges = gardenRewards.filter { it.isUnlocked }
                    Surface(
                        shape = RoundedCornerShape(24.dp),
                        color = colors.surface,
                        border = BorderStroke(1.5.dp, colors.outline),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = "Garden Rewards & Favorites",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${unlockedBadges.size}/${gardenRewards.size} garden rewards unlocked" +
                                    if (unlockedBadges.isNotEmpty()) " (${unlockedBadges.joinToString { it.spec.title }})" else "",
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary
                            )
                            if (favoriteStories.isNotEmpty()) {
                                Text(
                                    text = "Favorite Stories: ${favoriteStories.joinToString { it.englishTitle }}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = colors.primary
                                )
                            }
                            if (recentSessions.isNotEmpty()) {
                                HorizontalDivider(color = colors.outline.copy(alpha = 0.6f))
                                Text(
                                    text = "Recent Activity History",
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold
                                )
                                recentSessions.take(4).forEach { s ->
                                    Text(
                                        text = "• ${s.activityLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                            }
                        }
                    }
                }

                if (windowInfo.widthDp >= 720.dp) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(18.dp),
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Text(
                                    text = "Category Progress",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
                                )
                                stats.categorySummaries.forEach { summary ->
                                    CategoryProgressRowCard(
                                        summary = summary,
                                        isSmallPhone = false
                                    )
                                }
                            }

                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Text(
                                    text = "Parent Controls",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
                                )
                                BabyEyeComfortCard(
                                    enabled = themePreference.themeOption == AppThemeOption.EYE_COMFORT,
                                    onToggle = onSetEyeComfortEnabled
                                )
                                ThemeSettingsEntryCard(
                                    themePreference = themePreference,
                                    onClick = onOpenThemeSettings
                                )
                                AudioSettingsCard(
                                    settings = settings,
                                    onSetVoiceEnabled = onSetVoiceEnabled,
                                    onSetSoundEffectsEnabled = onSetSoundEffectsEnabled,
                                    onSetAutoSpeakOnCard = onSetAutoSpeakOnCard,
                                    onSetHindiPromptEnabled = onSetHindiPromptEnabled,
                                    onSetVoiceActivitiesEnabled = onSetVoiceActivitiesEnabled,
                                    onSetAudioVolumePercent = onSetAudioVolumePercent,
                                    onSetDailyTimeLimitMinutes = onSetDailyTimeLimitMinutes,
                                    onSetSpeechSpeed = onSetSpeechSpeed
                                )
                                CategoryVisibilityCard(
                                    hiddenCategoryIds = settings.hiddenCategoryIds,
                                    expanded = showCategoryManager,
                                    onToggleExpand = { showCategoryManager = !showCategoryManager },
                                    onToggleCategory = onSetCategoryHidden
                                )
                                SafetyModeCard()
                                ResetProgressButton(onClick = { showResetConfirm = true })
                            }
                        }
                    }
                } else {
                    item {
                        Text(
                            text = "Category Progress",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = 4.dp)
                        )
                    }

                    items(stats.categorySummaries, key = { it.category.id }) { summary ->
                        CategoryProgressRowCard(
                            summary = summary,
                            isSmallPhone = windowInfo.isSmallPhone
                        )
                    }

                    item {
                        Text(
                            text = "Theme, Time Limit & Audio Controls",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = 6.dp)
                        )
                    }

                    item {
                        BabyEyeComfortCard(
                            enabled = themePreference.themeOption == AppThemeOption.EYE_COMFORT,
                            onToggle = onSetEyeComfortEnabled
                        )
                    }

                    item {
                        ThemeSettingsEntryCard(
                            themePreference = themePreference,
                            onClick = onOpenThemeSettings
                        )
                    }

                    item {
                        AudioSettingsCard(
                            settings = settings,
                            onSetVoiceEnabled = onSetVoiceEnabled,
                            onSetSoundEffectsEnabled = onSetSoundEffectsEnabled,
                            onSetAutoSpeakOnCard = onSetAutoSpeakOnCard,
                            onSetHindiPromptEnabled = onSetHindiPromptEnabled,
                            onSetVoiceActivitiesEnabled = onSetVoiceActivitiesEnabled,
                            onSetAudioVolumePercent = onSetAudioVolumePercent,
                            onSetDailyTimeLimitMinutes = onSetDailyTimeLimitMinutes,
                            onSetSpeechSpeed = onSetSpeechSpeed
                        )
                    }

                    item {
                        CategoryVisibilityCard(
                            hiddenCategoryIds = settings.hiddenCategoryIds,
                            expanded = showCategoryManager,
                            onToggleExpand = { showCategoryManager = !showCategoryManager },
                            onToggleCategory = onSetCategoryHidden
                        )
                    }

                    item {
                        SafetyModeCard()
                    }

                    item {
                        ResetProgressButton(onClick = { showResetConfirm = true })
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun RevisionRecommendationsCard(
    recommendations: List<RevisionRecommendation>,
    onStartRevisionSession: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.highlightContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.5.dp, colors.highlight),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(if (windowInfo.isWearOs) 12.dp else 16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.primary)
                Text(
                    text = "Smart Revision Recommendations",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
            }
            if (recommendations.isEmpty()) {
                Text(
                    text = "Great balance across modules! Launch a mixed recap anytime.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            } else {
                recommendations.take(3).forEach { rec ->
                    Text(
                        text = "• ${rec.title} — ${rec.reason}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textPrimary
                    )
                }
            }
            Button(
                onClick = onStartRevisionSession,
                shape = RoundedCornerShape(18.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = colors.primary,
                    contentColor = colors.onPrimary
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 48.dp)
                    .platformFocusRing(colors.primary, RoundedCornerShape(18.dp))
                    .testTag("parent_launch_revision_button")
            ) {
                Text("Start Revision Session", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
private fun CategoryVisibilityCard(
    hiddenCategoryIds: Set<String>,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onToggleCategory: (String, Boolean) -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Manage Available Categories",
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${LearningCategory.entries.size - hiddenCategoryIds.size} of ${LearningCategory.entries.size} shown on Home",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary
                    )
                }
                TextButton(
                    onClick = onToggleExpand,
                    modifier = Modifier.testTag("parent_manage_categories_toggle")
                ) {
                    Text(if (expanded) "Hide List" else "Customize")
                }
            }

            if (expanded) {
                HorizontalDivider(color = colors.outline)
                LearningCategory.entries.forEach { cat ->
                    val visible = cat.id !in hiddenCategoryIds
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = cat.title,
                            style = MaterialTheme.typography.bodyLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                        Switch(
                            checked = visible,
                            onCheckedChange = { checked -> onToggleCategory(cat.id, !checked) },
                            modifier = Modifier.testTag("parent_cat_toggle_${cat.id}")
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun BabyEyeComfortCard(
    enabled: Boolean,
    onToggle: (Boolean) -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = if (enabled) colors.tertiaryContainer.copy(alpha = 0.72f) else colors.surface,
        border = BorderStroke(1.5.dp, if (enabled) colors.tertiary else colors.outline),
        shadowElevation = LittleGeniusElevation.subtle,
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(if (windowInfo.isWearOs) 12.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!windowInfo.isWearOs) {
                Surface(
                    shape = CircleShape,
                    color = colors.tertiaryContainer,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Visibility,
                            contentDescription = null,
                            tint = colors.tertiary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                Text(
                    text = "Baby Eye Comfort Theme",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Warm low blue-light paper colors gentle on baby & toddler eyes",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
            Switch(
                checked = enabled,
                onCheckedChange = onToggle,
                modifier = Modifier.testTag("parent_eye_comfort_switch")
            )
        }
    }
}

@Composable
private fun ThemeSettingsEntryCard(
    themePreference: ThemePreference,
    onClick: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.42f)),
        shadowElevation = LittleGeniusElevation.subtle,
        modifier = Modifier
            .fillMaxWidth()
            .platformFocusRing(colors.primary, RoundedCornerShape(24.dp))
            .testTag("parent_theme_settings_button")
    ) {
        Row(
            modifier = Modifier.padding(if (windowInfo.isWearOs) 12.dp else 16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (!windowInfo.isWearOs) {
                Surface(
                    shape = CircleShape,
                    color = colors.primaryContainer,
                    modifier = Modifier.size(46.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Palette,
                            contentDescription = null,
                            tint = colors.primary,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Theme & Appearance",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${themePreference.themeOption.title} • ${themePreference.appearanceMode.label}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
                Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
                    colors.previewSwatches.forEach { swatch ->
                        Surface(
                            shape = CircleShape,
                            color = swatch,
                            border = BorderStroke(1.dp, colors.outline),
                            modifier = Modifier.size(14.dp)
                        ) {}
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open Theme & Appearance",
                tint = colors.primary
            )
        }
    }
}

@Composable
private fun CategoryProgressRowCard(
    summary: CategoryProgressSummary,
    isSmallPhone: Boolean
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = summary.category.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary,
                    modifier = Modifier.weight(1f)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(50),
                    color = if (summary.isCompleted) colors.successContainer else colors.primaryContainer
                ) {
                    Text(
                        text = summary.statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        color = colors.textPrimary,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
            LinearProgressIndicator(
                progress = { summary.progressFraction },
                color = if (summary.isCompleted) colors.success else colors.primary,
                trackColor = colors.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )
            Text(
                text = "${summary.introducedCount}/${summary.totalCount} explored • ${summary.recognizedCount} mastered" +
                    if (summary.quizAttempts > 0 || summary.revisionsCompleted > 0) {
                        " • ${summary.quizCorrect}/${summary.quizAttempts} quiz • ${summary.revisionsCompleted} revised"
                    } else "",
                style = MaterialTheme.typography.bodySmall.copy(
                    fontSize = if (isSmallPhone) 11.sp else 12.sp
                ),
                color = colors.textSecondary
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun AudioSettingsCard(
    settings: ParentSettings,
    onSetVoiceEnabled: (Boolean) -> Unit,
    onSetSoundEffectsEnabled: (Boolean) -> Unit,
    onSetAutoSpeakOnCard: (Boolean) -> Unit,
    onSetHindiPromptEnabled: (Boolean) -> Unit,
    onSetVoiceActivitiesEnabled: (Boolean) -> Unit,
    onSetAudioVolumePercent: (Int) -> Unit,
    onSetDailyTimeLimitMinutes: (Int) -> Unit,
    onSetSpeechSpeed: (SpeechSpeed) -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SettingToggleRow(
                title = "Voice Pronunciation",
                subtitle = "Speak English & Hindi words aloud",
                checked = settings.voiceEnabled,
                onCheckedChange = onSetVoiceEnabled,
                testTag = "setting_voice_toggle"
            )
            HorizontalDivider(color = colors.outline)
            SettingToggleRow(
                title = "Playful Sound Effects",
                subtitle = "Chimes, stars, and animal sound cues",
                checked = settings.soundEffectsEnabled,
                onCheckedChange = onSetSoundEffectsEnabled,
                testTag = "setting_sfx_toggle"
            )
            HorizontalDivider(color = colors.outline)
            SettingToggleRow(
                title = "Auto-Speak New Cards",
                subtitle = "Automatically read card aloud when opened",
                checked = settings.autoSpeakOnCard,
                onCheckedChange = onSetAutoSpeakOnCard,
                testTag = "setting_autospeak_toggle"
            )
            HorizontalDivider(color = colors.outline)
            SettingToggleRow(
                title = "Hindi Voice Support",
                subtitle = "Enable Hindi pronunciation prompts",
                checked = settings.hindiPromptEnabled,
                onCheckedChange = onSetHindiPromptEnabled,
                testTag = "setting_hindi_toggle"
            )
            HorizontalDivider(color = colors.outline)
            SettingToggleRow(
                title = "Optional Voice Activities",
                subtitle = "Allow Voice Play & tap-to-speak microphone",
                checked = settings.voiceActivitiesEnabled,
                onCheckedChange = onSetVoiceActivitiesEnabled,
                testTag = "setting_voice_activities_toggle"
            )
            HorizontalDivider(color = colors.outline)

            Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "App Audio Volume (${settings.audioVolumePercent}%)",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Slider(
                    value = settings.audioVolumePercent.toFloat(),
                    onValueChange = { v -> onSetAudioVolumePercent(v.roundToInt()) },
                    valueRange = 0f..100f,
                    modifier = Modifier.testTag("setting_volume_slider")
                )
            }

            HorizontalDivider(color = colors.outline)

            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Daily Gentle Time Reminder",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(0, 15, 20, 30, 45).forEach { mins ->
                        FilterChip(
                            selected = settings.dailyTimeLimitMinutes == mins,
                            onClick = { onSetDailyTimeLimitMinutes(mins) },
                            label = { Text(if (mins == 0) "Off" else "${mins}m") },
                            modifier = Modifier.testTag("setting_time_limit_$mins")
                        )
                    }
                }
            }

            HorizontalDivider(color = colors.outline)
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Voice Speed",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    SpeechSpeed.entries.forEach { speed ->
                        val selected = settings.speechSpeed == speed
                        FilterChip(
                            selected = selected,
                            onClick = { onSetSpeechSpeed(speed) },
                            label = {
                                Text(text = speed.label)
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun SafetyModeCard() {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = colors.successContainer,
        border = BorderStroke(1.5.dp, colors.success.copy(alpha = 0.5f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.Shield,
                contentDescription = null,
                tint = colors.success,
                modifier = Modifier.size(30.dp)
            )
            Column {
                Text(
                    text = "Child-Safe Offline Mode Active",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Text(
                    text = "No ads, no external links, no account required, no background recording, and all progress stays privately on this device.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.textSecondary
                )
            }
        }
    }
}

@Composable
private fun ResetProgressButton(onClick: () -> Unit) {
    val colors = AppTheme.colors
    OutlinedButton(
        onClick = onClick,
        border = BorderStroke(1.5.dp, colors.danger),
        shape = RoundedCornerShape(20.dp),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("parent_reset_button")
    ) {
        Text(
            text = "Reset Local Progress",
            color = colors.danger,
            style = MaterialTheme.typography.titleMedium,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun StatMetricCard(
    label: String,
    value: String,
    icon: ImageVector,
    color: Color,
    bgColor: Color,
    isSmallPhone: Boolean,
    modifier: Modifier = Modifier
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = bgColor,
        border = BorderStroke(1.5.dp, color.copy(alpha = 0.38f)),
        modifier = modifier
    ) {
        Column(
            modifier = Modifier.padding(if (isSmallPhone) 11.dp else 14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = color, modifier = Modifier.size(24.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.headlineMedium.copy(
                    fontSize = if (isSmallPhone) 20.sp else 24.sp
                ),
                color = colors.textPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = label,
                style = MaterialTheme.typography.bodyMedium.copy(
                    fontSize = if (isSmallPhone) 12.sp else 14.sp
                ),
                color = colors.textSecondary
            )
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val colors = AppTheme.colors
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f).padding(end = 12.dp)) {
            Text(text = title, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            Text(text = subtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            modifier = Modifier.testTag(testTag)
        )
    }
}
