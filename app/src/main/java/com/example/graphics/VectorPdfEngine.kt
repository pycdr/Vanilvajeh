package com.example.graphics

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import android.net.Uri
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.model.VocabWord
import com.example.ui.theme.levelBadgeColors
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

data class PdfExportOptions(
    val title: String = "دفترچه لغات وانیل‌واژه",
    val subtitle: String = "خروجی وکتوری با تصویرسازی مفهومی و توضیحات فارسی",
    val includeSvg: Boolean = true,
    val includeExtraExamples: Boolean = true,
    val includeSynonyms: Boolean = true,
    val includeMorphology: Boolean = true,
    val includeExplanation: Boolean = true
)

/**
 * Real Vector PDF Exporter powered by Android PdfDocument.
 * Renders selectable Persian (RTL) and English/IPA (LTR) typography plus crisp vector SVG motifs.
 */
class VectorPdfEngine(private val context: Context) {

    private val pageWidth = 595   // A4 portrait points (72 dpi)
    private val pageHeight = 842
    private val marginX = 32f
    private val contentWidth = pageWidth - marginX * 2f

    private val vazirTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.vazirmatn) ?: Typeface.DEFAULT
    private val playfairTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.playfair_display) ?: Typeface.SERIF
    private val jakartaTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.plus_jakarta_sans) ?: Typeface.SANS_SERIF
    private val ipaTypeface: Typeface =
        ResourcesCompat.getFont(context, R.font.noto_sans) ?: Typeface.SANS_SERIF

    private val bgVanilla = 0xFFFFFBF4.toInt()
    private val cardWhite = 0xFFFFFFFF.toInt()
    private val cardBorder = 0xFFEFE3D2.toInt()
    private val cocoaInk = 0xFF3E302B.toInt()
    private val taupeMuted = 0xFF7D6A63.toInt()
    private val dustyRose = 0xFFD47A8F.toInt()
    private val blushMist = 0xFFFCEAEF.toInt()
    private val sageDeep = 0xFF4F7C6B.toInt()
    private val lavenderDeep = 0xFF6B5D96.toInt()

    suspend fun exportToCacheFile(
        words: List<VocabWord>,
        options: PdfExportOptions,
        fileName: String = "vanilvazhe_export.pdf",
        onProgress: (Float) -> Unit = {}
    ): File = withContext(Dispatchers.IO) {
        val dir = File(context.cacheDir, "exports").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { fos ->
            writePdf(words, options, fos, onProgress)
        }
        file
    }

    suspend fun exportToUri(
        uri: Uri,
        words: List<VocabWord>,
        options: PdfExportOptions,
        onProgress: (Float) -> Unit = {}
    ) = withContext(Dispatchers.IO) {
        context.contentResolver.openOutputStream(uri)?.use { out ->
            writePdf(words, options, out, onProgress)
        } ?: error("امکان نوشتن در مسیر انتخاب‌شده وجود ندارد.")
    }

    private fun writePdf(
        words: List<VocabWord>,
        options: PdfExportOptions,
        outputStream: java.io.OutputStream,
        onProgress: (Float) -> Unit
    ) {
        val document = PdfDocument()
        try {
            var pageNum = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
            var canvas = page.canvas
            drawPageBackground(canvas, pageNum, options)
            var cursorY = 104f

            words.forEachIndexed { index, word ->
                val neededHeight = measureCardHeight(word, options)
                if (cursorY + neededHeight > pageHeight - 44f && cursorY > 110f) {
                    document.finishPage(page)
                    pageNum++
                    page = document.startPage(PdfDocument.PageInfo.Builder(pageWidth, pageHeight, pageNum).create())
                    canvas = page.canvas
                    drawPageBackground(canvas, pageNum, options)
                    cursorY = 76f
                }

                drawWordCard(canvas, word, cursorY, neededHeight, options, index)
                cursorY += neededHeight + 14f
                onProgress((index + 1).toFloat() / words.size.coerceAtLeast(1))
            }

            document.finishPage(page)
            document.writeTo(outputStream)
        } finally {
            document.close()
        }
    }

    private fun drawPageBackground(canvas: Canvas, pageNum: Int, options: PdfExportOptions) {
        canvas.drawColor(bgVanilla)
        // Subtle decorative corner circle flourish
        val decoPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x22D47A8F
            style = Paint.Style.FILL
        }
        canvas.drawCircle(pageWidth - 26f, 24f, 44f, decoPaint)
        canvas.drawCircle(32f, pageHeight - 20f, 34f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = 0x1F7CA998
        })

        if (pageNum == 1) {
            val titlePaint = textPaint(vazirTypeface, 17f, cocoaInk, bold = true)
            drawTextBlock(canvas, options.title, marginX, 26f, contentWidth, titlePaint, Layout.Alignment.ALIGN_OPPOSITE)
            val subPaint = textPaint(vazirTypeface, 9.5f, taupeMuted)
            drawTextBlock(canvas, options.subtitle, marginX, 54f, contentWidth, subPaint, Layout.Alignment.ALIGN_OPPOSITE)
            // Blush divider bar
            canvas.drawRoundRect(
                RectF(marginX, 80f, pageWidth - marginX, 83f),
                2f, 2f,
                Paint(Paint.ANTI_ALIAS_FLAG).apply { color = dustyRose }
            )
        } else {
            val headerPaint = textPaint(vazirTypeface, 9f, taupeMuted)
            drawTextBlock(canvas, options.title, marginX, 34f, contentWidth, headerPaint, Layout.Alignment.ALIGN_OPPOSITE)
            canvas.drawLine(marginX, 54f, pageWidth - marginX, 54f, Paint().apply {
                color = cardBorder; strokeWidth = 1f
            })
        }

        val footerPaint = textPaint(vazirTypeface, 8.5f, taupeMuted)
        drawTextBlock(canvas, "صفحه $pageNum • وانیل‌واژه (نسخه وکتوری)", marginX, pageHeight - 28f, contentWidth, footerPaint, Layout.Alignment.ALIGN_CENTER)
    }

    private fun textPaint(tf: Typeface, size: Float, color: Int, bold: Boolean = false): TextPaint =
        TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = if (bold) Typeface.create(tf, Typeface.BOLD) else tf
            textSize = size
            this.color = color
        }

    private fun makeLayout(
        text: String,
        paint: TextPaint,
        width: Float,
        align: Layout.Alignment
    ): StaticLayout = StaticLayout.Builder.obtain(
        text,
        0,
        text.length,
        paint,
        width.toInt().coerceAtLeast(40)
    )
        .setAlignment(align)
        .setLineSpacing(2.5f, 1.05f)
        .setIncludePad(false)
        .build()

    private fun drawTextBlock(
        canvas: Canvas,
        text: String,
        x: Float,
        y: Float,
        width: Float,
        paint: TextPaint,
        align: Layout.Alignment
    ): Float {
        if (text.isBlank()) return 0f
        val layout = makeLayout(text, paint, width, align)
        canvas.save()
        canvas.translate(x, y)
        layout.draw(canvas)
        canvas.restore()
        return layout.height.toFloat()
    }

    private fun measureCardHeight(word: VocabWord, options: PdfExportOptions): Float {
        val innerW = contentWidth - 28f
        val headerTextW = if (options.includeSvg) innerW - 76f else innerW
        var h = 14f // top pad
        h += 62f.coerceAtLeast(
            makeLayout(word.meanings.joinToString(" • "), textPaint(vazirTypeface, 9.5f, cocoaInk), headerTextW, Layout.Alignment.ALIGN_OPPOSITE).height + 34f
        )
        // Source sentence
        if (word.sourceExample.isNotBlank()) {
            h += 18f + makeLayout(word.sourceExample, textPaint(jakartaTypeface, 8.8f, cocoaInk), innerW - 12f, Layout.Alignment.ALIGN_NORMAL).height
        }
        // Extra 3 examples
        if (options.includeExtraExamples && word.extraExamples.isNotEmpty()) {
            h += 16f
            word.extraExamples.forEach { ex ->
                h += makeLayout("• ${ex.en}", textPaint(jakartaTypeface, 8.3f, cocoaInk), innerW - 8f, Layout.Alignment.ALIGN_NORMAL).height + 2f
                h += makeLayout(ex.fa, textPaint(vazirTypeface, 8f, taupeMuted), innerW - 12f, Layout.Alignment.ALIGN_OPPOSITE).height + 5f
            }
        }
        // Synonyms
        if (options.includeSynonyms && word.synonyms.isNotEmpty()) {
            val synText = word.synonyms.joinToString("  |  ") { "${it.word}: ${it.meaning}" }
            h += 18f + makeLayout(synText, textPaint(vazirTypeface, 8.4f, sageDeep), innerW - 8f, Layout.Alignment.ALIGN_OPPOSITE).height
        }
        // Morphology
        if (options.includeMorphology && word.morphology.isNotEmpty()) {
            val morphText = word.morphology.joinToString("  +  ") { "${it.part} (${it.meaning})" }
            h += 18f + makeLayout(morphText, textPaint(vazirTypeface, 8.4f, lavenderDeep), innerW - 8f, Layout.Alignment.ALIGN_OPPOSITE).height
        }
        // Friendly explanation
        if (options.includeExplanation && word.explanation.isNotBlank()) {
            h += 18f + makeLayout(word.explanation, textPaint(vazirTypeface, 8.5f, cocoaInk), innerW - 12f, Layout.Alignment.ALIGN_OPPOSITE).height
        }
        h += 16f // bottom pad
        return h.coerceAtMost(pageHeight - 130f)
    }

    private fun drawWordCard(
        canvas: Canvas,
        word: VocabWord,
        topY: Float,
        cardHeight: Float,
        options: PdfExportOptions,
        index: Int
    ) {
        val cardRect = RectF(marginX, topY, pageWidth - marginX, topY + cardHeight)
        canvas.drawRoundRect(cardRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply { color = cardWhite })
        canvas.drawRoundRect(cardRect, 14f, 14f, Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = cardBorder; style = Paint.Style.STROKE; strokeWidth = 1.1f
        })

        val badgeColors = levelBadgeColors(word.level)
        // Left pastel accent stripe
        canvas.drawRoundRect(
            RectF(marginX, topY + 12f, marginX + 4f, topY + cardHeight - 12f),
            2f, 2f,
            Paint(Paint.ANTI_ALIAS_FLAG).apply { color = badgeColors.hexAccent }
        )

        val innerLeft = marginX + 14f
        val innerW = contentWidth - 28f
        var y = topY + 12f

        // Vector SVG Pastel Motif on the right side
        if (options.includeSvg) {
            val svgRect = RectF(pageWidth - marginX - 78f, y, pageWidth - marginX - 12f, y + 66f)
            PastelSvgRenderer.drawOnAndroidCanvas(
                canvas = canvas,
                motif = word.svgMotif,
                level = word.level,
                bounds = svgRect,
                seed = index,
                wordKey = word.id,
                wordText = word.word,
                semanticHint = (word.meanings + word.synonyms.map { it.word }).joinToString(" ")
            )
        }

        val headerW = if (options.includeSvg) innerW - 76f else innerW

        // Headword (LTR Playfair)
        drawTextBlock(canvas, word.word, innerLeft, y, headerW, textPaint(playfairTypeface, 16f, cocoaInk, bold = true), Layout.Alignment.ALIGN_NORMAL)
        // Level badge pill
        val badgeText = "${word.level.shortLabel} • ${word.partOfSpeech}"
        val pillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = blushMist }
        canvas.drawRoundRect(RectF(innerLeft, y + 22f, innerLeft + 108f, y + 36f), 7f, 7f, pillPaint)
        drawTextBlock(canvas, badgeText, innerLeft + 4f, y + 24f, 100f, textPaint(vazirTypeface, 7.2f, dustyRose, bold = true), Layout.Alignment.ALIGN_CENTER)

        // IPA right next to pill
        drawTextBlock(canvas, word.ipa, innerLeft + 116f, y + 23f, headerW - 118f, textPaint(ipaTypeface, 9f, taupeMuted), Layout.Alignment.ALIGN_NORMAL)

        y += 42f
        val meanH = drawTextBlock(
            canvas,
            word.meanings.joinToString(" • "),
            innerLeft,
            y,
            headerW,
            textPaint(vazirTypeface, 9.5f, cocoaInk, bold = true),
            Layout.Alignment.ALIGN_OPPOSITE
        )
        y = maxOf(y + meanH + 8f, topY + (if (options.includeSvg) 82f else 56f))

        // Source sentence
        if (word.sourceExample.isNotBlank()) {
            drawTextBlock(canvas, "در منبع (${word.sourceExam}):", innerLeft, y, innerW, textPaint(vazirTypeface, 7.5f, dustyRose, bold = true), Layout.Alignment.ALIGN_OPPOSITE)
            y += 12f
            val sh = drawTextBlock(canvas, word.sourceExample, innerLeft + 6f, y, innerW - 12f, textPaint(jakartaTypeface, 8.6f, cocoaInk), Layout.Alignment.ALIGN_NORMAL)
            y += sh + 8f
        }

        if (options.includeExtraExamples && word.extraExamples.isNotEmpty()) {
            drawTextBlock(canvas, "سه مثال کاربردی دیگر:", innerLeft, y, innerW, textPaint(vazirTypeface, 7.5f, taupeMuted, bold = true), Layout.Alignment.ALIGN_OPPOSITE)
            y += 12f
            word.extraExamples.forEach { ex ->
                val eh = drawTextBlock(canvas, "• ${ex.en}", innerLeft + 4f, y, innerW - 8f, textPaint(jakartaTypeface, 8.1f, cocoaInk), Layout.Alignment.ALIGN_NORMAL)
                y += eh + 1.5f
                val fh = drawTextBlock(canvas, ex.fa, innerLeft + 4f, y, innerW - 12f, textPaint(vazirTypeface, 7.8f, taupeMuted), Layout.Alignment.ALIGN_OPPOSITE)
                y += fh + 4f
            }
            y += 3f
        }

        if (options.includeSynonyms && word.synonyms.isNotEmpty()) {
            val synText = "معادل‌ها: " + word.synonyms.joinToString("  |  ") { "${it.word} (${it.meaning})" }
            val syh = drawTextBlock(canvas, synText, innerLeft + 4f, y, innerW - 8f, textPaint(vazirTypeface, 8f, sageDeep), Layout.Alignment.ALIGN_OPPOSITE)
            y += syh + 6f
        }

        if (options.includeMorphology && word.morphology.isNotEmpty()) {
            val morphText = "ترمینولوژی: " + word.morphology.joinToString("  +  ") { "${it.part} (${it.meaning})" }
            val mh = drawTextBlock(canvas, morphText, innerLeft + 4f, y, innerW - 8f, textPaint(vazirTypeface, 8f, lavenderDeep), Layout.Alignment.ALIGN_OPPOSITE)
            y += mh + 6f
        }

        if (options.includeExplanation && word.explanation.isNotBlank()) {
            drawTextBlock(canvas, "توضیح صمیمانه:", innerLeft, y, innerW, textPaint(vazirTypeface, 7.5f, dustyRose, bold = true), Layout.Alignment.ALIGN_OPPOSITE)
            y += 12f
            drawTextBlock(canvas, word.explanation, innerLeft + 4f, y, innerW - 12f, textPaint(vazirTypeface, 8.2f, cocoaInk), Layout.Alignment.ALIGN_OPPOSITE)
        }
    }
}
