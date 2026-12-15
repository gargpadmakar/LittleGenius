package com.example.ui.theme

import android.app.Activity
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.unit.dp
import androidx.core.view.WindowCompat
import com.example.domain.model.AppThemeOption
import com.example.domain.model.AppearanceMode

val AppShapes = Shapes(
    small = RoundedCornerShape(LittleGeniusRadii.chip),
    medium = RoundedCornerShape(LittleGeniusRadii.card),
    large = RoundedCornerShape(LittleGeniusRadii.heroCard),
    extraLarge = RoundedCornerShape(40.dp)
)

val LittleGeniusShapes = AppShapes

object AppTheme {
    val colors: AppColors
        @Composable
        get() = LocalAppColors.current

    val typography: Typography
        @Composable
        get() = MaterialTheme.typography

    val shapes: Shapes
        @Composable
        get() = MaterialTheme.shapes

    val spacing: AppSpacing = AppSpacing
}

@Composable
fun AppTheme(
    themeOption: AppThemeOption = AppThemeOption.LITTLE_SUNSHINE,
    appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val isDark = when (appearanceMode) {
        AppearanceMode.LIGHT -> false
        AppearanceMode.DARK -> true
        AppearanceMode.SYSTEM -> isSystemInDarkTheme()
    }

    ProvideMotionEnvironment {
        val animationsActive = LocalAnimationsActive.current
        val targetColors = appColorsFor(themeOption = themeOption, isDark = isDark)
        val animatedColors = animateAppColors(target = targetColors, animate = animationsActive)
        val view = LocalView.current

        if (!view.isInEditMode) {
            DisposableEffect(view, isDark) {
                val window = (view.context as? Activity)?.window
                if (window != null) {
                    val controller = WindowCompat.getInsetsController(window, view)
                    controller.isAppearanceLightStatusBars = !isDark
                    controller.isAppearanceLightNavigationBars = !isDark
                }
                onDispose {}
            }
        }

        ProvideAdaptiveWindowInfo {
            CompositionLocalProvider(LocalAppColors provides animatedColors) {
                MaterialTheme(
                    colorScheme = animatedColors.toMaterialColorScheme(),
                    typography = AppTypography,
                    shapes = AppShapes,
                    content = content
                )
            }
        }
    }
}

@Composable
fun LittleGeniusTheme(
    themeOption: AppThemeOption = AppThemeOption.LITTLE_SUNSHINE,
    appearanceMode: AppearanceMode = AppearanceMode.SYSTEM,
    content: @Composable () -> Unit
) {
    AppTheme(
        themeOption = themeOption,
        appearanceMode = appearanceMode,
        content = content
    )
}
