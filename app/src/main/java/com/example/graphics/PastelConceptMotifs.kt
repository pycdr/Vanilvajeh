package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object PastelConceptMotifs {

    fun draw(canvas: AndroidCanvas, motif: String, accent: Int) {
        val stroke = strokePaint(PastelPalette.Cocoa, 2.15f)
        val thin = strokePaint(PastelPalette.CocoaSoft, 1.35f)
        when (motif) {
            "drop" -> drawDrop(canvas, stroke)
            "sprout" -> drawSprout(canvas, stroke)
            "apple" -> drawApple(canvas, stroke)
            "sun" -> drawSun(canvas, stroke)
            "moon" -> drawMoon(canvas, stroke)
            "flame" -> drawFlame(canvas, stroke)
            "flask" -> drawFlask(canvas, stroke, thin)
            "atom" -> drawAtom(canvas)
            "chip" -> drawChip(canvas, stroke)
            "chart" -> drawChart(canvas, stroke, thin)
            "magnet" -> drawMagnet(canvas, stroke)
            "puzzle" -> drawPuzzle(canvas, stroke)
            "book" -> drawBook(canvas, stroke, accent)
            "lightbulb" -> drawLightbulb(canvas, stroke)
            "chat" -> drawChat(canvas, stroke)
            "people" -> drawPeople(canvas, stroke)
            "globe" -> drawGlobe(canvas, stroke, thin)
            "shield" -> drawShield(canvas, stroke)
            "balance" -> drawBalance(canvas, stroke)
            "key" -> drawKey(canvas, stroke)
            "clock" -> drawClock(canvas, stroke, thin)
            "compass" -> drawCompass(canvas, stroke, thin)
            "layers" -> drawLayers(canvas, stroke)
            "link" -> drawLink(canvas)
            "wave" -> drawWave(canvas)
            "target" -> drawTarget(canvas, stroke)
            "arrow_up" -> drawArrowUp(canvas, stroke)
            "arrow_down" -> drawArrowDown(canvas, stroke)
            "hourglass" -> drawHourglass(canvas, stroke)
            "warning" -> drawWarning(canvas, stroke)
            "lock" -> drawLock(canvas, stroke)
            else -> drawBlossomStar(canvas, accent, stroke)
        }
    }

    private fun drawDrop(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        // Concentric water ripple base
        c.drawOval(RectF(24f, 73f, 76f, 84f), strokePaint(PastelPalette.alpha(PastelPalette.Sky, 0.45f), 1.6f))
        val drop = AndroidPath().apply {
            moveTo(50f, 18f)
            cubicTo(50f, 18f, 73f, 45f, 73f, 59f)
            cubicTo(73f, 72f, 62f, 79f, 50f, 79f)
            cubicTo(38f, 79f, 27f, 72f, 27f, 59f)
            cubicTo(27f, 45f, 50f, 18f, 50f, 18f)
            close()
        }
        c.drawPath(drop, radialFillPaint(42f, 48f, 34f, PastelPalette.Porcelain, PastelPalette.Sky))
        c.save()
        c.clipPath(drop)
        c.drawCircle(60f, 62f, 18f, fillPaint(PastelPalette.alpha(PastelPalette.SkyDeep, 0.16f)))
        c.restore()
        c.drawPath(drop, stroke)
        val shine = AndroidPath().apply {
            moveTo(37f, 53f); cubicTo(37f, 61f, 41f, 67f, 47f, 69f)
        }
        c.drawPath(shine, strokePaint(PastelPalette.Porcelain, 3.2f))
        c.drawCircle(58f, 49f, 2.8f, fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.8f)))
        c.drawCircle(72f, 30f, 3.2f, fillPaint(PastelPalette.SkySoft))
        c.drawCircle(72f, 30f, 3.2f, strokePaint(PastelPalette.SkyDeep, 1.2f))
    }

    private fun drawSprout(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 80f, rx = 22f)
        // Warm mound soil
        c.drawRoundRect(RectF(29f, 71f, 71f, 80f), 5f, 5f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(29f, 71f, 71f, 80f), 5f, 5f, stroke)
        // Stem
        val stem = AndroidPath().apply {
            moveTo(50f, 72f); cubicTo(49f, 58f, 51f, 45f, 50f, 34f)
        }
        c.drawPath(stem, strokePaint(PastelPalette.SageDeep, 2.8f))
        val leafL = AndroidPath().apply {
            moveTo(50f, 56f); cubicTo(30f, 57f, 21f, 42f, 26f, 29f)
            cubicTo(42f, 29f, 50f, 42f, 50f, 56f); close()
        }
        val leafR = AndroidPath().apply {
            moveTo(50f, 49f); cubicTo(69f, 49f, 78f, 34f, 73f, 21f)
            cubicTo(57f, 22f, 50f, 35f, 50f, 49f); close()
        }
        c.drawPath(leafL, radialFillPaint(36f, 40f, 22f, PastelPalette.SageSoft, PastelPalette.Sage))
        c.drawPath(leafR, radialFillPaint(64f, 34f, 22f, PastelPalette.Porcelain, PastelPalette.Sage))
        c.drawPath(leafL, stroke)
        c.drawPath(leafR, stroke)
        c.drawLine(49f, 54f, 32f, 37f, strokePaint(PastelPalette.SageDeep, 1.4f))
        c.drawLine(51f, 47f, 67f, 29f, strokePaint(PastelPalette.SageDeep, 1.4f))
        // Tiny golden bud on top
        c.drawCircle(50f, 26f, 4.2f, fillPaint(PastelPalette.HoneySoft))
        c.drawCircle(50f, 26f, 4.2f, strokePaint(PastelPalette.HoneyDeep, 1.3f))
    }

    private fun drawApple(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val stem = AndroidPath().apply {
            moveTo(50f, 31f); cubicTo(50f, 23f, 54f, 19f, 59f, 18f)
        }
        c.drawPath(stem, strokePaint(PastelPalette.Cocoa, 2.4f))
        c.drawMiniLeaf(52f, 29f, 38f, 0.95f, PastelPalette.SageSoft, PastelPalette.SageDeep)

        val apple = AndroidPath().apply {
            moveTo(50f, 33f)
            cubicTo(40f, 25f, 23f, 32f, 25f, 53f)
            cubicTo(27f, 71f, 40f, 80f, 48f, 75f)
            cubicTo(49f, 74f, 51f, 74f, 52f, 75f)
            cubicTo(60f, 80f, 73f, 71f, 75f, 53f)
            cubicTo(77f, 32f, 60f, 25f, 50f, 33f)
            close()
        }
        c.drawPath(apple, radialFillPaint(40f, 42f, 32f, PastelPalette.RoseSoft, PastelPalette.Rose))
        c.save()
        c.clipPath(apple)
        c.drawOval(RectF(31f, 37f, 39f, 51f), fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.72f)))
        c.restore()
        c.drawPath(apple, stroke)
        c.drawSparkle(24f, 25f, 3.6f, PastelPalette.Honey)
    }

    private fun drawSun(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawCircle(50f, 50f, 29f, fillPaint(PastelPalette.alpha(PastelPalette.Honey, 0.16f)))
        for (i in 0 until 12) {
            val ang = i * 30.0 * PI / 180.0
            val r1 = 23f
            val r2 = if (i % 2 == 0) 35f else 29f
            c.drawLine(
                50f + (cos(ang) * r1).toFloat(), 50f + (sin(ang) * r1).toFloat(),
                50f + (cos(ang) * r2).toFloat(), 50f + (sin(ang) * r2).toFloat(),
                strokePaint(if (i % 2 == 0) PastelPalette.HoneyDeep else PastelPalette.Honey, 2.8f)
            )
        }
        c.drawCircle(50f, 50f, 18.5f, radialFillPaint(44f, 43f, 22f, PastelPalette.Cream, PastelPalette.Honey))
        c.drawCircle(50f, 50f, 18.5f, stroke)
        c.drawOval(RectF(38f, 37f, 47f, 43f), fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.75f)))
    }

    private fun drawMoon(c: AndroidCanvas, stroke: android.graphics.Paint) {
        // Crescent moon
        val moon = AndroidPath().apply {
            moveTo(57f, 23f)
            cubicTo(36f, 23f, 24f, 42f, 32f, 61f)
            cubicTo(39f, 75f, 58f, 77f, 70f, 66f)
            cubicTo(54f, 67f, 42f, 54f, 45f, 38f)
            cubicTo(46f, 31f, 51f, 26f, 57f, 23f)
            close()
        }
        c.drawPath(moon, radialFillPaint(42f, 40f, 34f, PastelPalette.Cream, PastelPalette.LavenderSoft))
        c.drawPath(moon, stroke)
        // Fluffy cloud bed
        c.drawCircle(52f, 70f, 10f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(64f, 72f, 8.5f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(40f, 72f, 8.5f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(36f, 69f, 68f, 79f), 5f, 5f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(34f, 67f, 70f, 79f), 6f, 6f, strokePaint(PastelPalette.LavenderDeep, 1.5f))
        // Twinkling sleep stars
        c.drawSparkle(67f, 31f, 5.2f, PastelPalette.Honey)
        c.drawSparkle(57f, 42f, 3.2f, PastelPalette.Rose)
        c.drawCircle(73f, 47f, 1.8f, fillPaint(PastelPalette.Lavender))
    }

    private fun drawFlame(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val outer = AndroidPath().apply {
            moveTo(50f, 19f)
            cubicTo(65f, 35f, 73f, 49f, 68f, 65f)
            cubicTo(64f, 75f, 56f, 79f, 50f, 79f)
            cubicTo(42f, 79f, 33f, 74f, 30f, 63f)
            cubicTo(27f, 50f, 36f, 39f, 41f, 33f)
            cubicTo(43f, 40f, 47f, 40f, 48f, 34f)
            cubicTo(49f, 28f, 50f, 19f, 50f, 19f)
            close()
        }
        c.drawPath(outer, radialFillPaint(50f, 58f, 30f, PastelPalette.HoneySoft, PastelPalette.Peach))
        c.drawPath(outer, stroke)
        val inner = AndroidPath().apply {
            moveTo(50f, 42f)
            cubicTo(59f, 51f, 61f, 63f, 56f, 71f)
            cubicTo(53f, 75f, 47f, 75f, 44f, 71f)
            cubicTo(39f, 63f, 41f, 51f, 50f, 42f)
            close()
        }
        c.drawPath(inner, fillPaint(PastelPalette.Cream))
        c.drawPath(inner, strokePaint(PastelPalette.HoneyDeep, 1.4f))
        c.drawCircle(68f, 27f, 2.2f, fillPaint(PastelPalette.Rose))
        c.drawCircle(35f, 28f, 1.8f, fillPaint(PastelPalette.Honey))
    }

    private fun drawFlask(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        val flask = AndroidPath().apply {
            moveTo(43f, 24f); lineTo(57f, 24f)
            lineTo(57f, 41f); lineTo(74f, 70f)
            cubicTo(76f, 74f, 73f, 78f, 68f, 78f)
            lineTo(32f, 78f)
            cubicTo(27f, 78f, 24f, 74f, 26f, 70f)
            lineTo(43f, 41f); close()
        }
        c.drawPath(flask, fillPaint(PastelPalette.Porcelain))
        c.save()
        c.clipPath(flask)
        val liquid = AndroidPath().apply {
            moveTo(22f, 55f)
            cubicTo(36f, 49f, 55f, 61f, 78f, 53f)
            lineTo(78f, 82f); lineTo(22f, 82f); close()
        }
        c.drawPath(liquid, radialFillPaint(46f, 64f, 28f, PastelPalette.SkySoft, PastelPalette.Sky))
        c.drawCircle(42f, 67f, 3.0f, fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.7f)))
        c.drawCircle(57f, 62f, 2.2f, fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.65f)))
        c.restore()
        c.drawPath(flask, stroke)
        // Rim lip & tick marks
        c.drawRoundRect(RectF(39f, 20f, 61f, 25f), 2.5f, 2.5f, fillPaint(PastelPalette.SageSoft))
        c.drawRoundRect(RectF(39f, 20f, 61f, 25f), 2.5f, 2.5f, stroke)
        c.drawLine(36f, 61f, 43f, 61f, thin)
        c.drawLine(33f, 68f, 40f, 68f, thin)
        // Rising bubbles
        c.drawCircle(50f, 15f, 2.8f, fillPaint(PastelPalette.RoseSoft))
        c.drawCircle(50f, 15f, 2.8f, strokePaint(PastelPalette.RoseDeep, 1.1f))
        c.drawCircle(57f, 10f, 2.0f, fillPaint(PastelPalette.SkySoft))
    }

    private fun drawAtom(c: AndroidCanvas) {
        val orbits = listOf(0f to PastelPalette.Lavender, 60f to PastelPalette.Rose, -60f to PastelPalette.Sky)
        for ((deg, col) in orbits) {
            c.save()
            c.rotate(deg, 50f, 50f)
            c.drawOval(RectF(19f, 36f, 81f, 64f), strokePaint(PastelPalette.alpha(col, 0.85f), 2.2f))
            c.drawCircle(81f, 50f, 3.6f, fillPaint(col))
            c.drawCircle(81f, 50f, 3.6f, strokePaint(PastelPalette.Cocoa, 1.1f))
            c.restore()
        }
        c.drawCircle(50f, 50f, 8.2f, radialFillPaint(47f, 47f, 10f, PastelPalette.Cream, PastelPalette.Honey))
        c.drawCircle(50f, 50f, 8.2f, strokePaint(PastelPalette.Cocoa, 2.0f))
        c.drawCircle(47.5f, 47.5f, 2.2f, fillPaint(PastelPalette.Porcelain))
    }

    private fun drawChip(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 82f, rx = 20f)
        // Connector pins on all 4 sides
        for (off in listOf(-12f, 0f, 12f)) {
            c.drawLine(50f + off, 21f, 50f + off, 29f, strokePaint(PastelPalette.HoneyDeep, 2.8f))
            c.drawLine(50f + off, 71f, 50f + off, 79f, strokePaint(PastelPalette.HoneyDeep, 2.8f))
            c.drawLine(21f, 50f + off, 29f, 50f + off, strokePaint(PastelPalette.HoneyDeep, 2.8f))
            c.drawLine(71f, 50f + off, 79f, 50f + off, strokePaint(PastelPalette.HoneyDeep, 2.8f))
        }
        c.drawRoundRect(RectF(29f, 29f, 71f, 71f), 8f, 8f, radialFillPaint(40f, 38f, 32f, PastelPalette.SkySoft, PastelPalette.LavenderSoft))
        c.drawRoundRect(RectF(29f, 29f, 71f, 71f), 8f, 8f, stroke)
        // Inner die core
        c.drawRoundRect(RectF(39f, 39f, 61f, 61f), 5f, 5f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(39f, 39f, 61f, 61f), 5f, 5f, strokePaint(PastelPalette.SkyDeep, 1.8f))
        c.drawSparkle(50f, 50f, 6.2f, PastelPalette.Honey)
    }

    private fun drawChart(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 26f)
        // Subtle dashed horizontal gridlines
        for (gy in listOf(34f, 47f, 60f)) {
            c.drawLine(22f, gy, 78f, gy, strokePaint(PastelPalette.Champagne, 1.0f, dashed = true))
        }
        val bars = listOf(
            RectF(25f, 54f, 37f, 74f) to PastelPalette.Sage,
            RectF(44f, 41f, 56f, 74f) to PastelPalette.Honey,
            RectF(63f, 28f, 75f, 74f) to PastelPalette.Rose
        )
        for ((r, col) in bars) {
            c.drawRoundRect(r, 4.5f, 4.5f, fillPaint(PastelPalette.alpha(col, 0.58f)))
            c.drawRoundRect(r, 4.5f, 4.5f, strokePaint(PastelPalette.Cocoa, 1.6f))
        }
        c.drawLine(20f, 74f, 80f, 74f, stroke)
        // Smooth trend line + nodes
        val trend = AndroidPath().apply {
            moveTo(31f, 47f); lineTo(50f, 34f); lineTo(69f, 21f)
        }
        c.drawPath(trend, strokePaint(PastelPalette.RoseDeep, 2.6f))
        for ((nx, ny) in listOf(31f to 47f, 50f to 34f, 69f to 21f)) {
            c.drawCircle(nx, ny, 3.6f, fillPaint(PastelPalette.Porcelain))
            c.drawCircle(nx, ny, 3.6f, thin)
        }
    }

    private fun drawMagnet(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val outer = AndroidPath().apply {
            moveTo(30f, 28f); lineTo(30f, 54f)
            cubicTo(30f, 79f, 70f, 79f, 70f, 54f); lineTo(70f, 28f)
        }
        c.drawPath(outer, strokePaint(PastelPalette.Cocoa, 15.6f))
        c.drawPath(outer, strokePaint(PastelPalette.Rose, 11.4f))
        // Pole tips
        c.drawRoundRect(RectF(23f, 24f, 37f, 35f), 2.5f, 2.5f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(23f, 24f, 37f, 35f), 2.5f, 2.5f, stroke)
        c.drawRoundRect(RectF(63f, 24f, 77f, 35f), 2.5f, 2.5f, fillPaint(PastelPalette.Porcelain))
        c.drawRoundRect(RectF(63f, 24f, 77f, 35f), 2.5f, 2.5f, stroke)
        // Attraction waves
        c.drawSparkle(50f, 22f, 4.5f, PastelPalette.Honey)
        c.drawLine(41f, 20f, 41f, 15f, strokePaint(PastelPalette.SkyDeep, 1.5f))
        c.drawLine(59f, 20f, 59f, 15f, strokePaint(PastelPalette.SkyDeep, 1.5f))
    }

    private fun drawPuzzle(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 24f)
        val p1 = AndroidPath().apply {
            moveTo(23f, 33f); lineTo(47f, 33f)
            lineTo(47f, 44f); cubicTo(56f, 44f, 56f, 56f, 47f, 56f)
            lineTo(47f, 69f); lineTo(23f, 69f); close()
        }
        val p2 = AndroidPath().apply {
            moveTo(52f, 33f); lineTo(77f, 33f); lineTo(77f, 69f); lineTo(52f, 69f)
            lineTo(52f, 56f); cubicTo(61f, 56f, 61f, 44f, 52f, 44f); close()
        }
        c.drawPath(p1, fillPaint(PastelPalette.LavenderSoft))
        c.drawPath(p1, stroke)
        c.drawCircle(35f, 33f, 6f, fillPaint(PastelPalette.LavenderSoft))
        c.drawCircle(35f, 33f, 6f, stroke)
        c.drawPath(p2, fillPaint(PastelPalette.Peach))
        c.drawPath(p2, stroke)
        c.drawCircle(64f, 33f, 6f, fillPaint(PastelPalette.Peach))
        c.drawCircle(64f, 33f, 6f, stroke)
        c.drawSparkle(50f, 21f, 4.6f, PastelPalette.Honey)
    }

    private fun drawBook(c: AndroidCanvas, stroke: android.graphics.Paint, accent: Int) {
        c.drawContactShadow(cy = 79f, rx = 26f)
        // Outer hard cover peek
        c.drawRoundRect(RectF(17f, 34f, 83f, 75f), 5f, 5f, fillPaint(PastelPalette.alpha(accent, 0.42f)))
        c.drawRoundRect(RectF(17f, 34f, 83f, 75f), 5f, 5f, stroke)
        val leftPage = AndroidPath().apply {
            moveTo(50f, 32f); cubicTo(39f, 26f, 25f, 28f, 20f, 33f)
            lineTo(20f, 69f); cubicTo(29f, 64f, 41f, 65f, 50f, 72f); close()
        }
        val rightPage = AndroidPath().apply {
            moveTo(50f, 32f); cubicTo(61f, 26f, 75f, 28f, 80f, 33f)
            lineTo(80f, 69f); cubicTo(71f, 64f, 59f, 65f, 50f, 72f); close()
        }
        c.drawPath(leftPage, fillPaint(PastelPalette.Cream))
        c.drawPath(rightPage, fillPaint(PastelPalette.Porcelain))
        c.drawPath(leftPage, stroke)
        c.drawPath(rightPage, stroke)
        // Ribbon bookmark
        val ribbon = AndroidPath().apply {
            moveTo(60f, 29f); lineTo(66f, 29f); lineTo(66f, 62f)
            lineTo(63f, 57f); lineTo(60f, 62f); close()
        }
        c.drawPath(ribbon, fillPaint(PastelPalette.Rose))
        c.drawPath(ribbon, strokePaint(PastelPalette.RoseDeep, 1.3f))
        // Clean editorial typography lines
        for ((ly, col) in listOf(41f to accent, 48f to PastelPalette.Sage, 55f to PastelPalette.Lavender)) {
            c.drawLine(27f, ly, 43f, ly + 1f, strokePaint(col, 2.0f))
        }
        c.drawLine(55f, 41f, 73f, 41f, strokePaint(PastelPalette.Champagne, 1.8f))
    }

    private fun drawLightbulb(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 14f)
        // Warm glow rays
        for (ang in listOf(-145, -118, -90, -62, -35, 0, 180)) {
            val rad = ang * PI / 180.0
            c.drawLine(
                50f + (cos(rad) * 24.0).toFloat(), 41f + (sin(rad) * 24.0).toFloat(),
                50f + (cos(rad) * 32.0).toFloat(), 41f + (sin(rad) * 32.0).toFloat(),
                strokePaint(PastelPalette.Honey, 2.4f)
            )
        }
        c.drawCircle(50f, 41f, 19.5f, radialFillPaint(45f, 35f, 22f, PastelPalette.Porcelain, PastelPalette.HoneySoft))
        c.drawCircle(50f, 41f, 19.5f, stroke)
        // Filament curve
        val fil = AndroidPath().apply {
            moveTo(45f, 58f); lineTo(45f, 46f)
            cubicTo(45f, 40f, 50f, 40f, 50f, 45f)
            cubicTo(50f, 40f, 55f, 40f, 55f, 46f); lineTo(55f, 58f)
        }
        c.drawPath(fil, strokePaint(PastelPalette.HoneyDeep, 1.9f))
        // Screw socket
        c.drawRoundRect(RectF(41f, 59f, 59f, 72f), 4f, 4f, fillPaint(PastelPalette.SageSoft))
        c.drawRoundRect(RectF(41f, 59f, 59f, 72f), 4f, 4f, stroke)
        c.drawLine(42f, 64f, 58f, 64f, strokePaint(PastelPalette.CocoaSoft, 1.5f))
        c.drawLine(44f, 76f, 56f, 76f, stroke)
        c.drawOval(RectF(36f, 28f, 43f, 34f), fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.8f)))
    }

    private fun drawChat(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 24f)
        // Back bubble
        val b2 = AndroidPath().apply {
            addRoundRect(RectF(38f, 22f, 80f, 52f), 11f, 11f, AndroidPath.Direction.CW)
            moveTo(67f, 52f); lineTo(75f, 60f); lineTo(72f, 51f); close()
        }
        c.drawPath(b2, fillPaint(PastelPalette.Peach))
        c.drawPath(b2, stroke)
        // Front bubble
        val b1 = AndroidPath().apply {
            addRoundRect(RectF(19f, 36f, 63f, 67f), 12f, 12f, AndroidPath.Direction.CW)
            moveTo(29f, 66f); lineTo(24f, 75f); lineTo(38f, 66f); close()
        }
        c.drawPath(b1, fillPaint(PastelPalette.Porcelain))
        c.drawPath(b1, stroke)
        for ((dx, col) in listOf(31f to PastelPalette.Rose, 41f to PastelPalette.Honey, 51f to PastelPalette.Sage)) {
            c.drawCircle(dx, 51.5f, 3.2f, fillPaint(col))
        }
        c.drawSparkle(61f, 36f, 3.8f, PastelPalette.Cream)
    }

    private fun drawPeople(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        // Soft aura behind pair
        c.drawCircle(50f, 47f, 26f, fillPaint(PastelPalette.alpha(PastelPalette.Peach, 0.16f)))
        // Secondary person
        val p2Body = AndroidPath().apply {
            moveTo(46f, 72f); cubicTo(46f, 55f, 76f, 55f, 76f, 72f); close()
        }
        c.drawPath(p2Body, fillPaint(PastelPalette.SageSoft))
        c.drawPath(p2Body, stroke)
        c.drawCircle(61f, 43f, 9.5f, fillPaint(PastelPalette.Cream))
        c.drawCircle(61f, 43f, 9.5f, stroke)
        // Primary person
        val p1Body = AndroidPath().apply {
            moveTo(22f, 74f); cubicTo(22f, 53f, 58f, 53f, 58f, 74f); close()
        }
        c.drawPath(p1Body, fillPaint(PastelPalette.RoseSoft))
        c.drawPath(p1Body, stroke)
        c.drawCircle(40f, 40f, 11f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(40f, 40f, 11f, stroke)
        // Empathy heart dot between them
        c.drawSparkle(52f, 25f, 4.6f, PastelPalette.Rose)
    }

    private fun drawGlobe(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 82f, rx = 20f)
        c.drawCircle(50f, 50f, 26f, radialFillPaint(42f, 40f, 30f, PastelPalette.Porcelain, PastelPalette.SkySoft))
        c.save()
        val clip = AndroidPath().apply { addCircle(50f, 50f, 26f, AndroidPath.Direction.CW) }
        c.clipPath(clip)
        // Soft pastel continents
        c.drawOval(RectF(27f, 35f, 47f, 53f), fillPaint(PastelPalette.alpha(PastelPalette.Sage, 0.55f)))
        c.drawOval(RectF(52f, 30f, 74f, 46f), fillPaint(PastelPalette.alpha(PastelPalette.Sage, 0.45f)))
        c.drawOval(RectF(56f, 53f, 71f, 69f), fillPaint(PastelPalette.alpha(PastelPalette.Sage, 0.5f)))
        // Latitude & longitude arcs
        c.drawOval(RectF(37f, 24f, 63f, 76f), thin)
        c.drawLine(24f, 50f, 76f, 50f, thin)
        c.drawLine(50f, 24f, 50f, 76f, thin)
        c.restore()
        c.drawCircle(50f, 50f, 26f, stroke)
        c.drawSparkle(74f, 24f, 4.2f, PastelPalette.Honey)
    }

    private fun drawShield(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 83f, rx = 18f)
        val p = AndroidPath().apply {
            moveTo(50f, 18f); lineTo(76f, 28f)
            cubicTo(76f, 55f, 65f, 71f, 50f, 80f)
            cubicTo(35f, 71f, 24f, 55f, 24f, 28f); close()
        }
        val inner = AndroidPath().apply {
            moveTo(50f, 24f); lineTo(70f, 32f)
            cubicTo(70f, 53f, 62f, 66f, 50f, 74f)
            cubicTo(38f, 66f, 30f, 53f, 30f, 32f); close()
        }
        c.drawPath(p, radialFillPaint(42f, 36f, 36f, PastelPalette.Porcelain, PastelPalette.SageSoft))
        c.drawPath(p, stroke)
        c.drawPath(inner, strokePaint(PastelPalette.alpha(PastelPalette.SageDeep, 0.45f), 1.4f, dashed = true))
        val check = AndroidPath().apply {
            moveTo(38f, 49f); lineTo(47f, 58f); lineTo(63f, 40f)
        }
        c.drawPath(check, strokePaint(PastelPalette.Porcelain, 6.2f))
        c.drawPath(check, strokePaint(PastelPalette.SageDeep, 3.6f))
    }

    private fun drawBalance(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 79f, rx = 20f)
        c.drawLine(50f, 24f, 50f, 74f, stroke)
        c.drawRoundRect(RectF(33f, 71f, 67f, 77f), 3f, 3f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(33f, 71f, 67f, 77f), 3f, 3f, stroke)
        // Beam tilted gracefully
        c.drawLine(25f, 36f, 75f, 31f, stroke)
        val chain = strokePaint(PastelPalette.CocoaSoft, 1.5f)
        c.drawLine(27f, 36f, 20f, 55f, chain); c.drawLine(27f, 36f, 34f, 55f, chain)
        c.drawArc(RectF(17f, 50f, 37f, 64f), 0f, 180f, true, fillPaint(PastelPalette.SageSoft))
        c.drawArc(RectF(17f, 50f, 37f, 64f), 0f, 180f, true, stroke)
        c.drawLine(73f, 31f, 66f, 50f, chain); c.drawLine(73f, 31f, 80f, 50f, chain)
        c.drawArc(RectF(63f, 45f, 83f, 59f), 0f, 180f, true, fillPaint(PastelPalette.RoseSoft))
        c.drawArc(RectF(63f, 45f, 83f, 59f), 0f, 180f, true, stroke)
        c.drawCircle(50f, 24f, 5.2f, fillPaint(PastelPalette.Honey))
        c.drawCircle(50f, 24f, 5.2f, stroke)
    }

    private fun drawKey(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        c.save()
        c.rotate(-40f, 50f, 50f)
        // Shaft + notched teeth
        c.drawRoundRect(RectF(46f, 44f, 80f, 54f), 4f, 4f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(46f, 44f, 80f, 54f), 4f, 4f, stroke)
        c.drawRect(RectF(64f, 54f, 70f, 62f), fillPaint(PastelPalette.HoneySoft))
        c.drawRect(RectF(64f, 54f, 70f, 62f), stroke)
        c.drawRect(RectF(72f, 54f, 78f, 65f), fillPaint(PastelPalette.HoneySoft))
        c.drawRect(RectF(72f, 54f, 78f, 65f), stroke)
        // Ornate bow ring
        c.drawCircle(35f, 49f, 15.5f, radialFillPaint(30f, 44f, 18f, PastelPalette.Cream, PastelPalette.Honey))
        c.drawCircle(35f, 49f, 15.5f, stroke)
        c.drawCircle(35f, 49f, 6.2f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(35f, 49f, 6.2f, stroke)
        c.restore()
        c.drawSparkle(70f, 27f, 4.6f, PastelPalette.Rose)
    }

    private fun drawClock(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        c.drawLine(43f, 20f, 57f, 20f, stroke)
        c.drawLine(50f, 20f, 50f, 26f, stroke)
        c.drawCircle(50f, 51f, 25f, radialFillPaint(42f, 42f, 30f, PastelPalette.Porcelain, PastelPalette.HoneySoft))
        c.drawCircle(50f, 51f, 25f, stroke)
        c.drawArc(RectF(31f, 32f, 69f, 70f), -90f, 138f, false, strokePaint(PastelPalette.alpha(PastelPalette.Honey, 0.7f), 5.5f))
        // Hour ticks
        for (i in 0 until 12) {
            val a = (i * 30.0) * PI / 180.0
            c.drawLine(
                50f + (cos(a) * 19.0).toFloat(), 51f + (sin(a) * 19.0).toFloat(),
                50f + (cos(a) * 21.8).toFloat(), 51f + (sin(a) * 21.8).toFloat(),
                thin
            )
        }
        c.drawLine(50f, 51f, 50f, 35f, stroke)
        c.drawLine(50f, 51f, 62f, 56f, strokePaint(PastelPalette.RoseDeep, 2.8f))
        c.drawCircle(50f, 51f, 3.2f, fillPaint(PastelPalette.Cocoa))
    }

    private fun drawCompass(c: AndroidCanvas, stroke: android.graphics.Paint, thin: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        c.drawCircle(50f, 50f, 26f, radialFillPaint(42f, 42f, 28f, PastelPalette.Porcelain, PastelPalette.Cream))
        c.drawCircle(50f, 50f, 26f, stroke)
        c.drawCircle(50f, 50f, 21f, strokePaint(PastelPalette.Champagne, 1.2f, dashed = true))
        for (i in 0 until 4) {
            val a = i * 90.0 * PI / 180.0
            c.drawLine(
                50f + (cos(a) * 18.0).toFloat(), 50f + (sin(a) * 18.0).toFloat(),
                50f + (cos(a) * 23.0).toFloat(), 50f + (sin(a) * 23.0).toFloat(),
                thin
            )
        }
        c.save()
        c.rotate(24f, 50f, 50f)
        val n = AndroidPath().apply { moveTo(50f, 29f); lineTo(57f, 50f); lineTo(43f, 50f); close() }
        val s = AndroidPath().apply { moveTo(50f, 71f); lineTo(57f, 50f); lineTo(43f, 50f); close() }
        c.drawPath(n, fillPaint(PastelPalette.Rose))
        c.drawPath(s, fillPaint(PastelPalette.SageSoft))
        c.drawPath(n, strokePaint(PastelPalette.Cocoa, 1.8f))
        c.drawPath(s, strokePaint(PastelPalette.Cocoa, 1.8f))
        c.restore()
        c.drawCircle(50f, 50f, 3.6f, fillPaint(PastelPalette.Honey))
        c.drawCircle(50f, 50f, 3.6f, thin)
    }

    private fun drawLayers(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        val colors = listOf(PastelPalette.LavenderSoft, PastelPalette.SageSoft, PastelPalette.RoseSoft)
        for (i in 0..2) {
            val cy = 63f - i * 13.5f
            val p = AndroidPath().apply {
                moveTo(50f, cy - 12f); lineTo(78f, cy); lineTo(50f, cy + 12f); lineTo(22f, cy); close()
            }
            c.drawPath(p, fillPaint(colors[i]))
            c.drawPath(p, stroke)
        }
        c.drawSparkle(50f, 36f, 4.0f, PastelPalette.Porcelain)
    }

    private fun drawLink(c: AndroidCanvas) {
        c.drawContactShadow(cy = 79f, rx = 20f)
        c.save()
        c.rotate(-36f, 50f, 50f)
        val l1 = RectF(21f, 39f, 54f, 61f)
        val l2 = RectF(46f, 39f, 79f, 61f)
        c.drawRoundRect(l1, 11f, 11f, strokePaint(PastelPalette.Cocoa, 6.2f))
        c.drawRoundRect(l1, 11f, 11f, strokePaint(PastelPalette.Lavender, 3.4f))
        c.drawRoundRect(l2, 11f, 11f, strokePaint(PastelPalette.Cocoa, 6.2f))
        c.drawRoundRect(l2, 11f, 11f, strokePaint(PastelPalette.Rose, 3.4f))
        c.restore()
        c.drawSparkle(50f, 24f, 4.0f, PastelPalette.Honey)
    }

    private fun drawWave(c: AndroidCanvas) {
        val rows = listOf(
            34f to PastelPalette.Rose,
            49f to PastelPalette.Lavender,
            64f to PastelPalette.Sage
        )
        for ((by, col) in rows) {
            val wp = AndroidPath().apply {
                moveTo(19f, by)
                cubicTo(33f, by - 13f, 45f, by + 13f, 57f, by)
                cubicTo(67f, by - 10f, 74f, by + 8f, 81f, by)
            }
            c.drawPath(wp, strokePaint(PastelPalette.Cocoa, 6.6f))
            c.drawPath(wp, strokePaint(col, 4.2f))
            c.drawCircle(81f, by, 2.2f, fillPaint(col))
        }
    }

    private fun drawTarget(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 20f)
        val rings = listOf(
            26f to PastelPalette.RoseSoft,
            18f to PastelPalette.Porcelain,
            10.5f to PastelPalette.Rose
        )
        for ((r, col) in rings) {
            c.drawCircle(48f, 51f, r, fillPaint(col))
            c.drawCircle(48f, 51f, r, strokePaint(PastelPalette.Cocoa, 1.8f))
        }
        c.drawCircle(48f, 51f, 4.2f, fillPaint(PastelPalette.Honey))
        // Cute arrow hitting bullseye
        c.drawLine(48f, 51f, 77f, 24f, stroke)
        c.drawLine(72f, 22f, 77f, 24f, stroke)
        c.drawLine(77f, 24f, 79f, 30f, stroke)
        c.drawCircle(48f, 51f, 2f, fillPaint(PastelPalette.Porcelain))
    }

    private fun drawArrowUp(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 80f, rx = 22f)
        // Stepped base cards
        c.drawRoundRect(RectF(24f, 62f, 40f, 74f), 3f, 3f, fillPaint(PastelPalette.SageSoft))
        c.drawRoundRect(RectF(42f, 50f, 58f, 74f), 3f, 3f, fillPaint(PastelPalette.HoneySoft))
        c.drawRoundRect(RectF(60f, 38f, 76f, 74f), 3f, 3f, fillPaint(PastelPalette.RoseSoft))
        val arrow = AndroidPath().apply {
            moveTo(26f, 55f); cubicTo(40f, 48f, 52f, 38f, 67f, 22f)
        }
        c.drawPath(arrow, strokePaint(PastelPalette.SageDeep, 4.6f))
        val head = AndroidPath().apply {
            moveTo(57f, 23f); lineTo(68f, 21f); lineTo(67f, 32f); close()
        }
        c.drawPath(head, fillPaint(PastelPalette.SageDeep))
        c.drawPath(head, strokePaint(PastelPalette.Cocoa, 1.3f))
        c.drawSparkle(36f, 28f, 4.8f, PastelPalette.Honey)
        c.drawLine(22f, 74f, 78f, 74f, stroke)
    }

    private fun drawArrowDown(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 80f, rx = 22f)
        val arrow = AndroidPath().apply {
            moveTo(25f, 28f); cubicTo(40f, 35f, 52f, 46f, 67f, 62f)
        }
        c.drawPath(arrow, strokePaint(PastelPalette.SkyDeep, 4.6f))
        val head = AndroidPath().apply {
            moveTo(57f, 63f); lineTo(68f, 64f); lineTo(67f, 52f); close()
        }
        c.drawPath(head, fillPaint(PastelPalette.SkyDeep))
        c.drawPath(head, strokePaint(PastelPalette.Cocoa, 1.3f))
        // Soft cushioning ripple
        c.drawOval(RectF(42f, 69f, 78f, 77f), strokePaint(PastelPalette.alpha(PastelPalette.Sky, 0.55f), 1.6f))
        c.drawLine(22f, 74f, 78f, 74f, stroke)
    }

    private fun drawHourglass(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val glass = AndroidPath().apply {
            moveTo(31f, 22f); lineTo(69f, 22f)
            cubicTo(69f, 38f, 56f, 44f, 52f, 50f)
            cubicTo(56f, 56f, 69f, 62f, 69f, 78f)
            lineTo(31f, 78f)
            cubicTo(31f, 62f, 44f, 56f, 48f, 50f)
            cubicTo(44f, 44f, 31f, 38f, 31f, 22f)
            close()
        }
        c.drawPath(glass, fillPaint(PastelPalette.Porcelain))
        // Upper & lower honey sand piles
        val topSand = AndroidPath().apply {
            moveTo(36f, 33f); lineTo(64f, 33f); lineTo(50f, 46f); close()
        }
        val botSand = AndroidPath().apply {
            moveTo(35f, 75f); cubicTo(43f, 62f, 57f, 62f, 65f, 75f); close()
        }
        c.drawPath(topSand, fillPaint(PastelPalette.Honey))
        c.drawPath(botSand, fillPaint(PastelPalette.HoneySoft))
        c.drawLine(50f, 48f, 50f, 67f, strokePaint(PastelPalette.HoneyDeep, 1.8f, dashed = true))
        c.drawPath(glass, stroke)
        // Brass endcaps
        c.drawRoundRect(RectF(26f, 19f, 74f, 25f), 3f, 3f, fillPaint(PastelPalette.LavenderSoft))
        c.drawRoundRect(RectF(26f, 19f, 74f, 25f), 3f, 3f, stroke)
        c.drawRoundRect(RectF(26f, 75f, 74f, 81f), 3f, 3f, fillPaint(PastelPalette.LavenderSoft))
        c.drawRoundRect(RectF(26f, 75f, 74f, 81f), 3f, 3f, stroke)
    }

    private fun drawWarning(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 24f)
        val tri = AndroidPath().apply {
            moveTo(50f, 20f); lineTo(80f, 72f); lineTo(20f, 72f); close()
        }
        // Soft rounded stroke backing
        c.drawPath(tri, strokePaint(PastelPalette.Peach, 11f))
        c.drawPath(tri, radialFillPaint(50f, 48f, 28f, PastelPalette.Cream, PastelPalette.RoseSoft))
        c.drawPath(tri, stroke)
        c.drawLine(50f, 39f, 50f, 56f, strokePaint(PastelPalette.RoseDeep, 4.4f))
        c.drawCircle(50f, 64f, 2.8f, fillPaint(PastelPalette.RoseDeep))
    }

    private fun drawLock(c: AndroidCanvas, stroke: android.graphics.Paint) {
        c.drawContactShadow(cy = 81f, rx = 18f)
        val shackle = AndroidPath().apply {
            moveTo(35f, 44f); lineTo(35f, 34f)
            cubicTo(35f, 19f, 65f, 19f, 65f, 34f); lineTo(65f, 44f)
        }
        c.drawPath(shackle, strokePaint(PastelPalette.Cocoa, 6.2f))
        c.drawPath(shackle, strokePaint(PastelPalette.LavenderSoft, 2.6f))
        c.drawRoundRect(RectF(26f, 42f, 74f, 76f), 9f, 9f, radialFillPaint(40f, 50f, 28f, PastelPalette.Porcelain, PastelPalette.LavenderSoft))
        c.drawRoundRect(RectF(26f, 42f, 74f, 76f), 9f, 9f, stroke)
        c.drawCircle(50f, 56f, 4.8f, fillPaint(PastelPalette.LavenderDeep))
        c.drawLine(50f, 58f, 50f, 66f, strokePaint(PastelPalette.LavenderDeep, 3.2f))
    }

    private fun drawBlossomStar(c: AndroidCanvas, accent: Int, stroke: android.graphics.Paint) {
        // Double-layered 5-petal vanilla blossom medallion
        for (k in 0 until 5) {
            val ang = (k * 72 - 90 + 36) * PI / 180.0
            val px = 50f + (cos(ang) * 20.0).toFloat()
            val py = 50f + (sin(ang) * 20.0).toFloat()
            c.drawCircle(px, py, 9.5f, fillPaint(PastelPalette.alpha(PastelPalette.Sage, 0.25f)))
        }
        for (k in 0 until 5) {
            val ang = (k * 72 - 90) * PI / 180.0
            val px = 50f + (cos(ang) * 16.5).toFloat()
            val py = 50f + (sin(ang) * 16.5).toFloat()
            c.drawCircle(px, py, 11.5f, radialFillPaint(px - 2f, py - 2f, 13f, PastelPalette.Porcelain, PastelPalette.alpha(accent, 0.55f)))
            c.drawCircle(px, py, 11.5f, strokePaint(PastelPalette.alpha(PastelPalette.Cocoa, 0.72f), 1.8f))
        }
        c.drawCircle(50f, 50f, 9.2f, radialFillPaint(47f, 47f, 11f, PastelPalette.Cream, PastelPalette.Honey))
        c.drawCircle(50f, 50f, 9.2f, stroke)
        // Tiny stamen pearls
        for (k in 0 until 6) {
            val a = k * 60.0 * PI / 180.0
            c.drawCircle(50f + (cos(a) * 5.0).toFloat(), 50f + (sin(a) * 5.0).toFloat(), 1.1f, fillPaint(PastelPalette.HoneyDeep))
        }
    }
}
