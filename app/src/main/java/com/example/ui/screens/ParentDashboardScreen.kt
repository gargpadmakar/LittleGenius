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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.CategoryProgressSummary
import com.example.domain.model.LearningDashboardStats
import com.example.domain.model.ParentSettings
import com.example.domain.model.SpeechSpeed
import com.example.domain.model.ThemePreference
import com.example.ui.theme.*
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
        contentPadding = PaddingValues(horizontal = 4.dp),
        modifier = modifier
            .height(48.dp)
            .testTag("parent_gate_opt_$num")
    ) {
        Text(
            text = num.toString(),
            style = MaterialTheme.typography.titleMedium,
            maxLines = 1
        )
    }
}

@Composable
fun ParentDashboardScreen(
    stats: LearningDashboardStats,
    settings: ParentSettings,
    themePreference: ThemePreference,
    onOpenThemeSettings: () -> Unit,
    onSetVoiceEnabled: (Boolean) -> Unit,
    onSetSoundEffectsEnabled: (Boolean) -> Unit,
    onSetAutoSpeakOnCard: (Boolean) -> Unit,
    onSetSpeechSpeed: (SpeechSpeed) -> Unit,
    onSetHindiPromptEnabled: (Boolean) -> Unit,
    onResetProgress: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    var showResetConfirm by remember { mutableStateOf(false) }
    val dashboardMaxWidth = if (windowInfo.useTwoPane) 980.dp else 760.dp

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
                    text = "This clears all saved stars and category progress stored locally on this device.",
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

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = dashboardMaxWidth)
                    .padding(horizontal = windowInfo.horizontalPadding, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = RoundedCornerShape(50),
                    color = colors.surface,
                    border = BorderStroke(2.dp, colors.outline),
                    modifier = Modifier
                        .size(48.dp)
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
                        text = "Parent Dashboard",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = if (windowInfo.isSmallPhone) 20.sp else 24.sp
                        ),
                        color = colors.textPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Offline Progress & Safety Settings",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.textSecondary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = windowInfo.horizontalPadding,
                    vertical = 12.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = dashboardMaxWidth)
            ) {
                item {
                    val mins = stats.totalLearningSeconds / 60
                    val secs = stats.totalLearningSeconds % 60
                    val formattedTime = if (mins > 0) "${mins}m ${secs}s" else "${secs}s"

                    if (windowInfo.widthDp >= 720.dp) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            StatMetricCard(
                                label = "Letters Introduced",
                                value = stats.lettersIntroduced.toString(),
                                icon = Icons.Rounded.Abc,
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
                                    label = "Letters Introduced",
                                    value = stats.lettersIntroduced.toString(),
                                    icon = Icons.Rounded.Abc,
                                    color = colors.primary,
                                    bgColor = colors.primaryContainer,
                                    isSmallPhone = windowInfo.isSmallPhone,
                                    modifier = Modifier.weight(1f)
                                )
                                StatMetricCard(
                                    label = "Repeatedly Recognized",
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
                                    text = "Parent Settings",
                                    style = MaterialTheme.typography.titleLarge,
                                    color = colors.textPrimary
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
                                    onSetSpeechSpeed = onSetSpeechSpeed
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
                            text = "Theme & Audio Settings",
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                            modifier = Modifier.padding(top = 6.dp)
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
                            onSetSpeechSpeed = onSetSpeechSpeed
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

@Composable
private fun ThemeSettingsEntryCard(
    themePreference: ThemePreference,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(24.dp),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.primary.copy(alpha = 0.42f)),
        shadowElevation = LittleGeniusElevation.subtle,
        modifier = Modifier
            .fillMaxWidth()
            .testTag("parent_theme_settings_button")
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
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
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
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
                    modifier = Modifier.weight(1f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${summary.introducedCount}/${summary.totalCount} seen • ${summary.recognizedCount} mastered",
                    style = MaterialTheme.typography.bodyMedium.copy(
                        fontSize = if (isSmallPhone) 12.sp else 14.sp
                    ),
                    color = colors.textSecondary
                )
            }
            LinearProgressIndicator(
                progress = { summary.progressFraction },
                color = colors.primary,
                trackColor = colors.primaryContainer,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(10.dp)
            )
            if (summary.visited || summary.activitiesCompleted > 0 || summary.quizAttempts > 0 || summary.revisionsCompleted > 0) {
                Text(
                    text = "Visited • ${summary.activitiesCompleted} activities • ${summary.quizCorrect}/${summary.quizAttempts} quiz • ${summary.revisionsCompleted} revised",
                    style = MaterialTheme.typography.bodySmall.copy(
                        fontSize = if (isSmallPhone) 11.sp else 12.sp
                    ),
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun AudioSettingsCard(
    settings: ParentSettings,
    onSetVoiceEnabled: (Boolean) -> Unit,
    onSetSoundEffectsEnabled: (Boolean) -> Unit,
    onSetAutoSpeakOnCard: (Boolean) -> Unit,
    onSetHindiPromptEnabled: (Boolean) -> Unit,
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
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = "Voice Speed",
                    style = MaterialTheme.typography.titleMedium,
                    color = colors.textPrimary
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpeechSpeed.entries.forEach { speed ->
                        val selected = settings.speechSpeed == speed
                        FilterChip(
                            selected = selected,
                            onClick = { onSetSpeechSpeed(speed) },
                            label = {
                                Text(
                                    text = speed.label,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            },
                            modifier = Modifier.weight(1f)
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
                    text = "No ads, no external links, no account required, and all progress stays privately on this device.",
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
            .height(52.dp)
            .testTag("parent_reset_button")
    ) {
        Text(
            text = "Reset Local Progress",
            color = colors.danger,
            style = MaterialTheme.typography.titleMedium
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
                color = colors.textSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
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
