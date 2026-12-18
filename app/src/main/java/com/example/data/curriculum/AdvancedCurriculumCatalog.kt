package com.example.data.curriculum

import androidx.compose.ui.graphics.Color
import com.example.domain.model.FirstWordCategory
import com.example.domain.model.FirstWordItem
import com.example.domain.model.GardenRewardKind
import com.example.domain.model.GardenRewardSpec
import com.example.domain.model.MathsObjectProblem
import com.example.domain.model.MathsTopicTab
import com.example.domain.model.SimpleSentenceItem
import com.example.domain.model.StoryBookItem
import com.example.domain.model.StoryCategory
import com.example.domain.model.StoryPageItem
import com.example.domain.model.TraceGroup
import com.example.domain.model.TracePoint
import com.example.domain.model.TraceStrokeGuide
import com.example.domain.model.TraceTemplateItem
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

object AdvancedCurriculumCatalog {

    private val pastelCardPairs = listOf(
        CoralContainer to CoralBerry,
        SkyBlueContainer to SkyBlue,
        SunnyContainer to SunnyGold,
        MintContainer to MintMeadow,
        PeriwinkleContainer to PeriwinklePrimary,
        PeachContainer to PeachApricot,
        LeafContainer to LeafGreen,
        BerryContainer to BerryPurple
    )

    private fun cardColors(index: Int): Pair<Color, Color> =
        pastelCardPairs[index % pastelCardPairs.size]

    private fun pt(x: Float, y: Float) = TracePoint(x, y)

    private fun stroke(hint: String, vararg pts: TracePoint) =
        TraceStrokeGuide(points = pts.toList(), hintText = hint)

    private fun circleStroke(
        cx: Float = 0.5f,
        cy: Float = 0.5f,
        rx: Float = 0.28f,
        ry: Float = 0.28f,
        startDeg: Float = -90f,
        sweepDeg: Float = 360f,
        steps: Int = 24,
        hint: String = "Go smoothly round and round!"
    ): TraceStrokeGuide {
        val pts = (0..steps).map { i ->
            val deg = startDeg + (sweepDeg * i / steps)
            val rad = deg * PI.toFloat() / 180f
            pt(cx + rx * cos(rad), cy + ry * sin(rad))
        }
        return TraceStrokeGuide(points = pts, hintText = hint)
    }

    private fun digitStrokes(ch: Char, xOffset: Float = 0f, scaleX: Float = 1f): List<TraceStrokeGuide> {
        fun p(x: Float, y: Float) = pt(0.5f + xOffset + (x - 0.5f) * scaleX, y)
        return when (ch) {
            '0' -> listOf(circleStroke(cx = 0.5f + xOffset, cy = 0.5f, rx = 0.22f * scaleX, ry = 0.30f, hint = "Go round in a big oval!"))
            '1' -> listOf(
                stroke("Start near the top and draw straight down!", p(0.42f, 0.28f), p(0.50f, 0.20f), p(0.50f, 0.80f)),
                stroke("Add a neat little base line!", p(0.34f, 0.80f), p(0.66f, 0.80f))
            )
            '2' -> listOf(
                stroke("Curve over the top, slide down, then go right!", p(0.28f, 0.34f), p(0.36f, 0.22f), p(0.54f, 0.20f), p(0.70f, 0.30f), p(0.66f, 0.46f), p(0.28f, 0.80f), p(0.74f, 0.80f))
            )
            '3' -> listOf(
                stroke("Make two happy bumps to the right!", p(0.30f, 0.28f), p(0.52f, 0.20f), p(0.68f, 0.30f), p(0.52f, 0.48f), p(0.38f, 0.49f)),
                stroke("Now curve down for the bottom bump!", p(0.46f, 0.49f), p(0.68f, 0.58f), p(0.68f, 0.72f), p(0.48f, 0.80f), p(0.28f, 0.72f))
            )
            '4' -> listOf(
                stroke("Slide down and across!", p(0.60f, 0.20f), p(0.26f, 0.58f), p(0.74f, 0.58f)),
                stroke("Draw a tall straight line down!", p(0.60f, 0.20f), p(0.60f, 0.80f))
            )
            '5' -> listOf(
                stroke("Go down and make a round tummy!", p(0.66f, 0.20f), p(0.32f, 0.20f), p(0.30f, 0.46f), p(0.54f, 0.44f), p(0.70f, 0.56f), p(0.68f, 0.72f), p(0.48f, 0.80f), p(0.28f, 0.72f))
            )
            '6' -> listOf(
                stroke("Curve down and loop around at the bottom!", p(0.64f, 0.24f), p(0.42f, 0.24f), p(0.28f, 0.48f), p(0.30f, 0.70f), p(0.50f, 0.80f), p(0.70f, 0.68f), p(0.66f, 0.52f), p(0.44f, 0.48f), p(0.29f, 0.56f))
            )
            '7' -> listOf(
                stroke("Across the top and slide down!", p(0.26f, 0.22f), p(0.74f, 0.22f), p(0.40f, 0.80f))
            )
            '8' -> listOf(
                circleStroke(cx = 0.5f + xOffset, cy = 0.35f, rx = 0.17f * scaleX, ry = 0.15f, hint = "Top loop first!"),
                circleStroke(cx = 0.5f + xOffset, cy = 0.65f, rx = 0.20f * scaleX, ry = 0.16f, hint = "Bottom loop next!")
            )
            '9' -> listOf(
                circleStroke(cx = 0.5f + xOffset, cy = 0.36f, rx = 0.20f * scaleX, ry = 0.16f, hint = "Draw the round head at top!"),
                stroke("Draw the tall straight leg down!", p(0.70f, 0.36f), p(0.70f, 0.68f), p(0.52f, 0.80f), p(0.32f, 0.76f))
            )
            else -> listOf(stroke("Trace along the guide!", p(0.3f, 0.2f), p(0.7f, 0.8f)))
        }
    }

    private fun englishLetterStrokes(letter: String): List<TraceStrokeGuide> = when (letter) {
        "A" -> listOf(
            stroke("Start at the top and slide left down!", pt(0.50f, 0.18f), pt(0.22f, 0.82f)),
            stroke("Back to the top and slide right down!", pt(0.50f, 0.18f), pt(0.78f, 0.82f)),
            stroke("Connect across the middle!", pt(0.34f, 0.56f), pt(0.66f, 0.56f))
        )
        "B" -> listOf(
            stroke("Draw a tall line straight down!", pt(0.28f, 0.18f), pt(0.28f, 0.82f)),
            stroke("Top bump around to the middle!", pt(0.28f, 0.18f), pt(0.58f, 0.20f), pt(0.68f, 0.33f), pt(0.58f, 0.48f), pt(0.28f, 0.48f)),
            stroke("Bottom bump around to the bottom!", pt(0.28f, 0.48f), pt(0.62f, 0.50f), pt(0.72f, 0.66f), pt(0.60f, 0.82f), pt(0.28f, 0.82f))
        )
        "C" -> listOf(
            circleStroke(cx = 0.54f, cy = 0.50f, rx = 0.28f, ry = 0.32f, startDeg = -45f, sweepDeg = -270f, hint = "Curve around like an open moon!")
        )
        "D" -> listOf(
            stroke("Draw the tall straight line down!", pt(0.28f, 0.18f), pt(0.28f, 0.82f)),
            stroke("Curve all the way around!", pt(0.28f, 0.18f), pt(0.62f, 0.22f), pt(0.76f, 0.50f), pt(0.62f, 0.78f), pt(0.28f, 0.82f))
        )
        "E" -> listOf(
            stroke("Tall line straight down!", pt(0.30f, 0.18f), pt(0.30f, 0.82f)),
            stroke("Top line across!", pt(0.30f, 0.18f), pt(0.72f, 0.18f)),
            stroke("Middle line across!", pt(0.30f, 0.50f), pt(0.64f, 0.50f)),
            stroke("Bottom line across!", pt(0.30f, 0.82f), pt(0.72f, 0.82f))
        )
        "F" -> listOf(
            stroke("Tall line straight down!", pt(0.30f, 0.18f), pt(0.30f, 0.82f)),
            stroke("Top line across!", pt(0.30f, 0.18f), pt(0.74f, 0.18f)),
            stroke("Middle line across!", pt(0.30f, 0.50f), pt(0.64f, 0.50f))
        )
        "G" -> listOf(
            circleStroke(cx = 0.52f, cy = 0.50f, rx = 0.28f, ry = 0.32f, startDeg = -40f, sweepDeg = -280f, hint = "Curve around like C!"),
            stroke("Step inside in the middle!", pt(0.54f, 0.54f), pt(0.78f, 0.54f), pt(0.78f, 0.76f))
        )
        "H" -> listOf(
            stroke("Left tall line down!", pt(0.26f, 0.18f), pt(0.26f, 0.82f)),
            stroke("Right tall line down!", pt(0.74f, 0.18f), pt(0.74f, 0.82f)),
            stroke("Bridge across the middle!", pt(0.26f, 0.50f), pt(0.74f, 0.50f))
        )
        "I" -> listOf(
            stroke("Top bar across!", pt(0.34f, 0.18f), pt(0.66f, 0.18f)),
            stroke("Center line straight down!", pt(0.50f, 0.18f), pt(0.50f, 0.82f)),
            stroke("Bottom bar across!", pt(0.34f, 0.82f), pt(0.66f, 0.82f))
        )
        "J" -> listOf(
            stroke("Top bar across!", pt(0.34f, 0.18f), pt(0.72f, 0.18f)),
            stroke("Down and hook up like an umbrella!", pt(0.58f, 0.18f), pt(0.58f, 0.66f), pt(0.46f, 0.82f), pt(0.28f, 0.72f))
        )
        "K" -> listOf(
            stroke("Tall line down!", pt(0.28f, 0.18f), pt(0.28f, 0.82f)),
            stroke("Kick in from top right!", pt(0.72f, 0.18f), pt(0.28f, 0.52f)),
            stroke("Kick out to bottom right!", pt(0.36f, 0.46f), pt(0.74f, 0.82f))
        )
        "L" -> listOf(
            stroke("Tall line down, then turn right!", pt(0.30f, 0.18f), pt(0.30f, 0.82f), pt(0.72f, 0.82f))
        )
        "M" -> listOf(
            stroke("Up and down mountain peaks!", pt(0.20f, 0.82f), pt(0.24f, 0.20f), pt(0.50f, 0.58f), pt(0.76f, 0.20f), pt(0.80f, 0.82f))
        )
        "N" -> listOf(
            stroke("Straight up, slide down, straight up!", pt(0.26f, 0.82f), pt(0.26f, 0.20f), pt(0.74f, 0.82f), pt(0.74f, 0.20f))
        )
        "O" -> listOf(
            circleStroke(cx = 0.50f, cy = 0.50f, rx = 0.30f, ry = 0.32f, hint = "One big smooth circle!")
        )
        "P" -> listOf(
            stroke("Tall line straight down!", pt(0.30f, 0.18f), pt(0.30f, 0.82f)),
            stroke("Round loop at the top!", pt(0.30f, 0.18f), pt(0.64f, 0.20f), pt(0.74f, 0.35f), pt(0.64f, 0.52f), pt(0.30f, 0.52f))
        )
        "Q" -> listOf(
            circleStroke(cx = 0.50f, cy = 0.48f, rx = 0.28f, ry = 0.30f, hint = "Draw an O first!"),
            stroke("Add a tiny tail at bottom right!", pt(0.54f, 0.62f), pt(0.78f, 0.84f))
        )
        "R" -> listOf(
            stroke("Tall line straight down!", pt(0.28f, 0.18f), pt(0.28f, 0.82f)),
            stroke("Round loop at the top!", pt(0.28f, 0.18f), pt(0.62f, 0.20f), pt(0.70f, 0.34f), pt(0.60f, 0.50f), pt(0.28f, 0.50f)),
            stroke("Slant leg out to the right!", pt(0.46f, 0.50f), pt(0.74f, 0.82f))
        )
        "S" -> listOf(
            stroke("Curve like a friendly snake!", pt(0.70f, 0.26f), pt(0.50f, 0.18f), pt(0.30f, 0.28f), pt(0.34f, 0.44f), pt(0.66f, 0.56f), pt(0.70f, 0.72f), pt(0.50f, 0.82f), pt(0.28f, 0.74f))
        )
        "T" -> listOf(
            stroke("Wide roof across the top!", pt(0.20f, 0.20f), pt(0.80f, 0.20f)),
            stroke("Tall trunk straight down!", pt(0.50f, 0.20f), pt(0.50f, 0.82f))
        )
        "U" -> listOf(
            stroke("Down, curve under, and back up!", pt(0.26f, 0.18f), pt(0.26f, 0.62f), pt(0.36f, 0.78f), pt(0.50f, 0.82f), pt(0.64f, 0.78f), pt(0.74f, 0.62f), pt(0.74f, 0.18f))
        )
        "V" -> listOf(
            stroke("Slant down to the point, then slant up!", pt(0.22f, 0.20f), pt(0.50f, 0.82f), pt(0.78f, 0.20f))
        )
        "W" -> listOf(
            stroke("Zig-zag down, up, down, up!", pt(0.16f, 0.20f), pt(0.34f, 0.80f), pt(0.50f, 0.42f), pt(0.66f, 0.80f), pt(0.84f, 0.20f))
        )
        "X" -> listOf(
            stroke("Slant from top left to bottom right!", pt(0.24f, 0.20f), pt(0.76f, 0.80f)),
            stroke("Cross from top right to bottom left!", pt(0.76f, 0.20f), pt(0.24f, 0.80f))
        )
        "Y" -> listOf(
            stroke("Little V at the top!", pt(0.24f, 0.20f), pt(0.50f, 0.50f), pt(0.76f, 0.20f)),
            stroke("Standing tail straight down!", pt(0.50f, 0.50f), pt(0.50f, 0.82f))
        )
        else -> listOf(
            stroke("Across top, slant back, across bottom!", pt(0.24f, 0.20f), pt(0.76f, 0.20f), pt(0.24f, 0.80f), pt(0.76f, 0.80f))
        )
    }

    private fun hindiGuidedStrokes(character: String, idx: Int): List<TraceStrokeGuide> {
        // Every Hindi letter uses authentic Devanagari Shirorekha (top line) + standing stem + curved body guide
        val hasTopDot = character.contains("अं")
        val hasVisarga = character.contains("अः")
        val baseCurve = when (idx % 4) {
            0 -> stroke("Trace the left curved loops gently!", pt(0.32f, 0.36f), pt(0.46f, 0.32f), pt(0.48f, 0.46f), pt(0.34f, 0.54f), pt(0.50f, 0.62f), pt(0.46f, 0.76f), pt(0.28f, 0.70f))
            1 -> stroke("Curve around and join the stem!", pt(0.62f, 0.36f), pt(0.36f, 0.38f), pt(0.30f, 0.54f), pt(0.42f, 0.72f), pt(0.62f, 0.68f))
            2 -> stroke("Draw the rounded upper curve!", pt(0.32f, 0.40f), pt(0.48f, 0.32f), pt(0.64f, 0.42f), pt(0.52f, 0.58f), pt(0.34f, 0.66f), pt(0.56f, 0.78f))
            else -> stroke("Smoothly trace the middle curve!", pt(0.56f, 0.32f), pt(0.34f, 0.42f), pt(0.38f, 0.64f), pt(0.64f, 0.56f), pt(0.58f, 0.76f))
        }
        val stemStroke = stroke("Standing line straight down!", pt(0.66f, 0.30f), pt(0.66f, 0.80f))
        val topLine = stroke("Finish with the top Shirorekha line!", pt(0.24f, 0.28f), pt(0.78f, 0.28f))
        val list = mutableListOf(baseCurve, stemStroke, topLine)
        if (hasTopDot) {
            list += circleStroke(cx = 0.56f, cy = 0.16f, rx = 0.04f, ry = 0.04f, hint = "Add the tiny dot (अनुस्वार) on top!")
        }
        if (hasVisarga) {
            list += circleStroke(cx = 0.78f, cy = 0.44f, rx = 0.04f, ry = 0.04f, hint = "Upper dot!")
            list += circleStroke(cx = 0.78f, cy = 0.66f, rx = 0.04f, ry = 0.04f, hint = "Lower dot!")
        }
        return list
    }

    val englishTraceItems: List<TraceTemplateItem> = CurriculumCatalog.englishAlphabets.mapIndexed { idx, card ->
        val (bg, accent) = cardColors(idx)
        TraceTemplateItem(
            id = "trace_${card.id}",
            group = TraceGroup.ENGLISH_AZ,
            label = card.uppercase,
            hindiLabel = card.word,
            spokenPrompt = "Let's trace letter ${card.uppercase} for ${card.word}!",
            strokes = englishLetterStrokes(card.uppercase),
            cardColor = bg,
            accentColor = accent
        )
    }

    val hindiSwarTraceItems: List<TraceTemplateItem> = CurriculumCatalog.hindiSwar.mapIndexed { idx, card ->
        val (bg, accent) = cardColors(idx)
        TraceTemplateItem(
            id = "trace_${card.id}",
            group = TraceGroup.HINDI_SWAR,
            label = card.character,
            hindiLabel = card.word,
            spokenPrompt = card.spokenHindi,
            strokes = hindiGuidedStrokes(card.character, idx),
            cardColor = bg,
            accentColor = accent
        )
    }

    val hindiVyanjanTraceItems: List<TraceTemplateItem> = CurriculumCatalog.hindiVyanjan.mapIndexed { idx, card ->
        val (bg, accent) = cardColors(idx + 3)
        TraceTemplateItem(
            id = "trace_${card.id}",
            group = TraceGroup.HINDI_VYANJAN,
            label = card.character,
            hindiLabel = card.word,
            spokenPrompt = card.spokenHindi,
            strokes = hindiGuidedStrokes(card.character, idx + 1),
            cardColor = bg,
            accentColor = accent
        )
    }

    val numberTraceItems: List<TraceTemplateItem> = (0..20).map { value ->
        val (bg, accent) = cardColors(value)
        val strokes = if (value < 10) {
            digitStrokes(value.toString().first())
        } else {
            val s = value.toString()
            digitStrokes(s[0], xOffset = -0.18f, scaleX = 0.55f) +
                digitStrokes(s[1], xOffset = 0.18f, scaleX = 0.55f)
        }
        val hindiWord = if (value == 0) "शून्य" else CurriculumCatalog.numbers.firstOrNull { it.value == value }?.hindiWord.orEmpty()
        TraceTemplateItem(
            id = "trace_num_$value",
            group = TraceGroup.NUMBERS,
            label = value.toString(),
            hindiLabel = hindiWord,
            spokenPrompt = "Let's trace number $value!",
            strokes = strokes,
            cardColor = bg,
            accentColor = accent
        )
    }

    val shapeTraceItems: List<TraceTemplateItem> = listOf(
        TraceTemplateItem(
            id = "trace_shape_circle",
            group = TraceGroup.SHAPES,
            label = "Circle",
            hindiLabel = "गोला",
            spokenPrompt = "Trace the round Circle!",
            strokes = listOf(circleStroke(cx = 0.50f, cy = 0.50f, rx = 0.30f, ry = 0.30f, hint = "Go round and round to close the circle!")),
            cardColor = CoralContainer,
            accentColor = CoralBerry
        ),
        TraceTemplateItem(
            id = "trace_shape_square",
            group = TraceGroup.SHAPES,
            label = "Square",
            hindiLabel = "वर्ग",
            spokenPrompt = "Trace all four equal sides of the Square!",
            strokes = listOf(
                stroke("Across the top!", pt(0.24f, 0.24f), pt(0.76f, 0.24f)),
                stroke("Down the right side!", pt(0.76f, 0.24f), pt(0.76f, 0.76f)),
                stroke("Back across the bottom!", pt(0.76f, 0.76f), pt(0.24f, 0.76f)),
                stroke("Up the left side to close!", pt(0.24f, 0.76f), pt(0.24f, 0.24f))
            ),
            cardColor = SkyBlueContainer,
            accentColor = SkyBlue
        ),
        TraceTemplateItem(
            id = "trace_shape_triangle",
            group = TraceGroup.SHAPES,
            label = "Triangle",
            hindiLabel = "त्रिभुज",
            spokenPrompt = "Trace the three sides of the Triangle!",
            strokes = listOf(
                stroke("Slide left from the top!", pt(0.50f, 0.20f), pt(0.20f, 0.78f)),
                stroke("Across the bottom!", pt(0.20f, 0.78f), pt(0.80f, 0.78f)),
                stroke("Back up to the peak!", pt(0.80f, 0.78f), pt(0.50f, 0.20f))
            ),
            cardColor = LeafContainer,
            accentColor = LeafGreen
        ),
        TraceTemplateItem(
            id = "trace_shape_rectangle",
            group = TraceGroup.SHAPES,
            label = "Rectangle",
            hindiLabel = "आयत",
            spokenPrompt = "Trace the Rectangle with two long sides and two short sides!",
            strokes = listOf(
                stroke("Long line across the top!", pt(0.16f, 0.30f), pt(0.84f, 0.30f)),
                stroke("Short line down the right!", pt(0.84f, 0.30f), pt(0.84f, 0.70f)),
                stroke("Long line across the bottom!", pt(0.84f, 0.70f), pt(0.16f, 0.70f)),
                stroke("Short line back up!", pt(0.16f, 0.70f), pt(0.16f, 0.30f))
            ),
            cardColor = PeriwinkleContainer,
            accentColor = PeriwinklePrimary
        ),
        TraceTemplateItem(
            id = "trace_shape_star",
            group = TraceGroup.SHAPES,
            label = "Star",
            hindiLabel = "तारा",
            spokenPrompt = "Trace the bright twinkle Star!",
            strokes = listOf(
                stroke(
                    "Follow the star points one by one!",
                    pt(0.50f, 0.16f),
                    pt(0.60f, 0.40f),
                    pt(0.84f, 0.42f),
                    pt(0.65f, 0.58f),
                    pt(0.72f, 0.82f),
                    pt(0.50f, 0.68f),
                    pt(0.28f, 0.82f),
                    pt(0.35f, 0.58f),
                    pt(0.16f, 0.42f),
                    pt(0.40f, 0.40f),
                    pt(0.50f, 0.16f)
                )
            ),
            cardColor = SunnyContainer,
            accentColor = SunnyGold
        )
    )

    val simpleDrawingTraceItems: List<TraceTemplateItem> = listOf(
        TraceTemplateItem(
            id = "trace_draw_sun",
            group = TraceGroup.SIMPLE_DRAWING,
            label = "Happy Sun",
            hindiLabel = "सूरज",
            spokenPrompt = "Let's draw a bright Happy Sun!",
            strokes = listOf(
                circleStroke(cx = 0.50f, cy = 0.50f, rx = 0.20f, ry = 0.20f, hint = "Draw the round sun face!"),
                stroke("Top sun ray!", pt(0.50f, 0.14f), pt(0.50f, 0.24f)),
                stroke("Bottom sun ray!", pt(0.50f, 0.76f), pt(0.50f, 0.86f)),
                stroke("Left sun ray!", pt(0.14f, 0.50f), pt(0.24f, 0.50f)),
                stroke("Right sun ray!", pt(0.76f, 0.50f), pt(0.86f, 0.50f))
            ),
            cardColor = SunnyContainer,
            accentColor = SunnyGold
        ),
        TraceTemplateItem(
            id = "trace_draw_house",
            group = TraceGroup.SIMPLE_DRAWING,
            label = "Cozy House",
            hindiLabel = "घर",
            spokenPrompt = "Let's draw a sweet Cozy House!",
            strokes = listOf(
                stroke("Draw the pointed roof!", pt(0.22f, 0.44f), pt(0.50f, 0.18f), pt(0.78f, 0.44f), pt(0.22f, 0.44f)),
                stroke("Draw the house walls!", pt(0.28f, 0.44f), pt(0.28f, 0.82f), pt(0.72f, 0.82f), pt(0.72f, 0.44f)),
                stroke("Add the front door!", pt(0.44f, 0.82f), pt(0.44f, 0.60f), pt(0.56f, 0.60f), pt(0.56f, 0.82f))
            ),
            cardColor = PeachContainer,
            accentColor = PeachApricot
        ),
        TraceTemplateItem(
            id = "trace_draw_flower",
            group = TraceGroup.SIMPLE_DRAWING,
            label = "Pretty Flower",
            hindiLabel = "फूल",
            spokenPrompt = "Let's draw a blooming Flower!",
            strokes = listOf(
                circleStroke(cx = 0.50f, cy = 0.36f, rx = 0.10f, ry = 0.10f, hint = "Flower center circle!"),
                circleStroke(cx = 0.50f, cy = 0.20f, rx = 0.08f, ry = 0.08f, hint = "Top petal!"),
                circleStroke(cx = 0.66f, cy = 0.36f, rx = 0.08f, ry = 0.08f, hint = "Right petal!"),
                circleStroke(cx = 0.34f, cy = 0.36f, rx = 0.08f, ry = 0.08f, hint = "Left petal!"),
                stroke("Draw the green stem down!", pt(0.50f, 0.48f), pt(0.50f, 0.84f))
            ),
            cardColor = MintContainer,
            accentColor = MintMeadow
        ),
        TraceTemplateItem(
            id = "trace_draw_boat",
            group = TraceGroup.SIMPLE_DRAWING,
            label = "Sail Boat",
            hindiLabel = "नाव",
            spokenPrompt = "Let's draw a little Sail Boat!",
            strokes = listOf(
                stroke("Boat hull on the water!", pt(0.20f, 0.60f), pt(0.80f, 0.60f), pt(0.68f, 0.80f), pt(0.32f, 0.80f), pt(0.20f, 0.60f)),
                stroke("Tall mast up!", pt(0.50f, 0.60f), pt(0.50f, 0.20f)),
                stroke("Triangle sail!", pt(0.50f, 0.20f), pt(0.74f, 0.52f), pt(0.50f, 0.52f))
            ),
            cardColor = SkyBlueContainer,
            accentColor = SkyBlue
        )
    )

    val allTraceTemplates: List<TraceTemplateItem> =
        englishTraceItems + hindiSwarTraceItems + hindiVyanjanTraceItems +
            numberTraceItems + shapeTraceItems + simpleDrawingTraceItems

    // --- 2. Maths & Basic Operations ---

    val mathsRecognitionRange: List<Int> = (0..20).toList()

    val mathsOperationProblems: List<MathsObjectProblem> = listOf(
        // Counting
        MathsObjectProblem("math_cnt_1", MathsTopicTab.COUNTING, "Count the Apples", "सेब गिनें", "Count 3 Apples", 3, 0, 3, "", emptyList(), "apple", "Let's count the red apples! How many apples do you see?", CoralContainer, CoralBerry),
        MathsObjectProblem("math_cnt_2", MathsTopicTab.COUNTING, "Count the Stars", "तारे गिनें", "Count 5 Stars", 5, 0, 5, "", emptyList(), "star", "Count all the bright stars! Tap each star as you count!", SunnyContainer, SunnyGold),
        MathsObjectProblem("math_cnt_3", MathsTopicTab.COUNTING, "Count the Ducks", "बतखें गिनें", "Count 4 Ducks", 4, 0, 4, "", emptyList(), "duck", "Count the happy yellow ducks!", MintContainer, MintMeadow),
        MathsObjectProblem("math_cnt_4", MathsTopicTab.COUNTING, "Count the Balls", "गेंदें गिनें", "Count 6 Balls", 6, 0, 6, "", emptyList(), "ball", "How many bouncy balls are here?", SkyBlueContainer, SkyBlue),
        MathsObjectProblem("math_cnt_5", MathsTopicTab.COUNTING, "Count the Flowers", "फूल गिनें", "Count 7 Flowers", 7, 0, 7, "", emptyList(), "flower", "Count all 7 pretty flowers!", PeriwinkleContainer, PeriwinklePrimary),

        // Addition
        MathsObjectProblem("math_add_1", MathsTopicTab.ADDITION, "2 Apples + 1 Apple", "२ सेब + १ सेब = ?", "2 + 1 = 3", 2, 1, 3, "", emptyList(), "apple", "Two apples plus one more apple! How many apples altogether?", CoralContainer, CoralBerry),
        MathsObjectProblem("math_add_2", MathsTopicTab.ADDITION, "3 Stars + 2 Stars", "३ तारे + २ तारे = ?", "3 + 2 = 5", 3, 2, 5, "", emptyList(), "star", "Three stars plus two more stars! Count them all together!", SunnyContainer, SunnyGold),
        MathsObjectProblem("math_add_3", MathsTopicTab.ADDITION, "1 Mango + 3 Mangoes", "१ आम + ३ आम = ?", "1 + 3 = 4", 1, 3, 4, "", emptyList(), "mango", "One mango plus three mangoes makes how many?", PeachContainer, PeachApricot),
        MathsObjectProblem("math_add_4", MathsTopicTab.ADDITION, "4 Balls + 2 Balls", "४ गेंदें + २ गेंदें = ?", "4 + 2 = 6", 4, 2, 6, "", emptyList(), "ball", "Four bouncy balls plus two more balls! Let's add them!", SkyBlueContainer, SkyBlue),
        MathsObjectProblem("math_add_5", MathsTopicTab.ADDITION, "5 Flowers + 3 Flowers", "५ फूल + ३ फूल = ?", "5 + 3 = 8", 5, 3, 8, "", emptyList(), "flower", "Five flowers plus three more flowers! Count together!", MintContainer, MintMeadow),

        // Subtraction
        MathsObjectProblem("math_sub_1", MathsTopicTab.SUBTRACTION, "3 Apples − 1 Apple", "३ सेब − १ सेब = ?", "3 - 1 = 2", 3, 1, 2, "", emptyList(), "apple", "We had 3 apples and ate 1 apple. How many apples are left?", CoralContainer, CoralBerry),
        MathsObjectProblem("math_sub_2", MathsTopicTab.SUBTRACTION, "5 Stars − 2 Stars", "५ तारे − २ तारे = ?", "5 - 2 = 3", 5, 2, 3, "", emptyList(), "star", "Five stars in the sky, two flew away! How many stars left?", SunnyContainer, SunnyGold),
        MathsObjectProblem("math_sub_3", MathsTopicTab.SUBTRACTION, "4 Balls − 2 Balls", "४ गेंदें − २ गेंदें = ?", "4 - 2 = 2", 4, 2, 2, "", emptyList(), "ball", "Four balls minus two balls equals how many?", SkyBlueContainer, SkyBlue),
        MathsObjectProblem("math_sub_4", MathsTopicTab.SUBTRACTION, "6 Flowers − 1 Flower", "६ फूल − १ फूल = ?", "6 - 1 = 5", 6, 1, 5, "", emptyList(), "flower", "Six flowers, pick one for Mom! How many stay in the garden?", LeafContainer, LeafGreen),
        MathsObjectProblem("math_sub_5", MathsTopicTab.SUBTRACTION, "7 Mangoes − 3 Mangoes", "७ आम − ३ आम = ?", "7 - 3 = 4", 7, 3, 4, "", emptyList(), "mango", "Seven mangoes minus three mangoes makes how many?", PeachContainer, PeachApricot),

        // Comparison
        MathsObjectProblem("math_cmp_1", MathsTopicTab.COMPARISON, "Compare 5 and 2", "५ और २ की तुलना करें", "5 > 2", 5, 2, 5, ">", emptyList(), "apple", "Which side has MORE apples? 5 is greater than 2!", CoralContainer, CoralBerry),
        MathsObjectProblem("math_cmp_2", MathsTopicTab.COMPARISON, "Compare 3 and 6", "३ और ६ की तुलना करें", "3 < 6", 3, 6, 6, "<", emptyList(), "star", "Which side has MORE stars? 3 is smaller than 6!", SunnyContainer, SunnyGold),
        MathsObjectProblem("math_cmp_3", MathsTopicTab.COMPARISON, "Compare 4 and 4", "४ और ४ बराबर हैं", "4 = 4", 4, 4, 4, "=", emptyList(), "ball", "Look closely! Four balls and four balls are EQUAL!", SkyBlueContainer, SkyBlue),
        MathsObjectProblem("math_cmp_4", MathsTopicTab.COMPARISON, "Compare 7 and 3", "७ और ३ की तुलना करें", "7 > 3", 7, 3, 7, ">", emptyList(), "flower", "7 is greater than 3!", MintContainer, MintMeadow),

        // Sequences
        MathsObjectProblem("math_seq_1", MathsTopicTab.SEQUENCES, "Missing Number", "छूटी संख्या भरें", "1, 2, ?, 4", 3, 0, 3, "", listOf(1, 2, null, 4), "star", "1, 2, blank, 4! Which number comes after 2?", SunnyContainer, SunnyGold),
        MathsObjectProblem("math_seq_2", MathsTopicTab.SEQUENCES, "Missing Number", "छूटी संख्या भरें", "5, ?, 7, 8", 6, 0, 6, "", listOf(5, null, 7, 8), "apple", "5, blank, 7, 8! Which number fits right in the middle?", CoralContainer, CoralBerry),
        MathsObjectProblem("math_seq_3", MathsTopicTab.SEQUENCES, "Missing Number", "छूटी संख्या भरें", "8, 9, 10, ?", 11, 0, 11, "", listOf(8, 9, 10, null), "ball", "8, 9, 10, and what comes next?", SkyBlueContainer, SkyBlue),
        MathsObjectProblem("math_seq_4", MathsTopicTab.SEQUENCES, "Missing Number", "छूटी संख्या भरें", "12, 13, ?, 15", 14, 0, 14, "", listOf(12, 13, null, 15), "flower", "12, 13, blank, 15! Find the missing number!", MintContainer, MintMeadow),

        // Repeated Counting (Groups)
        MathsObjectProblem("math_grp_1", MathsTopicTab.GROUPS, "2 Groups of 2", "२ के २ समूह", "2 + 2 = 4", 2, 2, 4, "", emptyList(), "apple", "Two baskets with 2 apples in each basket! 2 plus 2 equals 4!", CoralContainer, CoralBerry),
        MathsObjectProblem("math_grp_2", MathsTopicTab.GROUPS, "3 Groups of 2", "२ के ३ समूह", "2 + 2 + 2 = 6", 3, 2, 6, "", emptyList(), "star", "Three groups of 2 stars! Count by twos: 2, 4, 6!", SunnyContainer, SunnyGold),
        MathsObjectProblem("math_grp_3", MathsTopicTab.GROUPS, "2 Groups of 3", "३ के २ समूह", "3 + 3 = 6", 2, 3, 6, "", emptyList(), "ball", "Two boxes with 3 balls each! 3 plus 3 equals 6!", SkyBlueContainer, SkyBlue),
        MathsObjectProblem("math_grp_4", MathsTopicTab.GROUPS, "3 Groups of 3", "३ के ३ समूह", "3 + 3 + 3 = 9", 3, 3, 9, "", emptyList(), "flower", "Three pots with 3 flowers each! 3 plus 3 plus 3 equals 9!", LeafContainer, LeafGreen)
    )

    // --- 3. Story Time (Bilingual Offline Stories) ---

    val stories: List<StoryBookItem> = listOf(
        StoryBookItem(
            id = "story_thirsty_crow",
            englishTitle = "The Thirsty Crow",
            hindiTitle = "प्यासा कौआ",
            categories = setOf(StoryCategory.MORAL, StoryCategory.ANIMAL, StoryCategory.ENGLISH, StoryCategory.HINDI),
            moralLesson = "Think calmly and keep trying!",
            hindiMoralLesson = "सोच-समझकर और मेहनत से हर काम आसान हो जाता है!",
            coverIllustrationKey = "story_crow_pitcher",
            cardColor = SkyBlueContainer,
            accentColor = SkyBlue,
            pages = listOf(
                StoryPageItem(
                    pageNumber = 1,
                    illustrationKey = "story_crow_pitcher",
                    englishText = "One warm sunny day, a little black crow felt very thirsty and flew around looking for water.",
                    hindiText = "एक गरम दोपहर, एक नन्हा कौआ बहुत प्यासा था और पानी की खोज में इधर-उधर उड़ रहा था।",
                    spokenEnglish = "One warm sunny day, a little black crow felt very thirsty and flew around looking for water.",
                    spokenHindi = "एक गरम दोपहर, एक नन्हा कौआ बहुत प्यासा था और पानी की खोज में इधर-उधर उड़ रहा था।"
                ),
                StoryPageItem(
                    pageNumber = 2,
                    illustrationKey = "jug",
                    englishText = "Soon he saw a big clay pot in a garden! He peeked inside, but the water was very low at the bottom.",
                    hindiText = "तभी उसे बगीचे में एक बड़ा मटका दिखा! उसने अंदर झाँका, पर पानी बहुत नीचे था।",
                    spokenEnglish = "Soon he saw a big clay pot in a garden! He peeked inside, but the water was very low at the bottom.",
                    spokenHindi = "तभी उसे बगीचे में एक बड़ा मटका दिखा! उसने अंदर झाँका, पर पानी बहुत नीचे था।",
                    questionPrompt = "What did the thirsty crow find in the garden?",
                    questionOptions = listOf("A clay pot of water", "A red balloon", "A toy train"),
                    correctOptionIndex = 0,
                    questionPraise = "Yes! He found a clay pot!"
                ),
                StoryPageItem(
                    pageNumber = 3,
                    illustrationKey = "story_crow_pitcher",
                    englishText = "The clever crow spotted tiny pebbles nearby. Drop, drop, drop! He dropped pebbles into the pot one by one.",
                    hindiText = "चतुर कौए को पास में छोटे-छोटे कंकड़ दिखे। उसने एक-एक करके कंकड़ मटके में डाले।",
                    spokenEnglish = "The clever crow spotted tiny pebbles nearby. Drop, drop, drop! He dropped pebbles into the pot one by one.",
                    spokenHindi = "चतुर कौए को पास में छोटे-छोटे कंकड़ दिखे। उसने एक-एक करके कंकड़ मटके में डाले।"
                ),
                StoryPageItem(
                    pageNumber = 4,
                    illustrationKey = "drink_water",
                    englishText = "Slowly, the cool water rose right to the top! The happy crow drank the water and sang a cheerful song.",
                    hindiText = "धीरे-धीरे ठंडा पानी ऊपर आ गया! खुश कौए ने पानी पिया और मीठा गीत गाया।",
                    spokenEnglish = "Slowly, the cool water rose right to the top! The happy crow drank the water and sang a cheerful song.",
                    spokenHindi = "धीरे-धीरे ठंडा पानी ऊपर आ गया! खुश कौए ने पानी पिया और मीठा गीत गाया।"
                )
            )
        ),
        StoryBookItem(
            id = "story_lion_mouse",
            englishTitle = "The Lion and the Mouse",
            hindiTitle = "शेर और चूहा",
            categories = setOf(StoryCategory.MORAL, StoryCategory.ANIMAL, StoryCategory.ENGLISH, StoryCategory.HINDI),
            moralLesson = "Even little friends can be big helpers!",
            hindiMoralLesson = "छोटे दोस्त भी बड़ी मदद कर सकते हैं!",
            coverIllustrationKey = "lion",
            cardColor = SunnyContainer,
            accentColor = SunnyGold,
            pages = listOf(
                StoryPageItem(
                    pageNumber = 1,
                    illustrationKey = "lion",
                    englishText = "A big golden lion was taking a peaceful nap under a shady tree in the forest.",
                    hindiText = "जंगल में एक बड़ा सुनहरा शेर छायादार पेड़ के नीचे आराम से सो रहा था।",
                    spokenEnglish = "A big golden lion was taking a peaceful nap under a shady tree in the forest.",
                    spokenHindi = "जंगल में एक बड़ा सुनहरा शेर छायादार पेड़ के नीचे आराम से सो रहा था।"
                ),
                StoryPageItem(
                    pageNumber = 2,
                    illustrationKey = "story_mouse",
                    englishText = "A tiny playful mouse accidentally ran across the lion's nose! The lion woke up, then kindly let the little mouse go.",
                    hindiText = "एक नन्हा चूहा खेलते-खेलते शेर की नाक पर चढ़ गया! शेर जाग गया, पर उसने दया दिखाकर चूहे को जाने दिया।",
                    spokenEnglish = "A tiny playful mouse accidentally ran across the lion's nose! The lion woke up, then kindly let the little mouse go.",
                    spokenHindi = "एक नन्हा चूहा खेलते-खेलते शेर की नाक पर चढ़ गया! शेर जाग गया, पर उसने दया दिखाकर चूहे को जाने दिया।",
                    questionPrompt = "What kind thing did the lion do for the tiny mouse?",
                    questionOptions = listOf("Let the mouse go safely", "Asked for a carrot", "Went swimming"),
                    correctOptionIndex = 0,
                    questionPraise = "Right! The lion was very kind!"
                ),
                StoryPageItem(
                    pageNumber = 3,
                    illustrationKey = "story_mouse",
                    englishText = "Days later, the lion got stuck in a rope net! The brave little mouse heard him and chewed the ropes nibble by nibble.",
                    hindiText = "कुछ दिनों बाद शेर एक जाल में फँस गया! बहादुर चूहे ने अपने छोटे दाँतों से रस्सियाँ काट दीं।",
                    spokenEnglish = "Days later, the lion got stuck in a rope net! The brave little mouse heard him and chewed the ropes nibble by nibble.",
                    spokenHindi = "कुछ दिनों बाद शेर एक जाल में फँस गया! बहादुर चूहे ने अपने छोटे दाँतों से रस्सियाँ काट दीं।"
                ),
                StoryPageItem(
                    pageNumber = 4,
                    illustrationKey = "habit_kind",
                    englishText = "The lion was free! The big lion and tiny mouse became best friends forever.",
                    hindiText = "शेर आज़ाद हो गया! बड़ा शेर और नन्हा चूहा हमेशा के लिए पक्के दोस्त बन गए।",
                    spokenEnglish = "The lion was free! The big lion and tiny mouse became best friends forever.",
                    spokenHindi = "शेर आज़ाद हो गया! बड़ा शेर और नन्हा चूहा हमेशा के लिए पक्के दोस्त बन गए।"
                )
            )
        ),
        StoryBookItem(
            id = "story_clever_rabbit",
            englishTitle = "The Clever Rabbit",
            hindiTitle = "चतुर खरगोश",
            categories = setOf(StoryCategory.ANIMAL, StoryCategory.MORAL, StoryCategory.ENGLISH, StoryCategory.HINDI),
            moralLesson = "Kindness and quick thinking win the day!",
            hindiMoralLesson = "सूझबूझ और समझदारी से हम सबकी मदद कर सकते हैं!",
            coverIllustrationKey = "rabbit",
            cardColor = MintContainer,
            accentColor = MintMeadow,
            pages = listOf(
                StoryPageItem(
                    pageNumber = 1,
                    illustrationKey = "rabbit",
                    englishText = "In a green meadow lived a bright, cheerful bunny named Munna who loved sharing carrots with friends.",
                    hindiText = "हरे-भरे मैदान में मुन्ना नाम का एक प्यारा खरगोश रहता था, जो अपने दोस्तों के साथ गाजर बाँटता था।",
                    spokenEnglish = "In a green meadow lived a bright, cheerful bunny named Munna who loved sharing carrots with friends.",
                    spokenHindi = "हरे-भरे मैदान में मुन्ना नाम का एक प्यारा खरगोश रहता था, जो अपने दोस्तों के साथ गाजर बाँटता था।"
                ),
                StoryPageItem(
                    pageNumber = 2,
                    illustrationKey = "carrot",
                    englishText = "One morning, a grumpy bear blocked the garden path because he was hungry and tired.",
                    hindiText = "एक सुबह एक भूखा भालू थक कर बगीचे के रास्ते पर बैठ गया।",
                    spokenEnglish = "One morning, a grumpy bear blocked the garden path because he was hungry and tired.",
                    spokenHindi = "एक सुबह एक भूखा भालू थक कर बगीचे के रास्ते पर बैठ गया।",
                    questionPrompt = "How did Munna the rabbit feel about sharing?",
                    questionOptions = listOf("He loved sharing with friends", "He hid under a pillow", "He flew away"),
                    correctOptionIndex = 0,
                    questionPraise = "Yes! Munna loved sharing!"
                ),
                StoryPageItem(
                    pageNumber = 3,
                    illustrationKey = "rabbit",
                    englishText = "Instead of being scared, clever Munna smiled and brought fresh berries and water in a leaf cup.",
                    hindiText = "मुन्ना डरा नहीं, उसने मुस्कुराकर भालू को मीठे फल और ठंडा पानी दिया।",
                    spokenEnglish = "Instead of being scared, clever Munna smiled and brought fresh berries and water in a leaf cup.",
                    spokenHindi = "मुन्ना डरा नहीं, उसने मुस्कुराकर भालू को मीठे फल और ठंडा पानी दिया।"
                ),
                StoryPageItem(
                    pageNumber = 4,
                    illustrationKey = "emotion_happy",
                    englishText = "The bear smiled brightly, said thank you, and moved aside so all the forest friends could play together!",
                    hindiText = "भालू खुश हो गया, उसने धन्यवाद कहा और सब दोस्त मिलकर खेलने लगे!",
                    spokenEnglish = "The bear smiled brightly, said thank you, and moved aside so all the forest friends could play together!",
                    spokenHindi = "भालू खुश हो गया, उसने धन्यवाद कहा और सब दोस्त मिलकर खेलने लगे!"
                )
            )
        ),
        StoryBookItem(
            id = "story_honest_woodcutter",
            englishTitle = "The Honest Woodcutter",
            hindiTitle = "ईमानदार लकड़हारा",
            categories = setOf(StoryCategory.MORAL, StoryCategory.ENGLISH, StoryCategory.HINDI),
            moralLesson = "Always tell the truth — honesty is a bright treasure!",
            hindiMoralLesson = "ईमानदारी सबसे बड़ा गुण है, हमेशा सच बोलना चाहिए!",
            coverIllustrationKey = "story_woodcutter_axe",
            cardColor = PeachContainer,
            accentColor = PeachApricot,
            pages = listOf(
                StoryPageItem(
                    pageNumber = 1,
                    illustrationKey = "tree",
                    englishText = "A gentle woodcutter worked beside a sparkling river every morning with his simple wooden axe.",
                    hindiText = "एक नेक लकड़हारा रोज़ सुबह चमकती नदी के किनारे अपनी लकड़ी की कुल्हाड़ी से काम करता था।",
                    spokenEnglish = "A gentle woodcutter worked beside a sparkling river every morning with his simple wooden axe.",
                    spokenHindi = "एक नेक लकड़हारा रोज़ सुबह चमकती नदी के किनारे अपनी लकड़ी की कुल्हाड़ी से काम करता था।"
                ),
                StoryPageItem(
                    pageNumber = 2,
                    illustrationKey = "story_woodcutter_axe",
                    englishText = "Splash! His old axe slipped into the deep river! He sat on the bank feeling sad.",
                    hindiText = "छपाक! उसकी पुरानी कुल्हाड़ी नदी में गिर गई! वह उदास होकर किनारे बैठ गया।",
                    spokenEnglish = "Splash! His old axe slipped into the deep river! He sat on the bank feeling sad.",
                    spokenHindi = "छपाक! उसकी पुरानी कुल्हाड़ी नदी में गिर गई! वह उदास होकर किनारे बैठ गया।"
                ),
                StoryPageItem(
                    pageNumber = 3,
                    illustrationKey = "story_woodcutter_axe",
                    englishText = "A kind river fairy appeared with a shiny golden axe and asked, \"Is this yours?\" \"No, mine is simple wood,\" he answered truthfully.",
                    hindiText = "नदी की परी सोने की कुल्हाड़ी लेकर आई और पूछा, \"क्या यह तुम्हारी है?\" \"नहीं, मेरी कुल्हाड़ी तो साधारण लकड़ी की थी,\" उसने सच कहा।",
                    spokenEnglish = "A kind river fairy appeared with a shiny golden axe and asked, Is this yours? No, mine is simple wood, he answered truthfully.",
                    spokenHindi = "नदी की परी सोने की कुल्हाड़ी लेकर आई और पूछा, क्या यह तुम्हारी है? नहीं, मेरी कुल्हाड़ी तो साधारण लकड़ी की थी, उसने सच कहा।",
                    questionPrompt = "Why did the woodcutter say No to the golden axe?",
                    questionOptions = listOf("Because he told the truth", "Because it was too blue", "Because he wanted a bicycle"),
                    correctOptionIndex = 0,
                    questionPraise = "Bravo! Because he was honest!"
                ),
                StoryPageItem(
                    pageNumber = 4,
                    illustrationKey = "star_badge",
                    englishText = "The river fairy smiled at his honesty and gave him back his own axe along with a shiny gift!",
                    hindiText = "परी उसकी ईमानदारी से बहुत खुश हुई और उसे उसकी कुल्हाड़ी के साथ एक सुंदर उपहार भी दिया!",
                    spokenEnglish = "The river fairy smiled at his honesty and gave him back his own axe along with a shiny gift!",
                    spokenHindi = "परी उसकी ईमानदारी से बहुत खुश हुई और उसे उसकी कुल्हाड़ी के साथ एक सुंदर उपहार भी दिया!"
                )
            )
        ),
        StoryBookItem(
            id = "story_greedy_dog",
            englishTitle = "The Greedy Dog",
            hindiTitle = "लालची कुत्ता",
            categories = setOf(StoryCategory.MORAL, StoryCategory.ANIMAL, StoryCategory.ENGLISH, StoryCategory.HINDI),
            moralLesson = "Be happy and grateful for what you have!",
            hindiMoralLesson = "जो हमारे पास है, उसी में खुश रहना चाहिए!",
            coverIllustrationKey = "story_greedy_dog",
            cardColor = CoralContainer,
            accentColor = CoralBerry,
            pages = listOf(
                StoryPageItem(
                    pageNumber = 1,
                    illustrationKey = "dog",
                    englishText = "One day, a happy puppy found a yummy biscuit and carried it carefully on his walk home.",
                    hindiText = "एक दिन एक प्यारे कुत्ते को एक स्वादिष्ट बिस्कुट मिला और वह उसे लेकर घर चलने लगा।",
                    spokenEnglish = "One day, a happy puppy found a yummy biscuit and carried it carefully on his walk home.",
                    spokenHindi = "एक दिन एक प्यारे कुत्ते को एक स्वादिष्ट बिस्कुट मिला और वह उसे लेकर घर चलने लगा।"
                ),
                StoryPageItem(
                    pageNumber = 2,
                    illustrationKey = "story_greedy_dog",
                    englishText = "Crossing a wooden bridge over clear water, he looked down and saw his own reflection in the stream!",
                    hindiText = "नदी के पुल से गुज़रते समय उसने नीचे पानी में अपनी ही परछाईं देखी!",
                    spokenEnglish = "Crossing a wooden bridge over clear water, he looked down and saw his own reflection in the stream!",
                    spokenHindi = "नदी के पुल से गुज़रते समय उसने नीचे पानी में अपनी ही परछाईं देखी!",
                    questionPrompt = "What did the dog actually see in the river water?",
                    questionOptions = listOf("His own reflection", "A big yellow bus", "A flying parrot"),
                    correctOptionIndex = 0,
                    questionPraise = "Clever! It was his own reflection!"
                ),
                StoryPageItem(
                    pageNumber = 3,
                    illustrationKey = "story_greedy_dog",
                    englishText = "Thinking it was another puppy with a bigger treat, he opened his mouth to bark Woof!",
                    hindiText = "उसे लगा पानी में दूसरा कुत्ता है, तो उसने भौंकने के लिए अपना मुँह खोल दिया!",
                    spokenEnglish = "Thinking it was another puppy with a bigger treat, he opened his mouth to bark Woof!",
                    spokenHindi = "उसे लगा पानी में दूसरा कुत्ता है, तो उसने भौंकने के लिए अपना मुँह खोल दिया!"
                ),
                StoryPageItem(
                    pageNumber = 4,
                    illustrationKey = "habit_share",
                    englishText = "Plop! His biscuit fell into the water. The puppy learned to smile and be happy with what he already had!",
                    hindiText = "टपाक! उसका बिस्कुट पानी में गिर गया। उस दिन से उसने सीखा कि संतोष में ही खुशी है!",
                    spokenEnglish = "Plop! His biscuit fell into the water. The puppy learned to smile and be happy with what he already had!",
                    spokenHindi = "टपाक! उसका बिस्कुट पानी में गिर गया। उस दिन से उसने सीखा कि संतोष में ही खुशी है!"
                )
            )
        ),
        StoryBookItem(
            id = "story_starry_cloud",
            englishTitle = "The Little Bedtime Cloud",
            hindiTitle = "नन्हा बादल और तारे",
            categories = setOf(StoryCategory.BEDTIME, StoryCategory.EVERYDAY, StoryCategory.ENGLISH, StoryCategory.HINDI),
            moralLesson = "Rest well at night so tomorrow shines bright!",
            hindiMoralLesson = "रात को मीठी नींद लेने से सुबह ताज़गी भरी होती है!",
            coverIllustrationKey = "story_bedtime_cloud",
            cardColor = PeriwinkleContainer,
            accentColor = PeriwinklePrimary,
            pages = listOf(
                StoryPageItem(
                    pageNumber = 1,
                    illustrationKey = "story_bedtime_cloud",
                    englishText = "When evening came, a soft white cloud floated across the lavender sky to tuck the little stars in bed.",
                    hindiText = "शाम होते ही एक नरम सफेद बादल प्यारे तारों को सुलाने आसमान में तैरने लगा।",
                    spokenEnglish = "When evening came, a soft white cloud floated across the lavender sky to tuck the little stars in bed.",
                    spokenHindi = "शाम होते ही एक नरम सफेद बादल प्यारे तारों को सुलाने आसमान में तैरने लगा।"
                ),
                StoryPageItem(
                    pageNumber = 2,
                    illustrationKey = "star",
                    englishText = "Twinkle, twinkle! Each star brushed its bright beams, yawned a tiny yawn, and smiled goodnight.",
                    hindiText = "टिमटिम करते हुए हर तारे ने प्यारी सी जम्हाई ली और शुभ रात्रि कहा।",
                    spokenEnglish = "Twinkle, twinkle! Each star brushed its bright beams, yawned a tiny yawn, and smiled goodnight.",
                    spokenHindi = "टिमटिम करते हुए हर तारे ने प्यारी सी जम्हाई ली और शुभ रात्रि कहा।"
                ),
                StoryPageItem(
                    pageNumber = 3,
                    illustrationKey = "sleep_bed",
                    englishText = "Goodnight birds in nests, goodnight flowers in gardens, goodnight Little Genius! Sweet dreams!",
                    hindiText = "शुभ रात्रि नन्हे पक्षियों, शुभ रात्रि प्यारे फूलों, और शुभ रात्रि नन्हे दोस्त! मीठे सपने देखें!",
                    spokenEnglish = "Goodnight birds in nests, goodnight flowers in gardens, goodnight Little Genius! Sweet dreams!",
                    spokenHindi = "शुभ रात्रि नन्हे पक्षियों, शुभ रात्रि प्यारे फूलों, और शुभ रात्रि नन्हे दोस्त! मीठे सपने देखें!"
                )
            )
        )
    )

    // --- 5. First Words & Sentences ---

    val firstWords: List<FirstWordItem> = listOf(
        // Home
        FirstWordItem("fw_home_bed", FirstWordCategory.HOUSEHOLD, "Bed", "बिस्तर", "I sleep on my cozy bed.", "Bed! Cozy bed.", "बिस्तर! मैं अपने नरम बिस्तर पर सोता हूँ।", "sleep_bed", PeriwinkleContainer, PeriwinklePrimary),
        FirstWordItem("fw_home_chair", FirstWordCategory.HOUSEHOLD, "Chair", "कुर्सी", "Sit nicely on the chair.", "Chair! Sit on the chair.", "कुर्सी! कुर्सी पर आराम से बैठो।", "fw_chair", PeachContainer, PeachApricot),
        FirstWordItem("fw_home_table", FirstWordCategory.HOUSEHOLD, "Table", "मेज़", "Put the book on the table.", "Table! On the table.", "मेज़! अपनी किताब मेज़ पर रखो।", "fw_table", SunnyContainer, SunnyGold),
        FirstWordItem("fw_home_spoon", FirstWordCategory.HOUSEHOLD, "Spoon", "चम्मच", "Eat yummy food with a spoon.", "Spoon!", "चम्मच! चम्मच से स्वादिष्ट खाना खाओ।", "spoon", SkyBlueContainer, SkyBlue),
        // School
        FirstWordItem("fw_sch_book", FirstWordCategory.SCHOOL, "Book", "किताब", "I read a picture book.", "Book! I read a book.", "किताब! मैं रंगीन चित्रों वाली किताब पढ़ता हूँ।", "book", MintContainer, MintMeadow),
        FirstWordItem("fw_sch_pencil", FirstWordCategory.SCHOOL, "Pencil", "पेंसिल", "Draw stars with a pencil.", "Pencil!", "पेंसिल! पेंसिल से सुंदर तारे बनाओ।", "fw_pencil", SunnyContainer, SunnyGold),
        FirstWordItem("fw_sch_bag", FirstWordCategory.SCHOOL, "School Bag", "बस्ता", "Pack your neat school bag.", "School Bag!", "बस्ता! अपना स्कूल का बस्ता सजाकर रखो।", "fw_bag", CoralContainer, CoralBerry),
        FirstWordItem("fw_sch_bus", FirstWordCategory.SCHOOL, "School Bus", "स्कूल बस", "Here comes the yellow bus!", "School Bus!", "स्कूल बस! देखो पीली स्कूल बस आ गई!", "bus", SunnyContainer, PeachApricot),
        // Food
        FirstWordItem("fw_food_apple", FirstWordCategory.FOOD, "Apple", "सेब", "Crunchy sweet red apple.", "Apple! Yummy apple.", "सेब! मीठा और कुरकुरा लाल सेब!", "apple", CoralContainer, CoralBerry),
        FirstWordItem("fw_food_water", FirstWordCategory.FOOD, "Water", "पानी", "Drink clean fresh water.", "Water! Drink water.", "पानी! रोज़ साफ और ताज़ा पानी पियो।", "drink_water", SkyBlueContainer, SkyBlue),
        FirstWordItem("fw_food_mango", FirstWordCategory.FOOD, "Mango", "आम", "Sweet yellow mango!", "Mango!", "आम! मीठा और रसीला पीला आम!", "mango", SunnyContainer, SunnyGold),
        FirstWordItem("fw_food_milk", FirstWordCategory.FOOD, "Warm Milk", "दूध", "Milk makes bones strong!", "Warm Milk!", "दूध! दूध पीने से हम मज़बूत बनते हैं!", "jug", MintContainer, MintMeadow),
        // Clothes
        FirstWordItem("fw_cloth_shirt", FirstWordCategory.CLOTHES, "Shirt", "कमीज़", "Put on a clean shirt.", "Shirt!", "कमीज़! साफ और सुंदर कमीज़ पहनो।", "fw_shirt", SkyBlueContainer, SkyBlue),
        FirstWordItem("fw_cloth_shoes", FirstWordCategory.CLOTHES, "Shoes", "जूते", "Tie your shoes gently!", "Shoes!", "जूते! अपने जूते अच्छे से पहनो।", "fw_shoes", CoralContainer, CoralBerry),
        FirstWordItem("fw_cloth_hat", FirstWordCategory.CLOTHES, "Hat", "टोपी", "A sunny day hat!", "Hat!", "टोपी! धूप में सिर पर प्यारी टोपी पहनो।", "hat", SunnyContainer, SunnyGold),
        FirstWordItem("fw_cloth_glasses", FirstWordCategory.CLOTHES, "Glasses", "चश्मा", "Look through clear glasses!", "Glasses!", "चश्मा! साफ चश्मे से दुनिया देखो।", "ainak", PeriwinkleContainer, PeriwinklePrimary),
        // Toys
        FirstWordItem("fw_toy_ball", FirstWordCategory.TOYS, "Ball", "गेंद", "Bounce the colorful ball!", "Ball! Bounce the ball.", "गेंद! रंग-बिरंगी गेंद उछालो और खेलो!", "ball", CoralContainer, CoralBerry),
        FirstWordItem("fw_toy_kite", FirstWordCategory.TOYS, "Kite", "पतंग", "Fly the kite up high!", "Kite!", "पतंग! आसमान में ऊँची पतंग उड़ाओ!", "kite", SkyBlueContainer, SkyBlue),
        FirstWordItem("fw_toy_top", FirstWordCategory.TOYS, "Spinning Top", "लट्टू", "Spin, spin goes the top!", "Spinning Top!", "लट्टू! गोल-गोल घूमता हुआ प्यारा लट्टू!", "top", MintContainer, MintMeadow),
        FirstWordItem("fw_toy_blocks", FirstWordCategory.TOYS, "Toys", "खिलौने", "Share toys with friends!", "Toys!", "खिलौने! दोस्तों के साथ मिलकर खिलौनों से खेलो।", "play_toys", PeachContainer, PeachApricot),
        // Places
        FirstWordItem("fw_plc_home", FirstWordCategory.PLACES, "Home", "घर", "Home is full of love!", "Home! Sweet home.", "घर! हमारा घर प्यार और खुशियों से भरा है!", "house", PeachContainer, PeachApricot),
        FirstWordItem("fw_plc_school", FirstWordCategory.PLACES, "School", "स्कूल", "We learn together at school!", "School!", "स्कूल! हम स्कूल में नई-नई बातें सीखते हैं!", "go_school", SunnyContainer, SunnyGold),
        FirstWordItem("fw_plc_park", FirstWordCategory.PLACES, "Park", "बगीचा", "Run and swing in the park!", "Park!", "बगीचा! हरे-भरे बगीचे में खेलो और झूला झूलो!", "fw_park", LeafContainer, LeafGreen),
        FirstWordItem("fw_plc_forest", FirstWordCategory.PLACES, "Forest", "जंगल", "Trees and birds live here!", "Forest!", "जंगल! जंगल में पेड़, जानवर और पक्षी रहते हैं!", "tree", MintContainer, MintMeadow),
        // All 10 Required Action Words
        FirstWordItem("fw_act_run", FirstWordCategory.ACTIONS, "Run", "दौड़ना", "Run fast in the park!", "Run! Let's run safely!", "दौड़ना! बगीचे में तेज़ और सुरक्षित दौड़ो!", "fw_action_run", CoralContainer, CoralBerry),
        FirstWordItem("fw_act_walk", FirstWordCategory.ACTIONS, "Walk", "चलना", "Walk slowly step by step.", "Walk! Step by step!", "चलना! कदम से कदम मिलाकर आराम से चलो।", "fw_action_walk", MintContainer, MintMeadow),
        FirstWordItem("fw_act_eat", FirstWordCategory.ACTIONS, "Eat", "खाना", "Eat healthy fruits & food.", "Eat! Yummy healthy food!", "खाना! सेहतमंद फल और स्वादिष्ट खाना खाओ!", "eat_food", PeachContainer, PeachApricot),
        FirstWordItem("fw_act_drink", FirstWordCategory.ACTIONS, "Drink", "पीना", "Drink clean water daily.", "Drink! Drink fresh water!", "पीना! रोज़ साफ और ताज़ा पानी पियो!", "drink_water", SkyBlueContainer, SkyBlue),
        FirstWordItem("fw_act_sleep", FirstWordCategory.ACTIONS, "Sleep", "सोना", "Sleep peacefully at night.", "Sleep! Goodnight!", "सोना! रात को चैन की मीठी नींद सो जाओ!", "sleep_bed", PeriwinkleContainer, PeriwinklePrimary),
        FirstWordItem("fw_act_read", FirstWordCategory.ACTIONS, "Read", "पढ़ना", "Read fun picture books.", "Read! Read a story!", "पढ़ना! मज़ेदार कहानियों की किताब पढ़ो!", "book", SunnyContainer, SunnyGold),
        FirstWordItem("fw_act_write", FirstWordCategory.ACTIONS, "Write", "लिखना", "Write and trace letters.", "Write! Draw with care!", "लिखना! सुंदर-सुंदर अक्षर लिखना सीखो!", "fw_pencil", BerryContainer, BerryPurple),
        FirstWordItem("fw_act_play", FirstWordCategory.ACTIONS, "Play", "खेलना", "Play nicely with friends.", "Play! Let's play!", "खेलना! दोस्तों के साथ प्यार से खेलो!", "play_toys", CoralContainer, CoralBerry),
        FirstWordItem("fw_act_jump", FirstWordCategory.ACTIONS, "Jump", "कूदना", "Jump high like a bunny!", "Jump! Hop, hop!", "कूदना! प्यारे खरगोश की तरह ऊँचा कूदो!", "fw_action_jump", LeafContainer, LeafGreen),
        FirstWordItem("fw_act_dance", FirstWordCategory.ACTIONS, "Dance", "नाचना", "Dance to happy music!", "Dance! Twirl and smile!", "नाचना! मीठे संगीत पर खुशी से नाचो!", "fw_action_dance", SunnyContainer, SunnyGold)
    )

    val simpleSentences: List<SimpleSentenceItem> = listOf(
        SimpleSentenceItem("sent_cat", listOf("This", "is", "a", "cat"), "This is a cat.", "यह एक बिल्ली है।", "This is a cat.", "यह एक बिल्ली है।", "cat", CoralContainer, CoralBerry),
        SimpleSentenceItem("sent_apples", listOf("I", "like", "apples"), "I like apples.", "मुझे सेब पसंद हैं।", "I like apples.", "मुझे सेब पसंद हैं।", "apple", CoralContainer, CoralBerry),
        SimpleSentenceItem("sent_happy", listOf("I", "am", "happy"), "I am happy.", "मैं खुश हूँ।", "I am happy.", "मैं खुश हूँ।", "emotion_happy", SunnyContainer, SunnyGold),
        SimpleSentenceItem("sent_ball", listOf("This", "is", "my", "ball"), "This is my ball.", "यह मेरी गेंद है।", "This is my ball.", "यह मेरी गेंद है।", "ball", SkyBlueContainer, SkyBlue),
        SimpleSentenceItem("sent_water", listOf("I", "drink", "water"), "I drink water.", "मैं पानी पीता हूँ।", "I drink water.", "मैं पानी पीता हूँ।", "drink_water", SkyBlueContainer, SkyBlue),
        SimpleSentenceItem("sent_family", listOf("I", "love", "my", "family"), "I love my family.", "मैं अपने परिवार से प्यार करता हूँ।", "I love my family.", "मैं अपने परिवार से प्यार करता हूँ।", "family_hero", PeachContainer, PeachApricot),
        SimpleSentenceItem("sent_book", listOf("I", "read", "a", "book"), "I read a book.", "मैं एक किताब पढ़ता हूँ।", "I read a book.", "मैं एक किताब पढ़ता हूँ।", "book", MintContainer, MintMeadow),
        SimpleSentenceItem("sent_play", listOf("We", "play", "together"), "We play together.", "हम साथ में खेलते हैं।", "We play together.", "हम साथ में खेलते हैं।", "play_toys", LeafContainer, LeafGreen)
    )

    // --- 7. Achievement Garden Specs ---

    val gardenRewards: List<GardenRewardSpec> = listOf(
        GardenRewardSpec(
            id = "badge_alphabet_explorer",
            title = "Alphabet Explorer",
            description = "Started exploring ABCs & phonics!",
            kind = GardenRewardKind.BADGE,
            illustrationKey = "garden_sunflower",
            unlockHint = "Explore 5 English letters or phonics cards",
            color = SunnyGold
        ),
        GardenRewardSpec(
            id = "badge_number_star",
            title = "Number Star",
            description = "Counted & explored numbers happily!",
            kind = GardenRewardKind.BADGE,
            illustrationKey = "star",
            unlockHint = "View 5 numbers or solve 3 maths activities",
            color = SkyBlue
        ),
        GardenRewardSpec(
            id = "badge_little_artist",
            title = "Little Artist",
            description = "Traced & drew with creativity!",
            kind = GardenRewardKind.DECORATION,
            illustrationKey = "draw_palette",
            unlockHint = "Complete 3 Draw & Trace creations",
            color = CoralBerry
        ),
        GardenRewardSpec(
            id = "badge_story_explorer",
            title = "Story Explorer",
            description = "Listened to a cozy Story Time tale!",
            kind = GardenRewardKind.DECORATION,
            illustrationKey = "story_book",
            unlockHint = "Finish any story in Story Time",
            color = PeriwinklePrimary
        ),
        GardenRewardSpec(
            id = "badge_nature_friend",
            title = "Nature Friend",
            description = "Visited Animals, Fruits & Plants!",
            kind = GardenRewardKind.FLOWER,
            illustrationKey = "garden_flower_bloom",
            unlockHint = "Explore 6 Fruits, Animals, or Birds cards",
            color = LeafGreen
        ),
        GardenRewardSpec(
            id = "badge_bilingual_star",
            title = "Bilingual Star",
            description = "Practiced Hindi Varnamala & First Words!",
            kind = GardenRewardKind.FLOWER,
            illustrationKey = "garden_rainbow",
            unlockHint = "Explore 5 Hindi Swar/Vyanjan or First Words",
            color = PeachApricot
        ),
        GardenRewardSpec(
            id = "decor_butterfly_buddy",
            title = "Butterfly Buddy",
            description = "Fluttered in after 10 cheerful stars!",
            kind = GardenRewardKind.DECORATION,
            illustrationKey = "butterfly",
            unlockHint = "Collect 10 total learning stars",
            color = BerryPurple
        ),
        GardenRewardSpec(
            id = "flower_kindness_rose",
            title = "Kindness Bloom",
            description = "Bloomed from Good Habits & Feelings!",
            kind = GardenRewardKind.FLOWER,
            illustrationKey = "habit_thankyou",
            unlockHint = "Explore 3 Habits, Family, or Feelings cards",
            color = CoralBerry
        ),
        GardenRewardSpec(
            id = "badge_learning_champion",
            title = "Learning Champion",
            description = "A true Little Genius explorer!",
            kind = GardenRewardKind.BADGE,
            illustrationKey = "garden_tree",
            unlockHint = "Earn 25 stars & explore 4 modules",
            color = MintMeadow
        )
    )
}
