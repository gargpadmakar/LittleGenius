package com.example.ui.theme

import android.content.pm.PackageManager
import android.content.res.Configuration
import android.os.Build
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp

enum class WindowWidthTier {
    SMALL_PHONE,    // < 360dp (includes Wear OS & ultra-compact screens)
    STANDARD_PHONE, // 360dp - 599dp
    COMPACT_TABLET, // 600dp - 839dp
    LARGE_TABLET    // >= 840dp
}

enum class DeviceFormFactor {
    PHONE_SMALL,
    PHONE_STANDARD,
    LARGE_SCREEN,
    WEAR_OS,
    TELEVISION,
    CAR,
    XR
}

@Immutable
data class WindowAdaptiveInfo(
    val widthDp: Dp,
    val heightDp: Dp,
    val widthTier: WindowWidthTier,
    val isLandscape: Boolean,
    val isCompactHeight: Boolean,
    val formFactor: DeviceFormFactor = DeviceFormFactor.PHONE_STANDARD,
    val isRoundScreen: Boolean = false
) {
    val isSmallPhone: Boolean get() = widthTier == WindowWidthTier.SMALL_PHONE
    val isTabletWidth: Boolean get() = widthTier == WindowWidthTier.COMPACT_TABLET || widthTier == WindowWidthTier.LARGE_TABLET
    val isWideLayout: Boolean get() = isTabletWidth || isTv || isCar || isXr

    val isWearOs: Boolean get() = formFactor == DeviceFormFactor.WEAR_OS || widthDp < 280.dp
    val isTv: Boolean get() = formFactor == DeviceFormFactor.TELEVISION
    val isCar: Boolean get() = formFactor == DeviceFormFactor.CAR
    val isXr: Boolean get() = formFactor == DeviceFormFactor.XR
    val isUltraCompact: Boolean get() = isWearOs || widthDp < 300.dp

    val useTwoPane: Boolean
        get() = !isWearOs && ((widthDp >= 600.dp) || (isLandscape && widthDp >= 540.dp))

    val homeGridColumns: Int
        get() = when {
            isWearOs || widthDp < 350.dp -> 1
            widthDp < 600.dp -> 2
            isCar -> if (widthDp >= 900.dp) 3 else 2
            isTv || isXr || widthDp >= 960.dp -> 4
            else -> 3
        }

    val gamesGridColumns: Int
        get() = when {
            isWearOs || widthDp < 350.dp -> 1
            widthDp < 600.dp -> 2
            else -> 3
        }

    val horizontalPadding: Dp
        get() = when {
            isWearOs && isRoundScreen -> 18.dp
            isWearOs -> 10.dp
            isTv -> 48.dp
            isCar -> 32.dp
            isXr -> 28.dp
            widthTier == WindowWidthTier.SMALL_PHONE -> 12.dp
            widthTier == WindowWidthTier.STANDARD_PHONE -> 16.dp
            widthTier == WindowWidthTier.COMPACT_TABLET -> 22.dp
            else -> 28.dp
        }

    val roundVerticalPadding: Dp
        get() = if (isWearOs && isRoundScreen) 18.dp else 0.dp

    val tvOverscanVerticalPadding: Dp
        get() = if (isTv) 24.dp else 0.dp

    val minTouchTarget: Dp
        get() = when {
            isCar -> 64.dp
            isTv -> 60.dp
            isXr || isTabletWidth -> 56.dp
            widthTier == WindowWidthTier.STANDARD_PHONE -> 52.dp
            else -> 48.dp
        }

    val maxReadableWidth: Dp
        get() = when {
            isTv -> 1240.dp
            isCar || isXr -> 1100.dp
            useTwoPane -> 940.dp
            else -> 640.dp
        }

    val mascotHeaderSize: Dp
        get() = when {
            isWearOs -> 44.dp
            isTv || isCar || isXr -> 74.dp
            isCompactHeight -> 68.dp
            widthTier == WindowWidthTier.SMALL_PHONE -> 84.dp
            widthTier == WindowWidthTier.STANDARD_PHONE -> 108.dp
            widthTier == WindowWidthTier.COMPACT_TABLET -> 124.dp
            else -> 132.dp
        }

    val flashcardIllustrationSize: Dp
        get() = when {
            isWearOs -> 84.dp
            isCompactHeight -> 132.dp
            widthTier == WindowWidthTier.SMALL_PHONE -> 138.dp
            widthTier == WindowWidthTier.STANDARD_PHONE -> 174.dp
            isTv || isXr -> 220.dp
            isCar -> 196.dp
            widthTier == WindowWidthTier.COMPACT_TABLET -> 206.dp
            else -> 232.dp
        }
}

val LocalWindowAdaptiveInfo = staticCompositionLocalOf {
    WindowAdaptiveInfo(
        widthDp = 412.dp,
        heightDp = 915.dp,
        widthTier = WindowWidthTier.STANDARD_PHONE,
        isLandscape = false,
        isCompactHeight = false,
        formFactor = DeviceFormFactor.PHONE_STANDARD,
        isRoundScreen = false
    )
}

@Composable
fun rememberWindowAdaptiveInfo(): WindowAdaptiveInfo = LocalWindowAdaptiveInfo.current

fun computeWindowAdaptiveInfo(
    widthDp: Dp,
    heightDp: Dp,
    formFactorOverride: DeviceFormFactor? = null,
    isRoundScreen: Boolean = false
): WindowAdaptiveInfo {
    val tier = when {
        widthDp < 360.dp -> WindowWidthTier.SMALL_PHONE
        widthDp < 600.dp -> WindowWidthTier.STANDARD_PHONE
        widthDp < 840.dp -> WindowWidthTier.COMPACT_TABLET
        else -> WindowWidthTier.LARGE_TABLET
    }
    val resolvedFormFactor = formFactorOverride ?: when {
        widthDp < 280.dp -> DeviceFormFactor.WEAR_OS
        widthDp < 360.dp -> DeviceFormFactor.PHONE_SMALL
        widthDp < 600.dp -> DeviceFormFactor.PHONE_STANDARD
        else -> DeviceFormFactor.LARGE_SCREEN
    }
    val isLandscape = widthDp > heightDp
    return WindowAdaptiveInfo(
        widthDp = widthDp,
        heightDp = heightDp,
        widthTier = tier,
        isLandscape = isLandscape,
        isCompactHeight = heightDp < 580.dp || (isLandscape && heightDp < 620.dp),
        formFactor = resolvedFormFactor,
        isRoundScreen = isRoundScreen
    )
}

@Composable
fun ProvideAdaptiveWindowInfo(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val configuration = LocalConfiguration.current
    val isRound = remember(configuration) { configuration.isScreenRound }
    val detectedPlatformFormFactor = remember(context, configuration) {
        val pm = context.packageManager
        val uiModeType = configuration.uiMode and Configuration.UI_MODE_TYPE_MASK
        when {
            uiModeType == Configuration.UI_MODE_TYPE_TELEVISION ||
                pm.hasSystemFeature(PackageManager.FEATURE_LEANBACK) -> DeviceFormFactor.TELEVISION
            uiModeType == Configuration.UI_MODE_TYPE_WATCH ||
                pm.hasSystemFeature(PackageManager.FEATURE_WATCH) -> DeviceFormFactor.WEAR_OS
            uiModeType == Configuration.UI_MODE_TYPE_CAR ||
                pm.hasSystemFeature(PackageManager.FEATURE_AUTOMOTIVE) -> DeviceFormFactor.CAR
            pm.hasSystemFeature("android.software.xr.api.spatial") ||
                pm.hasSystemFeature("android.hardware.xr.input") ||
                Build.MODEL.contains("xr", ignoreCase = true) ||
                Build.DEVICE.contains("xr", ignoreCase = true) -> DeviceFormFactor.XR
            else -> null
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val info = computeWindowAdaptiveInfo(
            widthDp = maxWidth,
            heightDp = maxHeight,
            formFactorOverride = detectedPlatformFormFactor,
            isRoundScreen = isRound
        )
        CompositionLocalProvider(
            LocalWindowAdaptiveInfo provides info,
            content = content
        )
    }
}
