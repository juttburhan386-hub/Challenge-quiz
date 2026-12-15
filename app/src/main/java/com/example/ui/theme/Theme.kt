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
    primary = Color(0xFF635BFF),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE9E7FF),
    onPrimaryContainer = Color(0xFF1E1776),
    secondary = BrandSecondary,
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFF0E9FF),
    onSecondaryContainer = Color(0xFF341878),
    tertiary = BrandAccent,
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFD8F7FC),
    onTertiaryContainer = Color(0xFF00363F),
    background = LightBackground,
    onBackground = LightTextPrimary,
    surface = LightSurface,
    onSurface = LightTextPrimary,
    surfaceVariant = LightSurfaceVariant,
    onSurfaceVariant = LightTextSecondary,
    outline = LightOutline,
    outlineVariant = Color(0xFFE5E7EB),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF7F1D1D)
)

private val DarkColorScheme = darkColorScheme(
    primary = BrandSecondary,
    onPrimary = Color.White,
    primaryContainer = Color(0xFF2B1E6E),
    onPrimaryContainer = Color(0xFFEDE9FE),
    secondary = RoyalGold,
    onSecondary = Color(0xFF1B1000),
    secondaryContainer = Color(0xFF3D2E05),
    onSecondaryContainer = Color(0xFFFEF3C7),
    tertiary = BrandAccent,
    onTertiary = Color(0xFF00242B),
    tertiaryContainer = Color(0xFF0E4F5C),
    onTertiaryContainer = Color(0xFFCFFAFE),
    background = RoyalMidnightBg,
    onBackground = DarkTextPrimary,
    surface = RoyalCardSurface,
    onSurface = DarkTextPrimary,
    surfaceVariant = RoyalCardSurfaceElevated,
    onSurfaceVariant = DarkTextSecondary,
    outline = RoyalCardBorder,
    outlineVariant = Color(0xFF282061),
    error = ErrorRed,
    onError = Color.White,
    errorContainer = ErrorRedContainer,
    onErrorContainer = Color(0xFFFECACA)
)

val AppShapes = Shapes(
    small = RoundedCornerShape(12.dp),
    medium = RoundedCornerShape(18.dp),
    large = RoundedCornerShape(22.dp),
    extraLarge = RoundedCornerShape(28.dp)
)

enum class ThemePreference {
    SYSTEM, LIGHT, DARK
}

@Composable
fun QuizMasterProTheme(
    themePreference: ThemePreference = ThemePreference.DARK,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themePreference) {
        ThemePreference.SYSTEM -> isSystemInDarkTheme()
        ThemePreference.LIGHT -> false
        ThemePreference.DARK -> true
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        shapes = AppShapes,
        content = content
    )
}
