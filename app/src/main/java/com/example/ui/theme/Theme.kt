package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val TrendBoostDarkColorScheme = darkColorScheme(
    primary = ElectricBluePrimary,
    onPrimary = PureWhite,
    primaryContainer = ElectricBlueContainer,
    onPrimaryContainer = ElectricBlue,
    secondary = VibrantPurple,
    onSecondary = PureWhite,
    secondaryContainer = PurpleContainer,
    onSecondaryContainer = NeonPurple,
    tertiary = ElectricBlue,
    onTertiary = MidnightDeep,
    tertiaryContainer = ElectricBlueContainer,
    onTertiaryContainer = PureWhite,
    background = MidnightDeep,
    onBackground = PureWhite,
    surface = MidnightSurface,
    onSurface = PureWhite,
    surfaceVariant = MidnightCard,
    onSurfaceVariant = MutedSlate,
    surfaceContainerLowest = MidnightDeep,
    surfaceContainerLow = MidnightSurface,
    surfaceContainer = MidnightCard,
    surfaceContainerHigh = MidnightCardElevated,
    surfaceContainerHighest = Color(0xFF1F2F54),
    outline = MidnightBorder,
    outlineVariant = MidnightBorderSubtle,
    error = CoralError,
    onError = MidnightDeep,
    errorContainer = CoralErrorContainer,
    onErrorContainer = CoralError
)

val TrendBoostShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

object TrendBoostGradients {
    val BrandPrimary = Brush.horizontalGradient(
        colors = listOf(ElectricBluePrimary, VibrantPurple)
    )
    val BrandElectric = Brush.linearGradient(
        colors = listOf(ElectricBlue, ElectricBluePrimary, NeonPurple)
    )
    val CardGlow = Brush.verticalGradient(
        colors = listOf(
            ElectricBluePrimary.copy(alpha = 0.14f),
            VibrantPurple.copy(alpha = 0.08f),
            Color.Transparent
        )
    )
    val HeroOverlay = Brush.verticalGradient(
        colors = listOf(
            MidnightDeep.copy(alpha = 0.25f),
            MidnightDeep.copy(alpha = 0.72f),
            MidnightDeep
        )
    )
    val AmbientBackground = Brush.verticalGradient(
        colors = listOf(
            Color(0xFF0A1228),
            MidnightDeep,
            Color(0xFF060914)
        )
    )
}

@Composable
fun TrendBoostTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = TrendBoostDarkColorScheme,
        typography = TrendBoostTypography,
        shapes = TrendBoostShapes,
        content = content
    )
}
