package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

data class AchieverColors(
    val green: Color = Color(0xFF10B981),
    val greenContainer: Color = Color(0xFF022C22),
    val blue: Color = Color(0xFF06B6D4),
    val blueContainer: Color = Color(0xFF1E3A8A),
    val purple: Color = Color(0xFF8B5CF6),
    val purpleContainer: Color = Color(0xFF3B0764),
    val coral: Color = Color(0xFFEF4444),
    val coralContainer: Color = Color(0xFF7F1D1D),
    val gold: Color = Color(0xFFF59E0B),
    val goldContainer: Color = Color(0xFF78350F),
    val sky: Color = Color(0xFF38BDF8),
    val skyContainer: Color = Color(0xFF0C4A6E)
)

val LocalAchieverColors = staticCompositionLocalOf { AchieverColors() }

private val DarkColorScheme = darkColorScheme(
    primary = PrimaryGreen,
    onPrimary = Color(0xFF0B0F19),
    primaryContainer = SoftGreen,
    onPrimaryContainer = Color(0xFFD1FAE5),
    secondary = SkyBlue,
    onSecondary = Color(0xFF0B0F19),
    secondaryContainer = SoftSky,
    onSecondaryContainer = Color(0xFFCFFAFE),
    tertiary = SoftLavender,
    onTertiary = Color(0xFF0B0F19),
    tertiaryContainer = Color(0xFF4C1D95),
    onTertiaryContainer = Color(0xFFEDE9FE),
    background = WarmIvory,
    onBackground = PrimaryText,
    surface = White,
    onSurface = PrimaryText,
    surfaceVariant = WarmCream,
    onSurfaceVariant = SecondaryText,
    outline = SoftBorder,
    outlineVariant = SubtleDivider,
    error = SoftCoral,
    onError = Color.White,
    errorContainer = Color(0xFF7F1D1D),
    onErrorContainer = Color(0xFFFEE2E2)
)

private val LightColorScheme = lightColorScheme(
    primary = Color(0xFF059669),
    onPrimary = Color.White,
    primaryContainer = Color(0xFFD1FAE5),
    onPrimaryContainer = Color(0xFF064E3B),
    secondary = Color(0xFF0284C7),
    onSecondary = Color.White,
    secondaryContainer = Color(0xFFE0F2FE),
    onSecondaryContainer = Color(0xFF075985),
    tertiary = Color(0xFF7C3AED),
    onTertiary = Color.White,
    tertiaryContainer = Color(0xFFEDE9FE),
    onTertiaryContainer = Color(0xFF5B21B6),
    background = Color(0xFFF9FAFB),
    onBackground = Color(0xFF111827),
    surface = Color.White,
    onSurface = Color(0xFF111827),
    surfaceVariant = Color(0xFFF3F4F6),
    onSurfaceVariant = Color(0xFF4B5563),
    outline = Color(0xFFE5E7EB),
    outlineVariant = Color(0xFFF3F4F6),
    error = Color(0xFFDC2626),
    onError = Color.White,
    errorContainer = Color(0xFFFEE2E2),
    onErrorContainer = Color(0xFF991B1B)
)

object AchieverTheme {
    val colors: AchieverColors
        @Composable
        @ReadOnlyComposable
        get() = LocalAchieverColors.current
}

@Composable
fun AchieverTheme(
    themeMode: ThemeMode = ThemeMode.SYSTEM,
    content: @Composable () -> Unit
) {
    val darkTheme = when (themeMode) {
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
    }

    val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme
    val customColors = if (darkTheme) {
        AchieverColors()
    } else {
        AchieverColors(
            green = Color(0xFF059669),
            greenContainer = Color(0xFFD1FAE5),
            blue = Color(0xFF0284C7),
            blueContainer = Color(0xFFE0F2FE),
            purple = Color(0xFF7C3AED),
            purpleContainer = Color(0xFFEDE9FE),
            coral = Color(0xFFDC2626),
            coralContainer = Color(0xFFFEE2E2),
            gold = Color(0xFFD97706),
            goldContainer = Color(0xFFFEF3C7),
            sky = Color(0xFF0284C7),
            skyContainer = Color(0xFFE0F2FE)
        )
    }

    CompositionLocalProvider(LocalAchieverColors provides customColors) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = Typography,
            shapes = AchieverShapes,
            content = content
        )
    }
}
