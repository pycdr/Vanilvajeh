package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp

private val VanillaLightColorScheme = lightColorScheme(
    primary = DustyRose,
    onPrimary = PorcelainWhite,
    primaryContainer = BlushMist,
    onPrimaryContainer = DustyRoseDeep,
    secondary = BotanicalSage,
    onSecondary = PorcelainWhite,
    secondaryContainer = SageMist,
    onSecondaryContainer = BotanicalSageDeep,
    tertiary = LavenderHaze,
    onTertiary = PorcelainWhite,
    tertiaryContainer = LavenderMist,
    onTertiaryContainer = LavenderDeep,
    background = VanillaCream,
    onBackground = WarmCocoa,
    surface = PorcelainWhite,
    onSurface = WarmCocoa,
    surfaceVariant = MilkAlmond,
    onSurfaceVariant = TaupeMuted,
    outline = ChampagneBorder,
    outlineVariant = BisqueDivider,
    error = SoftCoral,
    onError = PorcelainWhite,
    errorContainer = CoralMist,
    onErrorContainer = SoftCoral
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(30.dp)
)

@Composable
fun VanilVazheTheme(
    content: @Composable () -> Unit
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Rtl) {
        MaterialTheme(
            colorScheme = VanillaLightColorScheme,
            typography = AppTypography,
            shapes = AppShapes,
            content = content
        )
    }
}
