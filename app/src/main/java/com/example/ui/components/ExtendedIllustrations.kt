package com.example.ui.components

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.lerp
import com.example.ui.theme.*
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal fun DrawScope.drawExtendedIllustration(
    key: String,
    cx: Float,
    cy: Float,
    r: Float,
    accentColor: Color,
    phase: Float
): Boolean {
    when (key) {
        // Family
        "family_mother" -> drawFamilyPerson(cx, cy, r, Color(0xFFF6C6A5), Color(0xFF4B3025), RoseBerryAccent, longHair = true, bun = true)
        "family_father" -> drawFamilyPerson(cx, cy, r, Color(0xFFF0BC98), Color(0xFF3E2920), SkyBlueAccent, beard = true)
        "family_brother" -> drawFamilyPerson(cx, cy, r * 0.9f, Color(0xFFF6C6A5), Color(0xFF5A3D2E), HoneyGold, cap = true)
        "family_sister" -> drawFamilyPerson(cx, cy, r * 0.9f, Color(0xFFF6C6A5), Color(0xFF5A3D2E), MintAccent, pigtails = true)
        "family_baby" -> drawBabyCharacter(cx, cy, r)
        "family_grandmother" -> drawFamilyPerson(cx, cy, r, Color(0xFFF4C5A3), Color(0xFFE0E4EC), LavenderAccent, longHair = true, bun = true, glasses = true)
        "family_grandfather" -> drawFamilyPerson(cx, cy, r, Color(0xFFF0BC98), Color(0xFFDCE2EA), PeachCoralAccent, glasses = true, mustache = true)
        "family_uncle" -> drawFamilyPerson(cx, cy, r, Color(0xFFEBB691), Color(0xFF422C22), MintAccent, mustache = true)
        "family_aunt" -> drawFamilyPerson(cx, cy, r, Color(0xFFF5C6A5), Color(0xFF4D3226), LavenderAccent, longHair = true, flowerClip = true)
        "family_hero" -> drawFamilyGroupHero(cx, cy, r)

        // Vehicles
        "car" -> drawClayCar(cx, cy, r)
        "bus" -> drawClayBus(cx, cy, r)
        "bicycle" -> drawClayBicycle(cx, cy, r)
        "motorcycle" -> drawClayMotorcycle(cx, cy, r)
        "truck" -> drawClayTruck(cx, cy, r)
        "auto_rickshaw" -> drawClayAutoRickshaw(cx, cy, r)
        "ambulance" -> drawClayAmbulance(cx, cy, r)
        "fire_truck" -> drawClayFireTruck(cx, cy, r)
        "aeroplane" -> drawClayAeroplane(cx, cy, r, phase)
        "helicopter" -> drawClayHelicopter(cx, cy, r, phase)
        "hot_air_balloon" -> drawClayHotAirBalloon(cx, cy, r)
        "boat" -> drawClayBoat(cx, cy, r)
        "submarine" -> drawClaySubmarine(cx, cy, r)
        "train" -> drawClayTrain(cx, cy, r)
        "metro" -> drawClayMetro(cx, cy, r)

        // Daily Activities & Good Habits
        "wake_up" -> drawWakeUpSunBed(cx, cy, r, phase)
        "brush_teeth" -> drawBrushTeeth(cx, cy, r)
        "take_bath" -> drawTakeBath(cx, cy, r)
        "wash_hands" -> drawWashHands(cx, cy, r)
        "get_dressed" -> drawGetDressed(cx, cy, r)
        "eat_food" -> drawEatFood(cx, cy, r)
        "drink_water" -> drawDrinkWater(cx, cy, r)
        "go_school" -> drawGoSchool(cx, cy, r)
        "play_toys" -> drawPlayToys(cx, cy, r)
        "sleep_bed" -> drawSleepMoonBed(cx, cy, r)
        "habit_please" -> drawHeartHands(cx, cy, r, RoseBerryAccent, SoftYellow)
        "habit_thankyou" -> drawThankYouFlower(cx, cy, r)
        "habit_share" -> drawShareToys(cx, cy, r)
        "habit_organize" -> drawOrganizeBasket(cx, cy, r)
        "habit_cover_mouth" -> drawCoverMouthCare(cx, cy, r)
        "habit_respect" -> drawRespectHands(cx, cy, r)
        "habit_kind" -> drawKindHeart(cx, cy, r)
        "habits_hero" -> drawHabitsHero(cx, cy, r)

        // Emotions
        "emotion_happy" -> drawEmotionFace(cx, cy, r, SoftYellow, "happy")
        "emotion_sad" -> drawEmotionFace(cx, cy, r, PastelBlue, "sad")
        "emotion_angry" -> drawEmotionFace(cx, cy, r, SoftPeach, "angry")
        "emotion_excited" -> drawEmotionFace(cx, cy, r, Color(0xFFFFD8E5), "excited")
        "emotion_surprised" -> drawEmotionFace(cx, cy, r, LavenderPastel, "surprised")
        "emotion_scared" -> drawEmotionFace(cx, cy, r, Color(0xFFE6DCF9), "scared")
        "emotion_sleepy" -> drawEmotionFace(cx, cy, r, PastelBlue, "sleepy")
        "emotion_confused" -> drawEmotionFace(cx, cy, r, Color(0xFFFFE7C8), "confused")
        "emotion_calm" -> drawEmotionFace(cx, cy, r, MintGreen, "calm")
        "emotion_proud" -> drawEmotionFace(cx, cy, r, Color(0xFFFFE59D), "proud")

        // Phonics extras
        "hat" -> drawHat(cx, cy, r)
        "phonics_hero" -> drawPhonicsHero(cx, cy, r, accentColor)

        // Story Time
        "story_crow_pitcher" -> drawCrowAndPot(cx, cy, r)
        "story_mouse" -> drawCuteMouse(cx, cy, r)
        "story_woodcutter_axe" -> drawWoodcutterAxe(cx, cy, r)
        "story_greedy_dog" -> drawPuppyAndWater(cx, cy, r)
        "story_bedtime_cloud" -> drawBedtimeCloud(cx, cy, r, phase)

        // First Words & Actions
        "fw_chair" -> drawChair(cx, cy, r)
        "fw_table" -> drawTable(cx, cy, r)
        "fw_pencil" -> drawPencil(cx, cy, r)
        "fw_bag" -> drawSchoolBag(cx, cy, r)
        "fw_shirt" -> drawCuteShirt(cx, cy, r)
        "fw_shoes" -> drawShoes(cx, cy, r)
        "fw_park" -> drawSunnyPark(cx, cy, r)
        "fw_action_run" -> drawActionSticker(cx, cy, r, CoralBerry, "run")
        "fw_action_walk" -> drawActionSticker(cx, cy, r, MintMeadow, "walk")
        "fw_action_jump" -> drawActionSticker(cx, cy, r, LeafGreen, "jump")
        "fw_action_dance" -> drawActionSticker(cx, cy, r, SunnyGold, "dance")

        // Modules & Achievement Garden
        "draw_palette" -> drawPaintPalette(cx, cy, r)
        "story_book" -> drawOpenStoryBook(cx, cy, r)
        "voice_mic" -> drawFriendlyMic(cx, cy, r, accentColor)
        "journey_map" -> drawJourneyMap(cx, cy, r)
        "maths_abacus" -> drawMathsAbacus(cx, cy, r)
        "garden_sunflower" -> drawSunflower(cx, cy, r)
        "garden_flower_bloom" -> drawThankYouFlower(cx, cy, r)
        "garden_tree" -> drawGardenTree(cx, cy, r)
        "garden_rainbow" -> drawGardenRainbow(cx, cy, r)

        else -> return false
    }
    return true
}

private fun softClay(base: Color, cx: Float, cy: Float, r: Float): Brush =
    Brush.radialGradient(
        colors = listOf(lerp(base, Color.White, 0.36f), base, lerp(base, IllustrationInk, 0.16f)),
        center = Offset(cx - r * 0.28f, cy - r * 0.3f),
        radius = r * 1.45f
    )

private fun DrawScope.drawFriendlyEyesAndSmile(cx: Float, cy: Float, spread: Float, eyeR: Float) {
    drawCircle(IllustrationInk, eyeR, Offset(cx - spread, cy))
    drawCircle(IllustrationInk, eyeR, Offset(cx + spread, cy))
    drawCircle(Color.White, eyeR * 0.35f, Offset(cx - spread - eyeR * 0.25f, cy - eyeR * 0.25f))
    drawCircle(Color.White, eyeR * 0.35f, Offset(cx + spread - eyeR * 0.25f, cy - eyeR * 0.25f))
    drawCircle(Color(0xFFFF96AB).copy(alpha = 0.5f), eyeR * 1.15f, Offset(cx - spread * 1.45f, cy + eyeR * 1.3f))
    drawCircle(Color(0xFFFF96AB).copy(alpha = 0.5f), eyeR * 1.15f, Offset(cx + spread * 1.45f, cy + eyeR * 1.3f))
    val smile = Path().apply {
        moveTo(cx - spread * 0.55f, cy + eyeR * 1.25f)
        quadraticTo(cx, cy + eyeR * 2.35f, cx + spread * 0.55f, cy + eyeR * 1.25f)
    }
    drawPath(smile, color = IllustrationInk, style = Stroke(width = eyeR * 0.55f, cap = StrokeCap.Round))
}

private fun DrawScope.drawFamilyPerson(
    cx: Float,
    cy: Float,
    r: Float,
    skin: Color,
    hair: Color,
    shirt: Color,
    longHair: Boolean = false,
    bun: Boolean = false,
    pigtails: Boolean = false,
    beard: Boolean = false,
    mustache: Boolean = false,
    glasses: Boolean = false,
    cap: Boolean = false,
    flowerClip: Boolean = false
) {
    if (longHair) {
        drawRoundRect(
            color = hair,
            topLeft = Offset(cx - r * 0.52f, cy - r * 0.72f),
            size = Size(r * 1.04f, r * 0.92f),
            cornerRadius = CornerRadius(r * 0.36f, r * 0.36f)
        )
    }
    if (bun) {
        drawCircle(hair, r * 0.24f, Offset(cx, cy - r * 0.84f))
    }
    if (pigtails) {
        drawCircle(hair, r * 0.2f, Offset(cx - r * 0.52f, cy - r * 0.28f))
        drawCircle(hair, r * 0.2f, Offset(cx + r * 0.52f, cy - r * 0.28f))
    }
    // Shoulders & shirt
    drawRoundRect(
        brush = softClay(shirt, cx, cy + r * 0.45f, r),
        topLeft = Offset(cx - r * 0.54f, cy + r * 0.16f),
        size = Size(r * 1.08f, r * 0.72f),
        cornerRadius = CornerRadius(r * 0.36f, r * 0.36f)
    )
    // Ears
    drawCircle(skin, r * 0.11f, Offset(cx - r * 0.44f, cy - r * 0.24f))
    drawCircle(skin, r * 0.11f, Offset(cx + r * 0.44f, cy - r * 0.24f))
    // Head
    drawCircle(softClay(skin, cx, cy - r * 0.26f, r * 0.65f), r * 0.44f, Offset(cx, cy - r * 0.26f))
    // Hair top
    drawArc(
        color = hair,
        startAngle = 185f,
        sweepAngle = 170f,
        useCenter = true,
        topLeft = Offset(cx - r * 0.45f, cy - r * 0.72f),
        size = Size(r * 0.90f, r * 0.54f)
    )
    if (cap) {
        drawArc(
            color = shirt,
            startAngle = 180f,
            sweepAngle = 180f,
            useCenter = true,
            topLeft = Offset(cx - r * 0.46f, cy - r * 0.78f),
            size = Size(r * 0.92f, r * 0.48f)
        )
        drawRoundRect(
            color = HoneyGold,
            topLeft = Offset(cx - r * 0.48f, cy - r * 0.56f),
            size = Size(r * 0.96f, r * 0.12f),
            cornerRadius = CornerRadius(r * 0.06f, r * 0.06f)
        )
    }
    if (flowerClip) {
        drawCircle(HoneyGold, r * 0.11f, Offset(cx + r * 0.32f, cy - r * 0.54f))
        drawCircle(RoseBerryAccent, r * 0.06f, Offset(cx + r * 0.32f, cy - r * 0.54f))
    }
    if (beard) {
        drawArc(
            color = hair.copy(alpha = 0.85f),
            startAngle = 15f,
            sweepAngle = 150f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.38f, cy - r * 0.24f),
            size = Size(r * 0.76f, r * 0.44f),
            style = Stroke(width = r * 0.12f, cap = StrokeCap.Round)
        )
    }
    if (mustache) {
        drawArc(
            color = hair,
            startAngle = 200f,
            sweepAngle = 140f,
            useCenter = false,
            topLeft = Offset(cx - r * 0.2f, cy - r * 0.16f),
            size = Size(r * 0.4f, r * 0.14f),
            style = Stroke(width = r * 0.07f, cap = StrokeCap.Round)
        )
    }
    drawFriendlyEyesAndSmile(cx, cy - r * 0.27f, r * 0.16f, r * 0.055f)
    if (glasses) {
        drawCircle(IllustrationInk, r * 0.12f, Offset(cx - r * 0.16f, cy - r * 0.27f), style = Stroke(width = r * 0.045f))
        drawCircle(IllustrationInk, r * 0.12f, Offset(cx + r * 0.16f, cy - r * 0.27f), style = Stroke(width = r * 0.045f))
        drawLine(IllustrationInk, Offset(cx - r * 0.04f, cy - r * 0.27f), Offset(cx + r * 0.04f, cy - r * 0.27f), strokeWidth = r * 0.04f)
    }
}

private fun DrawScope.drawBabyCharacter(cx: Float, cy: Float, r: Float) {
    val skin = Color(0xFFF8CCB0)
    drawRoundRect(
        brush = softClay(SoftPeach, cx, cy + r * 0.36f, r),
        topLeft = Offset(cx - r * 0.44f, cy + r * 0.14f),
        size = Size(r * 0.88f, r * 0.64f),
        cornerRadius = CornerRadius(r * 0.34f, r * 0.34f)
    )
    drawCircle(softClay(skin, cx, cy - r * 0.16f, r * 0.7f), r * 0.46f, Offset(cx, cy - r * 0.16f))
    // Cute little curl on top
    val curl = Path().apply {
        moveTo(cx, cy - r * 0.60f)
        quadraticTo(cx + r * 0.16f, cy - r * 0.84f, cx + r * 0.02f, cy - r * 0.68f)
    }
    drawPath(curl, color = Color(0xFF5A3D2E), style = Stroke(width = r * 0.07f, cap = StrokeCap.Round))
    drawFriendlyEyesAndSmile(cx, cy - r * 0.18f, r * 0.17f, r * 0.06f)
    // Pacifier dot
    drawCircle(SkyBlueAccent, r * 0.11f, Offset(cx, cy + r * 0.04f))
}

private fun DrawScope.drawFamilyGroupHero(cx: Float, cy: Float, r: Float) {
    drawFamilyPerson(cx - r * 0.46f, cy + r * 0.04f, r * 0.62f, Color(0xFFF0BC98), Color(0xFF3E2920), SkyBlueAccent)
    drawFamilyPerson(cx + r * 0.46f, cy + r * 0.04f, r * 0.62f, Color(0xFFF6C6A5), Color(0xFF4B3025), RoseBerryAccent, longHair = true)
    drawFamilyPerson(cx, cy + r * 0.28f, r * 0.56f, Color(0xFFF8CCB0), Color(0xFF5A3D2E), HoneyGold)
    drawKindHeart(cx, cy - r * 0.62f, r * 0.28f)
}

private fun DrawScope.drawWheel(x: Float, y: Float, radius: Float) {
    drawCircle(IllustrationInk, radius, Offset(x, y))
    drawCircle(Color(0xFFE5EDF5), radius * 0.46f, Offset(x, y))
}

private fun DrawScope.drawClayCar(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(RoseBerryAccent, cx, cy, r), Offset(cx - r * 0.62f, cy - r * 0.46f), Size(r * 1.15f, r * 0.56f), CornerRadius(r * 0.22f, r * 0.22f))
    drawRoundRect(Color(0xFFDFF4FF), Offset(cx - r * 0.48f, cy - r * 0.36f), Size(r * 0.40f, r * 0.28f), CornerRadius(r * 0.1f, r * 0.1f))
    drawRoundRect(Color(0xFFDFF4FF), Offset(cx + r * 0.02f, cy - r * 0.36f), Size(r * 0.38f, r * 0.28f), CornerRadius(r * 0.1f, r * 0.1f))
    drawRoundRect(softClay(RoseBerryAccent, cx, cy + r * 0.12f, r), Offset(cx - r * 0.92f, cy - r * 0.06f), Size(r * 1.84f, r * 0.52f), CornerRadius(r * 0.24f, r * 0.24f))
    drawCircle(SoftYellow, r * 0.11f, Offset(cx + r * 0.80f, cy + r * 0.14f))
    drawWheel(cx - r * 0.48f, cy + r * 0.48f, r * 0.24f)
    drawWheel(cx + r * 0.48f, cy + r * 0.48f, r * 0.24f)
}

private fun DrawScope.drawClayBus(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(HoneyGold, cx, cy, r), Offset(cx - r * 0.95f, cy - r * 0.44f), Size(r * 1.9f, r * 0.92f), CornerRadius(r * 0.22f, r * 0.22f))
    listOf(-0.62f, -0.14f, 0.34f).forEach { wx ->
        drawRoundRect(Color(0xFFDFF4FF), Offset(cx + r * wx, cy - r * 0.28f), Size(r * 0.38f, r * 0.34f), CornerRadius(r * 0.08f, r * 0.08f))
    }
    drawRoundRect(PeachCoralAccent, Offset(cx - r * 0.95f, cy + r * 0.16f), Size(r * 1.9f, r * 0.12f), CornerRadius(0f, 0f))
    drawWheel(cx - r * 0.54f, cy + r * 0.50f, r * 0.23f)
    drawWheel(cx + r * 0.54f, cy + r * 0.50f, r * 0.23f)
}

private fun DrawScope.drawClayBicycle(cx: Float, cy: Float, r: Float) {
    val wheelR = r * 0.34f
    val leftW = Offset(cx - r * 0.52f, cy + r * 0.28f)
    val rightW = Offset(cx + r * 0.52f, cy + r * 0.28f)
    drawCircle(IllustrationInk, wheelR, leftW, style = Stroke(width = r * 0.08f))
    drawCircle(IllustrationInk, wheelR, rightW, style = Stroke(width = r * 0.08f))
    val crank = Offset(cx - r * 0.04f, cy + r * 0.28f)
    val seat = Offset(cx - r * 0.24f, cy - r * 0.22f)
    val steer = Offset(cx + r * 0.30f, cy - r * 0.24f)
    drawLine(MintAccent, leftW, crank, r * 0.08f, StrokeCap.Round)
    drawLine(MintAccent, crank, seat, r * 0.08f, StrokeCap.Round)
    drawLine(MintAccent, seat, steer, r * 0.08f, StrokeCap.Round)
    drawLine(MintAccent, crank, steer, r * 0.08f, StrokeCap.Round)
    drawLine(MintAccent, rightW, Offset(cx + r * 0.34f, cy - r * 0.36f), r * 0.08f, StrokeCap.Round)
    drawRoundRect(PeachCoralAccent, Offset(seat.x - r * 0.16f, seat.y - r * 0.08f), Size(r * 0.32f, r * 0.10f), CornerRadius(r * 0.05f, r * 0.05f))
}

private fun DrawScope.drawClayMotorcycle(cx: Float, cy: Float, r: Float) {
    drawWheel(cx - r * 0.54f, cy + r * 0.34f, r * 0.28f)
    drawWheel(cx + r * 0.54f, cy + r * 0.34f, r * 0.28f)
    drawRoundRect(softClay(SkyBlueAccent, cx, cy, r), Offset(cx - r * 0.52f, cy - r * 0.16f), Size(r * 1.02f, r * 0.38f), CornerRadius(r * 0.18f, r * 0.18f))
    drawLine(IllustrationInk, Offset(cx + r * 0.24f, cy - r * 0.38f), Offset(cx + r * 0.54f, cy + r * 0.34f), r * 0.09f, StrokeCap.Round)
    drawCircle(SoftYellow, r * 0.13f, Offset(cx + r * 0.56f, cy - r * 0.10f))
}

private fun DrawScope.drawClayTruck(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(PeachCoralAccent, cx - r * 0.2f, cy, r), Offset(cx - r * 0.92f, cy - r * 0.44f), Size(r * 1.24f, r * 0.86f), CornerRadius(r * 0.14f, r * 0.14f))
    drawRoundRect(softClay(SkyBlueAccent, cx + r * 0.55f, cy + r * 0.08f, r * 0.7f), Offset(cx + r * 0.28f, cy - r * 0.20f), Size(r * 0.64f, r * 0.62f), CornerRadius(r * 0.16f, r * 0.16f))
    drawRoundRect(Color(0xFFDFF4FF), Offset(cx + r * 0.42f, cy - r * 0.10f), Size(r * 0.38f, r * 0.26f), CornerRadius(r * 0.08f, r * 0.08f))
    drawWheel(cx - r * 0.52f, cy + r * 0.46f, r * 0.23f)
    drawWheel(cx + r * 0.54f, cy + r * 0.46f, r * 0.23f)
}

private fun DrawScope.drawClayAutoRickshaw(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(MintAccent, cx, cy + r * 0.04f, r), Offset(cx - r * 0.72f, cy - r * 0.36f), Size(r * 1.44f, r * 0.80f), CornerRadius(r * 0.34f, r * 0.34f))
    drawArc(SoftYellow, 180f, 180f, true, Offset(cx - r * 0.76f, cy - r * 0.58f), Size(r * 1.52f, r * 0.52f))
    drawRoundRect(Color(0xFFDFF4FF), Offset(cx - r * 0.44f, cy - r * 0.24f), Size(r * 0.88f, r * 0.32f), CornerRadius(r * 0.10f, r * 0.10f))
    drawWheel(cx - r * 0.46f, cy + r * 0.48f, r * 0.22f)
    drawWheel(cx + r * 0.48f, cy + r * 0.48f, r * 0.22f)
}

private fun DrawScope.drawClayAmbulance(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(Color(0xFFF6F9FC), cx, cy, r), Offset(cx - r * 0.90f, cy - r * 0.38f), Size(r * 1.80f, r * 0.84f), CornerRadius(r * 0.22f, r * 0.22f))
    drawRoundRect(SkyBlueAccent, Offset(cx + r * 0.34f, cy - r * 0.24f), Size(r * 0.42f, r * 0.28f), CornerRadius(r * 0.08f, r * 0.08f))
    // Friendly medical cross
    drawRoundRect(RoseBerryAccent, Offset(cx - r * 0.48f, cy - r * 0.18f), Size(r * 0.14f, r * 0.44f), CornerRadius(r * 0.04f, r * 0.04f))
    drawRoundRect(RoseBerryAccent, Offset(cx - r * 0.63f, cy - r * 0.03f), Size(r * 0.44f, r * 0.14f), CornerRadius(r * 0.04f, r * 0.04f))
    drawCircle(SkyBlueAccent, r * 0.12f, Offset(cx, cy - r * 0.46f))
    drawWheel(cx - r * 0.50f, cy + r * 0.48f, r * 0.22f)
    drawWheel(cx + r * 0.50f, cy + r * 0.48f, r * 0.22f)
}

private fun DrawScope.drawClayFireTruck(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(Color(0xFFE85252), cx, cy, r), Offset(cx - r * 0.92f, cy - r * 0.34f), Size(r * 1.84f, r * 0.80f), CornerRadius(r * 0.20f, r * 0.20f))
    drawRoundRect(Color(0xFFDFF4FF), Offset(cx + r * 0.36f, cy - r * 0.20f), Size(r * 0.42f, r * 0.28f), CornerRadius(r * 0.08f, r * 0.08f))
    // White ladder on top
    drawRoundRect(Color.White, Offset(cx - r * 0.82f, cy - r * 0.52f), Size(r * 1.10f, r * 0.14f), CornerRadius(r * 0.06f, r * 0.06f))
    drawCircle(SoftYellow, r * 0.12f, Offset(cx + r * 0.54f, cy - r * 0.44f))
    drawWheel(cx - r * 0.54f, cy + r * 0.48f, r * 0.22f)
    drawWheel(cx + r * 0.54f, cy + r * 0.48f, r * 0.22f)
}

private fun DrawScope.drawClayAeroplane(cx: Float, cy: Float, r: Float, phase: Float) {
    val lift = (phase - 0.5f) * r * 0.12f
    val wing = Path().apply {
        moveTo(cx - r * 0.22f, cy + lift)
        lineTo(cx - r * 0.46f, cy - r * 0.74f + lift)
        lineTo(cx + r * 0.06f, cy - r * 0.74f + lift)
        lineTo(cx + r * 0.22f, cy + lift)
        close()
    }
    drawPath(wing, brush = softClay(PeachCoralAccent, cx, cy - r * 0.35f, r))
    drawRoundRect(softClay(SkyBlueAccent, cx, cy + lift, r), Offset(cx - r * 0.88f, cy - r * 0.20f + lift), Size(r * 1.76f, r * 0.44f), CornerRadius(r * 0.24f, r * 0.24f))
    val tail = Path().apply {
        moveTo(cx - r * 0.86f, cy - r * 0.10f + lift)
        lineTo(cx - r * 0.96f, cy - r * 0.54f + lift)
        lineTo(cx - r * 0.56f, cy - r * 0.14f + lift)
        close()
    }
    drawPath(tail, color = HoneyGold)
    listOf(-0.22f, 0.10f, 0.42f).forEach { wx ->
        drawCircle(Color.White, r * 0.09f, Offset(cx + r * wx, cy + lift))
    }
}

private fun DrawScope.drawClayHelicopter(cx: Float, cy: Float, r: Float, phase: Float) {
    val bladeW = r * (0.65f + phase * 0.45f)
    drawLine(IllustrationInk, Offset(cx, cy - r * 0.42f), Offset(cx, cy - r * 0.68f), r * 0.09f)
    drawLine(HoneyGold, Offset(cx - bladeW, cy - r * 0.68f), Offset(cx + bladeW, cy - r * 0.68f), r * 0.10f, StrokeCap.Round)
    drawLine(MintAccent, Offset(cx - r * 0.82f, cy + r * 0.02f), Offset(cx - r * 0.2f, cy + r * 0.02f), r * 0.14f, StrokeCap.Round)
    drawOval(softClay(MintAccent, cx + r * 0.1f, cy, r), Offset(cx - r * 0.42f, cy - r * 0.42f), Size(r * 1.18f, r * 0.84f))
    drawOval(Color(0xFFDFF4FF), Offset(cx + r * 0.08f, cy - r * 0.28f), Size(r * 0.58f, r * 0.44f))
    drawLine(IllustrationInk, Offset(cx - r * 0.25f, cy + r * 0.56f), Offset(cx + r * 0.55f, cy + r * 0.56f), r * 0.08f, StrokeCap.Round)
}

private fun DrawScope.drawClayHotAirBalloon(cx: Float, cy: Float, r: Float) {
    drawCircle(softClay(RoseBerryAccent, cx, cy - r * 0.22f, r), r * 0.66f, Offset(cx, cy - r * 0.22f))
    drawOval(SoftYellow.copy(alpha = 0.85f), Offset(cx - r * 0.26f, cy - r * 0.86f), Size(r * 0.52f, r * 1.26f))
    drawLine(Color(0xFF8D5524), Offset(cx - r * 0.22f, cy + r * 0.42f), Offset(cx - r * 0.16f, cy + r * 0.66f), r * 0.05f)
    drawLine(Color(0xFF8D5524), Offset(cx + r * 0.22f, cy + r * 0.42f), Offset(cx + r * 0.16f, cy + r * 0.66f), r * 0.05f)
    drawRoundRect(Color(0xFFC68B59), Offset(cx - r * 0.24f, cy + r * 0.62f), Size(r * 0.48f, r * 0.30f), CornerRadius(r * 0.08f, r * 0.08f))
}

private fun DrawScope.drawClayBoat(cx: Float, cy: Float, r: Float) {
    val hull = Path().apply {
        moveTo(cx - r * 0.86f, cy + r * 0.18f)
        lineTo(cx + r * 0.86f, cy + r * 0.18f)
        lineTo(cx + r * 0.56f, cy + r * 0.64f)
        lineTo(cx - r * 0.56f, cy + r * 0.64f)
        close()
    }
    drawPath(hull, brush = softClay(PeachCoralAccent, cx, cy + r * 0.38f, r))
    drawLine(Color(0xFF8D5524), Offset(cx, cy + r * 0.18f), Offset(cx, cy - r * 0.72f), r * 0.08f)
    val sail = Path().apply {
        moveTo(cx, cy - r * 0.72f)
        lineTo(cx + r * 0.58f, cy + r * 0.08f)
        lineTo(cx, cy + r * 0.08f)
        close()
    }
    drawPath(sail, brush = softClay(SoftYellow, cx + r * 0.2f, cy - r * 0.25f, r))
    drawRoundRect(SkyBlueAccent.copy(alpha = 0.55f), Offset(cx - r * 0.95f, cy + r * 0.60f), Size(r * 1.9f, r * 0.16f), CornerRadius(r * 0.08f, r * 0.08f))
}

private fun DrawScope.drawClaySubmarine(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(HoneyGold, cx, cy + r * 0.08f, r), Offset(cx - r * 0.85f, cy - r * 0.22f), Size(r * 1.7f, r * 0.72f), CornerRadius(r * 0.36f, r * 0.36f))
    drawRoundRect(PeachCoralAccent, Offset(cx - r * 0.24f, cy - r * 0.52f), Size(r * 0.48f, r * 0.34f), CornerRadius(r * 0.12f, r * 0.12f))
    drawLine(IllustrationInk, Offset(cx, cy - r * 0.52f), Offset(cx, cy - r * 0.76f), r * 0.07f, StrokeCap.Round)
    drawLine(IllustrationInk, Offset(cx, cy - r * 0.76f), Offset(cx + r * 0.18f, cy - r * 0.76f), r * 0.07f, StrokeCap.Round)
    listOf(-0.38f, 0f, 0.38f).forEach { wx ->
        drawCircle(Color(0xFFDFF4FF), r * 0.14f, Offset(cx + r * wx, cy + r * 0.14f))
    }
}

private fun DrawScope.drawClayTrain(cx: Float, cy: Float, r: Float) {
    drawRoundRect(Color(0xFF8D5524), Offset(cx - r * 0.62f, cy - r * 0.68f), Size(r * 0.24f, r * 0.34f), CornerRadius(r * 0.06f, r * 0.06f))
    drawCircle(Color.White.copy(alpha = 0.85f), r * 0.14f, Offset(cx - r * 0.52f, cy - r * 0.84f))
    drawRoundRect(softClay(SkyBlueAccent, cx, cy, r), Offset(cx - r * 0.88f, cy - r * 0.42f), Size(r * 1.76f, r * 0.86f), CornerRadius(r * 0.22f, r * 0.22f))
    drawRoundRect(RoseBerryAccent, Offset(cx + r * 0.16f, cy - r * 0.62f), Size(r * 0.62f, r * 0.50f), CornerRadius(r * 0.14f, r * 0.14f))
    drawRoundRect(Color(0xFFDFF4FF), Offset(cx + r * 0.28f, cy - r * 0.48f), Size(r * 0.38f, r * 0.28f), CornerRadius(r * 0.08f, r * 0.08f))
    drawWheel(cx - r * 0.54f, cy + r * 0.50f, r * 0.22f)
    drawWheel(cx, cy + r * 0.50f, r * 0.22f)
    drawWheel(cx + r * 0.54f, cy + r * 0.50f, r * 0.22f)
}

private fun DrawScope.drawClayMetro(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(LavenderAccent, cx, cy, r), Offset(cx - r * 0.94f, cy - r * 0.34f), Size(r * 1.88f, r * 0.76f), CornerRadius(r * 0.34f, r * 0.34f))
    drawRoundRect(SoftYellow, Offset(cx - r * 0.94f, cy + r * 0.18f), Size(r * 1.88f, r * 0.10f))
    listOf(-0.58f, -0.14f, 0.30f).forEach { wx ->
        drawRoundRect(Color(0xFFDFF4FF), Offset(cx + r * wx, cy - r * 0.18f), Size(r * 0.34f, r * 0.26f), CornerRadius(r * 0.08f, r * 0.08f))
    }
    drawWheel(cx - r * 0.52f, cy + r * 0.48f, r * 0.18f)
    drawWheel(cx + r * 0.52f, cy + r * 0.48f, r * 0.18f)
}

private fun DrawScope.drawWakeUpSunBed(cx: Float, cy: Float, r: Float, phase: Float) {
    drawCircle(softClay(HoneyGold, cx, cy - r * 0.18f, r), r * 0.54f, Offset(cx, cy - r * 0.18f))
    for (i in 0 until 8) {
        val ang = i * PI / 4.0 + phase * 0.2
        drawLine(
            HoneyGold,
            Offset(cx + cos(ang).toFloat() * r * 0.62f, cy - r * 0.18f + sin(ang).toFloat() * r * 0.62f),
            Offset(cx + cos(ang).toFloat() * r * 0.85f, cy - r * 0.18f + sin(ang).toFloat() * r * 0.85f),
            r * 0.10f,
            StrokeCap.Round
        )
    }
    drawFriendlyEyesAndSmile(cx, cy - r * 0.18f, r * 0.18f, r * 0.06f)
}

private fun DrawScope.drawBrushTeeth(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(SkyBlueAccent, cx, cy, r), Offset(cx - r * 0.86f, cy + r * 0.12f), Size(r * 1.72f, r * 0.28f), CornerRadius(r * 0.14f, r * 0.14f))
    drawRoundRect(Color.White, Offset(cx - r * 0.72f, cy - r * 0.22f), Size(r * 0.64f, r * 0.34f), CornerRadius(r * 0.10f, r * 0.10f))
    drawCircle(MintAccent.copy(alpha = 0.75f), r * 0.16f, Offset(cx - r * 0.52f, cy - r * 0.34f))
    drawCircle(MintAccent.copy(alpha = 0.75f), r * 0.16f, Offset(cx - r * 0.28f, cy - r * 0.34f))
    drawCircle(SoftYellow, r * 0.12f, Offset(cx + r * 0.42f, cy - r * 0.38f))
}

private fun DrawScope.drawTakeBath(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(Color.White, cx, cy + r * 0.2f, r), Offset(cx - r * 0.84f, cy), Size(r * 1.68f, r * 0.66f), CornerRadius(r * 0.28f, r * 0.28f))
    listOf(
        Offset(cx - r * 0.45f, cy - r * 0.15f) to r * 0.24f,
        Offset(cx, cy - r * 0.28f) to r * 0.28f,
        Offset(cx + r * 0.44f, cy - r * 0.12f) to r * 0.22f,
        Offset(cx - r * 0.22f, cy - r * 0.58f) to r * 0.14f,
        Offset(cx + r * 0.28f, cy - r * 0.56f) to r * 0.12f
    ).forEach { (pt, rad) ->
        drawCircle(softClay(PastelBlue, pt.x, pt.y, rad), rad, pt)
    }
}

private fun DrawScope.drawWashHands(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(RoseBerryAccent, cx, cy + r * 0.28f, r * 0.7f), Offset(cx - r * 0.44f, cy + r * 0.08f), Size(r * 0.88f, r * 0.52f), CornerRadius(r * 0.26f, r * 0.26f))
    listOf(
        Offset(cx - r * 0.36f, cy - r * 0.26f) to r * 0.22f,
        Offset(cx + r * 0.12f, cy - r * 0.34f) to r * 0.26f,
        Offset(cx + r * 0.46f, cy - r * 0.10f) to r * 0.18f,
        Offset(cx - r * 0.52f, cy + r * 0.02f) to r * 0.15f
    ).forEach { (pt, rad) ->
        drawCircle(softClay(SkyBlueAccent.copy(alpha = 0.75f), pt.x, pt.y, rad), rad, pt)
        drawCircle(Color.White.copy(alpha = 0.65f), rad * 0.28f, Offset(pt.x - rad * 0.3f, pt.y - rad * 0.3f))
    }
}

private fun DrawScope.drawGetDressed(cx: Float, cy: Float, r: Float) {
    val shirt = Path().apply {
        moveTo(cx - r * 0.42f, cy - r * 0.58f)
        lineTo(cx - r * 0.86f, cy - r * 0.26f)
        lineTo(cx - r * 0.64f, cy + r * 0.04f)
        lineTo(cx - r * 0.46f, cy - r * 0.08f)
        lineTo(cx - r * 0.46f, cy + r * 0.68f)
        lineTo(cx + r * 0.46f, cy + r * 0.68f)
        lineTo(cx + r * 0.46f, cy - r * 0.08f)
        lineTo(cx + r * 0.64f, cy + r * 0.04f)
        lineTo(cx + r * 0.86f, cy - r * 0.26f)
        lineTo(cx + r * 0.42f, cy - r * 0.58f)
        close()
    }
    drawPath(shirt, brush = softClay(LavenderAccent, cx, cy, r))
    drawCircle(SoftYellow, r * 0.20f, Offset(cx, cy + r * 0.08f))
}

private fun DrawScope.drawEatFood(cx: Float, cy: Float, r: Float) {
    drawCircle(softClay(Color.White, cx, cy, r), r * 0.80f, Offset(cx, cy))
    drawCircle(PastelBlue, r * 0.64f, Offset(cx, cy), style = Stroke(width = r * 0.07f))
    drawCircle(softClay(Color(0xFFE94B5A), cx - r * 0.22f, cy - r * 0.1f, r * 0.4f), r * 0.26f, Offset(cx - r * 0.22f, cy - r * 0.1f))
    drawCircle(softClay(MintAccent, cx + r * 0.24f, cy + r * 0.12f, r * 0.4f), r * 0.24f, Offset(cx + r * 0.24f, cy + r * 0.12f))
    drawCircle(HoneyGold, r * 0.18f, Offset(cx + r * 0.14f, cy - r * 0.26f))
}

private fun DrawScope.drawDrinkWater(cx: Float, cy: Float, r: Float) {
    val cup = Path().apply {
        moveTo(cx - r * 0.52f, cy - r * 0.52f)
        lineTo(cx + r * 0.52f, cy - r * 0.52f)
        lineTo(cx + r * 0.38f, cy + r * 0.68f)
        lineTo(cx - r * 0.38f, cy + r * 0.68f)
        close()
    }
    drawPath(cup, brush = softClay(PastelBlue, cx, cy, r))
    drawRoundRect(SkyBlueAccent, Offset(cx - r * 0.40f, cy - r * 0.12f), Size(r * 0.80f, r * 0.68f), CornerRadius(r * 0.12f, r * 0.12f))
    drawLine(PeachCoralAccent, Offset(cx + r * 0.14f, cy + r * 0.10f), Offset(cx + r * 0.46f, cy - r * 0.82f), r * 0.10f, StrokeCap.Round)
}

private fun DrawScope.drawGoSchool(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(RoseBerryAccent, cx, cy + r * 0.08f, r), Offset(cx - r * 0.62f, cy - r * 0.42f), Size(r * 1.24f, r * 1.12f), CornerRadius(r * 0.34f, r * 0.34f))
    drawRoundRect(HoneyGold, Offset(cx - r * 0.44f, cy + r * 0.08f), Size(r * 0.88f, r * 0.44f), CornerRadius(r * 0.18f, r * 0.18f))
    drawArc(IllustrationInk, 180f, 180f, false, Offset(cx - r * 0.26f, cy - r * 0.72f), Size(r * 0.52f, r * 0.42f), style = Stroke(width = r * 0.10f, cap = StrokeCap.Round))
}

private fun DrawScope.drawPlayToys(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(SkyBlueAccent, cx - r * 0.3f, cy + r * 0.2f, r), Offset(cx - r * 0.76f, cy + r * 0.02f), Size(r * 0.68f, r * 0.68f), CornerRadius(r * 0.16f, r * 0.16f))
    drawRoundRect(softClay(MintAccent, cx + r * 0.3f, cy + r * 0.2f, r), Offset(cx + r * 0.08f, cy + r * 0.02f), Size(r * 0.68f, r * 0.68f), CornerRadius(r * 0.16f, r * 0.16f))
    drawRoundRect(softClay(HoneyGold, cx, cy - r * 0.36f, r), Offset(cx - r * 0.34f, cy - r * 0.68f), Size(r * 0.68f, r * 0.68f), CornerRadius(r * 0.16f, r * 0.16f))
}

private fun DrawScope.drawSleepMoonBed(cx: Float, cy: Float, r: Float) {
    drawCircle(softClay(SoftYellow, cx, cy, r), r * 0.68f, Offset(cx - r * 0.08f, cy))
    drawCircle(LavenderPastel, r * 0.54f, Offset(cx + r * 0.24f, cy - r * 0.12f))
    drawCircle(HoneyGold, r * 0.12f, Offset(cx + r * 0.48f, cy - r * 0.42f))
    drawCircle(HoneyGold, r * 0.09f, Offset(cx + r * 0.68f, cy - r * 0.10f))
}

private fun DrawScope.drawHeartHands(cx: Float, cy: Float, r: Float, main: Color, accent: Color) {
    drawKindHeart(cx, cy, r * 0.78f, main)
    drawCircle(accent, r * 0.20f, Offset(cx - r * 0.55f, cy + r * 0.42f))
    drawCircle(accent, r * 0.20f, Offset(cx + r * 0.55f, cy + r * 0.42f))
}

private fun DrawScope.drawThankYouFlower(cx: Float, cy: Float, r: Float) {
    val cols = listOf(RoseBerryAccent, HoneyGold, MintAccent, SkyBlueAccent, LavenderAccent, PeachCoralAccent)
    for (i in 0 until 6) {
        val a = i * PI / 3.0
        val px = cx + cos(a).toFloat() * r * 0.46f
        val py = cy + sin(a).toFloat() * r * 0.46f
        drawCircle(softClay(cols[i], px, py, r * 0.4f), r * 0.30f, Offset(px, py))
    }
    drawCircle(SoftYellow, r * 0.34f, Offset(cx, cy))
    drawFriendlyEyesAndSmile(cx, cy, r * 0.12f, r * 0.045f)
}

private fun DrawScope.drawShareToys(cx: Float, cy: Float, r: Float) {
    drawCircle(softClay(RoseBerryAccent, cx - r * 0.38f, cy, r * 0.6f), r * 0.42f, Offset(cx - r * 0.38f, cy))
    drawCircle(softClay(SkyBlueAccent, cx + r * 0.38f, cy, r * 0.6f), r * 0.42f, Offset(cx + r * 0.38f, cy))
    drawKindHeart(cx, cy - r * 0.54f, r * 0.30f, HoneyGold)
}

private fun DrawScope.drawOrganizeBasket(cx: Float, cy: Float, r: Float) {
    drawCircle(HoneyGold, r * 0.26f, Offset(cx - r * 0.24f, cy - r * 0.26f))
    drawRoundRect(SkyBlueAccent, Offset(cx + r * 0.04f, cy - r * 0.50f), Size(r * 0.42f, r * 0.42f), CornerRadius(r * 0.1f, r * 0.1f))
    drawRoundRect(softClay(PeachCoralAccent, cx, cy + r * 0.26f, r), Offset(cx - r * 0.72f, cy - r * 0.04f), Size(r * 1.44f, r * 0.68f), CornerRadius(r * 0.20f, r * 0.20f))
}

private fun DrawScope.drawCoverMouthCare(cx: Float, cy: Float, r: Float) {
    val skin = Color(0xFFF6C6A5)
    drawCircle(softClay(skin, cx, cy - r * 0.2f, r * 0.6f), r * 0.44f, Offset(cx, cy - r * 0.2f))
    drawFriendlyEyesAndSmile(cx, cy - r * 0.22f, r * 0.15f, r * 0.05f)
    drawRoundRect(softClay(MintAccent, cx, cy + r * 0.36f, r), Offset(cx - r * 0.68f, cy + r * 0.06f), Size(r * 1.36f, r * 0.46f), CornerRadius(r * 0.22f, r * 0.22f))
}

private fun DrawScope.drawRespectHands(cx: Float, cy: Float, r: Float) {
    drawOval(softClay(Color(0xFFF6C6A5), cx - r * 0.18f, cy, r), Offset(cx - r * 0.34f, cy - r * 0.52f), Size(r * 0.34f, r * 1.06f))
    drawOval(softClay(Color(0xFFEBB691), cx + r * 0.18f, cy, r), Offset(cx, cy - r * 0.52f), Size(r * 0.34f, r * 1.06f))
    drawKindHeart(cx, cy - r * 0.68f, r * 0.24f, RoseBerryAccent)
}

private fun DrawScope.drawKindHeart(cx: Float, cy: Float, r: Float, color: Color = RoseBerryAccent) {
    val path = Path().apply {
        moveTo(cx, cy + r * 0.72f)
        cubicTo(cx - r * 1.05f, cy + r * 0.05f, cx - r * 0.68f, cy - r * 0.78f, cx, cy - r * 0.26f)
        cubicTo(cx + r * 0.68f, cy - r * 0.78f, cx + r * 1.05f, cy + r * 0.05f, cx, cy + r * 0.72f)
        close()
    }
    drawPath(path, brush = softClay(color, cx, cy, r))
}

private fun DrawScope.drawHabitsHero(cx: Float, cy: Float, r: Float) {
    drawCircle(softClay(SoftYellow, cx, cy, r), r * 0.74f, Offset(cx, cy))
    drawKindHeart(cx, cy, r * 0.54f, MintAccent)
}

private fun DrawScope.drawEmotionFace(cx: Float, cy: Float, r: Float, faceColor: Color, emotion: String) {
    drawCircle(softClay(faceColor, cx, cy, r), r * 0.84f, Offset(cx, cy))
    drawCircle(Color.White.copy(alpha = 0.28f), r * 0.20f, Offset(cx - r * 0.34f, cy - r * 0.36f))
    val eyeY = cy - r * 0.12f
    val eyeSpread = r * 0.28f
    val eyeR = r * 0.085f

    when (emotion) {
        "happy" -> {
            drawFriendlyEyesAndSmile(cx, eyeY, eyeSpread, eyeR)
        }
        "sad" -> {
            drawCircle(IllustrationInk, eyeR, Offset(cx - eyeSpread, eyeY))
            drawCircle(IllustrationInk, eyeR, Offset(cx + eyeSpread, eyeY))
            drawCircle(SkyBlueAccent, r * 0.075f, Offset(cx - eyeSpread - r * 0.08f, eyeY + r * 0.22f))
            val frown = Path().apply {
                moveTo(cx - r * 0.22f, cy + r * 0.36f)
                quadraticTo(cx, cy + r * 0.16f, cx + r * 0.22f, cy + r * 0.36f)
            }
            drawPath(frown, IllustrationInk, style = Stroke(width = r * 0.07f, cap = StrokeCap.Round))
        }
        "angry" -> {
            // Soft non-scary eyebrows + puffed cheeks
            drawLine(IllustrationInk, Offset(cx - eyeSpread - r * 0.1f, eyeY - r * 0.18f), Offset(cx - eyeSpread + r * 0.12f, eyeY - r * 0.10f), r * 0.06f, StrokeCap.Round)
            drawLine(IllustrationInk, Offset(cx + eyeSpread + r * 0.1f, eyeY - r * 0.18f), Offset(cx + eyeSpread - r * 0.12f, eyeY - r * 0.10f), r * 0.06f, StrokeCap.Round)
            drawCircle(IllustrationInk, eyeR, Offset(cx - eyeSpread, eyeY))
            drawCircle(IllustrationInk, eyeR, Offset(cx + eyeSpread, eyeY))
            drawCircle(RoseBerryAccent.copy(alpha = 0.4f), r * 0.12f, Offset(cx - eyeSpread * 1.4f, cy + r * 0.12f))
            drawCircle(RoseBerryAccent.copy(alpha = 0.4f), r * 0.12f, Offset(cx + eyeSpread * 1.4f, cy + r * 0.12f))
            drawLine(IllustrationInk, Offset(cx - r * 0.18f, cy + r * 0.28f), Offset(cx + r * 0.18f, cy + r * 0.28f), r * 0.07f, StrokeCap.Round)
        }
        "excited" -> {
            drawCircle(HoneyGold, r * 0.14f, Offset(cx - eyeSpread, eyeY))
            drawCircle(HoneyGold, r * 0.14f, Offset(cx + eyeSpread, eyeY))
            drawCircle(IllustrationInk, r * 0.065f, Offset(cx - eyeSpread, eyeY))
            drawCircle(IllustrationInk, r * 0.065f, Offset(cx + eyeSpread, eyeY))
            drawArc(RoseBerryAccent, 0f, 180f, true, Offset(cx - r * 0.28f, cy + r * 0.08f), Size(r * 0.56f, r * 0.44f))
        }
        "surprised" -> {
            drawCircle(Color.White, r * 0.14f, Offset(cx - eyeSpread, eyeY))
            drawCircle(Color.White, r * 0.14f, Offset(cx + eyeSpread, eyeY))
            drawCircle(IllustrationInk, r * 0.08f, Offset(cx - eyeSpread, eyeY))
            drawCircle(IllustrationInk, r * 0.08f, Offset(cx + eyeSpread, eyeY))
            drawCircle(PeachCoralAccent, r * 0.14f, Offset(cx, cy + r * 0.26f))
        }
        "scared" -> {
            // Gentle worried expression, never frightening
            drawArc(IllustrationInk, 190f, 140f, false, Offset(cx - eyeSpread - r * 0.12f, eyeY - r * 0.24f), Size(r * 0.24f, r * 0.12f), style = Stroke(width = r * 0.05f, cap = StrokeCap.Round))
            drawArc(IllustrationInk, 210f, 140f, false, Offset(cx + eyeSpread - r * 0.12f, eyeY - r * 0.24f), Size(r * 0.24f, r * 0.12f), style = Stroke(width = r * 0.05f, cap = StrokeCap.Round))
            drawCircle(IllustrationInk, eyeR, Offset(cx - eyeSpread, eyeY))
            drawCircle(IllustrationInk, eyeR, Offset(cx + eyeSpread, eyeY))
            drawOval(PeachCoralAccent.copy(alpha = 0.85f), Offset(cx - r * 0.13f, cy + r * 0.18f), Size(r * 0.26f, r * 0.18f))
        }
        "sleepy" -> {
            drawArc(IllustrationInk, 0f, 180f, false, Offset(cx - eyeSpread - r * 0.13f, eyeY - r * 0.04f), Size(r * 0.26f, r * 0.14f), style = Stroke(width = r * 0.06f, cap = StrokeCap.Round))
            drawArc(IllustrationInk, 0f, 180f, false, Offset(cx + eyeSpread - r * 0.13f, eyeY - r * 0.04f), Size(r * 0.26f, r * 0.14f), style = Stroke(width = r * 0.06f, cap = StrokeCap.Round))
            drawCircle(PeachCoralAccent, r * 0.09f, Offset(cx, cy + r * 0.24f))
            drawCircle(LavenderAccent, r * 0.09f, Offset(cx + r * 0.56f, cy - r * 0.56f))
        }
        "confused" -> {
            drawCircle(IllustrationInk, eyeR, Offset(cx - eyeSpread, eyeY))
            drawCircle(IllustrationInk, eyeR * 1.15f, Offset(cx + eyeSpread, eyeY - r * 0.04f))
            val waveMouth = Path().apply {
                moveTo(cx - r * 0.20f, cy + r * 0.24f)
                quadraticTo(cx - r * 0.06f, cy + r * 0.14f, cx, cy + r * 0.24f)
                quadraticTo(cx + r * 0.08f, cy + r * 0.34f, cx + r * 0.20f, cy + r * 0.22f)
            }
            drawPath(waveMouth, IllustrationInk, style = Stroke(width = r * 0.065f, cap = StrokeCap.Round))
        }
        "calm" -> {
            drawArc(IllustrationInk, 190f, 160f, false, Offset(cx - eyeSpread - r * 0.12f, eyeY - r * 0.02f), Size(r * 0.24f, r * 0.12f), style = Stroke(width = r * 0.055f, cap = StrokeCap.Round))
            drawArc(IllustrationInk, 190f, 160f, false, Offset(cx + eyeSpread - r * 0.12f, eyeY - r * 0.02f), Size(r * 0.24f, r * 0.12f), style = Stroke(width = r * 0.055f, cap = StrokeCap.Round))
            drawCircle(RoseBerryAccent.copy(alpha = 0.4f), r * 0.11f, Offset(cx - eyeSpread * 1.35f, cy + r * 0.12f))
            drawCircle(RoseBerryAccent.copy(alpha = 0.4f), r * 0.11f, Offset(cx + eyeSpread * 1.35f, cy + r * 0.12f))
            val softSmile = Path().apply {
                moveTo(cx - r * 0.18f, cy + r * 0.18f)
                quadraticTo(cx, cy + r * 0.30f, cx + r * 0.18f, cy + r * 0.18f)
            }
            drawPath(softSmile, IllustrationInk, style = Stroke(width = r * 0.06f, cap = StrokeCap.Round))
        }
        "proud" -> {
            drawFriendlyEyesAndSmile(cx, eyeY, eyeSpread, eyeR)
            drawCircle(HoneyGold, r * 0.13f, Offset(cx + r * 0.56f, cy - r * 0.54f))
        }
    }
}

private fun DrawScope.drawHat(cx: Float, cy: Float, r: Float) {
    drawOval(softClay(SkyBlueAccent, cx, cy + r * 0.34f, r), Offset(cx - r * 0.92f, cy + r * 0.14f), Size(r * 1.84f, r * 0.42f))
    drawRoundRect(softClay(SkyBlueAccent, cx, cy - r * 0.14f, r * 0.8f), Offset(cx - r * 0.48f, cy - r * 0.52f), Size(r * 0.96f, r * 0.74f), CornerRadius(r * 0.28f, r * 0.28f))
    drawRoundRect(HoneyGold, Offset(cx - r * 0.48f, cy + r * 0.04f), Size(r * 0.96f, r * 0.14f), CornerRadius(r * 0.04f, r * 0.04f))
}

private fun DrawScope.drawPhonicsHero(cx: Float, cy: Float, r: Float, accent: Color) {
    drawRoundRect(softClay(accent, cx, cy, r), Offset(cx - r * 0.66f, cy - r * 0.56f), Size(r * 1.32f, r * 1.12f), CornerRadius(r * 0.26f, r * 0.26f))
    // Musical note & sound waves
    drawCircle(Color.White, r * 0.16f, Offset(cx - r * 0.18f, cy + r * 0.18f))
    drawLine(Color.White, Offset(cx - r * 0.05f, cy + r * 0.18f), Offset(cx - r * 0.05f, cy - r * 0.28f), r * 0.09f, StrokeCap.Round)
    drawLine(Color.White, Offset(cx - r * 0.05f, cy - r * 0.28f), Offset(cx + r * 0.28f, cy - r * 0.16f), r * 0.09f, StrokeCap.Round)
    drawArc(SoftYellow, -40f, 80f, false, Offset(cx + r * 0.08f, cy - r * 0.28f), Size(r * 0.44f, r * 0.64f), style = Stroke(width = r * 0.08f, cap = StrokeCap.Round))
}

private fun DrawScope.drawCrowAndPot(cx: Float, cy: Float, r: Float) {
    // Clay pot
    drawOval(softClay(PeachCoralAccent, cx + r * 0.14f, cy + r * 0.34f, r * 0.65f), Offset(cx - r * 0.28f, cy + r * 0.02f), Size(r * 0.86f, r * 0.72f))
    drawRoundRect(softClay(PeachCoralAccent, cx + r * 0.14f, cy, r * 0.4f), Offset(cx - r * 0.08f, cy - r * 0.12f), Size(r * 0.46f, r * 0.22f), CornerRadius(r * 0.08f, r * 0.08f))
    drawOval(SkyBlueAccent, Offset(cx - r * 0.02f, cy - r * 0.10f), Size(r * 0.34f, r * 0.10f))
    // Friendly crow perched on left
    drawCircle(softClay(Color(0xFF455166), cx - r * 0.38f, cy - r * 0.22f, r * 0.4f), r * 0.26f, Offset(cx - r * 0.36f, cy - r * 0.18f))
    drawCircle(Color(0xFF455166), r * 0.17f, Offset(cx - r * 0.24f, cy - r * 0.42f))
    drawCircle(Color.White, r * 0.055f, Offset(cx - r * 0.20f, cy - r * 0.44f))
    drawCircle(IllustrationInk, r * 0.03f, Offset(cx - r * 0.19f, cy - r * 0.44f))
    val beak = Path().apply {
        moveTo(cx - r * 0.10f, cy - r * 0.44f)
        lineTo(cx + r * 0.06f, cy - r * 0.38f)
        lineTo(cx - r * 0.10f, cy - r * 0.33f)
        close()
    }
    drawPath(beak, HoneyGold)
}

private fun DrawScope.drawCuteMouse(cx: Float, cy: Float, r: Float) {
    val fur = Color(0xFFC9D2DF)
    drawCircle(softClay(fur, cx - r * 0.32f, cy - r * 0.34f, r * 0.3f), r * 0.22f, Offset(cx - r * 0.32f, cy - r * 0.34f))
    drawCircle(softClay(fur, cx + r * 0.32f, cy - r * 0.34f, r * 0.3f), r * 0.22f, Offset(cx + r * 0.32f, cy - r * 0.34f))
    drawCircle(Color(0xFFFFB7CB), r * 0.13f, Offset(cx - r * 0.32f, cy - r * 0.34f))
    drawCircle(Color(0xFFFFB7CB), r * 0.13f, Offset(cx + r * 0.32f, cy - r * 0.34f))
    drawOval(softClay(fur, cx, cy + r * 0.1f, r * 0.8f), Offset(cx - r * 0.48f, cy - r * 0.28f), Size(r * 0.96f, r * 0.82f))
    drawFriendlyEyesAndSmile(cx, cy - r * 0.02f, r * 0.16f, r * 0.055f)
    drawCircle(RoseBerryAccent, r * 0.08f, Offset(cx, cy + r * 0.14f))
}

private fun DrawScope.drawWoodcutterAxe(cx: Float, cy: Float, r: Float) {
    // Handle
    drawRoundRect(
        brush = softClay(Color(0xFFB87B49), cx, cy, r),
        topLeft = Offset(cx - r * 0.10f, cy - r * 0.62f),
        size = Size(r * 0.20f, r * 1.38f),
        cornerRadius = CornerRadius(r * 0.09f, r * 0.09f)
    )
    // Shiny rounded toy axe head
    drawRoundRect(
        brush = softClay(Color(0xFFD6E2EF), cx + r * 0.22f, cy - r * 0.38f, r * 0.6f),
        topLeft = Offset(cx - r * 0.12f, cy - r * 0.60f),
        size = Size(r * 0.64f, r * 0.42f),
        cornerRadius = CornerRadius(r * 0.14f, r * 0.14f)
    )
    drawCircle(HoneyGold, r * 0.11f, Offset(cx + r * 0.50f, cy - r * 0.66f))
}

private fun DrawScope.drawPuppyAndWater(cx: Float, cy: Float, r: Float) {
    // Gentle river wave at bottom
    drawRoundRect(
        color = SkyBlueAccent.copy(alpha = 0.72f),
        topLeft = Offset(cx - r * 0.84f, cy + r * 0.36f),
        size = Size(r * 1.68f, r * 0.34f),
        cornerRadius = CornerRadius(r * 0.17f, r * 0.17f)
    )
    val coat = Color(0xFFE7B67E)
    drawOval(softClay(coat, cx, cy, r * 0.65f), Offset(cx - r * 0.44f, cy - r * 0.56f), Size(r * 0.88f, r * 0.76f))
    drawOval(Color(0xFF9C6943), Offset(cx - r * 0.54f, cy - r * 0.44f), Size(r * 0.22f, r * 0.44f))
    drawOval(Color(0xFF9C6943), Offset(cx + r * 0.32f, cy - r * 0.44f), Size(r * 0.22f, r * 0.44f))
    drawFriendlyEyesAndSmile(cx, cy - r * 0.22f, r * 0.16f, r * 0.055f)
}

private fun DrawScope.drawBedtimeCloud(cx: Float, cy: Float, r: Float, phase: Float) {
    val bob = sin(phase * 2f * PI.toFloat()) * r * 0.05f
    drawCircle(HoneyGold, r * 0.26f, Offset(cx + r * 0.46f, cy - r * 0.42f))
    drawCircle(Color.White, r * 0.34f, Offset(cx - r * 0.30f, cy + bob))
    drawCircle(Color.White, r * 0.42f, Offset(cx, cy - r * 0.16f + bob))
    drawCircle(Color.White, r * 0.34f, Offset(cx + r * 0.30f, cy + bob))
    drawRoundRect(Color.White, Offset(cx - r * 0.60f, cy - r * 0.04f + bob), Size(r * 1.20f, r * 0.42f), CornerRadius(r * 0.22f, r * 0.22f))
    drawFriendlyEyesAndSmile(cx, cy + r * 0.04f + bob, r * 0.15f, r * 0.045f)
}

private fun DrawScope.drawChair(cx: Float, cy: Float, r: Float) {
    val wood = Color(0xFFE09F5A)
    drawRoundRect(softClay(wood, cx, cy, r), Offset(cx - r * 0.38f, cy - r * 0.64f), Size(r * 0.76f, r * 0.56f), CornerRadius(r * 0.14f, r * 0.14f))
    drawRoundRect(softClay(PeachCoralAccent, cx, cy + r * 0.08f, r), Offset(cx - r * 0.46f, cy - r * 0.08f), Size(r * 0.92f, r * 0.24f), CornerRadius(r * 0.10f, r * 0.10f))
    drawRoundRect(wood, Offset(cx - r * 0.36f, cy + r * 0.16f), Size(r * 0.14f, r * 0.54f), CornerRadius(r * 0.05f, r * 0.05f))
    drawRoundRect(wood, Offset(cx + r * 0.22f, cy + r * 0.16f), Size(r * 0.14f, r * 0.54f), CornerRadius(r * 0.05f, r * 0.05f))
}

private fun DrawScope.drawTable(cx: Float, cy: Float, r: Float) {
    val wood = Color(0xFFD68D4A)
    drawRoundRect(softClay(wood, cx, cy - r * 0.18f, r), Offset(cx - r * 0.78f, cy - r * 0.30f), Size(r * 1.56f, r * 0.26f), CornerRadius(r * 0.10f, r * 0.10f))
    drawRoundRect(wood, Offset(cx - r * 0.60f, cy - r * 0.04f), Size(r * 0.16f, r * 0.64f), CornerRadius(r * 0.05f, r * 0.05f))
    drawRoundRect(wood, Offset(cx + r * 0.44f, cy - r * 0.04f), Size(r * 0.16f, r * 0.64f), CornerRadius(r * 0.05f, r * 0.05f))
}

private fun DrawScope.drawPencil(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(HoneyGold, cx, cy, r), Offset(cx - r * 0.18f, cy - r * 0.46f), Size(r * 0.36f, r * 0.96f), CornerRadius(r * 0.08f, r * 0.08f))
    drawRoundRect(RoseBerryAccent, Offset(cx - r * 0.18f, cy - r * 0.66f), Size(r * 0.36f, r * 0.22f), CornerRadius(r * 0.10f, r * 0.10f))
    val tip = Path().apply {
        moveTo(cx - r * 0.18f, cy + r * 0.48f)
        lineTo(cx + r * 0.18f, cy + r * 0.48f)
        lineTo(cx, cy + r * 0.76f)
        close()
    }
    drawPath(tip, Color(0xFFF6D4B1))
    drawCircle(IllustrationInk, r * 0.055f, Offset(cx, cy + r * 0.72f))
}

private fun DrawScope.drawSchoolBag(cx: Float, cy: Float, r: Float) {
    drawArc(RoseBerryAccent, 180f, 180f, false, Offset(cx - r * 0.24f, cy - r * 0.76f), Size(r * 0.48f, r * 0.42f), style = Stroke(width = r * 0.12f, cap = StrokeCap.Round))
    drawRoundRect(softClay(CoralBerry, cx, cy, r), Offset(cx - r * 0.56f, cy - r * 0.52f), Size(r * 1.12f, r * 1.16f), CornerRadius(r * 0.28f, r * 0.28f))
    drawRoundRect(softClay(SoftYellow, cx, cy + r * 0.20f, r * 0.5f), Offset(cx - r * 0.36f, cy + r * 0.04f), Size(r * 0.72f, r * 0.44f), CornerRadius(r * 0.16f, r * 0.16f))
}

private fun DrawScope.drawCuteShirt(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(SkyBlueAccent, cx, cy, r), Offset(cx - r * 0.42f, cy - r * 0.56f), Size(r * 0.84f, r * 1.12f), CornerRadius(r * 0.16f, r * 0.16f))
    drawRoundRect(softClay(SkyBlueAccent, cx - r * 0.54f, cy - r * 0.36f, r * 0.4f), Offset(cx - r * 0.72f, cy - r * 0.54f), Size(r * 0.34f, r * 0.44f), CornerRadius(r * 0.12f, r * 0.12f))
    drawRoundRect(softClay(SkyBlueAccent, cx + r * 0.54f, cy - r * 0.36f, r * 0.4f), Offset(cx + r * 0.38f, cy - r * 0.54f), Size(r * 0.34f, r * 0.44f), CornerRadius(r * 0.12f, r * 0.12f))
    drawCircle(SoftYellow, r * 0.18f, Offset(cx, cy - r * 0.04f))
}

private fun DrawScope.drawShoes(cx: Float, cy: Float, r: Float) {
    // Pair of rounded cheerful sneakers
    drawRoundRect(softClay(CoralBerry, cx - r * 0.38f, cy + r * 0.08f, r * 0.5f), Offset(cx - r * 0.76f, cy - r * 0.24f), Size(r * 0.66f, r * 0.50f), CornerRadius(r * 0.20f, r * 0.20f))
    drawRoundRect(Color.White, Offset(cx - r * 0.76f, cy + r * 0.18f), Size(r * 0.66f, r * 0.14f), CornerRadius(r * 0.07f, r * 0.07f))
    drawRoundRect(softClay(SkyBlueAccent, cx + r * 0.38f, cy + r * 0.16f, r * 0.5f), Offset(cx + r * 0.08f, cy - r * 0.14f), Size(r * 0.66f, r * 0.50f), CornerRadius(r * 0.20f, r * 0.20f))
    drawRoundRect(Color.White, Offset(cx + r * 0.08f, cy + r * 0.28f), Size(r * 0.66f, r * 0.14f), CornerRadius(r * 0.07f, r * 0.07f))
}

private fun DrawScope.drawSunnyPark(cx: Float, cy: Float, r: Float) {
    drawOval(LeafGreen, Offset(cx - r * 0.86f, cy + r * 0.24f), Size(r * 1.72f, r * 0.52f))
    drawRoundRect(Color(0xFFA66B43), Offset(cx - r * 0.46f, cy - r * 0.06f), Size(r * 0.18f, r * 0.54f), CornerRadius(r * 0.06f, r * 0.06f))
    drawCircle(softClay(MintMeadow, cx - r * 0.37f, cy - r * 0.28f, r * 0.5f), r * 0.36f, Offset(cx - r * 0.37f, cy - r * 0.28f))
    drawCircle(HoneyGold, r * 0.22f, Offset(cx + r * 0.44f, cy - r * 0.46f))
}

private fun DrawScope.drawActionSticker(cx: Float, cy: Float, r: Float, color: Color, kind: String) {
    drawCircle(softClay(color, cx, cy, r), r * 0.80f, Offset(cx, cy))
    // Cute active buddy figure inside
    val headOffsetY = if (kind == "jump") -r * 0.34f else -r * 0.24f
    drawCircle(Color.White, r * 0.20f, Offset(cx, cy + headOffsetY))
    val armAngle = when (kind) {
        "dance" -> -r * 0.24f
        "jump" -> -r * 0.32f
        "run" -> -r * 0.06f
        else -> r * 0.08f
    }
    drawLine(Color.White, Offset(cx, cy + headOffsetY + r * 0.22f), Offset(cx, cy + r * 0.24f), r * 0.12f, StrokeCap.Round)
    drawLine(Color.White, Offset(cx - r * 0.32f, cy + armAngle), Offset(cx + r * 0.32f, cy - armAngle * 0.4f), r * 0.10f, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, cy + r * 0.24f), Offset(cx - r * 0.22f, cy + r * 0.52f), r * 0.10f, StrokeCap.Round)
    drawLine(Color.White, Offset(cx, cy + r * 0.24f), Offset(cx + r * 0.24f, cy + r * 0.50f), r * 0.10f, StrokeCap.Round)
}

private fun DrawScope.drawPaintPalette(cx: Float, cy: Float, r: Float) {
    drawOval(softClay(Color(0xFFFFE4BE), cx, cy, r), Offset(cx - r * 0.82f, cy - r * 0.64f), Size(r * 1.64f, r * 1.28f))
    drawCircle(CoralBerry, r * 0.16f, Offset(cx - r * 0.36f, cy - r * 0.24f))
    drawCircle(SunnyGold, r * 0.16f, Offset(cx + r * 0.04f, cy - r * 0.34f))
    drawCircle(SkyBlue, r * 0.16f, Offset(cx + r * 0.42f, cy - r * 0.14f))
    drawCircle(LeafGreen, r * 0.16f, Offset(cx + r * 0.34f, cy + r * 0.26f))
    drawCircle(IllustrationInk.copy(alpha = 0.22f), r * 0.12f, Offset(cx - r * 0.36f, cy + r * 0.24f))
}

private fun DrawScope.drawOpenStoryBook(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(PeriwinklePrimary, cx, cy + r * 0.08f, r), Offset(cx - r * 0.82f, cy - r * 0.52f), Size(r * 1.64f, r * 1.08f), CornerRadius(r * 0.18f, r * 0.18f))
    drawRoundRect(Color.White, Offset(cx - r * 0.72f, cy - r * 0.44f), Size(r * 0.68f, r * 0.90f), CornerRadius(r * 0.10f, r * 0.10f))
    drawRoundRect(Color(0xFFFFFBF2), Offset(cx + r * 0.04f, cy - r * 0.44f), Size(r * 0.68f, r * 0.90f), CornerRadius(r * 0.10f, r * 0.10f))
    drawCircle(HoneyGold, r * 0.16f, Offset(cx - r * 0.38f, cy - r * 0.10f))
    drawLine(PeriwinklePrimary.copy(alpha = 0.45f), Offset(cx + r * 0.16f, cy - r * 0.18f), Offset(cx + r * 0.58f, cy - r * 0.18f), r * 0.07f, StrokeCap.Round)
    drawLine(PeriwinklePrimary.copy(alpha = 0.45f), Offset(cx + r * 0.16f, cy + r * 0.06f), Offset(cx + r * 0.52f, cy + r * 0.06f), r * 0.07f, StrokeCap.Round)
}

private fun DrawScope.drawFriendlyMic(cx: Float, cy: Float, r: Float, accent: Color) {
    drawRoundRect(softClay(accent, cx, cy - r * 0.16f, r * 0.8f), Offset(cx - r * 0.30f, cy - r * 0.68f), Size(r * 0.60f, r * 0.88f), CornerRadius(r * 0.30f, r * 0.30f))
    drawArc(IllustrationInk, 10f, 160f, false, Offset(cx - r * 0.44f, cy - r * 0.24f), Size(r * 0.88f, r * 0.64f), style = Stroke(width = r * 0.09f, cap = StrokeCap.Round))
    drawLine(IllustrationInk, Offset(cx, cy + r * 0.40f), Offset(cx, cy + r * 0.70f), r * 0.10f, StrokeCap.Round)
    drawLine(IllustrationInk, Offset(cx - r * 0.28f, cy + r * 0.70f), Offset(cx + r * 0.28f, cy + r * 0.70f), r * 0.10f, StrokeCap.Round)
}

private fun DrawScope.drawJourneyMap(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(MintContainer, cx, cy, r), Offset(cx - r * 0.78f, cy - r * 0.62f), Size(r * 1.56f, r * 1.24f), CornerRadius(r * 0.22f, r * 0.22f))
    val path = Path().apply {
        moveTo(cx - r * 0.46f, cy + r * 0.32f)
        cubicTo(cx - r * 0.20f, cy - r * 0.38f, cx + r * 0.18f, cy + r * 0.36f, cx + r * 0.46f, cy - r * 0.28f)
    }
    drawPath(path, SunnyGold, style = Stroke(width = r * 0.12f, cap = StrokeCap.Round))
    drawCircle(CoralBerry, r * 0.14f, Offset(cx - r * 0.46f, cy + r * 0.32f))
    drawCircle(LeafGreen, r * 0.16f, Offset(cx + r * 0.46f, cy - r * 0.28f))
}

private fun DrawScope.drawMathsAbacus(cx: Float, cy: Float, r: Float) {
    drawRoundRect(softClay(Color(0xFFD68D4A), cx, cy, r), Offset(cx - r * 0.76f, cy - r * 0.64f), Size(r * 1.52f, r * 1.28f), CornerRadius(r * 0.18f, r * 0.18f), style = Stroke(width = r * 0.14f))
    drawLine(IllustrationInk, Offset(cx - r * 0.68f, cy - r * 0.24f), Offset(cx + r * 0.68f, cy - r * 0.24f), r * 0.06f)
    drawLine(IllustrationInk, Offset(cx - r * 0.68f, cy + r * 0.24f), Offset(cx + r * 0.68f, cy + r * 0.24f), r * 0.06f)
    drawCircle(CoralBerry, r * 0.15f, Offset(cx - r * 0.36f, cy - r * 0.24f))
    drawCircle(SunnyGold, r * 0.15f, Offset(cx, cy - r * 0.24f))
    drawCircle(SkyBlue, r * 0.15f, Offset(cx - r * 0.24f, cy + r * 0.24f))
    drawCircle(LeafGreen, r * 0.15f, Offset(cx + r * 0.28f, cy + r * 0.24f))
}

private fun DrawScope.drawSunflower(cx: Float, cy: Float, r: Float) {
    drawLine(LeafGreen, Offset(cx, cy + r * 0.14f), Offset(cx, cy + r * 0.80f), r * 0.12f, StrokeCap.Round)
    for (i in 0 until 8) {
        val a = i * (PI / 4.0)
        drawCircle(SunnyGold, r * 0.20f, Offset(cx + cos(a).toFloat() * r * 0.38f, cy - r * 0.14f + sin(a).toFloat() * r * 0.38f))
    }
    drawCircle(softClay(Color(0xFF8C5A3C), cx, cy - r * 0.14f, r * 0.4f), r * 0.26f, Offset(cx, cy - r * 0.14f))
}

private fun DrawScope.drawGardenTree(cx: Float, cy: Float, r: Float) {
    drawRoundRect(Color(0xFFA66B43), Offset(cx - r * 0.14f, cy + r * 0.12f), Size(r * 0.28f, r * 0.66f), CornerRadius(r * 0.08f, r * 0.08f))
    drawCircle(softClay(LeafGreen, cx, cy - r * 0.22f, r), r * 0.56f, Offset(cx, cy - r * 0.22f))
    drawCircle(CoralBerry, r * 0.11f, Offset(cx - r * 0.22f, cy - r * 0.28f))
    drawCircle(SunnyGold, r * 0.11f, Offset(cx + r * 0.22f, cy - r * 0.18f))
}

private fun DrawScope.drawGardenRainbow(cx: Float, cy: Float, r: Float) {
    val bands = listOf(CoralBerry to r * 0.78f, HoneyGold to r * 0.62f, MintMeadow to r * 0.46f, SkyBlue to r * 0.30f)
    bands.forEach { (col, rad) ->
        drawArc(col, 180f, 180f, false, Offset(cx - rad, cy + r * 0.28f - rad), Size(rad * 2f, rad * 2f), style = Stroke(width = r * 0.13f, cap = StrokeCap.Round))
    }
    drawCircle(Color.White, r * 0.20f, Offset(cx - r * 0.66f, cy + r * 0.28f))
    drawCircle(Color.White, r * 0.20f, Offset(cx + r * 0.66f, cy + r * 0.28f))
}
