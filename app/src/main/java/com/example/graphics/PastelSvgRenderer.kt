package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.nativeCanvas
import com.example.data.model.VocabLevel
import com.example.ui.theme.levelBadgeColors
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/**
 * Unified Minimalist Pastel SVG Vector Renderer.
 * Draws crisp vector illustrations directly onto both Jetpack Compose Canvas
 * and Android PdfDocument Canvas so exported PDFs remain 100% vector-sharp.
 */
object PastelSvgRenderer {

    private fun adjustAlpha(color: Int, alphaFraction: Float): Int {
        val a = (alphaFraction.coerceIn(0f, 1f) * 255).toInt()
        return AndroidColor.argb(
            a,
            AndroidColor.red(color),
            AndroidColor.green(color),
            AndroidColor.blue(color)
        )
    }

    private fun strokePaint(color: Int, width: Float): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.STROKE
        strokeWidth = width
        strokeCap = Paint.Cap.ROUND
        strokeJoin = Paint.Join.ROUND
    }

    private fun fillPaint(color: Int): Paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        this.color = color
        style = Paint.Style.FILL
    }

    /** Generates conceptual pastel SVG vector drawing onto any Android Canvas inside [bounds]. */
    fun drawOnAndroidCanvas(
        canvas: AndroidCanvas,
        motif: String,
        level: VocabLevel,
        bounds: RectF,
        seed: Int = 0
    ) {
        val accent = levelBadgeColors(level).hexAccent
        val rose = 0xFFD47A8F.toInt()
        val sage = 0xFF7CA998.toInt()
        val lavender = 0xFF9B8EC4.toInt()
        val honey = 0xFFD9A76A.toInt()
        val cream = 0xFFFFFBF4.toInt()
        val cocoa = 0xFF5A4640.toInt()
        val secondary = when (motif) {
            "heart", "pill", "balance" -> rose
            "sprout", "lungs", "shield" -> sage
            "brain", "dna", "link" -> lavender
            "lightbulb", "star", "clock" -> honey
            else -> accent
        }

        val size = minOf(bounds.width(), bounds.height())
        val scale = size / 100f
        val ox = bounds.left + (bounds.width() - size) / 2f
        val oy = bounds.top + (bounds.height() - size) / 2f

        canvas.save()
        canvas.translate(ox, oy)
        canvas.scale(scale, scale)

        // Soft organic pastel halo background (common minimalist editorial style)
        canvas.drawCircle(50f, 50f, 44f, fillPaint(adjustAlpha(accent, 0.14f)))
        canvas.drawCircle(36f, 34f, 18f, fillPaint(adjustAlpha(0xFFFFFFFF.toInt(), 0.55f)))
        canvas.drawCircle(68f, 68f, 12f, fillPaint(adjustAlpha(secondary, 0.14f)))

        // Tiny delicate sparkle dots
        val dotOffset = (seed % 7).toFloat()
        canvas.drawCircle(19f + dotOffset * 0.6f, 24f, 2.2f, fillPaint(adjustAlpha(honey, 0.65f)))
        canvas.drawCircle(81f, 28f + dotOffset * 0.5f, 1.8f, fillPaint(adjustAlpha(rose, 0.6f)))
        canvas.drawCircle(24f, 78f, 1.6f, fillPaint(adjustAlpha(sage, 0.65f)))

        val stroke = strokePaint(cocoa, 2.4f)
        val accentStroke = strokePaint(accent, 2.2f)

        when (motif) {
            "heart" -> {
                val p = AndroidPath().apply {
                    moveTo(50f, 72f)
                    cubicTo(22f, 55f, 20f, 31f, 35f, 29f)
                    cubicTo(43f, 28f, 48f, 34f, 50f, 39f)
                    cubicTo(52f, 34f, 57f, 28f, 65f, 29f)
                    cubicTo(80f, 31f, 78f, 55f, 50f, 72f)
                    close()
                }
                canvas.drawPath(p, fillPaint(adjustAlpha(rose, 0.35f)))
                canvas.drawPath(p, stroke)
                // Gentle pulse line inside heart
                val ecg = AndroidPath().apply {
                    moveTo(31f, 50f)
                    lineTo(42f, 50f)
                    lineTo(46f, 41f)
                    lineTo(52f, 59f)
                    lineTo(56f, 47f)
                    lineTo(60f, 50f)
                    lineTo(69f, 50f)
                }
                canvas.drawPath(ecg, strokePaint(0xFFB55D73.toInt(), 2.3f))
            }
            "brain" -> {
                canvas.drawOval(RectF(26f, 28f, 52f, 70f), fillPaint(adjustAlpha(lavender, 0.32f)))
                canvas.drawOval(RectF(48f, 28f, 74f, 70f), fillPaint(adjustAlpha(rose, 0.25f)))
                canvas.drawOval(RectF(26f, 28f, 52f, 70f), stroke)
                canvas.drawOval(RectF(48f, 28f, 74f, 70f), stroke)
                val curveL = AndroidPath().apply {
                    moveTo(33f, 43f); cubicTo(40f, 39f, 44f, 46f, 39f, 52f)
                    moveTo(35f, 58f); cubicTo(41f, 56f, 44f, 61f, 40f, 64f)
                }
                val curveR = AndroidPath().apply {
                    moveTo(67f, 43f); cubicTo(60f, 39f, 56f, 46f, 61f, 52f)
                    moveTo(65f, 58f); cubicTo(59f, 56f, 56f, 61f, 60f, 64f)
                }
                canvas.drawPath(curveL, accentStroke)
                canvas.drawPath(curveR, accentStroke)
                canvas.drawCircle(50f, 24f, 3.2f, fillPaint(honey))
            }
            "drop" -> {
                val drop = AndroidPath().apply {
                    moveTo(50f, 21f)
                    cubicTo(50f, 21f, 72f, 47f, 72f, 60f)
                    cubicTo(72f, 73f, 62f, 80f, 50f, 80f)
                    cubicTo(38f, 80f, 28f, 73f, 28f, 60f)
                    cubicTo(28f, 47f, 50f, 21f, 50f, 21f)
                    close()
                }
                canvas.drawPath(drop, fillPaint(adjustAlpha(0xFF7EAAC4.toInt(), 0.35f)))
                canvas.drawPath(drop, stroke)
                // Inner glossy ripple arc
                val shine = AndroidPath().apply {
                    moveTo(39f, 57f)
                    cubicTo(39f, 64f, 43f, 69f, 48f, 70f)
                }
                canvas.drawPath(shine, strokePaint(cream, 3.2f))
                canvas.drawCircle(59f, 54f, 3f, fillPaint(adjustAlpha(cream, 0.75f)))
            }
            "lungs" -> {
                val left = AndroidPath().apply {
                    moveTo(46f, 35f); cubicTo(32f, 33f, 24f, 46f, 25f, 64f)
                    cubicTo(26f, 73f, 37f, 74f, 45f, 68f); lineTo(46f, 35f); close()
                }
                val right = AndroidPath().apply {
                    moveTo(54f, 35f); cubicTo(68f, 33f, 76f, 46f, 75f, 64f)
                    cubicTo(74f, 73f, 63f, 74f, 55f, 68f); lineTo(54f, 35f); close()
                }
                canvas.drawPath(left, fillPaint(adjustAlpha(sage, 0.34f)))
                canvas.drawPath(right, fillPaint(adjustAlpha(sage, 0.34f)))
                canvas.drawPath(left, stroke)
                canvas.drawPath(right, stroke)
                canvas.drawLine(50f, 21f, 50f, 43f, stroke)
                canvas.drawLine(50f, 43f, 39f, 51f, accentStroke)
                canvas.drawLine(50f, 43f, 61f, 51f, accentStroke)
            }
            "dna" -> {
                val strandA = AndroidPath()
                val strandB = AndroidPath()
                for (i in 0..24) {
                    val t = i / 24f
                    val y = 20f + t * 60f
                    val xA = 50f + sin(t * 2f * PI.toFloat()) * 16f
                    val xB = 50f - sin(t * 2f * PI.toFloat()) * 16f
                    if (i == 0) { strandA.moveTo(xA, y); strandB.moveTo(xB, y) }
                    else { strandA.lineTo(xA, y); strandB.lineTo(xB, y) }
                    if (i % 4 == 2) {
                        canvas.drawLine(xA, y, xB, y, strokePaint(adjustAlpha(honey, 0.8f), 2.2f))
                        canvas.drawCircle(xA, y, 2.5f, fillPaint(rose))
                        canvas.drawCircle(xB, y, 2.5f, fillPaint(sage))
                    }
                }
                canvas.drawPath(strandA, strokePaint(lavender, 2.8f))
                canvas.drawPath(strandB, strokePaint(cocoa, 2.4f))
            }
            "pill" -> {
                canvas.save()
                canvas.rotate(-35f, 50f, 50f)
                val rect = RectF(27f, 39f, 73f, 61f)
                canvas.drawRoundRect(rect, 11f, 11f, fillPaint(cream))
                canvas.save()
                canvas.clipRect(27f, 39f, 50f, 61f)
                canvas.drawRoundRect(rect, 11f, 11f, fillPaint(adjustAlpha(rose, 0.45f)))
                canvas.restore()
                canvas.drawRoundRect(rect, 11f, 11f, stroke)
                canvas.drawLine(50f, 39f, 50f, 61f, stroke)
                canvas.drawLine(34f, 45f, 44f, 45f, strokePaint(cream, 2.2f))
                canvas.restore()
                canvas.drawCircle(72f, 31f, 4f, fillPaint(adjustAlpha(sage, 0.55f)))
            }
            "shield" -> {
                val p = AndroidPath().apply {
                    moveTo(50f, 20f)
                    lineTo(74f, 30f)
                    cubicTo(74f, 55f, 64f, 71f, 50f, 80f)
                    cubicTo(36f, 71f, 26f, 55f, 26f, 30f)
                    close()
                }
                canvas.drawPath(p, fillPaint(adjustAlpha(sage, 0.30f)))
                canvas.drawPath(p, stroke)
                val check = AndroidPath().apply {
                    moveTo(39f, 49f); lineTo(47f, 57f); lineTo(62f, 41f)
                }
                canvas.drawPath(check, strokePaint(0xFF4F7C6B.toInt(), 3.2f))
            }
            "cell" -> {
                canvas.drawCircle(50f, 50f, 26f, fillPaint(adjustAlpha(lavender, 0.25f)))
                canvas.drawCircle(50f, 50f, 26f, stroke)
                canvas.drawCircle(46f, 48f, 10f, fillPaint(adjustAlpha(rose, 0.40f)))
                canvas.drawCircle(46f, 48f, 10f, accentStroke)
                canvas.drawCircle(63f, 39f, 3.8f, fillPaint(sage))
                canvas.drawCircle(62f, 60f, 3.2f, fillPaint(honey))
                canvas.drawCircle(35f, 62f, 2.5f, fillPaint(lavender))
            }
            "clock" -> {
                canvas.drawCircle(50f, 51f, 25f, fillPaint(cream))
                canvas.drawCircle(50f, 51f, 25f, stroke)
                canvas.drawArc(RectF(32f, 33f, 68f, 69f), -90f, 130f, false, strokePaint(adjustAlpha(honey, 0.65f), 5f))
                canvas.drawLine(50f, 51f, 50f, 36f, stroke)
                canvas.drawLine(50f, 51f, 61f, 56f, strokePaint(rose, 2.8f))
                canvas.drawCircle(50f, 51f, 2.8f, fillPaint(cocoa))
                canvas.drawLine(43f, 22f, 57f, 22f, stroke)
            }
            "sprout" -> {
                canvas.drawLine(50f, 77f, 50f, 42f, strokePaint(0xFF4F7C6B.toInt(), 2.8f))
                val leafL = AndroidPath().apply {
                    moveTo(50f, 55f); cubicTo(32f, 56f, 24f, 42f, 29f, 32f)
                    cubicTo(42f, 32f, 50f, 43f, 50f, 55f); close()
                }
                val leafR = AndroidPath().apply {
                    moveTo(50f, 48f); cubicTo(66f, 48f, 75f, 35f, 71f, 25f)
                    cubicTo(58f, 26f, 50f, 37f, 50f, 48f); close()
                }
                canvas.drawPath(leafL, fillPaint(adjustAlpha(sage, 0.45f)))
                canvas.drawPath(leafR, fillPaint(adjustAlpha(sage, 0.30f)))
                canvas.drawPath(leafL, stroke)
                canvas.drawPath(leafR, stroke)
                // Ground pebble
                canvas.drawRoundRect(RectF(34f, 74f, 66f, 80f), 3f, 3f, fillPaint(adjustAlpha(honey, 0.45f)))
            }
            "chart" -> {
                canvas.drawRoundRect(RectF(26f, 54f, 37f, 74f), 4f, 4f, fillPaint(adjustAlpha(sage, 0.42f)))
                canvas.drawRoundRect(RectF(44f, 42f, 55f, 74f), 4f, 4f, fillPaint(adjustAlpha(honey, 0.45f)))
                canvas.drawRoundRect(RectF(62f, 28f, 73f, 74f), 4f, 4f, fillPaint(adjustAlpha(rose, 0.45f)))
                canvas.drawLine(22f, 74f, 78f, 74f, stroke)
                val trend = AndroidPath().apply {
                    moveTo(28f, 49f); lineTo(47f, 35f); lineTo(67f, 23f)
                }
                canvas.drawPath(trend, strokePaint(0xFFB55D73.toInt(), 2.6f))
                canvas.drawCircle(67f, 23f, 3.2f, fillPaint(rose))
            }
            "link" -> {
                canvas.save()
                canvas.rotate(-35f, 50f, 50f)
                canvas.drawRoundRect(RectF(24f, 40f, 54f, 60f), 10f, 10f, fillPaint(adjustAlpha(lavender, 0.25f)))
                canvas.drawRoundRect(RectF(46f, 40f, 76f, 60f), 10f, 10f, fillPaint(adjustAlpha(rose, 0.25f)))
                canvas.drawRoundRect(RectF(24f, 40f, 54f, 60f), 10f, 10f, strokePaint(lavender, 3.4f))
                canvas.drawRoundRect(RectF(46f, 40f, 76f, 60f), 10f, 10f, strokePaint(rose, 3.4f))
                canvas.restore()
            }
            "balance" -> {
                canvas.drawLine(50f, 25f, 50f, 75f, stroke)
                canvas.drawLine(36f, 75f, 64f, 75f, stroke)
                canvas.drawLine(26f, 36f, 74f, 32f, stroke)
                canvas.drawLine(28f, 36f, 22f, 54f, accentStroke)
                canvas.drawLine(28f, 36f, 34f, 54f, accentStroke)
                canvas.drawArc(RectF(19f, 50f, 37f, 62f), 0f, 180f, true, fillPaint(adjustAlpha(sage, 0.42f)))
                canvas.drawArc(RectF(19f, 50f, 37f, 62f), 0f, 180f, false, stroke)
                canvas.drawLine(72f, 32f, 66f, 50f, accentStroke)
                canvas.drawLine(72f, 32f, 78f, 50f, accentStroke)
                canvas.drawArc(RectF(63f, 46f, 81f, 58f), 0f, 180f, true, fillPaint(adjustAlpha(rose, 0.42f)))
                canvas.drawArc(RectF(63f, 46f, 81f, 58f), 0f, 180f, false, stroke)
                canvas.drawCircle(50f, 25f, 4f, fillPaint(honey))
            }
            "wave" -> {
                for (row in 0..2) {
                    val baseY = 36f + row * 14f
                    val col = listOf(rose, lavender, sage)[row]
                    val wp = AndroidPath().apply {
                        moveTo(20f, baseY)
                        cubicTo(34f, baseY - 12f, 44f, baseY + 12f, 56f, baseY)
                        cubicTo(66f, baseY - 10f, 73f, baseY + 8f, 80f, baseY)
                    }
                    canvas.drawPath(wp, strokePaint(col, 4.2f))
                    canvas.drawPath(wp, strokePaint(adjustAlpha(cocoa, 0.45f), 1.2f))
                }
            }
            "book" -> {
                val leftPage = AndroidPath().apply {
                    moveTo(50f, 34f); cubicTo(39f, 28f, 26f, 30f, 21f, 35f)
                    lineTo(21f, 69f); cubicTo(29f, 64f, 40f, 65f, 50f, 71f); close()
                }
                val rightPage = AndroidPath().apply {
                    moveTo(50f, 34f); cubicTo(61f, 28f, 74f, 30f, 79f, 35f)
                    lineTo(79f, 69f); cubicTo(71f, 64f, 60f, 65f, 50f, 71f); close()
                }
                canvas.drawPath(leftPage, fillPaint(cream))
                canvas.drawPath(rightPage, fillPaint(cream))
                canvas.drawPath(leftPage, stroke)
                canvas.drawPath(rightPage, stroke)
                // Dusty rose ribbon bookmark
                val ribbon = AndroidPath().apply {
                    moveTo(58f, 31f); lineTo(63f, 31f); lineTo(63f, 60f)
                    lineTo(60.5f, 56f); lineTo(58f, 60f); close()
                }
                canvas.drawPath(ribbon, fillPaint(rose))
                canvas.drawLine(28f, 45f, 43f, 45f, accentStroke)
                canvas.drawLine(28f, 53f, 41f, 53f, strokePaint(adjustAlpha(sage, 0.7f), 2.2f))
            }
            "compass" -> {
                canvas.drawCircle(50f, 50f, 25f, fillPaint(cream))
                canvas.drawCircle(50f, 50f, 25f, stroke)
                val needleN = AndroidPath().apply {
                    moveTo(50f, 31f); lineTo(56f, 50f); lineTo(44f, 50f); close()
                }
                val needleS = AndroidPath().apply {
                    moveTo(50f, 69f); lineTo(56f, 50f); lineTo(44f, 50f); close()
                }
                canvas.drawPath(needleN, fillPaint(rose))
                canvas.drawPath(needleS, fillPaint(adjustAlpha(sage, 0.65f)))
                canvas.drawPath(needleN, strokePaint(cocoa, 1.8f))
                canvas.drawCircle(50f, 50f, 3f, fillPaint(cream))
            }
            "layers" -> {
                val colors = listOf(lavender, sage, rose)
                for (i in 0..2) {
                    val cy = 62f - i * 13f
                    val p = AndroidPath().apply {
                        moveTo(50f, cy - 11f); lineTo(76f, cy); lineTo(50f, cy + 11f); lineTo(24f, cy); close()
                    }
                    canvas.drawPath(p, fillPaint(adjustAlpha(colors[i], 0.42f)))
                    canvas.drawPath(p, stroke)
                }
            }
            "lightbulb" -> {
                canvas.drawCircle(50f, 43f, 18f, fillPaint(adjustAlpha(honey, 0.38f)))
                canvas.drawCircle(50f, 43f, 18f, stroke)
                canvas.drawRoundRect(RectF(42f, 59f, 58f, 70f), 4f, 4f, fillPaint(adjustAlpha(sage, 0.35f)))
                canvas.drawRoundRect(RectF(42f, 59f, 58f, 70f), 4f, 4f, stroke)
                canvas.drawLine(44f, 74f, 56f, 74f, stroke)
                // Gentle light rays
                for (ang in listOf(-140, -110, -70, -40, 0, 180)) {
                    val rad = ang * PI / 180.0
                    val x1 = 50f + (cos(rad) * 23.0).toFloat()
                    val y1 = 43f + (sin(rad) * 23.0).toFloat()
                    val x2 = 50f + (cos(rad) * 29.0).toFloat()
                    val y2 = 43f + (sin(rad) * 29.0).toFloat()
                    canvas.drawLine(x1, y1, x2, y2, strokePaint(honey, 2.2f))
                }
            }
            else -> { // Delicate 5-petal vanilla blossom star
                for (k in 0 until 5) {
                    val ang = (k * 72 - 90) * PI / 180.0
                    val px = 50f + (cos(ang) * 16.0).toFloat()
                    val py = 50f + (sin(ang) * 16.0).toFloat()
                    canvas.drawCircle(px, py, 11f, fillPaint(adjustAlpha(accent, 0.32f)))
                    canvas.drawCircle(px, py, 11f, strokePaint(adjustAlpha(cocoa, 0.65f), 1.8f))
                }
                canvas.drawCircle(50f, 50f, 8f, fillPaint(adjustAlpha(honey, 0.72f)))
                canvas.drawCircle(50f, 50f, 8f, strokePaint(cocoa, 1.8f))
            }
        }

        canvas.restore()
    }
}

@Composable
fun PastelWordSvg(
    motif: String,
    level: VocabLevel,
    seed: Int = 0,
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val bounds = RectF(0f, 0f, size.width, size.height)
        PastelSvgRenderer.drawOnAndroidCanvas(
            canvas = drawContext.canvas.nativeCanvas,
            motif = motif,
            level = level,
            bounds = bounds,
            seed = seed
        )
    }
}
