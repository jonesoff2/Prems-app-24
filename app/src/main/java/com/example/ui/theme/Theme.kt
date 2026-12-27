package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val PremsDarkColorScheme = darkColorScheme(
    primary = LunarGold,
    onPrimary = OnLunarGold,
    primaryContainer = LunarGoldContainer,
    onPrimaryContainer = LunarGoldBright,
    secondary = MoonSilver,
    onSecondary = MidnightVoid,
    secondaryContainer = MoonSilverContainer,
    onSecondaryContainer = MoonSilver,
    tertiary = NebulaCyan,
    onTertiary = MidnightVoid,
    tertiaryContainer = NebulaCyanContainer,
    onTertiaryContainer = NebulaCyan,
    background = MidnightVoid,
    onBackground = TextPrimary,
    surface = MidnightDeep,
    onSurface = TextPrimary,
    surfaceVariant = TwilightSurfaceVariant,
    onSurfaceVariant = TextSecondary,
    surfaceContainerLowest = MidnightVoid,
    surfaceContainerLow = MidnightDeep,
    surfaceContainer = TwilightSurface,
    surfaceContainerHigh = TwilightSurfaceVariant,
    surfaceContainerHighest = TwilightSurfaceHigh,
    outline = TwilightOutline,
    outlineVariant = TwilightOutlineSubtle,
    error = ErrorCoral,
    onError = MidnightVoid,
    errorContainer = ErrorContainer,
    onErrorContainer = ErrorCoral
)

val PremsShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(32.dp)
)

@Composable
fun PremsTheme(
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = PremsDarkColorScheme,
        typography = PremsTypography,
        shapes = PremsShapes,
        content = content
    )
}
