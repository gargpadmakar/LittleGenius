package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.Refresh
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.AppThemeOption
import com.example.domain.model.AppearanceMode
import com.example.domain.model.MascotMood
import com.example.domain.model.ThemePreference
import com.example.ui.components.BabyElephantMascot
import com.example.ui.components.platformFocusRing
import com.example.ui.theme.*

@Composable
fun ThemeSettingsScreen(
    themePreference: ThemePreference,
    onSelectTheme: (AppThemeOption) -> Unit,
    onSelectAppearanceMode: (AppearanceMode) -> Unit,
    onResetToDefault: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val maxWidth = windowInfo.maxReadableWidth
    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp
    val systemDark = isSystemInDarkTheme()
    val previewIsDark = when (themePreference.appearanceMode) {
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
        AppearanceMode.SYSTEM -> systemDark
    }
    var previewMood by remember { mutableStateOf(MascotMood.WELCOME) }

    @Composable
    fun ThemeTopHeader(horizontalPad: androidx.compose.ui.unit.Dp) {
        Box(
            modifier = Modifier.fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = maxWidth)
                    .padding(horizontal = horizontalPad, vertical = if (windowInfo.isCompactHeight) 8.dp else 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    onClick = onBack,
                    shape = CircleShape,
                    color = colors.surface,
                    border = BorderStroke(1.5.dp, colors.outline),
                    modifier = Modifier
                        .size(windowInfo.minTouchTarget)
                        .platformFocusRing(colors.primary, CircleShape)
                        .testTag("theme_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back to Parent Dashboard",
                            tint = colors.textPrimary
                        )
                    }
                }
                Spacer(modifier = Modifier.width(12.dp))
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (windowInfo.isWearOs) "Themes" else "Theme & Appearance",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontSize = if (windowInfo.isUltraCompact) 18.sp else if (windowInfo.isSmallPhone) 20.sp else 24.sp
                        ),
                        color = colors.textPrimary
                    )
                    if (!windowInfo.isWearOs) {
                        Text(
                            text = "Live theme, colors & dark mode settings",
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
            ThemeTopHeader(horizontalPad = windowInfo.horizontalPadding)
        }

        Box(
            modifier = Modifier.fillMaxSize(),
            contentAlignment = Alignment.TopCenter
        ) {
            LazyColumn(
                contentPadding = PaddingValues(
                    horizontal = windowInfo.horizontalPadding,
                    vertical = if (windowInfo.isCompactHeight) 8.dp else 10.dp
                ),
                verticalArrangement = Arrangement.spacedBy(16.dp),
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = maxWidth)
            ) {
                if (scrollChrome) {
                    item {
                        ThemeTopHeader(horizontalPad = 0.dp)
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
                                modifier = Modifier.weight(0.95f),
                                verticalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                LiveThemePreviewSection(
                                    themePreference = themePreference,
                                    previewMood = previewMood,
                                    onTapPreview = {
                                        previewMood = if (previewMood == MascotMood.CELEBRATING) {
                                            MascotMood.HAPPY_JUMP
                                        } else {
                                            MascotMood.CELEBRATING
                                        }
                                    },
                                    isSmallPhone = false
                                )

                                AppearanceModeSection(
                                    selectedMode = themePreference.appearanceMode,
                                    onSelectMode = onSelectAppearanceMode,
                                    isSmallPhone = false
                                )

                                ResetThemeDefaultButton(
                                    isDefault = themePreference.themeOption == AppThemeOption.LITTLE_SUNSHINE &&
                                        themePreference.appearanceMode == AppearanceMode.SYSTEM,
                                    onClick = onResetToDefault
                                )
                            }

                            Column(
                                modifier = Modifier.weight(1.1f),
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                ThemeGridSection(
                                    selectedTheme = themePreference.themeOption,
                                    previewIsDark = previewIsDark,
                                    columns = 2,
                                    onSelectTheme = onSelectTheme
                                )
                            }
                        }
                    }
                } else {
                    item {
                        LiveThemePreviewSection(
                            themePreference = themePreference,
                            previewMood = previewMood,
                            onTapPreview = {
                                previewMood = if (previewMood == MascotMood.CELEBRATING) {
                                    MascotMood.HAPPY_JUMP
                                } else {
                                    MascotMood.CELEBRATING
                                }
                            },
                            isSmallPhone = windowInfo.isSmallPhone
                        )
                    }

                    item {
                        AppearanceModeSection(
                            selectedMode = themePreference.appearanceMode,
                            onSelectMode = onSelectAppearanceMode,
                            isSmallPhone = windowInfo.isSmallPhone
                        )
                    }

                    item {
                        ThemeGridSection(
                            selectedTheme = themePreference.themeOption,
                            previewIsDark = previewIsDark,
                            columns = if (windowInfo.isSmallPhone || windowInfo.isWearOs) 1 else 2,
                            onSelectTheme = onSelectTheme
                        )
                    }

                    item {
                        ResetThemeDefaultButton(
                            isDefault = themePreference.themeOption == AppThemeOption.LITTLE_SUNSHINE &&
                                themePreference.appearanceMode == AppearanceMode.SYSTEM,
                            onClick = onResetToDefault
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LiveThemePreviewSection(
    themePreference: ThemePreference,
    previewMood: MascotMood,
    onTapPreview: () -> Unit,
    isSmallPhone: Boolean
) {
    val colors = AppTheme.colors
    val windowInfo = rememberWindowAdaptiveInfo()
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Palette,
                contentDescription = null,
                tint = colors.primary,
                modifier = Modifier.size(22.dp)
            )
            Text(
                text = "Live Preview",
                style = MaterialTheme.typography.titleLarge,
                color = colors.textPrimary
            )
        }

        Surface(
            onClick = onTapPreview,
            shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
            color = colors.surface,
            border = BorderStroke(2.dp, colors.primary.copy(alpha = 0.45f)),
            shadowElevation = LittleGeniusElevation.card,
            modifier = Modifier
                .fillMaxWidth()
                .platformFocusRing(colors.primary, RoundedCornerShape(LittleGeniusRadii.heroCard))
                .testTag("theme_live_preview_card")
        ) {
            Column(
                modifier = Modifier
                    .background(colors.background.copy(alpha = 0.65f))
                    .padding(if (isSmallPhone) 14.dp else 18.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        shape = RoundedCornerShape(50),
                        color = colors.highlightContainer,
                        border = BorderStroke(1.dp, colors.highlight.copy(alpha = 0.55f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = null,
                                tint = colors.highlight,
                                modifier = Modifier.size(16.dp)
                            )
                            Text(
                                text = "${themePreference.themeOption.title} • ${themePreference.appearanceMode.label}",
                                style = MaterialTheme.typography.labelLarge.copy(fontSize = 13.sp),
                                color = colors.textPrimary
                            )
                        }
                    }
                }

                if (windowInfo.isWearOs) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        BabyElephantMascot(
                            mood = previewMood,
                            modifier = Modifier.size(64.dp)
                        )
                        Text(
                            text = "Welcome, Little Star!",
                            style = MaterialTheme.typography.titleMedium,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = "A – Apple • अ – अनार",
                            style = MaterialTheme.typography.bodyMedium.copy(fontFamily = DevanagariFontFamily),
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        BabyElephantMascot(
                            mood = previewMood,
                            modifier = Modifier.size(if (isSmallPhone) 68.dp else 82.dp)
                        )

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Text(
                                text = "Welcome, Little Star!",
                                style = MaterialTheme.typography.titleLarge.copy(
                                    fontSize = if (isSmallPhone) 18.sp else 20.sp
                                ),
                                color = colors.textPrimary
                            )
                            Text(
                                text = "A – Apple • अ – अनार",
                                style = MaterialTheme.typography.bodyLarge.copy(
                                    fontFamily = DevanagariFontFamily
                                ),
                                color = colors.textSecondary
                            )
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.primary
                                ) {
                                    Text(
                                        text = "Play",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onPrimary,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                    )
                                }
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = colors.secondaryContainer
                                ) {
                                    Text(
                                        text = "Listen",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = colors.onSecondaryContainer,
                                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 5.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AppearanceModeSection(
    selectedMode: AppearanceMode,
    onSelectMode: (AppearanceMode) -> Unit,
    isSmallPhone: Boolean
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Text(
            text = "Appearance Mode",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary
        )

        if (windowInfo.isUltraCompact) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AppearanceMode.entries.forEach { mode ->
                    val isSelected = selectedMode == mode
                    val icon: ImageVector = when (mode) {
                        AppearanceMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        AppearanceMode.LIGHT -> Icons.Rounded.LightMode
                        AppearanceMode.DARK -> Icons.Rounded.DarkMode
                    }
                    Surface(
                        onClick = { onSelectMode(mode) },
                        shape = RoundedCornerShape(LittleGeniusRadii.card),
                        color = if (isSelected) colors.primaryContainer else colors.surface,
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.5.dp,
                            color = if (isSelected) colors.primary else colors.outline
                        ),
                        shadowElevation = if (isSelected) LittleGeniusElevation.card else LittleGeniusElevation.subtle,
                        modifier = Modifier
                            .fillMaxWidth()
                            .heightIn(min = 52.dp)
                            .platformFocusRing(colors.primary)
                            .testTag("appearance_mode_${mode.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Icon(
                                imageVector = icon,
                                contentDescription = mode.label,
                                tint = if (isSelected) colors.primary else colors.textSecondary,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleMedium,
                                color = if (isSelected) colors.onPrimaryContainer else colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                modifier = Modifier.weight(1f)
                            )
                            if (isSelected) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = "Selected",
                                    tint = colors.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(if (isSmallPhone) 8.dp else 10.dp)
            ) {
                AppearanceMode.entries.forEach { mode ->
                    val isSelected = selectedMode == mode
                    val icon: ImageVector = when (mode) {
                        AppearanceMode.SYSTEM -> Icons.Rounded.BrightnessAuto
                        AppearanceMode.LIGHT -> Icons.Rounded.LightMode
                        AppearanceMode.DARK -> Icons.Rounded.DarkMode
                    }
                    Surface(
                        onClick = { onSelectMode(mode) },
                        shape = RoundedCornerShape(LittleGeniusRadii.card),
                        color = if (isSelected) colors.primaryContainer else colors.surface,
                        border = BorderStroke(
                            width = if (isSelected) 2.5.dp else 1.5.dp,
                            color = if (isSelected) colors.primary else colors.outline
                        ),
                        shadowElevation = if (isSelected) LittleGeniusElevation.card else LittleGeniusElevation.subtle,
                        modifier = Modifier
                            .weight(1f)
                            .heightIn(min = 84.dp)
                            .platformFocusRing(colors.primary)
                            .testTag("appearance_mode_${mode.id}")
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = mode.label,
                                    tint = if (isSelected) colors.primary else colors.textSecondary,
                                    modifier = Modifier.size(22.dp)
                                )
                                if (isSelected) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircle,
                                        contentDescription = "Selected",
                                        tint = colors.primary,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                            Text(
                                text = mode.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = if (isSmallPhone) 14.sp else 16.sp
                                ),
                                color = if (isSelected) colors.onPrimaryContainer else colors.textPrimary,
                                fontWeight = FontWeight.Bold,
                                textAlign = TextAlign.Center
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeGridSection(
    selectedTheme: AppThemeOption,
    previewIsDark: Boolean,
    columns: Int,
    onSelectTheme: (AppThemeOption) -> Unit
) {
    val colors = AppTheme.colors
    val regularThemes = AppThemeOption.entries.filter { it != AppThemeOption.EYE_COMFORT }
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Text(
            text = "Color Themes",
            style = MaterialTheme.typography.titleLarge,
            color = colors.textPrimary
        )

        ThemeOptionCard(
            option = AppThemeOption.EYE_COMFORT,
            isSelected = AppThemeOption.EYE_COMFORT == selectedTheme,
            previewColors = appColorsFor(AppThemeOption.EYE_COMFORT, previewIsDark),
            isFeaturedBabySafe = true,
            onClick = { onSelectTheme(AppThemeOption.EYE_COMFORT) },
            modifier = Modifier.fillMaxWidth()
        )

        val rows = regularThemes.chunked(columns)
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            rows.forEach { rowItems ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(IntrinsicSize.Max),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { option ->
                        ThemeOptionCard(
                            option = option,
                            isSelected = option == selectedTheme,
                            previewColors = appColorsFor(option, previewIsDark),
                            onClick = { onSelectTheme(option) },
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxHeight()
                        )
                    }
                    repeat(columns - rowItems.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun ThemeOptionCard(
    option: AppThemeOption,
    isSelected: Boolean,
    previewColors: AppColors,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    isFeaturedBabySafe: Boolean = false
) {
    val activeColors = AppTheme.colors
    Surface(
        onClick = onClick,
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = if (isSelected) activeColors.surfaceElevated else activeColors.surface,
        border = BorderStroke(
            width = if (isSelected) 2.5.dp else 1.5.dp,
            color = if (isSelected) activeColors.primary else activeColors.outline
        ),
        shadowElevation = if (isSelected) LittleGeniusElevation.floating else LittleGeniusElevation.subtle,
        modifier = modifier
            .platformFocusRing(activeColors.primary)
            .testTag("theme_card_${option.id}")
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (isFeaturedBabySafe) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = activeColors.tertiaryContainer
                ) {
                    Text(
                        text = "Recommended for Babies • Low Blue Light",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = activeColors.onTertiaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            // Mini UI Scene Preview using the option's actual colors
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = previewColors.background,
                border = BorderStroke(1.dp, previewColors.outline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(10.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .width(44.dp)
                                .height(10.dp)
                                .clip(RoundedCornerShape(50))
                                .background(previewColors.highlightContainer)
                        )
                        Box(
                            modifier = Modifier
                                .size(14.dp)
                                .clip(CircleShape)
                                .background(previewColors.primary)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(previewColors.primaryContainer)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(previewColors.secondaryContainer)
                        )
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(26.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(previewColors.tertiaryContainer)
                        )
                    }
                }
            }

            // Palette Swatch Dots
            Row(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                previewColors.previewSwatches.forEach { swatch ->
                    Surface(
                        shape = CircleShape,
                        color = swatch,
                        border = BorderStroke(1.dp, activeColors.outline),
                        modifier = Modifier.size(18.dp)
                    ) {}
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = option.title,
                        style = MaterialTheme.typography.titleMedium,
                        color = activeColors.textPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = option.subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = activeColors.textSecondary
                    )
                }
                if (isSelected) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Rounded.CheckCircle,
                        contentDescription = "${option.title} selected",
                        tint = activeColors.primary,
                        modifier = Modifier.size(26.dp)
                    )
                }
            }

            if (isSelected) {
                Surface(
                    shape = RoundedCornerShape(50),
                    color = activeColors.primaryContainer
                ) {
                    Text(
                        text = "Selected Theme",
                        style = MaterialTheme.typography.labelLarge.copy(fontSize = 12.sp),
                        color = activeColors.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun ResetThemeDefaultButton(
    isDefault: Boolean,
    onClick: () -> Unit
) {
    val colors = AppTheme.colors
    OutlinedButton(
        onClick = onClick,
        enabled = !isDefault,
        border = BorderStroke(
            1.5.dp,
            if (isDefault) colors.outline else colors.primary
        ),
        shape = RoundedCornerShape(LittleGeniusRadii.button),
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 52.dp)
            .testTag("theme_reset_default_button")
    ) {
        Icon(
            imageVector = Icons.Rounded.Refresh,
            contentDescription = null,
            tint = if (isDefault) colors.textSecondary else colors.primary,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(8.dp))
        Text(
            text = if (isDefault) "Using Default Theme (Little Sunshine)" else "Reset to Default Theme",
            style = MaterialTheme.typography.titleMedium,
            color = if (isDefault) colors.textSecondary else colors.primary,
            textAlign = TextAlign.Center
        )
    }
}
