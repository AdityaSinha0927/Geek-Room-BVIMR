package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val GeekRoomDarkColorScheme = darkColorScheme(
    primary = GeekTeal,
    onPrimary = Color(0xFF041D21),
    primaryContainer = GeekTealContainer,
    onPrimaryContainer = Color(0xFF8CE7F0),
    secondary = GeekOrange,
    onSecondary = Color(0xFF280E00),
    secondaryContainer = GeekOrangeContainer,
    onSecondaryContainer = Color(0xFFFFC19A),
    tertiary = TerminalGreen,
    onTertiary = Color(0xFF052411),
    tertiaryContainer = TerminalGreenContainer,
    onTertiaryContainer = Color(0xFF8EF5B3),
    background = ObsidianBg,
    onBackground = InkLight,
    surface = CarbonSurface,
    onSurface = InkLight,
    surfaceVariant = SlateHigh,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = SlateLowest,
    surfaceContainerLow = SlateLow,
    surfaceContainer = SlateContainer,
    surfaceContainerHigh = SlateHigh,
    surfaceContainerHighest = SlateHighest,
    outline = HairlineDark,
    outlineVariant = HairlineDarkSubtle,
    error = StatusRed,
    onError = Color(0xFF330608),
    errorContainer = StatusRedContainer,
    onErrorContainer = Color(0xFFFFB4B4)
)

private val GeekRoomLightColorScheme = lightColorScheme(
    primary = GeekTealDeep,
    onPrimary = Color.White,
    primaryContainer = GeekTealLightContainer,
    onPrimaryContainer = Color(0xFF06343A),
    secondary = GeekOrangeDeep,
    onSecondary = Color.White,
    secondaryContainer = GeekOrangeLightContainer,
    onSecondaryContainer = Color(0xFF431600),
    tertiary = TerminalGreenDeep,
    onTertiary = Color.White,
    tertiaryContainer = TerminalGreenLightContainer,
    onTertiaryContainer = Color(0xFF053315),
    background = LightBg,
    onBackground = InkDark,
    surface = LightSurface,
    onSurface = InkDark,
    surfaceVariant = LightContainerHigh,
    onSurfaceVariant = InkDarkMuted,
    surfaceContainerLowest = LightSurface,
    surfaceContainerLow = LightContainerLow,
    surfaceContainer = LightContainer,
    surfaceContainerHigh = LightContainerHigh,
    surfaceContainerHighest = Color(0xFFCDE0EA),
    outline = HairlineLight,
    outlineVariant = HairlineLightSubtle,
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

val GeekRoomShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(18.dp),
    extraLarge = RoundedCornerShape(24.dp)
)

@Composable
fun GeekRoomTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) GeekRoomDarkColorScheme else GeekRoomLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = GeekRoomShapes,
        content = content
    )
}
