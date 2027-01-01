package com.example.graphics

import android.graphics.Canvas as AndroidCanvas
import android.graphics.Color as AndroidColor
import android.graphics.Paint
import android.graphics.Path as AndroidPath
import android.graphics.RectF
import android.graphics.Typeface
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * Generates mathematically unique, non-repeating, meaning-aware pastel vector compositions
 * for every single word in VanilVazhe (100% offline & vector-sharp for PDF export).
 */
internal object PastelUniqueArtEngine {

    enum class FrameStyle {
        MEDALLION, SCALLOP_STAMP, SQUIRCLE_CARD, HEX_BADGE, ARCH_WINDOW, DIAMOND_SOFT
    }

    enum class BackdropPattern {
        SUNBURST, ORBIT_RINGS, BOTANICAL_WREATH, WATERCOLOR_SWATCH,
        POLKA_CONSTELLATION, DOT_GRID, SOFT_CLOUDS
    }

    enum class PedestalStyle {
        SHADOW, DASHED_HORIZON, PASTEL_CUSHION, LEAF_CRADLE
    }

    data class UniquePalette(
        val primary: Int,
        val secondary: Int,
        val wash: Int,
        val frameStroke: Int,
        val deepInk: Int
    )

    data class WordVisualSignature(
        val hash: Long,
        val frame: FrameStyle,
        val pattern: BackdropPattern,
        val pedestal: PedestalStyle,
        val palette: UniquePalette,
        val secondaryMotif: String?,
        val rotationDeg: Float,
        val subjectScale: Float,
        val rayCount: Int,
        val scallopCount: Int,
        val orbitTiltDeg: Float,
        val monogram: String,
        val sparkleCount: Int
    )

    private val curatedPairs = listOf(
        0xFFD47A8F.toInt() to 0xFFD9A76A.toInt(), // Rose & Honey
        0xFF7CA998.toInt() to 0xFF78A6C4.toInt(), // Sage & Sky
        0xFF9B8EC4.toInt() to 0xFFE39E84.toInt(), // Lavender & Peach
        0xFFD9879E.toInt() to 0xFF9B8EC4.toInt(), // Blush & Lavender
        0xFF6FB09C.toInt() to 0xFF9B8EC4.toInt(), // Mint & Lilac
        0xFFE3A27A.toInt() to 0xFF78A6C4.toInt(), // Apricot & Sky
        0xFFC87D9C.toInt() to 0xFF7CA998.toInt(), // Berry & Sage
        0xFF7FA892.toInt() to 0xFFD9A76A.toInt(), // Eucalyptus & Honey
        0xFF8396CA.toInt() to 0xFFD47A8F.toInt(), // Periwinkle & Rose
        0xFFDF8C84.toInt() to 0xFF7CA998.toInt(), // Coral & Sage
        0xFFD6B06A.toInt() to 0xFF9B8EC4.toInt(), // Butter & Lavender
        0xFF6BA8B2.toInt() to 0xFFE39E84.toInt()  // Teal & Peach
    )

    /** Stable 64-bit FNV-1a hash — identical across launches, devices & Android versions. */
    fun fnv1a64(input: String): Long {
        var h = -0x340d631b7bdddcdbL
        for (ch in input) {
            h = h xor ch.code.toLong()
            h *= 0x100000001b3L
        }
        return h
    }

    /** Mixes hash bits cleanly so each visual dimension is statistically independent. */
    private fun mix(hash: Long, salt: Long): Int {
        var z = hash + salt * -0x61c8864680b583ebL
        z = (z xor (z ushr 30)) * -0x40a7b892e31b1a47L
        z = (z xor (z ushr 27)) * -0x6b2fb644ecceee15L
        z = z xor (z ushr 31)
        return (z and 0x7FFFFFFFL).toInt()
    }

    /** Gently shifts a pastel color's hue/saturation/value deterministically for per-word uniqueness. */
    private fun shiftPastel(color: Int, hueDelta: Float, satDelta: Float, valDelta: Float): Int {
        val hsv = FloatArray(3)
        AndroidColor.colorToHSV(color, hsv)
        hsv[0] = ((hsv[0] + hueDelta) % 360f + 360f) % 360f
        hsv[1] = (hsv[1] + satDelta).coerceIn(0.24f, 0.56f)
        hsv[2] = (hsv[2] + valDelta).coerceIn(0.68f, 0.90f)
        return AndroidColor.HSVToColor(hsv)
    }

    /**
     * Resolves a meaningful *secondary* companion motif from the word's text, meanings, or synonyms
     * so even words sharing the same primary illustration display distinct conceptual nuance.
     */
    private fun pickSecondaryMotif(
        primaryMotif: String,
        wordText: String,
        semanticHint: String,
        hash: Long
    ): String {
        val text = "$wordText $semanticHint".lowercase()
        val orderedCandidates = mutableListOf<String>()

        fun addIf(cond: Boolean, motif: String) {
            if (cond && motif != primaryMotif && motif !in orderedCandidates) {
                orderedCandidates += motif
            }
        }

        // Fast semantic nuance checks (English stems + core Persian cues)
        addIf(text.containsAny("heart", "cardio", "pulse", "قلب", "تپش", "نبض"), "heart")
        addIf(text.containsAny("blood", "hem", "haem", "bleed", "خون", "رگ"), "droplet_blood")
        addIf(text.containsAny("fast", "rapid", "tachy", "accel", "speed", "سریع", "شتاب", "تند"), "speedometer")
        addIf(text.containsAny("slow", "brady", "delay", "wait", "chronic", "کند", "مزمن", "آهسته", "صبر"), "hourglass")
        addIf(text.containsAny("pain", "ache", "severe", "acute", "danger", "risk", "درد", "حاد", "خطر", "شدید"), "warning")
        addIf(text.containsAny("brain", "neuro", "mental", "psych", "mind", "مغز", "عصب", "روان", "ذهن"), "brain")
        addIf(text.containsAny("lung", "breath", "resp", "air", "oxygen", "ریه", "تنفس", "اکسیژن"), "lungs")
        addIf(text.containsAny("drug", "med", "pill", "dose", "pharm", "دارو", "درمان", "قرص"), "pill")
        addIf(text.containsAny("surg", "cut", "incis", "amput", "جراحی", "برش", "عمل"), "scalpel")
        addIf(text.containsAny("heal", "recover", "relief", "comfort", "cure", "بهبود", "تسکین", "شفا", "درمان"), "recovery")
        addIf(text.containsAny("temp", "fever", "heat", "cold", "hot", "تب", "گرما", "سرما", "دما"), "thermometer")
        addIf(text.containsAny("child", "baby", "infant", "pediat", "neonat", "کودک", "نوزاد", "اطفال"), "baby")
        addIf(text.containsAny("infect", "virus", "bacter", "toxic", "عفونت", "ویروس", "باکتری", "سم"), "bacteria")
        addIf(text.containsAny("water", "fluid", "hydr", "rain", "آب", "مایع", "رطوبت"), "drop")
        addIf(text.containsAny("grow", "rise", "high", "hyper", "up", "boost", "رشد", "افزایش", "بالا"), "arrow_up")
        addIf(text.containsAny("low", "hypo", "drop", "decreas", "loss", "down", "کاهش", "کم", "افت", "پایین"), "arrow_down")
        addIf(text.containsAny("stop", "block", "inhibit", "prevent", "anti", "توقف", "مهار", "جلوگیری", "ممنوع"), "stop_sign")
        addIf(text.containsAny("protect", "safe", "immun", "defend", "guard", "محافظت", "امن", "مصون", "دفاع"), "shield")
        addIf(text.containsAny("check", "search", "analyz", "diagno", "test", "بررسی", "تشخیص", "آزمایش", "جستجو"), "magnifier")
        addIf(text.containsAny("time", "day", "year", "period", "daily", "زمان", "دوره", "سال", "روز"), "clock")
        addIf(text.containsAny("people", "social", "group", "team", "public", "مردم", "جامعه", "گروه"), "people")
        addIf(text.containsAny("agree", "help", "care", "coop", "mutual", "همکاری", "توافق", "کمک", "همدلی"), "handshake")
        addIf(text.containsAny("happy", "joy", "good", "posit", "pleas", "شاد", "خوب", "مثبت", "خوش"), "smile")
        addIf(text.containsAny("sad", "grief", "unhap", "loss", "غم", "ناراحت", "ناامید"), "sad")
        addIf(text.containsAny("angry", "hate", "hostil", "violent", "خشم", "عصبانی", "نفرت", "خصومت"), "angry")
        addIf(text.containsAny("fear", "anxi", "stress", "worr", "ترس", "نگران", "اضطراب", "استرس"), "anxious")
        addIf(text.containsAny("cost", "pay", "money", "fund", "econ", "abund", "پول", "مالی", "هزینه", "فراوان"), "stack_coins")
        addIf(text.containsAny("study", "school", "learn", "educ", "teach", "آموزش", "تحصیل", "درس", "مدرسه"), "school")
        addIf(text.containsAny("idea", "think", "smart", "concept", "ایده", "فکر", "مفهوم", "هوش"), "lightbulb")
        addIf(text.containsAny("star", "best", "great", "special", "excel", "عالی", "خاص", "ویژه", "برتر"), "star")
        addIf(text.containsAny("world", "global", "far", "nation", "جهان", "کشور", "گسترده"), "globe")
        addIf(text.containsAny("bone", "joint", "muscl", "fract", "استخوان", "مفصل", "عضله"), "bone")
        addIf(text.containsAny("eye", "see", "view", "vision", "look", "چشم", "دید", "نگاه", "بصری"), "eye")
        addIf(text.containsAny("plant", "green", "nature", "bio", "eco", "گیاه", "طبیعت", "سبز"), "sprout")
        addIf(text.containsAny("sun", "bright", "light", "day", "نور", "روشن", "خورشید"), "sun")
        addIf(text.containsAny("night", "sleep", "dark", "rest", "شب", "خواب", "آرام"), "moon")
        addIf(text.containsAny("law", "fair", "equal", "balanc", "قانون", "تعادل", "عادل"), "balance")
        addIf(text.containsAny("measur", "rate", "level", "score", "اندازه", "میزان", "ارزیابی"), "scale_ruler")
        addIf(text.containsAny("lock", "secret", "privat", "hidden", "مخفی", "خصوصی", "قفل"), "lock")
        addIf(text.containsAny("key", "open", "main", "vital", "کلید", "اساسی", "حیاتی"), "key")
        addIf(text.containsAny("link", "connect", "relat", "bond", "ارتباط", "پیوند", "مرتبط"), "link")
        addIf(text.containsAny("gene", "dna", "inherit", "ژن", "وراثت", "ارثی"), "dna")
        addIf(text.containsAny("cell", "tissue", "سلول", "بافت"), "cell")
        addIf(text.containsAny("talk", "word", "speech", "say", "گفتگو", "صحبت", "بیان"), "chat")
        addIf(text.containsAny("book", "read", "write", "text", "کتاب", "متن", "مطالعه"), "book")

        if (orderedCandidates.isNotEmpty()) {
            return orderedCandidates[mix(hash, 13L) % orderedCandidates.size]
        }

        // Clean universal conceptual charm paired uniquely when no 2nd keyword overlaps
        val universalCharms = listOf(
            "star", "sun", "moon", "sprout", "lightbulb", "compass",
            "key", "sparkle", "drop", "link", "leaf", "heart",
            "shield", "target", "balance", "clock", "wave", "layers"
        ).filter { it != primaryMotif }
        return universalCharms[mix(hash, 29L) % universalCharms.size]
    }

    private fun String.containsAny(vararg tokens: String): Boolean = tokens.any { this.contains(it) }

    fun buildSignature(
        wordKey: String,
        wordText: String,
        primaryMotif: String,
        baseAccent: Int,
        semanticHint: String = ""
    ): WordVisualSignature {
        val normalizedKey = wordKey.ifBlank { wordText }.lowercase().trim()
        val hash = fnv1a64("$normalizedKey|$primaryMotif")

        val frames = FrameStyle.entries
        val patterns = BackdropPattern.entries
        val pedestals = PedestalStyle.entries

        val frame = frames[mix(hash, 1L) % frames.size]
        val pattern = patterns[mix(hash, 2L) % patterns.size]
        val pedestal = pedestals[mix(hash, 3L) % pedestals.size]

        val basePair = curatedPairs[mix(hash, 4L) % curatedPairs.size]
        val hueShift = ((mix(hash, 5L) % 36) - 18).toFloat() // ±18° subtle bespoke tint
        val satShift = ((mix(hash, 6L) % 11) - 5) * 0.015f
        val valShift = ((mix(hash, 7L) % 9) - 4) * 0.015f

        val primaryColor = PastelPalette.blend(
            shiftPastel(basePair.first, hueShift, satShift, valShift),
            baseAccent,
            0.22f
        )
        val secondaryColor = shiftPastel(basePair.second, -hueShift * 0.7f, satShift * 0.5f, 0.02f)
        val washColor = PastelPalette.blend(PastelPalette.Porcelain, secondaryColor, 0.24f)
        val frameStroke = PastelPalette.alpha(primaryColor, 0.42f)
        val deepInk = PastelPalette.blend(primaryColor, PastelPalette.Cocoa, 0.48f)

        val secondaryMotif = pickSecondaryMotif(primaryMotif, wordText, semanticHint, hash)

        val rotationDeg = when (primaryMotif) {
            "balance", "chart", "arrow_up", "arrow_down", "layers", "hourglass", "warning",
            "lock", "globe", "hospital", "school", "home", "stop_sign", "trophy", "bridge",
            "x_ray", "thermometer", "ambulance", "wheelchair", "speedometer", "stack_coins",
            "handshake", "split", "merge", "recycle", "skull", "trash", "envelope", "flag",
            "umbrella", "smile", "sad", "angry", "anxious", "confused", "broken_heart" -> 0f
            else -> ((mix(hash, 8L) % 9) - 4) * 1.15f
        }

        val subjectScale = 0.76f + (mix(hash, 9L) % 9) * 0.012f
        val rayCount = 8 + (mix(hash, 10L) % 5) * 2 // 8, 10, 12, 14, 16
        val scallopCount = 10 + (mix(hash, 11L) % 5) // 10..14
        val orbitTiltDeg = ((mix(hash, 12L) % 13) - 6) * 5.5f
        val sparkleCount = 2 + (mix(hash, 14L) % 3)

        val cleanLetters = wordText.filter { it.isLetter() }.uppercase()
        val monogram = when {
            cleanLetters.length >= 2 -> cleanLetters.substring(0, 2)
            cleanLetters.isNotEmpty() -> cleanLetters
            else -> "✦"
        }

        return WordVisualSignature(
            hash = hash,
            frame = frame,
            pattern = pattern,
            pedestal = pedestal,
            palette = UniquePalette(primaryColor, secondaryColor, washColor, frameStroke, deepInk),
            secondaryMotif = secondaryMotif,
            rotationDeg = rotationDeg,
            subjectScale = subjectScale,
            rayCount = rayCount,
            scallopCount = scallopCount,
            orbitTiltDeg = orbitTiltDeg,
            monogram = monogram,
            sparkleCount = sparkleCount
        )
    }

    /** Renders the unique frame silhouette, bespoke wash, and atmospheric pattern layer. */
    fun drawBackdrop(c: AndroidCanvas, sig: WordVisualSignature) {
        val h = sig.hash
        val p = sig.palette
        val framePath = buildFramePath(sig.frame, sig.scallopCount)

        // Base soft translucent pastel aura outside clip
        c.drawCircle(50f, 50f, 46.5f, fillPaint(PastelPalette.alpha(p.primary, 0.07f)))

        // Clip inside unique frame silhouette for lush layered art
        c.save()
        c.clipPath(framePath)

        // Smooth word-unique radial vanilla-to-pastel wash
        val gx = 32f + (mix(h, 21L) % 36).toFloat()
        val gy = 26f + (mix(h, 22L) % 30).toFloat()
        c.drawRect(0f, 0f, 100f, 100f, radialFillPaint(gx, gy, 56f, PastelPalette.Porcelain, p.wash))

        // Word-unique atmospheric pattern
        drawPattern(c, sig)

        // Soft organic twin watercolor blobs positioned uniquely
        val b1x = 12f + (mix(h, 23L) % 34).toFloat()
        val b1y = 14f + (mix(h, 24L) % 32).toFloat()
        val b2x = 56f + (mix(h, 25L) % 30).toFloat()
        val b2y = 54f + (mix(h, 26L) % 32).toFloat()
        c.drawCircle(b1x, b1y, 20f, fillPaint(PastelPalette.alpha(p.primary, 0.13f)))
        c.drawCircle(b2x, b2y, 18f, fillPaint(PastelPalette.alpha(p.secondary, 0.14f)))

        // Unique pedestal behind lower edge of the main motif
        drawPedestal(c, sig)

        // Subtle gloss sheen near top edge
        c.drawArc(
            RectF(12f, 10f, 88f, 86f),
            208f,
            48f,
            false,
            strokePaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.72f), 2.5f)
        )

        c.restore()

        // Crisp double frame border
        c.drawPath(framePath, strokePaint(p.frameStroke, 1.35f))
        c.save()
        c.translate(50f, 50f)
        c.scale(0.91f, 0.91f)
        c.translate(-50f, -50f)
        c.drawPath(framePath, strokePaint(PastelPalette.alpha(p.secondary, 0.34f), 0.9f, dashed = true))
        c.restore()

        // Unique deterministic sparkles around the outer rim
        for (i in 0 until sig.sparkleCount) {
            val deg = (mix(h, 40L + i * 7L) % 360).toFloat()
            val rad = deg * PI / 180.0
            val dist = 39f + (mix(h, 60L + i * 3L) % 6).toFloat()
            val sx = 50f + (cos(rad) * dist).toFloat()
            val sy = 50f + (sin(rad) * dist).toFloat()
            val sr = 2.6f + (i % 2) * 1.4f
            val sc = if (i % 2 == 0) p.secondary else p.primary
            c.drawSparkle(sx, sy, sr, PastelPalette.alpha(sc, 0.84f))
        }
    }

    /** Renders a small meaningful secondary companion emblem at top-left so shared motifs feel truly unique. */
    fun drawSecondaryCharm(c: AndroidCanvas, sig: WordVisualSignature, accent: Int) {
        val sec = sig.secondaryMotif ?: return
        val p = sig.palette
        val cx = 20f
        val cy = 20f
        val r = 11.2f

        c.drawCircle(cx, cy + 1.2f, r, fillPaint(PastelPalette.alpha(PastelPalette.Cocoa, 0.08f)))
        c.drawCircle(cx, cy, r, fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.96f)))
        c.drawCircle(cx, cy, r, strokePaint(PastelPalette.alpha(p.secondary, 0.52f), 1.15f))

        c.save()
        c.translate(cx, cy)
        c.scale(0.185f, 0.185f)
        c.translate(-50f, -50f)
        when (sec) {
            "sparkle" -> c.drawSparkle(50f, 50f, 34f, p.secondary)
            "leaf" -> c.drawMiniLeaf(50f, 76f, -15f, 2.8f, PastelPalette.SageSoft, PastelPalette.SageDeep)
            else -> {
                val m1 = PastelMedicalMotifs.draw(c, sec, accent)
                if (!m1) {
                    val m2 = PastelLifeMotifs.draw(c, sec, accent)
                    if (!m2) PastelConceptMotifs.draw(c, sec, accent)
                }
            }
        }
        c.restore()
    }

    /** Renders a tiny porcelain monogram seal at bottom-left stamped with the word's unique 2-letter code. */
    fun drawMonogramSeal(c: AndroidCanvas, sig: WordVisualSignature) {
        val p = sig.palette
        val cx = 21f
        val cy = 79f
        val r = 9.5f

        c.drawCircle(cx, cy + 1f, r, fillPaint(PastelPalette.alpha(PastelPalette.Cocoa, 0.08f)))
        c.drawCircle(cx, cy, r, fillPaint(PastelPalette.blend(PastelPalette.Porcelain, p.primary, 0.16f)))
        c.drawCircle(cx, cy, r, strokePaint(PastelPalette.alpha(p.primary, 0.55f), 1.0f))

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            color = p.deepInk
            textSize = 7.4f
            textAlign = Paint.Align.CENTER
            typeface = Typeface.create(Typeface.SERIF, Typeface.BOLD)
            letterSpacing = 0.04f
        }
        val fm = textPaint.fontMetrics
        val baseline = cy - (fm.ascent + fm.descent) / 2f
        c.drawText(sig.monogram, cx, baseline, textPaint)
    }

    private fun buildFramePath(style: FrameStyle, scallopCount: Int): AndroidPath = when (style) {
        FrameStyle.MEDALLION -> AndroidPath().apply {
            addCircle(50f, 50f, 44.5f, AndroidPath.Direction.CW)
        }
        FrameStyle.SQUIRCLE_CARD -> AndroidPath().apply {
            addRoundRect(RectF(8f, 8f, 92f, 92f), 24f, 24f, AndroidPath.Direction.CW)
        }
        FrameStyle.HEX_BADGE -> regularPolygonPath(50f, 50f, 45.5f, sides = 6, startDeg = -90f)
        FrameStyle.ARCH_WINDOW -> AndroidPath().apply {
            moveTo(10f, 52f)
            cubicTo(10f, 10f, 90f, 10f, 90f, 52f)
            lineTo(90f, 76f)
            quadTo(90f, 91f, 74f, 91f)
            lineTo(26f, 91f)
            quadTo(10f, 91f, 10f, 76f)
            close()
        }
        FrameStyle.DIAMOND_SOFT -> AndroidPath().apply {
            moveTo(50f, 5f)
            cubicTo(62f, 5f, 95f, 38f, 95f, 50f)
            cubicTo(95f, 62f, 62f, 95f, 50f, 95f)
            cubicTo(38f, 95f, 5f, 62f, 5f, 50f)
            cubicTo(5f, 38f, 38f, 5f, 50f, 5f)
            close()
        }
        FrameStyle.SCALLOP_STAMP -> {
            val path = AndroidPath()
            val steps = scallopCount * 8
            for (i in 0..steps) {
                val theta = (i.toFloat() / steps) * (2.0 * PI)
                val r = 42.2f + 3.2f * cos(theta * scallopCount).toFloat()
                val x = 50f + (cos(theta) * r).toFloat()
                val y = 50f + (sin(theta) * r).toFloat()
                if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
            }
            path.close()
            path
        }
    }

    private fun drawPattern(c: AndroidCanvas, sig: WordVisualSignature) {
        val h = sig.hash
        val p = sig.palette
        when (sig.pattern) {
            BackdropPattern.SUNBURST -> {
                val phase = (mix(h, 31L) % 30).toFloat()
                val step = 360f / sig.rayCount
                val rayColor = PastelPalette.alpha(p.secondary, 0.13f)
                for (i in 0 until sig.rayCount) {
                    val start = phase + i * step
                    c.drawArc(RectF(-15f, -15f, 115f, 115f), start, step * 0.42f, true, fillPaint(rayColor))
                }
            }
            BackdropPattern.ORBIT_RINGS -> {
                c.save()
                c.rotate(sig.orbitTiltDeg, 50f, 50f)
                c.drawOval(RectF(8f, 30f, 92f, 70f), strokePaint(PastelPalette.alpha(p.primary, 0.28f), 1.15f, dashed = true))
                c.drawOval(RectF(16f, 36f, 84f, 64f), strokePaint(PastelPalette.alpha(p.secondary, 0.24f), 0.9f))
                val beadAng = (mix(h, 32L) % 360) * PI / 180.0
                c.drawCircle(50f + (cos(beadAng) * 42.0).toFloat(), 50f + (sin(beadAng) * 20.0).toFloat(), 2.8f, fillPaint(p.secondary))
                c.restore()
            }
            BackdropPattern.BOTANICAL_WREATH -> {
                val lc = PastelPalette.alpha(PastelPalette.Sage, 0.34f)
                val lo = PastelPalette.alpha(PastelPalette.SageDeep, 0.42f)
                c.drawMiniLeaf(15f, 68f, -52f, 0.72f, lc, lo)
                c.drawMiniLeaf(21f, 78f, -70f, 0.65f, lc, lo)
                c.drawMiniLeaf(85f, 68f, 52f, 0.72f, PastelPalette.alpha(p.primary, 0.28f), PastelPalette.alpha(p.deepInk, 0.38f))
                c.drawMiniLeaf(79f, 78f, 70f, 0.65f, lc, lo)
            }
            BackdropPattern.WATERCOLOR_SWATCH -> {
                c.save()
                c.rotate(((mix(h, 33L) % 60) - 30).toFloat(), 50f, 50f)
                c.drawRoundRect(RectF(-10f, 32f, 110f, 52f), 10f, 10f, fillPaint(PastelPalette.alpha(p.secondary, 0.14f)))
                c.drawRoundRect(RectF(-10f, 56f, 110f, 68f), 6f, 6f, fillPaint(PastelPalette.alpha(p.primary, 0.10f)))
                c.restore()
            }
            BackdropPattern.POLKA_CONSTELLATION -> {
                val pts = List(5) { idx ->
                    (16f + (mix(h, 70L + idx * 5L) % 68).toFloat()) to
                        (16f + (mix(h, 90L + idx * 5L) % 68).toFloat())
                }
                val lineP = strokePaint(PastelPalette.alpha(p.secondary, 0.25f), 0.9f, dashed = true)
                for (i in 0 until pts.size - 1) {
                    c.drawLine(pts[i].first, pts[i].second, pts[i + 1].first, pts[i + 1].second, lineP)
                }
                pts.forEachIndexed { idx, pt ->
                    c.drawCircle(pt.first, pt.second, if (idx % 2 == 0) 2.2f else 1.5f, fillPaint(PastelPalette.alpha(p.primary, 0.45f)))
                }
            }
            BackdropPattern.DOT_GRID -> {
                val dotP = fillPaint(PastelPalette.alpha(p.primary, 0.18f))
                for (gx in 18..82 step 16) {
                    for (gy in 18..82 step 16) {
                        c.drawCircle(gx.toFloat(), gy.toFloat(), 1.25f, dotP)
                    }
                }
            }
            BackdropPattern.SOFT_CLOUDS -> {
                val cloudP = fillPaint(PastelPalette.alpha(PastelPalette.Porcelain, 0.65f))
                val cy = 74f + (mix(h, 34L) % 6)
                c.drawCircle(24f, cy, 12f, cloudP)
                c.drawCircle(38f, cy - 3f, 15f, cloudP)
                c.drawCircle(56f, cy - 1f, 14f, cloudP)
                c.drawCircle(72f, cy + 2f, 13f, cloudP)
                c.drawRect(RectF(12f, cy, 88f, 100f), cloudP)
            }
        }
    }

    private fun drawPedestal(c: AndroidCanvas, sig: WordVisualSignature) {
        val p = sig.palette
        when (sig.pedestal) {
            PedestalStyle.SHADOW -> c.drawOval(RectF(28f, 76f, 72f, 83f), fillPaint(PastelPalette.alpha(p.deepInk, 0.08f)))
            PedestalStyle.DASHED_HORIZON -> c.drawLine(24f, 80f, 76f, 80f, strokePaint(PastelPalette.alpha(p.primary, 0.36f), 1.3f, dashed = true))
            PedestalStyle.PASTEL_CUSHION -> c.drawRoundRect(
                RectF(22f, 72f, 78f, 85f),
                6.5f, 6.5f,
                fillPaint(PastelPalette.alpha(p.primary, 0.16f))
            )
            PedestalStyle.LEAF_CRADLE -> {
                c.drawMiniLeaf(38f, 81f, -64f, 0.56f, PastelPalette.alpha(PastelPalette.Sage, 0.34f), PastelPalette.alpha(PastelPalette.SageDeep, 0.45f))
                c.drawMiniLeaf(62f, 81f, 64f, 0.56f, PastelPalette.alpha(PastelPalette.Sage, 0.34f), PastelPalette.alpha(PastelPalette.SageDeep, 0.45f))
            }
        }
    }
}
