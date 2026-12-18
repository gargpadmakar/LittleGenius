package com.example.ui.screens

import androidx.compose.animation.AnimatedContent
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.NavigateBefore
import androidx.compose.material.icons.automirrored.rounded.NavigateNext
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.domain.model.BodySafetyRule
import com.example.domain.model.BodySafetyZone
import com.example.domain.model.BodySafetyZoneLevel
import com.example.domain.model.SafeTouchScenario
import com.example.domain.model.TouchSafetyType
import com.example.ui.components.platformFocusRing
import com.example.ui.theme.AppTheme
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.LittleGeniusElevation
import com.example.ui.theme.LittleGeniusRadii
import com.example.ui.theme.rememberWindowAdaptiveInfo

enum class SafeTouchSubTab(val id: String, val label: String) {
    BODY_ZONES("zones", "Body Rules"),
    SCENARIO_CARDS("cards", "Good vs Bad"),
    SAFETY_QUIZ("quiz", "Safety Quiz")
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SafeTouchLearningPane(
    activeSubTab: SafeTouchSubTab,
    onSubTabSelected: (SafeTouchSubTab) -> Unit,
    safetyZones: List<BodySafetyZone>,
    selectedZoneIndex: Int,
    onZoneSelected: (Int) -> Unit,
    safetyRules: List<BodySafetyRule>,
    scenarios: List<SafeTouchScenario>,
    scenarioIndex: Int,
    onScenarioIndexChanged: (Int) -> Unit,
    quizQuestions: List<SafeTouchScenario>,
    quizIndex: Int,
    quizSolved: Boolean,
    quizWrongAttempted: Boolean,
    onQuizAnswer: (TouchSafetyType) -> Unit,
    onRestartQuiz: () -> Unit,
    isSmallPhone: Boolean,
    audioEngine: AudioEngine,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors

    Column(
        modifier = modifier.testTag("safe_touch_pane"),
        verticalArrangement = Arrangement.spacedBy(10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Sub-tab switcher: Body Rules | Good vs Bad | Safety Quiz
        if (windowInfo.isUltraCompact) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                SafeTouchSubTab.entries.forEach { tab ->
                    val selected = activeSubTab == tab
                    Surface(
                        onClick = {
                            audioEngine.playTap()
                            onSubTabSelected(tab)
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) colors.secondary else colors.surface,
                        border = BorderStroke(1.5.dp, if (selected) colors.secondary else colors.outline),
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 48.dp)
                            .platformFocusRing(colors.secondary, RoundedCornerShape(18.dp))
                            .testTag("safety_tab_${tab.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.onSecondary else colors.textPrimary,
                                textAlign = TextAlign.Center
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
                SafeTouchSubTab.entries.forEach { tab ->
                    val selected = activeSubTab == tab
                    Surface(
                        onClick = {
                            audioEngine.playTap()
                            onSubTabSelected(tab)
                        },
                        shape = RoundedCornerShape(18.dp),
                        color = if (selected) colors.secondary else colors.surface,
                        border = BorderStroke(1.5.dp, if (selected) colors.secondary else colors.outline),
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 48.dp)
                            .platformFocusRing(colors.secondary, RoundedCornerShape(18.dp))
                            .testTag("safety_tab_${tab.id}")
                    ) {
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 8.dp)
                        ) {
                            Text(
                                text = tab.label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) colors.onSecondary else colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }

        when (activeSubTab) {
            SafeTouchSubTab.BODY_ZONES -> {
                val activeZone = safetyZones[selectedZoneIndex.coerceIn(0, safetyZones.lastIndex)]
                val (zoneAccent, zoneContainer) = when (activeZone.zoneLevel) {
                    BodySafetyZoneLevel.SAFE -> colors.success to colors.successContainer
                    BodySafetyZoneLevel.ASK_FIRST -> colors.warning to colors.warningContainer
                    BodySafetyZoneLevel.PRIVATE_NO_TOUCH -> colors.danger to colors.dangerContainer
                }

                // Active Body Safety Zone Card
                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                    color = colors.surface,
                    border = BorderStroke(2.dp, zoneAccent.copy(alpha = 0.65f)),
                    shadowElevation = LittleGeniusElevation.card,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("safety_zone_detail_card")
                ) {
                    AnimatedContent(targetState = activeZone, label = "safety_zone_anim") { zone ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(zoneContainer.copy(alpha = 0.55f))
                                .padding(if (isSmallPhone) 14.dp else 16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = zoneAccent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = when (zone.zoneLevel) {
                                                BodySafetyZoneLevel.SAFE -> Icons.Rounded.ThumbUp
                                                BodySafetyZoneLevel.ASK_FIRST -> Icons.Rounded.HealthAndSafety
                                                BodySafetyZoneLevel.PRIVATE_NO_TOUCH -> Icons.Rounded.Shield
                                            },
                                            contentDescription = null,
                                            tint = colors.contrastContentOn(zoneAccent),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${zone.zoneLevel.englishLabel} · ${zone.zoneLevel.hindiLabel}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = DevanagariFontFamily
                                            ),
                                            color = colors.contrastContentOn(zoneAccent)
                                        )
                                    }
                                }
                            }

                            Text(
                                text = "${zone.englishTitle} — ${zone.hindiTitle}",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontFamily = DevanagariFontFamily,
                                    lineHeight = 29.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = zone.ruleSummary,
                                style = MaterialTheme.typography.bodyLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = zone.hindiSummary,
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = DevanagariFontFamily,
                                    lineHeight = 24.sp
                                ),
                                color = colors.textPrimary.copy(alpha = 0.90f)
                            )

                            if (windowInfo.isUltraCompact) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            audioEngine.speakEnglish(zone.spokenEnglish)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Hear Rule", textAlign = TextAlign.Center)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            audioEngine.speakHindiAlwaysIfVoiceOn(zone.spokenHindi)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "हिन्दी सुनें",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariFontFamily),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            audioEngine.speakEnglish(zone.spokenEnglish)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("Hear Rule", textAlign = TextAlign.Center)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            audioEngine.speakHindiAlwaysIfVoiceOn(zone.spokenHindi)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "हिन्दी सुनें",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariFontFamily),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }
                        }
                    }
                }

                // Quick Zone Selector Strip
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(vertical = 2.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    itemsIndexed(safetyZones) { index, zone ->
                        val selected = index == selectedZoneIndex
                        val chipAccent = when (zone.zoneLevel) {
                            BodySafetyZoneLevel.SAFE -> colors.success
                            BodySafetyZoneLevel.ASK_FIRST -> colors.warning
                            BodySafetyZoneLevel.PRIVATE_NO_TOUCH -> colors.danger
                        }
                        Surface(
                            onClick = {
                                audioEngine.playTap()
                                onZoneSelected(index)
                                audioEngine.speakEnglish(zone.spokenEnglish)
                            },
                            shape = RoundedCornerShape(16.dp),
                            color = if (selected) chipAccent else colors.surface,
                            border = BorderStroke(1.5.dp, if (selected) chipAccent else colors.outline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("safety_zone_chip_${zone.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Text(
                                    text = zone.englishTitle,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colors.contrastContentOn(chipAccent) else colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }

                // 3 Magic Safety Superpowers ("NO! -> Move Away -> Tell Grown-Up")
                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.card),
                    color = colors.infoContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.5.dp, colors.info.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("safety_three_rules_card")
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "3 Safety Superpowers · सुरक्षा के ३ नियम",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontFamily = DevanagariFontFamily,
                                fontWeight = FontWeight.Bold
                            ),
                            color = colors.textPrimary
                        )
                        safetyRules.forEach { rule ->
                            Surface(
                                onClick = {
                                    audioEngine.playTap()
                                    audioEngine.speakEnglish("${rule.englishTitle}. ${rule.description}")
                                },
                                shape = RoundedCornerShape(14.dp),
                                color = colors.surface,
                                border = BorderStroke(1.dp, colors.info.copy(alpha = 0.35f)),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .heightIn(min = 48.dp)
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier
                                            .size(28.dp)
                                            .background(colors.info, CircleShape)
                                    ) {
                                        Text(
                                            text = rule.stepNumber.toString(),
                                            style = MaterialTheme.typography.labelLarge,
                                            color = colors.contrastContentOn(colors.info),
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                    Column(
                                        modifier = Modifier.weight(1f),
                                        verticalArrangement = Arrangement.spacedBy(2.dp)
                                    ) {
                                        Text(
                                            text = "${rule.englishTitle} (${rule.hindiTitle})",
                                            style = MaterialTheme.typography.titleSmall.copy(
                                                fontFamily = DevanagariFontFamily,
                                                lineHeight = 22.sp,
                                                fontWeight = FontWeight.Bold
                                            ),
                                            color = colors.textPrimary
                                        )
                                        Text(
                                            text = rule.description,
                                            style = MaterialTheme.typography.bodySmall,
                                            color = colors.textSecondary
                                        )
                                        Text(
                                            text = rule.hindiDescription,
                                            style = MaterialTheme.typography.bodyMedium.copy(
                                                fontFamily = DevanagariFontFamily,
                                                lineHeight = 21.sp
                                            ),
                                            color = colors.textPrimary.copy(alpha = 0.90f)
                                        )
                                    }
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                                        contentDescription = "Hear rule ${rule.stepNumber}",
                                        tint = colors.info,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            SafeTouchSubTab.SCENARIO_CARDS -> {
                val card = scenarios[scenarioIndex.coerceIn(0, scenarios.lastIndex)]
                val isGood = card.safetyType == TouchSafetyType.GOOD_TOUCH
                val accent = if (isGood) colors.success else colors.danger
                val container = if (isGood) colors.successContainer else colors.dangerContainer

                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                    color = colors.surface,
                    border = BorderStroke(2.dp, accent.copy(alpha = 0.65f)),
                    shadowElevation = LittleGeniusElevation.card,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("safe_touch_scenario_card")
                ) {
                    AnimatedContent(targetState = card, label = "safe_touch_card_anim") { item ->
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(container.copy(alpha = 0.55f))
                                .padding(if (isSmallPhone) 14.dp else 18.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            FlowRow(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = accent
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 5.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (item.safetyType == TouchSafetyType.GOOD_TOUCH) {
                                                Icons.Rounded.Favorite
                                            } else {
                                                Icons.Rounded.PanTool
                                            },
                                            contentDescription = null,
                                            tint = colors.contrastContentOn(accent),
                                            modifier = Modifier.size(16.dp)
                                        )
                                        Text(
                                            text = "${item.safetyType.englishLabel} · ${item.safetyType.hindiLabel}",
                                            style = MaterialTheme.typography.labelLarge.copy(
                                                fontFamily = DevanagariFontFamily
                                            ),
                                            color = colors.contrastContentOn(accent)
                                        )
                                    }
                                }
                                Text(
                                    text = "${scenarioIndex + 1} / ${scenarios.size}",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textSecondary
                                )
                            }

                            Text(
                                text = item.englishTitle,
                                style = MaterialTheme.typography.headlineSmall.copy(
                                    fontWeight = FontWeight.Bold
                                ),
                                color = colors.textPrimary,
                                textAlign = TextAlign.Center
                            )
                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surface.copy(alpha = 0.94f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.40f))
                            ) {
                                Text(
                                    text = item.hindiTitle,
                                    style = MaterialTheme.typography.titleLarge.copy(
                                        fontFamily = DevanagariFontFamily,
                                        lineHeight = 30.sp
                                    ),
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                    modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                                )
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = colors.surface,
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = item.situation,
                                        style = MaterialTheme.typography.bodyLarge,
                                        color = colors.textPrimary
                                    )
                                    Text(
                                        text = item.hindiSituation,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = DevanagariFontFamily,
                                            lineHeight = 24.sp
                                        ),
                                        color = colors.textPrimary.copy(alpha = 0.90f)
                                    )
                                }
                            }

                            Surface(
                                shape = RoundedCornerShape(16.dp),
                                color = accent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.45f)),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = item.actionAdvice,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = colors.textPrimary,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = item.hindiActionAdvice,
                                        style = MaterialTheme.typography.bodyLarge.copy(
                                            fontFamily = DevanagariFontFamily,
                                            lineHeight = 24.sp
                                        ),
                                        color = colors.textPrimary.copy(alpha = 0.92f)
                                    )
                                }
                            }

                            if (windowInfo.isUltraCompact) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            audioEngine.speakEnglish("${item.spokenEnglish} ${item.actionAdvice}")
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("English", textAlign = TextAlign.Center)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            audioEngine.speakHindiAlwaysIfVoiceOn(item.spokenHindi)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "हिन्दी",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariFontFamily),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    FilledTonalButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            audioEngine.speakEnglish("${item.spokenEnglish} ${item.actionAdvice}")
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text("English", textAlign = TextAlign.Center)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playTap()
                                            audioEngine.speakHindiAlwaysIfVoiceOn(item.spokenHindi)
                                        },
                                        modifier = Modifier
                                            .weight(1f)
                                            .heightIn(min = 48.dp)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(6.dp))
                                        Text(
                                            text = "हिन्दी",
                                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = DevanagariFontFamily),
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                }
                            }

                            if (windowInfo.isUltraCompact) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playNext()
                                            val prev = if (scenarioIndex == 0) scenarios.lastIndex else scenarioIndex - 1
                                            onScenarioIndexChanged(prev)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = windowInfo.minTouchTarget)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Previous")
                                        Text("Previous", textAlign = TextAlign.Center)
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playNext()
                                            val next = if (scenarioIndex == scenarios.lastIndex) 0 else scenarioIndex + 1
                                            onScenarioIndexChanged(next)
                                        },
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .heightIn(min = windowInfo.minTouchTarget)
                                    ) {
                                        Text("Next", textAlign = TextAlign.Center)
                                        Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Next")
                                    }
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween
                                ) {
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playNext()
                                            val prev = if (scenarioIndex == 0) scenarios.lastIndex else scenarioIndex - 1
                                            onScenarioIndexChanged(prev)
                                        },
                                        modifier = Modifier.heightIn(min = windowInfo.minTouchTarget)
                                    ) {
                                        Icon(Icons.AutoMirrored.Rounded.NavigateBefore, contentDescription = "Previous")
                                        Text("Previous")
                                    }
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playNext()
                                            val next = if (scenarioIndex == scenarios.lastIndex) 0 else scenarioIndex + 1
                                            onScenarioIndexChanged(next)
                                        },
                                        modifier = Modifier.heightIn(min = windowInfo.minTouchTarget)
                                    ) {
                                        Text("Next")
                                        Icon(Icons.AutoMirrored.Rounded.NavigateNext, contentDescription = "Next")
                                    }
                                }
                            }
                        }
                    }
                }
            }

            SafeTouchSubTab.SAFETY_QUIZ -> {
                val question = quizQuestions[quizIndex.coerceIn(0, quizQuestions.lastIndex)]
                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                    color = colors.surface,
                    border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.50f)),
                    shadowElevation = LittleGeniusElevation.card,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("safe_touch_quiz_card")
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(if (isSmallPhone) 14.dp else 18.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = "Is this Good Touch or Bad Touch?",
                                style = MaterialTheme.typography.titleMedium,
                                color = colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${quizIndex + 1} / ${quizQuestions.size}",
                                style = MaterialTheme.typography.labelLarge,
                                color = colors.textSecondary
                            )
                        }

                        Surface(
                            shape = RoundedCornerShape(18.dp),
                            color = colors.surfaceVariant.copy(alpha = 0.72f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier.padding(14.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = question.situation,
                                    style = MaterialTheme.typography.titleMedium.copy(
                                        fontSize = if (isSmallPhone) 17.sp else 19.sp
                                    ),
                                    color = colors.textPrimary,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = question.hindiSituation,
                                    style = MaterialTheme.typography.bodyLarge.copy(
                                        fontFamily = DevanagariFontFamily,
                                        lineHeight = 24.sp
                                    ),
                                    color = colors.textPrimary.copy(alpha = 0.90f)
                                )
                            }
                        }

                        FilledTonalButton(
                            onClick = {
                                audioEngine.playTap()
                                audioEngine.speakEnglish(question.situation)
                            },
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .platformFocusRing(colors.primary, RoundedCornerShape(50))
                        ) {
                            Icon(Icons.AutoMirrored.Rounded.VolumeUp, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Hear Situation")
                        }

                        val goodSelectedCorrect = quizSolved && question.safetyType == TouchSafetyType.GOOD_TOUCH
                        val badSelectedCorrect = quizSolved && question.safetyType == TouchSafetyType.BAD_TOUCH
                        val choiceCardMinHeight = windowInfo.minTouchTarget.coerceAtLeast(64.dp)

                        val goodChoiceCard: @Composable (Modifier) -> Unit = { cardModifier ->
                            Surface(
                                onClick = { if (!quizSolved) onQuizAnswer(TouchSafetyType.GOOD_TOUCH) },
                                shape = RoundedCornerShape(LittleGeniusRadii.button),
                                color = if (goodSelectedCorrect) colors.success else colors.successContainer,
                                border = BorderStroke(2.dp, colors.success),
                                modifier = cardModifier
                                    .heightIn(min = choiceCardMinHeight)
                                    .platformFocusRing(colors.success, RoundedCornerShape(LittleGeniusRadii.button))
                                    .testTag("safety_quiz_good_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (goodSelectedCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.Favorite,
                                            contentDescription = null,
                                            tint = if (goodSelectedCorrect) colors.contrastContentOn(colors.success) else colors.success
                                        )
                                        Text(
                                            text = "Good Touch",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (goodSelectedCorrect) colors.contrastContentOn(colors.success) else colors.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Text(
                                        text = "अच्छा स्पर्श",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = DevanagariFontFamily,
                                            lineHeight = 22.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (goodSelectedCorrect) colors.contrastContentOn(colors.success) else colors.textPrimary.copy(alpha = 0.90f),
                                        textAlign = TextAlign.Center
                                    )
                                }
                            }
                        }

                        val badChoiceCard: @Composable (Modifier) -> Unit = { cardModifier ->
                            Surface(
                                onClick = { if (!quizSolved) onQuizAnswer(TouchSafetyType.BAD_TOUCH) },
                                shape = RoundedCornerShape(LittleGeniusRadii.button),
                                color = if (badSelectedCorrect) colors.danger else colors.dangerContainer,
                                border = BorderStroke(2.dp, colors.danger),
                                modifier = cardModifier
                                    .heightIn(min = choiceCardMinHeight)
                                    .platformFocusRing(colors.danger, RoundedCornerShape(LittleGeniusRadii.button))
                                    .testTag("safety_quiz_bad_button")
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Icon(
                                            imageVector = if (badSelectedCorrect) Icons.Rounded.CheckCircle else Icons.Rounded.PanTool,
                                            contentDescription = null,
                                            tint = if (badSelectedCorrect) colors.contrastContentOn(colors.danger) else colors.danger
                                        )
                                        Text(
                                            text = "Bad Touch",
                                            style = MaterialTheme.typography.titleMedium,
                                            fontWeight = FontWeight.Bold,
                                            color = if (badSelectedCorrect) colors.contrastContentOn(colors.danger) else colors.textPrimary,
                                            textAlign = TextAlign.Center
                                        )
                                    }
                                    Text(
                                        text = "बुरा स्पर्श",
                                        style = MaterialTheme.typography.bodyMedium.copy(
                                            fontFamily = DevanagariFontFamily,
                                            lineHeight = 22.sp,
                                            fontWeight = FontWeight.SemiBold
                                        ),
                                        color = if (badSelectedCorrect) colors.contrastContentOn(colors.danger) else colors.textPrimary.copy(alpha = 0.90f),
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
                                goodChoiceCard(Modifier.fillMaxWidth())
                                badChoiceCard(Modifier.fillMaxWidth())
                            }
                        } else {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                goodChoiceCard(Modifier.weight(1f))
                                badChoiceCard(Modifier.weight(1f))
                            }
                        }

                        if (quizSolved || quizWrongAttempted) {
                            val fbContainer = if (quizSolved) colors.successContainer else colors.warningContainer
                            val fbBorder = if (quizSolved) colors.success else colors.warning
                            Surface(
                                shape = RoundedCornerShape(14.dp),
                                color = fbContainer,
                                border = BorderStroke(1.5.dp, fbBorder),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Text(
                                    text = if (quizSolved) {
                                        "${question.actionAdvice}\n${question.hindiActionAdvice}"
                                    } else {
                                        "Think gently: Does it feel happy & safe with parents, or uncomfortable/secret? Try the other choice!"
                                    },
                                    style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily),
                                    color = colors.textPrimary,
                                    modifier = Modifier.padding(12.dp)
                                )
                            }
                        }

                        OutlinedButton(
                            onClick = {
                                audioEngine.playTap()
                                onRestartQuiz()
                            },
                            colors = ButtonDefaults.outlinedButtonColors(),
                            modifier = Modifier.heightIn(min = 48.dp)
                        ) {
                            Icon(Icons.Rounded.Refresh, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("New Safety Quiz")
                        }
                    }
                }
            }
        }
    }
}
