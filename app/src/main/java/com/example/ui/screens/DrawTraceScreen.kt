package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.automirrored.rounded.Undo
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Brush
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.audio.AudioEngine
import com.example.data.curriculum.AdvancedCurriculumCatalog
import com.example.domain.model.LearningCategory
import com.example.domain.model.MascotMood
import com.example.domain.model.TraceGroup
import com.example.domain.model.TraceTemplateItem
import com.example.ui.components.*
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.sin

private data class DrawnStroke(
    val points: List<Offset>,
    val color: Color,
    val widthPx: Float,
    val cachedPath: Path = buildSmoothStrokePath(points)
)

private fun buildSmoothStrokePath(points: List<Offset>): Path {
    val path = Path()
    if (points.size <= 1) return path
    path.moveTo(points.first().x, points.first().y)
    for (i in 1 until points.size) {
        val mid = Offset(
            (points[i - 1].x + points[i].x) * 0.5f,
            (points[i - 1].y + points[i].y) * 0.5f
        )
        path.quadraticTo(points[i - 1].x, points[i - 1].y, mid.x, mid.y)
    }
    path.lineTo(points.last().x, points.last().y)
    return path
}

@Composable
fun DrawTraceScreen(
    starsCount: Int,
    voiceEnabled: Boolean,
    autoSpeakOnCard: Boolean,
    audioEngine: AudioEngine,
    onModuleVisited: (LearningCategory) -> Unit,
    onCardViewed: (String, LearningCategory, String, Int) -> Unit,
    onActivityCompleted: (LearningCategory) -> Unit,
    onToggleVoice: () -> Unit,
    onOpenStars: () -> Unit,
    onBack: () -> Unit
) {
    val windowInfo = rememberWindowAdaptiveInfo()
    val colors = AppTheme.colors
    val scope = rememberCoroutineScope()
    val isSpeaking by audioEngine.isSpeaking.collectAsState()

    var selectedGroup by remember { mutableStateOf(TraceGroup.ENGLISH_AZ) }
    var selectedItemIndex by remember(selectedGroup) { mutableIntStateOf(0) }
    var activeGuideStrokeIndex by remember(selectedGroup, selectedItemIndex) { mutableIntStateOf(0) }
    var drawnStrokes by remember(selectedGroup, selectedItemIndex) { mutableStateOf<List<DrawnStroke>>(emptyList()) }
    val activePoints = remember(selectedGroup, selectedItemIndex) { ArrayList<Offset>(64) }
    val activePath = remember(selectedGroup, selectedItemIndex) { Path() }
    var activeDrawTick by remember(selectedGroup, selectedItemIndex) { mutableIntStateOf(0) }
    var celebrate by remember { mutableStateOf(false) }
    var scrollOnlyMode by remember { mutableStateOf(false) }

    val crayonColors = remember(colors) {
        listOf(
            colors.primary,
            colors.secondary,
            colors.info,
            colors.tertiary,
            colors.highlight,
            colors.lavender,
            colors.berry
        )
    }
    var selectedCrayonIndex by remember { mutableIntStateOf(0) }
    var thickBrush by remember { mutableStateOf(true) }

    val groupItems: List<TraceTemplateItem> = remember(selectedGroup) {
        when (selectedGroup) {
            TraceGroup.ENGLISH_AZ -> AdvancedCurriculumCatalog.englishTraceItems
            TraceGroup.HINDI_SWAR -> AdvancedCurriculumCatalog.hindiSwarTraceItems
            TraceGroup.HINDI_VYANJAN -> AdvancedCurriculumCatalog.hindiVyanjanTraceItems
            TraceGroup.NUMBERS -> AdvancedCurriculumCatalog.numberTraceItems
            TraceGroup.SHAPES -> AdvancedCurriculumCatalog.shapeTraceItems
            TraceGroup.SIMPLE_DRAWING -> AdvancedCurriculumCatalog.simpleDrawingTraceItems
            TraceGroup.FREE_DRAW -> emptyList()
        }
    }

    val currentItem = groupItems.getOrNull(selectedItemIndex.coerceIn(0, maxOf(0, groupItems.lastIndex)))
    val mascotMessage = when {
        celebrate -> "Yay! Beautiful tracing, Little Artist!"
        selectedGroup == TraceGroup.FREE_DRAW -> "Free Draw! Pick any color and draw what makes you happy!"
        currentItem != null -> {
            val guide = currentItem.strokes.getOrNull(activeGuideStrokeIndex)
            guide?.hintText ?: currentItem.spokenPrompt
        }
        else -> "Follow the glowing dots with your finger!"
    }

    LaunchedEffect(Unit) {
        onModuleVisited(LearningCategory.DRAW_TRACE)
    }

    DisposableEffect(Unit) {
        onDispose { audioEngine.stopSpeaking() }
    }

    LaunchedEffect(selectedGroup, selectedItemIndex) {
        if (currentItem != null) {
            onCardViewed(currentItem.id, LearningCategory.DRAW_TRACE, "Trace ${currentItem.label}", selectedItemIndex)
            if (autoSpeakOnCard) {
                audioEngine.speakAuto(currentItem.spokenPrompt)
            }
        }
    }

    val brushColor = crayonColors[selectedCrayonIndex % crayonColors.size]
    val brushStrokeWidth = if (thickBrush) 26f else 14f

    val scrollChrome = windowInfo.isWearOs || windowInfo.heightDp < 440.dp

    @Composable
    fun CanvasPane(
        modifier: Modifier = Modifier,
        fillRemainingCanvasHeight: Boolean = false,
        showInlinePrevNext: Boolean = false
    ) {
        val activeStrokeCount = drawnStrokes.size
        val guideStrokeCount = currentItem?.strokes?.size ?: 0
        val borderColor = currentItem?.let { colors.flashcardAccent(it.accentColor) } ?: colors.primary

        Column(
            modifier = modifier,
            verticalArrangement = Arrangement.spacedBy(8.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            // Template Header + Audio (+ inline Prev/Next on phones so canvas stays pinned without scrolling)
            Surface(
                shape = RoundedCornerShape(LittleGeniusRadii.card),
                color = colors.surface,
                border = BorderStroke(1.5.dp, borderColor.copy(alpha = 0.45f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    if (showInlinePrevNext && groupItems.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                audioEngine.playNext()
                                selectedItemIndex = if (selectedItemIndex > 0) selectedItemIndex - 1 else groupItems.lastIndex
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("draw_prev_inline")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                contentDescription = "Previous item",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .padding(start = if (showInlinePrevNext) 2.dp else 6.dp)
                    ) {
                        Text(
                            text = if (selectedGroup == TraceGroup.FREE_DRAW) "Free Art Studio" else "Trace: ${currentItem?.label.orEmpty()}",
                            style = MaterialTheme.typography.titleMedium.copy(
                                fontSize = if (windowInfo.isSmallPhone) 16.sp else 18.sp
                            ),
                            color = colors.textPrimary,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val subtitleText = when {
                            scrollChrome && scrollOnlyMode -> "Scroll mode — drag freely"
                            currentItem != null && currentItem.hindiLabel.isNotBlank() ->
                                "${currentItem.hindiLabel} · Step ${(activeGuideStrokeIndex + 1).coerceAtMost(maxOf(1, guideStrokeCount))}/${maxOf(1, guideStrokeCount)}"
                            else -> mascotMessage
                        }
                        Text(
                            text = subtitleText,
                            style = MaterialTheme.typography.bodySmall.copy(
                                fontFamily = fontFamilyFor(subtitleText, NunitoFontFamily),
                                lineHeight = if (subtitleText.containsDevanagari()) 19.sp else 16.sp
                            ),
                            color = colors.textSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    if (scrollChrome) {
                        Surface(
                            onClick = {
                                audioEngine.playTap()
                                scrollOnlyMode = !scrollOnlyMode
                            },
                            shape = RoundedCornerShape(50),
                            color = if (scrollOnlyMode) colors.infoContainer else colors.surfaceElevated,
                            border = BorderStroke(1.dp, if (scrollOnlyMode) colors.info else colors.outline),
                            modifier = Modifier
                                .heightIn(min = 48.dp)
                                .testTag("draw_scroll_lock_toggle")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(4.dp)
                            ) {
                                Icon(
                                    imageVector = if (scrollOnlyMode) Icons.Rounded.PanTool else Icons.Rounded.Brush,
                                    contentDescription = if (scrollOnlyMode) "Switch to draw mode" else "Switch to scroll mode",
                                    tint = if (scrollOnlyMode) colors.info else borderColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Text(
                                    text = if (scrollOnlyMode) "Scroll" else "Draw",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    softWrap = false
                                )
                            }
                        }
                    }

                    IconButton(
                        onClick = {
                            audioEngine.playTap()
                            val phrase = currentItem?.spokenPrompt ?: "Draw anything you imagine!"
                            audioEngine.speakAuto(phrase)
                        },
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("draw_hear_guide")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = "Hear tracing guide",
                            tint = borderColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    if (showInlinePrevNext && groupItems.isNotEmpty()) {
                        IconButton(
                            onClick = {
                                audioEngine.playNext()
                                selectedItemIndex = (selectedItemIndex + 1) % groupItems.size
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("draw_next_inline")
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                                contentDescription = "Next item",
                                tint = colors.textPrimary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }
                }
            }

            val gridDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(18f, 14f), 0f) }
            val guideDashEffect = remember { PathEffect.dashPathEffect(floatArrayOf(22f, 18f), 0f) }
            val reusableGuidePath = remember { Path() }

            // Interactive Drawing Canvas (stationary inside non-scrolling layouts; multi-touch cancels accidental scroll strokes)
            val canvasContainerModifier = if (fillRemainingCanvasHeight) {
                Modifier
                    .weight(1f)
                    .fillMaxWidth()
            } else {
                Modifier.fillMaxWidth()
            }
            BoxWithConstraints(
                modifier = canvasContainerModifier,
                contentAlignment = Alignment.Center
            ) {
                val maxCanvasHeight = when {
                    fillRemainingCanvasHeight -> maxHeight.coerceIn(160.dp, 460.dp)
                    windowInfo.isWearOs -> 160.dp
                    windowInfo.heightDp < 440.dp -> 190.dp
                    else -> 280.dp
                }
                val canvasWidth = maxWidth.coerceAtMost(maxCanvasHeight * 1.28f).coerceAtMost(560.dp)
                val canvasHeight = if (fillRemainingCanvasHeight) {
                    maxCanvasHeight.coerceAtMost(canvasWidth * 1.15f).coerceAtLeast(160.dp)
                } else {
                    (canvasWidth * 0.85f).coerceIn(150.dp, maxCanvasHeight)
                }
                val drawingActive = !scrollChrome || !scrollOnlyMode

                Box(
                    modifier = Modifier
                        .width(canvasWidth)
                        .height(canvasHeight)
                        .clip(RoundedCornerShape(LittleGeniusRadii.heroCard))
                        .background(colors.surface)
                        .testTag("draw_trace_canvas")
                        .then(
                            if (drawingActive) {
                                Modifier.pointerInput(selectedGroup, selectedItemIndex, selectedCrayonIndex, thickBrush, drawingActive) {
                                    awaitEachGesture {
                                        val down = awaitFirstDown(requireUnconsumed = false)
                                        val start = Offset(
                                            down.position.x.coerceIn(0f, size.width.toFloat()),
                                            down.position.y.coerceIn(0f, size.height.toFloat())
                                        )
                                        val primaryId = down.id
                                        var canceledForMultiTouch = false
                                        var startedStroke = false

                                        down.consume()
                                        activePoints.clear()
                                        activePoints.add(start)
                                        activePath.reset()
                                        activePath.moveTo(start.x, start.y)
                                        activeDrawTick++
                                        startedStroke = true

                                        while (true) {
                                            val event = awaitPointerEvent()
                                            val pressedCount = event.changes.count { it.pressed }
                                            if (pressedCount > 1) {
                                                // Two-finger scroll/gesture detected: cancel accidental line cleanly
                                                canceledForMultiTouch = true
                                                activePoints.clear()
                                                activePath.reset()
                                                activeDrawTick++
                                                break
                                            }
                                            val primary = event.changes.firstOrNull { it.id == primaryId }
                                            if (primary == null || !primary.pressed) {
                                                break
                                            }
                                            primary.consume()
                                            val pos = Offset(
                                                primary.position.x.coerceIn(0f, size.width.toFloat()),
                                                primary.position.y.coerceIn(0f, size.height.toFloat())
                                            )
                                            val prev = activePoints.lastOrNull()
                                            if (prev == null) {
                                                activePoints.add(pos)
                                                activePath.reset()
                                                activePath.moveTo(pos.x, pos.y)
                                                activeDrawTick++
                                            } else if ((pos - prev).getDistanceSquared() >= 16f) {
                                                val mid = Offset((prev.x + pos.x) * 0.5f, (prev.y + pos.y) * 0.5f)
                                                activePath.quadraticTo(prev.x, prev.y, mid.x, mid.y)
                                                activePoints.add(pos)
                                                activeDrawTick++
                                            }
                                        }

                                        if (!canceledForMultiTouch && startedStroke && activePoints.isNotEmpty()) {
                                            drawnStrokes = drawnStrokes + DrawnStroke(
                                                points = activePoints.toList(),
                                                color = brushColor,
                                                widthPx = brushStrokeWidth
                                            )
                                            activePoints.clear()
                                            activePath.reset()
                                            activeDrawTick++
                                            if (currentItem != null && activeGuideStrokeIndex + 1 < currentItem.strokes.size) {
                                                activeGuideStrokeIndex++
                                                audioEngine.playTap()
                                            }
                                        } else {
                                            activePoints.clear()
                                            activePath.reset()
                                            activeDrawTick++
                                        }
                                    }
                                }
                            } else {
                                Modifier
                            }
                        )
                ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    // Read draw tick so pointer drags invalidate only DrawScope without recomposing surrounding UI
                    activeDrawTick

                    // Subtle soft grid guidelines
                    val w = size.width
                    val h = size.height
                    drawRect(color = colors.surface)
                    drawLine(
                        color = colors.outline.copy(alpha = 0.25f),
                        start = Offset(0f, h * 0.5f),
                        end = Offset(w, h * 0.5f),
                        strokeWidth = 3f,
                        pathEffect = gridDashEffect
                    )
                    drawLine(
                        color = colors.outline.copy(alpha = 0.18f),
                        start = Offset(w * 0.5f, 0f),
                        end = Offset(w * 0.5f, h),
                        strokeWidth = 3f,
                        pathEffect = gridDashEffect
                    )

                    // Render template dotted strokes + highlight current directional stroke
                    currentItem?.strokes?.forEachIndexed { idx, strokeGuide ->
                        val pts = strokeGuide.points
                        if (pts.size >= 2) {
                            reusableGuidePath.reset()
                            pts.forEachIndexed { pIdx, p ->
                                val ox = p.x * w
                                val oy = p.y * h
                                if (pIdx == 0) reusableGuidePath.moveTo(ox, oy) else reusableGuidePath.lineTo(ox, oy)
                            }
                            val isActive = idx == activeGuideStrokeIndex
                            val isCompleted = idx < activeGuideStrokeIndex
                            drawPath(
                                path = reusableGuidePath,
                                color = when {
                                    isActive -> borderColor.copy(alpha = 0.55f)
                                    isCompleted -> colors.success.copy(alpha = 0.35f)
                                    else -> colors.outline.copy(alpha = 0.42f)
                                },
                                style = Stroke(
                                    width = if (isActive) 18f else 12f,
                                    cap = StrokeCap.Round,
                                    join = StrokeJoin.Round,
                                    pathEffect = guideDashEffect
                                )
                            )

                            if (isActive) {
                                // Start dot
                                val sPt = Offset(pts.first().x * w, pts.first().y * h)
                                drawCircle(colors.highlight, radius = 16f, center = sPt)
                                drawCircle(Color.White, radius = 7f, center = sPt)
                                // Directional arrowhead along first segment
                                val p1 = Offset(pts[1].x * w, pts[1].y * h)
                                val angle = atan2((p1.y - sPt.y), (p1.x - sPt.x))
                                val arrowOrigin = Offset(
                                    sPt.x + cos(angle) * 32f,
                                    sPt.y + sin(angle) * 32f
                                )
                                val arrowLen = 14f
                                val headA = Offset(
                                    arrowOrigin.x - cos(angle - 0.55f) * arrowLen,
                                    arrowOrigin.y - sin(angle - 0.55f) * arrowLen
                                )
                                val headB = Offset(
                                    arrowOrigin.x - cos(angle + 0.55f) * arrowLen,
                                    arrowOrigin.y - sin(angle + 0.55f) * arrowLen
                                )
                                drawLine(borderColor, sPt, arrowOrigin, strokeWidth = 6f, cap = StrokeCap.Round)
                                drawLine(borderColor, arrowOrigin, headA, strokeWidth = 6f, cap = StrokeCap.Round)
                                drawLine(borderColor, arrowOrigin, headB, strokeWidth = 6f, cap = StrokeCap.Round)
                            }
                        }
                    }

                    // Render completed child strokes using cached Path (O(1) draw per completed stroke)
                    for (stroke in drawnStrokes) {
                        val pts = stroke.points
                        if (pts.size == 1) {
                            drawCircle(stroke.color, radius = stroke.widthPx * 0.5f, center = pts.first())
                        } else if (pts.size > 1) {
                            drawPath(
                                path = stroke.cachedPath,
                                color = stroke.color,
                                style = Stroke(width = stroke.widthPx, cap = StrokeCap.Round, join = StrokeJoin.Round)
                            )
                        }
                    }

                    // Render live active stroke incrementally with zero Path/List allocation
                    if (activePoints.size == 1) {
                        drawCircle(brushColor, radius = brushStrokeWidth * 0.5f, center = activePoints[0])
                    } else if (activePoints.size > 1) {
                        drawPath(
                            path = activePath,
                            color = brushColor,
                            style = Stroke(width = brushStrokeWidth, cap = StrokeCap.Round, join = StrokeJoin.Round)
                        )
                    }
                }

                // Frame border overlay
                Surface(
                    shape = RoundedCornerShape(LittleGeniusRadii.heroCard),
                    color = Color.Transparent,
                    border = BorderStroke(2.5.dp, borderColor.copy(alpha = 0.55f)),
                    modifier = Modifier.matchParentSize()
                ) {}
                }
            }

            val fontScale = LocalDensity.current.fontScale

            // Crayon Palette & Brush Size Row
            val crayonStrip: @Composable (Modifier) -> Unit = { stripModifier ->
                LazyRow(
                    modifier = stripModifier,
                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    itemsIndexed(crayonColors) { idx, c ->
                        val selected = idx == selectedCrayonIndex
                        Box(
                            contentAlignment = Alignment.Center,
                            modifier = Modifier.size(48.dp)
                        ) {
                            Surface(
                                onClick = {
                                    audioEngine.playTap()
                                    selectedCrayonIndex = idx
                                },
                                shape = CircleShape,
                                color = Color.Transparent,
                                modifier = Modifier
                                    .size(48.dp)
                                    .platformFocusRing(c, CircleShape)
                                    .testTag("draw_color_$idx")
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        modifier = Modifier
                                            .size(if (selected) 36.dp else 30.dp)
                                            .clip(CircleShape)
                                            .background(c)
                                    )
                                    if (selected) {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.Transparent,
                                            border = BorderStroke(3.dp, colors.textPrimary),
                                            modifier = Modifier.size(40.dp)
                                        ) {}
                                    } else {
                                        Surface(
                                            shape = CircleShape,
                                            color = Color.Transparent,
                                            border = BorderStroke(1.5.dp, colors.outline),
                                            modifier = Modifier.size(30.dp)
                                        ) {}
                                    }
                                }
                            }
                        }
                    }
                }
            }
            val brushChip: @Composable () -> Unit = {
                FilterChip(
                    selected = thickBrush,
                    onClick = {
                        audioEngine.playTap()
                        thickBrush = !thickBrush
                    },
                    label = {
                        Text(
                            text = if (thickBrush) "Crayon" else "Pen",
                            maxLines = 1,
                            softWrap = false,
                            overflow = TextOverflow.Ellipsis
                        )
                    },
                    leadingIcon = { Icon(Icons.Rounded.Brush, contentDescription = null, modifier = Modifier.size(18.dp)) },
                    modifier = Modifier.heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                )
            }
            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackBrushChip = windowInfo.isUltraCompact || maxWidth < 330.dp || fontScale > 1.25f
                if (stackBrushChip) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        verticalArrangement = Arrangement.spacedBy(6.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        crayonStrip(Modifier.fillMaxWidth())
                        brushChip()
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        crayonStrip(Modifier.weight(1f))
                        brushChip()
                    }
                }
            }

            // Canvas Tools: Undo, Clear/Retry, Complete!
            val minTouch = windowInfo.minTouchTarget.coerceAtLeast(48.dp)
            val compactBtnPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp)
            val undoBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                OutlinedButton(
                    onClick = {
                        if (drawnStrokes.isNotEmpty()) {
                            audioEngine.playTap()
                            drawnStrokes = drawnStrokes.dropLast(1)
                            activeGuideStrokeIndex = maxOf(0, activeGuideStrokeIndex - 1)
                        }
                    },
                    enabled = drawnStrokes.isNotEmpty(),
                    contentPadding = compactBtnPadding,
                    modifier = btnModifier
                        .heightIn(min = minTouch)
                        .testTag("draw_undo")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Undo, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Undo",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
            val retryBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                OutlinedButton(
                    onClick = {
                        audioEngine.playTap()
                        drawnStrokes = emptyList()
                        activePoints.clear()
                        activePath.reset()
                        activeDrawTick++
                        activeGuideStrokeIndex = 0
                    },
                    contentPadding = compactBtnPadding,
                    modifier = btnModifier
                        .heightIn(min = minTouch)
                        .testTag("draw_clear")
                ) {
                    Icon(Icons.Rounded.DeleteOutline, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(
                        text = "Retry",
                        maxLines = 1,
                        softWrap = false,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                }
            }
            val doneBtn: @Composable (Modifier) -> Unit = { btnModifier ->
                BouncyPillButton(
                    text = "Done! ★",
                    icon = Icons.Rounded.CheckCircle,
                    containerColor = colors.success,
                    contentColor = colors.contrastContentOn(colors.success),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    maxLines = 1,
                    softWrap = false,
                    onClick = {
                        if (activeStrokeCount > 0 || selectedGroup == TraceGroup.FREE_DRAW) {
                            celebrate = true
                            audioEngine.playCelebrate()
                            val msg = if (currentItem != null) {
                                "Superstar! You traced ${currentItem.label}!"
                            } else {
                                "What a colorful masterpiece!"
                            }
                            audioEngine.speakEnglish(msg)
                            onActivityCompleted(LearningCategory.DRAW_TRACE)
                            scope.launch {
                                delay(1600L)
                                celebrate = false
                            }
                        } else {
                            audioEngine.playGentleHint()
                            audioEngine.speakEnglish("Use your finger to trace on the board first!")
                        }
                    },
                    modifier = btnModifier,
                    testTag = "draw_complete_button"
                )
            }

            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                val stackAll = maxWidth < 230.dp || fontScale > 1.55f
                val stackDoneRow = windowInfo.isUltraCompact || maxWidth < 430.dp || fontScale > 1.15f
                when {
                    stackAll -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            undoBtn(Modifier.fillMaxWidth())
                            retryBtn(Modifier.fillMaxWidth())
                            doneBtn(Modifier.fillMaxWidth())
                        }
                    }
                    stackDoneRow -> {
                        Column(
                            modifier = Modifier.fillMaxWidth(),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                undoBtn(Modifier.weight(1f))
                                retryBtn(Modifier.weight(1f))
                            }
                            doneBtn(Modifier.fillMaxWidth())
                        }
                    }
                    else -> {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            undoBtn(Modifier.weight(1f))
                            retryBtn(Modifier.weight(1f))
                            doneBtn(Modifier.weight(1.3f))
                        }
                    }
                }
            }
        }
    }



    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(colors.background)
    ) {
        Column(
            modifier = if (scrollChrome) {
                Modifier
                    .fillMaxSize()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.fillMaxSize()
            }
        ) {
            ToddlerTopBar(
                title = "Draw & Trace",
                starsCount = starsCount,
                voiceEnabled = voiceEnabled,
                onBackClick = onBack,
                onToggleVoice = onToggleVoice,
                onStarsClick = onOpenStars
            )

            // Trace Group Chips
            Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
                LazyRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = PaddingValues(horizontal = windowInfo.horizontalPadding, vertical = 4.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .widthIn(max = windowInfo.maxReadableWidth)
                ) {
                    itemsIndexed(TraceGroup.entries) { _, grp ->
                        val selected = grp == selectedGroup
                        Surface(
                            onClick = {
                                audioEngine.playTap()
                                selectedGroup = grp
                            },
                            shape = RoundedCornerShape(50),
                            color = if (selected) colors.primary else colors.surface,
                            border = BorderStroke(1.5.dp, if (selected) colors.primary else colors.outline),
                            modifier = Modifier
                                .heightIn(min = windowInfo.minTouchTarget.coerceAtLeast(48.dp))
                                .platformFocusRing(colors.primary, RoundedCornerShape(50))
                                .testTag("draw_group_${grp.id}")
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp)
                            ) {
                                Text(
                                    text = grp.label,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = if (selected) colors.onPrimary else colors.textPrimary,
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }
                }
            }

            if (windowInfo.useTwoPane && !scrollChrome) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .fillMaxWidth()
                        .widthIn(max = windowInfo.maxReadableWidth)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = windowInfo.horizontalPadding, vertical = 8.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Column(
                        modifier = Modifier
                            .weight(0.85f)
                            .verticalScroll(rememberScrollState()),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        MascotSpeechBanner(
                            message = mascotMessage,
                            mood = if (celebrate) MascotMood.CELEBRATING else MascotMood.HAPPY_JUMP,
                            compact = true,
                            isSpeaking = isSpeaking,
                            onMascotTap = {
                                audioEngine.playTap()
                                audioEngine.speakEnglish(mascotMessage)
                            }
                        )
                        if (groupItems.isNotEmpty()) {
                            TraceSelectorCard(
                                groupItems = groupItems,
                                selectedIndex = selectedItemIndex,
                                onSelectIndex = { idx ->
                                    audioEngine.playTap()
                                    selectedItemIndex = idx
                                }
                            )
                        }
                        if (currentItem != null) {
                            val fontScale = LocalDensity.current.fontScale
                            BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                                val stackNav = maxWidth < 250.dp || fontScale > 1.3f
                                val prevBtn: @Composable (Modifier) -> Unit = { m ->
                                    OutlinedButton(
                                        onClick = {
                                            audioEngine.playNext()
                                            selectedItemIndex = if (selectedItemIndex > 0) selectedItemIndex - 1 else groupItems.lastIndex
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = m.heightIn(min = 48.dp)
                                    ) {
                                        Text("← Prev", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                val nextBtn: @Composable (Modifier) -> Unit = { m ->
                                    FilledTonalButton(
                                        onClick = {
                                            audioEngine.playNext()
                                            selectedItemIndex = (selectedItemIndex + 1) % groupItems.size
                                        },
                                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                        modifier = m.heightIn(min = 48.dp)
                                    ) {
                                        Text("Next →", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                    }
                                }
                                if (stackNav) {
                                    Column(
                                        modifier = Modifier.fillMaxWidth(),
                                        verticalArrangement = Arrangement.spacedBy(8.dp)
                                    ) {
                                        prevBtn(Modifier.fillMaxWidth())
                                        nextBtn(Modifier.fillMaxWidth())
                                    }
                                } else {
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                                    ) {
                                        prevBtn(Modifier.weight(1f))
                                        nextBtn(Modifier.weight(1f))
                                    }
                                }
                            }
                        }
                    }

                    CanvasPane(
                        modifier = Modifier
                            .weight(1.35f)
                            .fillMaxHeight(),
                        fillRemainingCanvasHeight = true,
                        showInlinePrevNext = false
                    )
                }
            } else {
                Column(
                    modifier = (if (scrollChrome) {
                        Modifier.fillMaxWidth()
                    } else {
                        Modifier
                            .weight(1f)
                            .fillMaxWidth()
                    })
                        .widthIn(max = windowInfo.maxReadableWidth)
                        .align(Alignment.CenterHorizontally)
                        .padding(horizontal = windowInfo.horizontalPadding, vertical = if (scrollChrome) 6.dp else 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    if (groupItems.isNotEmpty()) {
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            itemsIndexed(groupItems) { idx, item ->
                                val selected = idx == selectedItemIndex
                                val accent = colors.flashcardAccent(item.accentColor)
                                Surface(
                                    onClick = {
                                        audioEngine.playTap()
                                        selectedItemIndex = idx
                                    },
                                    shape = RoundedCornerShape(14.dp),
                                    color = if (selected) accent else colors.surface,
                                    border = BorderStroke(1.5.dp, if (selected) accent else colors.outline),
                                    modifier = Modifier
                                        .heightIn(min = 48.dp)
                                        .platformFocusRing(accent, RoundedCornerShape(14.dp))
                                ) {
                                    Box(
                                        contentAlignment = Alignment.Center,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                                    ) {
                                        Text(
                                            text = item.label,
                                            style = MaterialTheme.typography.titleMedium.copy(
                                                fontFamily = fontFamilyFor(item.label, FredokaFontFamily),
                                                fontSize = 15.sp,
                                                lineHeight = if (item.label.containsDevanagari()) 24.sp else 20.sp
                                            ),
                                            color = if (selected) colors.contrastContentOn(accent) else colors.textPrimary,
                                            fontWeight = FontWeight.Bold
                                        )
                                    }
                                }
                            }
                        }
                    }

                    CanvasPane(
                        modifier = if (scrollChrome) {
                            Modifier.fillMaxWidth()
                        } else {
                            Modifier
                                .weight(1f)
                                .fillMaxWidth()
                        },
                        fillRemainingCanvasHeight = !scrollChrome,
                        showInlinePrevNext = !scrollChrome
                    )

                    if (scrollChrome && groupItems.isNotEmpty()) {
                        val fontScale = LocalDensity.current.fontScale
                        BoxWithConstraints(modifier = Modifier.fillMaxWidth()) {
                            val stackNav = maxWidth < 270.dp || fontScale > 1.25f
                            val prevBtn: @Composable (Modifier) -> Unit = { m ->
                                OutlinedButton(
                                    onClick = {
                                        audioEngine.playNext()
                                        selectedItemIndex = if (selectedItemIndex > 0) selectedItemIndex - 1 else groupItems.lastIndex
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = m.heightIn(min = 48.dp)
                                ) {
                                    Text("← Previous", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            val nextBtn: @Composable (Modifier) -> Unit = { m ->
                                FilledTonalButton(
                                    onClick = {
                                        audioEngine.playNext()
                                        selectedItemIndex = (selectedItemIndex + 1) % groupItems.size
                                    },
                                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                                    modifier = m.heightIn(min = 48.dp)
                                ) {
                                    Text("Next →", maxLines = 1, softWrap = false, overflow = TextOverflow.Ellipsis)
                                }
                            }
                            if (stackNav) {
                                Column(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    prevBtn(Modifier.fillMaxWidth())
                                    nextBtn(Modifier.fillMaxWidth())
                                }
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                                ) {
                                    prevBtn(Modifier.weight(1f))
                                    nextBtn(Modifier.weight(1f))
                                }
                            }
                        }
                    }
                    if (scrollChrome) {
                        Spacer(Modifier.height(10.dp))
                    } else {
                        Spacer(Modifier.height(4.dp))
                    }
                }
            }
        }

        ConfettiAndStarsBurst(
            active = celebrate,
            modifier = Modifier.fillMaxSize()
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun TraceSelectorCard(
    groupItems: List<TraceTemplateItem>,
    selectedIndex: Int,
    onSelectIndex: (Int) -> Unit
) {
    val colors = AppTheme.colors
    Surface(
        shape = RoundedCornerShape(LittleGeniusRadii.card),
        color = colors.surface,
        border = BorderStroke(1.5.dp, colors.outline),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = colors.primary, modifier = Modifier.size(18.dp))
                Text("Choose Letter, Number or Art", style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
            }
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                groupItems.forEachIndexed { idx, item ->
                    val selected = idx == selectedIndex
                    val accent = colors.flashcardAccent(item.accentColor)
                    Surface(
                        onClick = { onSelectIndex(idx) },
                        shape = RoundedCornerShape(14.dp),
                        color = if (selected) accent else colors.surfaceElevated,
                        border = BorderStroke(1.dp, if (selected) accent else colors.outline),
                        modifier = Modifier
                            .heightIn(min = 48.dp)
                            .platformFocusRing(accent, RoundedCornerShape(14.dp))
                    ) {
                        Box(contentAlignment = Alignment.Center, modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)) {
                            Text(
                                text = item.label,
                                style = MaterialTheme.typography.titleMedium.copy(
                                    fontFamily = fontFamilyFor(item.label, FredokaFontFamily),
                                    lineHeight = if (item.label.containsDevanagari()) 26.sp else 22.sp
                                ),
                                color = if (selected) colors.contrastContentOn(accent) else colors.textPrimary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }
            }
        }
    }
}
