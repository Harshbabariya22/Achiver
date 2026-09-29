package com.example.ui.theme

import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color

// ============================================================
// ACHIEVER — ULTRA-MODERN HIGH-CONTRAST PALETTE
// Crafted for razor-sharp readability, tactile depth, and
// flawless symmetry between Light Mode and Dark Mode.
// ============================================================

// ------------------------------------------------------------
// 60% FOUNDATION (Porcelain Slate & Obsidian Midnight)
// ------------------------------------------------------------

// Light Mode Foundations
val FoundationLightBackground = Color(0xFFF8FAFC)
val FoundationLightSurface = Color(0xFFFFFFFF)
val FoundationLightSoftSurface = Color(0xFFF1F5F9)
val FoundationLightSubtleSurface = Color(0xFFE2E8F0)
val FoundationLightBorder = Color(0xFFE2E8F0)
val FoundationLightTextPrimary = Color(0xFF0F172A)
val FoundationLightTextSecondary = Color(0xFF475569)
val FoundationLightTextMuted = Color(0xFF94A3B8)

// Dark Mode Foundations (Deep Obsidian Slate)
val FoundationDarkBackground = Color(0xFF090D16)
val FoundationDarkSurface = Color(0xFF111827)
val FoundationDarkSecondarySurface = Color(0xFF1E293B)
val FoundationDarkElevatedSurface = Color(0xFF243248)
val FoundationDarkBorder = Color(0xFF334155)
val FoundationDarkTextPrimary = Color(0xFFF8FAFC)
val FoundationDarkTextSecondary = Color(0xFFCBD5E1) // Highly legible 85% contrast slate
val FoundationDarkTextMuted = Color(0xFF94A3B8)

// ------------------------------------------------------------
// 20% MAIN COLOR IDENTITY (Electric Neo-Indigo, Oceanic Cyan, Radiant Iris)
// ------------------------------------------------------------

// ELECTRIC NEO-INDIGO (Primary Brand, Tasks, Action, Focus)
val IndigoPrimary = Color(0xFF4F46E5)
val IndigoLight = Color(0xFF6366F1)
val IndigoBright = Color(0xFF818CF8)
val IndigoSoft = Color(0xFFEEF2FF)
val IndigoDarkContainer = Color(0xFF1E1B4B)
val IndigoOnDarkContainer = Color(0xFFE0E7FF)

// OCEANIC CYAN (Secondary Brand, Calendar, Timelines, Planning)
val CyanPrimary = Color(0xFF0EA5E9)
val CyanLight = Color(0xFF38BDF8)
val CyanSoft = Color(0xFFE0F2FE)
val CyanDarkContainer = Color(0xFF083344)
val CyanOnDarkContainer = Color(0xFFE0F2FE)

// RADIANT IRIS & LAVENDER (Skills, AI Coach, Deep Insights)
val IrisPrimary = Color(0xFF8B5CF6)
val IrisLight = Color(0xFFA78BFA)
val IrisSoft = Color(0xFFF3E8FF)
val IrisDarkContainer = Color(0xFF2E1065)
val IrisOnDarkContainer = Color(0xFFEDE9FE)

// ------------------------------------------------------------
// 10% ACCENT COLORS (Sunset Coral, Sunrise Gold, Emerald Mint)
// ------------------------------------------------------------

// SUNSET CORAL / ROSE (Goals, Reviews, Critical Deadlines)
val CoralPrimary = Color(0xFFF43F5E)
val CoralLight = Color(0xFFFB7185)
val CoralSoft = Color(0xFFFFF1F2)
val CoralDarkContainer = Color(0xFF4C0519)
val CoralOnDarkContainer = Color(0xFFFFE4E6)

// SUNRISE AMBER & GOLD (Badges, Streaks, Achievements, XP)
val GoldPrimary = Color(0xFFF59E0B)
val GoldLight = Color(0xFFFBBF24)
val GoldSoft = Color(0xFFFEF3C7)
val GoldDarkContainer = Color(0xFF451A03)
val GoldOnDarkContainer = Color(0xFFFEF9C3)

// PEACH FLAME (Habits, Routines, Cadence)
val PeachPrimary = Color(0xFFFB923C)
val PeachLight = Color(0xFFFDBA74)
val PeachSoft = Color(0xFFFFF7ED)
val PeachDarkContainer = Color(0xFF431407)
val PeachOnDarkContainer = Color(0xFFFFEDD5)

// EMERALD MINT (Completed Tasks, Growth, Active Flow)
val EmeraldPrimary = Color(0xFF10B981)
val EmeraldLight = Color(0xFF34D399)
val EmeraldSoft = Color(0xFFECFDF5)
val EmeraldDarkContainer = Color(0xFF064E3B)
val EmeraldOnDarkContainer = Color(0xFFD1FAE5)

// ------------------------------------------------------------
// SEMANTIC FEATURE MAPPINGS
// ------------------------------------------------------------
val ColorGoals = CoralPrimary
val ColorTasks = IndigoPrimary
val ColorSkills = IrisPrimary
val ColorHabits = PeachPrimary
val ColorCalendar = CyanPrimary
val ColorAchievements = GoldPrimary
val ColorFocus = IndigoPrimary
val ColorInsights = IrisPrimary
val ColorAiCoach = IrisPrimary
val ColorReviews = CoralPrimary
val ColorResources = CyanPrimary

// Category Badges (Modern Expressive Palette)
val CategoryCareer = IndigoPrimary
val CategoryEducation = IrisPrimary
val CategoryHealth = CoralPrimary
val CategoryFinance = EmeraldPrimary
val CategoryBusiness = PeachPrimary
val CategoryPersonal = IrisLight
val CategoryRelationships = CoralLight
val CategoryTravel = CyanPrimary
val CategoryCreativity = GoldPrimary
val CategoryOther = FoundationLightTextSecondary

// ------------------------------------------------------------
// MODERN GRADIENTS (Ultra-Sleek Accents)
// ------------------------------------------------------------
val GradientIndigo = Brush.horizontalGradient(listOf(IndigoPrimary, IndigoLight))
val GradientCyan = Brush.horizontalGradient(listOf(CyanPrimary, CyanLight))
val GradientIris = Brush.horizontalGradient(listOf(IrisPrimary, IrisLight))
val GradientSunset = Brush.horizontalGradient(listOf(CoralPrimary, PeachPrimary))
val GradientGold = Brush.horizontalGradient(listOf(GoldPrimary, GoldLight))
val GradientEmerald = Brush.horizontalGradient(listOf(EmeraldPrimary, EmeraldLight))
val GradientModernDarkCard = Brush.verticalGradient(listOf(FoundationDarkSecondarySurface, FoundationDarkSurface))

// ------------------------------------------------------------
// COMPATIBILITY CONSTANTS (Dynamic fallbacks)
// ------------------------------------------------------------
val PrimaryGreen = IndigoPrimary
val DarkGreen = Color(0xFF3730A3)
val SoftGreen = IndigoSoft
val PaleGreen = IndigoSoft

val WarmIvory = FoundationLightBackground
val WarmCream = FoundationLightSoftSurface
val White = FoundationLightSurface

val SoftSky = CyanSoft
val SkyBlue = CyanPrimary
val SoftSunrise = GoldSoft
val SoftYellow = GoldPrimary
val SoftCoral = CoralPrimary
val SoftLavender = IrisSoft

val PrimaryText = FoundationLightTextPrimary
val SecondaryText = FoundationLightTextSecondary
val MutedText = FoundationLightTextMuted

val SoftBorder = FoundationLightBorder
val SubtleDivider = FoundationLightSubtleSurface
val CardHighlight = FoundationLightSoftSurface

val SageGreenPrimary = IndigoPrimary
val SageGreenHover = DarkGreen
val SageGreenLight = IndigoSoft
val SageGreenBorder = SoftBorder

val CalmSkyBlue = CyanPrimary
val CalmSkyBlueLight = CyanSoft
val CalmSkyBlueBorder = CyanSoft

val SunriseYellow = GoldSoft
val SunriseYellowLight = GoldPrimary
val SunriseYellowBorder = GoldSoft

val NaturalSuccess = EmeraldPrimary
val NaturalSuccessLight = EmeraldSoft

val SoftAmber = GoldSoft
val SoftAmberLight = GoldPrimary

val MutedCoral = CoralPrimary
val MutedCoralLight = CoralSoft

val WarmIvoryBackground = FoundationLightBackground
val WarmWhiteSurface = FoundationLightSurface
val WarmLinenVariant = FoundationLightSoftSurface
val SoftWarmBorder = FoundationLightBorder
val SubtleWarmDivider = FoundationLightSubtleSurface

val DeepCharcoalText = FoundationLightTextPrimary
val MutedSlateText = FoundationLightTextSecondary
val SubtlePebbleText = FoundationLightTextMuted

val PrimaryIndigo = IrisPrimary
val PrimaryIndigoDark = Color(0xFF6B4FB3)
val SecondaryBlue = IndigoPrimary
val SecondaryBlueDark = Color(0xFF3730A3)
val WarningAmber = GoldPrimary
val SuccessGreen = EmeraldPrimary
val DangerRed = CoralPrimary
