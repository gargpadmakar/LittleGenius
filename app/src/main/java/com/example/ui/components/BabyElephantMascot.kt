package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.core.updateTransition
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.domain.model.MascotMood
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Signature Little Genius mascot: Bobo the pastel-blue 3D clay baby elephant.
 * Supports WELCOME, IDLE (breathing + blinking), HAPPY_JUMP, THINKING, WAVING,
 * CELEBRATING, ENCOURAGING, and SLEEPING states with reduced-motion and lifecycle awareness.
 */
@Composable
fun BabyElephantMascot(
    mood: MascotMood,
    modifier: Modifier = Modifier,
    onTap: (() -> Unit)? = null
) {
    val animationsActive = LocalAnimationsActive.current
    var tapBounceTrigger by remember { mutableIntStateOf(0) }

    val tapScale by animateFloatAsState(
        targetValue = if (tapBounceTrigger % 2 == 1) 1.09f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMedium
        ),
        finishedListener = {
            if (tapBounceTrigger % 2 == 1) tapBounceTrigger++
        },
        label = "elephant_tap_scale"
    )

    // Natural eye blink every ~3.4 seconds when awake
    var isBlinking by remember { mutableStateOf(false) }
    LaunchedEffect(animationsActive, mood) {
        if (!animationsActive || mood == MascotMood.SLEEPING) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(3200L)
            isBlinking = true
            delay(135L)
            isBlinking = false
        }
    }

    // Mood-driven transition
    val moodTransition = updateTransition(targetState = mood, label = "elephant_mood")
    val headTilt by moodTransition.animateFloat(
        transitionSpec = { spring(dampingRatio = Spring.DampingRatioMediumBouncy) },
        label = "head_tilt"
    ) { state ->
        when (state) {
            MascotMood.THINKING -> -8f
            MascotMood.ENCOURAGING -> 6f
            MascotMood.SLEEPING -> 5f
            else -> 0f
        }
    }

    val trunkRaise by moodTransition.animateFloat(
        transitionSpec = { spring(dampingRatio = Spring.DampingRatioMediumBouncy) },
        label = "trunk_raise"
    ) { state ->
        when (state) {
            MascotMood.CELEBRATING, MascotMood.HAPPY_JUMP -> 1f
            MascotMood.WELCOME, MascotMood.WAVING -> 0.72f
            MascotMood.THINKING -> 0.35f
            MascotMood.ENCOURAGING -> 0.2f
            MascotMood.SLEEPING -> -0.15f
            MascotMood.IDLE -> 0f
        }
    }

    // Lightweight infinite breathing/bobbing/waving loop paused in background or reduced motion
    val infinite = rememberInfiniteTransition(label = "elephant_ambient")
    val breathe by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = if (mood == MascotMood.SLEEPING) 2600 else 1800,
                    easing = FastOutSlowInEasing
                ),
                repeatMode = RepeatMode.Reverse
            ),
            label = "breathe"
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    val needsWave = animationsActive && (
        mood == MascotMood.WELCOME ||
            mood == MascotMood.WAVING ||
            mood == MascotMood.CELEBRATING ||
            mood == MascotMood.HAPPY_JUMP
        )
    val wavePhase by if (needsWave) {
        infinite.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(680, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "wave"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val jumpProgress by if (animationsActive && (mood == MascotMood.HAPPY_JUMP || mood == MascotMood.CELEBRATING)) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 900
                    0f at 0
                    1f at 420 using FastOutSlowInEasing
                    0f at 900
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "jump"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val sleepBubblePhase by if (animationsActive && mood == MascotMood.SLEEPING) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "sleep_z"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val clickableModifier = if (onTap != null) {
        Modifier.clickable(
            interactionSource = remember { MutableInteractionSource() },
            indication = null
        ) {
            tapBounceTrigger++
            onTap()
        }
    } else {
        Modifier
    }

    val reusableEyePath = remember { Path() }
    val reusableSmilePath = remember { Path() }
    val reusableTrunkPath = remember { Path() }
    val reusableStarPath = remember { Path() }

    Box(
        modifier = modifier
            .semantics { contentDescription = "Bobo the friendly baby elephant mascot" }
            .then(clickableModifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f
            val baseR = minOf(w, h) * 0.31f * tapScale
            val jumpLift = jumpProgress * baseR * 0.24f
            val breatheLift = (breathe - 0.5f) * baseR * 0.04f
            val cy = h * 0.56f - jumpLift + breatheLift

            // Soft Montessori floor shadow
            val shadowScale = (1f - jumpProgress * 0.22f).coerceIn(0.6f, 1f)
            drawOval(
                color = IllustrationInk.copy(alpha = 0.09f),
                topLeft = Offset(cx - baseR * 0.92f * shadowScale, h * 0.86f),
                size = Size(baseR * 1.84f * shadowScale, baseR * 0.28f * shadowScale)
            )

            // Pudgy little body (3D clay shading)
            val bodyCenter = Offset(cx, cy + baseR * 0.42f)
            drawOval(
                brush = Brush.radialGradient(
                    colors = listOf(ElephantBlueHighlight, ElephantBlueBody, ElephantBlueShadow),
                    center = Offset(bodyCenter.x - baseR * 0.22f, bodyCenter.y - baseR * 0.25f),
                    radius = baseR * 1.15f
                ),
                topLeft = Offset(cx - baseR * 0.68f, cy + baseR * 0.04f),
                size = Size(baseR * 1.36f, baseR * 0.96f)
            )

            // Soft cream-peach tummy patch
            drawOval(
                color = SoftPeach.copy(alpha = 0.52f),
                topLeft = Offset(cx - baseR * 0.36f, cy + baseR * 0.28f),
                size = Size(baseR * 0.72f, baseR * 0.54f)
            )

            // Cute little front feet
            for (side in MascotFootSides) {
                val footX = cx + baseR * side
                val footY = cy + baseR * 0.84f
                drawOval(
                    brush = Brush.radialGradient(
                        colors = listOf(ElephantBlueHighlight, ElephantBlueBody, ElephantBlueShadow),
                        center = Offset(footX - baseR * 0.08f, footY - baseR * 0.08f),
                        radius = baseR * 0.35f
                    ),
                    topLeft = Offset(footX - baseR * 0.24f, footY - baseR * 0.16f),
                    size = Size(baseR * 0.48f, baseR * 0.34f)
                )
                // Little clay toenail arcs
                drawCircle(
                    color = IllustrationCream.copy(alpha = 0.78f),
                    radius = baseR * 0.055f,
                    center = Offset(footX - baseR * 0.08f, footY + baseR * 0.07f)
                )
                drawCircle(
                    color = IllustrationCream.copy(alpha = 0.78f),
                    radius = baseR * 0.055f,
                    center = Offset(footX + baseR * 0.08f, footY + baseR * 0.07f)
                )
            }

            // Head + Ears group with expressive tilt
            val headCenter = Offset(cx, cy - baseR * 0.14f)
            rotate(degrees = headTilt, pivot = headCenter) {
                val earFlap = when (mood) {
                    MascotMood.WELCOME, MascotMood.WAVING, MascotMood.CELEBRATING, MascotMood.HAPPY_JUMP ->
                        wavePhase * 9f
                    else -> (breathe - 0.5f) * 3f
                }

                // Left & Right rounded ears
                for (dir in MascotLeftRightDirs) {
                    val earCenter = Offset(
                        headCenter.x + dir * baseR * 0.76f,
                        headCenter.y - baseR * 0.04f
                    )
                    rotate(degrees = dir * (10f + earFlap), pivot = earCenter) {
                        drawOval(
                            brush = Brush.radialGradient(
                                colors = listOf(ElephantBlueHighlight, ElephantBlueBody, ElephantBlueShadow),
                                center = Offset(earCenter.x - dir * baseR * 0.12f, earCenter.y - baseR * 0.14f),
                                radius = baseR * 0.75f
                            ),
                            topLeft = Offset(earCenter.x - baseR * 0.42f, earCenter.y - baseR * 0.46f),
                            size = Size(baseR * 0.84f, baseR * 0.92f)
                        )
                        drawOval(
                            color = ElephantEarInner,
                            topLeft = Offset(earCenter.x - baseR * 0.25f, earCenter.y - baseR * 0.28f),
                            size = Size(baseR * 0.50f, baseR * 0.56f)
                        )
                    }
                }

                // Rounded Baby Elephant Head (3D clay sphere)
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(ElephantBlueHighlight, ElephantBlueBody, ElephantBlueShadow),
                        center = Offset(headCenter.x - baseR * 0.24f, headCenter.y - baseR * 0.28f),
                        radius = baseR * 0.95f
                    ),
                    radius = baseR * 0.68f,
                    center = headCenter
                )

                // Rosy cheeks
                drawCircle(
                    color = ElephantCheek.copy(alpha = 0.55f),
                    radius = baseR * 0.13f,
                    center = Offset(headCenter.x - baseR * 0.37f, headCenter.y + baseR * 0.12f)
                )
                drawCircle(
                    color = ElephantCheek.copy(alpha = 0.55f),
                    radius = baseR * 0.13f,
                    center = Offset(headCenter.x + baseR * 0.37f, headCenter.y + baseR * 0.12f)
                )

                // Big Expressive Eyes
                val eyeSpread = baseR * 0.27f
                val eyeY = headCenter.y - baseR * 0.08f
                when {
                    mood == MascotMood.SLEEPING -> {
                        for (dir in MascotLeftRightDirs) {
                            val ex = headCenter.x + dir * eyeSpread
                            reusableEyePath.reset()
                            reusableEyePath.moveTo(ex - baseR * 0.11f, eyeY)
                            reusableEyePath.quadraticTo(ex, eyeY + baseR * 0.1f, ex + baseR * 0.11f, eyeY)
                            drawPath(
                                reusableEyePath,
                                color = IllustrationInk,
                                style = Stroke(width = baseR * 0.055f, cap = StrokeCap.Round)
                            )
                        }
                    }
                    isBlinking -> {
                        for (dir in MascotLeftRightDirs) {
                            val ex = headCenter.x + dir * eyeSpread
                            drawLine(
                                color = IllustrationInk,
                                start = Offset(ex - baseR * 0.10f, eyeY),
                                end = Offset(ex + baseR * 0.10f, eyeY),
                                strokeWidth = baseR * 0.055f,
                                cap = StrokeCap.Round
                            )
                        }
                    }
                    mood == MascotMood.CELEBRATING -> {
                        for (dir in MascotLeftRightDirs) {
                            val ex = headCenter.x + dir * eyeSpread
                            reusableEyePath.reset()
                            reusableEyePath.moveTo(ex - baseR * 0.11f, eyeY + baseR * 0.03f)
                            reusableEyePath.quadraticTo(ex, eyeY - baseR * 0.11f, ex + baseR * 0.11f, eyeY + baseR * 0.03f)
                            drawPath(
                                reusableEyePath,
                                color = IllustrationInk,
                                style = Stroke(width = baseR * 0.06f, cap = StrokeCap.Round)
                            )
                        }
                    }
                    else -> {
                        for (dir in MascotLeftRightDirs) {
                            val ex = headCenter.x + dir * eyeSpread
                            drawCircle(Color.White, radius = baseR * 0.135f, center = Offset(ex, eyeY))
                            drawCircle(IllustrationInk, radius = baseR * 0.095f, center = Offset(ex, eyeY))
                            drawCircle(
                                Color.White,
                                radius = baseR * 0.038f,
                                center = Offset(ex - baseR * 0.03f, eyeY - baseR * 0.035f)
                            )
                        }
                    }
                }

                // Thinking little eyebrow cue
                if (mood == MascotMood.THINKING) {
                    drawLine(
                        color = IllustrationInk.copy(alpha = 0.7f),
                        start = Offset(headCenter.x + eyeSpread - baseR * 0.1f, eyeY - baseR * 0.22f),
                        end = Offset(headCenter.x + eyeSpread + baseR * 0.1f, eyeY - baseR * 0.26f),
                        strokeWidth = baseR * 0.045f,
                        cap = StrokeCap.Round
                    )
                }

                // Friendly Smile under cheeks
                reusableSmilePath.reset()
                reusableSmilePath.moveTo(headCenter.x - baseR * 0.2f, headCenter.y + baseR * 0.21f)
                reusableSmilePath.quadraticTo(
                    headCenter.x,
                    headCenter.y + baseR * (if (mood == MascotMood.CELEBRATING || mood == MascotMood.HAPPY_JUMP) 0.36f else 0.31f),
                    headCenter.x + baseR * 0.2f,
                    headCenter.y + baseR * 0.21f
                )
                drawPath(
                    reusableSmilePath,
                    color = IllustrationInk,
                    style = Stroke(width = baseR * 0.045f, cap = StrokeCap.Round)
                )

                // Articulated Cute Curved Baby Trunk
                val trunkWaveX = when (mood) {
                    MascotMood.WELCOME, MascotMood.WAVING, MascotMood.CELEBRATING -> wavePhase * baseR * 0.2f
                    else -> (breathe - 0.5f) * baseR * 0.06f
                }
                val trunkTipY = headCenter.y + baseR * (0.38f - trunkRaise * 0.58f)
                val trunkTipX = headCenter.x + baseR * (0.18f + trunkRaise * 0.18f) + trunkWaveX

                reusableTrunkPath.reset()
                reusableTrunkPath.moveTo(headCenter.x, headCenter.y + baseR * 0.11f)
                reusableTrunkPath.cubicTo(
                    headCenter.x + baseR * 0.04f,
                    headCenter.y + baseR * 0.36f,
                    trunkTipX + baseR * 0.12f,
                    trunkTipY + baseR * 0.18f,
                    trunkTipX,
                    trunkTipY
                )
                drawPath(
                    reusableTrunkPath,
                    color = ElephantBlueShadow,
                    style = Stroke(width = baseR * 0.23f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawPath(
                    reusableTrunkPath,
                    color = ElephantBlueBody,
                    style = Stroke(width = baseR * 0.19f, cap = StrokeCap.Round, join = StrokeJoin.Round)
                )
                drawCircle(
                    color = ElephantEarInner,
                    radius = baseR * 0.075f,
                    center = Offset(trunkTipX, trunkTipY)
                )
            }

            // Mood Accents: Celebrating Sparkles, Thinking Dot, or Sleeping Zzz
            if (mood == MascotMood.CELEBRATING || mood == MascotMood.HAPPY_JUMP) {
                drawTinyStar(reusableStarPath, Offset(cx - baseR * 1.1f, cy - baseR * 0.8f), baseR * 0.15f, HoneyGold)
                drawTinyStar(reusableStarPath, Offset(cx + baseR * 1.12f, cy - baseR * 0.72f), baseR * 0.13f, RoseBerryAccent)
                drawTinyStar(reusableStarPath, Offset(cx + baseR * 0.88f, cy - baseR * 1.05f), baseR * 0.11f, MintAccent)
            } else if (mood == MascotMood.THINKING) {
                val pulse = 0.85f + breathe * 0.25f
                drawCircle(SoftYellow, baseR * 0.08f * pulse, Offset(cx + baseR * 0.92f, cy - baseR * 0.65f))
                drawCircle(SoftYellow, baseR * 0.12f * pulse, Offset(cx + baseR * 1.08f, cy - baseR * 0.88f))
            } else if (mood == MascotMood.SLEEPING) {
                val lift = sleepBubblePhase * baseR * 0.45f
                val alpha = (1f - sleepBubblePhase).coerceIn(0f, 1f)
                drawCircle(
                    color = LavenderAccent.copy(alpha = alpha * 0.55f),
                    radius = baseR * 0.09f,
                    center = Offset(cx + baseR * 0.75f, cy - baseR * 0.55f - lift)
                )
                drawCircle(
                    color = SkyBlueAccent.copy(alpha = alpha * 0.45f),
                    radius = baseR * 0.06f,
                    center = Offset(cx + baseR * 0.94f, cy - baseR * 0.72f - lift)
                )
            }
        }
    }
}

private val MascotFootSides = floatArrayOf(-0.34f, 0.34f)
private val MascotLeftRightDirs = floatArrayOf(-1f, 1f)

private fun DrawScope.drawTinyStar(path: Path, center: Offset, radius: Float, color: Color) {
    path.reset()
    for (i in 0 until 10) {
        val angle = -PI / 2.0 + i * (PI / 5.0)
        val r = if (i % 2 == 0) radius else radius * 0.45f
        val x = center.x + cos(angle).toFloat() * r
        val y = center.y + sin(angle).toFloat() * r
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, color = color)
}
