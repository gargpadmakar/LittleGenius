package com.example.ui.components

import androidx.compose.animation.Crossfade
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.domain.model.BodyPartItem
import com.example.domain.model.BodySafetyZone
import com.example.domain.model.BodySafetyZoneLevel
import com.example.domain.model.BodySection
import com.example.ui.theme.AppTheme
import com.example.ui.theme.DevanagariFontFamily
import com.example.ui.theme.IllustrationInk
import com.example.ui.theme.LocalAnimationsActive
import kotlin.math.hypot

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

private val MirrorTapOnlyIds = setOf("body_mouth")

/**
 * Interactive real-baby visual guide with pixel-calibrated anatomical hotspots, pulsing selection
 * rings, and clean bilingual ("English · हिन्दी") pointer callouts mapped over a shared 1:1 frame.
 */
@Composable
fun HumanBodyIllustration(
    section: BodySection,
    interactiveParts: List<BodyPartItem>,
    highlightedPart: BodyPartItem?,
    highlightAccent: Color,
    onPartTapped: ((BodyPartItem) -> Unit)? = null,
    showHotspotDots: Boolean = true,
    showLabelCallout: Boolean = true,
    safetyZones: List<BodySafetyZone> = emptyList(),
    highlightedSafetyZone: BodySafetyZone? = null,
    onSafetyZoneTapped: ((BodySafetyZone) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val animationsActive = LocalAnimationsActive.current
    val colors = AppTheme.colors
    val textMeasurer = rememberTextMeasurer()

    val infinite = rememberInfiniteTransition(label = "baby_highlight_pulse")
    val pulse by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1150, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "ring_pulse"
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    val breathe by if (animationsActive) {
        infinite.animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(2600, easing = FastOutSlowInEasing),
                repeatMode = RepeatMode.Reverse
            ),
            label = "baby_gentle_motion"
        )
    } else {
        remember { mutableFloatStateOf(0.5f) }
    }

    val targetX = when {
        highlightedSafetyZone != null -> highlightedSafetyZone.anchorX
        highlightedPart == null -> 0.5f
        section == BodySection.FACE_PARTS -> highlightedPart.faceAnchorX
        else -> highlightedPart.bodyAnchorX
    }
    val targetY = when {
        highlightedSafetyZone != null -> highlightedSafetyZone.anchorY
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

    val tapModifier = when {
        onSafetyZoneTapped != null && safetyZones.isNotEmpty() -> {
            Modifier.pointerInput(safetyZones) {
                detectTapGestures { offset ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    val s = minOf(w, h)
                    val ox = (w - s) * 0.5f
                    val oy = (h - s) * 0.5f
                    val nx = ((offset.x - ox) / s).coerceIn(0f, 1f)
                    val ny = ((offset.y - oy) / s).coerceIn(0f, 1f)
                    findNearestSafetyZone(nx, ny, safetyZones)?.let { onSafetyZoneTapped(it) }
                }
            }
        }
        onPartTapped != null && interactiveParts.isNotEmpty() -> {
            Modifier.pointerInput(section, interactiveParts) {
                detectTapGestures { offset ->
                    val w = size.width.toFloat().coerceAtLeast(1f)
                    val h = size.height.toFloat().coerceAtLeast(1f)
                    val s = minOf(w, h)
                    val ox = (w - s) * 0.5f
                    val oy = (h - s) * 0.5f
                    val nx = ((offset.x - ox) / s).coerceIn(0f, 1f)
                    val ny = ((offset.y - oy) / s).coerceIn(0f, 1f)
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
        }
        else -> Modifier
    }

    val desc = if (section == BodySection.FACE_PARTS) {
        "Real smiling baby close-up face portrait${highlightedPart?.let { " highlighting ${it.englishName}" } ?: ""}"
    } else {
        "Real smiling baby full body portrait${highlightedPart?.let { " highlighting ${it.englishName}" } ?: ""}"
    }

    BoxWithConstraints(
        modifier = modifier
            .semantics { contentDescription = desc }
            .then(tapModifier),
        contentAlignment = Alignment.Center
    ) {
        val squareSide = minOf(maxWidth, maxHeight)

        // Centered 1:1 photorealistic baby frame so photo coordinates and overlays never drift
        Surface(
            shape = RoundedCornerShape(24.dp),
            color = colors.surface,
            border = BorderStroke(1.5.dp, highlightAccent.copy(alpha = 0.28f)),
            shadowElevation = 4.dp,
            modifier = Modifier
                .size(squareSide)
                .graphicsLayer {
                    val scale = 1f + breathe * 0.006f
                    scaleX = scale
                    scaleY = scale
                }
        ) {
            Box(modifier = Modifier.fillMaxSize()) {
                Crossfade(targetState = section, label = "baby_photo_crossfade") { activeSection ->
                    val drawableId = if (activeSection == BodySection.FACE_PARTS) {
                        R.drawable.img_baby_face_1797247681199
                    } else {
                        R.drawable.img_baby_full_body_1797247683535
                    }
                    Image(
                        painter = painterResource(id = drawableId),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.fillMaxSize()
                    )
                }

                // Soft theme harmony filter in Dark or Baby Eye Comfort mode so backdrop never glares
                if (colors.isDark) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.background.copy(alpha = 0.14f))
                    )
                }
                if (colors.isEyeComfort && colors.eyeShieldTint.alpha > 0f) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(colors.eyeShieldTint.copy(alpha = (colors.eyeShieldTint.alpha * 1.15f).coerceAtMost(0.25f)))
                    )
                }
            }
        }

        // Full-bounds overlay canvas for hotspot pins, glowing selection rings, and floating pointer callouts
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            val s = minOf(w, h)
            val ox = (w - s) * 0.5f
            val oy = (h - s) * 0.5f
            fun px(nx: Float): Float = ox + nx * s
            fun py(ny: Float): Float = oy + ny * s

            if (safetyZones.isNotEmpty()) {
                // Soft dashed protective shields illustrating the Swimsuit Rule over covered areas
                val dash = PathEffect.dashPathEffect(floatArrayOf(12f, 8f), 0f)
                val chestRectTopLeft = Offset(px(0.382f), py(0.305f))
                val chestRectSize = Size(s * 0.236f, s * 0.145f)
                drawRoundRect(
                    color = colors.danger.copy(alpha = 0.14f),
                    topLeft = chestRectTopLeft,
                    size = chestRectSize,
                    cornerRadius = CornerRadius(s * 0.036f, s * 0.036f)
                )
                drawRoundRect(
                    color = colors.danger.copy(alpha = 0.72f),
                    topLeft = chestRectTopLeft,
                    size = chestRectSize,
                    cornerRadius = CornerRadius(s * 0.036f, s * 0.036f),
                    style = Stroke(width = 2.dp.toPx(), pathEffect = dash)
                )

                val shortsRectTopLeft = Offset(px(0.372f), py(0.558f))
                val shortsRectSize = Size(s * 0.256f, s * 0.155f)
                drawRoundRect(
                    color = colors.danger.copy(alpha = 0.14f),
                    topLeft = shortsRectTopLeft,
                    size = shortsRectSize,
                    cornerRadius = CornerRadius(s * 0.036f, s * 0.036f)
                )
                drawRoundRect(
                    color = colors.danger.copy(alpha = 0.72f),
                    topLeft = shortsRectTopLeft,
                    size = shortsRectSize,
                    cornerRadius = CornerRadius(s * 0.036f, s * 0.036f),
                    style = Stroke(width = 2.dp.toPx(), pathEffect = dash)
                )

                // Color-coded zone hotspot pins
                safetyZones.forEach { zone ->
                    val pinColor = when (zone.zoneLevel) {
                        BodySafetyZoneLevel.SAFE -> colors.success
                        BodySafetyZoneLevel.ASK_FIRST -> colors.warning
                        BodySafetyZoneLevel.PRIVATE_NO_TOUCH -> colors.danger
                    }
                    if (zone.id != highlightedSafetyZone?.id) {
                        drawHotspotPin(Offset(px(zone.anchorX), py(zone.anchorY)), s, colors.surface, pinColor)
                        if (zone.isSymmetric && zone.anchorX < 0.47f) {
                            drawHotspotPin(Offset(px(1f - zone.anchorX), py(zone.anchorY)), s, colors.surface, pinColor)
                        }
                    }
                }

                if (highlightedSafetyZone != null) {
                    val zoneAccent = when (highlightedSafetyZone.zoneLevel) {
                        BodySafetyZoneLevel.SAFE -> colors.success
                        BodySafetyZoneLevel.ASK_FIRST -> colors.warning
                        BodySafetyZoneLevel.PRIVATE_NO_TOUCH -> colors.danger
                    }
                    val ringRadius = s * 0.040f * (1f + pulse * 0.18f)
                    val activePos = Offset(px(animX), py(animY))
                    drawHighlightHalo(activePos, ringRadius, zoneAccent)
                    if (highlightedSafetyZone.isSymmetric && animX < 0.47f) {
                        drawHighlightHalo(Offset(px(1f - animX), py(animY)), ringRadius, zoneAccent)
                    }
                    if (showLabelCallout) {
                        drawPartCallout(
                            anchor = activePos,
                            anchorNormX = animX,
                            squareLeft = ox,
                            squareSize = s,
                            ringRadius = ringRadius,
                            canvasWidth = w,
                            canvasHeight = h,
                            label = "${highlightedSafetyZone.zoneLevel.hindiLabel}",
                            accent = zoneAccent,
                            pillBackground = colors.surface.copy(alpha = 0.96f),
                            textColor = colors.textPrimary,
                            textMeasurer = textMeasurer
                        )
                    }
                }
            } else {
                // Interactive hotspot pins directly over calibrated baby landmarks
                if (showHotspotDots) {
                    interactiveParts.forEach { item ->
                        val ax = if (section == BodySection.FACE_PARTS) item.faceAnchorX else item.bodyAnchorX
                        val ay = if (section == BodySection.FACE_PARTS) item.faceAnchorY else item.bodyAnchorY
                        val isSelected = item.id == highlightedPart?.id
                        if (!isSelected) {
                            drawHotspotPin(Offset(px(ax), py(ay)), s, colors.surface, highlightAccent)
                            if (item.id in SymmetricBodyIds && ax < 0.47f) {
                                drawHotspotPin(Offset(px(1f - ax), py(ay)), s, colors.surface, highlightAccent)
                            }
                        }
                    }
                }

                // Highlighted pulsing focus halo + pointer callout
                if (highlightedPart != null) {
                    val baseRadius = s * (if (section == BodySection.FACE_PARTS) 0.048f else 0.036f)
                    val ringRadius = baseRadius * (1f + pulse * 0.18f)
                    val activePos = Offset(px(animX), py(animY))
                    drawHighlightHalo(activePos, ringRadius, highlightAccent)

                    if (highlightedPart.id in SymmetricBodyIds && animX < 0.47f) {
                        val mirroredPos = Offset(px(1f - animX), py(animY))
                        drawHighlightHalo(mirroredPos, ringRadius, highlightAccent)
                    }

                    if (showLabelCallout) {
                        drawPartCallout(
                            anchor = activePos,
                            anchorNormX = animX,
                            squareLeft = ox,
                            squareSize = s,
                            ringRadius = ringRadius,
                            canvasWidth = w,
                            canvasHeight = h,
                            label = "${highlightedPart.englishName} · ${highlightedPart.hindiName}",
                            accent = highlightAccent,
                            pillBackground = colors.surface.copy(alpha = 0.96f),
                            textColor = colors.textPrimary,
                            textMeasurer = textMeasurer
                        )
                    }
                }
            }
        }
    }
}

private fun findNearestSafetyZone(
    nx: Float,
    ny: Float,
    zones: List<BodySafetyZone>
): BodySafetyZone? {
    var bestZone: BodySafetyZone? = null
    var bestDistance = Float.MAX_VALUE
    zones.forEach { zone ->
        val dPrimary = hypot(nx - zone.anchorX, ny - zone.anchorY)
        val dMirror = if (zone.isSymmetric && zone.anchorX < 0.47f) {
            hypot(nx - (1f - zone.anchorX), ny - zone.anchorY)
        } else {
            Float.MAX_VALUE
        }
        val d = minOf(dPrimary, dMirror)
        if (d < bestDistance) {
            bestDistance = d
            bestZone = zone
        }
    }
    return if (bestDistance <= 0.25f) bestZone else null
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
        val dMirror = if ((item.id in SymmetricBodyIds || item.id in MirrorTapOnlyIds) && ax < 0.47f) {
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
    return if (bestDistance <= 0.22f) bestItem else null
}

private fun DrawScope.drawHotspotPin(
    center: Offset,
    s: Float,
    surfaceColor: Color,
    accent: Color
) {
    drawCircle(
        color = IllustrationInk.copy(alpha = 0.22f),
        radius = s * 0.0135f,
        center = center
    )
    drawCircle(
        color = surfaceColor.copy(alpha = 0.92f),
        radius = s * 0.011f,
        center = center
    )
    drawCircle(
        color = accent,
        radius = s * 0.0062f,
        center = center
    )
}

private fun DrawScope.drawHighlightHalo(center: Offset, radius: Float, accent: Color) {
    // Soft radial spotlight aura on the baby's active feature
    drawCircle(
        brush = Brush.radialGradient(
            colors = listOf(
                accent.copy(alpha = 0.26f),
                accent.copy(alpha = 0.10f),
                Color.Transparent
            ),
            center = center,
            radius = radius * 1.65f
        ),
        radius = radius * 1.65f,
        center = center
    )
    drawCircle(
        color = Color.White.copy(alpha = 0.94f),
        radius = radius * 1.08f,
        center = center,
        style = Stroke(width = radius * 0.15f)
    )
    drawCircle(
        color = accent,
        radius = radius,
        center = center,
        style = Stroke(width = radius * 0.22f)
    )
}

private fun DrawScope.drawPartCallout(
    anchor: Offset,
    anchorNormX: Float,
    squareLeft: Float,
    squareSize: Float,
    ringRadius: Float,
    canvasWidth: Float,
    canvasHeight: Float,
    label: String,
    accent: Color,
    pillBackground: Color,
    textColor: Color,
    textMeasurer: TextMeasurer
) {
    val style = TextStyle(
        color = textColor,
        fontSize = 12.5.sp,
        fontWeight = FontWeight.Bold,
        fontFamily = DevanagariFontFamily
    )
    val measured = textMeasurer.measure(text = label, style = style, maxLines = 1)
    val padH = 10.dp.toPx()
    val padV = 5.dp.toPx()
    val pillW = measured.size.width + padH * 2f
    val pillH = measured.size.height + padV * 2f
    val margin = 6.dp.toPx()

    // Place left for left-side anchors, and cleanly outside the center torso/face for center anchors
    val placeOnLeft = anchorNormX < 0.45f
    val horizontalGap = if (anchorNormX in 0.45f..0.55f) {
        maxOf(ringRadius + 18.dp.toPx(), squareSize * 0.14f)
    } else {
        ringRadius + 14.dp.toPx()
    }
    val rawLeft = if (placeOnLeft) {
        minOf(anchor.x - horizontalGap - pillW, squareLeft + squareSize * 0.26f - pillW)
    } else {
        maxOf(anchor.x + horizontalGap, squareLeft + squareSize * 0.63f)
    }
    val pillLeft = rawLeft.coerceIn(margin, (canvasWidth - pillW - margin).coerceAtLeast(margin))
    val pillTop = (anchor.y - pillH * 0.5f).coerceIn(margin, (canvasHeight - pillH - margin).coerceAtLeast(margin))

    val pillEdgeX = if (pillLeft + pillW * 0.5f < anchor.x) pillLeft + pillW else pillLeft
    val pillEdgeY = pillTop + pillH * 0.5f

    val dx = pillEdgeX - anchor.x
    val dy = pillEdgeY - anchor.y
    val dist = hypot(dx, dy).coerceAtLeast(1f)
    val startOffset = Offset(
        anchor.x + (dx / dist) * (ringRadius * 1.05f),
        anchor.y + (dy / dist) * (ringRadius * 1.05f)
    )

    if (dist > ringRadius * 1.15f) {
        drawLine(
            color = accent.copy(alpha = 0.90f),
            start = startOffset,
            end = Offset(pillEdgeX, pillEdgeY),
            strokeWidth = 2.dp.toPx(),
            cap = StrokeCap.Round
        )
    }

    drawRoundRect(
        color = IllustrationInk.copy(alpha = 0.12f),
        topLeft = Offset(pillLeft + 1.5.dp.toPx(), pillTop + 2.dp.toPx()),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f)
    )
    drawRoundRect(
        color = pillBackground,
        topLeft = Offset(pillLeft, pillTop),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f)
    )
    drawRoundRect(
        color = accent,
        topLeft = Offset(pillLeft, pillTop),
        size = Size(pillW, pillH),
        cornerRadius = CornerRadius(pillH * 0.5f, pillH * 0.5f),
        style = Stroke(width = 1.6.dp.toPx())
    )
    drawText(
        textLayoutResult = measured,
        topLeft = Offset(pillLeft + padH, pillTop + padV)
    )
}
