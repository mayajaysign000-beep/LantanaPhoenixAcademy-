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

private val LightColors = lightColorScheme(
    primary = DeepNavy,
    onPrimary = Color.White,
    primaryContainer = PurpleTint,
    onPrimaryContainer = DeepNavy,
    secondary = RoyalPurple,
    onSecondary = Color.White,
    secondaryContainer = PurpleTint,
    onSecondaryContainer = RoyalPurple,
    tertiary = BurnishedGold,
    onTertiary = DeepNavy,
    tertiaryContainer = GoldTint,
    onTertiaryContainer = GoldDarkText,
    background = LightBackground,
    onBackground = LightOnSurface,
    surface = LightSurface,
    onSurface = LightOnSurface,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightOnSurfaceVariant,
    outline = LightOutline,
    outlineVariant = LightOutline.copy(alpha = 0.6f),
    error = StatusError,
    onError = Color.White,
    errorContainer = StatusErrorContainer,
    onErrorContainer = StatusError
)

private val DarkColors = darkColorScheme(
    primary = SoftGold,
    onPrimary = DeepNavy,
    primaryContainer = NavyContainer,
    onPrimaryContainer = Color.White,
    secondary = Color(0xFFC4A7FF),
    onSecondary = Color(0xFF281255),
    secondaryContainer = PurpleTintDark,
    onSecondaryContainer = Color(0xFFEDE7F8),
    tertiary = BurnishedGold,
    onTertiary = DeepNavy,
    tertiaryContainer = Color(0xFF3E2D00),
    onTertiaryContainer = SoftGold,
    background = DarkBackground,
    onBackground = DarkOnSurface,
    surface = DarkSurface,
    onSurface = DarkOnSurface,
    surfaceVariant = DarkSurfaceVariant,
    onSurfaceVariant = DarkOnSurfaceVariant,
    outline = DarkOutline,
    outlineVariant = DarkOutline.copy(alpha = 0.6f),
    error = Color(0xFFFFB4AB),
    onError = Color(0xFF690005),
    errorContainer = Color(0xFF93000A),
    onErrorContainer = Color(0xFFFFDAD6)
)

val AcademyShapes = Shapes(
    extraSmall = RoundedCornerShape(6.dp),
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(16.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

@Composable
fun LantanaPhoenixTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    val colorScheme = if (darkTheme) DarkColors else LightColors
    MaterialTheme(
        colorScheme = colorScheme,
        typography = AcademyTypography,
        shapes = AcademyShapes,
        content = content
    )
}
