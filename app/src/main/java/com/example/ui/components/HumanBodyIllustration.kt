package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.compose.ui.graphics.lerp
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import com.example.domain.model.BodyPartItem
import com.example.domain.model.BodySection
import com.example.ui.theme.AppTheme
import com.example.ui.theme.IllustrationInk
import com.example.ui.theme.LocalAnimationsActive
import kotlinx.coroutines.delay
import kotlin.math.hypot

private val SkinBase = Color(0xFFF6C6A5)
private val SkinHighlight = Color(0xFFFCE2CE)
private val SkinShadow = Color(0xFFDDA17B)
private val HairBrown = Color(0xFF5A3D2E)
private val HairHighlight = Color(0xFF7B5642)
private val ShirtMint = Color(0xFF6BC497)
private val ShirtDark = Color(0xFF4CA377)
private val ShortsSky = Color(0xFF5B9CE6)
private val ShortsDark = Color(0xFF3E7BC4)
private val ShoeCoral = Color(0xFFF07B67)
private val CheekRosy = Color(0xFFFF98AE)
private val LipWarm = Color(0xFFE77282)

private val SymmetricBodyIds = setOf(
    "body_eyes",
    "body_eyebrows",
    "body_ears",
    "body_cheeks",
    "body_shoulders",
    "body_arms",
    "body_elbows",
    "body_hands",
    "body_fingers",
    "body_legs",
    "body_knees",
    "body_feet",
    "body_toes"
)

/**
 * Child-safe, friendly 3D clay-style human character illustration with interactive body/face hotspots
 * and animated selection highlight rings.
 */
@Composable
fun HumanBodyIllustration(
    section: BodySection,
    interactiveParts: List<BodyPartItem>,
    highlightedPart: BodyPartItem?,
    highlightAccent: Color,
    onPartTapped: ((BodyPartItem) -> Unit)? = null,
    showHotspotDots: Boolean = true,
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    val colors = AppTheme.colors
    var isBlinking by remember { mutableStateOf(false) }

    LaunchedEffect(animationsActive) {
        if (!animationsActive) {
            isBlinking = false
            return@LaunchedEffect
        }
        while (true) {
            delay(3400L)
            isBlinking = true
            delay(130L)
            isBlinking = false
        }
    }

    val infinite = rememberInfiniteTransition(label = "human_highlight_pulse")
    val pulse by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1100, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_pulse"
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    val breathe by if (animationsActive) {
        infinite.animateFloat(
            initialValue = -1f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2200, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "body_breathe"
        )
    } else {
        remember { mutableFloatStateOf(0f) }
    }

    val targetX = when {
        highlightedPart == null -> 0.5f
        section == BodySection.FACE_PARTS -> highlightedPart.faceAnchorX
        else -> highlightedPart.bodyAnchorX
    }
    val targetY = when {
        highlightedPart == null -> 0.5f
        section == BodySection.FACE_PARTS -> highlightedPart.faceAnchorY
        else -> highlightedPart.bodyAnchorY
    }

    val animX by animateFloatAsState(
        targetValue = targetX,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "anchor_x"
    )
    val animY by animateFloatAsState(
        targetValue = targetY,
        animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy, stiffness = Spring.StiffnessMedium),
        label = "anchor_y"
    )

    val tapModifier = if (onPartTapped != null && interactiveParts.isNotEmpty()) {
        Modifier.pointerInput(section, interactiveParts) {
            detectTapGestures { offset ->
                val nx = (offset.x / size.width.coerceAtLeast(1)).coerceIn(0f, 1f)
                val ny = (offset.y / size.height.coerceAtLeast(1)).coerceIn(0f, 1f)
                val nearest = findNearestBodyPart(
                    nx = nx,
                    ny = ny,
                    section = section,
                    candidates = interactiveParts
                )
                if (nearest != null) {
                    onPartTapped(nearest)
                }
            }
        }
    } else {
        Modifier
    }

    val desc = if (section == BodySection.FACE_PARTS) {
        "Friendly child face illustration${highlightedPart?.let { " highlighting ${it.englishName}" } ?: ""}"
    } else {
        "Friendly child full body illustration${highlightedPart?.let { " highlighting ${it.englishName}" } ?: ""}"
    }

    Box(
        modifier = modifier
            .semantics { contentDescription = desc }
            .then(tapModifier)
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val cx = w * 0.5f

            // Gentle backdrop aura
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(
                        highlightAccent.copy(alpha = 0.16f),
                        colors.surfaceVariant.copy(alpha = 0.2f),
                        Color.Transparent
                    ),
                    center = Offset(cx, h * 0.48f),
                    radius = minOf(w, h) * 0.52f
                ),
                radius = minOf(w, h) * 0.52f,
                center = Offset(cx, h * 0.48f)
            )

            if (section == BodySection.FACE_PARTS) {
                drawFriendlyFace(
                    w = w,
                    h = h,
                    isBlinking = isBlinking,
                    highlightedId = highlightedPart?.id,
                    breathe = breathe
                )
            } else {
                drawFriendlyFullBody(
                    w = w,
                    h = h,
                    isBlinking = isBlinking,
                    highlightedId = highlightedPart?.id,
                    breathe = breathe
                )
            }

            // Interactive hotspot cues (subtle dots on character parts)
            if (showHotspotDots) {
                interactiveParts.forEach { item ->
                    val px = (if (section == BodySection.FACE_PARTS) item.faceAnchorX else item.bodyAnchorX) * w
                    val py = (if (section == BodySection.FACE_PARTS) item.faceAnchorY else item.bodyAnchorY) * h
                    val isSelected = item.id == highlightedPart?.id
                    if (!isSelected) {
                        drawCircle(
                            color = colors.surface.copy(alpha = 0.72f),
                            radius = minOf(w, h) * 0.015f,
                            center = Offset(px, py)
                        )
                        drawCircle(
                            color = highlightAccent.copy(alpha = 0.55f),
                            radius = minOf(w, h) * 0.008f,
                            center = Offset(px, py)
                        )
                    }
                }
            }

            // Highlighted ring(s) on selected part
            if (highlightedPart != null) {
                val baseRadius = minOf(w, h) * (if (section == BodySection.FACE_PARTS) 0.068f else 0.052f)
                val ringRadius = baseRadius * (1f + pulse * 0.22f)
                val activePos = Offset(animX * w, animY * h)
                drawHighlightHalo(activePos, ringRadius, highlightAccent)

                // Mirror highlight for paired body parts (Eyes, Ears, Hands, Feet, etc.)
                if (highlightedPart.id in SymmetricBodyIds && animX < 0.47f) {
                    val mirroredPos = Offset((1f - animX) * w, animY * h)
                    drawHighlightHalo(mirroredPos, ringRadius, highlightAccent)
                }
            }
        }
    }
}

private fun findNearestBodyPart(
    nx: Float,
    ny: Float,
    section: BodySection,
    candidates: List<BodyPartItem>
): BodyPartItem? {
    var bestItem: BodyPartItem? = null
    var bestDistance = Float.MAX_VALUE
    candidates.forEach { item ->
        val ax = if (section == BodySection.FACE_PARTS) item.faceAnchorX else item.bodyAnchorX
        val ay = if (section == BodySection.FACE_PARTS) item.faceAnchorY else item.bodyAnchorY
        val dPrimary = hypot(nx - ax, ny - ay)
        val dMirror = if (item.id in SymmetricBodyIds && ax < 0.47f) {
            hypot(nx - (1f - ax), ny - ay)
        } else {
            Float.MAX_VALUE
        }
        val d = minOf(dPrimary, dMirror)
        if (d < bestDistance) {
            bestDistance = d
            bestItem = item
        }
    }
    return bestItem
}

private fun DrawScope.drawHighlightHalo(center: Offset, radius: Float, accent: Color) {
    drawCircle(
        color = accent.copy(alpha = 0.24f),
        radius = radius * 1.32f,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.9f),
        radius = radius * 1.06f,
        center = center,
        style = Stroke(width = radius * 0.16f)
    )
    drawCircle(
        color = accent,
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.24f)
    )
}

private fun skinBrush(cx: Float, cy: Float, r: Float): Brush =
    Brush.radialGradient(
        colors = listOf(SkinHighlight, SkinBase, SkinShadow),
        center = Offset(cx - r * 0.25f, cy - r * 0.28f),
        radius = r * 1.35f
    )

private fun DrawScope.drawFriendlyFullBody(
    w: Float,
    h: Float,
    isBlinking: Boolean,
    highlightedId: String?,
    breathe: Float
) {
    val cx = w * 0.50f
    val s = minOf(w, h)
    val lift = breathe * s * 0.004f

    // Floor shadow
    drawOval(
        color = IllustrationInk.copy(alpha = 0.09f),
        topLeft = Offset(cx - s * 0.22f, h * 0.91f),
        size = Size(s * 0.44f, h * 0.055f)
    )

    // Legs & Knees
    listOf(-1f, 1f).forEach { dir ->
        val legX = cx + dir * s * 0.088f
        drawRoundRect(
            brush = skinBrush(legX, h * 0.74f, s * 0.12f),
            topLeft = Offset(legX - s * 0.044f, h * 0.65f),
            size = Size(s * 0.088f, h * 0.22f),
            cornerRadius = CornerRadius(s * 0.04f, s * 0.04f)
        )
        // Cute Knee dimple highlight
        drawCircle(
            color = SkinHighlight.copy(alpha = 0.65f),
            radius = s * 0.024f,
            center = Offset(legX, h * 0.78f)
        )
        // Friendly pastel sneaker / feet & toes
        val footCenterX = legX + dir * s * 0.02f
        drawRoundRect(
            brush = Brush.verticalGradient(listOf(ShoeCoral, lerp(ShoeCoral, IllustrationInk, 0.16f))),
            topLeft = Offset(footCenterX - s * 0.068f, h * 0.855f),
            size = Size(s * 0.136f, h * 0.068f),
            cornerRadius = CornerRadius(s * 0.036f, s * 0.036f)
        )
        drawRoundRect(
            color = Color.White.copy(alpha = 0.88f),
            topLeft = Offset(footCenterX - s * 0.058f, h * 0.903f),
            size = Size(s * 0.116f, h * 0.018f),
            cornerRadius = CornerRadius(s * 0.01f, s * 0.01f)
        )
        // Little toe cap curve
        drawCircle(
            color = Color.White.copy(alpha = 0.4f),
            radius = s * 0.018f,
            center = Offset(footCenterX + dir * s * 0.038f, h * 0.885f)
        )
    }

    // Shorts
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(ShortsSky, ShortsDark)),
        topLeft = Offset(cx - s * 0.155f, h * 0.575f),
        size = Size(s * 0.31f, h * 0.12f),
        cornerRadius = CornerRadius(s * 0.05f, s * 0.05f)
    )

    // Arms, Elbows, Hands, Fingers
    listOf(-1f, 1f).forEach { dir ->
        val shoulderX = cx + dir * s * 0.15f
        val shoulderY = h * 0.39f + lift
        val elbowX = cx + dir * s * 0.26f
        val elbowY = h * 0.515f + lift
        val handX = cx + dir * s * 0.32f
        val handY = h * 0.59f + lift

        val armPath = Path().apply {
            moveTo(shoulderX, shoulderY)
            quadraticTo(elbowX, elbowY, handX, handY)
        }
        drawPath(
            path = armPath,
            color = SkinBase,
            style = Stroke(width = s * 0.072f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        )
        // Shirt sleeve puff
        drawCircle(
            color = ShirtMint,
            radius = s * 0.056f,
            center = Offset(shoulderX + dir * s * 0.02f, shoulderY + h * 0.015f)
        )
        // Hand palm
        drawCircle(
            brush = skinBrush(handX, handY, s * 0.06f),
            radius = s * 0.046f,
            center = Offset(handX, handY)
        )
        // Cute rounded fingers
        for (f in -1..2) {
            val fx = handX + dir * s * 0.042f
            val fy = handY + s * 0.032f + f * s * 0.013f
            drawCircle(
                color = SkinBase,
                radius = s * 0.013f,
                center = Offset(fx, fy)
            )
        }
    }

    // Cozy pastel shirt torso (Chest & Stomach)
    drawRoundRect(
        brush = Brush.verticalGradient(listOf(ShirtMint, ShirtDark)),
        topLeft = Offset(cx - s * 0.165f, h * 0.36f + lift),
        size = Size(s * 0.33f, h * 0.24f),
        cornerRadius = CornerRadius(s * 0.075f, s * 0.075f)
    )
    // Cute yellow star emblem on chest
    drawCircle(
        color = Color(0xFFFFE49A),
        radius = s * 0.046f,
        center = Offset(cx, h * 0.44f + lift)
    )

    // Neck
    drawRoundRect(
        color = SkinShadow,
        topLeft = Offset(cx - s * 0.044f, h * 0.295f + lift),
        size = Size(s * 0.088f, h * 0.08f),
        cornerRadius = CornerRadius(s * 0.03f, s * 0.03f)
    )

    // Ears
    listOf(-1f, 1f).forEach { dir ->
        val earX = cx + dir * s * 0.168f
        val earY = h * 0.205f + lift
        drawOval(
            color = SkinBase,
            topLeft = Offset(earX - s * 0.036f, earY - s * 0.042f),
            size = Size(s * 0.072f, s * 0.084f)
        )
        drawOval(
            color = SkinShadow.copy(alpha = 0.5f),
            topLeft = Offset(earX - s * 0.018f, earY - s * 0.022f),
            size = Size(s * 0.036f, s * 0.044f)
        )
    }

    // Head
    val headCy = h * 0.195f + lift
    val headR = s * 0.162f
    drawCircle(
        brush = skinBrush(cx, headCy, headR),
        radius = headR,
        center = Offset(cx, headCy)
    )

    // Soft playful Hair on top
    drawArc(
        brush = Brush.verticalGradient(listOf(HairHighlight, HairBrown)),
        startAngle = 188f,
        sweepAngle = 164f,
        useCenter = true,
        topLeft = Offset(cx - headR * 1.03f, headCy - headR * 1.08f),
        size = Size(headR * 2.06f, headR * 1.48f)
    )
    drawCircle(
        color = HairBrown,
        radius = headR * 0.28f,
        center = Offset(cx - headR * 0.22f, headCy - headR * 0.88f)
    )
    drawCircle(
        color = HairHighlight,
        radius = headR * 0.22f,
        center = Offset(cx + headR * 0.18f, headCy - headR * 0.85f)
    )

    // Eyes
    val eyeY = headCy - headR * 0.04f
    val eyeSpread = headR * 0.36f
    listOf(-1f, 1f).forEach { dir ->
        val ex = cx + dir * eyeSpread
        if (isBlinking) {
            drawLine(
                color = IllustrationInk,
                start = Offset(ex - headR * 0.13f, eyeY),
                end = Offset(ex + headR * 0.13f, eyeY),
                strokeWidth = headR * 0.09f,
                cap = StrokeCap.Round
            )
        } else {
            drawCircle(Color.White, headR * 0.16f, Offset(ex, eyeY))
            drawCircle(IllustrationInk, headR * 0.105f, Offset(ex, eyeY))
            drawCircle(Color.White, headR * 0.042f, Offset(ex - headR * 0.03f, eyeY - headR * 0.03f))
        }
    }

    // Cheeks
    drawCircle(CheekRosy.copy(alpha = 0.55f), headR * 0.17f, Offset(cx - headR * 0.56f, headCy + headR * 0.24f))
    drawCircle(CheekRosy.copy(alpha = 0.55f), headR * 0.17f, Offset(cx + headR * 0.56f, headCy + headR * 0.24f))

    // Cute Nose
    drawCircle(SkinShadow.copy(alpha = 0.72f), headR * 0.10f, Offset(cx, headCy + headR * 0.18f))

    // Friendly Mouth (shows teeth/tongue cleanly when highlighted!)
    val showOpenMouth = highlightedId in setOf("body_mouth", "body_teeth", "body_tongue", "body_lips")
    if (showOpenMouth) {
        drawArc(
            color = LipWarm,
            startAngle = 0f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - headR * 0.28f, headCy + headR * 0.28f),
            size = Size(headR * 0.56f, headR * 0.42f)
        )
        drawRoundRect(
            color = Color.White,
            topLeft = Offset(cx - headR * 0.19f, headCy + headR * 0.48f),
            size = Size(headR * 0.38f, headR * 0.09f),
            cornerRadius = CornerRadius(headR * 0.04f, headR * 0.04f)
        )
        drawOval(
            color = Color(0xFFFF7D98),
            topLeft = Offset(cx - headR * 0.12f, headCy + headR * 0.56f),
            size = Size(headR * 0.24f, headR * 0.12f)
        )
    } else {
        val smilePath = Path().apply {
            moveTo(cx - headR * 0.26f, headCy + headR * 0.42f)
            quadraticTo(cx, headCy + headR * 0.62f, cx + headR * 0.26f, headCy + headR * 0.42f)
        }
        drawPath(
            path = smilePath,
            color = IllustrationInk,
            style = Stroke(width = headR * 0.085f, cap = StrokeCap.Round)
        )
    }
}

private fun DrawScope.drawFriendlyFace(
    w: Float,
    h: Float,
    isBlinking: Boolean,
    highlightedId: String?,
    breathe: Float
) {
    val cx = w * 0.50f
    val cy = h * 0.52f + breathe * minOf(w, h) * 0.005f
    val r = minOf(w, h) * 0.35f

    // Neck base
    drawRoundRect(
        color = SkinShadow,
        topLeft = Offset(cx - r * 0.28f, cy + r * 0.72f),
        size = Size(r * 0.56f, r * 0.48f),
        cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
    )

    // Ears
    listOf(-1f, 1f).forEach { dir ->
        val earX = cx + dir * r * 1.0f
        val earY = cy - r * 0.02f
        drawOval(
            brush = skinBrush(earX, earY, r * 0.25f),
            topLeft = Offset(earX - r * 0.17f, earY - r * 0.24f),
            size = Size(r * 0.34f, r * 0.48f)
        )
        drawOval(
            color = SkinShadow.copy(alpha = 0.48f),
            topLeft = Offset(earX - r * 0.08f, earY - r * 0.13f),
            size = Size(r * 0.16f, r * 0.26f)
        )
    }

    // Face Sphere
    drawCircle(
        brush = skinBrush(cx, cy, r),
        radius = r,
        center = Offset(cx, cy)
    )

    // Soft Top Hair
    drawArc(
        brush = Brush.verticalGradient(listOf(HairHighlight, HairBrown)),
        startAngle = 190f,
        sweepAngle = 160f,
        useCenter = true,
        topLeft = Offset(cx - r * 1.03f, cy - r * 1.10f),
        size = Size(r * 2.06f, r * 1.42f)
    )
    drawCircle(HairBrown, r * 0.28f, Offset(cx - r * 0.25f, cy - r * 0.86f))
    drawCircle(HairHighlight, r * 0.24f, Offset(cx + r * 0.22f, cy - r * 0.82f))

    // Eyebrows
    val eyeSpread = r * 0.36f
    val eyeY = cy - r * 0.18f
    listOf(-1f, 1f).forEach { dir ->
        val ex = cx + dir * eyeSpread
        val browPath = Path().apply {
            moveTo(ex - r * 0.16f, eyeY - r * 0.22f)
            quadraticTo(ex, eyeY - r * 0.30f, ex + r * 0.16f, eyeY - r * 0.22f)
        }
        drawPath(
            path = browPath,
            color = HairBrown,
            style = Stroke(width = r * 0.075f, cap = StrokeCap.Round)
        )
    }

    // Big Expressive Eyes
    listOf(-1f, 1f).forEach { dir ->
        val ex = cx + dir * eyeSpread
        if (isBlinking) {
            drawLine(
                color = IllustrationInk,
                start = Offset(ex - r * 0.14f, eyeY),
                end = Offset(ex + r * 0.14f, eyeY),
                strokeWidth = r * 0.07f,
                cap = StrokeCap.Round
            )
        } else {
            drawCircle(Color.White, r * 0.175f, Offset(ex, eyeY))
            drawCircle(IllustrationInk, r * 0.115f, Offset(ex, eyeY))
            drawCircle(Color.White, r * 0.045f, Offset(ex - r * 0.035f, eyeY - r * 0.04f))
        }
    }

    // Rosy Cheeks
    drawCircle(CheekRosy.copy(alpha = 0.58f), r * 0.19f, Offset(cx - r * 0.58f, cy + r * 0.16f))
    drawCircle(CheekRosy.copy(alpha = 0.58f), r * 0.19f, Offset(cx + r * 0.58f, cy + r * 0.16f))

    // Cute Button Nose
    drawCircle(
        brush = skinBrush(cx, cy + r * 0.05f, r * 0.16f),
        radius = r * 0.115f,
        center = Offset(cx, cy + r * 0.06f)
    )

    // Smiling Mouth with clear Lips, Teeth & Tongue
    val mouthTop = cy + r * 0.27f
    // Upper lip curve
    drawRoundRect(
        color = LipWarm,
        topLeft = Offset(cx - r * 0.31f, mouthTop - r * 0.04f),
        size = Size(r * 0.62f, r * 0.11f),
        cornerRadius = CornerRadius(r * 0.06f, r * 0.06f)
    )
    // Open happy mouth cavity
    drawArc(
        color = Color(0xFFA83E52),
        startAngle = 0f,
        sweepAngle = 180f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.30f, mouthTop - r * 0.18f),
        size = Size(r * 0.60f, r * 0.54f)
    )
    // Sparkly white Teeth row
    drawRoundRect(
        color = Color.White,
        topLeft = Offset(cx - r * 0.22f, mouthTop + r * 0.05f),
        size = Size(r * 0.44f, r * 0.105f),
        cornerRadius = CornerRadius(r * 0.04f, r * 0.04f)
    )
    // Cute pink Tongue
    drawOval(
        color = Color(0xFFFF7D98),
        topLeft = Offset(cx - r * 0.15f, mouthTop + r * 0.17f),
        size = Size(r * 0.30f, r * 0.145f)
    )
    // Lower lip outline
    drawArc(
        color = LipWarm,
        startAngle = 12f,
        sweepAngle = 156f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.31f, mouthTop - r * 0.18f),
        size = Size(r * 0.62f, r * 0.58f),
        style = Stroke(width = r * 0.055f, cap = StrokeCap.Round)
    )

    // Chin dimple highlight
    val chinGlow = if (highlightedId == "body_chin") 0.85f else 0.45f
    drawArc(
        color = SkinShadow.copy(alpha = chinGlow),
        startAngle = 25f,
        sweepAngle = 130f,
        useCenter = false,
        topLeft = Offset(cx - r * 0.16f, cy + r * 0.72f),
        size = Size(r * 0.32f, r * 0.14f),
        style = Stroke(width = r * 0.045f, cap = StrokeCap.Round)
    )
}
