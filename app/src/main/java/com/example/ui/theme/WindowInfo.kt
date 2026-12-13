package com.example.ui.theme

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowWidthTier {
    SMALL_PHONE,    // 320dp - 359dp
    STANDARD_PHONE, // 360dp - 599dp
    COMPACT_TABLET, // 600dp - 839dp (includes large phones 600-719dp & small tablets)
    LARGE_TABLET    // >= 840dp
}

@Immutable
data class WindowAdaptiveInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val widthTier: WindowWidthTier,
    val isLandscape: Boolean,
    val isCompactHeight: Boolean
) {
    val isSmallPhone: Boolean get() = widthTier == WindowWidthTier.SMALL_PHONE
    val isTabletWidth: Boolean get() = widthTier == WindowWidthTier.COMPACT_TABLET || widthTier == WindowWidthTier.LARGE_TABLET
    val useTwoPane: Boolean get() = (widthDp >= 600.dp) || (isLandscape && widthDp >= 540.dp)

    val homeGridColumns: Int
        get() = when {
            widthDp < 350.dp -> 1
            widthDp < 600.dp -> 2
            widthDp < 840.dp -> 3
            else -> 3
        }

    val gamesGridColumns: Int
        get() = when {
            widthDp < 350.dp -> 1
            widthDp < 600.dp -> 2
            else -> 3
        }

    val horizontalPadding: Dp
        get() = when (widthTier) {
            WindowWidthTier.SMALL_PHONE -> 12.dp
            WindowWidthTier.STANDARD_PHONE -> 16.dp
            WindowWidthTier.COMPACT_TABLET -> 22.dp
            WindowWidthTier.LARGE_TABLET -> 28.dp
        }

    val maxReadableWidth: Dp
        get() = when {
            useTwoPane -> 940.dp
            else -> 640.dp
        }

    val mascotHeaderSize: Dp
        get() = when {
            isCompactHeight -> 74.dp
            widthTier == WindowWidthTier.SMALL_PHONE -> 84.dp
            widthTier == WindowWidthTier.STANDARD_PHONE -> 112.dp
            widthTier == WindowWidthTier.COMPACT_TABLET -> 132.dp
            else -> 144.dp
        }

    val flashcardIllustrationSize: Dp
        get() = when {
            isCompactHeight -> 136.dp
            widthTier == WindowWidthTier.SMALL_PHONE -> 138.dp
            widthTier == WindowWidthTier.STANDARD_PHONE -> 174.dp
            widthTier == WindowWidthTier.COMPACT_TABLET -> 210.dp
            else -> 236.dp
        }
}

val LocalWindowAdaptiveInfo = staticCompositionLocalOf {
    WindowAdaptiveInfo(
        widthDp = 412.dp,
        heightDp = 915.dp,
        widthTier = WindowWidthTier.STANDARD_PHONE,
        isLandscape = false,
        isCompactHeight = false
    )
}

@Composable
fun rememberWindowAdaptiveInfo(): WindowAdaptiveInfo = LocalWindowAdaptiveInfo.current

fun computeWindowAdaptiveInfo(widthDp: Dp, heightDp: Dp): WindowAdaptiveInfo {
    val tier = when {
        widthDp < 360.dp -> WindowWidthTier.SMALL_PHONE
        widthDp < 600.dp -> WindowWidthTier.STANDARD_PHONE
        widthDp < 840.dp -> WindowWidthTier.COMPACT_TABLET
        else -> WindowWidthTier.LARGE_TABLET
    }
    return WindowAdaptiveInfo(
        widthDp = widthDp,
        heightDp = heightDp,
        widthTier = tier,
        isLandscape = widthDp > heightDp,
        isCompactHeight = heightDp < 500.dp
    )
}

@Composable
fun ProvideAdaptiveWindowInfo(content: @Composable () -> Unit) {
    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val info = computeWindowAdaptiveInfo(widthDp = maxWidth, heightDp = maxHeight)
        CompositionLocalProvider(
            LocalWindowAdaptiveInfo provides info,
            content = content
        )
    }
}
