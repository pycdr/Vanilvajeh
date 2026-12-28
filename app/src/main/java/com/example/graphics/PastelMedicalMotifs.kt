package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object PastelMedicalMotifs {

    fun draw(canvas: AndroidCanvas, motif: String, accent: Int): Boolean {
        val stroke = strokePaint(PastelPalette.Cocoa, 2.15f)
        val thinStroke = strokePaint(PastelPalette.CocoaSoft, 1.35f)
        return when (motif) {
            "heart" -> { drawHeart(canvas, stroke); true }
            "brain" -> { drawBrain(canvas, stroke, thinStroke); true }
            "lungs" -> { drawLungs(canvas, stroke, thinStroke); true }
            "dna" -> { drawDna(canvas, stroke); true }
            "pill" -> { drawPill(canvas, stroke); true }
            "cell" -> { drawCell(canvas, stroke); true }
            "syringe" -> { drawSyringe(canvas, stroke, thinStroke); true }
            "stethoscope" -> { drawStethoscope(canvas, stroke); true }
            "microscope" -> { drawMicroscope(canvas, stroke, thinStroke); true }
            "eye" -> { drawEye(canvas, stroke); true }
            "ear" -> { drawEar(canvas, stroke, thinStroke); true }
            "bone" -> { drawBone(canvas, stroke); true }
            "tooth" -> { drawTooth(canvas, stroke); true }
            "bacteria" -> { drawBacteria(canvas, stroke, accent); true }
            else -> false
        }
    }

    private fun drawHeart(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 20f)
        // Soft radiating heartbeat halos
        val p = AndroidPath().apply {
            moveTo(50f, 72f)
            cubicTo(20f, 54f, 18f, 27f, 35f, 25f)
            cubicTo(43f, 24f, 48f, 31f, 50f, 36f)
            cubicTo(52f, 31f, 57f, 24f, 65f, 25f)
            cubicTo(82f, 27f, 80f, 54f, 50f, 72f)
            close()
        }
        c.drawPath(p, radialFillPaint(42f, 38f, 36f, PastelPalette.RoseSoft, PastelPalette.alpha(PastelPalette.Rose, 0.75f)))
        // Left-chamber depth shadow crescent
        c.save()
        c.clipPath(p)
        c.drawCircle(63f, 52f, 24f, fillPaint(PastelPalette.alpha(PastelPalette.RoseDeep, 0.16f)))
        // Gloss highlight top-left
        c.drawOval(RectF(29f, 31f, 40f, 39f), fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.75f)))
        c.drawCircle(32f, 42f, 2.2f, fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.65f)))
        c.restore()
        c.drawPath(p, stroke)

        // Delicate aorta/vessel crown hint
        val vessel = AndroidPath().apply {
            moveTo(45f, 27f); cubicTo(45f, 20f, 47f, 17f, 50f, 17f)
            moveTo(54f, 27f); cubicTo(56f, 21f, 59f, 20f, 62f, 21f)
        }
        c.drawPath(vessel, strokePaint(PastelPalette.RoseDeep, 2.0f))

        // Crisp ECG pulse ribbon across the heart
        val ecg = AndroidPath().apply {
            moveTo(19f, 49f); lineTo(37f, 49f); lineTo(42f, 39f)
            lineTo(48f, 60f); lineTo(54f, 43f); lineTo(58f, 52f)
            lineTo(63f, 49f); lineTo(81f, 49f)
        }
        c.drawPath(ecg, strokePaint(PastelPalette.Porcelain, 4.4f))
        c.drawPath(ecg, strokePaint(PastelPalette.RoseDeep, 2.3f))
        c.drawCircle(81f, 49f, 2.4f, fillPaint(PastelPalette.RoseDeep))
    }

    private fun drawBrain(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 22f)
        // Brainstem
        val stem = AndroidPath().apply {
            moveTo(46f, 65f); lineTo(45f, 75f)
            cubicTo(45f, 78f, 55f, 78f, 55f, 75f); lineTo(54f, 65f); close()
        }
        c.drawPath(stem, fillPaint(PastelPalette.HoneySoft))
        c.drawPath(stem, stroke)

        // Left & right scalloped cerebral lobes
        val left = AndroidPath().apply {
            moveTo(50f, 27f)
            cubicTo(40f, 21f, 26f, 26f, 26f, 38f)
            cubicTo(20f, 42f, 20f, 54f, 27f, 59f)
            cubicTo(28f, 68f, 41f, 71f, 50f, 65f)
            close()
        }
        val right = AndroidPath().apply {
            moveTo(50f, 27f)
            cubicTo(60f, 21f, 74f, 26f, 74f, 38f)
            cubicTo(80f, 42f, 80f, 54f, 73f, 59f)
            cubicTo(72f, 68f, 59f, 71f, 50f, 65f)
            close()
        }
        c.drawPath(left, radialFillPaint(36f, 38f, 30f, PastelPalette.Porcelain, PastelPalette.LavenderSoft))
        c.drawPath(right, radialFillPaint(64f, 38f, 30f, PastelPalette.Porcelain, PastelPalette.RoseSoft))
        c.drawPath(left, stroke)
        c.drawPath(right, stroke)

        // Cortical gyri curves
        val gyriL = AndroidPath().apply {
            moveTo(31f, 35f); cubicTo(38f, 32f, 42f, 39f, 36f, 44f)
            moveTo(27f, 50f); cubicTo(35f, 46f, 41f, 53f, 36f, 58f)
            moveTo(38f, 62f); cubicTo(43f, 58f, 46f, 53f, 45f, 46f)
        }
        val gyriR = AndroidPath().apply {
            moveTo(69f, 35f); cubicTo(62f, 32f, 58f, 39f, 64f, 44f)
            moveTo(73f, 50f); cubicTo(65f, 46f, 59f, 53f, 64f, 58f)
            moveTo(62f, 62f); cubicTo(57f, 58f, 54f, 53f, 55f, 46f)
        }
        c.drawPath(gyriL, strokePaint(PastelPalette.LavenderDeep, 1.8f))
        c.drawPath(gyriR, strokePaint(PastelPalette.RoseDeep, 1.8f))

        // Synaptic nodes floating around
        c.drawLine(50f, 22f, 39f, 15f, thin)
        c.drawLine(50f, 22f, 61f, 16f, thin)
        c.drawCircle(50f, 22f, 2.8f, fillPaint(PastelPalette.Honey))
        c.drawCircle(39f, 15f, 2.2f, fillPaint(PastelPalette.Lavender))
        c.drawCircle(61f, 16f, 2.2f, fillPaint(PastelPalette.Rose))
    }

    private fun drawLungs(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        val left = AndroidPath().apply {
            moveTo(46f, 32f)
            cubicTo(30f, 30f, 21f, 45f, 21f, 63f)
            cubicTo(21f, 74f, 34f, 75f, 44f, 68f)
            cubicTo(46f, 61f, 47f, 45f, 46f, 32f)
            close()
        }
        val right = AndroidPath().apply {
            moveTo(54f, 32f)
            cubicTo(70f, 30f, 79f, 45f, 79f, 63f)
            cubicTo(79f, 74f, 66f, 75f, 56f, 68f)
            cubicTo(54f, 61f, 53f, 45f, 54f, 32f)
            close()
        }
        c.drawPath(left, radialFillPaint(32f, 46f, 28f, PastelPalette.Porcelain, PastelPalette.SageSoft))
        c.drawPath(right, radialFillPaint(68f, 46f, 28f, PastelPalette.Porcelain, PastelPalette.SkySoft))
        c.drawPath(left, stroke)
        c.drawPath(right, stroke)

        // Trachea tube + cartilage rings
        c.drawRoundRect(RectF(46.5f, 19f, 53.5f, 42f), 3f, 3f, fillPaint(PastelPalette.Cream))
        c.drawRoundRect(RectF(46.5f, 19f, 53.5f, 42f), 3f, 3f, stroke)
        for (ry in listOf(24f, 28f, 32f, 36f)) {
            c.drawLine(47f, ry, 53f, ry, thin)
        }
        // Bronchial branches
        val br = strokePaint(PastelPalette.SageDeep, 2.0f)
        c.drawLine(50f, 41f, 37f, 50f, br)
        c.drawLine(37f, 50f, 30f, 58f, br)
        c.drawLine(37f, 50f, 40f, 60f, br)
        c.drawLine(50f, 41f, 63f, 50f, br)
        c.drawLine(63f, 50f, 70f, 58f, br)
        c.drawLine(63f, 50f, 60f, 60f, br)
        // Alveolar bubbles
        for ((ax, ay) in listOf(30f to 59f, 40f to 61f, 70f to 59f, 60f to 61f)) {
            c.drawCircle(ax, ay, 3.2f, fillPaint(PastelPalette.alpha(PastelPalette.Sage, 0.55f)))
            c.drawCircle(ax, ay, 3.2f, thin)
        }
    }

    private fun drawDna(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 83f, rx = 18f)
        c.save()
        c.rotate(18f, 50f, 50f)
        val strandA = AndroidPath()
        val strandB = AndroidPath()
        for (i in 0..32) {
            val t = i / 32f
            val y = 17f + t * 66f
            val phase = t * 2.2f * PI.toFloat()
            val xA = 50f + sin(phase) * 16.5f
            val xB = 50f - sin(phase) * 16.5f
            if (i == 0) { strandA.moveTo(xA, y); strandB.moveTo(xB, y) }
            else { strandA.lineTo(xA, y); strandB.lineTo(xB, y) }
            if (i % 4 == 2) {
                val col = when ((i / 4) % 4) {
                    0 -> PastelPalette.Rose
                    1 -> PastelPalette.Sage
                    2 -> PastelPalette.Honey
                    else -> PastelPalette.Sky
                }
                c.drawLine(xA, y, xB, y, strokePaint(PastelPalette.alpha(col, 0.85f), 2.8f))
                c.drawCircle(xA, y, 2.7f, fillPaint(col))
                c.drawCircle(xB, y, 2.7f, fillPaint(PastelPalette.Cream))
                c.drawCircle(xB, y, 2.7f, strokePaint(PastelPalette.Cocoa, 1.2f))
            }
        }
        c.drawPath(strandA, strokePaint(PastelPalette.LavenderDeep, 3.6f))
        c.drawPath(strandA, strokePaint(PastelPalette.LavenderSoft, 1.2f))
        c.drawPath(strandB, strokePaint(PastelPalette.Cocoa, 3.2f))
        c.drawPath(strandB, strokePaint(PastelPalette.Porcelain, 1.0f))
        c.restore()
    }

    private fun drawPill(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 24f)
        // Secondary round tablet tucked behind
        c.drawCircle(67f, 62f, 12.5f, radialFillPaint(63f, 58f, 14f, PastelPalette.Porcelain, PastelPalette.SageSoft))
        c.drawCircle(67f, 62f, 12.5f, stroke)
        c.drawLine(58f, 66f, 75f, 58f, strokePaint(PastelPalette.SageDeep, 1.6f))

        // Main glossy capsule tilted
        c.save()
        c.rotate(-36f, 44f, 46f)
        val rect = RectF(19f, 34f, 69f, 58f)
        c.drawRoundRect(rect, 12f, 12f, fillPaint(PastelPalette.Cream))
        c.save()
        c.clipRect(19f, 34f, 44f, 58f)
        c.drawRoundRect(rect, 12f, 12f, radialFillPaint(30f, 40f, 22f, PastelPalette.RoseSoft, PastelPalette.Rose))
        c.restore()
        // Lower subtle shadow stripe
        c.save()
        c.clipRect(19f, 50f, 69f, 58f)
        c.drawRoundRect(rect, 12f, 12f, fillPaint(PastelPalette.alpha(PastelPalette.Cocoa, 0.08f)))
        c.restore()
        c.drawRoundRect(rect, 12f, 12f, stroke)
        c.drawLine(44f, 34f, 44f, 58f, stroke)
        c.drawLine(27f, 39.5f, 38f, 39.5f, strokePaint(PastelPalette.Porcelain, 2.8f))
        c.drawLine(50f, 39.5f, 61f, 39.5f, strokePaint(PastelPalette.Porcelain, 2.5f))
        c.restore()

        // Effervescent wellness dots
        c.drawCircle(72f, 29f, 3.8f, fillPaint(PastelPalette.alpha(PastelPalette.Honey, 0.7f)))
        c.drawCircle(63f, 22f, 2.3f, fillPaint(PastelPalette.alpha(PastelPalette.Sage, 0.75f)))
        c.drawCircle(24f, 68f, 2.8f, fillPaint(PastelPalette.alpha(PastelPalette.Rose, 0.45f)))
    }

    private fun drawCell(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 22f)
        // Outer lipid bilayer ring (soft undulating cell membrane)
        val cellPath = AndroidPath()
        for (i in 0..40) {
            val ang = (i * 9f) * PI / 180.0
            val r = 28f + sin(ang * 5.0).toFloat() * 1.8f
            val x = 50f + (cos(ang) * r).toFloat()
            val y = 48f + (sin(ang) * r).toFloat()
            if (i == 0) cellPath.moveTo(x, y) else cellPath.lineTo(x, y)
        }
        cellPath.close()
        c.drawPath(cellPath, radialFillPaint(42f, 40f, 32f, PastelPalette.Porcelain, PastelPalette.LavenderSoft))
        c.drawPath(cellPath, strokePaint(PastelPalette.LavenderDeep, 2.2f))
        c.drawPath(cellPath, stroke)

        // Glowing nucleus + nucleolus
        c.drawCircle(44f, 47f, 11.5f, radialFillPaint(40f, 43f, 13f, PastelPalette.RoseSoft, PastelPalette.alpha(PastelPalette.Rose, 0.65f)))
        c.drawCircle(44f, 47f, 11.5f, strokePaint(PastelPalette.RoseDeep, 1.8f))
        c.drawCircle(42f, 45f, 4.2f, fillPaint(PastelPalette.RoseDeep))
        c.drawCircle(40.8f, 43.8f, 1.4f, fillPaint(PastelPalette.Porcelain))

        // Mitochondria capsule + cristae zig-zag
        c.save()
        c.rotate(28f, 65f, 39f)
        c.drawRoundRect(RectF(58f, 35f, 72f, 43f), 4f, 4f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(58f, 35f, 72f, 43f), 4f, 4f, strokePaint(PastelPalette.HoneyDeep, 1.3f))
        c.drawLine(61f, 39f, 69f, 39f, strokePaint(PastelPalette.HoneyDeep, 1.0f))
        c.restore()

        // Organelles & ribosomes
        c.drawCircle(63f, 60f, 4.0f, fillPaint(PastelPalette.SageSoft))
        c.drawCircle(63f, 60f, 4.0f, strokePaint(PastelPalette.SageDeep, 1.2f))
        c.drawCircle(32f, 61f, 2.6f, fillPaint(PastelPalette.Sky))
        c.drawCircle(51f, 67f, 2.0f, fillPaint(PastelPalette.Rose))
        c.drawCircle(56f, 29f, 1.8f, fillPaint(PastelPalette.Lavender))
    }

    private fun drawSyringe(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 21f)
        c.save()
        c.rotate(42f, 50f, 50f)
        // Needle tip + sterile drop
        c.drawLine(50f, 12f, 50f, 27f, strokePaint(PastelPalette.Cocoa, 2.0f))
        // Barrel body
        val barrel = RectF(42f, 28f, 58f, 66f)
        c.drawRoundRect(barrel, 4f, 4f, fillPaint(PastelPalette.Porcelain))
        // Liquid serum fill
        c.save()
        c.clipRect(42f, 42f, 58f, 66f)
        c.drawRoundRect(barrel, 4f, 4f, fillPaint(PastelPalette.SkySoft))
        c.restore()
        c.drawRoundRect(barrel, 4f, 4f, stroke)
        // Graduation measurement ticks
        for (ty in listOf(35f, 41f, 47f, 53f, 59f)) {
            c.drawLine(43f, ty, if (ty.toInt() % 12 == 1) 49f else 47f, ty, thin)
        }
        // Flange & plunger
        c.drawLine(35f, 66f, 65f, 66f, stroke)
        c.drawRoundRect(RectF(47f, 66f, 53f, 80f), 2f, 2f, fillPaint(PastelPalette.RoseSoft))
        c.drawRoundRect(RectF(47f, 66f, 53f, 80f), 2f, 2f, stroke)
        c.drawLine(40f, 80f, 60f, 80f, stroke)
        // Hub collar
        c.drawRoundRect(RectF(46f, 24f, 54f, 29f), 2f, 2f, fillPaint(PastelPalette.SageSoft))
        c.drawRoundRect(RectF(46f, 24f, 54f, 29f), 2f, 2f, stroke)
        c.restore()

        // Cute floating sterile serum droplet near needle tip
        val drop = AndroidPath().apply {
            moveTo(76f, 18f)
            cubicTo(76f, 18f, 81f, 25f, 81f, 28f)
            cubicTo(81f, 31f, 79f, 33f, 76f, 33f)
            cubicTo(73f, 33f, 71f, 31f, 71f, 28f)
            cubicTo(71f, 25f, 76f, 18f, 76f, 18f)
            close()
        }
        c.drawPath(drop, fillPaint(PastelPalette.SkySoft))
        c.drawPath(drop, strokePaint(PastelPalette.SkyDeep, 1.5f))
    }

    private fun drawStethoscope(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        // U-shaped earpiece arch
        val uPath = AndroidPath().apply {
            moveTo(30f, 22f)
            lineTo(30f, 38f)
            cubicTo(30f, 54f, 56f, 54f, 56f, 38f)
            lineTo(56f, 22f)
        }
        c.drawPath(uPath, strokePaint(PastelPalette.RoseSoft, 5.2f))
        c.drawPath(uPath, stroke)
        // Earpieces
        c.drawCircle(30f, 22f, 3.6f, fillPaint(PastelPalette.Cocoa))
        c.drawCircle(56f, 22f, 3.6f, fillPaint(PastelPalette.Cocoa))
        // Lower curved tubing
        val tube = AndroidPath().apply {
            moveTo(43f, 50f)
            cubicTo(43f, 73f, 72f, 77f, 72f, 55f)
            lineTo(72f, 44f)
        }
        c.drawPath(tube, strokePaint(PastelPalette.SageSoft, 4.8f))
        c.drawPath(tube, stroke)
        // Chestpiece diaphragm
        c.drawCircle(72f, 40f, 10f, radialFillPaint(69f, 37f, 12f, PastelPalette.Porcelain, PastelPalette.RoseSoft))
        c.drawCircle(72f, 40f, 10f, stroke)
        c.drawCircle(72f, 40f, 4.5f, fillPaint(PastelPalette.Rose))
        c.drawCircle(72f, 40f, 4.5f, strokePaint(PastelPalette.RoseDeep, 1.3f))
    }

    private fun drawMicroscope(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        // Curved arm
        val arm = AndroidPath().apply {
            moveTo(57f, 30f)
            cubicTo(74f, 35f, 74f, 64f, 58f, 72f)
        }
        c.drawPath(arm, strokePaint(PastelPalette.SageSoft, 8.5f))
        c.drawPath(arm, strokePaint(PastelPalette.Cocoa, 2.2f))
        // Base pedestal
        c.drawRoundRect(RectF(25f, 70f, 73f, 78f), 4f, 4f, fillPaint(PastelPalette.SageSoft))
        c.drawRoundRect(RectF(25f, 70f, 73f, 78f), 4f, 4f, stroke)
        // Stage platform + glowing specimen slide
        c.drawRoundRect(RectF(27f, 56f, 58f, 61f), 2f, 2f, fillPaint(PastelPalette.Cream))
        c.drawRoundRect(RectF(27f, 56f, 58f, 61f), 2f, 2f, stroke)
        c.drawRect(RectF(33f, 53f, 50f, 56f), fillPaint(PastelPalette.SkySoft))
        c.drawCircle(42f, 54.5f, 1.8f, fillPaint(PastelPalette.Rose))
        // Angled optical tube
        c.save()
        c.rotate(26f, 48f, 34f)
        c.drawRoundRect(RectF(42f, 16f, 54f, 47f), 3.5f, 3.5f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(42f, 16f, 54f, 47f), 3.5f, 3.5f, stroke)
        c.drawRoundRect(RectF(44f, 11f, 52f, 18f), 2f, 2f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(44f, 11f, 52f, 18f), 2f, 2f, stroke)
        // Objective lens nozzle
        c.drawRoundRect(RectF(45f, 46f, 51f, 52f), 1.5f, 1.5f, fillPaint(PastelPalette.LavenderSoft))
        c.drawRoundRect(RectF(45f, 46f, 51f, 52f), 1.5f, 1.5f, thin)
        c.restore()
        // Focus knob
        c.drawCircle(64f, 50f, 5f, fillPaint(PastelPalette.HoneySoft))
        c.drawCircle(64f, 50f, 5f, stroke)
        c.drawCircle(64f, 50f, 1.8f, fillPaint(PastelPalette.Cocoa))
    }

    private fun drawEye(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 77f, rx = 20f)
        // Delicate top eyelashes
        for (i in -2..2) {
            val ang = (-90 + i * 22) * PI / 180.0
            val x1 = 50f + (cos(ang) * 20.0).toFloat()
            val y1 = 44f + (sin(ang) * 14.0).toFloat()
            val x2 = 50f + (cos(ang) * 27.0).toFloat()
            val y2 = 44f + (sin(ang) * 20.0).toFloat()
            c.drawLine(x1, y1, x2, y2, strokePaint(PastelPalette.Cocoa, 1.7f))
        }
        val almond = AndroidPath().apply {
            moveTo(19f, 50f)
            cubicTo(31f, 28f, 69f, 28f, 81f, 50f)
            cubicTo(69f, 72f, 31f, 72f, 19f, 50f)
            close()
        }
        c.drawPath(almond, fillPaint(PastelPalette.Porcelain))
        c.save()
        c.clipPath(almond)
        // Layered pastel iris
        c.drawCircle(50f, 50f, 14.5f, radialFillPaint(47f, 47f, 16f, PastelPalette.SkySoft, PastelPalette.SkyDeep))
        c.drawCircle(50f, 50f, 14.5f, strokePaint(PastelPalette.SkyDeep, 1.5f))
        // Iris radial shimmer lines
        for (k in 0 until 12) {
            val a = k * 30.0 * PI / 180.0
            c.drawLine(
                50f + (cos(a) * 7.2).toFloat(), 50f + (sin(a) * 7.2).toFloat(),
                50f + (cos(a) * 12.6).toFloat(), 50f + (sin(a) * 12.6).toFloat(),
                strokePaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.45f), 0.9f)
            )
        }
        c.drawCircle(50f, 50f, 6.2f, fillPaint(PastelPalette.Cocoa))
        c.drawCircle(46f, 45.5f, 3.0f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(54.5f, 54.5f, 1.4f, fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.8f)))
        c.restore()
        c.drawPath(almond, stroke)
    }

    private fun drawEar(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 16f)
        val ear = AndroidPath().apply {
            moveTo(46f, 24f)
            cubicTo(65f, 21f, 70f, 40f, 61f, 53f)
            cubicTo(55f, 61f, 57f, 69f, 50f, 75f)
            cubicTo(42f, 80f, 35f, 71f, 37f, 64f)
            cubicTo(39f, 56f, 31f, 46f, 33f, 35f)
            cubicTo(35f, 27f, 40f, 25f, 46f, 24f)
            close()
        }
        c.drawPath(ear, radialFillPaint(45f, 42f, 28f, PastelPalette.Cream, PastelPalette.LavenderSoft))
        c.drawPath(ear, stroke)
        val inner = AndroidPath().apply {
            moveTo(42f, 36f)
            cubicTo(47f, 30f, 58f, 34f, 54f, 46f)
            cubicTo(51f, 52f, 45f, 52f, 45f, 58f)
            cubicTo(45f, 63f, 49f, 66f, 46f, 69f)
        }
        c.drawPath(inner, strokePaint(PastelPalette.LavenderDeep, 2.0f))
        // Soft sound waves coming in from right
        for ((r, a) in listOf(14f to 0.85f, 21f to 0.6f)) {
            val arc = AndroidPath().apply {
                addArc(RectF(62f - r, 46f - r, 62f + r, 46f + r), -38f, 76f)
            }
            c.drawPath(arc, strokePaint(PastelPalette.alpha(PastelPalette.Rose, a), 2.1f))
        }
        c.drawCircle(66f, 46f, 2f, fillPaint(PastelPalette.Rose))
        c.drawLine(45f, 48f, 50f, 44f, thin)
    }

    private fun drawBone(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 24f)
        c.save()
        c.rotate(-35f, 50f, 50f)
        val shaft = RectF(32f, 42f, 68f, 58f)
        c.drawRoundRect(shaft, 4f, 4f, fillPaint(PastelPalette.Cream))
        // Soft articular knob ends
        val knobs = listOf(30f to 41f, 30f to 59f, 70f to 41f, 70f to 59f)
        for ((kx, ky) in knobs) {
            c.drawCircle(kx, ky, 9.2f, fillPaint(PastelPalette.Cream))
        }
        for ((kx, ky) in knobs) {
            c.drawCircle(kx, ky, 9.2f, stroke)
        }
        c.drawRoundRect(shaft, 3f, 3f, fillPaint(PastelPalette.Cream))
        c.drawLine(34f, 42f, 66f, 42f, stroke)
        c.drawLine(34f, 58f, 66f, 58f, stroke)
        // Soft cartilage shine highlight
        c.drawLine(36f, 46.5f, 62f, 46.5f, strokePaint(PastelPalette.Porcelain, 2.8f))
        c.drawCircle(29f, 39f, 2.6f, fillPaint(PastelPalette.HoneySoft))
        c.drawCircle(71f, 58f, 2.4f, fillPaint(PastelPalette.SageSoft))
        c.restore()
    }

    private fun drawTooth(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val p = AndroidPath().apply {
            moveTo(50f, 27f)
            cubicTo(42f, 21f, 26f, 24f, 27f, 41f)
            cubicTo(28f, 53f, 33f, 60f, 35f, 71f)
            cubicTo(36f, 77f, 42f, 77f, 44f, 69f)
            lineTo(48f, 57f)
            cubicTo(49f, 54f, 51f, 54f, 52f, 57f)
            lineTo(56f, 69f)
            cubicTo(58f, 77f, 64f, 77f, 65f, 69f)
            cubicTo(67f, 60f, 72f, 53f, 73f, 41f)
            cubicTo(74f, 24f, 58f, 21f, 50f, 27f)
            close()
        }
        c.drawPath(p, radialFillPaint(42f, 34f, 36f, PastelPalette.Porcelain, PastelPalette.SkySoft))
        c.drawPath(p, stroke)
        // Clean sparkle enamel curve
        val shine = AndroidPath().apply {
            moveTo(34f, 35f); cubicTo(36f, 30f, 42f, 29f, 45f, 32f)
        }
        c.drawPath(shine, strokePaint(PastelPalette.Porcelain, 3.0f))
        c.drawSparkle(68f, 27f, 5.2f, PastelPalette.Honey)
        c.drawSparkle(30f, 24f, 3.2f, PastelPalette.Sky)
    }

    private fun drawBacteria(c: AndroidCanvas, stroke: android.graphics.Paint, accent: Int) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        // Flagella tails
        val tail = AndroidPath().apply {
            moveTo(64f, 58f)
            cubicTo(73f, 63f, 69f, 72f, 79f, 74f)
            moveTo(67f, 52f)
            cubicTo(75f, 50f, 76f, 43f, 83f, 44f)
        }
        c.drawPath(tail, strokePaint(PastelPalette.SageDeep, 2.0f))
        // Main microbe body (friendly capsule silhouette)
        c.save()
        c.rotate(-30f, 48f, 50f)
        val body = RectF(28f, 37f, 68f, 63f)
        c.drawRoundRect(body, 13f, 13f, radialFillPaint(42f, 44f, 26f, PastelPalette.SageSoft, PastelPalette.Sage))
        c.drawRoundRect(body, 13f, 13f, stroke)
        // Outer cilia nubs
        for (px in listOf(34f, 44f, 54f, 62f)) {
            c.drawLine(px, 37f, px, 33f, strokePaint(PastelPalette.SageDeep, 1.8f))
            c.drawLine(px, 63f, px, 67f, strokePaint(PastelPalette.SageDeep, 1.8f))
        }
        // Internal RNA squiggle & dots
        val inner = AndroidPath().apply {
            moveTo(36f, 50f); cubicTo(41f, 44f, 46f, 56f, 52f, 49f); cubicTo(56f, 44f, 59f, 53f, 62f, 49f)
        }
        c.drawPath(inner, strokePaint(PastelPalette.Porcelain, 2.2f))
        c.drawCircle(39f, 44f, 2.0f, fillPaint(PastelPalette.Honey))
        c.drawCircle(57f, 55f, 2.2f, fillPaint(PastelPalette.Rose))
        c.restore()

        // Cute satellite virus/antibody sphere
        c.drawCircle(27f, 29f, 6.5f, fillPaint(PastelPalette.alpha(accent, 0.45f)))
        c.drawCircle(27f, 29f, 6.5f, strokePaint(PastelPalette.Cocoa, 1.6f))
        c.drawCircle(27f, 29f, 2.2f, fillPaint(PastelPalette.Porcelain))
    }
}
