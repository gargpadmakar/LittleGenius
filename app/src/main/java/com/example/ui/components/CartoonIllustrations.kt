package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.keyframes
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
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
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.sp
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

private val HopMotionKeys = setOf("rabbit", "apple", "mango")

private val TextHeroKeys = setOf("english_abcd_hero", "hindi_varnamala_hero", "first_words_hero")

/**
 * Unified Soft 3D Clay Illustration System for Little Genius.
 * Includes built-in subject motion (flying birds, hopping rabbits, swimming fish,
 * flapping butterflies, swaying plants, bouncing fruits) and tap-bounce feedback.
 * Uses a fast zero-overhead static Canvas branch for dense grids when animateSubject = false.
 */
@Composable
fun CartoonIllustration(
    illustrationKey: String,
    accentColor: Color,
    modifier: Modifier = Modifier,
    swatchColor: Color? = null,
    animateSubject: Boolean = true,
    tapPulseTrigger: Int = 0
) {
    val needsTextMeasurer = illustrationKey in TextHeroKeys
    val textMeasurer = if (needsTextMeasurer) rememberTextMeasurer() else null
    if (!animateSubject && tapPulseTrigger == 0) {
        val resolvedSwatch = swatchColor ?: accentColor
        Canvas(modifier = modifier) {
            drawCartoonSubject(
                illustrationKey = illustrationKey,
                animatedAccent = accentColor,
                animatedSwatch = resolvedSwatch,
                swatchColor = swatchColor,
                animationsActive = false,
                phase = 0.5f,
                textMeasurer = textMeasurer
            )
        }
        return
    }

    val animationsActive = LocalAnimationsActive.current && animateSubject
    val animatedSwatch by if (animateSubject) {
        animateColorAsState(
            targetValue = swatchColor ?: accentColor,
            animationSpec = tween(durationMillis = 360),
            label = "swatch_transition"
        )
    } else {
        remember(swatchColor, accentColor) { mutableStateOf(swatchColor ?: accentColor) }
    }
    val animatedAccent by if (animateSubject) {
        animateColorAsState(
            targetValue = accentColor,
            animationSpec = tween(durationMillis = 360),
            label = "accent_transition"
        )
    } else {
        remember(accentColor) { mutableStateOf(accentColor) }
    }

    // Entry pop scale whenever illustrationKey changes
    var entered by remember(illustrationKey, animateSubject) { mutableStateOf(!animateSubject) }
    if (animateSubject) {
        LaunchedEffect(illustrationKey) {
            entered = true
        }
    }
    val entryScale by if (animateSubject) {
        animateFloatAsState(
            targetValue = if (entered) 1f else 0.72f,
            animationSpec = spring(
                dampingRatio = Spring.DampingRatioMediumBouncy,
                stiffness = Spring.StiffnessMediumLow
            ),
            label = "illustration_entry"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    // Tap reaction pulse
    var pulseState by remember { mutableStateOf(false) }
    LaunchedEffect(tapPulseTrigger) {
        if (tapPulseTrigger > 0) {
            pulseState = true
            kotlinx.coroutines.delay(190L)
            pulseState = false
        }
    }
    val tapScale by if (tapPulseTrigger > 0 || pulseState) {
        animateFloatAsState(
            targetValue = if (pulseState) 1.12f else 1f,
            animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
            label = "illustration_tap"
        )
    } else {
        remember { mutableFloatStateOf(1f) }
    }

    val phase by if (animationsActive) {
        val infinite = rememberInfiniteTransition(label = "subject_motion")
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(durationMillis = 1900, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "subject_phase"
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    val hopValue by if (animationsActive && illustrationKey in HopMotionKeys) {
        val hopInfinite = rememberInfiniteTransition(label = "hop_motion_transition")
        hopInfinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = keyframes {
                    durationMillis = 1600
                    0f at 0
                    1f at 420 using FastOutSlowInEasing
                    0f at 860
                    0f at 1600
                },
                repeatMode = RepeatMode.Restart
            ),
            label = "hop_motion"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val translateY = if (!animationsActive) 0f else when (illustrationKey) {
        "rabbit" -> -hopValue * 16f
        "apple", "mango" -> -hopValue * 8f
        "bird", "parrot", "peacock", "duck", "owl", "kite" -> (phase - 0.5f) * 14f
        else -> 0f
    }
    val translateX = if (!animationsActive) 0f else when (illustrationKey) {
        "fish" -> (phase - 0.5f) * 18f
        else -> 0f
    }
    val rotationDeg = if (!animationsActive) 0f else when (illustrationKey) {
        "banana", "gamla", "tree", "flower" -> (phase - 0.5f) * 8f
        "elephant" -> (phase - 0.5f) * 5f
        else -> 0f
    }

    Box(
        modifier = modifier.graphicsLayer {
            scaleX = entryScale * tapScale
            scaleY = entryScale * tapScale
            translationX = translateX
            translationY = translateY
            rotationZ = rotationDeg
        }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            drawCartoonSubject(
                illustrationKey = illustrationKey,
                animatedAccent = animatedAccent,
                animatedSwatch = animatedSwatch,
                swatchColor = swatchColor,
                animationsActive = animationsActive,
                phase = phase,
                textMeasurer = textMeasurer
            )
        }
    }
}

private fun DrawScope.drawCartoonSubject(
    illustrationKey: String,
    animatedAccent: Color,
    animatedSwatch: Color,
    swatchColor: Color?,
    animationsActive: Boolean,
    phase: Float,
    textMeasurer: TextMeasurer?
) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val r = minOf(w, h) * 0.39f

            // Soft Montessori pastel clay backdrop & gentle floor shadow
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        animatedAccent.copy(alpha = 0.22f),
                        animatedAccent.copy(alpha = 0.05f),
                        Color.Transparent
                    ),
                    center = Offset(cx, cy),
                    radius = minOf(w, h) * 0.48f
                ),
                radius = minOf(w, h) * 0.48f,
                center = Offset(cx, cy)
            )
            drawOval(
                color = IllustrationInk.copy(alpha = 0.07f),
                topLeft = Offset(cx - r * 0.65f, cy + r * 0.86f),
                size = Size(r * 1.3f, r * 0.22f)
            )

            when (illustrationKey) {
                "apple" -> drawApple(cx, cy, r)
                "mango" -> drawMango(cx, cy, r)
                "banana" -> drawBanana(cx, cy, r)
                "orange" -> drawOrange(cx, cy, r)
                "grapes" -> drawGrapes(cx, cy, r)
                "watermelon" -> drawWatermelon(cx, cy, r)
                "carrot" -> drawCarrot(cx, cy, r)
                "tomato" -> drawTomato(cx, cy, r)
                "peas" -> drawPeas(cx, cy, r)
                "potato" -> drawPotato(cx, cy, r)
                "anar" -> drawPomegranate(cx, cy, r)
                "imli" -> drawTamarind(cx, cy, r)
                "eekh" -> drawSugarcane(cx, cy, r)

                "ball" -> drawBall(cx, cy, r)
                "sun" -> drawSun(cx, cy, r, phase)
                "star", "shape_star" -> drawStarShape(cx, cy, r, if (swatchColor != null) animatedSwatch else HoneyGold)
                "shape_circle" -> drawShapeCircle(cx, cy, r, if (swatchColor != null) animatedSwatch else RoseBerryAccent)
                "shape_square" -> drawShapeSquare(cx, cy, r, if (swatchColor != null) animatedSwatch else SkyBlueAccent)
                "shape_triangle" -> drawShapeTriangle(cx, cy, r, if (swatchColor != null) animatedSwatch else MintAccent)
                "shape_rectangle" -> drawShapeRectangle(cx, cy, r, if (swatchColor != null) animatedSwatch else LavenderAccent)
                "hexagon" -> drawHexagon(cx, cy, r, animatedAccent)
                "color_splash" -> drawColorSplash(cx, cy, r, animatedSwatch)

                "house" -> drawHouse(cx, cy, r)
                "umbrella" -> drawUmbrella(cx, cy, r)
                "kite" -> drawKite(cx, cy, r)
                "ice_cream" -> drawIceCream(cx, cy, r)
                "fish" -> drawFish(cx, cy, r)
                "flower" -> drawFlower(cx, cy, r)
                "butterfly" -> drawButterfly(cx, cy, r, flap = if (animationsActive) 0.72f + phase * 0.28f else 1f)
                "tree" -> drawTree(cx, cy, r)
                "jug", "pot" -> drawJug(cx, cy, r, animatedAccent)
                "ship" -> drawShip(cx, cy, r)
                "flag" -> drawFlag(cx, cy, r)
                "watch" -> drawWatch(cx, cy, r)
                "xylophone" -> drawXylophone(cx, cy, r)
                "van" -> drawVan(cx, cy, r)
                "crown" -> drawCrown(cx, cy, r)
                "book" -> drawBook(cx, cy, r)
                "gamla" -> drawFlowerPot(cx, cy, r, sway = (phase - 0.5f) * 10f)
                "spoon" -> drawSpoon(cx, cy, r)
                "damru", "dholak" -> drawDrum(cx, cy, r)

                "lion" -> drawLion(cx, cy, r)
                "elephant" -> drawClayElephant(cx, cy, r, trunkSwing = (phase - 0.5f) * r * 0.16f)
                "tiger" -> drawTiger(cx, cy, r)
                "cat" -> drawCat(cx, cy, r)
                "dog" -> drawDog(cx, cy, r)
                "cow" -> drawCow(cx, cy, r)
                "monkey" -> drawMonkey(cx, cy, r)
                "rabbit" -> drawRabbit(cx, cy, r)
                "parrot" -> drawBird(cx, cy, r, MintAccent, RoseBerryAccent, wingLift = (phase - 0.5f) * 14f)
                "peacock" -> drawPeacock(cx, cy, r)
                "duck" -> drawDuck(cx, cy, r)
                "owl" -> drawOwl(cx, cy, r)
                "bird" -> drawBird(cx, cy, r, SkyBlueAccent, SoftYellow, wingLift = (phase - 0.5f) * 16f)
                "goat" -> drawCow(cx, cy, r, furColor = Color(0xFFF3EAE0), spotColor = Color(0xFFB59A82))
                "bear" -> drawBear(cx, cy, r)
                "yak" -> drawBear(cx, cy, r, fur = Color(0xFF6A4E42))
                "zebra" -> drawZebra(cx, cy, r)
                "nest" -> drawNest(cx, cy, r)
                "queen" -> drawCrown(cx, cy, r)
                "body_hero" -> drawBodyHero(cx, cy, r)
                "math_blocks" -> drawMathBlocks(cx, cy, r)
                "english_abcd_hero" -> textMeasurer?.let { drawEnglishAbcdHero(cx, cy, r, it) }
                "hindi_varnamala_hero" -> textMeasurer?.let { drawHindiVarnamalaHero(cx, cy, r, it) }
                "first_words_hero" -> textMeasurer?.let { drawFirstWordsHero(cx, cy, r, it) }

                else -> {
                    if (!drawExtendedIllustration(illustrationKey, cx, cy, r, animatedAccent, phase)) {
                        drawStarShape(cx, cy, r * 0.9f, animatedAccent)
                    }
                }
            }
}

private fun clayBrush(base: Color, cx: Float, cy: Float, r: Float): Brush =
    Brush.radialGradient(
        colors = listOf(
            lerp(base, Color.White, 0.35f),
            base,
            lerp(base, IllustrationInk, 0.18f)
        ),
        center = Offset(cx - r * 0.32f, cy - r * 0.34f),
        radius = r * 1.45f
    )

private fun DrawScope.drawCuteEyesAndSmile(
    cx: Float,
    cy: Float,
    spread: Float,
    eyeR: Float,
    smileColor: Color = IllustrationInk
) {
    drawCircle(IllustrationInk, radius = eyeR, center = Offset(cx - spread, cy))
    drawCircle(IllustrationInk, radius = eyeR, center = Offset(cx + spread, cy))
    drawCircle(Color.White, radius = eyeR * 0.36f, center = Offset(cx - spread - eyeR * 0.25f, cy - eyeR * 0.25f))
    drawCircle(Color.White, radius = eyeR * 0.36f, center = Offset(cx + spread - eyeR * 0.25f, cy - eyeR * 0.25f))
    drawCircle(Color(0xFFFF96AB).copy(alpha = 0.55f), radius = eyeR * 1.15f, center = Offset(cx - spread * 1.45f, cy + eyeR * 1.35f))
    drawCircle(Color(0xFFFF96AB).copy(alpha = 0.55f), radius = eyeR * 1.15f, center = Offset(cx + spread * 1.45f, cy + eyeR * 1.35f))
    val path = Path().apply {
        moveTo(cx - spread * 0.55f, cy + eyeR * 1.3f)
        quadraticTo(cx, cy + eyeR * 2.4f, cx + spread * 0.55f, cy + eyeR * 1.3f)
    }
    drawPath(path, color = smileColor, style = Stroke(width = eyeR * 0.55f, cap = StrokeCap.Round))
}

private fun DrawScope.drawApple(cx: Float, cy: Float, r: Float) {
    val appleRed = Color(0xFFE94B5A)
    drawCircle(clayBrush(appleRed, cx - r * 0.16f, cy + r * 0.12f, r), radius = r * 0.78f, center = Offset(cx - r * 0.16f, cy + r * 0.12f))
    drawCircle(clayBrush(appleRed, cx + r * 0.16f, cy + r * 0.12f, r), radius = r * 0.78f, center = Offset(cx + r * 0.16f, cy + r * 0.12f))
    drawCircle(Color.White.copy(alpha = 0.36f), radius = r * 0.2f, center = Offset(cx - r * 0.42f, cy - r * 0.18f))
    drawLine(Color(0xFF7B5443), Offset(cx, cy - r * 0.55f), Offset(cx + r * 0.12f, cy - r * 0.98f), strokeWidth = r * 0.13f, cap = StrokeCap.Round)
    val leaf = Path().apply {
        moveTo(cx + r * 0.08f, cy - r * 0.78f)
        quadraticTo(cx + r * 0.65f, cy - r * 1.05f, cx + r * 0.62f, cy - r * 0.58f)
        quadraticTo(cx + r * 0.35f, cy - r * 0.55f, cx + r * 0.08f, cy - r * 0.78f)
    }
    drawPath(leaf, brush = clayBrush(MintAccent, cx + r * 0.35f, cy - r * 0.78f, r * 0.45f))
    drawCuteEyesAndSmile(cx, cy + r * 0.1f, r * 0.26f, r * 0.08f)
}

private fun DrawScope.drawMango(cx: Float, cy: Float, r: Float) {
    val body = Path().apply {
        moveTo(cx + r * 0.2f, cy - r * 0.8f)
        cubicTo(cx + r * 1.0f, cy - r * 0.4f, cx + r * 0.65f, cy + r * 0.95f, cx - r * 0.15f, cy + r * 0.85f)
        cubicTo(cx - r * 0.85f, cy + r * 0.75f, cx - r * 0.75f, cy - r * 0.65f, cx + r * 0.2f, cy - r * 0.8f)
    }
    drawPath(body, brush = clayBrush(Color(0xFFFFBE3B), cx, cy, r))
    drawCircle(Color.White.copy(alpha = 0.38f), r * 0.18f, Offset(cx - r * 0.28f, cy - r * 0.22f))
    val leaf = Path().apply {
        moveTo(cx + r * 0.15f, cy - r * 0.78f)
        quadraticTo(cx + r * 0.68f, cy - r * 1.08f, cx + r * 0.62f, cy - r * 0.64f)
        close()
    }
    drawPath(leaf, color = MintAccent)
    drawCuteEyesAndSmile(cx, cy + r * 0.05f, r * 0.24f, r * 0.08f)
}

private fun DrawScope.drawBanana(cx: Float, cy: Float, r: Float) {
    val path = Path().apply {
        moveTo(cx - r * 0.75f, cy - r * 0.45f)
        quadraticTo(cx - r * 0.15f, cy + r * 1.05f, cx + r * 0.85f, cy + r * 0.15f)
        quadraticTo(cx + r * 0.15f, cy + r * 0.45f, cx - r * 0.52f, cy - r * 0.65f)
        close()
    }
    drawPath(path, brush = clayBrush(Color(0xFFFFDC5E), cx, cy, r))
    drawPath(path, color = Color(0xFFE09F1F).copy(alpha = 0.6f), style = Stroke(width = r * 0.06f, join = StrokeJoin.Round))
    drawCircle(Color(0xFF7B5443), r * 0.08f, Offset(cx - r * 0.65f, cy - r * 0.58f))
}

private fun DrawScope.drawOrange(cx: Float, cy: Float, r: Float) {
    val col = Color(0xFFFF8E42)
    drawCircle(clayBrush(col, cx, cy + r * 0.08f, r), radius = r * 0.82f, center = Offset(cx, cy + r * 0.08f))
    drawCircle(Color.White.copy(alpha = 0.35f), radius = r * 0.2f, center = Offset(cx - r * 0.34f, cy - r * 0.24f))
    val leaf = Path().apply {
        moveTo(cx, cy - r * 0.7f)
        quadraticTo(cx + r * 0.52f, cy - r * 1.05f, cx + r * 0.5f, cy - r * 0.56f)
        close()
    }
    drawPath(leaf, color = MintAccent)
    drawCuteEyesAndSmile(cx, cy + r * 0.08f, r * 0.25f, r * 0.08f)
}

private fun DrawScope.drawGrapes(cx: Float, cy: Float, r: Float) {
    val purple = Color(0xFF915CC4)
    val centers = listOf(
        Offset(cx - r * 0.36f, cy - r * 0.35f),
        Offset(cx, cy - r * 0.35f),
        Offset(cx + r * 0.36f, cy - r * 0.35f),
        Offset(cx - r * 0.22f, cy),
        Offset(cx + r * 0.22f, cy),
        Offset(cx, cy + r * 0.35f),
        Offset(cx, cy + r * 0.68f)
    )
    drawLine(Color(0xFF7B5443), Offset(cx, cy - r * 0.55f), Offset(cx, cy - r * 0.92f), strokeWidth = r * 0.1f, cap = StrokeCap.Round)
    centers.forEach { offset ->
        drawCircle(clayBrush(purple, offset.x, offset.y, r * 0.35f), radius = r * 0.24f, center = offset)
        drawCircle(Color.White.copy(alpha = 0.36f), radius = r * 0.065f, center = Offset(offset.x - r * 0.07f, offset.y - r * 0.07f))
    }
}

private fun DrawScope.drawWatermelon(cx: Float, cy: Float, r: Float) {
    drawArc(
        color = MintAccent,
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.95f, cy - r * 0.45f),
        size = Size(r * 1.9f, r * 1.6f)
    )
    drawArc(
        brush = clayBrush(Color(0xFFEF5B6C), cx, cy, r),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.8f, cy - r * 0.35f),
        size = Size(r * 1.6f, r * 1.32f)
    )
    listOf(Offset(-0.32f, 0.15f), Offset(0f, 0.28f), Offset(0.32f, 0.15f), Offset(-0.15f, 0.45f), Offset(0.18f, 0.45f)).forEach {
        drawCircle(IllustrationInk, r * 0.055f, Offset(cx + r * it.x, cy + r * it.y))
    }
}

private fun DrawScope.drawCarrot(cx: Float, cy: Float, r: Float) {
    val body = Path().apply {
        moveTo(cx - r * 0.38f, cy - r * 0.35f)
        lineTo(cx + r * 0.38f, cy - r * 0.35f)
        lineTo(cx, cy + r * 0.95f)
        close()
    }
    drawPath(body, brush = clayBrush(Color(0xFFFF8638), cx, cy, r))
    drawOval(MintAccent, Offset(cx - r * 0.3f, cy - r * 0.88f), Size(r * 0.25f, r * 0.56f))
    drawOval(MintAccent, Offset(cx - r * 0.05f, cy - r * 0.96f), Size(r * 0.25f, r * 0.62f))
    drawOval(MintAccent, Offset(cx + r * 0.12f, cy - r * 0.82f), Size(r * 0.24f, r * 0.5f))
    drawCuteEyesAndSmile(cx, cy - r * 0.05f, r * 0.16f, r * 0.06f)
}

private fun DrawScope.drawTomato(cx: Float, cy: Float, r: Float) {
    drawCircle(clayBrush(Color(0xFFEA4C50), cx, cy + r * 0.1f, r), r * 0.78f, Offset(cx, cy + r * 0.1f))
    drawCircle(Color.White.copy(alpha = 0.35f), r * 0.18f, Offset(cx - r * 0.32f, cy - r * 0.18f))
    val crown = Path().apply {
        moveTo(cx - r * 0.32f, cy - r * 0.55f)
        lineTo(cx, cy - r * 0.85f)
        lineTo(cx + r * 0.32f, cy - r * 0.55f)
        lineTo(cx, cy - r * 0.48f)
        close()
    }
    drawPath(crown, color = MintAccent)
    drawCuteEyesAndSmile(cx, cy + r * 0.12f, r * 0.24f, r * 0.08f)
}

private fun DrawScope.drawPeas(cx: Float, cy: Float, r: Float) {
    drawRoundRect(
        brush = clayBrush(MintAccent, cx, cy, r),
        topLeft = Offset(cx - r * 0.95f, cy - r * 0.32f),
        size = Size(r * 1.9f, r * 0.64f),
        cornerRadius = CornerRadius(r * 0.32f, r * 0.32f)
    )
    listOf(-0.48f, 0f, 0.48f).forEach {
        drawCircle(clayBrush(Color(0xFF93E3AE), cx + r * it, cy, r * 0.3f), r * 0.22f, Offset(cx + r * it, cy))
    }
}

private fun DrawScope.drawPotato(cx: Float, cy: Float, r: Float) {
    drawOval(clayBrush(Color(0xFFD8AB7C), cx, cy, r), Offset(cx - r * 0.82f, cy - r * 0.62f), Size(r * 1.64f, r * 1.24f))
    drawCircle(Color(0xFFBC8A5F), r * 0.07f, Offset(cx - r * 0.45f, cy - r * 0.25f))
    drawCircle(Color(0xFFBC8A5F), r * 0.06f, Offset(cx + r * 0.42f, cy + r * 0.28f))
    drawCuteEyesAndSmile(cx, cy, r * 0.24f, r * 0.08f)
}

private fun DrawScope.drawPomegranate(cx: Float, cy: Float, r: Float) {
    val crown = Path().apply {
        moveTo(cx - r * 0.22f, cy - r * 0.68f)
        lineTo(cx - r * 0.14f, cy - r * 0.95f)
        lineTo(cx, cy - r * 0.78f)
        lineTo(cx + r * 0.14f, cy - r * 0.95f)
        lineTo(cx + r * 0.22f, cy - r * 0.68f)
        close()
    }
    drawPath(crown, color = Color(0xFFD23757))
    drawCircle(clayBrush(Color(0xFFE3425E), cx, cy + r * 0.08f, r), r * 0.78f, Offset(cx, cy + r * 0.08f))
    drawCuteEyesAndSmile(cx, cy + r * 0.08f, r * 0.24f, r * 0.08f)
}

private fun DrawScope.drawTamarind(cx: Float, cy: Float, r: Float) {
    listOf(-0.4f, 0f, 0.4f).forEach {
        drawCircle(clayBrush(Color(0xFF9C6644), cx + r * it, cy, r * 0.4f), r * 0.34f, Offset(cx + r * it, cy + (if (it == 0f) -r * 0.1f else r * 0.1f)))
    }
}

private fun DrawScope.drawSugarcane(cx: Float, cy: Float, r: Float) {
    drawRoundRect(clayBrush(Color(0xFF7FD972), cx, cy, r), Offset(cx - r * 0.2f, cy - r * 0.85f), Size(r * 0.4f, r * 1.7f), CornerRadius(r * 0.12f, r * 0.12f))
    listOf(-0.35f, 0.05f, 0.45f).forEach {
        drawLine(MintAccent, Offset(cx - r * 0.2f, cy + r * it), Offset(cx + r * 0.2f, cy + r * it), strokeWidth = r * 0.07f)
    }
}

private fun DrawScope.drawBall(cx: Float, cy: Float, r: Float) {
    drawCircle(clayBrush(SkyBlueAccent, cx, cy, r), r * 0.82f, Offset(cx, cy))
    drawArc(SoftYellow, -40f, 120f, true, Offset(cx - r * 0.82f, cy - r * 0.82f), Size(r * 1.64f, r * 1.64f))
    drawArc(RoseBerryAccent, 140f, 110f, true, Offset(cx - r * 0.82f, cy - r * 0.82f), Size(r * 1.64f, r * 1.64f))
    drawCircle(Color.White.copy(alpha = 0.85f), r * 0.22f, Offset(cx, cy))
}

private fun DrawScope.drawSun(cx: Float, cy: Float, r: Float, phase: Float) {
    rotate(degrees = phase * 18f, pivot = Offset(cx, cy)) {
        for (i in 0 until 8) {
            val angle = i * (PI / 4.0)
            val x1 = cx + cos(angle).toFloat() * r * 0.68f
            val y1 = cy + sin(angle).toFloat() * r * 0.68f
            val x2 = cx + cos(angle).toFloat() * r * 0.98f
            val y2 = cy + sin(angle).toFloat() * r * 0.98f
            drawLine(HoneyGold, Offset(x1, y1), Offset(x2, y2), strokeWidth = r * 0.14f, cap = StrokeCap.Round)
        }
    }
    drawCircle(clayBrush(Color(0xFFFFD863), cx, cy, r * 0.7f), r * 0.6f, Offset(cx, cy))
    drawCuteEyesAndSmile(cx, cy, r * 0.2f, r * 0.07f)
}

private fun DrawScope.drawStarShape(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path()
    val outer = r * 0.92f
    val inner = r * 0.42f
    for (i in 0 until 10) {
        val angle = -PI / 2.0 + i * (PI / 5.0)
        val rad = if (i % 2 == 0) outer else inner
        val x = cx + cos(angle).toFloat() * rad
        val y = cy + sin(angle).toFloat() * rad
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, brush = clayBrush(color, cx, cy, r))
    drawPath(path, color = Color.White.copy(alpha = 0.45f), style = Stroke(width = r * 0.06f, join = StrokeJoin.Round))
    drawCuteEyesAndSmile(cx, cy + r * 0.04f, r * 0.18f, r * 0.065f)
}

private fun DrawScope.drawShapeCircle(cx: Float, cy: Float, r: Float, color: Color) {
    drawCircle(clayBrush(color, cx, cy, r), r * 0.82f, Offset(cx, cy))
    drawCircle(Color.White.copy(alpha = 0.34f), r * 0.22f, Offset(cx - r * 0.34f, cy - r * 0.34f))
    drawCuteEyesAndSmile(cx, cy, r * 0.25f, r * 0.08f)
}

private fun DrawScope.drawShapeSquare(cx: Float, cy: Float, r: Float, color: Color) {
    val side = r * 1.48f
    drawRoundRect(clayBrush(color, cx, cy, r), Offset(cx - side / 2f, cy - side / 2f), Size(side, side), CornerRadius(r * 0.22f, r * 0.22f))
    drawCuteEyesAndSmile(cx, cy, r * 0.25f, r * 0.08f)
}

private fun DrawScope.drawShapeTriangle(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path().apply {
        moveTo(cx, cy - r * 0.85f)
        lineTo(cx + r * 0.85f, cy + r * 0.72f)
        lineTo(cx - r * 0.85f, cy + r * 0.72f)
        close()
    }
    drawPath(path, brush = clayBrush(color, cx, cy, r))
    drawCuteEyesAndSmile(cx, cy + r * 0.18f, r * 0.2f, r * 0.07f)
}

private fun DrawScope.drawShapeRectangle(cx: Float, cy: Float, r: Float, color: Color) {
    drawRoundRect(clayBrush(color, cx, cy, r), Offset(cx - r * 0.95f, cy - r * 0.56f), Size(r * 1.9f, r * 1.12f), CornerRadius(r * 0.2f, r * 0.2f))
    drawCuteEyesAndSmile(cx, cy, r * 0.26f, r * 0.08f)
}

private fun DrawScope.drawHexagon(cx: Float, cy: Float, r: Float, color: Color) {
    val path = Path()
    for (i in 0 until 6) {
        val angle = i * (PI / 3.0) - PI / 6.0
        val x = cx + cos(angle).toFloat() * r * 0.82f
        val y = cy + sin(angle).toFloat() * r * 0.82f
        if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
    }
    path.close()
    drawPath(path, brush = clayBrush(color, cx, cy, r))
    drawCuteEyesAndSmile(cx, cy, r * 0.22f, r * 0.07f)
}

private fun DrawScope.drawColorSplash(cx: Float, cy: Float, r: Float, color: Color) {
    val isWhite = color == SwatchWhite
    if (isWhite) {
        drawCircle(IllustrationInk.copy(alpha = 0.15f), r * 0.82f, Offset(cx, cy))
    }
    val brush = clayBrush(color, cx, cy, r)
    drawCircle(brush, r * 0.76f, Offset(cx, cy))
    listOf(
        Offset(cx - r * 0.68f, cy - r * 0.42f) to r * 0.26f,
        Offset(cx + r * 0.72f, cy - r * 0.35f) to r * 0.22f,
        Offset(cx + r * 0.52f, cy + r * 0.68f) to r * 0.25f,
        Offset(cx - r * 0.58f, cy + r * 0.62f) to r * 0.22f
    ).forEach { (pt, rad) ->
        if (isWhite) drawCircle(IllustrationInk.copy(alpha = 0.12f), rad + 2f, pt)
        drawCircle(brush, rad, pt)
    }
    if (color != SwatchBlack) {
        drawCuteEyesAndSmile(cx, cy, r * 0.24f, r * 0.075f)
    } else {
        drawCircle(Color.White, r * 0.08f, Offset(cx - r * 0.24f, cy))
        drawCircle(Color.White, r * 0.08f, Offset(cx + r * 0.24f, cy))
    }
}

private fun DrawScope.drawHouse(cx: Float, cy: Float, r: Float) {
    val roof = Path().apply {
        moveTo(cx, cy - r * 0.92f)
        lineTo(cx + r * 0.92f, cy - r * 0.12f)
        lineTo(cx - r * 0.92f, cy - r * 0.12f)
        close()
    }
    drawRoundRect(clayBrush(SoftYellow, cx, cy, r), Offset(cx - r * 0.68f, cy - r * 0.14f), Size(r * 1.36f, r * 0.95f), CornerRadius(r * 0.14f, r * 0.14f))
    drawPath(roof, brush = clayBrush(RoseBerryAccent, cx, cy - r * 0.4f, r))
    drawRoundRect(PeachCoralAccent, Offset(cx - r * 0.18f, cy + r * 0.25f), Size(r * 0.36f, r * 0.56f), CornerRadius(r * 0.14f, r * 0.14f))
    drawCircle(SkyBlueAccent, r * 0.16f, Offset(cx - r * 0.38f, cy + r * 0.18f))
    drawCircle(SkyBlueAccent, r * 0.16f, Offset(cx + r * 0.38f, cy + r * 0.18f))
}

private fun DrawScope.drawUmbrella(cx: Float, cy: Float, r: Float) {
    drawLine(Color(0xFF7B5443), Offset(cx, cy - r * 0.1f), Offset(cx, cy + r * 0.85f), strokeWidth = r * 0.1f, cap = StrokeCap.Round)
    drawArc(clayBrush(LavenderAccent, cx, cy - r * 0.3f, r), 180f, 180f, true, Offset(cx - r * 0.88f, cy - r * 0.82f), Size(r * 1.76f, r * 1.45f))
    drawArc(clayBrush(RoseBerryAccent, cx, cy - r * 0.3f, r), 220f, 100f, true, Offset(cx - r * 0.88f, cy - r * 0.82f), Size(r * 1.76f, r * 1.45f))
}

private fun DrawScope.drawKite(cx: Float, cy: Float, r: Float) {
    val diamond = Path().apply {
        moveTo(cx, cy - r * 0.9f)
        lineTo(cx + r * 0.72f, cy - r * 0.1f)
        lineTo(cx, cy + r * 0.65f)
        lineTo(cx - r * 0.72f, cy - r * 0.1f)
        close()
    }
    drawPath(diamond, brush = clayBrush(RoseBerryAccent, cx, cy, r))
    drawLine(Color.White.copy(alpha = 0.85f), Offset(cx, cy - r * 0.9f), Offset(cx, cy + r * 0.65f), strokeWidth = r * 0.06f)
    drawLine(Color.White.copy(alpha = 0.85f), Offset(cx - r * 0.72f, cy - r * 0.1f), Offset(cx + r * 0.72f, cy - r * 0.1f), strokeWidth = r * 0.06f)
    val tail = Path().apply {
        moveTo(cx, cy + r * 0.65f)
        quadraticTo(cx + r * 0.3f, cy + r * 0.85f, cx - r * 0.12f, cy + r * 1.0f)
    }
    drawPath(tail, color = HoneyGold, style = Stroke(width = r * 0.07f, cap = StrokeCap.Round))
}

private fun DrawScope.drawIceCream(cx: Float, cy: Float, r: Float) {
    val cone = Path().apply {
        moveTo(cx - r * 0.45f, cy)
        lineTo(cx + r * 0.45f, cy)
        lineTo(cx, cy + r * 0.92f)
        close()
    }
    drawPath(cone, brush = clayBrush(Color(0xFFF4A261), cx, cy + r * 0.4f, r))
    drawCircle(clayBrush(RoseBerryAccent, cx - r * 0.22f, cy - r * 0.14f, r * 0.5f), r * 0.42f, Offset(cx - r * 0.22f, cy - r * 0.14f))
    drawCircle(clayBrush(MintGreen, cx + r * 0.22f, cy - r * 0.14f, r * 0.5f), r * 0.42f, Offset(cx + r * 0.22f, cy - r * 0.14f))
    drawCircle(clayBrush(SoftYellow, cx, cy - r * 0.48f, r * 0.5f), r * 0.42f, Offset(cx, cy - r * 0.48f))
    drawCircle(Color(0xFFE63946), r * 0.14f, Offset(cx, cy - r * 0.88f))
}

private fun DrawScope.drawFish(cx: Float, cy: Float, r: Float) {
    val tail = Path().apply {
        moveTo(cx + r * 0.45f, cy)
        lineTo(cx + r * 0.95f, cy - r * 0.45f)
        lineTo(cx + r * 0.95f, cy + r * 0.45f)
        close()
    }
    drawPath(tail, brush = clayBrush(PeachCoralAccent, cx + r * 0.7f, cy, r * 0.5f))
    drawOval(clayBrush(SkyBlueAccent, cx, cy, r), Offset(cx - r * 0.82f, cy - r * 0.52f), Size(r * 1.38f, r * 1.04f))
    drawCircle(Color.White, r * 0.15f, Offset(cx - r * 0.42f, cy - r * 0.12f))
    drawCircle(IllustrationInk, r * 0.08f, Offset(cx - r * 0.44f, cy - r * 0.12f))
}

private fun DrawScope.drawFlower(cx: Float, cy: Float, r: Float) {
    val petalColors = listOf(RoseBerryAccent, HoneyGold, SkyBlueAccent, LavenderAccent, PeachCoralAccent, MintAccent)
    for (i in 0 until 6) {
        val angle = i * (PI / 3.0)
        val px = cx + cos(angle).toFloat() * r * 0.48f
        val py = cy + sin(angle).toFloat() * r * 0.48f
        drawCircle(clayBrush(petalColors[i], px, py, r * 0.45f), r * 0.34f, Offset(px, py))
    }
    drawCircle(clayBrush(SoftYellow, cx, cy, r * 0.45f), r * 0.36f, Offset(cx, cy))
    drawCuteEyesAndSmile(cx, cy, r * 0.13f, r * 0.05f)
}

private fun DrawScope.drawButterfly(cx: Float, cy: Float, r: Float, flap: Float) {
    scale(scaleX = flap, scaleY = 1f, pivot = Offset(cx, cy)) {
        drawCircle(clayBrush(LavenderAccent, cx - r * 0.44f, cy - r * 0.25f, r * 0.5f), r * 0.42f, Offset(cx - r * 0.44f, cy - r * 0.25f))
        drawCircle(clayBrush(LavenderAccent, cx + r * 0.44f, cy - r * 0.25f, r * 0.5f), r * 0.42f, Offset(cx + r * 0.44f, cy - r * 0.25f))
        drawCircle(clayBrush(RoseBerryAccent, cx - r * 0.38f, cy + r * 0.28f, r * 0.4f), r * 0.32f, Offset(cx - r * 0.38f, cy + r * 0.28f))
        drawCircle(clayBrush(RoseBerryAccent, cx + r * 0.38f, cy + r * 0.28f, r * 0.4f), r * 0.32f, Offset(cx + r * 0.38f, cy + r * 0.28f))
    }
    drawRoundRect(IllustrationInk, Offset(cx - r * 0.1f, cy - r * 0.55f), Size(r * 0.2f, r * 1.1f), CornerRadius(r * 0.1f, r * 0.1f))
}

private fun DrawScope.drawTree(cx: Float, cy: Float, r: Float) {
    drawRoundRect(Color(0xFF8D5524), Offset(cx - r * 0.16f, cy + r * 0.15f), Size(r * 0.32f, r * 0.72f), CornerRadius(r * 0.08f, r * 0.08f))
    drawCircle(clayBrush(MintAccent, cx, cy - r * 0.24f, r * 0.6f), r * 0.55f, Offset(cx, cy - r * 0.24f))
    drawCircle(clayBrush(Color(0xFF68C28E), cx - r * 0.38f, cy + r * 0.04f, r * 0.5f), r * 0.44f, Offset(cx - r * 0.38f, cy + r * 0.04f))
    drawCircle(clayBrush(Color(0xFF68C28E), cx + r * 0.38f, cy + r * 0.04f, r * 0.5f), r * 0.44f, Offset(cx + r * 0.38f, cy + r * 0.04f))
}

private fun DrawScope.drawJug(cx: Float, cy: Float, r: Float, color: Color) {
    val brush = clayBrush(color, cx, cy, r)
    drawCircle(brush, r * 0.62f, Offset(cx - r * 0.08f, cy + r * 0.2f))
    drawRoundRect(brush, Offset(cx - r * 0.34f, cy - r * 0.65f), Size(r * 0.52f, r * 0.55f), CornerRadius(r * 0.12f, r * 0.12f))
    drawCircle(color, r * 0.34f, Offset(cx + r * 0.5f, cy - r * 0.05f), style = Stroke(width = r * 0.12f))
}

private fun DrawScope.drawShip(cx: Float, cy: Float, r: Float) {
    val hull = Path().apply {
        moveTo(cx - r * 0.85f, cy + r * 0.18f)
        lineTo(cx + r * 0.85f, cy + r * 0.18f)
        lineTo(cx + r * 0.58f, cy + r * 0.72f)
        lineTo(cx - r * 0.58f, cy + r * 0.72f)
        close()
    }
    drawPath(hull, brush = clayBrush(PeachCoralAccent, cx, cy + r * 0.4f, r))
    val sail = Path().apply {
        moveTo(cx, cy - r * 0.82f)
        lineTo(cx + r * 0.62f, cy + r * 0.1f)
        lineTo(cx, cy + r * 0.1f)
        close()
    }
    drawPath(sail, brush = clayBrush(SkyBlueAccent, cx + r * 0.2f, cy - r * 0.3f, r))
}

private fun DrawScope.drawFlag(cx: Float, cy: Float, r: Float) {
    drawLine(Color(0xFF7B5443), Offset(cx - r * 0.48f, cy - r * 0.85f), Offset(cx - r * 0.48f, cy + r * 0.88f), strokeWidth = r * 0.1f, cap = StrokeCap.Round)
    drawRect(PeachCoralAccent, Offset(cx - r * 0.43f, cy - r * 0.82f), Size(r * 1.1f, r * 0.26f))
    drawRect(Color.White, Offset(cx - r * 0.43f, cy - r * 0.56f), Size(r * 1.1f, r * 0.26f))
    drawRect(MintAccent, Offset(cx - r * 0.43f, cy - r * 0.30f), Size(r * 1.1f, r * 0.26f))
    drawCircle(LavenderAccent, r * 0.1f, Offset(cx + r * 0.12f, cy - r * 0.43f), style = Stroke(width = r * 0.03f))
}

private fun DrawScope.drawWatch(cx: Float, cy: Float, r: Float) {
    drawRoundRect(clayBrush(LavenderAccent, cx, cy, r), Offset(cx - r * 0.25f, cy - r * 0.9f), Size(r * 0.5f, r * 1.8f), CornerRadius(r * 0.14f, r * 0.14f))
    drawCircle(clayBrush(HoneyGold, cx, cy, r * 0.6f), r * 0.52f, Offset(cx, cy))
    drawCircle(Color.White, r * 0.4f, Offset(cx, cy))
    drawLine(IllustrationInk, Offset(cx, cy), Offset(cx, cy - r * 0.24f), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
    drawLine(RoseBerryAccent, Offset(cx, cy), Offset(cx + r * 0.2f, cy), strokeWidth = r * 0.06f, cap = StrokeCap.Round)
}

private fun DrawScope.drawXylophone(cx: Float, cy: Float, r: Float) {
    val bars = listOf(RoseBerryAccent, PeachCoralAccent, HoneyGold, MintAccent, SkyBlueAccent)
    bars.forEachIndexed { idx, color ->
        val x = cx - r * 0.68f + idx * r * 0.34f
        val barH = r * (1.25f - idx * 0.14f)
        drawRoundRect(clayBrush(color, x, cy, r * 0.5f), Offset(x - r * 0.12f, cy - barH / 2f), Size(r * 0.24f, barH), CornerRadius(r * 0.09f, r * 0.09f))
    }
}

private fun DrawScope.drawVan(cx: Float, cy: Float, r: Float) {
    drawRoundRect(clayBrush(SkyBlueAccent, cx, cy, r), Offset(cx - r * 0.85f, cy - r * 0.38f), Size(r * 1.7f, r * 0.88f), CornerRadius(r * 0.22f, r * 0.22f))
    drawRoundRect(Color.White, Offset(cx - r * 0.65f, cy - r * 0.22f), Size(r * 0.55f, r * 0.36f), CornerRadius(r * 0.08f, r * 0.08f))
    drawRoundRect(Color.White, Offset(cx + r * 0.05f, cy - r * 0.22f), Size(r * 0.55f, r * 0.36f), CornerRadius(r * 0.08f, r * 0.08f))
    drawCircle(IllustrationInk, r * 0.22f, Offset(cx - r * 0.48f, cy + r * 0.54f))
    drawCircle(IllustrationInk, r * 0.22f, Offset(cx + r * 0.48f, cy + r * 0.54f))
}

private fun DrawScope.drawCrown(cx: Float, cy: Float, r: Float) {
    val path = Path().apply {
        moveTo(cx - r * 0.78f, cy + r * 0.48f)
        lineTo(cx - r * 0.78f, cy - r * 0.35f)
        lineTo(cx - r * 0.32f, cy + r * 0.05f)
        lineTo(cx, cy - r * 0.62f)
        lineTo(cx + r * 0.32f, cy + r * 0.05f)
        lineTo(cx + r * 0.78f, cy - r * 0.35f)
        lineTo(cx + r * 0.78f, cy + r * 0.48f)
        close()
    }
    drawPath(path, brush = clayBrush(HoneyGold, cx, cy, r))
    drawCircle(RoseBerryAccent, r * 0.11f, Offset(cx, cy - r * 0.65f))
    drawCircle(SkyBlueAccent, r * 0.1f, Offset(cx - r * 0.78f, cy - r * 0.38f))
    drawCircle(SkyBlueAccent, r * 0.1f, Offset(cx + r * 0.78f, cy - r * 0.38f))
}

private fun DrawScope.drawBook(cx: Float, cy: Float, r: Float) {
    drawRoundRect(clayBrush(LavenderAccent, cx - r * 0.4f, cy, r), Offset(cx - r * 0.78f, cy - r * 0.62f), Size(r * 0.76f, r * 1.24f), CornerRadius(r * 0.12f, r * 0.12f))
    drawRoundRect(clayBrush(SkyBlueAccent, cx + r * 0.4f, cy, r), Offset(cx + r * 0.02f, cy - r * 0.62f), Size(r * 0.76f, r * 1.24f), CornerRadius(r * 0.12f, r * 0.12f))
    drawRoundRect(Color.White, Offset(cx - r * 0.64f, cy - r * 0.48f), Size(r * 0.54f, r * 0.96f), CornerRadius(r * 0.06f, r * 0.06f))
    drawRoundRect(Color.White, Offset(cx + r * 0.1f, cy - r * 0.48f), Size(r * 0.54f, r * 0.96f), CornerRadius(r * 0.06f, r * 0.06f))
}

private fun DrawScope.drawFlowerPot(cx: Float, cy: Float, r: Float, sway: Float) {
    rotate(degrees = sway, pivot = Offset(cx, cy + r * 0.1f)) {
        drawFlower(cx, cy - r * 0.35f, r * 0.55f)
    }
    val pot = Path().apply {
        moveTo(cx - r * 0.48f, cy + r * 0.08f)
        lineTo(cx + r * 0.48f, cy + r * 0.08f)
        lineTo(cx + r * 0.34f, cy + r * 0.85f)
        lineTo(cx - r * 0.34f, cy + r * 0.85f)
        close()
    }
    drawPath(pot, brush = clayBrush(PeachCoralAccent, cx, cy + r * 0.45f, r))
}

private fun DrawScope.drawSpoon(cx: Float, cy: Float, r: Float) {
    drawOval(clayBrush(Color(0xFFB3C0CF), cx, cy - r * 0.5f, r * 0.5f), Offset(cx - r * 0.28f, cy - r * 0.88f), Size(r * 0.56f, r * 0.72f))
    drawRoundRect(Color(0xFF94A3B8), Offset(cx - r * 0.09f, cy - r * 0.2f), Size(r * 0.18f, r * 1.05f), CornerRadius(r * 0.09f, r * 0.09f))
}

private fun DrawScope.drawDrum(cx: Float, cy: Float, r: Float) {
    drawRoundRect(clayBrush(RoseBerryAccent, cx, cy, r), Offset(cx - r * 0.65f, cy - r * 0.45f), Size(r * 1.3f, r * 0.9f), CornerRadius(r * 0.22f, r * 0.22f))
    drawOval(SoftYellow, Offset(cx - r * 0.72f, cy - r * 0.45f), Size(r * 0.32f, r * 0.9f))
    drawOval(SoftYellow, Offset(cx + r * 0.4f, cy - r * 0.45f), Size(r * 0.32f, r * 0.9f))
}

private fun DrawScope.drawLion(cx: Float, cy: Float, r: Float) {
    for (i in 0 until 12) {
        val angle = i * (PI / 6.0)
        drawCircle(clayBrush(Color(0xFFE6832E), cx, cy, r), r * 0.28f, Offset(cx + cos(angle).toFloat() * r * 0.62f, cy + sin(angle).toFloat() * r * 0.62f))
    }
    drawCircle(clayBrush(Color(0xFFFFC95C), cx, cy, r * 0.7f), r * 0.58f, Offset(cx, cy))
    drawCircle(Color(0xFFFFC95C), r * 0.18f, Offset(cx - r * 0.44f, cy - r * 0.44f))
    drawCircle(Color(0xFFFFC95C), r * 0.18f, Offset(cx + r * 0.44f, cy - r * 0.44f))
    drawCuteEyesAndSmile(cx, cy - r * 0.04f, r * 0.22f, r * 0.075f)
    drawCircle(Color(0xFF8D5524), r * 0.1f, Offset(cx, cy + r * 0.08f))
}

private fun DrawScope.drawClayElephant(cx: Float, cy: Float, r: Float, trunkSwing: Float) {
    drawCircle(clayBrush(ElephantBlueShadow, cx - r * 0.62f, cy - r * 0.12f, r * 0.55f), r * 0.46f, Offset(cx - r * 0.62f, cy - r * 0.12f))
    drawCircle(clayBrush(ElephantBlueShadow, cx + r * 0.62f, cy - r * 0.12f, r * 0.55f), r * 0.46f, Offset(cx + r * 0.62f, cy - r * 0.12f))
    drawCircle(ElephantEarInner, r * 0.28f, Offset(cx - r * 0.62f, cy - r * 0.12f))
    drawCircle(ElephantEarInner, r * 0.28f, Offset(cx + r * 0.62f, cy - r * 0.12f))
    drawCircle(clayBrush(ElephantBlueBody, cx, cy - r * 0.08f, r * 0.7f), r * 0.58f, Offset(cx, cy - r * 0.08f))
    val trunk = Path().apply {
        moveTo(cx, cy + r * 0.12f)
        cubicTo(cx + trunkSwing * 0.5f, cy + r * 0.42f, cx + r * 0.24f + trunkSwing, cy + r * 0.72f, cx + r * 0.16f + trunkSwing, cy + r * 0.8f)
    }
    drawPath(trunk, color = ElephantBlueBody, style = Stroke(width = r * 0.24f, cap = StrokeCap.Round))
    drawCuteEyesAndSmile(cx, cy - r * 0.16f, r * 0.24f, r * 0.07f)
}

private fun DrawScope.drawTiger(cx: Float, cy: Float, r: Float) {
    drawCircle(Color(0xFFFF9345), r * 0.22f, Offset(cx - r * 0.54f, cy - r * 0.52f))
    drawCircle(Color(0xFFFF9345), r * 0.22f, Offset(cx + r * 0.54f, cy - r * 0.52f))
    drawCircle(clayBrush(Color(0xFFFF9345), cx, cy, r * 0.8f), r * 0.68f, Offset(cx, cy))
    drawLine(IllustrationInk, Offset(cx - r * 0.15f, cy - r * 0.58f), Offset(cx - r * 0.15f, cy - r * 0.38f), r * 0.08f, StrokeCap.Round)
    drawLine(IllustrationInk, Offset(cx, cy - r * 0.62f), Offset(cx, cy - r * 0.38f), r * 0.08f, StrokeCap.Round)
    drawLine(IllustrationInk, Offset(cx + r * 0.15f, cy - r * 0.58f), Offset(cx + r * 0.15f, cy - r * 0.38f), r * 0.08f, StrokeCap.Round)
    drawCuteEyesAndSmile(cx, cy - r * 0.02f, r * 0.24f, r * 0.075f)
}

private fun DrawScope.drawCat(cx: Float, cy: Float, r: Float) {
    val leftEar = Path().apply {
        moveTo(cx - r * 0.6f, cy - r * 0.18f)
        lineTo(cx - r * 0.62f, cy - r * 0.85f)
        lineTo(cx - r * 0.15f, cy - r * 0.52f)
        close()
    }
    val rightEar = Path().apply {
        moveTo(cx + r * 0.6f, cy - r * 0.18f)
        lineTo(cx + r * 0.62f, cy - r * 0.85f)
        lineTo(cx + r * 0.15f, cy - r * 0.52f)
        close()
    }
    drawPath(leftEar, color = RoseBerryAccent)
    drawPath(rightEar, color = RoseBerryAccent)
    drawCircle(clayBrush(Color(0xFFFFC4D1), cx, cy + r * 0.04f, r * 0.8f), r * 0.66f, Offset(cx, cy + r * 0.04f))
    drawCuteEyesAndSmile(cx, cy, r * 0.24f, r * 0.075f)
    drawCircle(RoseBerryAccent, r * 0.08f, Offset(cx, cy + r * 0.09f))
}

private fun DrawScope.drawDog(cx: Float, cy: Float, r: Float) {
    drawOval(clayBrush(Color(0xFFA06C49), cx - r * 0.7f, cy, r * 0.5f), Offset(cx - r * 0.88f, cy - r * 0.32f), Size(r * 0.38f, r * 0.78f))
    drawOval(clayBrush(Color(0xFFA06C49), cx + r * 0.7f, cy, r * 0.5f), Offset(cx + r * 0.5f, cy - r * 0.32f), Size(r * 0.38f, r * 0.78f))
    drawCircle(clayBrush(Color(0xFFE3C29F), cx, cy, r * 0.8f), r * 0.66f, Offset(cx, cy))
    drawCuteEyesAndSmile(cx, cy - r * 0.08f, r * 0.24f, r * 0.075f)
    drawCircle(IllustrationInk, r * 0.11f, Offset(cx, cy + r * 0.08f))
}

private fun DrawScope.drawCow(cx: Float, cy: Float, r: Float, furColor: Color = Color(0xFFFDFBF7), spotColor: Color = IllustrationInk) {
    drawOval(furColor, Offset(cx - r * 0.82f, cy - r * 0.36f), Size(r * 0.36f, r * 0.42f))
    drawOval(furColor, Offset(cx + r * 0.46f, cy - r * 0.36f), Size(r * 0.36f, r * 0.42f))
    drawCircle(clayBrush(furColor, cx, cy, r * 0.8f), r * 0.65f, Offset(cx, cy))
    drawCircle(spotColor.copy(alpha = 0.78f), r * 0.22f, Offset(cx - r * 0.3f, cy - r * 0.35f))
    drawOval(Color(0xFFFFC1CE), Offset(cx - r * 0.42f, cy + r * 0.05f), Size(r * 0.84f, r * 0.48f))
    drawCuteEyesAndSmile(cx, cy - r * 0.16f, r * 0.24f, r * 0.07f)
}

private fun DrawScope.drawMonkey(cx: Float, cy: Float, r: Float) {
    val brown = Color(0xFFA36E4B)
    val peach = Color(0xFFFFE5CC)
    drawCircle(clayBrush(brown, cx - r * 0.65f, cy - r * 0.06f, r * 0.35f), r * 0.28f, Offset(cx - r * 0.65f, cy - r * 0.06f))
    drawCircle(clayBrush(brown, cx + r * 0.65f, cy - r * 0.06f, r * 0.35f), r * 0.28f, Offset(cx + r * 0.65f, cy - r * 0.06f))
    drawCircle(clayBrush(brown, cx, cy, r * 0.75f), r * 0.62f, Offset(cx, cy))
    drawCircle(peach, r * 0.46f, Offset(cx, cy + r * 0.12f))
    drawCuteEyesAndSmile(cx, cy - r * 0.04f, r * 0.2f, r * 0.07f)
}

private fun DrawScope.drawRabbit(cx: Float, cy: Float, r: Float) {
    val white = Color(0xFFFFF8FB)
    val pink = Color(0xFFFFC1CE)
    drawOval(white, Offset(cx - r * 0.44f, cy - r * 0.98f), Size(r * 0.3f, r * 0.78f))
    drawOval(white, Offset(cx + r * 0.14f, cy - r * 0.98f), Size(r * 0.3f, r * 0.78f))
    drawOval(pink, Offset(cx - r * 0.38f, cy - r * 0.88f), Size(r * 0.18f, r * 0.56f))
    drawOval(pink, Offset(cx + r * 0.2f, cy - r * 0.88f), Size(r * 0.18f, r * 0.56f))
    drawCircle(clayBrush(white, cx, cy + r * 0.22f, r * 0.7f), r * 0.58f, Offset(cx, cy + r * 0.22f))
    drawCuteEyesAndSmile(cx, cy + r * 0.18f, r * 0.2f, r * 0.07f)
    drawCircle(RoseBerryAccent, r * 0.07f, Offset(cx, cy + r * 0.28f))
}

private fun DrawScope.drawBird(cx: Float, cy: Float, r: Float, bodyColor: Color, wingColor: Color, wingLift: Float = 0f) {
    drawCircle(clayBrush(bodyColor, cx - r * 0.06f, cy + r * 0.06f, r * 0.75f), r * 0.64f, Offset(cx - r * 0.06f, cy + r * 0.06f))
    rotate(degrees = wingLift, pivot = Offset(cx - r * 0.2f, cy + r * 0.15f)) {
        drawOval(clayBrush(wingColor, cx - r * 0.26f, cy + r * 0.15f, r * 0.5f), Offset(cx - r * 0.54f, cy - r * 0.05f), Size(r * 0.56f, r * 0.48f))
    }
    val beak = Path().apply {
        moveTo(cx + r * 0.48f, cy - r * 0.12f)
        lineTo(cx + r * 0.9f, cy + r * 0.02f)
        lineTo(cx + r * 0.48f, cy + r * 0.16f)
        close()
    }
    drawPath(beak, color = HoneyGold)
    drawCircle(Color.White, r * 0.14f, Offset(cx + r * 0.22f, cy - r * 0.18f))
    drawCircle(IllustrationInk, r * 0.07f, Offset(cx + r * 0.24f, cy - r * 0.18f))
}

private fun DrawScope.drawPeacock(cx: Float, cy: Float, r: Float) {
    for (i in 0..6) {
        val angle = PI + i * (PI / 6.0)
        val fx = cx + cos(angle).toFloat() * r * 0.72f
        val fy = cy + sin(angle).toFloat() * r * 0.72f
        drawCircle(MintAccent, r * 0.22f, Offset(fx, fy))
        drawCircle(SkyBlueAccent, r * 0.11f, Offset(fx, fy))
    }
    drawCircle(clayBrush(LavenderAccent, cx, cy + r * 0.2f, r * 0.6f), r * 0.48f, Offset(cx, cy + r * 0.2f))
    drawCuteEyesAndSmile(cx, cy + r * 0.16f, r * 0.16f, r * 0.06f, smileColor = HoneyGold)
}

private fun DrawScope.drawDuck(cx: Float, cy: Float, r: Float) {
    drawCircle(clayBrush(SoftYellow, cx, cy + r * 0.06f, r * 0.75f), r * 0.62f, Offset(cx, cy + r * 0.06f))
    val beak = Path().apply {
        moveTo(cx + r * 0.44f, cy + r * 0.04f)
        lineTo(cx + r * 0.88f, cy + r * 0.14f)
        lineTo(cx + r * 0.44f, cy + r * 0.26f)
        close()
    }
    drawPath(beak, color = PeachCoralAccent)
    drawCircle(IllustrationInk, r * 0.08f, Offset(cx + r * 0.16f, cy - r * 0.12f))
}

private fun DrawScope.drawOwl(cx: Float, cy: Float, r: Float) {
    drawCircle(clayBrush(LavenderAccent, cx, cy + r * 0.05f, r * 0.8f), r * 0.68f, Offset(cx, cy + r * 0.05f))
    drawCircle(Color.White, r * 0.26f, Offset(cx - r * 0.26f, cy - r * 0.08f))
    drawCircle(Color.White, r * 0.26f, Offset(cx + r * 0.26f, cy - r * 0.08f))
    drawCircle(IllustrationInk, r * 0.12f, Offset(cx - r * 0.26f, cy - r * 0.08f))
    drawCircle(IllustrationInk, r * 0.12f, Offset(cx + r * 0.26f, cy - r * 0.08f))
    val beak = Path().apply {
        moveTo(cx - r * 0.1f, cy + r * 0.12f)
        lineTo(cx + r * 0.1f, cy + r * 0.12f)
        lineTo(cx, cy + r * 0.3f)
        close()
    }
    drawPath(beak, color = HoneyGold)
}

private fun DrawScope.drawBear(cx: Float, cy: Float, r: Float, fur: Color = Color(0xFFA36E4B)) {
    drawCircle(fur, r * 0.24f, Offset(cx - r * 0.5f, cy - r * 0.48f))
    drawCircle(fur, r * 0.24f, Offset(cx + r * 0.5f, cy - r * 0.48f))
    drawCircle(clayBrush(fur, cx, cy, r * 0.8f), r * 0.66f, Offset(cx, cy))
    drawCircle(Color(0xFFFFE5CC), r * 0.28f, Offset(cx, cy + r * 0.18f))
    drawCuteEyesAndSmile(cx, cy - r * 0.06f, r * 0.22f, r * 0.075f)
}

private fun DrawScope.drawZebra(cx: Float, cy: Float, r: Float) {
    drawCircle(clayBrush(Color.White, cx, cy, r * 0.8f), r * 0.66f, Offset(cx, cy))
    drawLine(IllustrationInk, Offset(cx - r * 0.45f, cy - r * 0.38f), Offset(cx - r * 0.15f, cy - r * 0.26f), r * 0.1f, StrokeCap.Round)
    drawLine(IllustrationInk, Offset(cx + r * 0.45f, cy - r * 0.38f), Offset(cx + r * 0.15f, cy - r * 0.26f), r * 0.1f, StrokeCap.Round)
    drawCuteEyesAndSmile(cx, cy + r * 0.04f, r * 0.22f, r * 0.075f)
}

private fun DrawScope.drawNest(cx: Float, cy: Float, r: Float) {
    drawArc(clayBrush(Color(0xFFA47148), cx, cy + r * 0.2f, r), 0f, 180f, true, Offset(cx - r * 0.8f, cy - r * 0.15f), Size(r * 1.6f, r * 0.95f))
    drawOval(PastelBlue, Offset(cx - r * 0.38f, cy - r * 0.35f), Size(r * 0.34f, r * 0.44f))
    drawOval(SoftPeach, Offset(cx + r * 0.04f, cy - r * 0.35f), Size(r * 0.34f, r * 0.44f))
}

private fun DrawScope.drawBodyHero(cx: Float, cy: Float, r: Float) {
    val skin = Color(0xFFF6C6A5)
    val shirt = MintAccent
    val hair = Color(0xFF5A3D2E)
    // Friendly torso & waving arms
    drawLine(skin, Offset(cx - r * 0.65f, cy + r * 0.02f), Offset(cx + r * 0.65f, cy - r * 0.08f), strokeWidth = r * 0.22f, cap = StrokeCap.Round)
    drawRoundRect(clayBrush(shirt, cx, cy + r * 0.35f, r), Offset(cx - r * 0.42f, cy + r * 0.04f), Size(r * 0.84f, r * 0.72f), CornerRadius(r * 0.24f, r * 0.24f))
    // Cute smiling head
    drawCircle(clayBrush(skin, cx, cy - r * 0.34f, r * 0.6f), r * 0.44f, Offset(cx, cy - r * 0.34f))
    drawArc(hair, 190f, 160f, true, Offset(cx - r * 0.45f, cy - r * 0.80f), Size(r * 0.90f, r * 0.56f))
    drawCuteEyesAndSmile(cx, cy - r * 0.34f, r * 0.16f, r * 0.055f)
}

private fun DrawScope.drawMathBlocks(cx: Float, cy: Float, r: Float) {
    // Colorful 3D clay toy blocks with a friendly × symbol
    drawRoundRect(clayBrush(SkyBlueAccent, cx - r * 0.26f, cy - r * 0.2f, r), Offset(cx - r * 0.76f, cy - r * 0.68f), Size(r * 0.82f, r * 0.82f), CornerRadius(r * 0.22f, r * 0.22f))
    drawRoundRect(clayBrush(HoneyGold, cx + r * 0.26f, cy + r * 0.24f, r), Offset(cx - r * 0.06f, cy - r * 0.14f), Size(r * 0.82f, r * 0.82f), CornerRadius(r * 0.22f, r * 0.22f))
    // Crisp "×" cross on front block
    val crossStroke = r * 0.11f
    val bCx = cx + r * 0.35f
    val bCy = cy + r * 0.27f
    drawLine(Color.White, Offset(bCx - r * 0.18f, bCy - r * 0.18f), Offset(bCx + r * 0.18f, bCy + r * 0.18f), strokeWidth = crossStroke, cap = StrokeCap.Round)
    drawLine(Color.White, Offset(bCx + r * 0.18f, bCy - r * 0.18f), Offset(bCx - r * 0.18f, bCy + r * 0.18f), strokeWidth = crossStroke, cap = StrokeCap.Round)
    // Two happy dots on top block
    drawCircle(Color.White, r * 0.09f, Offset(cx - r * 0.48f, cy - r * 0.27f))
    drawCircle(Color.White, r * 0.09f, Offset(cx - r * 0.22f, cy - r * 0.27f))
}

private fun DrawScope.drawToyLetterBlock(
    center: Offset,
    blockSize: Float,
    angleDeg: Float,
    baseColor: Color,
    glyph: String,
    fontFamily: androidx.compose.ui.text.font.FontFamily,
    glyphRatio: Float,
    textMeasurer: TextMeasurer
) {
    val half = blockSize / 2f
    val corner = CornerRadius(blockSize * 0.26f, blockSize * 0.26f)
    rotate(degrees = angleDeg, pivot = center) {
        // Soft drop shadow beneath toy block
        drawRoundRect(
            color = IllustrationInk.copy(alpha = 0.14f),
            topLeft = Offset(center.x - half + blockSize * 0.04f, center.y - half + blockSize * 0.08f),
            size = Size(blockSize, blockSize),
            cornerRadius = corner
        )
        // 3D clay toy cube body
        drawRoundRect(
            brush = clayBrush(baseColor, center.x, center.y, half * 1.15f),
            topLeft = Offset(center.x - half, center.y - half),
            size = Size(blockSize, blockSize),
            cornerRadius = corner
        )
        // Glossy inner border rim
        drawRoundRect(
            color = Color.White.copy(alpha = 0.55f),
            topLeft = Offset(center.x - half + blockSize * 0.05f, center.y - half + blockSize * 0.05f),
            size = Size(blockSize * 0.90f, blockSize * 0.90f),
            cornerRadius = CornerRadius(blockSize * 0.21f, blockSize * 0.21f),
            style = Stroke(width = (blockSize * 0.045f).coerceAtLeast(1.5f))
        )
        // Glossy upper specular oval
        drawOval(
            color = Color.White.copy(alpha = 0.30f),
            topLeft = Offset(center.x - half * 0.65f, center.y - half * 0.78f),
            size = Size(blockSize * 0.65f, blockSize * 0.26f)
        )
        val fontSizeSp = (blockSize * glyphRatio).toSp()
        val shadowStyle = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp,
            color = IllustrationInk.copy(alpha = 0.24f)
        )
        val textStyle = TextStyle(
            fontFamily = fontFamily,
            fontWeight = FontWeight.Bold,
            fontSize = fontSizeSp,
            color = Color.White
        )
        val measured = textMeasurer.measure(text = glyph, style = textStyle)
        val textPos = Offset(
            x = center.x - measured.size.width / 2f,
            y = center.y - measured.size.height / 2f
        )
        drawText(
            textMeasurer = textMeasurer,
            text = glyph,
            topLeft = Offset(textPos.x + 1.2f, textPos.y + 2f),
            style = shadowStyle
        )
        drawText(
            textMeasurer = textMeasurer,
            text = glyph,
            topLeft = textPos,
            style = textStyle
        )
    }
}

private fun DrawScope.drawEnglishAbcdHero(
    cx: Float,
    cy: Float,
    r: Float,
    textMeasurer: TextMeasurer
) {
    // 3 glossy alphabet blocks in a pyramid (B bottom-left, C bottom-right, A top-center)
    // so every letter A, B, C is crisp and 100% readable
    val blockSize = r * 0.84f
    drawToyLetterBlock(
        center = Offset(cx - r * 0.44f, cy + r * 0.34f),
        blockSize = blockSize,
        angleDeg = -8f,
        baseColor = SkyBlueAccent,
        glyph = "B",
        fontFamily = FredokaFontFamily,
        glyphRatio = 0.58f,
        textMeasurer = textMeasurer
    )
    drawToyLetterBlock(
        center = Offset(cx + r * 0.44f, cy + r * 0.34f),
        blockSize = blockSize,
        angleDeg = 8f,
        baseColor = HoneyGold,
        glyph = "C",
        fontFamily = FredokaFontFamily,
        glyphRatio = 0.58f,
        textMeasurer = textMeasurer
    )
    drawToyLetterBlock(
        center = Offset(cx, cy - r * 0.38f),
        blockSize = r * 0.88f,
        angleDeg = -3f,
        baseColor = RoseBerryAccent,
        glyph = "A",
        fontFamily = FredokaFontFamily,
        glyphRatio = 0.58f,
        textMeasurer = textMeasurer
    )
    // Playful golden sparkle accents
    drawCircle(HoneyGold, r * 0.08f, Offset(cx - r * 0.72f, cy - r * 0.56f))
    drawCircle(MintAccent, r * 0.07f, Offset(cx + r * 0.74f, cy - r * 0.52f))
}

private fun DrawScope.drawHindiVarnamalaHero(
    cx: Float,
    cy: Float,
    r: Float,
    textMeasurer: TextMeasurer
) {
    // Vibrant two-slate Devanagari learning blocks showing unmistakably clear "अ" and "क"
    val slateSize = r * 0.94f
    drawToyLetterBlock(
        center = Offset(cx + r * 0.38f, cy + r * 0.24f),
        blockSize = slateSize,
        angleDeg = 7f,
        baseColor = Color(0xFF7B5CF5),
        glyph = "क",
        fontFamily = DevanagariFontFamily,
        glyphRatio = 0.54f,
        textMeasurer = textMeasurer
    )
    drawToyLetterBlock(
        center = Offset(cx - r * 0.38f, cy - r * 0.22f),
        blockSize = slateSize,
        angleDeg = -7f,
        baseColor = Color(0xFFFF7A3B),
        glyph = "अ",
        fontFamily = DevanagariFontFamily,
        glyphRatio = 0.54f,
        textMeasurer = textMeasurer
    )
    // Decorative jewel accents
    drawCircle(HoneyGold, r * 0.09f, Offset(cx + r * 0.62f, cy - r * 0.58f))
    drawCircle(MintAccent, r * 0.08f, Offset(cx - r * 0.66f, cy + r * 0.60f))
}

private fun DrawScope.drawFirstWordsHero(
    cx: Float,
    cy: Float,
    r: Float,
    textMeasurer: TextMeasurer
) {
    // Playful dual comic speech bubbles with friendly "Hi!" & smiling star-chat accent
    val secondaryBubbleTop = Offset(cx - r * 0.04f, cy - r * 0.08f)
    drawRoundRect(
        brush = clayBrush(HoneyGold, cx + r * 0.34f, cy + r * 0.28f, r),
        topLeft = secondaryBubbleTop,
        size = Size(r * 0.88f, r * 0.68f),
        cornerRadius = CornerRadius(r * 0.26f, r * 0.26f)
    )
    // Tail on gold bubble
    val goldTail = Path().apply {
        moveTo(cx + r * 0.52f, cy + r * 0.54f)
        lineTo(cx + r * 0.84f, cy + r * 0.78f)
        lineTo(cx + r * 0.28f, cy + r * 0.58f)
        close()
    }
    drawPath(goldTail, HoneyGold)
    drawCuteEyesAndSmile(cx + r * 0.40f, cy + r * 0.24f, r * 0.14f, r * 0.048f)

    // Front Mint/Teal word bubble with bold crisp "Hi!"
    val mainW = r * 1.12f
    val mainH = r * 0.82f
    val mainTop = Offset(cx - r * 0.82f, cy - r * 0.74f)
    drawRoundRect(
        color = IllustrationInk.copy(alpha = 0.12f),
        topLeft = Offset(mainTop.x + r * 0.03f, mainTop.y + r * 0.06f),
        size = Size(mainW, mainH),
        cornerRadius = CornerRadius(r * 0.30f, r * 0.30f)
    )
    drawRoundRect(
        brush = clayBrush(MintAccent, mainTop.x + mainW / 2f, mainTop.y + mainH / 2f, r),
        topLeft = mainTop,
        size = Size(mainW, mainH),
        cornerRadius = CornerRadius(r * 0.30f, r * 0.30f)
    )
    val mainTail = Path().apply {
        moveTo(mainTop.x + r * 0.22f, mainTop.y + mainH - r * 0.08f)
        lineTo(mainTop.x + r * 0.06f, mainTop.y + mainH + r * 0.24f)
        lineTo(mainTop.x + r * 0.46f, mainTop.y + mainH - r * 0.06f)
        close()
    }
    drawPath(mainTail, MintAccent)
    val hiStyle = TextStyle(
        fontFamily = FredokaFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = (r * 0.50f).toSp(),
        color = Color.White
    )
    val hiMeasured = textMeasurer.measure("Hi!", style = hiStyle)
    val hiCenter = Offset(
        x = mainTop.x + (mainW - hiMeasured.size.width) / 2f,
        y = mainTop.y + (mainH - hiMeasured.size.height) / 2f
    )
    drawText(
        textMeasurer = textMeasurer,
        text = "Hi!",
        topLeft = Offset(hiCenter.x + 1f, hiCenter.y + 1.8f),
        style = hiStyle.copy(color = IllustrationInk.copy(alpha = 0.22f))
    )
    drawText(
        textMeasurer = textMeasurer,
        text = "Hi!",
        topLeft = hiCenter,
        style = hiStyle
    )
}
