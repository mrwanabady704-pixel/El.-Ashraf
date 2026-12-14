package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val ElAshrafDarkColorScheme = darkColorScheme(
    primary = CairoGold,
    onPrimary = EmeraldNight,
    primaryContainer = DeepCanopy,
    onPrimaryContainer = WarmAmber,
    secondary = MarwanNeon,
    onSecondary = EmeraldNight,
    secondaryContainer = CardEmerald,
    onSecondaryContainer = MarwanMint,
    tertiary = TerracottaBrick,
    onTertiary = LimestoneCream,
    background = EmeraldNight,
    onBackground = LimestoneCream,
    surface = DeepCanopy,
    onSurface = LimestoneCream,
    surfaceVariant = CardEmerald,
    onSurfaceVariant = MutedSage,
    outline = Color(0xFF2B5B51),
    error = RoseError,
    onError = EmeraldNight
)

private val ElAshrafLightColorScheme = lightColorScheme(
    primary = EmeraldNight,
    onPrimary = LimestoneCream,
    primaryContainer = ParchmentSand,
    onPrimaryContainer = EmeraldNight,
    secondary = TerracottaBrick,
    onSecondary = LimestoneCream,
    secondaryContainer = Color(0xFFFFE5B4),
    onSecondaryContainer = InkDark,
    tertiary = CairoGold,
    onTertiary = InkDark,
    background = LimestoneCream,
    onBackground = InkDark,
    surface = Color.White,
    onSurface = InkDark,
    surfaceVariant = ParchmentSand,
    onSurfaceVariant = Color(0xFF435954),
    outline = Color(0xFFC5B9A5),
    error = Color(0xFFBA1A1A),
    onError = Color.White
)

private val AppShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(24.dp)
)

@Composable
fun ElAshrafTourTheme(
    darkTheme: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) ElAshrafDarkColorScheme else ElAshrafLightColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AppTypography,
        shapes = AppShapes,
        content = content
    )
}
