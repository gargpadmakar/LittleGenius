package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.border
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.VolumeOff
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Replay
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawWithCache
import androidx.compose.ui.draw.scale
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.domain.model.MascotMood
import com.example.ui.theme.*

@Composable
fun Modifier.platformFocusRing(
    focusColor: Color = AppTheme.colors.highlight,
    shape: Shape = RoundedCornerShape(LittleGeniusRadii.card)
): Modifier {
    var isFocused by remember { mutableStateOf(false) }
    return this
        .onFocusChanged { isFocused = it.isFocused }
        .then(
            if (isFocused) {
                Modifier
                    .scale(1.025f)
                    .border(width = 3.dp, color = focusColor, shape = shape)
            } else {
                Modifier
            }
        )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ToddlerTopBar(
    title: String,
    starsCount: Int,
    voiceEnabled: Boolean,
    onBackClick: () -> Unit,
    onToggleVoice: () -> Unit,
    onStarsClick: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val buttonSize = windowInfo.minTouchTarget
    val hPadding = windowInfo.horizontalPadding
    val vPadding = when {
        windowInfo.isTv -> 14.dp
        windowInfo.isWearOs -> 8.dp
        windowInfo.isCompactHeight -> 6.dp
        else -> AppSpacing.sm
    }

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        if (windowInfo.isUltraCompact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = windowInfo.maxReadableWidth)
                    .padding(horizontal = hPadding, vertical = vPadding),
                verticalArrangement = Arrangement.spacedBy(6.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Surface(
                        onClick = onBackClick,
                        shape = CircleShape,
                        color = colors.surface,
                        shadowElevation = LittleGeniusElevation.subtle,
                        border = BorderStroke(1.5.dp, colors.outline),
                        modifier = Modifier
                            .size(buttonSize)
                            .testTag("top_back_button")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Back",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Surface(
                            onClick = { onStarsClick?.invoke() },
                            enabled = onStarsClick != null,
                            shape = RoundedCornerShape(50),
                            color = colors.highlightContainer,
                            border = BorderStroke(1.5.dp, colors.highlight.copy(alpha = 0.6f)),
                            shadowElevation = LittleGeniusElevation.subtle,
                            modifier = Modifier
                                .heightIn(min = buttonSize)
                                .testTag("top_stars_badge")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Star,
                                    contentDescription = "Stars earned",
                                    tint = colors.highlight,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = starsCount.toString(),
                                    style = MaterialTheme.typography.titleMedium,
                                    color = colors.textPrimary
                                )
                            }
                        }

                        Surface(
                            onClick = onToggleVoice,
                            shape = CircleShape,
                            color = if (voiceEnabled) colors.infoContainer else colors.surfaceElevated,
                            border = BorderStroke(
                                1.5.dp,
                                if (voiceEnabled) colors.info.copy(alpha = 0.55f) else colors.outline
                            ),
                            shadowElevation = LittleGeniusElevation.subtle,
                            modifier = Modifier
                                .size(buttonSize)
                                .testTag("top_audio_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (voiceEnabled) {
                                        Icons.AutoMirrored.Rounded.VolumeUp
                                    } else {
                                        Icons.AutoMirrored.Rounded.VolumeOff
                                    },
                                    contentDescription = if (voiceEnabled) "Mute voice" else "Unmute voice",
                                    tint = if (voiceEnabled) colors.textPrimary else colors.textSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(
                        fontFamily = fontFamilyFor(title, FredokaFontFamily),
                        fontSize = 16.sp,
                        lineHeight = if (title.containsDevanagari()) 23.sp else 20.sp,
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        } else {
            val isPhoneBar = !windowInfo.useTwoPane
            val barBtnSize = if (isPhoneBar) 48.dp else windowInfo.minTouchTarget
            val rightGap = if (isPhoneBar) 6.dp else 8.dp
            val topTitleSize = when {
                windowInfo.isSmallPhone -> 16.sp
                windowInfo.widthDp < 440.dp -> 18.sp
                windowInfo.isTv -> 25.sp
                windowInfo.isTabletWidth -> 23.sp
                else -> 20.sp
            }
            val titleIsDeva = title.containsDevanagari()
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = windowInfo.maxReadableWidth)
                    .padding(horizontal = hPadding, vertical = vPadding),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(if (isPhoneBar) 8.dp else 12.dp)
            ) {
                Surface(
                    onClick = onBackClick,
                    shape = CircleShape,
                    color = colors.surface,
                    shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                    border = BorderStroke(1.5.dp, colors.outline),
                    modifier = Modifier
                        .size(barBtnSize)
                        .platformFocusRing(colors.primary, CircleShape)
                        .testTag("top_back_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Back",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(if (isPhoneBar) 22.dp else 26.dp)
                        )
                    }
                }

                Text(
                    text = title,
                    style = MaterialTheme.typography.headlineMedium.copy(
                        fontFamily = fontFamilyFor(title, FredokaFontFamily),
                        fontSize = topTitleSize,
                        lineHeight = topTitleSize * (if (titleIsDeva) 1.38f else 1.24f),
                        fontWeight = FontWeight.Bold
                    ),
                    color = colors.textPrimary,
                    maxLines = 1,
                    softWrap = false,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = if (isPhoneBar) TextAlign.Start else TextAlign.Center,
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = if (isPhoneBar) 2.dp else 8.dp)
                )

                Row(
                    horizontalArrangement = Arrangement.spacedBy(rightGap),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        onClick = { onStarsClick?.invoke() },
                        enabled = onStarsClick != null,
                        shape = RoundedCornerShape(50),
                        color = colors.highlightContainer,
                        border = BorderStroke(1.5.dp, colors.highlight.copy(alpha = 0.6f)),
                        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                        modifier = Modifier
                            .heightIn(min = barBtnSize)
                            .platformFocusRing(colors.highlight, RoundedCornerShape(50))
                            .testTag("top_stars_badge")
                    ) {
                        Row(
                            modifier = Modifier.padding(
                                horizontal = if (isPhoneBar) 9.dp else 12.dp,
                                vertical = 6.dp
                            ),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Stars earned",
                                tint = colors.highlight,
                                modifier = Modifier.size(if (isPhoneBar) 17.dp else 20.dp)
                            )
                            Text(
                                text = starsCount.toString(),
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontSize = if (isPhoneBar) 14.sp else 16.sp
                                ),
                                color = colors.textPrimary,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }

                    Surface(
                        onClick = onToggleVoice,
                        shape = CircleShape,
                        color = if (voiceEnabled) colors.infoContainer else colors.surfaceElevated,
                        border = BorderStroke(
                            1.5.dp,
                            if (voiceEnabled) colors.info.copy(alpha = 0.55f) else colors.outline
                        ),
                        shadowElevation = if (colors.isDark) 0.dp else 1.dp,
                        modifier = Modifier
                            .size(barBtnSize)
                            .platformFocusRing(colors.info, CircleShape)
                            .testTag("top_audio_toggle")
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Icon(
                                imageVector = if (voiceEnabled) {
                                    Icons.AutoMirrored.Rounded.VolumeUp
                                } else {
                                    Icons.AutoMirrored.Rounded.VolumeOff
                                },
                                contentDescription = if (voiceEnabled) "Mute voice" else "Unmute voice",
                                tint = if (voiceEnabled) colors.textPrimary else colors.textSecondary,
                                modifier = Modifier.size(if (isPhoneBar) 20.dp else 22.dp)
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun MascotSpeechBanner(
    message: String,
    mood: MascotMood,
    onMascotTap: () -> Unit,
    modifier: Modifier = Modifier,
    compact: Boolean = false,
    isSpeaking: Boolean = false
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val mascotSize = when {
        windowInfo.isWearOs -> 44.dp
        windowInfo.isCompactHeight || windowInfo.isSmallPhone -> 52.dp
        compact && windowInfo.isTabletWidth -> 72.dp
        compact -> 60.dp
        windowInfo.isTabletWidth -> 84.dp
        else -> 74.dp
    }

    val containerColor = when (mood) {
        MascotMood.CELEBRATING, MascotMood.HAPPY_JUMP -> colors.highlightContainer.copy(alpha = 0.72f)
        MascotMood.ENCOURAGING -> colors.secondaryContainer.copy(alpha = 0.78f)
        MascotMood.WELCOME, MascotMood.WAVING -> colors.infoContainer.copy(alpha = 0.7f)
        MascotMood.THINKING -> colors.lavenderContainer.copy(alpha = 0.7f)
        MascotMood.SLEEPING -> colors.lavenderContainer.copy(alpha = 0.5f)
        MascotMood.IDLE -> colors.surface
    }
    val borderColor = when (mood) {
        MascotMood.CELEBRATING, MascotMood.HAPPY_JUMP -> colors.highlight
        MascotMood.ENCOURAGING -> colors.secondary
        MascotMood.WELCOME, MascotMood.WAVING, MascotMood.IDLE -> colors.info
        MascotMood.THINKING, MascotMood.SLEEPING -> colors.lavender
    }

    Surface(
        onClick = onMascotTap,
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = containerColor,
        border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.48f)),
        shadowElevation = LittleGeniusElevation.card,
        modifier = modifier
            .fillMaxWidth()
            .testTag("mascot_banner")
    ) {
        if (windowInfo.isUltraCompact) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(10.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    BabyElephantMascot(
                        mood = mood,
                        modifier = Modifier.size(mascotSize)
                    )
                    Text(
                        text = "Bobo Elephant",
                        style = MaterialTheme.typography.labelLarge,
                        color = borderColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                }
                AnimatedContent(targetState = message, label = "mascot_msg") { text ->
                    val hasDeva = text.containsDevanagari()
                    Text(
                        text = text,
                        style = MaterialTheme.typography.bodyMedium.copy(
                            fontFamily = if (hasDeva) DevanagariFontFamily else NunitoFontFamily,
                            lineHeight = if (hasDeva) 21.sp else 18.sp
                        ),
                        color = colors.textPrimary,
                        textAlign = TextAlign.Center
                    )
                }
            }
        } else {
            Row(
                modifier = Modifier.padding(
                    horizontal = if (windowInfo.isSmallPhone) 10.dp else 14.dp,
                    vertical = if (compact || windowInfo.isCompactHeight) 8.dp else 12.dp
                ),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                BabyElephantMascot(
                    mood = mood,
                    modifier = Modifier.size(mascotSize)
                )

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Bobo Elephant",
                        style = MaterialTheme.typography.labelLarge,
                        color = borderColor,
                        fontWeight = FontWeight.ExtraBold
                    )
                    AnimatedContent(targetState = message, label = "mascot_msg") { text ->
                        val hasDeva = text.containsDevanagari()
                        val baseStyle = if (compact || windowInfo.isSmallPhone) {
                            MaterialTheme.typography.bodyLarge.copy(
                                fontSize = if (windowInfo.isSmallPhone) 14.sp else 16.sp
                            )
                        } else {
                            MaterialTheme.typography.titleMedium
                        }
                        Text(
                            text = text,
                            style = baseStyle.copy(
                                fontFamily = if (hasDeva) DevanagariFontFamily else baseStyle.fontFamily,
                                lineHeight = baseStyle.fontSize * (if (hasDeva) 1.44f else 1.32f)
                            ),
                            color = colors.textPrimary
                        )
                    }
                }

                if (isSpeaking) {
                    SoundWaveIndicator(
                        isPlaying = true,
                        color = borderColor
                    )
                } else {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = "Hear Bobo",
                        tint = borderColor,
                        modifier = Modifier.size(24.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun BouncyPillButton(
    text: String,
    icon: ImageVector?,
    containerColor: Color,
    contentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "",
    contentPadding: PaddingValues? = null,
    maxLines: Int = 2,
    softWrap: Boolean = maxLines > 1
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val interactionSource = remember { MutableInteractionSource() }
    val pressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (pressed) 0.95f else 1f,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
        label = "pill_scale"
    )
    val resolvedPadding = contentPadding ?: PaddingValues(
        horizontal = when {
            windowInfo.isUltraCompact -> 10.dp
            windowInfo.isSmallPhone -> 12.dp
            else -> 18.dp
        },
        vertical = 10.dp
    )

    Button(
        onClick = onClick,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(LittleGeniusRadii.button),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        elevation = ButtonDefaults.buttonElevation(defaultElevation = 3.dp, pressedElevation = 1.dp),
        contentPadding = resolvedPadding,
        modifier = modifier
            .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(50.dp))
            .scale(scale)
            .platformFocusRing(containerColor, RoundedCornerShape(LittleGeniusRadii.button))
            .then(if (testTag.isNotEmpty()) Modifier.testTag(testTag) else Modifier)
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(if (windowInfo.isUltraCompact) 18.dp else 20.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.titleMedium,
            fontSize = when {
                windowInfo.isUltraCompact -> 14.sp
                windowInfo.isSmallPhone -> 15.sp
                windowInfo.isTv -> 19.sp
                else -> 17.sp
            },
            maxLines = maxLines,
            softWrap = softWrap,
            overflow = TextOverflow.Ellipsis,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
fun FlashcardControlsBar(
    onPrevious: () -> Unit,
    onRepeat: () -> Unit,
    onNext: () -> Unit,
    accentColor: Color,
    isSpeaking: Boolean = false,
    modifier: Modifier = Modifier
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val minHeight = when {
        windowInfo.isTv || windowInfo.isCar -> windowInfo.minTouchTarget
        windowInfo.isCompactHeight || windowInfo.isSmallPhone -> 54.dp
        else -> 60.dp
    }
    val labelSize = when {
        windowInfo.isUltraCompact -> 12.sp
        windowInfo.isSmallPhone -> 15.sp
        windowInfo.isTv -> 18.sp
        else -> 17.sp
    }
    val repeatContentColor = colors.contrastContentOn(accentColor)

    Box(
        modifier = modifier.fillMaxWidth(),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = windowInfo.maxReadableWidth)
                .padding(
                    horizontal = windowInfo.horizontalPadding,
                    vertical = if (windowInfo.isCompactHeight) 6.dp else 10.dp
                ),
            horizontalArrangement = Arrangement.spacedBy(if (windowInfo.isSmallPhone) 8.dp else 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Surface(
                onClick = onPrevious,
                shape = RoundedCornerShape(LittleGeniusRadii.button),
                color = colors.surface,
                border = BorderStroke(1.5.dp, colors.outline),
                shadowElevation = LittleGeniusElevation.subtle,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = minHeight)
                    .platformFocusRing(colors.primary, RoundedCornerShape(LittleGeniusRadii.button))
                    .testTag("flashcard_previous_button")
            ) {
                if (windowInfo.isUltraCompact) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Prev",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = labelSize),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = "Previous",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(if (windowInfo.isSmallPhone) 20.dp else 24.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Prev",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = labelSize),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Surface(
                onClick = onRepeat,
                shape = RoundedCornerShape(LittleGeniusRadii.button),
                color = accentColor,
                shadowElevation = LittleGeniusElevation.card,
                modifier = Modifier
                    .weight(1.3f)
                    .heightIn(min = minHeight + 2.dp)
                    .platformFocusRing(colors.highlight, RoundedCornerShape(LittleGeniusRadii.button))
                    .testTag("flashcard_repeat_button")
            ) {
                if (windowInfo.isUltraCompact) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        if (isSpeaking) {
                            SoundWaveIndicator(isPlaying = true, color = repeatContentColor)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Repeat audio",
                                tint = repeatContentColor,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Text(
                            text = "Repeat",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = labelSize),
                            color = repeatContentColor,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        if (isSpeaking) {
                            SoundWaveIndicator(isPlaying = true, color = repeatContentColor)
                        } else {
                            Icon(
                                imageVector = Icons.Rounded.Replay,
                                contentDescription = "Repeat audio",
                                tint = repeatContentColor,
                                modifier = Modifier.size(if (windowInfo.isSmallPhone) 20.dp else 24.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Repeat",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = labelSize),
                            color = repeatContentColor,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }

            Surface(
                onClick = onNext,
                shape = RoundedCornerShape(LittleGeniusRadii.button),
                color = colors.surface,
                border = BorderStroke(1.5.dp, colors.outline),
                shadowElevation = LittleGeniusElevation.subtle,
                modifier = Modifier
                    .weight(1f)
                    .heightIn(min = minHeight)
                    .platformFocusRing(colors.primary, RoundedCornerShape(LittleGeniusRadii.button))
                    .testTag("flashcard_next_button")
            ) {
                if (windowInfo.isUltraCompact) {
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Next",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Next",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = labelSize),
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                    }
                } else {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)
                    ) {
                        Text(
                            text = "Next",
                            style = MaterialTheme.typography.titleMedium.copy(fontSize = labelSize),
                            color = colors.textPrimary,
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                            contentDescription = "Next",
                            tint = colors.textPrimary,
                            modifier = Modifier.size(if (windowInfo.isSmallPhone) 20.dp else 24.dp)
                        )
                    }
                }
            }
        }
    }
}

/**
 * Adds a vibrant storybook-style gradient, subtle ambient bubbles, and a tactile 3D bottom lip
 * to learning grid cards (inspired by BYJU'S Early Learn tiles).
 * Uses drawWithCache so brushes and geometry are allocated only when size/colors change.
 */
@Composable
fun Modifier.playfulGridCardBackdrop(
    containerColor: Color,
    accentColor: Color
): Modifier {
    val isDark = AppTheme.colors.isDark
    val elevatedSurface = AppTheme.colors.surfaceElevated
    val topColor = if (isDark) {
        lerp(containerColor, elevatedSurface, 0.28f)
    } else {
        lerp(containerColor, Color.White, 0.36f)
    }
    val bottomColor = lerp(containerColor, accentColor, if (isDark) 0.18f else 0.14f)
    val bubbleTint = if (isDark) Color.White.copy(alpha = 0.045f) else Color.White.copy(alpha = 0.34f)
    val accentBubble = accentColor.copy(alpha = if (isDark) 0.14f else 0.11f)
    val lipTint = accentColor.copy(alpha = if (isDark) 0.38f else 0.26f)

    return this.drawWithCache {
        val gradient = Brush.verticalGradient(
            colors = listOf(topColor, containerColor, bottomColor)
        )
        val topBubbleRadius = size.minDimension * 0.34f
        val topBubbleCenter = Offset(size.width * 0.88f, size.height * 0.14f)
        val bottomBubbleRadius = size.minDimension * 0.24f
        val bottomBubbleCenter = Offset(size.width * 0.12f, size.height * 0.78f)
        val lipHeight = 4.dp.toPx()
        val lipTopLeft = Offset(0f, size.height - lipHeight)
        val lipSize = Size(size.width, lipHeight)

        onDrawBehind {
            drawRect(brush = gradient)
            drawCircle(
                color = accentBubble,
                radius = topBubbleRadius,
                center = topBubbleCenter
            )
            drawCircle(
                color = bubbleTint,
                radius = bottomBubbleRadius,
                center = bottomBubbleCenter
            )
            drawRect(
                color = lipTint,
                topLeft = lipTopLeft,
                size = lipSize
            )
        }
    }
}

/**
 * Glossy 3D squircle medallion pedestal that frames grid illustrations with an outer aura,
 * crisp highlight sheen, and playful sparkle glint.
 * Rendered with drawWithCache and flat border layering (no nested shadowElevation RenderNodes)
 * so dense scrolling grids stay silky smooth.
 */
@Composable
fun PlayfulGridIconBadge(
    illustrationKey: String,
    accentColor: Color,
    badgeSize: Dp,
    modifier: Modifier = Modifier,
    swatchColor: Color? = null,
    animateSubject: Boolean = false,
    showSparkle: Boolean = true
) {
    val colors = AppTheme.colors
    val isDark = colors.isDark
    val outerGlow = accentColor.copy(alpha = if (isDark) 0.22f else 0.16f)
    val cornerRadius = (badgeSize * 0.28f).coerceIn(14.dp, 26.dp)
    val medallionTop = if (isDark) {
        lerp(colors.surfaceElevated, accentColor, 0.14f)
    } else {
        lerp(colors.surface, Color.White, 0.78f)
    }
    val medallionBottom = if (isDark) {
        lerp(colors.surface, accentColor, 0.24f)
    } else {
        lerp(colors.surface, accentColor, 0.14f)
    }
    val rimColor = if (isDark) {
        accentColor.copy(alpha = 0.45f)
    } else {
        Color.White.copy(alpha = 0.92f)
    }
    val sheenColor = Color.White.copy(alpha = if (isDark) 0.10f else 0.56f)
    val cushionColor = accentColor.copy(alpha = if (isDark) 0.22f else 0.14f)
    val sparkleColor = accentColor.copy(alpha = 0.68f)

    Box(
        modifier = modifier
            .size(badgeSize)
            .drawWithCache {
                val radiusPx = cornerRadius.toPx()
                val glowPadX = 3.dp.toPx()
                val glowTopPad = 1.dp.toPx()
                val glowBottomPad = 5.dp.toPx()
                val rimStrokePx = 1.8.dp.toPx()
                val glowCorner = CornerRadius(radiusPx + 4.dp.toPx())
                val innerCorner = CornerRadius(radiusPx)
                val gradient = Brush.verticalGradient(colors = listOf(medallionTop, medallionBottom))
                val sheenTopLeft = Offset(size.width * 0.12f, size.height * 0.05f)
                val sheenSize = Size(size.width * 0.76f, size.height * 0.34f)
                val cushionTopLeft = Offset(size.width * 0.20f, size.height * 0.76f)
                val cushionSize = Size(size.width * 0.60f, size.height * 0.14f)
                val sparklePath = if (showSparkle) {
                    val sx = size.width * 0.84f
                    val sy = size.height * 0.18f
                    val sr = size.minDimension * 0.068f
                    Path().apply {
                        moveTo(sx, sy - sr)
                        quadraticTo(sx, sy, sx + sr, sy)
                        quadraticTo(sx, sy, sx, sy + sr)
                        quadraticTo(sx, sy, sx - sr, sy)
                        quadraticTo(sx, sy, sx, sy - sr)
                        close()
                    }
                } else {
                    null
                }
                val rimStroke = Stroke(width = rimStrokePx)

                onDrawBehind {
                    drawRoundRect(
                        color = outerGlow,
                        topLeft = Offset(-glowPadX, -glowTopPad),
                        size = Size(size.width + glowPadX * 2f, size.height + glowTopPad + glowBottomPad),
                        cornerRadius = glowCorner
                    )
                    drawRoundRect(
                        brush = gradient,
                        cornerRadius = innerCorner
                    )
                    drawOval(
                        color = sheenColor,
                        topLeft = sheenTopLeft,
                        size = sheenSize
                    )
                    drawOval(
                        color = cushionColor,
                        topLeft = cushionTopLeft,
                        size = cushionSize
                    )
                    if (sparklePath != null) {
                        drawPath(path = sparklePath, color = sparkleColor)
                    }
                    drawRoundRect(
                        color = rimColor,
                        cornerRadius = innerCorner,
                        style = rimStroke
                    )
                }
            },
        contentAlignment = Alignment.Center
    ) {
        CartoonIllustration(
            illustrationKey = illustrationKey,
            accentColor = accentColor,
            swatchColor = swatchColor,
            animateSubject = animateSubject,
            modifier = Modifier.fillMaxSize(0.84f)
        )
    }
}

