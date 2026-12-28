package com.example.ui.theme

import androidx.compose.ui.graphics.Color
import com.example.data.model.VocabLevel

// Core Luminous Vanilla & Feminine Pastel Palette
val VanillaCream = Color(0xFFFFFBF4)
val VanillaWarm = Color(0xFFFFF6E9)
val PorcelainWhite = Color(0xFFFFFFFF)
val PorcelainGlass = Color(0xEBFFFFFF)      // ~92% translucent card fill
val MilkAlmond = Color(0xFFF9F0E3)
val ChampagneBorder = Color(0xFFEFE3D2)
val BisqueDivider = Color(0xFFEADBC7)

val DustyRose = Color(0xFFD47A8F)
val DustyRoseDeep = Color(0xFFB55D73)
val BlushMist = Color(0xFFFCEAEF)
val BlushSoft = Color(0xFFFDF3F6)

val BotanicalSage = Color(0xFF7CA998)
val BotanicalSageDeep = Color(0xFF4F7C6B)
val SageMist = Color(0xFFE7F2ED)

val LavenderHaze = Color(0xFF9B8EC4)
val LavenderDeep = Color(0xFF6B5D96)
val LavenderMist = Color(0xFFF0ECF8)

val HoneyVanilla = Color(0xFFD9A76A)
val HoneyDeep = Color(0xFF9E6E35)
val HoneyMist = Color(0xFFFBF2E4)

val PeachCream = Color(0xFFE8A592)
val PeachMist = Color(0xFFFDF0EB)

val SoftSky = Color(0xFF7EAAC4)
val SkyMist = Color(0xFFEBF4F9)

val WarmCocoa = Color(0xFF3E302B)
val TaupeMuted = Color(0xFF7D6A63)
val TaupeLight = Color(0xFFA69289)

val SoftCoral = Color(0xFFC96B6B)
val CoralMist = Color(0xFFFCEBEB)

data class LevelBadgeColors(
    val container: Color,
    val content: Color,
    val border: Color,
    val hexAccent: Int
)

fun levelBadgeColors(level: VocabLevel): LevelBadgeColors = when (level) {
    VocabLevel.A2 -> LevelBadgeColors(SageMist, BotanicalSageDeep, Color(0xFFCAE2D7), 0xFF7CA998.toInt())
    VocabLevel.B1 -> LevelBadgeColors(SkyMist, Color(0xFF487590), Color(0xFFCBE0EC), 0xFF7EAAC4.toInt())
    VocabLevel.B2 -> LevelBadgeColors(HoneyMist, HoneyDeep, Color(0xFFEFD9BA), 0xFFD9A76A.toInt())
    VocabLevel.C1 -> LevelBadgeColors(PeachMist, Color(0xFFA8614E), Color(0xFFF2D2C7), 0xFFE8A592.toInt())
    VocabLevel.C2 -> LevelBadgeColors(BlushMist, DustyRoseDeep, Color(0xFFF0CCD6), 0xFFD47A8F.toInt())
    VocabLevel.C3 -> LevelBadgeColors(LavenderMist, LavenderDeep, Color(0xFFD8D0EC), 0xFF9B8EC4.toInt())
    VocabLevel.EASY -> LevelBadgeColors(SageMist, BotanicalSageDeep, Color(0xFFCAE2D7), 0xFF7CA998.toInt())
    VocabLevel.MEDIUM -> LevelBadgeColors(HoneyMist, HoneyDeep, Color(0xFFEFD9BA), 0xFFD9A76A.toInt())
    VocabLevel.HARD -> LevelBadgeColors(BlushMist, DustyRoseDeep, Color(0xFFF0CCD6), 0xFFD47A8F.toInt())
}
