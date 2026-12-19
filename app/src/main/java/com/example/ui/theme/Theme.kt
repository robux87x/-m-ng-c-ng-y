package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.unit.dp

private val ColorSurfaceLowLight = androidx.compose.ui.graphics.Color(0xFFFDFBF8)
private val ColorSurfaceLight = androidx.compose.ui.graphics.Color(0xFFF7F2EA)
private val ColorSurfaceHighLight = androidx.compose.ui.graphics.Color(0xFFF3ECE2)

private val LightColorScheme = lightColorScheme(
    primary = TerracottaPrimary,
    onPrimary = TerracottaOnPrimary,
    primaryContainer = TerracottaContainer,
    onPrimaryContainer = TerracottaOnContainer,
    secondary = SageSecondary,
    onSecondary = SageOnSecondary,
    secondaryContainer = SageContainer,
    onSecondaryContainer = SageOnContainer,
    tertiary = AmberTertiary,
    onTertiary = AmberOnTertiary,
    tertiaryContainer = AmberContainer,
    onTertiaryContainer = AmberOnContainer,
    background = PaperBackground,
    onBackground = InkPrimary,
    surface = PaperSurface,
    onSurface = InkPrimary,
    surfaceVariant = PaperSurfaceVariant,
    onSurfaceVariant = InkSecondary,
    surfaceContainerLowest = PaperSurface,
    surfaceContainerLow = ColorSurfaceLowLight,
    surfaceContainer = ColorSurfaceLight,
    surfaceContainerHigh = ColorSurfaceHighLight,
    surfaceContainerHighest = PaperSurfaceVariant,
    outline = PaperOutline,
    outlineVariant = PaperOutlineVariant,
    error = ErrorLight,
    errorContainer = ErrorContainerLight
)

private val DarkColorScheme = darkColorScheme(
    primary = TerracottaDark,
    onPrimary = TerracottaOnDark,
    primaryContainer = TerracottaContainerDark,
    onPrimaryContainer = TerracottaOnContainerDark,
    secondary = SageDark,
    onSecondary = SageOnDark,
    secondaryContainer = SageContainerDark,
    onSecondaryContainer = SageOnContainerDark,
    tertiary = AmberDark,
    onTertiary = AmberOnDark,
    tertiaryContainer = AmberContainerDark,
    onTertiaryContainer = AmberOnContainerDark,
    background = EspressoBackground,
    onBackground = IvoryInk,
    surface = EspressoSurface,
    onSurface = IvoryInk,
    surfaceVariant = EspressoSurfaceVariant,
    onSurfaceVariant = StoneInk,
    surfaceContainerLowest = EspressoBackground,
    surfaceContainerLow = EspressoSurface,
    surfaceContainer = androidx.compose.ui.graphics.Color(0xFF26201C),
    surfaceContainerHigh = androidx.compose.ui.graphics.Color(0xFF2D2622),
    surfaceContainerHighest = EspressoSurfaceVariant,
    outline = EspressoOutline,
    outlineVariant = EspressoOutlineVariant,
    error = ErrorDark,
    errorContainer = ErrorContainerDark
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(24.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun DemNguocTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
