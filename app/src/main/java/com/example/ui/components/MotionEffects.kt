package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.unit.dp
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val WaveOffsets = floatArrayOf(0f, 1.3f, 2.6f, 3.8f)

/**
 * Animated sound-wave bars synchronized with AudioEngine.isSpeaking.
 */
@Composable
fun SoundWaveIndicator(
    isPlaying: Boolean,
    color: Color,
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    val infinite = rememberInfiniteTransition(label = "sound_wave")
    val phase by if (isPlaying && animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = (2f * PI).toFloat(),
            animationSpec = infiniteRepeatable(
                animation = tween(720, easing = LinearEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "wave_phase"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    Row(
        modifier = modifier.height(22.dp),
        horizontalArrangement = Arrangement.spacedBy(3.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        for (offset in WaveOffsets) {
            val factor = if (isPlaying && animationsActive) {
                0.35f + 0.65f * ((sin(phase + offset) + 1f) * 0.5f)
            } else if (isPlaying) {
                0.85f
            } else {
                0.28f
            }
            Surface(
                shape = RoundedCornerShape(50),
                color = color,
                modifier = Modifier
                    .width(4.dp)
                    .height((20f * factor).dp)
            ) {}
        }
    }
}

/**
 * Lightweight Montessori confetti & upward floating stars burst shown on correct game answers or rewards.
 */
@Composable
fun ConfettiAndStarsBurst(
    active: Boolean,
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    if (!active || !animationsActive) return

    val colors = AppTheme.colors
    val progress = remember { androidx.compose.animation.core.Animatable(0f) }
    LaunchedEffect(active) {
        progress.snapTo(0f)
        progress.animateTo(
            targetValue = 1f,
            animationSpec = tween(durationMillis = 1300, easing = FastOutSlowInEasing)
        )
    }

    val p = progress.value
    if (p <= 0f || p >= 1f) return

    val particles = remember(colors) {
        listOf(
            Triple(0.16f, -0.35f, colors.highlight),
            Triple(0.28f, -0.55f, colors.berry),
            Triple(0.42f, -0.42f, colors.info),
            Triple(0.55f, -0.62f, colors.tertiary),
            Triple(0.70f, -0.46f, colors.primary),
            Triple(0.84f, -0.38f, colors.secondary),
            Triple(0.35f, -0.28f, colors.highlight),
            Triple(0.64f, -0.32f, colors.highlight)
        )
    }

    val starPath = remember { Path() }

    Box(modifier = modifier) {
        Canvas(modifier = Modifier.matchParentSize()) {
            val w = size.width
            val h = size.height
            val alpha = (1f - p).coerceIn(0f, 1f)

            particles.forEachIndexed { idx, (xFrac, dyFrac, color) ->
                val x = w * xFrac + sin(p * 8f + idx) * 14f
                val y = h * 0.72f + h * dyFrac * p
                if (idx % 2 == 0) {
                    starPath.reset()
                    val r = 13f * (0.7f + (1f - p) * 0.4f)
                    for (k in 0 until 10) {
                        val a = -PI / 2.0 + k * (PI / 5.0)
                        val rad = if (k % 2 == 0) r else r * 0.45f
                        val px = x + cos(a).toFloat() * rad
                        val py = y + sin(a).toFloat() * rad
                        if (k == 0) starPath.moveTo(px, py) else starPath.lineTo(px, py)
                    }
                    starPath.close()
                    drawPath(starPath, color = color.copy(alpha = alpha))
                } else {
                    drawCircle(
                        color = color.copy(alpha = alpha),
                        radius = 8.5f,
                        center = Offset(x, y)
                    )
                }
            }
        }
    }
}
