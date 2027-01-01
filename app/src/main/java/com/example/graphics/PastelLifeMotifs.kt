package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * 42 additional concrete, unmistakable, layered pastel vector illustrations
 * covering clinical actions, emotions, human logic, everyday objects, and academic concepts.
 * Brings VanilVazhe's offline vector library to 88 crisp bespoke scenes!
 */
internal object PastelLifeMotifs {

    fun draw(canvas: AndroidCanvas, motif: String, accent: Int): Boolean {
        val stroke = strokePaint(PastelPalette.Cocoa, 2.15f)
        val thin = strokePaint(PastelPalette.CocoaSoft, 1.35f)
        return when (motif) {
            // Body, Clinical & Health
            "bandage" -> { drawBandage(canvas, stroke); true }
            "thermometer" -> { drawThermometer(canvas, stroke, thin); true }
            "wheelchair" -> { drawWheelchair(canvas, stroke); true }
            "scalpel" -> { drawScalpel(canvas, stroke); true }
            "hospital" -> { drawHospital(canvas, stroke, thin); true }
            "ambulance" -> { drawAmbulance(canvas, stroke); true }
            "droplet_blood" -> { drawBloodDrop(canvas, stroke); true }
            "x_ray" -> { drawXRay(canvas, stroke); true }
            "baby" -> { drawBaby(canvas, stroke); true }
            "recovery" -> { drawRecovery(canvas, stroke); true }
            // Emotions & Mind
            "smile" -> { drawSmile(canvas, stroke); true }
            "sad" -> { drawSad(canvas, stroke); true }
            "angry" -> { drawAngry(canvas, stroke); true }
            "anxious" -> { drawAnxious(canvas, stroke); true }
            "confused" -> { drawConfused(canvas, stroke); true }
            "handshake" -> { drawHandshake(canvas, stroke); true }
            "thumbs_up" -> { drawThumbsUp(canvas, stroke); true }
            "thumbs_down" -> { drawThumbsDown(canvas, stroke); true }
            "broken_heart" -> { drawBrokenHeart(canvas, stroke); true }
            // Actions, Logic & States
            "rocket" -> { drawRocket(canvas, stroke); true }
            "scissors" -> { drawScissors(canvas, stroke); true }
            "trash" -> { drawTrash(canvas, stroke, thin); true }
            "recycle" -> { drawRecycle(canvas, stroke); true }
            "magnifier" -> { drawMagnifier(canvas, stroke); true }
            "scale_ruler" -> { drawRuler(canvas, stroke, thin); true }
            "speedometer" -> { drawSpeedometer(canvas, stroke); true }
            "construction" -> { drawConstruction(canvas, stroke); true }
            "stack_coins" -> { drawStackCoins(canvas, stroke); true }
            "split" -> { drawSplit(canvas, stroke); true }
            "merge" -> { drawMerge(canvas, stroke); true }
            "stop_sign" -> { drawStopSign(canvas, stroke); true }
            "skull" -> { drawSkull(canvas, stroke); true }
            "sprout_bloom" -> { drawSproutBloom(canvas, stroke); true }
            // Everyday World & Academic
            "school" -> { drawSchool(canvas, stroke, thin); true }
            "megaphone" -> { drawMegaphone(canvas, stroke); true }
            "envelope" -> { drawEnvelope(canvas, stroke); true }
            "trophy" -> { drawTrophy(canvas, stroke); true }
            "umbrella" -> { drawUmbrella(canvas, stroke); true }
            "bridge" -> { drawBridge(canvas, stroke); true }
            "gear" -> { drawGear(canvas, stroke, accent); true }
            "flag" -> { drawFlag(canvas, stroke); true }
            "home" -> { drawHome(canvas, stroke); true }
            else -> false
        }
    }

    private fun drawBandage(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        for (ang in listOf(-40f, 40f)) {
            c.save()
            c.rotate(ang, 50f, 50f)
            c.drawRoundRect(RectF(20f, 38f, 80f, 62f), 11f, 11f, fillPaint(PastelPalette.HoneySoft))
            c.drawRoundRect(RectF(20f, 38f, 80f, 62f), 11f, 11f, stroke)
            c.drawRoundRect(RectF(39f, 40f, 61f, 60f), 4f, 4f, fillPaint(PastelPalette.Cream))
            for (px in listOf(28f, 33f, 67f, 72f)) {
                c.drawCircle(px, 46f, 1.5f, fillPaint(PastelPalette.HoneyDeep))
                c.drawCircle(px, 54f, 1.5f, fillPaint(PastelPalette.HoneyDeep))
            }
            c.restore()
        }
        c.drawRoundRect(RectF(39f, 39f, 61f, 61f), 5f, 5f, fillPaint(PastelPalette.RoseSoft))
        c.drawRoundRect(RectF(39f, 39f, 61f, 61f), 5f, 5f, stroke)
        // Small pastel cross
        c.drawLine(50f, 44f, 50f, 56f, strokePaint(PastelPalette.RoseDeep, 3.2f))
        c.drawLine(44f, 50f, 56f, 50f, strokePaint(PastelPalette.RoseDeep, 3.2f))
    }

    private fun drawThermometer(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 83f, rx = 14f)
        val tube = RectF(42f, 16f, 58f, 64f)
        c.drawRoundRect(tube, 8f, 8f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(tube, 8f, 8f, stroke)
        c.drawCircle(50f, 69f, 13f, radialFillPaint(46f, 65f, 15f, PastelPalette.RoseSoft, PastelPalette.Rose))
        c.drawCircle(50f, 69f, 13f, stroke)
        // Mercury column
        c.drawRoundRect(RectF(47f, 29f, 53f, 69f), 3f, 3f, fillPaint(PastelPalette.Rose))
        c.drawCircle(50f, 69f, 6.5f, fillPaint(PastelPalette.RoseDeep))
        for (ty in listOf(26f, 34f, 42f, 50f)) {
            c.drawLine(61f, ty, 67f, ty, thin)
        }
        c.drawCircle(46f, 65f, 2.3f, fillPaint(PastelPalette.Porcelain))
    }

    private fun drawWheelchair(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 83f, rx = 24f)
        c.drawCircle(44f, 25f, 6.5f, fillPaint(PastelPalette.Cream))
        c.drawCircle(44f, 25f, 6.5f, stroke)
        // Backrest + seat + leg frame
        val frame = AndroidPath().apply {
            moveTo(42f, 34f); lineTo(42f, 54f); lineTo(62f, 54f); lineTo(71f, 70f)
        }
        c.drawPath(frame, strokePaint(PastelPalette.SkyDeep, 4.4f))
        c.drawPath(frame, strokePaint(PastelPalette.Cocoa, 1.4f))
        // Big rear wheel
        c.drawCircle(42f, 64f, 17f, fillPaint(PastelPalette.SkySoft))
        c.drawCircle(42f, 64f, 17f, strokePaint(PastelPalette.Cocoa, 3.0f))
        c.drawCircle(42f, 64f, 10f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(42f, 64f, 3.5f, fillPaint(PastelPalette.SkyDeep))
        // Small front wheel
        c.drawCircle(72f, 75f, 6.5f, fillPaint(PastelPalette.HoneySoft))
        c.drawCircle(72f, 75f, 6.5f, stroke)
    }

    private fun drawScalpel(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 22f)
        c.save()
        c.rotate(-42f, 50f, 50f)
        // Handle
        c.drawRoundRect(RectF(18f, 44f, 58f, 56f), 5f, 5f, fillPaint(PastelPalette.SkySoft))
        c.drawRoundRect(RectF(18f, 44f, 58f, 56f), 5f, 5f, stroke)
        for (gx in listOf(28f, 34f, 40f, 46f)) {
            c.drawLine(gx, 46f, gx, 54f, strokePaint(PastelPalette.SkyDeep, 1.3f))
        }
        // Gleaming blade
        val blade = AndroidPath().apply {
            moveTo(58f, 45f); lineTo(84f, 48f)
            cubicTo(78f, 57f, 66f, 59f, 58f, 55f); close()
        }
        c.drawPath(blade, radialFillPaint(70f, 49f, 16f, PastelPalette.Porcelain, PastelPalette.LavenderSoft))
        c.drawPath(blade, stroke)
        c.restore()
        c.drawSparkle(74f, 28f, 5.2f, PastelPalette.Honey)
    }

    private fun drawHospital(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 30f)
        // Side wings
        c.drawRoundRect(RectF(17f, 44f, 33f, 79f), 3f, 3f, fillPaint(PastelPalette.SkySoft))
        c.drawRoundRect(RectF(17f, 44f, 33f, 79f), 3f, 3f, stroke)
        c.drawRoundRect(RectF(67f, 44f, 83f, 79f), 3f, 3f, fillPaint(PastelPalette.SkySoft))
        c.drawRoundRect(RectF(67f, 44f, 83f, 79f), 3f, 3f, stroke)
        // Main center tower
        c.drawRoundRect(RectF(31f, 22f, 69f, 79f), 4f, 4f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(31f, 22f, 69f, 79f), 4f, 4f, stroke)
        // Red/rose medical cross badge
        c.drawCircle(50f, 36f, 9f, fillPaint(PastelPalette.RoseSoft))
        c.drawLine(50f, 30f, 50f, 42f, strokePaint(PastelPalette.RoseDeep, 3.6f))
        c.drawLine(44f, 36f, 56f, 36f, strokePaint(PastelPalette.RoseDeep, 3.6f))
        // Windows + arched door
        for (wx in listOf(38f, 54f)) {
            c.drawRoundRect(RectF(wx, 50f, wx + 8f, 57f), 2f, 2f, fillPaint(PastelPalette.SkySoft))
            c.drawRoundRect(RectF(wx, 50f, wx + 8f, 57f), 2f, 2f, thin)
        }
        c.drawRoundRect(RectF(44f, 64f, 56f, 79f), 4f, 4f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(44f, 64f, 56f, 79f), 4f, 4f, stroke)
    }

    private fun drawAmbulance(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 30f)
        // Flashing siren
        c.drawRoundRect(RectF(45f, 27f, 55f, 34f), 3f, 3f, fillPaint(PastelPalette.Rose))
        c.drawRoundRect(RectF(45f, 27f, 55f, 34f), 3f, 3f, stroke)
        c.drawSparkle(50f, 21f, 4.4f, PastelPalette.Honey)
        // Van body
        val body = AndroidPath().apply {
            moveTo(18f, 34f); lineTo(62f, 34f); lineTo(62f, 45f)
            lineTo(79f, 45f); lineTo(84f, 60f); lineTo(84f, 72f)
            lineTo(18f, 72f); close()
        }
        c.drawPath(body, fillPaint(PastelPalette.Porcelain))
        c.drawPath(body, stroke)
        // Cab window
        val win = AndroidPath().apply {
            moveTo(64f, 48f); lineTo(76f, 48f); lineTo(79f, 58f); lineTo(64f, 58f); close()
        }
        c.drawPath(win, fillPaint(PastelPalette.SkySoft))
        c.drawPath(win, stroke)
        // Side cross
        c.drawLine(39f, 43f, 39f, 61f, strokePaint(PastelPalette.RoseDeep, 4.4f))
        c.drawLine(30f, 52f, 48f, 52f, strokePaint(PastelPalette.RoseDeep, 4.4f))
        // Wheels
        for (wx in listOf(32f, 70f)) {
            c.drawCircle(wx, 73f, 8.5f, fillPaint(PastelPalette.Cocoa))
            c.drawCircle(wx, 73f, 4.0f, fillPaint(PastelPalette.Cream))
        }
    }

    private fun drawBloodDrop(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val drop = AndroidPath().apply {
            moveTo(50f, 18f)
            cubicTo(50f, 18f, 74f, 46f, 74f, 60f)
            cubicTo(74f, 73f, 63f, 80f, 50f, 80f)
            cubicTo(37f, 80f, 26f, 73f, 26f, 60f)
            cubicTo(26f, 46f, 50f, 18f, 50f, 18f); close()
        }
        c.drawPath(drop, radialFillPaint(42f, 46f, 34f, PastelPalette.RoseSoft, PastelPalette.RoseDeep))
        c.drawPath(drop, stroke)
        val shine = AndroidPath().apply {
            moveTo(37f, 54f); cubicTo(37f, 62f, 41f, 67f, 47f, 69f)
        }
        c.drawPath(shine, strokePaint(PastelPalette.Porcelain, 3.0f))
        // Plus cell emblem inside
        c.drawLine(56f, 52f, 56f, 62f, strokePaint(PastelPalette.Cream, 2.6f))
        c.drawLine(51f, 57f, 61f, 57f, strokePaint(PastelPalette.Cream, 2.6f))
    }

    private fun drawXRay(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 26f)
        c.drawRoundRect(RectF(21f, 20f, 79f, 78f), 7f, 7f, fillPaint(PastelPalette.LavenderDeep))
        c.drawRoundRect(RectF(21f, 20f, 79f, 78f), 7f, 7f, stroke)
        // Ribcage lines
        c.drawLine(50f, 29f, 50f, 69f, strokePaint(PastelPalette.Porcelain, 3.6f))
        for (ry in listOf(35f, 45f, 55f)) {
            c.drawArc(RectF(31f, ry - 4f, 69f, ry + 11f), 195f, 150f, false, strokePaint(PastelPalette.SkySoft, 3.2f))
        }
        c.drawCircle(50f, 66f, 4.5f, strokePaint(PastelPalette.Porcelain, 2.0f))
    }

    private fun drawBaby(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 82f, rx = 22f)
        // Cozy swaddle oval
        val swaddle = RectF(26f, 44f, 74f, 83f)
        c.drawOval(swaddle, radialFillPaint(42f, 54f, 28f, PastelPalette.Porcelain, PastelPalette.RoseSoft))
        c.drawOval(swaddle, stroke)
        // Baby round head
        c.drawCircle(50f, 38f, 18f, fillPaint(PastelPalette.Cream))
        c.drawCircle(50f, 38f, 18f, stroke)
        // Cute curl on forehead
        val curl = AndroidPath().apply {
            moveTo(50f, 20f); cubicTo(42f, 18f, 44f, 27f, 50f, 26f)
        }
        c.drawPath(curl, strokePaint(PastelPalette.HoneyDeep, 2.2f))
        // Peaceful sleeping smile + blush
        c.drawArc(RectF(39f, 35f, 46f, 41f), 200f, 140f, false, stroke)
        c.drawArc(RectF(54f, 35f, 61f, 41f), 200f, 140f, false, stroke)
        c.drawCircle(38f, 44f, 3.6f, fillPaint(PastelPalette.alpha(PastelPalette.Rose, 0.5f)))
        c.drawCircle(62f, 44f, 3.6f, fillPaint(PastelPalette.alpha(PastelPalette.Rose, 0.5f)))
        c.drawCircle(50f, 46f, 3.8f, fillPaint(PastelPalette.SkySoft))
        c.drawCircle(50f, 46f, 3.8f, stroke)
    }

    private fun drawRecovery(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        // Soft glowing sunrise arc
        c.drawArc(RectF(22f, 24f, 78f, 80f), 180f, 180f, true, fillPaint(PastelPalette.alpha(PastelPalette.HoneySoft, 0.7f)))
        // Heart held softly by sage leaves
        val h = AndroidPath().apply {
            moveTo(50f, 65f)
            cubicTo(30f, 51f, 30f, 32f, 42f, 32f)
            cubicTo(47f, 32f, 49f, 37f, 50f, 40f)
            cubicTo(51f, 37f, 53f, 32f, 58f, 32f)
            cubicTo(70f, 32f, 70f, 51f, 50f, 65f); close()
        }
        c.drawPath(h, radialFillPaint(44f, 42f, 24f, PastelPalette.RoseSoft, PastelPalette.Rose))
        c.drawPath(h, stroke)
        c.drawMiniLeaf(38f, 74f, -45f, 1.15f, PastelPalette.SageSoft, PastelPalette.SageDeep)
        c.drawMiniLeaf(62f, 74f, 45f, 1.15f, PastelPalette.Sage, PastelPalette.SageDeep)
        c.drawSparkle(50f, 22f, 5.2f, PastelPalette.Honey)
    }

    private fun drawFaceBase(c: AndroidCanvas, fillInner: Int, fillOuter: Int, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 22f)
        c.drawCircle(50f, 50f, 28f, radialFillPaint(42f, 40f, 34f, fillInner, fillOuter))
        c.drawCircle(50f, 50f, 28f, stroke)
    }

    private fun drawSmile(c: AndroidCanvas, stroke: android.graphics.Paint) {
        drawFaceBase(c, PastelPalette.Cream, PastelPalette.HoneySoft, stroke)
        c.drawArc(RectF(34f, 39f, 44f, 47f), 200f, 140f, false, stroke)
        c.drawArc(RectF(56f, 39f, 66f, 47f), 200f, 140f, false, stroke)
        c.drawOval(RectF(27f, 49f, 38f, 56f), fillPaint(PastelPalette.alpha(PastelPalette.Rose, 0.55f)))
        c.drawOval(RectF(62f, 49f, 73f, 56f), fillPaint(PastelPalette.alpha(PastelPalette.Rose, 0.55f)))
        c.drawArc(RectF(35f, 45f, 65f, 66f), 15f, 150f, false, strokePaint(PastelPalette.Cocoa, 2.8f))
        c.drawSparkle(74f, 24f, 4.8f, PastelPalette.Honey)
    }

    private fun drawSad(c: AndroidCanvas, stroke: android.graphics.Paint) {
        drawFaceBase(c, PastelPalette.Porcelain, PastelPalette.SkySoft, stroke)
        c.drawLine(34f, 39f, 43f, 36f, stroke)
        c.drawLine(66f, 39f, 57f, 36f, stroke)
        c.drawCircle(39f, 45f, 3.2f, fillPaint(PastelPalette.Cocoa))
        c.drawCircle(61f, 45f, 3.2f, fillPaint(PastelPalette.Cocoa))
        c.drawArc(RectF(37f, 56f, 63f, 72f), 200f, 140f, false, strokePaint(PastelPalette.Cocoa, 2.5f))
        // Tear drop
        val tear = AndroidPath().apply {
            moveTo(64f, 49f); cubicTo(69f, 56f, 67f, 62f, 64f, 62f); cubicTo(61f, 62f, 59f, 56f, 64f, 49f); close()
        }
        c.drawPath(tear, fillPaint(PastelPalette.Sky))
        c.drawPath(tear, strokePaint(PastelPalette.SkyDeep, 1.3f))
    }

    private fun drawAngry(c: AndroidCanvas, stroke: android.graphics.Paint) {
        drawFaceBase(c, PastelPalette.RoseSoft, PastelPalette.Peach, stroke)
        c.drawLine(32f, 37f, 45f, 43f, strokePaint(PastelPalette.Cocoa, 2.8f))
        c.drawLine(68f, 37f, 55f, 43f, strokePaint(PastelPalette.Cocoa, 2.8f))
        c.drawCircle(40f, 48f, 3.2f, fillPaint(PastelPalette.Cocoa))
        c.drawCircle(60f, 48f, 3.2f, fillPaint(PastelPalette.Cocoa))
        c.drawArc(RectF(38f, 58f, 62f, 72f), 195f, 150f, false, strokePaint(PastelPalette.RoseDeep, 2.6f))
        // Cute puff of steam
        c.drawLine(72f, 22f, 80f, 18f, strokePaint(PastelPalette.RoseDeep, 2.4f))
        c.drawLine(74f, 28f, 83f, 27f, strokePaint(PastelPalette.RoseDeep, 2.4f))
    }

    private fun drawAnxious(c: AndroidCanvas, stroke: android.graphics.Paint) {
        drawFaceBase(c, PastelPalette.Porcelain, PastelPalette.LavenderSoft, stroke)
        c.drawLine(33f, 40f, 43f, 35f, stroke)
        c.drawLine(67f, 40f, 57f, 35f, stroke)
        c.drawCircle(40f, 46f, 4.2f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(40f, 46f, 4.2f, stroke)
        c.drawCircle(60f, 46f, 4.2f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(60f, 46f, 4.2f, stroke)
        c.drawCircle(40f, 46f, 1.8f, fillPaint(PastelPalette.Cocoa))
        c.drawCircle(60f, 46f, 1.8f, fillPaint(PastelPalette.Cocoa))
        val waveMouth = AndroidPath().apply {
            moveTo(36f, 61f); cubicTo(42f, 55f, 48f, 67f, 54f, 59f); cubicTo(58f, 55f, 61f, 63f, 65f, 60f)
        }
        c.drawPath(waveMouth, strokePaint(PastelPalette.Cocoa, 2.3f))
        // Sweat drop
        val drop = AndroidPath().apply {
            moveTo(74f, 30f); cubicTo(79f, 38f, 77f, 43f, 74f, 43f); cubicTo(71f, 43f, 69f, 38f, 74f, 30f); close()
        }
        c.drawPath(drop, fillPaint(PastelPalette.SkySoft))
        c.drawPath(drop, strokePaint(PastelPalette.SkyDeep, 1.4f))
    }

    private fun drawConfused(c: AndroidCanvas, stroke: android.graphics.Paint) {
        drawFaceBase(c, PastelPalette.Cream, PastelPalette.LavenderSoft, stroke)
        c.drawCircle(40f, 45f, 3.2f, fillPaint(PastelPalette.Cocoa))
        c.drawCircle(60f, 45f, 3.2f, fillPaint(PastelPalette.Cocoa))
        c.drawLine(34f, 38f, 44f, 38f, stroke)
        c.drawArc(RectF(55f, 32f, 66f, 40f), 200f, 140f, false, stroke)
        c.drawLine(40f, 61f, 61f, 58f, strokePaint(PastelPalette.Cocoa, 2.5f))
        // Big pastel question mark floating top right
        val qm = AndroidPath().apply {
            moveTo(71f, 22f); cubicTo(71f, 13f, 84f, 14f, 83f, 23f)
            cubicTo(82f, 28f, 76f, 28f, 76f, 33f)
        }
        c.drawPath(qm, strokePaint(PastelPalette.LavenderDeep, 3.2f))
        c.drawCircle(76f, 39f, 2.2f, fillPaint(PastelPalette.LavenderDeep))
    }

    private fun drawHandshake(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 26f)
        // Left & right sleeves
        c.drawRoundRect(RectF(14f, 36f, 31f, 60f), 4f, 4f, fillPaint(PastelPalette.SageSoft))
        c.drawRoundRect(RectF(14f, 36f, 31f, 60f), 4f, 4f, stroke)
        c.drawRoundRect(RectF(69f, 36f, 86f, 60f), 4f, 4f, fillPaint(PastelPalette.RoseSoft))
        c.drawRoundRect(RectF(69f, 36f, 86f, 60f), 4f, 4f, stroke)
        // Clasped center palms
        c.drawRoundRect(RectF(27f, 40f, 73f, 64f), 11f, 11f, radialFillPaint(46f, 46f, 24f, PastelPalette.Cream, PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(27f, 40f, 73f, 64f), 11f, 11f, stroke)
        for (fx in listOf(43f, 50f, 57f)) {
            c.drawLine(fx, 52f, fx - 2f, 62f, strokePaint(PastelPalette.HoneyDeep, 2.0f))
        }
        c.drawSparkle(50f, 24f, 5.6f, PastelPalette.Rose)
    }

    private fun drawThumbsUp(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        val hand = AndroidPath().apply {
            moveTo(36f, 46f); lineTo(47f, 24f)
            cubicTo(51f, 18f, 58f, 21f, 56f, 30f)
            lineTo(54f, 41f); lineTo(71f, 41f)
            cubicTo(77f, 41f, 78f, 50f, 73f, 54f)
            cubicTo(76f, 58f, 74f, 65f, 70f, 67f)
            cubicTo(71f, 72f, 67f, 75f, 62f, 75f)
            lineTo(36f, 75f); close()
        }
        c.drawPath(hand, radialFillPaint(52f, 52f, 28f, PastelPalette.SageSoft, PastelPalette.Sage))
        c.drawPath(hand, stroke)
        c.drawRoundRect(RectF(21f, 43f, 37f, 76f), 5f, 5f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(21f, 43f, 37f, 76f), 5f, 5f, stroke)
        c.drawSparkle(74f, 26f, 5.0f, PastelPalette.Honey)
    }

    private fun drawThumbsDown(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.save()
        c.scale(1f, -1f, 50f, 50f)
        val hand = AndroidPath().apply {
            moveTo(36f, 46f); lineTo(47f, 24f)
            cubicTo(51f, 18f, 58f, 21f, 56f, 30f)
            lineTo(54f, 41f); lineTo(71f, 41f)
            cubicTo(77f, 41f, 78f, 50f, 73f, 54f)
            cubicTo(76f, 58f, 74f, 65f, 70f, 67f)
            cubicTo(71f, 72f, 67f, 75f, 62f, 75f)
            lineTo(36f, 75f); close()
        }
        c.drawPath(hand, radialFillPaint(52f, 52f, 28f, PastelPalette.RoseSoft, PastelPalette.Peach))
        c.drawPath(hand, stroke)
        c.drawRoundRect(RectF(21f, 43f, 37f, 76f), 5f, 5f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(21f, 43f, 37f, 76f), 5f, 5f, stroke)
        c.restore()
    }

    private fun drawBrokenHeart(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        val p = AndroidPath().apply {
            moveTo(50f, 74f)
            cubicTo(20f, 56f, 19f, 28f, 36f, 26f)
            cubicTo(44f, 25f, 48f, 31f, 50f, 36f)
            cubicTo(52f, 31f, 56f, 25f, 64f, 26f)
            cubicTo(81f, 28f, 80f, 56f, 50f, 74f); close()
        }
        c.drawPath(p, radialFillPaint(42f, 40f, 34f, PastelPalette.LavenderSoft, PastelPalette.Rose))
        c.drawPath(p, stroke)
        val crack = AndroidPath().apply {
            moveTo(50f, 35f); lineTo(44f, 46f); lineTo(55f, 53f); lineTo(47f, 64f); lineTo(51f, 72f)
        }
        c.drawPath(crack, strokePaint(PastelPalette.Porcelain, 4.4f))
        c.drawPath(crack, strokePaint(PastelPalette.Cocoa, 2.2f))
    }

    private fun drawRocket(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.save()
        c.rotate(38f, 50f, 50f)
        // Exhaust flame
        val fire = AndroidPath().apply {
            moveTo(43f, 68f); lineTo(50f, 86f); lineTo(57f, 68f); close()
        }
        c.drawPath(fire, fillPaint(PastelPalette.Honey))
        c.drawPath(fire, stroke)
        // Side fins
        val finL = AndroidPath().apply { moveTo(38f, 56f); lineTo(27f, 70f); lineTo(38f, 68f); close() }
        val finR = AndroidPath().apply { moveTo(62f, 56f); lineTo(73f, 70f); lineTo(62f, 68f); close() }
        c.drawPath(finL, fillPaint(PastelPalette.Rose))
        c.drawPath(finR, fillPaint(PastelPalette.Rose))
        c.drawPath(finL, stroke)
        c.drawPath(finR, stroke)
        // Hull
        val hull = AndroidPath().apply {
            moveTo(50f, 16f)
            cubicTo(65f, 32f, 65f, 55f, 62f, 68f)
            lineTo(38f, 68f)
            cubicTo(35f, 55f, 35f, 32f, 50f, 16f); close()
        }
        c.drawPath(hull, fillPaint(PastelPalette.Porcelain))
        c.drawPath(hull, stroke)
        c.drawCircle(50f, 44f, 7.2f, fillPaint(PastelPalette.SkySoft))
        c.drawCircle(50f, 44f, 7.2f, stroke)
        c.restore()
        c.drawSparkle(24f, 28f, 4.4f, PastelPalette.Honey)
    }

    private fun drawScissors(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        // Two crossing gleaming blades
        c.drawLine(34f, 36f, 76f, 25f, strokePaint(PastelPalette.Cocoa, 6.2f))
        c.drawLine(34f, 36f, 76f, 25f, strokePaint(PastelPalette.SkySoft, 3.0f))
        c.drawLine(34f, 62f, 76f, 72f, strokePaint(PastelPalette.Cocoa, 6.2f))
        c.drawLine(34f, 62f, 76f, 72f, strokePaint(PastelPalette.SkySoft, 3.0f))
        // Handle loops
        c.drawCircle(29f, 34f, 10.5f, fillPaint(PastelPalette.RoseSoft))
        c.drawCircle(29f, 34f, 10.5f, stroke)
        c.drawCircle(29f, 34f, 4.8f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(29f, 64f, 10.5f, fillPaint(PastelPalette.RoseSoft))
        c.drawCircle(29f, 64f, 10.5f, stroke)
        c.drawCircle(29f, 64f, 4.8f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(52f, 48f, 3.6f, fillPaint(PastelPalette.Honey))
        c.drawCircle(52f, 48f, 3.6f, stroke)
    }

    private fun drawTrash(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        val bin = AndroidPath().apply {
            moveTo(29f, 34f); lineTo(71f, 34f); lineTo(66f, 78f); lineTo(34f, 78f); close()
        }
        c.drawPath(bin, fillPaint(PastelPalette.SkySoft))
        c.drawPath(bin, stroke)
        for (lx in listOf(42f, 50f, 58f)) {
            c.drawLine(lx, 42f, lx, 69f, thin)
        }
        c.drawRoundRect(RectF(24f, 26f, 76f, 34f), 4f, 4f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(24f, 26f, 76f, 34f), 4f, 4f, stroke)
        c.drawRoundRect(RectF(42f, 19f, 58f, 26f), 3f, 3f, fillPaint(PastelPalette.Cream))
        c.drawRoundRect(RectF(42f, 19f, 58f, 26f), 3f, 3f, stroke)
    }

    private fun drawRecycle(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        val ring = strokePaint(PastelPalette.SageDeep, 6.2f)
        c.drawArc(RectF(24f, 24f, 76f, 76f), -90f, 82f, false, ring)
        c.drawArc(RectF(24f, 24f, 76f, 76f), 30f, 82f, false, ring)
        c.drawArc(RectF(24f, 24f, 76f, 76f), 150f, 82f, false, ring)
        c.drawMiniLeaf(50f, 57f, -20f, 1.0f, PastelPalette.SageSoft, PastelPalette.SageDeep)
        c.drawSparkle(50f, 24f, 4.4f, PastelPalette.Honey)
        c.drawCircle(72f, 62f, 3.2f, fillPaint(PastelPalette.Sage))
        c.drawCircle(28f, 62f, 3.2f, fillPaint(PastelPalette.Sage))
    }

    private fun drawMagnifier(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 82f, rx = 18f)
        c.drawLine(58f, 58f, 78f, 78f, strokePaint(PastelPalette.Cocoa, 9.2f))
        c.drawLine(58f, 58f, 78f, 78f, strokePaint(PastelPalette.Honey, 5.0f))
        c.drawCircle(44f, 44f, 21f, radialFillPaint(36f, 36f, 24f, PastelPalette.Porcelain, PastelPalette.SkySoft))
        c.drawCircle(44f, 44f, 21f, strokePaint(PastelPalette.Cocoa, 3.2f))
        c.drawArc(RectF(30f, 30f, 58f, 58f), 200f, 65f, false, strokePaint(PastelPalette.Porcelain, 3.4f))
        c.drawSparkle(48f, 47f, 4.4f, PastelPalette.Honey)
    }

    private fun drawRuler(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.save()
        c.rotate(-35f, 50f, 50f)
        c.drawRoundRect(RectF(14f, 38f, 86f, 62f), 5f, 5f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(14f, 38f, 86f, 62f), 5f, 5f, stroke)
        for (i in 0..8) {
            val rx = 22f + i * 7f
            val h = if (i % 2 == 0) 11f else 6.5f
            c.drawLine(rx, 38f, rx, 38f + h, thin)
        }
        c.restore()
    }

    private fun drawSpeedometer(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 77f, rx = 26f)
        c.drawArc(RectF(20f, 24f, 80f, 84f), 180f, 180f, true, fillPaint(PastelPalette.Porcelain))
        c.drawArc(RectF(26f, 30f, 74f, 78f), 180f, 60f, false, strokePaint(PastelPalette.Sage, 6.2f))
        c.drawArc(RectF(26f, 30f, 74f, 78f), 240f, 60f, false, strokePaint(PastelPalette.Honey, 6.2f))
        c.drawArc(RectF(26f, 30f, 74f, 78f), 300f, 60f, false, strokePaint(PastelPalette.Rose, 6.2f))
        c.drawArc(RectF(20f, 24f, 80f, 84f), 180f, 180f, true, stroke)
        c.drawLine(50f, 56f, 68f, 39f, strokePaint(PastelPalette.RoseDeep, 3.6f))
        c.drawCircle(50f, 56f, 5.2f, fillPaint(PastelPalette.Cocoa))
    }

    private fun drawConstruction(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 22f)
        c.save()
        c.rotate(-38f, 50f, 50f)
        c.drawRoundRect(RectF(45f, 34f, 55f, 80f), 4f, 4f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(45f, 34f, 55f, 80f), 4f, 4f, stroke)
        c.drawRoundRect(RectF(28f, 20f, 72f, 38f), 6f, 6f, fillPaint(PastelPalette.SkySoft))
        c.drawRoundRect(RectF(28f, 20f, 72f, 38f), 6f, 6f, stroke)
        c.restore()
        c.drawSparkle(74f, 30f, 4.8f, PastelPalette.Honey)
    }

    private fun drawStackCoins(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        for (i in 0..3) {
            val cy = 70f - i * 11f
            c.drawOval(RectF(26f, cy - 8f, 74f, cy + 8f), fillPaint(if (i == 3) PastelPalette.Cream else PastelPalette.HoneySoft))
            c.drawOval(RectF(26f, cy - 8f, 74f, cy + 8f), stroke)
        }
        c.drawSparkle(76f, 28f, 5.4f, PastelPalette.Honey)
        c.drawSparkle(24f, 36f, 3.8f, PastelPalette.Rose)
    }

    private fun drawSplit(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        val pL = AndroidPath().apply { moveTo(50f, 76f); lineTo(50f, 50f); lineTo(26f, 26f) }
        val pR = AndroidPath().apply { moveTo(50f, 50f); lineTo(74f, 26f) }
        c.drawPath(pL, strokePaint(PastelPalette.SkyDeep, 5.2f))
        c.drawPath(pR, strokePaint(PastelPalette.RoseDeep, 5.2f))
        c.drawCircle(26f, 26f, 6.2f, fillPaint(PastelPalette.SkySoft))
        c.drawCircle(26f, 26f, 6.2f, stroke)
        c.drawCircle(74f, 26f, 6.2f, fillPaint(PastelPalette.RoseSoft))
        c.drawCircle(74f, 26f, 6.2f, stroke)
        c.drawCircle(50f, 76f, 5.5f, fillPaint(PastelPalette.Honey))
        c.drawCircle(50f, 76f, 5.5f, stroke)
    }

    private fun drawMerge(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        val pL = AndroidPath().apply { moveTo(26f, 26f); lineTo(50f, 50f); lineTo(50f, 76f) }
        val pR = AndroidPath().apply { moveTo(74f, 26f); lineTo(50f, 50f) }
        c.drawPath(pL, strokePaint(PastelPalette.LavenderDeep, 5.2f))
        c.drawPath(pR, strokePaint(PastelPalette.SageDeep, 5.2f))
        c.drawCircle(26f, 26f, 5.5f, fillPaint(PastelPalette.LavenderSoft))
        c.drawCircle(26f, 26f, 5.5f, stroke)
        c.drawCircle(74f, 26f, 5.5f, fillPaint(PastelPalette.SageSoft))
        c.drawCircle(74f, 26f, 5.5f, stroke)
        c.drawCircle(50f, 76f, 7.2f, fillPaint(PastelPalette.RoseSoft))
        c.drawCircle(50f, 76f, 7.2f, stroke)
    }

    private fun drawStopSign(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 82f, rx = 18f)
        val oct = regularPolygonPath(50f, 50f, 28f, sides = 8, startDeg = 22.5f)
        c.drawPath(oct, fillPaint(PastelPalette.Rose))
        c.drawPath(oct, stroke)
        val inner = regularPolygonPath(50f, 50f, 22f, sides = 8, startDeg = 22.5f)
        c.drawPath(inner, strokePaint(PastelPalette.Porcelain, 2.2f))
        c.drawRoundRect(RectF(34f, 45f, 66f, 55f), 4f, 4f, fillPaint(PastelPalette.Porcelain))
    }

    private fun drawSkull(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val head = AndroidPath().apply {
            addCircle(50f, 44f, 22f, AndroidPath.Direction.CW)
            addRoundRect(RectF(37f, 58f, 63f, 74f), 6f, 6f, AndroidPath.Direction.CW)
        }
        c.drawPath(head, fillPaint(PastelPalette.Cream))
        c.drawCircle(50f, 44f, 22f, stroke)
        c.drawRoundRect(RectF(37f, 58f, 63f, 74f), 6f, 6f, fillPaint(PastelPalette.Cream))
        c.drawRoundRect(RectF(37f, 58f, 63f, 74f), 6f, 6f, stroke)
        c.drawCircle(41f, 46f, 5.8f, fillPaint(PastelPalette.Cocoa))
        c.drawCircle(59f, 46f, 5.8f, fillPaint(PastelPalette.Cocoa))
        c.drawLine(45f, 65f, 45f, 72f, stroke)
        c.drawLine(50f, 65f, 50f, 72f, stroke)
        c.drawLine(55f, 65f, 55f, 72f, stroke)
    }

    private fun drawSproutBloom(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 82f, rx = 16f)
        c.drawLine(50f, 78f, 50f, 45f, strokePaint(PastelPalette.SageDeep, 3.0f))
        c.drawMiniLeaf(48f, 65f, -45f, 1.0f, PastelPalette.SageSoft, PastelPalette.SageDeep)
        c.drawMiniLeaf(52f, 61f, 45f, 1.0f, PastelPalette.Sage, PastelPalette.SageDeep)
        for (i in 0 until 6) {
            val a = i * 60.0 * PI / 180.0
            c.drawCircle(50f + (cos(a) * 12.0).toFloat(), 34f + (sin(a) * 12.0).toFloat(), 8.2f, fillPaint(PastelPalette.RoseSoft))
            c.drawCircle(50f + (cos(a) * 12.0).toFloat(), 34f + (sin(a) * 12.0).toFloat(), 8.2f, strokePaint(PastelPalette.Cocoa, 1.4f))
        }
        c.drawCircle(50f, 34f, 7.6f, fillPaint(PastelPalette.Honey))
        c.drawCircle(50f, 34f, 7.6f, stroke)
    }

    private fun drawSchool(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 80f, rx = 28f)
        val roof = AndroidPath().apply { moveTo(18f, 42f); lineTo(50f, 20f); lineTo(82f, 42f); close() }
        c.drawPath(roof, fillPaint(PastelPalette.RoseSoft))
        c.drawPath(roof, stroke)
        c.drawRect(RectF(24f, 42f, 76f, 75f), fillPaint(PastelPalette.Porcelain))
        c.drawRect(RectF(24f, 42f, 76f, 75f), stroke)
        for (cx in listOf(31f, 43f, 57f, 69f)) {
            c.drawLine(cx, 44f, cx, 74f, strokePaint(PastelPalette.HoneySoft, 6.0f))
            c.drawLine(cx, 44f, cx, 74f, thin)
        }
        c.drawRect(RectF(20f, 74f, 80f, 80f), fillPaint(PastelPalette.HoneySoft))
        c.drawRect(RectF(20f, 74f, 80f, 80f), stroke)
    }

    private fun drawMegaphone(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        c.save()
        c.rotate(-14f, 50f, 50f)
        val horn = AndroidPath().apply {
            moveTo(26f, 42f); lineTo(68f, 26f); lineTo(68f, 68f); lineTo(26f, 54f); close()
        }
        c.drawPath(horn, radialFillPaint(48f, 44f, 26f, PastelPalette.Porcelain, PastelPalette.RoseSoft))
        c.drawPath(horn, stroke)
        c.drawRoundRect(RectF(27f, 54f, 35f, 72f), 3f, 3f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(27f, 54f, 35f, 72f), 3f, 3f, stroke)
        c.restore()
        c.drawLine(76f, 34f, 84f, 28f, strokePaint(PastelPalette.HoneyDeep, 2.5f))
        c.drawLine(78f, 44f, 87f, 44f, strokePaint(PastelPalette.HoneyDeep, 2.5f))
        c.drawLine(76f, 54f, 84f, 60f, strokePaint(PastelPalette.HoneyDeep, 2.5f))
    }

    private fun drawEnvelope(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 26f)
        c.drawRoundRect(RectF(18f, 30f, 82f, 72f), 6f, 6f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(18f, 30f, 82f, 72f), 6f, 6f, stroke)
        val flap = AndroidPath().apply { moveTo(20f, 32f); lineTo(50f, 56f); lineTo(80f, 32f) }
        c.drawPath(flap, stroke)
        c.drawCircle(50f, 56f, 6.2f, fillPaint(PastelPalette.Rose))
        c.drawCircle(50f, 56f, 6.2f, stroke)
    }

    private fun drawTrophy(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val handles = AndroidPath().apply {
            addArc(RectF(19f, 28f, 37f, 49f), 90f, 180f)
        }
        val handlesR = AndroidPath().apply {
            addArc(RectF(63f, 28f, 81f, 49f), -90f, 180f)
        }
        c.drawPath(handles, strokePaint(PastelPalette.HoneyDeep, 3.0f))
        c.drawPath(handlesR, strokePaint(PastelPalette.HoneyDeep, 3.0f))
        val cup = AndroidPath().apply {
            moveTo(31f, 23f); lineTo(69f, 23f)
            cubicTo(69f, 49f, 61f, 58f, 50f, 58f)
            cubicTo(39f, 58f, 31f, 49f, 31f, 23f); close()
        }
        c.drawPath(cup, radialFillPaint(42f, 34f, 28f, PastelPalette.Cream, PastelPalette.Honey))
        c.drawPath(cup, stroke)
        c.drawRect(RectF(46f, 58f, 54f, 70f), fillPaint(PastelPalette.Honey))
        c.drawRect(RectF(46f, 58f, 54f, 70f), stroke)
        c.drawRoundRect(RectF(33f, 70f, 67f, 79f), 4f, 4f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(33f, 70f, 67f, 79f), 4f, 4f, stroke)
        c.drawSparkle(50f, 38f, 6.2f, PastelPalette.Porcelain)
    }

    private fun drawUmbrella(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 83f, rx = 14f)
        c.drawLine(50f, 21f, 50f, 74f, stroke)
        c.drawArc(RectF(38f, 68f, 50f, 79f), 0f, 180f, false, stroke)
        val canopy = AndroidPath().apply {
            moveTo(18f, 51f); cubicTo(22f, 20f, 78f, 20f, 82f, 51f)
            quadTo(66f, 44f, 50f, 51f)
            quadTo(34f, 44f, 18f, 51f); close()
        }
        c.drawPath(canopy, radialFillPaint(42f, 32f, 36f, PastelPalette.LavenderSoft, PastelPalette.RoseSoft))
        c.drawPath(canopy, stroke)
        c.drawCircle(24f, 25f, 2.4f, fillPaint(PastelPalette.Sky))
        c.drawCircle(76f, 22f, 2.2f, fillPaint(PastelPalette.Sky))
    }

    private fun drawBridge(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 30f)
        c.drawLine(14f, 58f, 86f, 58f, strokePaint(PastelPalette.Cocoa, 3.6f))
        val arch = AndroidPath().apply {
            moveTo(20f, 58f); cubicTo(20f, 28f, 80f, 28f, 80f, 58f)
        }
        c.drawPath(arch, strokePaint(PastelPalette.SkyDeep, 3.0f))
        for (px in listOf(34f, 50f, 66f)) {
            c.drawLine(px, 38f, px, 58f, strokePaint(PastelPalette.Sky, 1.8f))
        }
        c.drawRoundRect(RectF(18f, 58f, 27f, 76f), 2f, 2f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(18f, 58f, 27f, 76f), 2f, 2f, stroke)
        c.drawRoundRect(RectF(73f, 58f, 82f, 76f), 2f, 2f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(73f, 58f, 82f, 76f), 2f, 2f, stroke)
    }

    private fun drawGear(c: AndroidCanvas, stroke: android.graphics.Paint, accent: Int) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        for (i in 0 until 8) {
            c.save()
            c.rotate(i * 45f, 50f, 50f)
            c.drawRoundRect(RectF(44f, 20f, 56f, 34f), 3f, 3f, fillPaint(PastelPalette.alpha(accent, 0.55f)))
            c.drawRoundRect(RectF(44f, 20f, 56f, 34f), 3f, 3f, stroke)
            c.restore()
        }
        c.drawCircle(50f, 50f, 20f, radialFillPaint(43f, 43f, 24f, PastelPalette.Cream, PastelPalette.LavenderSoft))
        c.drawCircle(50f, 50f, 20f, stroke)
        c.drawCircle(50f, 50f, 8.2f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(50f, 50f, 8.2f, stroke)
    }

    private fun drawFlag(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 82f, rx = 16f)
        val banner = AndroidPath().apply {
            moveTo(30f, 22f); lineTo(74f, 28f); lineTo(63f, 42f); lineTo(74f, 55f); lineTo(30f, 51f); close()
        }
        c.drawPath(banner, radialFillPaint(45f, 36f, 26f, PastelPalette.RoseSoft, PastelPalette.Rose))
        c.drawPath(banner, stroke)
        c.drawLine(30f, 18f, 30f, 80f, strokePaint(PastelPalette.Cocoa, 3.4f))
        c.drawCircle(30f, 18f, 4.0f, fillPaint(PastelPalette.Honey))
        c.drawCircle(30f, 18f, 4.0f, stroke)
        c.drawSparkle(49f, 37f, 4.8f, PastelPalette.Porcelain)
    }

    private fun drawHome(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 26f)
        c.drawRoundRect(RectF(25f, 43f, 75f, 78f), 4f, 4f, fillPaint(PastelPalette.Cream))
        c.drawRoundRect(RectF(25f, 43f, 75f, 78f), 4f, 4f, stroke)
        val roof = AndroidPath().apply {
            moveTo(16f, 46f); lineTo(50f, 18f); lineTo(84f, 46f); close()
        }
        c.drawPath(roof, radialFillPaint(50f, 30f, 28f, PastelPalette.RoseSoft, PastelPalette.Rose))
        c.drawPath(roof, stroke)
        c.drawRoundRect(RectF(43f, 56f, 57f, 78f), 5f, 5f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(43f, 56f, 57f, 78f), 5f, 5f, stroke)
        c.drawCircle(54f, 67f, 1.5f, fillPaint(PastelPalette.HoneyDeep))
    }
}
