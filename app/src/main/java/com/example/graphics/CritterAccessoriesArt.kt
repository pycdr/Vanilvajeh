package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Shared pastel vector artwork for wearable critter accessories, snacks,
 * cozy sanctuary decor, and collectible stickers — seamlessly matching ChubbyCritterRenderer.
 */
object CritterAccessoriesArt {

    /** Draws an equipped wearable accessory directly in the 100x100 critter coordinate space. */
    fun drawAccessoryOnCritter(
        canvas: AndroidCanvas,
        accessoryId: String?,
        critter: ChubbyCritter
    ) {
        if (accessoryId.isNullOrBlank()) return
        val stroke = strokePaint(PastelPalette.Cocoa, 1.9f)
        val eyeY = when (critter) {
            ChubbyCritter.FROG -> 33f
            ChubbyCritter.BUNNY -> 54f
            ChubbyCritter.CAT -> 52f
            ChubbyCritter.PANDA -> 50.5f
            ChubbyCritter.LIZARD -> 49f
            else -> 49f
        }
        val headTopY = when (critter) {
            ChubbyCritter.BUNNY -> 31f
            ChubbyCritter.FROG -> 30f
            else -> 26f
        }

        when (accessoryId) {
            "sprout_clip" -> {
                canvas.save()
                canvas.translate(50f, headTopY + 1f)
                canvas.drawLine(0f, 0f, 0f, -8f, strokePaint(PastelPalette.SageDeep, 2.2f))
                canvas.drawMiniLeaf(-1f, -6f, -38f, 0.72f, PastelPalette.SageSoft, PastelPalette.SageDeep)
                canvas.drawMiniLeaf(1f, -6f, 38f, 0.72f, PastelPalette.Sage, PastelPalette.SageDeep)
                canvas.restore()
            }
            "rose_bow" -> {
                canvas.save()
                canvas.translate(65f, headTopY + 6f)
                canvas.rotate(18f)
                val lWing = AndroidPath().apply {
                    moveTo(0f, 0f); cubicTo(-10f, -9f, -15f, -3f, -13f, 4f)
                    cubicTo(-11f, 9f, -4f, 6f, 0f, 1f); close()
                }
                val rWing = AndroidPath().apply {
                    moveTo(0f, 0f); cubicTo(10f, -9f, 15f, -3f, 13f, 4f)
                    cubicTo(11f, 9f, 4f, 6f, 0f, 1f); close()
                }
                canvas.drawPath(lWing, fillPaint(PastelPalette.Rose))
                canvas.drawPath(rWing, fillPaint(PastelPalette.Rose))
                canvas.drawPath(lWing, stroke)
                canvas.drawPath(rWing, stroke)
                canvas.drawCircle(0f, 1f, 3.8f, fillPaint(PastelPalette.RoseSoft))
                canvas.drawCircle(0f, 1f, 3.8f, stroke)
                canvas.restore()
            }
            "daisy_flower" -> {
                canvas.save()
                canvas.translate(32f, headTopY + 7f)
                for (i in 0 until 6) {
                    val a = i * 60.0 * PI / 180.0
                    val px = (cos(a) * 6.5).toFloat()
                    val py = (sin(a) * 6.5).toFloat()
                    canvas.drawCircle(px, py, 4.2f, fillPaint(PastelPalette.Porcelain))
                    canvas.drawCircle(px, py, 4.2f, strokePaint(PastelPalette.CocoaSoft, 1.1f))
                }
                canvas.drawCircle(0f, 0f, 4.2f, fillPaint(PastelPalette.Honey))
                canvas.drawCircle(0f, 0f, 4.2f, strokePaint(PastelPalette.Cocoa, 1.2f))
                canvas.restore()
            }
            "round_glasses" -> {
                val lx = if (critter == ChubbyCritter.FROG) 32f else 36.5f
                val rx = if (critter == ChubbyCritter.FROG) 68f else 63.5f
                val r = if (critter == ChubbyCritter.FROG) 9.5f else 8.8f
                val rim = strokePaint(PastelPalette.HoneyDeep, 2.3f)
                canvas.drawCircle(lx, eyeY, r, fillPaint(PastelPalette.alpha(PastelPalette.SkySoft, 0.28f)))
                canvas.drawCircle(rx, eyeY, r, fillPaint(PastelPalette.alpha(PastelPalette.SkySoft, 0.28f)))
                canvas.drawCircle(lx, eyeY, r, rim)
                canvas.drawCircle(rx, eyeY, r, rim)
                canvas.drawLine(lx + r, eyeY, rx - r, eyeY, rim)
                canvas.drawLine(lx - r * 0.45f, eyeY - r * 0.45f, lx - r * 0.1f, eyeY - r * 0.25f, strokePaint(PastelPalette.Porcelain, 1.8f))
            }
            "pastel_scarf" -> {
                canvas.drawRoundRect(RectF(23f, 67f, 77f, 75f), 4f, 4f, fillPaint(PastelPalette.LavenderSoft))
                canvas.drawRoundRect(RectF(23f, 67f, 77f, 75f), 4f, 4f, stroke)
                val tail = AndroidPath().apply {
                    moveTo(59f, 73f); lineTo(69f, 73f); lineTo(71f, 87f)
                    lineTo(65f, 84f); lineTo(59f, 87f); close()
                }
                canvas.drawPath(tail, fillPaint(PastelPalette.Lavender))
                canvas.drawPath(tail, stroke)
                canvas.drawLine(30f, 71f, 38f, 71f, strokePaint(PastelPalette.Porcelain, 1.6f))
                canvas.drawLine(44f, 71f, 52f, 71f, strokePaint(PastelPalette.Porcelain, 1.6f))
            }
            "party_hat" -> {
                canvas.save()
                canvas.translate(50f, headTopY + 1f)
                canvas.rotate(-6f)
                val cone = AndroidPath().apply {
                    moveTo(-12f, 3f); lineTo(0f, -21f); lineTo(12f, 3f); close()
                }
                canvas.drawPath(cone, fillPaint(PastelPalette.RoseSoft))
                canvas.drawPath(cone, stroke)
                canvas.drawLine(-7f, -5f, 7f, -5f, strokePaint(PastelPalette.Honey, 2.5f))
                canvas.drawLine(-4f, -12f, 4f, -12f, strokePaint(PastelPalette.Sky, 2.2f))
                canvas.drawCircle(0f, -22f, 4.2f, fillPaint(PastelPalette.Honey))
                canvas.drawCircle(0f, -22f, 4.2f, stroke)
                canvas.restore()
            }
            "star_headband" -> {
                val band = AndroidPath().apply {
                    addArc(RectF(26f, headTopY - 4f, 74f, headTopY + 24f), 205f, 130f)
                }
                canvas.drawPath(band, strokePaint(PastelPalette.Lavender, 3.6f))
                canvas.drawPath(band, strokePaint(PastelPalette.Cocoa, 1.1f))
                canvas.drawSparkle(50f, headTopY - 6f, 9.2f, PastelPalette.Honey)
                canvas.drawSparkle(36f, headTopY - 1f, 5.2f, PastelPalette.Rose)
                canvas.drawSparkle(64f, headTopY - 1f, 5.2f, PastelPalette.Sky)
            }
            "golden_crown" -> {
                canvas.save()
                canvas.translate(50f, headTopY + 3f)
                val crown = AndroidPath().apply {
                    moveTo(-14f, 2f); lineTo(-16f, -12f); lineTo(-7f, -4f)
                    lineTo(0f, -16f); lineTo(7f, -4f); lineTo(16f, -12f)
                    lineTo(14f, 2f); close()
                }
                canvas.drawPath(crown, radialFillPaint(0f, -8f, 18f, PastelPalette.Cream, PastelPalette.Honey))
                canvas.drawPath(crown, stroke)
                canvas.drawCircle(0f, -4f, 2.4f, fillPaint(PastelPalette.Rose))
                canvas.drawCircle(-9f, -1f, 1.8f, fillPaint(PastelPalette.Sky))
                canvas.drawCircle(9f, -1f, 1.8f, fillPaint(PastelPalette.Sage))
                canvas.restore()
            }
        }
    }

    /** Standalone preview drawing for shop / wardrobe cards (100x100 viewport). */
    fun drawAccessoryPreview(canvas: AndroidCanvas, accessoryId: String, bounds: RectF) {
        val size = minOf(bounds.width(), bounds.height())
        val s = size / 100f
        canvas.save()
        canvas.translate(bounds.left + (bounds.width() - size) / 2f, bounds.top + (bounds.height() - size) / 2f)
        canvas.scale(s, s)
        canvas.drawCircle(50f, 50f, 40f, fillPaint(PastelPalette.alpha(PastelPalette.HoneySoft, 0.45f)))
        canvas.save()
        val shiftY = when (accessoryId) {
            "pastel_scarf" -> -24f
            "round_glasses" -> 2f
            "rose_bow" -> 18f
            "daisy_flower" -> 18f
            else -> 32f
        }
        val shiftX = when (accessoryId) {
            "rose_bow" -> -14f
            "daisy_flower" -> 17f
            else -> 0f
        }
        canvas.translate(shiftX, shiftY)
        canvas.scale(1.25f, 1.25f, 50f, 42f)
        drawAccessoryOnCritter(canvas, accessoryId, ChubbyCritter.CAT)
        canvas.restore()
        canvas.restore()
    }

    /** Draws a cozy snack illustration (100x100 viewport). */
    fun drawSnack(canvas: AndroidCanvas, snackId: String, bounds: RectF) {
        val size = minOf(bounds.width(), bounds.height())
        val s = size / 100f
        val stroke = strokePaint(PastelPalette.Cocoa, 2.2f)
        canvas.save()
        canvas.translate(bounds.left + (bounds.width() - size) / 2f, bounds.top + (bounds.height() - size) / 2f)
        canvas.scale(s, s)
        canvas.drawContactShadow(cy = 82f, rx = 20f)
        when (snackId) {
            "vanilla_cone" -> {
                val cone = AndroidPath().apply {
                    moveTo(35f, 50f); lineTo(65f, 50f); lineTo(50f, 82f); close()
                }
                canvas.drawPath(cone, fillPaint(PastelPalette.HoneySoft))
                canvas.drawPath(cone, stroke)
                canvas.drawLine(41f, 58f, 57f, 67f, strokePaint(PastelPalette.HoneyDeep, 1.3f))
                canvas.drawLine(59f, 58f, 43f, 67f, strokePaint(PastelPalette.HoneyDeep, 1.3f))
                canvas.drawCircle(50f, 40f, 17f, radialFillPaint(44f, 34f, 18f, PastelPalette.Porcelain, PastelPalette.Cream))
                canvas.drawCircle(50f, 40f, 17f, stroke)
                canvas.drawCircle(50f, 22f, 4.8f, fillPaint(PastelPalette.Rose))
                canvas.drawCircle(50f, 22f, 4.8f, stroke)
            }
            "strawberry" -> {
                val berry = AndroidPath().apply {
                    moveTo(50f, 29f)
                    cubicTo(24f, 29f, 24f, 62f, 50f, 80f)
                    cubicTo(76f, 62f, 76f, 29f, 50f, 29f); close()
                }
                canvas.drawPath(berry, radialFillPaint(42f, 42f, 28f, PastelPalette.RoseSoft, PastelPalette.Rose))
                canvas.drawPath(berry, stroke)
                for ((sx, sy) in listOf(41f to 47f, 50f to 54f, 59f to 47f, 46f to 63f, 55f to 63f)) {
                    canvas.drawCircle(sx, sy, 1.8f, fillPaint(PastelPalette.Cream))
                }
                canvas.drawMiniLeaf(44f, 31f, -38f, 0.7f, PastelPalette.SageSoft, PastelPalette.SageDeep)
                canvas.drawMiniLeaf(56f, 31f, 38f, 0.7f, PastelPalette.Sage, PastelPalette.SageDeep)
            }
            "honey_cookie" -> {
                canvas.drawCircle(50f, 50f, 26f, radialFillPaint(42f, 42f, 28f, PastelPalette.HoneySoft, PastelPalette.Honey))
                canvas.drawCircle(50f, 50f, 26f, stroke)
                for ((cx, cy) in listOf(39f to 41f, 58f to 39f, 50f to 52f, 40f to 62f, 61f to 60f)) {
                    canvas.drawCircle(cx, cy, 3.6f, fillPaint(PastelPalette.Cocoa))
                }
                canvas.drawSparkle(74f, 28f, 4.2f, PastelPalette.Honey)
            }
            else -> { // bamboo_tea
                val cup = AndroidPath().apply {
                    moveTo(30f, 43f); lineTo(70f, 43f)
                    cubicTo(70f, 70f, 60f, 78f, 50f, 78f)
                    cubicTo(40f, 78f, 30f, 70f, 30f, 43f); close()
                }
                canvas.drawPath(cup, fillPaint(PastelPalette.Porcelain))
                canvas.drawRoundRect(RectF(33f, 46f, 67f, 54f), 3f, 3f, fillPaint(PastelPalette.SageSoft))
                canvas.drawPath(cup, stroke)
                canvas.drawLine(42f, 33f, 42f, 25f, strokePaint(PastelPalette.Sage, 2.2f))
                canvas.drawLine(50f, 31f, 50f, 21f, strokePaint(PastelPalette.Sage, 2.2f))
                canvas.drawLine(58f, 33f, 58f, 25f, strokePaint(PastelPalette.Sage, 2.2f))
                canvas.drawMiniLeaf(50f, 68f, 22f, 0.7f, PastelPalette.SageSoft, PastelPalette.SageDeep)
            }
        }
        canvas.restore()
    }

    /** Draws a cozy room decor piece inside [bounds] (100x100 viewport). */
    fun drawDecor(canvas: AndroidCanvas, decorId: String, bounds: RectF) {
        val size = minOf(bounds.width(), bounds.height())
        val s = size / 100f
        val stroke = strokePaint(PastelPalette.Cocoa, 2.1f)
        canvas.save()
        canvas.translate(bounds.left + (bounds.width() - size) / 2f, bounds.top + (bounds.height() - size) / 2f)
        canvas.scale(s, s)
        canvas.drawContactShadow(cy = 82f, rx = 22f)
        when (decorId) {
            "heart_pillow" -> {
                val p = AndroidPath().apply {
                    moveTo(50f, 76f)
                    cubicTo(18f, 56f, 18f, 27f, 36f, 26f)
                    cubicTo(44f, 26f, 48f, 33f, 50f, 38f)
                    cubicTo(52f, 33f, 56f, 26f, 64f, 26f)
                    cubicTo(82f, 27f, 82f, 56f, 50f, 76f); close()
                }
                canvas.drawPath(p, radialFillPaint(42f, 40f, 30f, PastelPalette.RoseSoft, PastelPalette.Rose))
                canvas.drawPath(p, stroke)
                canvas.drawOval(RectF(31f, 33f, 41f, 41f), fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.7f)))
            }
            "potted_plant" -> {
                val pot = AndroidPath().apply {
                    moveTo(33f, 54f); lineTo(67f, 54f); lineTo(61f, 79f); lineTo(39f, 79f); close()
                }
                canvas.drawPath(pot, fillPaint(PastelPalette.Peach))
                canvas.drawPath(pot, stroke)
                canvas.drawRoundRect(RectF(29f, 48f, 71f, 55f), 3f, 3f, fillPaint(PastelPalette.HoneySoft))
                canvas.drawRoundRect(RectF(29f, 48f, 71f, 55f), 3f, 3f, stroke)
                canvas.drawMiniLeaf(48f, 49f, -26f, 1.35f, PastelPalette.SageSoft, PastelPalette.SageDeep)
                canvas.drawMiniLeaf(52f, 49f, 26f, 1.35f, PastelPalette.Sage, PastelPalette.SageDeep)
                canvas.drawMiniLeaf(50f, 46f, 0f, 1.15f, PastelPalette.SageSoft, PastelPalette.SageDeep)
            }
            "cozy_books" -> {
                canvas.drawRoundRect(RectF(22f, 62f, 78f, 78f), 4f, 4f, fillPaint(PastelPalette.LavenderSoft))
                canvas.drawRoundRect(RectF(22f, 62f, 78f, 78f), 4f, 4f, stroke)
                canvas.drawRoundRect(RectF(27f, 46f, 74f, 62f), 4f, 4f, fillPaint(PastelPalette.RoseSoft))
                canvas.drawRoundRect(RectF(27f, 46f, 74f, 62f), 4f, 62f.coerceAtMost(4f), stroke)
                canvas.drawRoundRect(RectF(31f, 31f, 70f, 46f), 4f, 4f, fillPaint(PastelPalette.SageSoft))
                canvas.drawRoundRect(RectF(31f, 31f, 70f, 46f), 4f, 4f, stroke)
                canvas.drawSparkle(74f, 24f, 4.6f, PastelPalette.Honey)
            }
            else -> { // moon_lamp
                canvas.drawCircle(50f, 42f, 26f, fillPaint(PastelPalette.alpha(PastelPalette.HoneySoft, 0.45f)))
                canvas.drawRoundRect(RectF(36f, 72f, 64f, 80f), 4f, 4f, fillPaint(PastelPalette.HoneySoft))
                canvas.drawRoundRect(RectF(36f, 72f, 64f, 80f), 4f, 4f, stroke)
                canvas.drawLine(50f, 60f, 50f, 72f, stroke)
                val moon = AndroidPath().apply {
                    moveTo(57f, 21f)
                    cubicTo(36f, 21f, 26f, 41f, 35f, 56f)
                    cubicTo(42f, 66f, 59f, 65f, 69f, 54f)
                    cubicTo(53f, 55f, 43f, 44f, 46f, 31f)
                    cubicTo(48f, 26f, 52f, 23f, 57f, 21f); close()
                }
                canvas.drawPath(moon, radialFillPaint(42f, 38f, 28f, PastelPalette.Porcelain, PastelPalette.HoneySoft))
                canvas.drawPath(moon, stroke)
                canvas.drawSparkle(67f, 27f, 5.2f, PastelPalette.Honey)
            }
        }
        canvas.restore()
    }
}
