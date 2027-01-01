package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.DashPathEffect
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RadialGradient
import android.graphics.RectF
import android.graphics.Shader
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

internal object PastelPalette {
    val Rose = 0xFFD47A8F.toInt()
    val RoseDeep = 0xFFB0566D.toInt()
    val RoseSoft = 0xFFF7D5DE.toInt()
    val Sage = 0xFF7CA998.toInt()
    val SageDeep = 0xFF4C7D6B.toInt()
    val SageSoft = 0xFFD9EDE4.toInt()
    val Lavender = 0xFF9B8EC4.toInt()
    val LavenderDeep = 0xFF6B5D96.toInt()
    val LavenderSoft = 0xFFE6E0F5.toInt()
    val Honey = 0xFFD9A76A.toInt()
    val HoneyDeep = 0xFFB07D3E.toInt()
    val HoneySoft = 0xFFF7E7CF.toInt()
    val Sky = 0xFF78A6C4.toInt()
    val SkyDeep = 0xFF4D7B9B.toInt()
    val SkySoft = 0xFFDCEBF5.toInt()
    val Peach = 0xFFE39E84.toInt()
    val PeachDeep = 0xFFBA6F55.toInt()
    val Cream = 0xFFFFFBF4.toInt()
    val Porcelain = 0xFFFFFFFF.toInt()
    val Cocoa = 0xFF533F39.toInt()
    val CocoaSoft = 0xFF7A635C.toInt()
    val Champagne = 0xFFEADBC8.toInt()

    fun alpha(color: Int, fraction: Float): Int {
        val a = (fraction.coerceIn(0f, 1f) * 255f).toInt()
        return AndroidColor.argb(
            a,
            AndroidColor.red(color),
            AndroidColor.green(color),
            AndroidColor.blue(color)
        )
    }

    fun blend(colorA: Int, colorB: Int, ratio: Float): Int {
        val t = ratio.coerceIn(0f, 1f)
        val r = (AndroidColor.red(colorA) * (1 - t) + AndroidColor.red(colorB) * t).toInt()
        val g = (AndroidColor.green(colorA) * (1 - t) + AndroidColor.green(colorB) * t).toInt()
        val b = (AndroidColor.blue(colorA) * (1 - t) + AndroidColor.blue(colorB) * t).toInt()
        return AndroidColor.rgb(r, g, b)
    }

    fun secondaryFor(motif: String, accent: Int): Int = when (motif) {
        "heart", "pill", "balance", "apple", "warning", "flame", "stethoscope",
        "thermometer", "ambulance", "droplet_blood", "hospital", "angry",
        "thumbs_down", "broken_heart", "stop_sign", "flag", "home" -> Rose
        "sprout", "lungs", "shield", "bacteria", "arrow_up", "microscope",
        "recovery", "handshake", "thumbs_up", "recycle", "sprout_bloom", "baby" -> Sage
        "brain", "dna", "link", "moon", "hourglass", "atom", "lock", "ear",
        "x_ray", "anxious", "confused", "skull", "merge", "umbrella", "gear" -> Lavender
        "lightbulb", "star", "clock", "sun", "key", "compass", "target", "tooth",
        "bandage", "smile", "scale_ruler", "construction", "stack_coins", "trophy",
        "school", "megaphone", "envelope" -> Honey
        "drop", "flask", "eye", "globe", "chip", "wave", "syringe", "arrow_down",
        "wheelchair", "scalpel", "sad", "rocket", "scissors", "trash", "magnifier",
        "speedometer", "split", "bridge" -> Sky
        "chat", "people", "puzzle", "magnet" -> Peach
        else -> accent
    }
}

internal fun fillPaint(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    this.color = color
    style = Paint.Style.FILL
}

internal fun strokePaint(
    color: Int,
    width: Float,
    dashed: Boolean = false
): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    this.color = color
    style = Paint.Style.STROKE
    strokeWidth = width
    strokeCap = Paint.Cap.ROUND
    strokeJoin = Paint.Join.ROUND
    if (dashed) {
        pathEffect = DashPathEffect(floatArrayOf(3.2f, 4.2f), 0f)
    }
}

internal fun radialFillPaint(
    cx: Float,
    cy: Float,
    radius: Float,
    innerColor: Int,
    outerColor: Int
): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
    style = Paint.Style.FILL
    shader = RadialGradient(cx, cy, radius.coerceAtLeast(1f), innerColor, outerColor, Shader.TileMode.CLAMP)
}

/** Draws a delicate 4-point editorial sparkle star centered at (cx, cy). */
internal fun AndroidCanvas.drawSparkle(cx: Float, cy: Float, r: Float, color: Int) {
    val inner = r * 0.28f
    val p = AndroidPath().apply {
        moveTo(cx, cy - r)
        quadTo(cx + inner * 0.45f, cy - inner * 0.45f, cx + r, cy)
        quadTo(cx + inner * 0.45f, cy + inner * 0.45f, cx, cy + r)
        quadTo(cx - inner * 0.45f, cy + inner * 0.45f, cx - r, cy)
        quadTo(cx - inner * 0.45f, cy - inner * 0.45f, cx, cy - r)
        close()
    }
    drawPath(p, fillPaint(color))
}

/** Draws a tiny botanical leaf pair accent for organic editorial warmth. */
internal fun AndroidCanvas.drawMiniLeaf(
    x: Float,
    y: Float,
    angleDeg: Float,
    scale: Float,
    fillColor: Int,
    outlineColor: Int
) {
    save()
    translate(x, y)
    rotate(angleDeg)
    scale(scale, scale)
    val leaf = AndroidPath().apply {
        moveTo(0f, 0f)
        cubicTo(-6f, -5f, -5f, -13f, 0f, -17f)
        cubicTo(5f, -13f, 6f, -5f, 0f, 0f)
        close()
    }
    drawPath(leaf, fillPaint(fillColor))
    drawPath(leaf, strokePaint(outlineColor, 1.4f))
    drawLine(0f, -1f, 0f, -12f, strokePaint(PastelPalette.alpha(outlineColor, 0.55f), 0.9f))
    restore()
}

/** Soft contact shadow beneath every motif so vector illustrations feel grounded & dimensional. */
internal fun AndroidCanvas.drawContactShadow(cy: Float = 80f, rx: Float = 24f, ry: Float = 4.2f) {
    drawOval(
        RectF(50f - rx, cy - ry, 50f + rx, cy + ry),
        fillPaint(PastelPalette.alpha(PastelPalette.Cocoa, 0.10f))
    )
    drawOval(
        RectF(50f - rx * 0.62f, cy - ry * 0.6f, 50f + rx * 0.62f, cy + ry * 0.6f),
        fillPaint(PastelPalette.alpha(PastelPalette.Cocoa, 0.08f))
    )
}

/** Layered pastel medallion frame with radial wash, dashed halo, sparkles & subtle botanical flourish. */
internal fun AndroidCanvas.drawEditorialBackdrop(
    accent: Int,
    secondary: Int,
    seed: Int
) {
    val s = kotlin.math.abs(seed)
    val tintOuter = PastelPalette.alpha(secondary, 0.18f)
    val tintInner = PastelPalette.alpha(PastelPalette.Porcelain, 0.92f)

    // Base radial vanilla-pastel glow
    drawCircle(50f, 50f, 45f, radialFillPaint(42f, 38f, 48f, tintInner, tintOuter))

    // Soft overlapping organic pastel blobs
    val blobAngle = (s % 6) * 60f
    save()
    rotate(blobAngle, 50f, 50f)
    drawOval(RectF(14f, 16f, 62f, 56f), fillPaint(PastelPalette.alpha(accent, 0.09f)))
    drawOval(RectF(42f, 44f, 84f, 82f), fillPaint(PastelPalette.alpha(secondary, 0.11f)))
    restore()

    // Crisp outer delicate frame + dashed inner orbit ring
    drawCircle(50f, 50f, 44f, strokePaint(PastelPalette.alpha(secondary, 0.28f), 1.0f))
    save()
    rotate((s % 12) * 15f, 50f, 50f)
    drawCircle(50f, 50f, 39.5f, strokePaint(PastelPalette.alpha(accent, 0.30f), 0.9f, dashed = true))
    restore()

    // Gloss crescent top-left highlight
    val gloss = AndroidPath().apply {
        addArc(RectF(11f, 11f, 89f, 89f), 205f, 55f)
    }
    drawPath(gloss, strokePaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.72f), 2.4f))

    // Seed-varied editorial sparkles & tiny pollen dots
    val sx1 = 17f + (s % 5) * 1.4f
    val sy1 = 22f + ((s / 3) % 4) * 1.3f
    val sx2 = 82f - ((s / 2) % 4) * 1.2f
    val sy2 = 25f + (s % 4) * 1.8f
    drawSparkle(sx1, sy1, 4.4f, PastelPalette.alpha(PastelPalette.Honey, 0.85f))
    drawSparkle(sx2, sy2, 3.2f, PastelPalette.alpha(PastelPalette.Rose, 0.72f))
    drawCircle(20f + (s % 3) * 1.5f, 76f - (s % 3), 1.9f, fillPaint(PastelPalette.alpha(PastelPalette.Sage, 0.65f)))
    drawCircle(81f - (s % 3), 73f + (s % 2) * 1.6f, 2.2f, fillPaint(PastelPalette.alpha(PastelPalette.Lavender, 0.55f)))
    drawCircle(50f + ((s % 5) - 2) * 6f, 13f, 1.4f, fillPaint(PastelPalette.alpha(secondary, 0.55f)))

    // Subtle botanical corner leaves on alternating seeds
    if (s % 2 == 0) {
        drawMiniLeaf(15f, 67f, -48f, 0.52f, PastelPalette.alpha(PastelPalette.Sage, 0.35f), PastelPalette.alpha(PastelPalette.SageDeep, 0.5f))
    } else {
        drawMiniLeaf(85f, 65f, 46f, 0.48f, PastelPalette.alpha(PastelPalette.Rose, 0.28f), PastelPalette.alpha(PastelPalette.RoseDeep, 0.45f))
    }
}

/** Regular polygon helper for hexagonal cells, nuts, badges, etc. */
internal fun regularPolygonPath(cx: Float, cy: Float, r: Float, sides: Int, startDeg: Float = -90f): AndroidPath {
    val p = AndroidPath()
    for (i in 0 until sides) {
        val ang = (startDeg + i * (360f / sides)) * PI / 180.0
        val x = cx + (cos(ang) * r).toFloat()
        val y = cy + (sin(ang) * r).toFloat()
        if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
    }
    p.close()
    return p
}
