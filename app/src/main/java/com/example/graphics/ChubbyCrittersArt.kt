package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Path as AndroidPath
import android.graphics.RectF

/**
 * Eight adorable, chubby, roly-poly pastel vector critters that visit corners of VanilVazhe.
 * Drawn directly on Android Canvas using the app's unified PastelPalette so they stay
 * razor-sharp, soft, translucent, and seamlessly integrated with the vanilla aesthetic.
 */
enum class ChubbyCritter(
    val persianName: String,
    val greetings: List<String>,
    val accentHex: Int
) {
    LIZARD(
        persianName = "لیزارد تپلی",
        greetings = listOf("هورا، عالی پیش میری!", "یکم دیگه، تو می‌تونی!", "این لغت خیلی باحاله!", "من مراقبتما!"),
        accentHex = PastelPalette.Sage
    ),
    CHICK(
        persianName = "جوجه تپلی",
        greetings = listOf("جیک‌جیک! آفرین!", "چه باهوشی!", "یه مرور کوچولو دیگه؟", "بوس به همتت!"),
        accentHex = PastelPalette.Honey
    ),
    CAT(
        persianName = "گربه تپلی",
        greetings = listOf("میو! خسته نباشی", "بیا بغلم استراحت کن", "افتخار می‌کنم بهت!", "اینجوری ادامه بده"),
        accentHex = PastelPalette.Peach
    ),
    PANDA(
        persianName = "پاندای تپلی",
        greetings = listOf("آروم و قشنگ یاد بگیر", "یه لیوان آب بخور!", "خیلی خوبی تو!", "همه رو حفظ میشی"),
        accentHex = PastelPalette.Lavender
    ),
    BUNNY(
        persianName = "خرگوش تپلی",
        greetings = listOf("هیپ‌هیپ! ادامه بده!", "لغت امروزو دیدی؟", "پر انرژی باش!", "دلگرمم با تو"),
        accentHex = PastelPalette.Rose
    ),
    FROG(
        persianName = "قورباغه تپلی",
        greetings = listOf("قورقور! خیلی خفنی!", "یه نفس عمیق بکش", "ذهنت چقدر قویه!", "شاد بمون همیشه"),
        accentHex = PastelPalette.SageDeep
    ),
    HAMSTER(
        persianName = "همستر تپلی",
        greetings = listOf("دونه دونه جمعش کن!", "ذخیره لغتت عالیه!", "لپم پُره از تحسین!", "یکم لبخند بزن"),
        accentHex = PastelPalette.HoneyDeep
    ),
    PENGUIN(
        persianName = "پنگوئن تپلی",
        greetings = listOf("تلو‌تلو اومدم بگم آفرین!", "سردت نشه، ادامه بده!", "مثل برف تمیز یاد بگیر", "خیلی دوستت دارم"),
        accentHex = PastelPalette.Sky
    )
}

object ChubbyCritterRenderer {

    /**
     * Draws [critter] inside [bounds] (virtual 100x100 viewport).
     * @param blinkProgress 0f = eyes open, 1f = eyes happily closed/blinking
     * @param breathe 0f..1f gentle squishy breathing wave
     * @param isHappy true when user just tapped the critter (turns eyes into happy arcs + extra blush)
     * @param tailWag -1f..1f subtle organic wagging angle
     */
    fun draw(
        canvas: AndroidCanvas,
        critter: ChubbyCritter,
        bounds: RectF,
        blinkProgress: Float = 0f,
        breathe: Float = 0.5f,
        isHappy: Boolean = false,
        tailWag: Float = 0f,
        accessoryId: String? = null
    ) {
        val size = minOf(bounds.width(), bounds.height())
        val scale = size / 100f
        val ox = bounds.left + (bounds.width() - size) / 2f
        val oy = bounds.top + (bounds.height() - size) / 2f

        val stroke = strokePaint(PastelPalette.Cocoa, 2.25f)
        val thin = strokePaint(PastelPalette.CocoaSoft, 1.45f)

        canvas.save()
        canvas.translate(ox, oy)
        canvas.scale(scale, scale)

        // Ground contact shadow
        canvas.drawContactShadow(cy = 87f, rx = 28f, ry = 5.2f)

        // Gentle roly-poly squish & stretch anchored at bottom center
        val sy = 1f + (breathe - 0.5f) * 0.055f + if (isHappy) 0.04f else 0f
        val sx = 1f - (breathe - 0.5f) * 0.045f - if (isHappy) 0.02f else 0f
        canvas.scale(sx, sy, 50f, 86f)

        when (critter) {
            ChubbyCritter.LIZARD -> drawChubbyLizard(canvas, stroke, thin, blinkProgress, isHappy, tailWag)
            ChubbyCritter.CHICK -> drawChubbyChick(canvas, stroke, blinkProgress, isHappy, tailWag)
            ChubbyCritter.CAT -> drawChubbyCat(canvas, stroke, thin, blinkProgress, isHappy, tailWag)
            ChubbyCritter.PANDA -> drawChubbyPanda(canvas, stroke, blinkProgress, isHappy, tailWag)
            ChubbyCritter.BUNNY -> drawChubbyBunny(canvas, stroke, blinkProgress, isHappy, tailWag)
            ChubbyCritter.FROG -> drawChubbyFrog(canvas, stroke, blinkProgress, isHappy, tailWag)
            ChubbyCritter.HAMSTER -> drawChubbyHamster(canvas, stroke, blinkProgress, isHappy, tailWag)
            ChubbyCritter.PENGUIN -> drawChubbyPenguin(canvas, stroke, blinkProgress, isHappy, tailWag)
        }

        // Layer equipped wearable accessory seamlessly over the critter!
        CritterAccessoriesArt.drawAccessoryOnCritter(canvas, accessoryId, critter)

        // Tiny floating happy sparkles around the critter when tapped
        if (isHappy) {
            canvas.drawSparkle(20f, 22f, 5.2f, PastelPalette.Honey)
            canvas.drawSparkle(82f, 19f, 4.4f, PastelPalette.Rose)
            canvas.drawMiniHeart(80f, 34f, 4.2f, PastelPalette.Rose)
        }

        canvas.restore()
    }

    private fun AndroidCanvas.drawKawaiiEyes(
        lx: Float, rx: Float, y: Float,
        radius: Float,
        blink: Float,
        happy: Boolean
    ) {
        if (happy || blink > 0.65f) {
            val arcP = strokePaint(PastelPalette.Cocoa, 2.5f)
            drawArc(RectF(lx - radius * 1.1f, y - radius * 0.6f, lx + radius * 1.1f, y + radius * 1.1f), 200f, 140f, false, arcP)
            drawArc(RectF(rx - radius * 1.1f, y - radius * 0.6f, rx + radius * 1.1f, y + radius * 1.1f), 200f, 140f, false, arcP)
        } else {
            val eyeH = radius * (1f - blink * 0.7f).coerceAtLeast(0.25f)
            drawOval(RectF(lx - radius, y - eyeH, lx + radius, y + eyeH), fillPaint(PastelPalette.Cocoa))
            drawOval(RectF(rx - radius, y - eyeH, rx + radius, y + eyeH), fillPaint(PastelPalette.Cocoa))
            if (blink < 0.35f) {
                val hl = radius * 0.38f
                drawCircle(lx - radius * 0.3f, y - eyeH * 0.3f, hl, fillPaint(PastelPalette.Porcelain))
                drawCircle(rx - radius * 0.3f, y - eyeH * 0.3f, hl, fillPaint(PastelPalette.Porcelain))
                drawCircle(lx + radius * 0.32f, y + eyeH * 0.35f, hl * 0.52f, fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.85f)))
                drawCircle(rx + radius * 0.32f, y + eyeH * 0.35f, hl * 0.52f, fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.85f)))
            }
        }
    }

    private fun AndroidCanvas.drawBlush(lx: Float, rx: Float, y: Float, rxSize: Float = 6.2f, rySize: Float = 3.6f, strong: Boolean = false) {
        val alpha = if (strong) 0.72f else 0.50f
        val p = fillPaint(PastelPalette.alpha(PastelPalette.Rose, alpha))
        drawOval(RectF(lx - rxSize, y - rySize, lx + rxSize, y + rySize), p)
        drawOval(RectF(rx - rxSize, y - rySize, rx + rxSize, y + rySize), p)
    }

    private fun AndroidCanvas.drawMiniHeart(cx: Float, cy: Float, s: Float, color: Int) {
        val p = AndroidPath().apply {
            moveTo(cx, cy + s * 0.9f)
            cubicTo(cx - s * 1.4f, cy, cx - s * 1.3f, cy - s * 1.1f, cx, cy - s * 0.35f)
            cubicTo(cx + s * 1.3f, cy - s * 1.1f, cx + s * 1.4f, cy, cx, cy + s * 0.9f)
            close()
        }
        drawPath(p, fillPaint(color))
    }

    // 1. Chubby Lizard (لیزارد تپلی)
    private fun drawChubbyLizard(
        c: AndroidCanvas,
        stroke: android.graphics.Paint,
        thin: android.graphics.Paint,
        blink: Float,
        happy: Boolean,
        wag: Float
    ) {
        // Plump curly mint tail wagging playfully behind
        c.save()
        c.rotate(wag * 9f, 70f, 70f)
        val tail = AndroidPath().apply {
            moveTo(64f, 66f)
            cubicTo(86f, 68f, 92f, 50f, 82f, 43f)
            cubicTo(76f, 39f, 73f, 47f, 78f, 51f)
            cubicTo(83f, 55f, 77f, 76f, 60f, 78f)
            close()
        }
        c.drawPath(tail, radialFillPaint(78f, 56f, 22f, PastelPalette.SageSoft, PastelPalette.Sage))
        c.drawPath(tail, stroke)
        c.restore()

        // Cute tiny dorsal bumps along top-right head/back
        for ((bx, by, r) in listOf(Triple(38f, 27f, 4.2f), Triple(49f, 25f, 4.8f), Triple(60f, 28f, 4.0f))) {
            c.drawCircle(bx, by, r, fillPaint(PastelPalette.HoneySoft))
            c.drawCircle(bx, by, r, strokePaint(PastelPalette.SageDeep, 1.3f))
        }

        // Ultra-chubby rounded body/head silhouette
        val body = AndroidPath().apply {
            moveTo(50f, 26f)
            cubicTo(27f, 26f, 17f, 43f, 19f, 62f)
            cubicTo(21f, 79f, 33f, 86f, 50f, 86f)
            cubicTo(67f, 86f, 79f, 79f, 81f, 62f)
            cubicTo(83f, 43f, 73f, 26f, 50f, 26f)
            close()
        }
        c.drawPath(body, radialFillPaint(42f, 42f, 42f, PastelPalette.SageSoft, PastelPalette.Sage))
        c.save()
        c.clipPath(body)
        // Soft creamy chubby belly
        c.drawOval(RectF(28f, 58f, 72f, 92f), fillPaint(PastelPalette.Cream))
        // Cute pastel gecko freckles/spots
        c.drawCircle(27f, 46f, 4.2f, fillPaint(PastelPalette.alpha(PastelPalette.SageDeep, 0.25f)))
        c.drawCircle(73f, 48f, 4.8f, fillPaint(PastelPalette.alpha(PastelPalette.SageDeep, 0.22f)))
        c.drawCircle(31f, 34f, 3.0f, fillPaint(PastelPalette.alpha(PastelPalette.HoneySoft, 0.65f)))
        c.drawCircle(68f, 36f, 2.8f, fillPaint(PastelPalette.alpha(PastelPalette.HoneySoft, 0.65f)))
        c.restore()
        c.drawPath(body, stroke)

        // Little chubby gecko paws gripping bottom
        for (px in listOf(34f, 66f)) {
            c.drawOval(RectF(px - 7f, 78f, px + 7f, 87f), fillPaint(PastelPalette.SageSoft))
            c.drawOval(RectF(px - 7f, 78f, px + 7f, 87f), stroke)
            c.drawLine(px - 2f, 82f, px - 2f, 86f, thin)
            c.drawLine(px + 2f, 82f, px + 2f, 86f, thin)
        }

        // Cute shiny side-front gecko eyes & wide happy grin
        c.drawKawaiiEyes(35f, 65f, 49f, 5.2f, blink, happy)
        c.drawBlush(29f, 71f, 58f, 6.5f, 3.8f, happy)
        // Nostrils + sweet wide smile
        c.drawCircle(46f, 55f, 1.3f, fillPaint(PastelPalette.SageDeep))
        c.drawCircle(54f, 55f, 1.3f, fillPaint(PastelPalette.SageDeep))
        val smile = AndroidPath().apply {
            moveTo(41f, 60f); quadTo(50f, 68f, 59f, 60f)
        }
        c.drawPath(smile, strokePaint(PastelPalette.Cocoa, 2.0f))
        // Tiny pink blep tongue when happy!
        if (happy) {
            c.drawArc(RectF(47f, 63f, 53f, 70f), 0f, 180f, true, fillPaint(PastelPalette.Rose))
            c.drawArc(RectF(47f, 63f, 53f, 70f), 0f, 180f, true, thin)
        }
    }

    // 2. Chubby Chick (جوجه تپلی)
    private fun drawChubbyChick(
        c: AndroidCanvas,
        stroke: android.graphics.Paint,
        blink: Float,
        happy: Boolean,
        wag: Float
    ) {
        // Tiny fluffy crest feathers on head
        val tuft = AndroidPath().apply {
            moveTo(47f, 26f); cubicTo(43f, 15f, 52f, 14f, 51f, 24f)
            cubicTo(55f, 16f, 62f, 19f, 55f, 27f); close()
        }
        c.drawPath(tuft, fillPaint(PastelPalette.HoneySoft))
        c.drawPath(tuft, stroke)

        // Stubby fluttering side wings
        c.save()
        c.rotate(wag * 10f, 24f, 58f)
        c.drawOval(RectF(12f, 50f, 29f, 69f), fillPaint(PastelPalette.HoneySoft))
        c.drawOval(RectF(12f, 50f, 29f, 69f), stroke)
        c.restore()
        c.save()
        c.rotate(-wag * 10f, 76f, 58f)
        c.drawOval(RectF(71f, 50f, 88f, 69f), fillPaint(PastelPalette.HoneySoft))
        c.drawOval(RectF(71f, 50f, 88f, 69f), stroke)
        c.restore()

        // Super round egg-shaped buttercup body
        val body = RectF(19f, 24f, 81f, 85f)
        c.drawOval(body, radialFillPaint(42f, 38f, 40f, PastelPalette.Cream, PastelPalette.HoneySoft))
        c.save()
        val clip = AndroidPath().apply { addOval(body, AndroidPath.Direction.CW) }
        c.clipPath(clip)
        c.drawOval(RectF(27f, 57f, 73f, 92f), fillPaint(PastelPalette.Porcelain))
        c.restore()
        c.drawOval(body, stroke)

        // Little peach feet peeking out
        for (fx in listOf(38f, 62f)) {
            c.drawOval(RectF(fx - 7f, 80f, fx + 7f, 88f), fillPaint(PastelPalette.Peach))
            c.drawOval(RectF(fx - 7f, 80f, fx + 7f, 88f), stroke)
        }

        // Cute eyes, rosy blush, plump orange beak
        c.drawKawaiiEyes(37f, 63f, 50f, 4.8f, blink, happy)
        c.drawBlush(29f, 71f, 57f, 6.2f, 3.6f, happy)
        val beak = AndroidPath().apply {
            moveTo(43f, 54f); quadTo(50f, 50f, 57f, 54f)
            quadTo(50f, 63f, 43f, 54f); close()
        }
        c.drawPath(beak, fillPaint(PastelPalette.Peach))
        c.drawPath(beak, strokePaint(PastelPalette.Cocoa, 1.9f))
    }

    // 3. Chubby Cat (گربه تپلی)
    private fun drawChubbyCat(
        c: AndroidCanvas,
        stroke: android.graphics.Paint,
        thin: android.graphics.Paint,
        blink: Float,
        happy: Boolean,
        wag: Float
    ) {
        // Fluffy curling tail swaying behind
        c.save()
        c.rotate(wag * 11f, 71f, 72f)
        val tail = AndroidPath().apply {
            moveTo(69f, 73f)
            cubicTo(89f, 73f, 92f, 46f, 80f, 44f)
            cubicTo(74f, 43f, 72f, 51f, 77f, 54f)
            cubicTo(81f, 56f, 78f, 66f, 66f, 66f)
            close()
        }
        c.drawPath(tail, fillPaint(PastelPalette.Peach))
        c.drawPath(tail, stroke)
        c.restore()

        // Cute pointed cat ears
        val earL = AndroidPath().apply {
            moveTo(25f, 41f); lineTo(24f, 20f); lineTo(42f, 30f); close()
        }
        val earR = AndroidPath().apply {
            moveTo(75f, 41f); lineTo(76f, 20f); lineTo(58f, 30f); close()
        }
        c.drawPath(earL, fillPaint(PastelPalette.Cream))
        c.drawPath(earR, fillPaint(PastelPalette.Cream))
        c.drawPath(earL, stroke)
        c.drawPath(earR, stroke)
        val innerL = AndroidPath().apply {
            moveTo(28f, 38f); lineTo(27.5f, 25f); lineTo(38f, 31f); close()
        }
        val innerR = AndroidPath().apply {
            moveTo(72f, 38f); lineTo(72.5f, 25f); lineTo(62f, 31f); close()
        }
        c.drawPath(innerL, fillPaint(PastelPalette.RoseSoft))
        c.drawPath(innerR, fillPaint(PastelPalette.RoseSoft))

        // Ultra-chubby mochi loaf body
        val body = RectF(18f, 27f, 82f, 86f)
        c.drawOval(body, radialFillPaint(42f, 40f, 42f, PastelPalette.Porcelain, PastelPalette.Cream))
        c.save()
        val clip = AndroidPath().apply { addOval(body, AndroidPath.Direction.CW) }
        c.clipPath(clip)
        // Soft peach calico patch + forehead stripes
        c.drawCircle(73f, 36f, 18f, fillPaint(PastelPalette.alpha(PastelPalette.Peach, 0.52f)))
        c.drawCircle(25f, 68f, 14f, fillPaint(PastelPalette.alpha(PastelPalette.HoneySoft, 0.65f)))
        c.drawLine(45f, 27f, 46f, 35f, strokePaint(PastelPalette.PeachDeep, 2.2f))
        c.drawLine(50f, 26f, 50f, 37f, strokePaint(PastelPalette.PeachDeep, 2.2f))
        c.drawLine(55f, 27f, 54f, 35f, strokePaint(PastelPalette.PeachDeep, 2.2f))
        c.restore()
        c.drawOval(body, stroke)

        // Cute paws resting in front
        for (px in listOf(36f, 64f)) {
            c.drawOval(RectF(px - 7.5f, 77f, px + 7.5f, 87f), fillPaint(PastelPalette.Porcelain))
            c.drawOval(RectF(px - 7.5f, 77f, px + 7.5f, 87f), stroke)
        }

        // Whiskers, shiny eyes, button nose, "w" smile
        c.drawKawaiiEyes(37f, 63f, 52f, 4.7f, blink, happy)
        c.drawBlush(28f, 72f, 59f, 6.0f, 3.4f, happy)
        c.drawOval(RectF(47.2f, 55.5f, 52.8f, 59.5f), fillPaint(PastelPalette.Rose))
        val wMouth = AndroidPath().apply {
            moveTo(43f, 61.5f); quadTo(46.5f, 66f, 50f, 61.5f)
            quadTo(53.5f, 66f, 57f, 61.5f)
        }
        c.drawPath(wMouth, strokePaint(PastelPalette.Cocoa, 1.9f))
        c.drawLine(14f, 55f, 25f, 56f, thin)
        c.drawLine(15f, 61f, 25f, 60f, thin)
        c.drawLine(86f, 55f, 75f, 56f, thin)
        c.drawLine(85f, 61f, 75f, 60f, thin)
    }

    // 4. Chubby Panda (پاندای تپلی)
    private fun drawChubbyPanda(
        c: AndroidCanvas,
        stroke: android.graphics.Paint,
        blink: Float,
        happy: Boolean,
        wag: Float
    ) {
        // Round dark cocoa ears
        for (ex in listOf(28f, 72f)) {
            c.drawCircle(ex, 29f, 11.5f, fillPaint(PastelPalette.Cocoa))
            c.drawCircle(ex, 29f, 11.5f, stroke)
            c.drawCircle(ex, 30f, 5.2f, fillPaint(PastelPalette.alpha(PastelPalette.RoseSoft, 0.55f)))
        }

        // Marshmallow chubby panda body
        val body = RectF(18f, 25f, 82f, 86f)
        c.drawOval(body, radialFillPaint(42f, 38f, 44f, PastelPalette.Porcelain, PastelPalette.Cream))
        c.save()
        val clip = AndroidPath().apply { addOval(body, AndroidPath.Direction.CW) }
        c.clipPath(clip)
        // Cute soft cocoa belly band / shoulders
        c.drawOval(RectF(12f, 68f, 88f, 102f), fillPaint(PastelPalette.alpha(PastelPalette.Cocoa, 0.14f)))
        c.restore()
        c.drawOval(body, stroke)

        // Tilted cute panda eye patches
        c.save()
        c.rotate(-18f, 36f, 51f)
        c.drawOval(RectF(27f, 42f, 45f, 60f), fillPaint(PastelPalette.Cocoa))
        c.restore()
        c.save()
        c.rotate(18f, 64f, 51f)
        c.drawOval(RectF(55f, 42f, 73f, 60f), fillPaint(PastelPalette.Cocoa))
        c.restore()

        // Bright white kawaii sparkle eyes inside dark patches
        if (happy || blink > 0.65f) {
            val arcP = strokePaint(PastelPalette.Porcelain, 2.3f)
            c.drawArc(RectF(32f, 48f, 41f, 55f), 200f, 140f, false, arcP)
            c.drawArc(RectF(59f, 48f, 68f, 55f), 200f, 140f, false, arcP)
        } else {
            val r = 4.2f * (1f - blink * 0.65f)
            c.drawCircle(36.5f, 50.5f, r, fillPaint(PastelPalette.Porcelain))
            c.drawCircle(63.5f, 50.5f, r, fillPaint(PastelPalette.Porcelain))
            c.drawCircle(36.8f, 50.8f, r * 0.6f, fillPaint(PastelPalette.Cocoa))
            c.drawCircle(63.2f, 50.8f, r * 0.6f, fillPaint(PastelPalette.Cocoa))
            c.drawCircle(35.3f, 49.3f, r * 0.28f, fillPaint(PastelPalette.Porcelain))
            c.drawCircle(61.7f, 49.3f, r * 0.28f, fillPaint(PastelPalette.Porcelain))
        }

        // Cute button nose, blush & happy mouth
        c.drawBlush(25f, 75f, 60f, 5.8f, 3.2f, happy)
        c.drawOval(RectF(46f, 56f, 54f, 61f), fillPaint(PastelPalette.Cocoa))
        val smile = AndroidPath().apply {
            moveTo(45f, 64f); quadTo(50f, 69f, 55f, 64f)
        }
        c.drawPath(smile, strokePaint(PastelPalette.Cocoa, 1.9f))

        // Chubby cocoa paws + tiny swaying bamboo leaf!
        c.save()
        c.rotate(wag * 8f, 72f, 74f)
        c.drawMiniLeaf(77f, 72f, 28f, 0.9f, PastelPalette.SageSoft, PastelPalette.SageDeep)
        c.restore()
        for (px in listOf(34f, 66f)) {
            c.drawOval(RectF(px - 8f, 75f, px + 8f, 86f), fillPaint(PastelPalette.Cocoa))
            c.drawOval(RectF(px - 8f, 75f, px + 8f, 86f), stroke)
        }
    }

    // 5. Chubby Bunny (خرگوش تپلی)
    private fun drawChubbyBunny(
        c: AndroidCanvas,
        stroke: android.graphics.Paint,
        blink: Float,
        happy: Boolean,
        wag: Float
    ) {
        // Left upright tall ear
        c.save()
        c.rotate(-10f + wag * 6f, 36f, 34f)
        c.drawOval(RectF(27f, 7f, 44f, 42f), fillPaint(PastelPalette.Porcelain))
        c.drawOval(RectF(31f, 12f, 40f, 36f), fillPaint(PastelPalette.RoseSoft))
        c.drawOval(RectF(27f, 7f, 44f, 42f), stroke)
        c.restore()

        // Right playfully flopped ear
        c.save()
        c.rotate(18f - wag * 7f, 64f, 34f)
        c.drawOval(RectF(56f, 10f, 73f, 44f), fillPaint(PastelPalette.Porcelain))
        c.drawOval(RectF(60f, 15f, 69f, 38f), fillPaint(PastelPalette.RoseSoft))
        c.drawOval(RectF(56f, 10f, 73f, 44f), stroke)
        c.restore()

        // Fluffy squishy bunny body
        val body = RectF(19f, 30f, 81f, 86f)
        c.drawOval(body, radialFillPaint(42f, 44f, 40f, PastelPalette.Porcelain, PastelPalette.RoseSoft))
        c.drawOval(body, stroke)

        // Cute paws
        for (px in listOf(36f, 64f)) {
            c.drawOval(RectF(px - 7f, 78f, px + 7f, 87f), fillPaint(PastelPalette.Porcelain))
            c.drawOval(RectF(px - 7f, 78f, px + 7f, 87f), stroke)
        }

        c.drawKawaiiEyes(37f, 63f, 54f, 4.6f, blink, happy)
        c.drawBlush(28f, 72f, 61f, 6.2f, 3.6f, happy)
        // Tiny pink bunny nose & Y smile
        c.drawOval(RectF(47.2f, 57.5f, 52.8f, 61.5f), fillPaint(PastelPalette.Rose))
        val smile = AndroidPath().apply {
            moveTo(50f, 61.5f); lineTo(50f, 64.5f)
            moveTo(45f, 65f); quadTo(50f, 69f, 55f, 65f)
        }
        c.drawPath(smile, strokePaint(PastelPalette.Cocoa, 1.8f))
    }

    // 6. Chubby Frog (قورباغه تپلی)
    private fun drawChubbyFrog(
        c: AndroidCanvas,
        stroke: android.graphics.Paint,
        blink: Float,
        happy: Boolean,
        wag: Float
    ) {
        // Bulging eye domes sitting atop plump head
        c.drawCircle(32f, 33f, 12.5f, fillPaint(PastelPalette.SageSoft))
        c.drawCircle(68f, 33f, 12.5f, fillPaint(PastelPalette.SageSoft))
        c.drawCircle(32f, 33f, 12.5f, stroke)
        c.drawCircle(68f, 33f, 12.5f, stroke)

        // Plump round green body
        val body = RectF(17f, 31f, 83f, 86f)
        c.drawOval(body, radialFillPaint(42f, 42f, 42f, PastelPalette.SageSoft, PastelPalette.Sage))
        c.save()
        val clip = AndroidPath().apply { addOval(body, AndroidPath.Direction.CW) }
        c.clipPath(clip)
        c.drawOval(RectF(27f, 58f, 73f, 94f), fillPaint(PastelPalette.Cream))
        c.restore()
        c.drawOval(body, stroke)

        // Tiny sprout leaf hat!
        c.save()
        c.rotate(wag * 8f, 50f, 30f)
        c.drawMiniLeaf(50f, 31f, -18f, 0.8f, PastelPalette.SageSoft, PastelPalette.SageDeep)
        c.restore()

        // Cute eyes up on domes, wide sweet smile
        c.drawKawaiiEyes(32f, 68f, 33f, 4.9f, blink, happy)
        c.drawBlush(28f, 72f, 55f, 6.8f, 3.8f, happy)
        val smile = AndroidPath().apply {
            moveTo(41f, 57f); quadTo(50f, 65f, 59f, 57f)
        }
        c.drawPath(smile, strokePaint(PastelPalette.Cocoa, 2.0f))

        for (px in listOf(34f, 66f)) {
            c.drawOval(RectF(px - 7f, 79f, px + 7f, 87f), fillPaint(PastelPalette.SageSoft))
            c.drawOval(RectF(px - 7f, 79f, px + 7f, 87f), stroke)
        }
    }

    // 7. Chubby Hamster (همستر تپلی)
    private fun drawChubbyHamster(
        c: AndroidCanvas,
        stroke: android.graphics.Paint,
        blink: Float,
        happy: Boolean,
        wag: Float
    ) {
        // Tiny rounded ears
        for (ex in listOf(28f, 72f)) {
            c.drawCircle(ex, 30f, 9.5f, fillPaint(PastelPalette.Honey))
            c.drawCircle(ex, 30f, 9.5f, stroke)
            c.drawCircle(ex, 30.5f, 5f, fillPaint(PastelPalette.RoseSoft))
        }

        // Extra-chubby pear/cheeky hamster body
        val body = AndroidPath().apply {
            moveTo(50f, 25f)
            cubicTo(29f, 25f, 16f, 44f, 15f, 62f)
            cubicTo(14f, 79f, 29f, 86f, 50f, 86f)
            cubicTo(71f, 86f, 86f, 79f, 85f, 62f)
            cubicTo(84f, 44f, 71f, 25f, 50f, 25f)
            close()
        }
        c.drawPath(body, radialFillPaint(42f, 40f, 42f, PastelPalette.HoneySoft, PastelPalette.Honey))
        c.save()
        c.clipPath(body)
        // Cream heart-ish face + belly patch
        c.drawOval(RectF(22f, 46f, 78f, 94f), fillPaint(PastelPalette.Cream))
        c.restore()
        c.drawPath(body, stroke)

        c.drawKawaiiEyes(37f, 63f, 48f, 4.7f, blink, happy)
        c.drawBlush(25f, 75f, 58f, 8.2f, 4.8f, happy)
        c.drawOval(RectF(47f, 53f, 53f, 57f), fillPaint(PastelPalette.Rose))

        // Tiny paws hugging a golden sunflower seed/heart
        c.save()
        c.rotate(wag * 6f, 50f, 72f)
        c.drawMiniHeart(50f, 71f, 6.2f, PastelPalette.Rose)
        c.restore()
        c.drawOval(RectF(36f, 67f, 47f, 77f), fillPaint(PastelPalette.Cream))
        c.drawOval(RectF(53f, 67f, 64f, 77f), fillPaint(PastelPalette.Cream))
        c.drawOval(RectF(36f, 67f, 47f, 77f), stroke)
        c.drawOval(RectF(53f, 67f, 64f, 77f), stroke)
    }

    // 8. Chubby Penguin (پنگوئن تپلی)
    private fun drawChubbyPenguin(
        c: AndroidCanvas,
        stroke: android.graphics.Paint,
        blink: Float,
        happy: Boolean,
        wag: Float
    ) {
        // Flippers wiggling gently
        c.save()
        c.rotate(wag * 12f, 22f, 56f)
        c.drawOval(RectF(10f, 49f, 28f, 71f), fillPaint(PastelPalette.SkyDeep))
        c.drawOval(RectF(10f, 49f, 28f, 71f), stroke)
        c.restore()
        c.save()
        c.rotate(-wag * 12f, 78f, 56f)
        c.drawOval(RectF(72f, 49f, 90f, 71f), fillPaint(PastelPalette.SkyDeep))
        c.drawOval(RectF(72f, 49f, 90f, 71f), stroke)
        c.restore()

        // Roly-poly sky-blue baby penguin body
        val body = RectF(19f, 24f, 81f, 86f)
        c.drawOval(body, radialFillPaint(42f, 38f, 42f, PastelPalette.Sky, PastelPalette.SkyDeep))
        c.save()
        val clip = AndroidPath().apply { addOval(body, AndroidPath.Direction.CW) }
        c.clipPath(clip)
        // Creamy snowy heart face + belly patch
        c.drawCircle(40f, 47f, 15.5f, fillPaint(PastelPalette.Porcelain))
        c.drawCircle(60f, 47f, 15.5f, fillPaint(PastelPalette.Porcelain))
        c.drawOval(RectF(25f, 48f, 75f, 94f), fillPaint(PastelPalette.Porcelain))
        c.restore()
        c.drawOval(body, stroke)

        // Cute cozy pastel rose scarf ribbon across tummy
        c.drawRoundRect(RectF(26f, 65f, 74f, 72f), 4f, 4f, fillPaint(PastelPalette.RoseSoft))
        c.drawRoundRect(RectF(26f, 65f, 74f, 72f), 4f, 4f, strokePaint(PastelPalette.RoseDeep, 1.5f))

        // Tiny orange waddle feet
        for (fx in listOf(38f, 62f)) {
            c.drawOval(RectF(fx - 7f, 80f, fx + 7f, 88f), fillPaint(PastelPalette.Honey))
            c.drawOval(RectF(fx - 7f, 80f, fx + 7f, 88f), stroke)
        }

        c.drawKawaiiEyes(38f, 62f, 48f, 4.6f, blink, happy)
        c.drawBlush(30f, 70f, 55f, 5.8f, 3.2f, happy)
        val beak = AndroidPath().apply {
            moveTo(44f, 52f); quadTo(50f, 49f, 56f, 52f)
            quadTo(50f, 60f, 44f, 52f); close()
        }
        c.drawPath(beak, fillPaint(PastelPalette.Honey))
        c.drawPath(beak, strokePaint(PastelPalette.Cocoa, 1.8f))
    }
}
