package com.example.ui.theme

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.graphics.luminance
import com.example.domain.model.AppThemeOption

@Immutable
data class AppColors(
    val isDark: Boolean,
    val background: Color,
    val surface: Color,
    val surfaceElevated: Color,
    val surfaceVariant: Color,
    val outline: Color,
    val textPrimary: Color,
    val textSecondary: Color,
    val primary: Color,
    val onPrimary: Color,
    val primaryContainer: Color,
    val onPrimaryContainer: Color,
    val secondary: Color,
    val onSecondary: Color,
    val secondaryContainer: Color,
    val onSecondaryContainer: Color,
    val tertiary: Color,
    val onTertiary: Color,
    val tertiaryContainer: Color,
    val onTertiaryContainer: Color,
    val highlight: Color,
    val highlightContainer: Color,
    val info: Color,
    val infoContainer: Color,
    val lavender: Color,
    val lavenderContainer: Color,
    val berry: Color,
    val berryContainer: Color,
    val success: Color,
    val successContainer: Color,
    val warning: Color,
    val warningContainer: Color,
    val danger: Color,
    val dangerContainer: Color,
    val isEyeComfort: Boolean = false,
    val eyeShieldTint: Color = Color.Transparent
) {
    val previewSwatches: List<Color>
        get() = listOf(background, highlightContainer, primaryContainer, secondaryContainer, tertiary)

    fun flashcardTint(baseLightCard: Color, baseAccent: Color): Color = when {
        isEyeComfort && isDark -> lerp(surfaceElevated, baseAccent, 0.11f)
        isEyeComfort -> lerp(baseLightCard, background, 0.58f)
        isDark -> lerp(surfaceElevated, baseAccent, 0.16f)
        else -> lerp(baseLightCard, surface, 0.32f)
    }

    fun flashcardAccent(baseAccent: Color): Color = when {
        isEyeComfort && isDark -> lerp(baseAccent, tertiary, 0.25f)
        isEyeComfort -> lerp(baseAccent, primary, 0.28f)
        isDark -> lerp(baseAccent, Color.White, 0.28f)
        else -> baseAccent
    }

    fun contrastContentOn(container: Color): Color =
        if (container.luminance() > 0.52f) Color(0xFF23202A) else Color.White

    fun toMaterialColorScheme(): ColorScheme = if (isDark) {
        darkColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = textSecondary,
            outline = outline,
            outlineVariant = outline,
            error = danger,
            onError = contrastContentOn(danger),
            errorContainer = dangerContainer,
            onErrorContainer = textPrimary
        )
    } else {
        lightColorScheme(
            primary = primary,
            onPrimary = onPrimary,
            primaryContainer = primaryContainer,
            onPrimaryContainer = onPrimaryContainer,
            secondary = secondary,
            onSecondary = onSecondary,
            secondaryContainer = secondaryContainer,
            onSecondaryContainer = onSecondaryContainer,
            tertiary = tertiary,
            onTertiary = onTertiary,
            tertiaryContainer = tertiaryContainer,
            onTertiaryContainer = onTertiaryContainer,
            background = background,
            onBackground = textPrimary,
            surface = surface,
            onSurface = textPrimary,
            surfaceVariant = surfaceVariant,
            onSurfaceVariant = textSecondary,
            outline = outline,
            outlineVariant = outline,
            error = danger,
            onError = Color.White,
            errorContainer = dangerContainer,
            onErrorContainer = textPrimary
        )
    }
}

// 1. Little Sunshine (Default)
val LittleSunshineLightColors = AppColors(
    isDark = false,
    background = Color(0xFFFFF9F0),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFCF7),
    surfaceVariant = Color(0xFFF9F1E4),
    outline = Color(0xFFEDE2D4),
    textPrimary = Color(0xFF343434),
    textSecondary = Color(0xFF6B6760),
    primary = Color(0xFF836CD4),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFDDD1F5),
    onPrimaryContainer = Color(0xFF2E244D),
    secondary = Color(0xFFE6785C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD3BE),
    onSecondaryContainer = Color(0xFF47231A),
    tertiary = Color(0xFF49A878),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC5E8D1),
    onTertiaryContainer = Color(0xFF1A3D2B),
    highlight = Color(0xFFF0AD3C),
    highlightContainer = Color(0xFFFFE49A),
    info = Color(0xFF4F9AD6),
    infoContainer = Color(0xFFB9DDF5),
    lavender = Color(0xFF836CD4),
    lavenderContainer = Color(0xFFDDD1F5),
    berry = Color(0xFFE56984),
    berryContainer = Color(0xFFFFDCE4),
    success = Color(0xFF49A878),
    successContainer = Color(0xFFC5E8D1),
    warning = Color(0xFFF0AD3C),
    warningContainer = Color(0xFFFFE49A),
    danger = Color(0xFFD9536F),
    dangerContainer = Color(0xFFFFDCE4)
)

val LittleSunshineDarkColors = AppColors(
    isDark = true,
    background = Color(0xFF1B1924),
    surface = Color(0xFF262333),
    surfaceElevated = Color(0xFF302C40),
    surfaceVariant = Color(0xFF37324A),
    outline = Color(0xFF48425E),
    textPrimary = Color(0xFFF5EFE6),
    textSecondary = Color(0xFFC8C0B4),
    primary = Color(0xFFB5A3F2),
    onPrimary = Color(0xFF241A45),
    primaryContainer = Color(0xFF3D3461),
    onPrimaryContainer = Color(0xFFECE6FF),
    secondary = Color(0xFFF29A80),
    onSecondary = Color(0xFF3B1B13),
    secondaryContainer = Color(0xFF52322B),
    onSecondaryContainer = Color(0xFFFFE4DC),
    tertiary = Color(0xFF75D1A2),
    onTertiary = Color(0xFF123322),
    tertiaryContainer = Color(0xFF224535),
    onTertiaryContainer = Color(0xFFD8F7E6),
    highlight = Color(0xFFF5C358),
    highlightContainer = Color(0xFF4A3D1E),
    info = Color(0xFF7BC0F5),
    infoContainer = Color(0xFF223C54),
    lavender = Color(0xFFB5A3F2),
    lavenderContainer = Color(0xFF3D3461),
    berry = Color(0xFFF28BA3),
    berryContainer = Color(0xFF4E2937),
    success = Color(0xFF75D1A2),
    successContainer = Color(0xFF224535),
    warning = Color(0xFFF5C358),
    warningContainer = Color(0xFF4A3D1E),
    danger = Color(0xFFF28BA3),
    dangerContainer = Color(0xFF4E2937)
)

// 2. Sky Dream (Soft Sky Blue, Cloud White, Lavender, Gentle Blue accents)
val SkyDreamLightColors = AppColors(
    isDark = false,
    background = Color(0xFFF2F8FF),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF8FBFF),
    surfaceVariant = Color(0xFFE8F1FC),
    outline = Color(0xFFD2E2F5),
    textPrimary = Color(0xFF243447),
    textSecondary = Color(0xFF596C80),
    primary = Color(0xFF4B89D6),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC9E2FF),
    onPrimaryContainer = Color(0xFF16304F),
    secondary = Color(0xFF7E6ED4),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE3DCFC),
    onSecondaryContainer = Color(0xFF2B2254),
    tertiary = Color(0xFF3FA69D),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFC8EFEA),
    onTertiaryContainer = Color(0xFF153B37),
    highlight = Color(0xFF5694E3),
    highlightContainer = Color(0xFFDCEEFF),
    info = Color(0xFF4B89D6),
    infoContainer = Color(0xFFC9E2FF),
    lavender = Color(0xFF7E6ED4),
    lavenderContainer = Color(0xFFE3DCFC),
    berry = Color(0xFF9373D6),
    berryContainer = Color(0xFFEAE1FA),
    success = Color(0xFF3FA69D),
    successContainer = Color(0xFFC8EFEA),
    warning = Color(0xFFE8AD42),
    warningContainer = Color(0xFFFFECC2),
    danger = Color(0xFFD9647C),
    dangerContainer = Color(0xFFFFE0E8)
)

val SkyDreamDarkColors = AppColors(
    isDark = true,
    background = Color(0xFF141D2B),
    surface = Color(0xFF1D293B),
    surfaceElevated = Color(0xFF26354B),
    surfaceVariant = Color(0xFF2E3F59),
    outline = Color(0xFF3C506E),
    textPrimary = Color(0xFFEDF4FC),
    textSecondary = Color(0xFFAEC1D6),
    primary = Color(0xFF7EB8FF),
    onPrimary = Color(0xFF102A4A),
    primaryContainer = Color(0xFF223C5E),
    onPrimaryContainer = Color(0xFFDCEBFF),
    secondary = Color(0xFFB8A8FA),
    onSecondary = Color(0xFF261C54),
    secondaryContainer = Color(0xFF362F5E),
    onSecondaryContainer = Color(0xFFEDE8FF),
    tertiary = Color(0xFF6CD4CA),
    onTertiary = Color(0xFF0F3633),
    tertiaryContainer = Color(0xFF1E4442),
    onTertiaryContainer = Color(0xFFD4F7F3),
    highlight = Color(0xFF8EC2FF),
    highlightContainer = Color(0xFF253F63),
    info = Color(0xFF7EB8FF),
    infoContainer = Color(0xFF223C5E),
    lavender = Color(0xFFB8A8FA),
    lavenderContainer = Color(0xFF362F5E),
    berry = Color(0xFFC2A8FA),
    berryContainer = Color(0xFF392E59),
    success = Color(0xFF6CD4CA),
    successContainer = Color(0xFF1E4442),
    warning = Color(0xFFF2C265),
    warningContainer = Color(0xFF473A1D),
    danger = Color(0xFFF28BA3),
    dangerContainer = Color(0xFF4D2837)
)

// 3. Peach Blossom (Warm Peach, Soft Pink, Cream, Gentle Coral accents)
val PeachBlossomLightColors = AppColors(
    isDark = false,
    background = Color(0xFFFFF6F1),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFFFFAF7),
    surfaceVariant = Color(0xFFFCEDE6),
    outline = Color(0xFFF3DCD2),
    textPrimary = Color(0xFF3D2C2A),
    textSecondary = Color(0xFF785E5A),
    primary = Color(0xFFE56F5C),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFFFD5C6),
    onPrimaryContainer = Color(0xFF4C2119),
    secondary = Color(0xFFDF6287),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFFFD8E5),
    onSecondaryContainer = Color(0xFF4A1B2B),
    tertiary = Color(0xFFE69945),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFE6C2),
    onTertiaryContainer = Color(0xFF472D10),
    highlight = Color(0xFFE87B5E),
    highlightContainer = Color(0xFFFFDFD1),
    info = Color(0xFFD97896),
    infoContainer = Color(0xFFFFE0EB),
    lavender = Color(0xFFC474A8),
    lavenderContainer = Color(0xFFF7DDF0),
    berry = Color(0xFFDF6287),
    berryContainer = Color(0xFFFFD8E5),
    success = Color(0xFF4AA87B),
    successContainer = Color(0xFFCBEBD8),
    warning = Color(0xFFE69945),
    warningContainer = Color(0xFFFFE6C2),
    danger = Color(0xFFD9536F),
    dangerContainer = Color(0xFFFFDCE4)
)

val PeachBlossomDarkColors = AppColors(
    isDark = true,
    background = Color(0xFF24191B),
    surface = Color(0xFF312225),
    surfaceElevated = Color(0xFF3D2B2F),
    surfaceVariant = Color(0xFF473338),
    outline = Color(0xFF5C4146),
    textPrimary = Color(0xFFFAF0EE),
    textSecondary = Color(0xFFD6BDBA),
    primary = Color(0xFFFF9F8C),
    onPrimary = Color(0xFF451C14),
    primaryContainer = Color(0xFF592E28),
    onPrimaryContainer = Color(0xFFFFE2DC),
    secondary = Color(0xFFF78FAD),
    onSecondary = Color(0xFF451727),
    secondaryContainer = Color(0xFF54283A),
    onSecondaryContainer = Color(0xFFFFE0EA),
    tertiary = Color(0xFFF5BC76),
    onTertiary = Color(0xFF402A0E),
    tertiaryContainer = Color(0xFF4F3920),
    onTertiaryContainer = Color(0xFFFFECCE),
    highlight = Color(0xFFFFAA91),
    highlightContainer = Color(0xFF573026),
    info = Color(0xFFF299B5),
    infoContainer = Color(0xFF4E2937),
    lavender = Color(0xFFE39FD0),
    lavenderContainer = Color(0xFF4C2B44),
    berry = Color(0xFFF78FAD),
    berryContainer = Color(0xFF54283A),
    success = Color(0xFF78D1A3),
    successContainer = Color(0xFF234535),
    warning = Color(0xFFF5BC76),
    warningContainer = Color(0xFF4F3920),
    danger = Color(0xFFF28BA3),
    dangerContainer = Color(0xFF54283A)
)

// 4. Nature Garden (Mint Green, Soft Leaf Green, Warm Yellow, Natural Cream)
val NatureGardenLightColors = AppColors(
    isDark = false,
    background = Color(0xFFF5FAF3),
    surface = Color(0xFFFFFFFF),
    surfaceElevated = Color(0xFFF9FCF7),
    surfaceVariant = Color(0xFFE9F4E5),
    outline = Color(0xFFD6E8D1),
    textPrimary = Color(0xFF28382B),
    textSecondary = Color(0xFF596E5D),
    primary = Color(0xFF43A36D),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFC5E8D1),
    onPrimaryContainer = Color(0xFF153B25),
    secondary = Color(0xFF5D9E4C),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFD7F0C9),
    onSecondaryContainer = Color(0xFF1F3B17),
    tertiary = Color(0xFFDEA228),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFFFEAA6),
    onTertiaryContainer = Color(0xFF422F0A),
    highlight = Color(0xFFE3A732),
    highlightContainer = Color(0xFFFFEEB5),
    info = Color(0xFF3EA18C),
    infoContainer = Color(0xFFC7ECE4),
    lavender = Color(0xFF6B9E5C),
    lavenderContainer = Color(0xFFD9F0D1),
    berry = Color(0xFF67A856),
    berryContainer = Color(0xFFDCF2D2),
    success = Color(0xFF43A36D),
    successContainer = Color(0xFFC5E8D1),
    warning = Color(0xFFDEA228),
    warningContainer = Color(0xFFFFEAA6),
    danger = Color(0xFFD9645F),
    dangerContainer = Color(0xFFFFDFDD)
)

val NatureGardenDarkColors = AppColors(
    isDark = true,
    background = Color(0xFF142019),
    surface = Color(0xFF1D2D23),
    surfaceElevated = Color(0xFF263B2E),
    surfaceVariant = Color(0xFF2F4738),
    outline = Color(0xFF3C5947),
    textPrimary = Color(0xFFEEF6F0),
    textSecondary = Color(0xFFB2C9B8),
    primary = Color(0xFF75D49B),
    onPrimary = Color(0xFF0E331E),
    primaryContainer = Color(0xFF1F4731),
    onPrimaryContainer = Color(0xFFD5F7E2),
    secondary = Color(0xFF94D982),
    onSecondary = Color(0xFF183610),
    secondaryContainer = Color(0xFF284724),
    onSecondaryContainer = Color(0xFFDEF7D6),
    tertiary = Color(0xFFF5CA5C),
    onTertiary = Color(0xFF3D2E0A),
    tertiaryContainer = Color(0xFF4A3C19),
    onTertiaryContainer = Color(0xFFFFF0C4),
    highlight = Color(0xFFF7D16A),
    highlightContainer = Color(0xFF4A3D1B),
    info = Color(0xFF6FD1BC),
    infoContainer = Color(0xFF1D423B),
    lavender = Color(0xFF98D487),
    lavenderContainer = Color(0xFF2A4725),
    berry = Color(0xFF94D982),
    berryContainer = Color(0xFF2A4725),
    success = Color(0xFF75D49B),
    successContainer = Color(0xFF1F4731),
    warning = Color(0xFFF5CA5C),
    warningContainer = Color(0xFF4A3C19),
    danger = Color(0xFFF28B82),
    dangerContainer = Color(0xFF4E2927)
)

// 5. Eye Comfort (Warm Low Blue-Light Oat Paper & Gentle Sage-Amber for Baby Eyes)
val EyeComfortLightColors = AppColors(
    isDark = false,
    background = Color(0xFFF6EFE0),
    surface = Color(0xFFFAF5E8),
    surfaceElevated = Color(0xFFFCF8EE),
    surfaceVariant = Color(0xFFEDE4D1),
    outline = Color(0xFFDAD0BA),
    textPrimary = Color(0xFF332C24),
    textSecondary = Color(0xFF5F5447),
    primary = Color(0xFF4F7A58),
    onPrimary = Color(0xFFFAF6EE),
    primaryContainer = Color(0xFFDCE8D5),
    onPrimaryContainer = Color(0xFF1F3824),
    secondary = Color(0xFFB86B4B),
    onSecondary = Color(0xFFFAF6EE),
    secondaryContainer = Color(0xFFF3DEC9),
    onSecondaryContainer = Color(0xFF452416),
    tertiary = Color(0xFFA87B2F),
    onTertiary = Color(0xFFFAF6EE),
    tertiaryContainer = Color(0xFFF2E2BD),
    onTertiaryContainer = Color(0xFF3D2B0D),
    highlight = Color(0xFFB5802B),
    highlightContainer = Color(0xFFF4E4BE),
    info = Color(0xFF5B7B72),
    infoContainer = Color(0xFFD9E6DE),
    lavender = Color(0xFF846D7A),
    lavenderContainer = Color(0xFFEBDDE3),
    berry = Color(0xFFB3696E),
    berryContainer = Color(0xFFF2DCDD),
    success = Color(0xFF4F7A58),
    successContainer = Color(0xFFDCE8D5),
    warning = Color(0xFFB5802B),
    warningContainer = Color(0xFFF4E4BE),
    danger = Color(0xFFB85454),
    dangerContainer = Color(0xFFF2D6D3),
    isEyeComfort = true,
    eyeShieldTint = Color(0x0EE59C3C)
)

val EyeComfortDarkColors = AppColors(
    isDark = true,
    background = Color(0xFF1E1A15),
    surface = Color(0xFF28221B),
    surfaceElevated = Color(0xFF322B22),
    surfaceVariant = Color(0xFF3C3328),
    outline = Color(0xFF524739),
    textPrimary = Color(0xFFF2E7D5),
    textSecondary = Color(0xFFC7B8A2),
    primary = Color(0xFF8FB896),
    onPrimary = Color(0xFF182E1C),
    primaryContainer = Color(0xFF2B4230),
    onPrimaryContainer = Color(0xFFDCEAD9),
    secondary = Color(0xFFE09B79),
    onSecondary = Color(0xFF3B1F12),
    secondaryContainer = Color(0xFF4D3326),
    onSecondaryContainer = Color(0xFFFCE4D6),
    tertiary = Color(0xFFDEB264),
    onTertiary = Color(0xFF38290C),
    tertiaryContainer = Color(0xFF4A3B1E),
    onTertiaryContainer = Color(0xFFF7E7C6),
    highlight = Color(0xFFDEB264),
    highlightContainer = Color(0xFF4A3B1E),
    info = Color(0xFF8AB5A8),
    infoContainer = Color(0xFF283E38),
    lavender = Color(0xFFC2A3B2),
    lavenderContainer = Color(0xFF42313A),
    berry = Color(0xFFDF989B),
    berryContainer = Color(0xFF4D2D30),
    success = Color(0xFF8FB896),
    successContainer = Color(0xFF2B4230),
    warning = Color(0xFFDEB264),
    warningContainer = Color(0xFF4A3B1E),
    danger = Color(0xFFE08B8B),
    dangerContainer = Color(0xFF4E2A2A),
    isEyeComfort = true,
    eyeShieldTint = Color(0x0CD98A32)
)

fun appColorsFor(themeOption: AppThemeOption, isDark: Boolean): AppColors = when (themeOption) {
    AppThemeOption.LITTLE_SUNSHINE -> if (isDark) LittleSunshineDarkColors else LittleSunshineLightColors
    AppThemeOption.EYE_COMFORT -> if (isDark) EyeComfortDarkColors else EyeComfortLightColors
    AppThemeOption.SKY_DREAM -> if (isDark) SkyDreamDarkColors else SkyDreamLightColors
    AppThemeOption.PEACH_BLOSSOM -> if (isDark) PeachBlossomDarkColors else PeachBlossomLightColors
    AppThemeOption.NATURE_GARDEN -> if (isDark) NatureGardenDarkColors else NatureGardenLightColors
}

@Composable
fun animateAppColors(target: AppColors, animate: Boolean): AppColors {
    if (!animate) return target
    val spec = tween<Color>(durationMillis = 360)
    return AppColors(
        isDark = target.isDark,
        background = animateColorAsState(target.background, spec, label = "c_bg").value,
        surface = animateColorAsState(target.surface, spec, label = "c_surf").value,
        surfaceElevated = animateColorAsState(target.surfaceElevated, spec, label = "c_surfel").value,
        surfaceVariant = animateColorAsState(target.surfaceVariant, spec, label = "c_surfvar").value,
        outline = animateColorAsState(target.outline, spec, label = "c_out").value,
        textPrimary = animateColorAsState(target.textPrimary, spec, label = "c_tp").value,
        textSecondary = animateColorAsState(target.textSecondary, spec, label = "c_ts").value,
        primary = animateColorAsState(target.primary, spec, label = "c_pri").value,
        onPrimary = animateColorAsState(target.onPrimary, spec, label = "c_onpri").value,
        primaryContainer = animateColorAsState(target.primaryContainer, spec, label = "c_pric").value,
        onPrimaryContainer = animateColorAsState(target.onPrimaryContainer, spec, label = "c_onpric").value,
        secondary = animateColorAsState(target.secondary, spec, label = "c_sec").value,
        onSecondary = animateColorAsState(target.onSecondary, spec, label = "c_onsec").value,
        secondaryContainer = animateColorAsState(target.secondaryContainer, spec, label = "c_secc").value,
        onSecondaryContainer = animateColorAsState(target.onSecondaryContainer, spec, label = "c_onsecc").value,
        tertiary = animateColorAsState(target.tertiary, spec, label = "c_ter").value,
        onTertiary = animateColorAsState(target.onTertiary, spec, label = "c_onter").value,
        tertiaryContainer = animateColorAsState(target.tertiaryContainer, spec, label = "c_terc").value,
        onTertiaryContainer = animateColorAsState(target.onTertiaryContainer, spec, label = "c_onterc").value,
        highlight = animateColorAsState(target.highlight, spec, label = "c_hl").value,
        highlightContainer = animateColorAsState(target.highlightContainer, spec, label = "c_hlc").value,
        info = animateColorAsState(target.info, spec, label = "c_info").value,
        infoContainer = animateColorAsState(target.infoContainer, spec, label = "c_infoc").value,
        lavender = animateColorAsState(target.lavender, spec, label = "c_lav").value,
        lavenderContainer = animateColorAsState(target.lavenderContainer, spec, label = "c_lavc").value,
        berry = animateColorAsState(target.berry, spec, label = "c_ber").value,
        berryContainer = animateColorAsState(target.berryContainer, spec, label = "c_berc").value,
        success = animateColorAsState(target.success, spec, label = "c_suc").value,
        successContainer = animateColorAsState(target.successContainer, spec, label = "c_succ").value,
        warning = animateColorAsState(target.warning, spec, label = "c_warn").value,
        warningContainer = animateColorAsState(target.warningContainer, spec, label = "c_warnc").value,
        danger = animateColorAsState(target.danger, spec, label = "c_dan").value,
        dangerContainer = animateColorAsState(target.dangerContainer, spec, label = "c_danc").value,
        isEyeComfort = target.isEyeComfort,
        eyeShieldTint = animateColorAsState(target.eyeShieldTint, spec, label = "c_shield").value
    )
}

val LocalAppColors = staticCompositionLocalOf { LittleSunshineLightColors }

// Base Montessori Reference Palette (used by static CurriculumCatalog seed pairs)
val SoftYellow = Color(0xFFFFE49A)
val PastelBlue = Color(0xFFB9DDF5)
val MintGreen = Color(0xFFC5E8D1)
val SoftPeach = Color(0xFFFFD3BE)
val LavenderPastel = Color(0xFFDDD1F5)

val HoneyGold = Color(0xFFF0AD3C)
val SkyBlueAccent = Color(0xFF4F9AD6)
val MintAccent = Color(0xFF49A878)
val PeachCoralAccent = Color(0xFFE6785C)
val LavenderAccent = Color(0xFF836CD4)
val RoseBerryAccent = Color(0xFFE56984)

val PeriwinklePrimary = LavenderAccent
val PeriwinkleContainer = LavenderPastel
val CoralBerry = RoseBerryAccent
val CoralContainer = Color(0xFFFFDCE4)
val SunnyGold = HoneyGold
val SunnyContainer = SoftYellow
val MintMeadow = MintAccent
val MintContainer = MintGreen
val SkyBlue = SkyBlueAccent
val SkyBlueContainer = PastelBlue
val PeachApricot = PeachCoralAccent
val PeachContainer = SoftPeach
val LeafGreen = MintAccent
val LeafContainer = MintGreen
val BerryPurple = LavenderAccent
val BerryContainer = LavenderPastel

// Mascot & Cartoon Character Artwork Colors (Preserved Brand Identity)
val IllustrationInk = Color(0xFF343434)
val IllustrationCream = Color(0xFFFFF9F0)
val ElephantBlueBody = Color(0xFFA9D6F2)
val ElephantBlueHighlight = Color(0xFFD5EEFC)
val ElephantBlueShadow = Color(0xFF7FB5D9)
val ElephantEarInner = Color(0xFFFFC9B4)
val ElephantCheek = Color(0xFFFFA8B8)

// Subject Color Swatches (Preserved Educational Illustration Colors)
val SwatchRed = Color(0xFFE54D4D)
val SwatchBlue = Color(0xFF4694E8)
val SwatchGreen = Color(0xFF43AA6F)
val SwatchYellow = Color(0xFFF6C645)
val SwatchPink = Color(0xFFF27EA6)
val SwatchOrange = Color(0xFFF48942)
val SwatchBlack = Color(0xFF34343C)
val SwatchWhite = Color(0xFFFAF9F6)

// Animated Launch Splash Palette (Signature Royal Indigo–Violet–Magenta Learning Theme)
object SplashBrandColors {
    val DeepNight = Color(0xFF280B5A)
    val RoyalViolet = Color(0xFF5D219E)
    val VibrantMagenta = Color(0xFF9C2D9F)
    val WarmGlow = Color(0xFFFFD15C)
    val GoldSpark = Color(0xFFFFB82E)
    val CoralPop = Color(0xFFFF6E8B)
    val SkyCyan = Color(0xFF4AD9FF)
    val MintGlow = Color(0xFF5BF0A9)
    val PureWhite = Color(0xFFFFFFFF)
    val SoftWhite = Color(0xFFEFE6FF)
    val RibbonStart = Color(0xFF4AD9FF)
    val RibbonMid = Color(0xFFFFD15C)
    val RibbonEnd = Color(0xFFFF6E8B)
    val CrestRingOuter = Color(0xFFFFD15C)
    val CrestSurfaceTop = Color(0xFFFAF5FF)
    val CrestSurfaceBottom = Color(0xFFE8DBFF)
}

