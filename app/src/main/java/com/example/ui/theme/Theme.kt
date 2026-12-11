package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Shapes
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

private val LightColorScheme = lightColorScheme(
    primary = VermilionPrimary,
    onPrimary = Color.White,
    primaryContainer = VermilionContainer,
    onPrimaryContainer = OnVermilionContainer,
    secondary = JadeSecondary,
    onSecondary = Color.White,
    secondaryContainer = JadeContainer,
    onSecondaryContainer = OnJadeContainer,
    tertiary = AntiqueGoldTertiary,
    onTertiary = Color.White,
    tertiaryContainer = GoldContainer,
    onTertiaryContainer = OnGoldContainer,
    background = XuanPaper,
    onBackground = InkBlack,
    surface = XuanCard,
    onSurface = InkBlack,
    surfaceVariant = XuanSurfaceVariant,
    onSurfaceVariant = InkMuted,
    surfaceContainerLowest = XuanCard,
    surfaceContainerLow = XuanPaper,
    surfaceContainer = XuanPaperWarm,
    surfaceContainerHigh = XuanSurfaceVariant,
    outline = XuanOutline,
    outlineVariant = XuanOutline.copy(alpha = 0.6f)
)

private val DarkColorScheme = darkColorScheme(
    primary = DarkVermilion,
    onPrimary = Color(0xFF3A0B05),
    primaryContainer = DarkVermilionContainer,
    onPrimaryContainer = DarkOnVermilionContainer,
    secondary = DarkJade,
    onSecondary = Color(0xFF0A241C),
    secondaryContainer = DarkJadeContainer,
    onSecondaryContainer = DarkOnJadeContainer,
    tertiary = DarkGold,
    onTertiary = Color(0xFF2D1E04),
    tertiaryContainer = DarkGoldContainer,
    onTertiaryContainer = DarkOnGoldContainer,
    background = DarkObsidian,
    onBackground = DarkTextPrimary,
    surface = DarkInkSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = DarkInkVariant,
    onSurfaceVariant = DarkTextSecondary,
    surfaceContainerLowest = DarkObsidian,
    surfaceContainerLow = DarkInkSurface,
    surfaceContainer = DarkInkElevated,
    surfaceContainerHigh = DarkInkVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline.copy(alpha = 0.5f)
)

val KinhDichShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun KinhDichTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = KinhDichShapes,
        content = content
    )
}
