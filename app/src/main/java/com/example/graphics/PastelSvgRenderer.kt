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
import androidx.compose.material.icons.rounded.Accessible
import androidx.compose.material.icons.rounded.Air
import androidx.compose.material.icons.rounded.AllInclusive
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Balance
import androidx.compose.material.icons.rounded.BarChart
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Biotech
import androidx.compose.material.icons.rounded.Bloodtype
import androidx.compose.material.icons.rounded.BubbleChart
import androidx.compose.material.icons.rounded.CallMerge
import androidx.compose.material.icons.rounded.CallSplit
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.ChildCare
import androidx.compose.material.icons.rounded.Construction
import androidx.compose.material.icons.rounded.ContentCut
import androidx.compose.material.icons.rounded.Coronavirus
import androidx.compose.material.icons.rounded.Dangerous
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Eco
import androidx.compose.material.icons.rounded.Emergency
import androidx.compose.material.icons.rounded.EmojiEvents
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.Extension
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.GpsFixed
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Handshake
import androidx.compose.material.icons.rounded.Healing
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Hearing
import androidx.compose.material.icons.rounded.HeartBroken
import androidx.compose.material.icons.rounded.HelpOutline
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.HourglassTop
import androidx.compose.material.icons.rounded.Hub
import androidx.compose.material.icons.rounded.Key
import androidx.compose.material.icons.rounded.Layers
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.LocalFireDepartment
import androidx.compose.material.icons.rounded.LocalFlorist
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MailOutline
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Medication
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.MonitorHeart
import androidx.compose.material.icons.rounded.MoodBad
import androidx.compose.material.icons.rounded.PanTool
import androidx.compose.material.icons.rounded.Psychology
import androidx.compose.material.icons.rounded.PsychologyAlt
import androidx.compose.material.icons.rounded.Public
import androidx.compose.material.icons.rounded.Recycling
import androidx.compose.material.icons.rounded.RocketLaunch
import androidx.compose.material.icons.rounded.Route
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.ScatterPlot
import androidx.compose.material.icons.rounded.Schedule
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Science
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.SentimentDissatisfied
import androidx.compose.material.icons.rounded.SentimentSatisfiedAlt
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Spa
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Straighten
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.ThumbDown
import androidx.compose.material.icons.rounded.ThumbUp
import androidx.compose.material.icons.rounded.TrendingDown
import androidx.compose.material.icons.rounded.TrendingUp
import androidx.compose.material.icons.rounded.Umbrella
import androidx.compose.material.icons.rounded.Vaccines
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolunteerActivism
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
 * Draws 88 layered editorial vector illustrations directly onto both Jetpack Compose Canvas
 * and Android PdfDocument Canvas so exported PDFs remain 100% vector-sharp.
 * Optionally layers a frosted corner Material Icon badge on larger Compose cards.
 */
object PastelSvgRenderer {

    /** Generates a mathematically unique, meaning-aware pastel vector illustration onto any Android Canvas inside [bounds]. */
    fun drawOnAndroidCanvas(
        canvas: AndroidCanvas,
        motif: String,
        level: VocabLevel,
        bounds: RectF,
        seed: Int = 0,
        wordKey: String = "",
        wordText: String = "",
        semanticHint: String = "",
        showUniqueCharms: Boolean = true
    ) {
        val baseAccent = levelBadgeColors(level).hexAccent
        val effectiveKey = wordKey.ifBlank {
            if (wordText.isNotBlank()) wordText else "$motif#$seed"
        }
        val sig = PastelUniqueArtEngine.buildSignature(
            wordKey = effectiveKey,
            wordText = wordText,
            primaryMotif = motif,
            baseAccent = baseAccent,
            semanticHint = semanticHint
        )

        val size = minOf(bounds.width(), bounds.height())
        val scale = size / 100f
        val ox = bounds.left + (bounds.width() - size) / 2f
        val oy = bounds.top + (bounds.height() - size) / 2f

        canvas.save()
        canvas.translate(ox, oy)
        canvas.scale(scale, scale)

        // 1. Word-unique frame silhouette, bespoke pastel duotone wash, pattern & pedestal
        PastelUniqueArtEngine.drawBackdrop(canvas, sig)

        // 2. Primary motif rendered cleanly with unique micro-scale & organic tilt
        canvas.save()
        canvas.translate(50f, 50f)
        if (sig.rotationDeg != 0f) {
            canvas.rotate(sig.rotationDeg)
        }
        canvas.scale(sig.subjectScale, sig.subjectScale)
        canvas.translate(-50f, -50f)

        // 3. Dispatch across 14 medical + 42 concrete life/clinical + 32 conceptual vector illustrations
        val handledByMedical = PastelMedicalMotifs.draw(canvas, motif, sig.palette.primary)
        if (!handledByMedical) {
            val handledByLife = PastelLifeMotifs.draw(canvas, motif, sig.palette.primary)
            if (!handledByLife) {
                PastelConceptMotifs.draw(canvas, motif, sig.palette.primary)
            }
        }
        canvas.restore()

        // 4. Contextual secondary companion charm (top-left) + unique word monogram seal (bottom-left)
        if (showUniqueCharms) {
            PastelUniqueArtEngine.drawSecondaryCharm(canvas, sig, sig.palette.secondary)
            if (wordText.isNotBlank()) {
                PastelUniqueArtEngine.drawMonogramSeal(canvas, sig)
            }
        }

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
        "bandage" -> Icons.Rounded.Healing
        "thermometer" -> Icons.Rounded.Thermostat
        "wheelchair" -> Icons.Rounded.Accessible
        "scalpel" -> Icons.Rounded.ContentCut
        "hospital" -> Icons.Rounded.LocalHospital
        "ambulance" -> Icons.Rounded.Emergency
        "droplet_blood" -> Icons.Rounded.Bloodtype
        "x_ray" -> Icons.Rounded.MonitorHeart
        "baby" -> Icons.Rounded.ChildCare
        "recovery" -> Icons.Rounded.VolunteerActivism
        "smile" -> Icons.Rounded.SentimentSatisfiedAlt
        "sad" -> Icons.Rounded.SentimentDissatisfied
        "angry" -> Icons.Rounded.MoodBad
        "anxious" -> Icons.Rounded.PsychologyAlt
        "confused" -> Icons.Rounded.HelpOutline
        "handshake" -> Icons.Rounded.Handshake
        "thumbs_up" -> Icons.Rounded.ThumbUp
        "thumbs_down" -> Icons.Rounded.ThumbDown
        "broken_heart" -> Icons.Rounded.HeartBroken
        "rocket" -> Icons.Rounded.RocketLaunch
        "scissors" -> Icons.Rounded.ContentCut
        "trash" -> Icons.Rounded.DeleteOutline
        "recycle" -> Icons.Rounded.Recycling
        "magnifier" -> Icons.Rounded.Search
        "scale_ruler" -> Icons.Rounded.Straighten
        "speedometer" -> Icons.Rounded.Speed
        "construction" -> Icons.Rounded.Construction
        "stack_coins" -> Icons.Rounded.Savings
        "split" -> Icons.Rounded.CallSplit
        "merge" -> Icons.Rounded.CallMerge
        "stop_sign" -> Icons.Rounded.PanTool
        "skull" -> Icons.Rounded.Dangerous
        "sprout_bloom" -> Icons.Rounded.LocalFlorist
        "school" -> Icons.Rounded.School
        "megaphone" -> Icons.Rounded.Campaign
        "envelope" -> Icons.Rounded.MailOutline
        "trophy" -> Icons.Rounded.EmojiEvents
        "umbrella" -> Icons.Rounded.Umbrella
        "bridge" -> Icons.Rounded.Route
        "gear" -> Icons.Rounded.Settings
        "flag" -> Icons.Rounded.Flag
        "home" -> Icons.Rounded.Home
        else -> Icons.Rounded.AutoAwesome
    }

    /** Richer deep tint for the matching icon badge so it stays crisp on porcelain. */
    fun motifIconTint(motif: String, level: VocabLevel): Color {
        val accent = levelBadgeColors(level).hexAccent
        val base = PastelPalette.secondaryFor(motif, accent)
        val deep = PastelPalette.blend(base, PastelPalette.Cocoa, 0.28f)
        return Color(deep)
    }

    /** Set of all 88 supported motif keys for dataset validation. */
    val supportedMotifs: Set<String> = setOf(
        "heart", "brain", "lungs", "dna", "pill", "cell", "syringe", "stethoscope",
        "microscope", "eye", "ear", "bone", "tooth", "bacteria",
        "drop", "sprout", "apple", "sun", "moon", "flame", "flask", "atom", "chip",
        "chart", "magnet", "puzzle", "book", "lightbulb", "chat", "people", "globe",
        "shield", "balance", "key", "clock", "compass", "layers", "link", "wave",
        "target", "arrow_up", "arrow_down", "hourglass", "warning", "lock", "star",
        "bandage", "thermometer", "wheelchair", "scalpel", "hospital", "ambulance",
        "droplet_blood", "x_ray", "baby", "recovery", "smile", "sad", "angry", "anxious",
        "confused", "handshake", "thumbs_up", "thumbs_down", "broken_heart", "rocket",
        "scissors", "trash", "recycle", "magnifier", "scale_ruler", "speedometer",
        "construction", "stack_coins", "split", "merge", "stop_sign", "skull",
        "sprout_bloom", "school", "megaphone", "envelope", "trophy", "umbrella",
        "bridge", "gear", "flag", "home"
    )
}

@Composable
fun PastelWordSvg(
    motif: String,
    level: VocabLevel,
    seed: Int = 0,
    modifier: Modifier = Modifier,
    showIconBadge: Boolean = false,
    wordKey: String = "",
    wordText: String = "",
    semanticHint: String = "",
    showUniqueCharms: Boolean = true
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
                seed = seed,
                wordKey = wordKey,
                wordText = wordText,
                semanticHint = semanticHint,
                showUniqueCharms = showUniqueCharms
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
