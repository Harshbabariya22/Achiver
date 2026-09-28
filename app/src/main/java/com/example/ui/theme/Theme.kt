package com.example.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

enum class ThemeMode {
    LIGHT,
    DARK,
    SYSTEM
}

data class AchieverColors(
    val primary: Color = IndigoPrimary,
    val onPrimary: Color = Color.White,
    val primaryContainer: Color = IndigoSoft,
    val onPrimaryContainer: Color = Color(0xFF312E81),
    
    val secondary: Color = CyanPrimary,
    val onSecondary: Color = Color.White,
    val secondaryContainer: Color = CyanSoft,
    val onSecondaryContainer: Color = Color(0xFF0369A1),
    
    val tertiary: Color = IrisPrimary,
    val onTertiary: Color = Color.White,
    val tertiaryContainer: Color = IrisSoft,
    val onTertiaryContainer: Color = Color(0xFF581C87),
    
    val coral: Color = CoralPrimary,
    val coralContainer: Color = CoralSoft,
    val onCoralContainer: Color = Color(0xFF9F1239),
    
    val gold: Color = GoldPrimary,
    val goldContainer: Color = GoldSoft,
    val onGoldContainer: Color = Color(0xFF78350F),
    
    val emerald: Color = EmeraldPrimary,
    val emeraldContainer: Color = EmeraldSoft,
    val onEmeraldContainer: Color = Color(0xFF064E3B),
    
    val peach: Color = PeachPrimary,
    val peachContainer: Color = PeachSoft,
    val onPeachContainer: Color = Color(0xFF7C2D12),
    
    val aqua: Color = CyanPrimary,
    val aquaContainer: Color = CyanSoft,
    
    // Backgrounds & Surface tokens
    val background: Color = FoundationLightBackground,
    val surface: Color = FoundationLightSurface,
    val surfaceVariant: Color = FoundationLightSoftSurface,
    val border: Color = FoundationLightBorder,
    val textPrimary: Color = FoundationLightTextPrimary,
    val textSecondary: Color = FoundationLightTextSecondary,
    val textMuted: Color = FoundationLightTextMuted,
    
    // Compatibility aliases
    val green: Color = EmeraldPrimary,
    val greenContainer: Color = EmeraldSoft,
    val blue: Color = IndigoPrimary,
    val blueContainer: Color = IndigoSoft,
    val purple: Color = IrisPrimary,
    val purpleContainer: Color = IrisSoft,
    val sky: Color = CyanPrimary,
    val skyContainer: Color = CyanSoft
)

val LocalAchieverColors = staticCompositionLocalOf { AchieverColors() }

private val DarkColorScheme = darkColorScheme(
    primary = IndigoLight,
    onPrimary = Color(0xFF090D16),
    primaryContainer = IndigoDarkContainer,
    onPrimaryContainer = IndigoOnDarkContainer,
    
    secondary = CyanLight,
    onSecondary = Color(0xFF090D16),
    secondaryContainer = CyanDarkContainer,
    onSecondaryContainer = CyanOnDarkContainer,
    
    tertiary = IrisLight,
    onTertiary = Color(0xFF090D16),
    tertiaryContainer = IrisDarkContainer,
    onTertiaryContainer = IrisOnDarkContainer,
    
    background = FoundationDarkBackground,
    onBackground = FoundationDarkTextPrimary,
    
    surface = FoundationDarkSurface,
    onSurface = FoundationDarkTextPrimary,
    
    surfaceVariant = FoundationDarkSecondarySurface,
    onSurfaceVariant = FoundationDarkTextSecondary,
    
    outline = FoundationDarkBorder,
    outlineVariant = FoundationDarkSecondarySurface,
    
    error = CoralLight,
    onError = Color(0xFF090D16),
    errorContainer = CoralDarkContainer,
    onErrorContainer = CoralOnDarkContainer
)

private val LightColorScheme = lightColorScheme(
    primary = IndigoPrimary,
    onPrimary = Color.White,
    primaryContainer = IndigoSoft,
    onPrimaryContainer = Color(0xFF312E81),
    
    secondary = CyanPrimary,
    onSecondary = Color.White,
    secondaryContainer = CyanSoft,
    onSecondaryContainer = Color(0xFF0369A1),
    
    tertiary = IrisPrimary,
    onTertiary = Color.White,
    tertiaryContainer = IrisSoft,
    onTertiaryContainer = Color(0xFF581C87),
    
    background = FoundationLightBackground,
    onBackground = FoundationLightTextPrimary,
    
    surface = FoundationLightSurface,
    onSurface = FoundationLightTextPrimary,
    
    surfaceVariant = FoundationLightSoftSurface,
    onSurfaceVariant = FoundationLightTextSecondary,
    
    outline = FoundationLightBorder,
    outlineVariant = FoundationLightSubtleSurface,
    
    error = CoralPrimary,
    onError = Color.White,
    errorContainer = CoralSoft,
    onErrorContainer = Color(0xFF9F1239)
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
        AchieverColors(
            primary = IndigoLight,
            onPrimary = Color(0xFF090D16),
            primaryContainer = IndigoDarkContainer,
            onPrimaryContainer = IndigoOnDarkContainer,
            
            secondary = CyanLight,
            onSecondary = Color(0xFF090D16),
            secondaryContainer = CyanDarkContainer,
            onSecondaryContainer = CyanOnDarkContainer,
            
            tertiary = IrisLight,
            onTertiary = Color(0xFF090D16),
            tertiaryContainer = IrisDarkContainer,
            onTertiaryContainer = IrisOnDarkContainer,
            
            coral = CoralLight,
            coralContainer = CoralDarkContainer,
            onCoralContainer = CoralOnDarkContainer,
            
            gold = GoldLight,
            goldContainer = GoldDarkContainer,
            onGoldContainer = GoldOnDarkContainer,
            
            emerald = EmeraldLight,
            emeraldContainer = EmeraldDarkContainer,
            onEmeraldContainer = EmeraldOnDarkContainer,
            
            peach = PeachLight,
            peachContainer = PeachDarkContainer,
            onPeachContainer = PeachOnDarkContainer,
            
            aqua = CyanLight,
            aquaContainer = CyanDarkContainer,
            
            background = FoundationDarkBackground,
            surface = FoundationDarkSurface,
            surfaceVariant = FoundationDarkSecondarySurface,
            border = FoundationDarkBorder,
            textPrimary = FoundationDarkTextPrimary,
            textSecondary = FoundationDarkTextSecondary,
            textMuted = FoundationDarkTextMuted,
            
            green = EmeraldLight,
            greenContainer = EmeraldDarkContainer,
            blue = IndigoLight,
            blueContainer = IndigoDarkContainer,
            purple = IrisLight,
            purpleContainer = IrisDarkContainer,
            sky = CyanLight,
            skyContainer = CyanDarkContainer
        )
    } else {
        AchieverColors(
            primary = IndigoPrimary,
            onPrimary = Color.White,
            primaryContainer = IndigoSoft,
            onPrimaryContainer = Color(0xFF312E81),
            
            secondary = CyanPrimary,
            onSecondary = Color.White,
            secondaryContainer = CyanSoft,
            onSecondaryContainer = Color(0xFF0369A1),
            
            tertiary = IrisPrimary,
            onTertiary = Color.White,
            tertiaryContainer = IrisSoft,
            onTertiaryContainer = Color(0xFF581C87),
            
            coral = CoralPrimary,
            coralContainer = CoralSoft,
            onCoralContainer = Color(0xFF9F1239),
            
            gold = GoldPrimary,
            goldContainer = GoldSoft,
            onGoldContainer = Color(0xFF78350F),
            
            emerald = EmeraldPrimary,
            emeraldContainer = EmeraldSoft,
            onEmeraldContainer = Color(0xFF064E3B),
            
            peach = PeachPrimary,
            peachContainer = PeachSoft,
            onPeachContainer = Color(0xFF7C2D12),
            
            aqua = CyanPrimary,
            aquaContainer = CyanSoft,
            
            background = FoundationLightBackground,
            surface = FoundationLightSurface,
            surfaceVariant = FoundationLightSoftSurface,
            border = FoundationLightBorder,
            textPrimary = FoundationLightTextPrimary,
            textSecondary = FoundationLightTextSecondary,
            textMuted = FoundationLightTextMuted,
            
            green = EmeraldPrimary,
            greenContainer = EmeraldSoft,
            blue = IndigoPrimary,
            blueContainer = IndigoSoft,
            purple = IrisPrimary,
            purpleContainer = IrisSoft,
            sky = CyanPrimary,
            skyContainer = CyanSoft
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
