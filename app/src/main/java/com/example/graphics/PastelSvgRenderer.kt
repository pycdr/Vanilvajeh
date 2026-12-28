package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.RectF
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessibilityNew
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.Coronavirus
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.ScatterPlot
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Waves
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.nativeCanvas
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.data.model.VocabLevel
import com.example.ui.theme.levelBadgeColors
import kotlin.math.abs

/**
 * Unified Detailed Pastel Vector Renderer.
 * Draws 46 layered editorial vector illustrations directly onto both Jetpack Compose Canvas
 * and Android PdfDocument Canvas so exported PDFs remain 100% vector-sharp.
 * Optionally layers a frosted corner Material Icon badge on larger Compose cards.
 */
object PastelSvgRenderer {

    /** Generates conceptual pastel vector drawing onto any Android Canvas inside [bounds]. */
    fun drawOnAndroidCanvas(
        canvas: AndroidCanvas,
        motif: String,
        level: VocabLevel,
        bounds: RectF,
        seed: Int = 0
    ) {
        val accent = levelBadgeColors(level).hexAccent
        val secondary = PastelPalette.secondaryFor(motif, accent)

        val size = minOf(bounds.width(), bounds.height())
        val scale = size / 100f
        val ox = bounds.left + (bounds.width() - size) / 2f
        val oy = bounds.top + (bounds.height() - size) / 2f

        canvas.save()
        canvas.translate(ox, oy)
        canvas.scale(scale, scale)

        // 1. Rich editorial layered pastel medallion backdrop
        canvas.drawEditorialBackdrop(accent = accent, secondary = secondary, seed = seed)

        // 2. Subtle organic seed-based tilt (±3°) so repeated motifs still feel hand-crafted
        val tilt = when (motif) {
            "balance", "chart", "arrow_up", "arrow_down", "layers", "hourglass", "warning", "lock", "globe" -> 0f
            else -> ((abs(seed) % 7) - 3) * 1.1f
        }
        canvas.save()
        if (tilt != 0f) {
            canvas.rotate(tilt, 50f, 50f)
        }

        // 3. Dispatch across 14 medical + 32 conceptual layered vector illustrations
        val handledByMedical = PastelMedicalMotifs.draw(canvas, motif, accent)
        if (!handledByMedical) {
            PastelConceptMotifs.draw(canvas, motif, accent)
        }

        canvas.restore()
        canvas.restore()
    }

    /** Maps every vocabulary motif key to an accurate Material Rounded icon. */
    fun motifIcon(motif: String): ImageVector = when (motif) {
        "heart" -> Icons.Rounded.Favorite
        "brain" -> Icons.Rounded.Psychology
        "lungs" -> Icons.Rounded.Air
        "dna" -> Icons.Rounded.Hub
        "pill" -> Icons.Rounded.Medication
        "cell" -> Icons.Rounded.BubbleChart
        "syringe" -> Icons.Rounded.Vaccines
        "stethoscope" -> Icons.Rounded.MedicalServices
        "microscope" -> Icons.Rounded.Biotech
        "eye" -> Icons.Rounded.Visibility
        "ear" -> Icons.Rounded.Hearing
        "bone" -> Icons.Rounded.AccessibilityNew
        "tooth" -> Icons.Rounded.HealthAndSafety
        "bacteria" -> Icons.Rounded.Coronavirus
        "drop" -> Icons.Rounded.WaterDrop
        "sprout" -> Icons.Rounded.Spa
        "apple" -> Icons.Rounded.Eco
        "sun" -> Icons.Rounded.WbSunny
        "moon" -> Icons.Rounded.Bedtime
        "flame" -> Icons.Rounded.LocalFireDepartment
        "flask" -> Icons.Rounded.Science
        "atom" -> Icons.Rounded.ScatterPlot
        "chip" -> Icons.Rounded.Memory
        "chart" -> Icons.Rounded.BarChart
        "magnet" -> Icons.Rounded.AllInclusive
        "puzzle" -> Icons.Rounded.Extension
        "book" -> Icons.Rounded.MenuBook
        "lightbulb" -> Icons.Rounded.Lightbulb
        "chat" -> Icons.Rounded.Forum
        "people" -> Icons.Rounded.Groups
        "globe" -> Icons.Rounded.Public
        "shield" -> Icons.Rounded.Shield
        "balance" -> Icons.Rounded.Balance
        "key" -> Icons.Rounded.Key
        "clock" -> Icons.Rounded.Schedule
        "compass" -> Icons.Rounded.Explore
        "layers" -> Icons.Rounded.Layers
        "link" -> Icons.Rounded.Link
        "wave" -> Icons.Rounded.Waves
        "target" -> Icons.Rounded.GpsFixed
        "arrow_up" -> Icons.Rounded.TrendingUp
        "arrow_down" -> Icons.Rounded.TrendingDown
        "hourglass" -> Icons.Rounded.HourglassTop
        "warning" -> Icons.Rounded.WarningAmber
        "lock" -> Icons.Rounded.Lock
        else -> Icons.Rounded.AutoAwesome
    }

    /** Richer deep tint for the matching icon badge so it stays crisp on porcelain. */
    fun motifIconTint(motif: String, level: VocabLevel): Color {
        val accent = levelBadgeColors(level).hexAccent
        val base = PastelPalette.secondaryFor(motif, accent)
        val deep = PastelPalette.blend(base, PastelPalette.Cocoa, 0.28f)
        return Color(deep)
    }

    /** Set of all 46 supported motif keys for dataset validation. */
    val supportedMotifs: Set<String> = setOf(
        "heart", "brain", "lungs", "dna", "pill", "cell", "syringe", "stethoscope",
        "microscope", "eye", "ear", "bone", "tooth", "bacteria",
        "drop", "sprout", "apple", "sun", "moon", "flame", "flask", "atom", "chip",
        "chart", "magnet", "puzzle", "book", "lightbulb", "chat", "people", "globe",
        "shield", "balance", "key", "clock", "compass", "layers", "link", "wave",
        "target", "arrow_up", "arrow_down", "hourglass", "warning", "lock", "star"
    )
}

@Composable
fun PastelWordSvg(
    motif: String,
    level: VocabLevel,
    seed: Int = 0,
    modifier: Modifier = Modifier,
    showIconBadge: Boolean = false
) {
    BoxWithConstraints(
        modifier = modifier,
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val bounds = RectF(0f, 0f, size.width, size.height)
            PastelSvgRenderer.drawOnAndroidCanvas(
                canvas = drawContext.canvas.nativeCanvas,
                motif = motif,
                level = level,
                bounds = bounds,
                seed = seed
            )
        }
        if (showIconBadge && minOf(maxWidth, maxHeight) >= 72.dp) {
            val badgeSize = (minOf(maxWidth, maxHeight) * 0.26f).coerceIn(24.dp, 34.dp)
            val iconSize = badgeSize * 0.58f
            val tint = PastelSvgRenderer.motifIconTint(motif, level)
            val borderTint = tint.copy(alpha = 0.28f)
            Surface(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(2.dp)
                    .size(badgeSize),
                shape = CircleShape,
                color = Color(0xF5FFFBF4),
                border = BorderStroke(1.dp, borderTint),
                shadowElevation = 2.dp
            ) {
                Icon(
                    imageVector = PastelSvgRenderer.motifIcon(motif),
                    contentDescription = null,
                    tint = tint,
                    modifier = Modifier
                        .padding((badgeSize - iconSize) / 2f)
                        .fillMaxSize()
                )
            }
        }
    }
}
