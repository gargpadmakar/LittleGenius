package com.example.ui.screens

import android.app.Activity
import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.layout.wrapContentWidth
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.ClipOp
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.view.WindowCompat
import com.example.R
import com.example.audio.AudioEngine
import com.example.domain.model.MascotMood
import com.example.ui.components.BabyElephantMascot
import com.example.ui.components.CartoonIllustration
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.FredokaFontFamily
import com.example.ui.theme.LocalAnimationsActive
import com.example.ui.theme.NunitoFontFamily
import com.example.ui.theme.SplashBrandColors
import com.example.ui.theme.containsDevanagari
import com.example.ui.theme.rememberWindowAdaptiveInfo
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.hypot
import kotlin.math.sin

private data class SplashTabBadge(
    val id: String,
    val label: String,
    val accentColor: Color,
    val illustrationKey: String? = null,
    val icon: ImageVector? = null
)

private data class BurstParticle(
    val angleRad: Float,
    val distanceFactor: Float,
    val sizeDp: Float,
    val color: Color,
    val isStar: Boolean
)

private data class BokehOrb(
    val xFraction: Float,
    val yFraction: Float,
    val radiusFraction: Float,
    val color: Color,
    val phaseOffset: Float
)

private data class JumpingStarSpec(
    val xFraction: Float,
    val baseYFraction: Float,
    val jumpHeightDp: Float,
    val sizeDp: Float,
    val color: Color,
    val phaseOffset: Float,
    val speedMultiplier: Float
)

/**
 * Complete catalog mirroring every learning tab and quick-adventure shortcut inside Little Genius
 * (19 Home category modules + 4 Quick Adventure shortcuts = 23 total).
 */
private val SplashAllModuleTabs: List<SplashTabBadge> = listOf(
    SplashTabBadge("english_abcd", "ABCD", SplashBrandColors.SkyCyan, illustrationKey = "english_abcd_hero"),
    SplashTabBadge("hindi_varnamala", "वर्णमाला", SplashBrandColors.CoralPop, illustrationKey = "hindi_varnamala_hero"),
    SplashTabBadge("numbers", "Numbers", SplashBrandColors.WarmGlow, illustrationKey = "ball"),
    SplashTabBadge("draw_trace", "Draw & Trace", SplashBrandColors.MintGlow, illustrationKey = "draw_palette"),
    SplashTabBadge("maths_operations", "Maths", SplashBrandColors.GoldSpark, illustrationKey = "maths_abacus"),
    SplashTabBadge("story_time", "Stories", Color(0xFFC59BFF), illustrationKey = "story_book"),
    SplashTabBadge("first_words", "First Words", SplashBrandColors.CoralPop, illustrationKey = "first_words_hero"),
    SplashTabBadge("phonics_sounds", "Phonics", SplashBrandColors.SkyCyan, illustrationKey = "phonics_hero"),
    SplashTabBadge("fruits_veggies", "Fruits", SplashBrandColors.MintGlow, illustrationKey = "mango"),
    SplashTabBadge("animals_birds", "Animals", SplashBrandColors.WarmGlow, illustrationKey = "rabbit"),
    SplashTabBadge("colors_shapes", "Colors", SplashBrandColors.CoralPop, illustrationKey = "shape_star"),
    SplashTabBadge("my_body", "My Body", Color(0xFF8BE2FF), illustrationKey = "body_hero"),
    SplashTabBadge("multiplication_tables", "Tables", SplashBrandColors.GoldSpark, illustrationKey = "math_blocks"),
    SplashTabBadge("my_family", "My Family", Color(0xFFFFB2C8), illustrationKey = "family_hero"),
    SplashTabBadge("vehicles_transport", "Vehicles", SplashBrandColors.SkyCyan, illustrationKey = "car"),
    SplashTabBadge("daily_activities_habits", "Habits", SplashBrandColors.MintGlow, illustrationKey = "habit_kind"),
    SplashTabBadge("feelings_emotions", "Feelings", SplashBrandColors.WarmGlow, illustrationKey = "emotion_happy"),
    SplashTabBadge("learning_games", "Games", SplashBrandColors.MintGlow, illustrationKey = "kite"),
    SplashTabBadge("my_stars", "Stars", SplashBrandColors.GoldSpark, illustrationKey = "star"),
    // Quick Adventure Shortcuts
    SplashTabBadge("daily_journey", "Journey", SplashBrandColors.SkyCyan, icon = Icons.Rounded.Explore),
    SplashTabBadge("smart_revision", "Revision", SplashBrandColors.WarmGlow, icon = Icons.Rounded.AutoAwesome),
    SplashTabBadge("achievement_garden", "My Garden", SplashBrandColors.MintGlow, icon = Icons.Rounded.Spa),
    SplashTabBadge("voice_play", "Voice Play", SplashBrandColors.CoralPop, icon = Icons.Rounded.Mic)
)

// All 23 tabs split cleanly across TWO concentric PERFECT ROUND circles orbiting around Bobo
private val SplashInnerCircleTabs: List<SplashTabBadge> = SplashAllModuleTabs.subList(0, 10)
private val SplashOuterCircleTabs: List<SplashTabBadge> = SplashAllModuleTabs.subList(10, SplashAllModuleTabs.size)

private val SplashJumpingStars: List<JumpingStarSpec> = listOf(
    JumpingStarSpec(0.11f, 0.14f, 22f, 15f, SplashBrandColors.WarmGlow, 0.0f, 1.0f),
    JumpingStarSpec(0.89f, 0.13f, 26f, 16f, SplashBrandColors.CoralPop, 0.22f, 1.15f),
    JumpingStarSpec(0.08f, 0.44f, 18f, 12f, SplashBrandColors.SkyCyan, 0.45f, 0.95f),
    JumpingStarSpec(0.92f, 0.42f, 20f, 13f, SplashBrandColors.MintGlow, 0.63f, 1.08f),
    JumpingStarSpec(0.14f, 0.72f, 20f, 14f, SplashBrandColors.GoldSpark, 0.78f, 1.2f),
    JumpingStarSpec(0.86f, 0.70f, 22f, 14f, SplashBrandColors.WarmGlow, 0.34f, 1.05f),
    JumpingStarSpec(0.28f, 0.08f, 16f, 11f, SplashBrandColors.MintGlow, 0.56f, 1.3f),
    JumpingStarSpec(0.72f, 0.09f, 18f, 12f, SplashBrandColors.SkyCyan, 0.15f, 1.12f)
)

private val SplashBokehOrbs = listOf(
    BokehOrb(0.18f, 0.20f, 0.22f, Color(0x369C2D9F), 0.0f),
    BokehOrb(0.84f, 0.18f, 0.26f, Color(0x334AD9FF), 1.4f),
    BokehOrb(0.14f, 0.82f, 0.28f, Color(0x30FF6E8B), 2.7f),
    BokehOrb(0.86f, 0.78f, 0.24f, Color(0x32FFD15C), 4.0f),
    BokehOrb(0.50f, 0.40f, 0.36f, Color(0x285D219E), 5.1f)
)

private val SplashBurstParticles: List<BurstParticle> = List(24) { index ->
    val colors = listOf(
        SplashBrandColors.WarmGlow,
        SplashBrandColors.CoralPop,
        SplashBrandColors.SkyCyan,
        SplashBrandColors.MintGlow,
        SplashBrandColors.PureWhite
    )
    BurstParticle(
        angleRad = (index * (360f / 24f) + (index % 3) * 4f) * (PI.toFloat() / 180f),
        distanceFactor = 0.20f + (index % 4) * 0.09f,
        sizeDp = when (index % 3) {
            0 -> 10f
            1 -> 7f
            else -> 5f
        },
        color = colors[index % colors.size],
        isStar = true
    )
}

/**
 * Full-bleed animated launch splash screen where ALL 23 Little Genius tabs orbit around Bobo
 * inside two true concentric round circles (counter-rotating with crisp upright illustrations),
 * surrounded by playful bouncing stars with squash-and-stretch arcs, a letter-by-letter elastic
 * wordmark, rainbow ribbon sweep, auto-scrolling tab strip, star burst, and iris portal reveal.
 */
@Composable
fun AnimatedSplashScreen(
    audioEngine: AudioEngine,
    restoreLightSystemBars: Boolean,
    onFinished: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val animationsActive = LocalAnimationsActive.current
    val scope = rememberCoroutineScope()
    val view = LocalView.current

    if (!view.isInEditMode) {
        DisposableEffect(view, restoreLightSystemBars) {
            val window = (view.context as? Activity)?.window
            val controller = window?.let { WindowCompat.getInsetsController(it, view) }
            controller?.isAppearanceLightStatusBars = false
            controller?.isAppearanceLightNavigationBars = false
            onDispose {
                controller?.isAppearanceLightStatusBars = restoreLightSystemBars
                controller?.isAppearanceLightNavigationBars = restoreLightSystemBars
            }
        }
    }

    val brandTitle = stringResource(R.string.splash_brand_title)
    val taglineEn = stringResource(R.string.splash_tagline_en)
    val taglineHi = stringResource(R.string.splash_tagline_hi)
    val splashContentDesc = stringResource(R.string.content_desc_splash)

    // Sequenced choreography drivers
    val energyRipple = remember { Animatable(0f) }
    val crestScale = remember { Animatable(0f) }
    val orbitReveal = remember { Animatable(0f) }
    val crestSheen = remember { Animatable(-0.5f) }
    val wordmarkProgress = remember { Animatable(0f) }
    val ribbonProgress = remember { Animatable(0f) }
    val taglineProgress = remember { Animatable(0f) }
    val marqueeReveal = remember { Animatable(0f) }
    val burstProgress = remember { Animatable(0f) }
    val exitProgress = remember { Animatable(0f) }

    var mascotMood by remember { mutableStateOf(MascotMood.HAPPY_JUMP) }
    var isExiting by remember { mutableStateOf(false) }

    val triggerExit: () -> Unit = {
        if (!isExiting) {
            isExiting = true
            scope.launch {
                exitProgress.animateTo(
                    targetValue = 1f,
                    animationSpec = tween(
                        durationMillis = if (animationsActive) 560 else 220,
                        easing = CubicBezierEasing(0.32f, 0f, 0.2f, 1f)
                    )
                )
                onFinished()
            }
        }
    }

    LaunchedEffect(Unit) {
        if (!animationsActive) {
            energyRipple.snapTo(1f)
            crestScale.snapTo(1f)
            orbitReveal.snapTo(1f)
            wordmarkProgress.snapTo(1f)
            ribbonProgress.snapTo(1f)
            taglineProgress.snapTo(1f)
            marqueeReveal.snapTo(1f)
            mascotMood = MascotMood.WELCOME
            delay(900L)
            triggerExit()
            return@LaunchedEffect
        }

        // Stage 1: Energy ripples ignite
        launch {
            energyRipple.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 820, easing = FastOutSlowInEasing)
            )
        }

        // Stage 2: Crest & Bobo spring open + chime + both round tab circles bloom outward
        delay(140L)
        launch {
            crestScale.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }
        launch {
            delay(130L)
            audioEngine.playStar()
        }
        launch {
            delay(140L)
            orbitReveal.animateTo(
                targetValue = 1f,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioMediumBouncy,
                    stiffness = Spring.StiffnessLow
                )
            )
        }

        // Stage 3: Glossy sheen sweep + elastic wordmark
        delay(320L)
        launch {
            crestSheen.animateTo(
                targetValue = 1.5f,
                animationSpec = tween(durationMillis = 860, easing = FastOutSlowInEasing)
            )
        }
        launch {
            wordmarkProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 840, easing = CubicBezierEasing(0.16f, 1f, 0.3f, 1f))
            )
        }

        // Stage 4: Rainbow ribbon sweep, tagline, marquee strip & star confetti burst
        delay(400L)
        mascotMood = MascotMood.CELEBRATING
        launch {
            ribbonProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 580, easing = FastOutSlowInEasing)
            )
        }
        launch {
            burstProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 980, easing = CubicBezierEasing(0.12f, 0.85f, 0.25f, 1f))
            )
        }
        delay(120L)
        launch {
            taglineProgress.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 480, easing = FastOutSlowInEasing)
            )
        }
        delay(140L)
        launch {
            marqueeReveal.animateTo(
                targetValue = 1f,
                animationSpec = tween(durationMillis = 520, easing = FastOutSlowInEasing)
            )
        }

        // Stage 5: Hold so kids enjoy the spinning round rings and bouncing stars
        delay(1520L)
        triggerExit()
    }

    // Continuous ambient animation drivers
    val infinite = rememberInfiniteTransition(label = "splash_ambient")
    val orbitPhase by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 12000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "splash_round_orbit"
        )
    } else {
        remember { mutableStateOf(0.25f) }
    }

    val pulsePhase by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1400, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "splash_pulse"
        )
    } else {
        remember { mutableStateOf(0.5f) }
    }

    val starJumpPhase by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1500, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "splash_star_jump"
        )
    } else {
        remember { mutableStateOf(0.2f) }
    }

    val marqueePhase by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 18000, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "splash_marquee"
        )
    } else {
        remember { mutableStateOf(0f) }
    }

    // True circular geometry responsive across Wear OS, small phones, standard phones, tablets, TV
    val showDoubleRoundOrbit = !windowInfo.isWearOs && !windowInfo.isCompactHeight
    val showMarqueeRow = !windowInfo.isWearOs

    val outerCircleDiameter: Dp = when {
        windowInfo.isTv -> 460.dp
        windowInfo.isTabletWidth -> 410.dp
        windowInfo.isSmallPhone -> (windowInfo.widthDp - 14.dp).coerceIn(270.dp, 316.dp)
        else -> (windowInfo.widthDp - 20.dp).coerceIn(318.dp, 368.dp)
    }
    val outerBubbleSize: Dp = when {
        windowInfo.isTv -> 48.dp
        windowInfo.isTabletWidth -> 44.dp
        windowInfo.isSmallPhone -> 30.dp
        else -> 34.dp
    }
    val innerBubbleSize: Dp = when {
        windowInfo.isTv -> 44.dp
        windowInfo.isTabletWidth -> 40.dp
        windowInfo.isSmallPhone -> 28.dp
        else -> 32.dp
    }
    val crestSize: Dp = when {
        windowInfo.isWearOs -> 88.dp
        windowInfo.isCompactHeight -> 104.dp
        windowInfo.isSmallPhone -> 92.dp
        windowInfo.isTv -> 164.dp
        windowInfo.isTabletWidth -> 144.dp
        else -> 114.dp
    }
    val outerRadiusDp = (outerCircleDiameter - outerBubbleSize) * 0.5f
    val innerRadiusDp = outerRadiusDp * 0.655f

    val titleFontSize = when {
        windowInfo.isWearOs -> 18.sp
        windowInfo.isSmallPhone -> 26.sp
        windowInfo.isCompactHeight -> 27.sp
        windowInfo.isTv -> 46.sp
        windowInfo.isTabletWidth -> 40.sp
        else -> 33.sp
    }
    val taglineEnSize = when {
        windowInfo.isWearOs -> 11.sp
        windowInfo.isSmallPhone -> 13.sp
        windowInfo.isTv -> 20.sp
        windowInfo.isTabletWidth -> 17.sp
        else -> 15.sp
    }
    val taglineHiSize = when {
        windowInfo.isWearOs -> 11.sp
        windowInfo.isSmallPhone -> 12.sp
        windowInfo.isTv -> 18.sp
        windowInfo.isTabletWidth -> 16.sp
        else -> 14.sp
    }

    val exitAlpha = (1f - (exitProgress.value * 2.15f)).coerceIn(0f, 1f)
    val contentScale = 1f + exitProgress.value * 0.14f

    val portalPath = remember { Path() }
    val starPath = remember { Path() }
    val ribbonPath = remember { Path() }
    val orbitDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(12f, 14f), 0f) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .semantics { contentDescription = splashContentDesc }
            .testTag("splash_screen_root")
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = triggerExit
            ),
        contentAlignment = Alignment.Center
    ) {
        // Layer 1: Full-bleed Royal Gradient + Starburst Rays + Ripples + Jumping Stars + Confetti Burst
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val center = Offset(w * 0.5f, h * 0.36f)
            val maxDiagonal = hypot(w, h)
            val portalRadius = exitProgress.value * maxDiagonal * 0.96f

            portalPath.reset()
            if (portalRadius > 0.5f) {
                portalPath.addOval(
                    Rect(
                        left = center.x - portalRadius,
                        top = center.y - portalRadius,
                        right = center.x + portalRadius,
                        bottom = center.y + portalRadius
                    )
                )
            }

            clipPath(
                path = portalPath,
                clipOp = ClipOp.Difference
            ) {
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            SplashBrandColors.VibrantMagenta,
                            SplashBrandColors.RoyalViolet,
                            SplashBrandColors.DeepNight
                        ),
                        center = center,
                        radius = maxDiagonal * 0.74f
                    )
                )

                SplashBokehOrbs.forEach { orb ->
                    val driftX = sin((orbitPhase * 2f * PI + orb.phaseOffset).toDouble()).toFloat() * w * 0.03f
                    val driftY = cos((orbitPhase * 2f * PI + orb.phaseOffset).toDouble()).toFloat() * h * 0.025f
                    val orbCenter = Offset(w * orb.xFraction + driftX, h * orb.yFraction + driftY)
                    val orbRadius = minOf(w, h) * orb.radiusFraction * (0.95f + 0.08f * pulsePhase)
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(orb.color, Color.Transparent),
                            center = orbCenter,
                            radius = orbRadius
                        ),
                        radius = orbRadius,
                        center = orbCenter
                    )
                }

                // Rotating celebratory starburst rays behind the round orbits
                val raysAlpha = (crestScale.value * 0.14f).coerceIn(0f, 0.16f)
                if (raysAlpha > 0.01f) {
                    val rayLength = maxDiagonal * 0.65f
                    rotate(degrees = orbitPhase * 360f * 0.30f, pivot = center) {
                        val rayCount = 12
                        for (i in 0 until rayCount) {
                            drawArc(
                                color = SplashBrandColors.PureWhite.copy(alpha = raysAlpha),
                                startAngle = i * (360f / rayCount),
                                sweepAngle = 11f,
                                useCenter = true,
                                topLeft = Offset(center.x - rayLength, center.y - rayLength),
                                size = Size(rayLength * 2f, rayLength * 2f)
                            )
                        }
                    }
                }

                // Expanding concentric round energy ripples (Stage 1)
                val rippleT = energyRipple.value
                for (ring in 0..2) {
                    val localT = ((rippleT * 1.25f) - ring * 0.2f).coerceIn(0f, 1f)
                    if (localT > 0.01f) {
                        val radius = minOf(w, h) * (0.12f + localT * 0.44f)
                        val alpha = (1f - localT) * 0.44f
                        drawCircle(
                            color = when (ring) {
                                0 -> SplashBrandColors.WarmGlow.copy(alpha = alpha)
                                1 -> SplashBrandColors.SkyCyan.copy(alpha = alpha)
                                else -> SplashBrandColors.CoralPop.copy(alpha = alpha)
                            },
                            radius = radius,
                            center = center,
                            style = Stroke(width = (3.5f - ring * 0.6f).dp.toPx())
                        )
                    }
                }

                // Bouncing / jumping 5-point stars scattered around the sky with parabolic jump arcs
                SplashJumpingStars.forEachIndexed { idx, spec ->
                    val cycle = (starJumpPhase * spec.speedMultiplier + spec.phaseOffset) % 1f
                    // Parabolic hop height: 0 on ground, 1 at peak
                    val hop = abs(sin(cycle * PI)).toFloat()
                    val jumpPx = hop * spec.jumpHeightDp.dp.toPx()
                    val sx = w * spec.xFraction
                    val sy = h * spec.baseYFraction - jumpPx
                    val starR = (spec.sizeDp * 0.5f).dp.toPx() * (0.85f + hop * 0.30f)
                    val spinDeg = sin(cycle * 2f * PI).toFloat() * 24f * (if (idx % 2 == 0) 1f else -1f)

                    // Tiny glowing shadow dot underneath showing how high each star jumps
                    drawOval(
                        color = spec.color.copy(alpha = (0.35f * (1f - hop * 0.65f)).coerceIn(0.08f, 0.4f)),
                        topLeft = Offset(sx - starR * (0.9f - hop * 0.35f), h * spec.baseYFraction + starR * 0.65f),
                        size = Size(starR * (1.8f - hop * 0.7f), starR * 0.42f)
                    )

                    rotate(degrees = spinDeg, pivot = Offset(sx, sy)) {
                        drawSplashFivePointStar(
                            path = starPath,
                            center = Offset(sx, sy),
                            outerRadius = starR,
                            color = spec.color.copy(alpha = 0.72f + hop * 0.28f)
                        )
                    }
                }

                // Stage 4 celebratory jumping star burst radiating outward from Bobo
                val burstT = burstProgress.value
                if (burstT in 0.01f..0.99f) {
                    val burstAlpha = ((1f - burstT) * 1.45f).coerceIn(0f, 1f)
                    val spreadBase = minOf(w, h)
                    SplashBurstParticles.forEach { p ->
                        val dist = spreadBase * p.distanceFactor * burstT * 1.65f
                        val px = center.x + cos(p.angleRad) * dist
                        val py = center.y + sin(p.angleRad) * dist - (sin(burstT * PI).toFloat() * 22.dp.toPx())
                        val r = p.sizeDp.dp.toPx() * (0.65f + 0.55f * (1f - burstT))
                        rotate(degrees = burstT * 240f, pivot = Offset(px, py)) {
                            drawSplashFivePointStar(
                                path = starPath,
                                center = Offset(px, py),
                                outerRadius = r,
                                color = p.color.copy(alpha = burstAlpha)
                            )
                        }
                    }
                }
            }

            // Glowing golden ring right on the edge of the opening iris portal
            if (exitProgress.value in 0.01f..0.96f) {
                val ringAlpha = (1f - exitProgress.value * 0.85f).coerceIn(0f, 1f)
                drawCircle(
                    color = SplashBrandColors.WarmGlow.copy(alpha = ringAlpha * 0.9f),
                    radius = portalRadius,
                    center = center,
                    style = Stroke(width = (8f * (1f - exitProgress.value * 0.5f)).dp.toPx())
                )
            }
        }

        // Layer 2: Centered True Circular Orbits (ALL 23 tabs!) + Wordmark + Marquee + Jumping Stars Row
        Column(
            modifier = Modifier
                .fillMaxSize()
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(vertical = if (windowInfo.isCompactHeight || windowInfo.isWearOs) 8.dp else 14.dp)
                .graphicsLayer {
                    alpha = exitAlpha
                    scaleX = contentScale
                    scaleY = contentScale
                },
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Spacer(modifier = Modifier.height(if (windowInfo.isCompactHeight || windowInfo.isWearOs) 2.dp else 6.dp))

            // True SQUARE container so both concentric orbits are geometrically PERFECT ROUND CIRCLES
            val stageSize = if (showDoubleRoundOrbit) outerCircleDiameter else crestSize + 24.dp
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier.size(stageSize)
            ) {
                if (showDoubleRoundOrbit && orbitReveal.value > 0.02f) {
                    val expand = orbitReveal.value.coerceAtLeast(0f)

                    // Crisp concentric circular glowing orbit tracks + a golden star hopping around the outer circle
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val c = Offset(size.width * 0.5f, size.height * 0.5f)
                        val innerPx = innerRadiusDp.toPx() * expand
                        val outerPx = outerRadiusDp.toPx() * expand
                        val trackAlpha = (expand * 0.30f).coerceIn(0f, 0.32f)

                        rotate(degrees = orbitPhase * 360f, pivot = c) {
                            drawCircle(
                                color = SplashBrandColors.WarmGlow.copy(alpha = trackAlpha),
                                radius = innerPx,
                                center = c,
                                style = Stroke(width = 1.6.dp.toPx(), pathEffect = orbitDashEffect)
                            )
                        }
                        rotate(degrees = -orbitPhase * 360f, pivot = c) {
                            drawCircle(
                                color = SplashBrandColors.SkyCyan.copy(alpha = trackAlpha),
                                radius = outerPx,
                                center = c,
                                style = Stroke(width = 1.6.dp.toPx(), pathEffect = orbitDashEffect)
                            )
                        }

                        // Golden star bouncing playfully around the outer round track
                        val hopAngle = (orbitPhase * 2f * PI).toDouble()
                        val hopBounce = abs(sin(starJumpPhase * 4f * PI)).toFloat() * 14.dp.toPx()
                        val starDist = outerPx + hopBounce
                        val sx = c.x + cos(hopAngle).toFloat() * starDist
                        val sy = c.y + sin(hopAngle).toFloat() * starDist
                        rotate(degrees = starJumpPhase * 360f, pivot = Offset(sx, sy)) {
                            drawSplashFivePointStar(
                                path = starPath,
                                center = Offset(sx, sy),
                                outerRadius = 9.5.dp.toPx(),
                                color = SplashBrandColors.WarmGlow
                            )
                        }
                    }

                    // INNER PERFECT CIRCLE — 10 Core Tabs spinning CLOCKWISE (upright illustrations!)
                    SplashInnerCircleTabs.forEachIndexed { idx, tab ->
                        val angleDeg = (idx * (360f / SplashInnerCircleTabs.size)) + (orbitPhase * 360f)
                        val angleRad = Math.toRadians(angleDeg.toDouble())
                        val hop = abs(sin((starJumpPhase * 2f * PI) + idx * 0.7f)).toFloat()
                        val bubbleScale = (0.94f + hop * 0.14f) * expand.coerceAtMost(1.06f)

                        RoundOrbitTabBubble(
                            tab = tab,
                            size = innerBubbleSize,
                            modifier = Modifier.graphicsLayer {
                                val r = innerRadiusDp.toPx() * expand
                                translationX = cos(angleRad).toFloat() * r
                                translationY = sin(angleRad).toFloat() * r
                                scaleX = bubbleScale
                                scaleY = bubbleScale
                                alpha = expand.coerceIn(0f, 1f)
                            }
                        )
                    }

                    // OUTER PERFECT CIRCLE — Remaining 13 Tabs spinning COUNTER-CLOCKWISE (upright illustrations!)
                    SplashOuterCircleTabs.forEachIndexed { idx, tab ->
                        val angleDeg = (idx * (360f / SplashOuterCircleTabs.size)) - (orbitPhase * 360f)
                        val angleRad = Math.toRadians(angleDeg.toDouble())
                        val hop = abs(sin((starJumpPhase * 2f * PI) + idx * 0.55f + 1.1f)).toFloat()
                        val bubbleScale = (0.92f + hop * 0.14f) * expand.coerceAtMost(1.06f)

                        RoundOrbitTabBubble(
                            tab = tab,
                            size = outerBubbleSize,
                            modifier = Modifier.graphicsLayer {
                                val r = outerRadiusDp.toPx() * expand
                                translationX = cos(angleRad).toFloat() * r
                                translationY = sin(angleRad).toFloat() * r
                                scaleX = bubbleScale
                                scaleY = bubbleScale
                                alpha = expand.coerceIn(0f, 1f)
                            }
                        )
                    }
                }

                // Glowing Bobo Medallion Crest in the exact center of the round orbits
                Box(
                    contentAlignment = Alignment.Center,
                    modifier = Modifier
                        .size(crestSize + 18.dp)
                        .graphicsLayer {
                            val pop = crestScale.value.coerceAtLeast(0f)
                            scaleX = pop
                            scaleY = pop
                            alpha = (pop * 1.4f).coerceIn(0f, 1f)
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val r = size.minDimension * 0.5f
                        val c = Offset(size.width * 0.5f, size.height * 0.5f)
                        val haloScale = 1f + pulsePhase * 0.08f

                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(
                                    SplashBrandColors.WarmGlow.copy(alpha = 0.56f),
                                    SplashBrandColors.CoralPop.copy(alpha = 0.18f),
                                    Color.Transparent
                                ),
                                center = c,
                                radius = r * 1.28f * haloScale
                            ),
                            radius = r * 1.28f * haloScale,
                            center = c
                        )

                        rotate(degrees = orbitPhase * 720f, pivot = c) {
                            val ringRadius = r * 0.88f
                            drawArc(
                                brush = Brush.sweepGradient(
                                    colors = listOf(
                                        SplashBrandColors.WarmGlow,
                                        SplashBrandColors.CoralPop,
                                        SplashBrandColors.SkyCyan,
                                        SplashBrandColors.MintGlow,
                                        SplashBrandColors.WarmGlow
                                    ),
                                    center = c
                                ),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = false,
                                topLeft = Offset(c.x - ringRadius, c.y - ringRadius),
                                size = Size(ringRadius * 2f, ringRadius * 2f),
                                style = Stroke(width = 5.dp.toPx(), cap = StrokeCap.Round)
                            )
                        }

                        val innerR = r * 0.79f
                        drawCircle(
                            brush = Brush.verticalGradient(
                                colors = listOf(
                                    SplashBrandColors.CrestSurfaceTop,
                                    SplashBrandColors.CrestSurfaceBottom
                                ),
                                startY = c.y - innerR,
                                endY = c.y + innerR
                            ),
                            radius = innerR,
                            center = c
                        )
                    }

                    Box(
                        modifier = Modifier
                            .size(crestSize * 0.84f)
                            .clip(CircleShape),
                        contentAlignment = Alignment.Center
                    ) {
                        BabyElephantMascot(
                            mood = mascotMood,
                            modifier = Modifier
                                .size(crestSize * 0.78f)
                                .graphicsLayer {
                                    // Playful joyful bounce synced with jumping stars
                                    val boboJump = abs(sin(starJumpPhase * 2f * PI)).toFloat()
                                    translationY = -boboJump * 6f
                                }
                        )

                        val sheen = crestSheen.value
                        if (sheen in -0.45f..1.45f) {
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val sheenX = size.width * sheen
                                drawLine(
                                    brush = Brush.linearGradient(
                                        colors = listOf(
                                            Color.Transparent,
                                            SplashBrandColors.PureWhite.copy(alpha = 0.52f),
                                            Color.Transparent
                                        ),
                                        start = Offset(sheenX - 40f, 0f),
                                        end = Offset(sheenX + 40f, 0f)
                                    ),
                                    start = Offset(sheenX - size.width * 0.25f, size.height),
                                    end = Offset(sheenX + size.width * 0.25f, 0f),
                                    strokeWidth = size.width * 0.24f
                                )
                            }
                        }
                    }
                }
            }

            // Brand Wordmark + Rainbow Ribbon + Bilingual Tagline
            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier.padding(horizontal = windowInfo.horizontalPadding)
            ) {
                val letters = remember(brandTitle) { brandTitle.toList() }
                Row(
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    letters.forEachIndexed { index, ch ->
                        val startFrac = (index.toFloat() / letters.size.coerceAtLeast(1)) * 0.55f
                        val rawT = ((wordmarkProgress.value - startFrac) / 0.45f).coerceIn(0f, 1f)
                        val elasticScale = if (rawT <= 0f) {
                            0f
                        } else {
                            1f + sin(rawT * PI.toFloat()) * 0.22f * (1f - rawT * 0.5f)
                        }
                        val riseY = (1f - rawT) * 26f
                        val letterAlpha = (rawT * 1.4f).coerceIn(0f, 1f)

                        if (ch == ' ') {
                            Spacer(modifier = Modifier.width(if (windowInfo.isSmallPhone) 8.dp else 10.dp))
                        } else {
                            Text(
                                text = ch.toString(),
                                fontFamily = FredokaFontFamily,
                                fontWeight = FontWeight.Bold,
                                fontSize = titleFontSize,
                                letterSpacing = 0.5.sp,
                                color = SplashBrandColors.PureWhite,
                                modifier = Modifier.graphicsLayer {
                                    alpha = letterAlpha
                                    translationY = riseY
                                    scaleX = elasticScale
                                    scaleY = elasticScale
                                }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))

                Canvas(
                    modifier = Modifier
                        .width(if (windowInfo.isWearOs) 110.dp else if (windowInfo.isTabletWidth || windowInfo.isTv) 260.dp else 196.dp)
                        .height(12.dp)
                ) {
                    val p = ribbonProgress.value
                    if (p > 0.01f) {
                        val endX = size.width * p
                        ribbonPath.reset()
                        ribbonPath.moveTo(0f, size.height * 0.65f)
                        ribbonPath.quadraticTo(
                            size.width * 0.5f * p,
                            -size.height * 0.15f,
                            endX,
                            size.height * 0.55f
                        )
                        drawPath(
                            path = ribbonPath,
                            brush = Brush.horizontalGradient(
                                colors = listOf(
                                    SplashBrandColors.RibbonStart,
                                    SplashBrandColors.RibbonMid,
                                    SplashBrandColors.RibbonEnd
                                )
                            ),
                            style = Stroke(width = 4.dp.toPx(), cap = StrokeCap.Round)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(5.dp))

                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.graphicsLayer {
                        val t = taglineProgress.value
                        alpha = t
                        translationY = (1f - t) * 16f
                    }
                ) {
                    Text(
                        text = taglineEn,
                        fontFamily = NunitoFontFamily,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = taglineEnSize,
                        letterSpacing = 1.2.sp,
                        color = SplashBrandColors.WarmGlow,
                        textAlign = TextAlign.Center,
                        maxLines = 1
                    )
                    if (!windowInfo.isWearOs) {
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = taglineHi,
                            fontFamily = DevanagariFontFamily,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = taglineHiSize,
                            lineHeight = taglineHiSize * 1.38f,
                            color = SplashBrandColors.SoftWhite,
                            textAlign = TextAlign.Center,
                            maxLines = 1
                        )
                    }
                }
            }

            // Sleek single auto-scrolling module label strip covering all 23 tabs
            if (showMarqueeRow) {
                SplashTabMarqueeRow(
                    tabs = SplashAllModuleTabs,
                    progress = marqueePhase,
                    pillHeight = if (windowInfo.isSmallPhone) 34.dp else 38.dp,
                    modifier = Modifier.graphicsLayer {
                        val m = marqueeReveal.value
                        alpha = m
                        translationY = (1f - m) * 18f
                    }
                )
            } else {
                Spacer(modifier = Modifier.height(2.dp))
            }

            // Joyful row of 5 jumping 5-point stars with squash-and-stretch + landing shadows
            if (!windowInfo.isWearOs) {
                Row(
                    modifier = Modifier
                        .height(44.dp)
                        .padding(bottom = if (windowInfo.isCompactHeight) 2.dp else 6.dp)
                        .graphicsLayer {
                            alpha = taglineProgress.value.coerceIn(0f, 1f)
                        },
                    horizontalArrangement = Arrangement.spacedBy(14.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val starColors = listOf(
                        SplashBrandColors.SkyCyan,
                        SplashBrandColors.MintGlow,
                        SplashBrandColors.WarmGlow,
                        SplashBrandColors.CoralPop,
                        Color(0xFFC59BFF)
                    )
                    starColors.forEachIndexed { idx, color ->
                        // Parabolic jumping bounce wave (each star jumps high one after another!)
                        val localCycle = ((starJumpPhase * 2f) - idx * 0.16f + 2f) % 1f
                        val hop = abs(sin(localCycle * PI)).toFloat()
                        val stretchY = if (hop < 0.15f) 0.78f else 0.96f + hop * 0.22f
                        val squashX = if (hop < 0.15f) 1.24f else 1.02f - hop * 0.08f
                        val jumpHeight = hop * 22f

                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .size(18.dp)
                                    .graphicsLayer {
                                        translationY = -jumpHeight
                                        scaleX = squashX
                                        scaleY = stretchY
                                        rotationZ = sin(localCycle * 2f * PI).toFloat() * 18f
                                    }
                            ) {
                                drawSplashFivePointStar(
                                    path = starPath,
                                    center = Offset(size.width * 0.5f, size.height * 0.5f),
                                    outerRadius = size.minDimension * 0.48f,
                                    color = color
                                )
                            }
                            Spacer(modifier = Modifier.height(2.dp))
                            // Landing shadow shrinks as the star jumps high
                            Canvas(modifier = Modifier.size(width = 14.dp, height = 4.dp)) {
                                drawOval(
                                    color = color.copy(alpha = (0.45f * (1f - hop * 0.65f)).coerceIn(0.1f, 0.45f)),
                                    topLeft = Offset(
                                        x = size.width * (0.15f + hop * 0.18f),
                                        y = 0f
                                    ),
                                    size = Size(
                                        width = size.width * (0.70f - hop * 0.36f),
                                        height = size.height
                                    )
                                )
                            }
                        }
                    }
                }
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }
        }
    }
}

@Composable
private fun RoundOrbitTabBubble(
    tab: SplashTabBadge,
    size: Dp,
    modifier: Modifier = Modifier
) {
    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        SplashBrandColors.PureWhite.copy(alpha = 0.96f),
                        tab.accentColor.copy(alpha = 0.28f)
                    )
                )
            )
            .border(
                width = 1.6.dp,
                color = tab.accentColor.copy(alpha = 0.90f),
                shape = CircleShape
            )
    ) {
        if (tab.illustrationKey != null) {
            CartoonIllustration(
                illustrationKey = tab.illustrationKey,
                accentColor = tab.accentColor,
                animateSubject = false,
                modifier = Modifier.size(size * 0.72f)
            )
        } else if (tab.icon != null) {
            Icon(
                imageVector = tab.icon,
                contentDescription = null,
                tint = tab.accentColor,
                modifier = Modifier.size(size * 0.56f)
            )
        }
    }
}

@Composable
private fun SplashTabMarqueeRow(
    tabs: List<SplashTabBadge>,
    progress: Float,
    pillHeight: Dp,
    modifier: Modifier = Modifier
) {
    var singleSetWidthPx by remember { mutableIntStateOf(0) }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clipToBounds(),
        contentAlignment = Alignment.CenterStart
    ) {
        Row(
            modifier = Modifier
                .wrapContentWidth(unbounded = true, align = Alignment.Start)
                .graphicsLayer {
                    val span = singleSetWidthPx.toFloat()
                    if (span > 1f) {
                        translationX = -(progress * span)
                    }
                },
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier
                    .padding(end = 8.dp)
                    .onSizeChanged { singleSetWidthPx = it.width }
            ) {
                tabs.forEach { tab ->
                    SplashModulePill(tab = tab, height = pillHeight)
                }
            }
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.padding(end = 8.dp)
            ) {
                tabs.forEach { tab ->
                    SplashModulePill(tab = tab, height = pillHeight)
                }
            }
        }
    }
}

@Composable
private fun SplashModulePill(
    tab: SplashTabBadge,
    height: Dp
) {
    val isDeva = tab.label.containsDevanagari()
    Surface(
        shape = RoundedCornerShape(50),
        color = SplashBrandColors.PureWhite.copy(alpha = 0.14f),
        border = BorderStroke(1.2.dp, tab.accentColor.copy(alpha = 0.65f)),
        shadowElevation = 0.dp
    ) {
        Row(
            modifier = Modifier
                .height(height)
                .padding(start = 5.dp, end = 11.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                contentAlignment = Alignment.Center,
                modifier = Modifier
                    .size(height - 9.dp)
                    .clip(CircleShape)
                    .background(SplashBrandColors.PureWhite.copy(alpha = 0.94f))
            ) {
                if (tab.illustrationKey != null) {
                    CartoonIllustration(
                        illustrationKey = tab.illustrationKey,
                        accentColor = tab.accentColor,
                        animateSubject = false,
                        modifier = Modifier.size((height - 9.dp) * 0.78f)
                    )
                } else if (tab.icon != null) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = null,
                        tint = tab.accentColor,
                        modifier = Modifier.size((height - 9.dp) * 0.62f)
                    )
                }
            }
            Text(
                text = tab.label,
                color = SplashBrandColors.PureWhite,
                fontFamily = if (isDeva) DevanagariFontFamily else NunitoFontFamily,
                fontWeight = FontWeight.Bold,
                fontSize = 12.sp,
                lineHeight = if (isDeva) 17.sp else 15.sp,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

private fun DrawScope.drawSplashFivePointStar(
    path: Path,
    center: Offset,
    outerRadius: Float,
    color: Color
) {
    val innerRadius = outerRadius * 0.44f
    path.reset()
    for (i in 0 until 10) {
        val r = if (i % 2 == 0) outerRadius else innerRadius
        val angle = (i * 36f - 90f) * (PI.toFloat() / 180f)
        val x = center.x + cos(angle) * r
        val y = center.y + sin(angle) * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path = path, color = color)
}
