package com.example.ui.theme

import androidx.compose.ui.graphics.Color

// ============================================================
// ACHIEVER — 60/20/10 EXPRESSIVE & PREMIUM COLOR SYSTEM
// Colorful, premium, optimistic, creative, intelligent, and warm.
// ZERO GREEN BRANDING.
// ============================================================

// ------------------------------------------------------------
// 60% FOUNDATION (Warm Neutrals)
// ------------------------------------------------------------

// Light Mode Neutrals
val FoundationLightBackground = Color(0xFFFAF8F4)
val FoundationLightSurface = Color(0xFFFFFFFF)
val FoundationLightSoftSurface = Color(0xFFF3F0EB)
val FoundationLightSubtleSurface = Color(0xFFECE9E4)
val FoundationLightBorder = Color(0xFFE4E0D9)
val FoundationLightTextPrimary = Color(0xFF24222A)
val FoundationLightTextSecondary = Color(0xFF6F6B73)
val FoundationLightTextMuted = Color(0xFF9A969D)

// Dark Mode Neutrals
val FoundationDarkBackground = Color(0xFF111014)
val FoundationDarkSurface = Color(0xFF18171C)
val FoundationDarkSecondarySurface = Color(0xFF211F25)
val FoundationDarkElevatedSurface = Color(0xFF29262E)
val FoundationDarkBorder = Color(0xFF34313A)
val FoundationDarkTextPrimary = Color(0xFFF7F5F2)
val FoundationDarkTextSecondary = Color(0xFFBDB8C0)
val FoundationDarkTextMuted = Color(0xFF858089)

// ------------------------------------------------------------
// 20% MAIN COLOR IDENTITY (Coral, Blue, Lavender)
// ------------------------------------------------------------

// CORAL (Goals, Reviews, Key Milestones)
val CoralPrimary = Color(0xFFF0645A)
val CoralLight = Color(0xFFFF7F73)
val CoralSoft = Color(0xFFFFF1EE)
val CoralDarkContainer = Color(0xFF381F1E)
val CoralOnDarkContainer = Color(0xFFFFD9D6)

// BLUE (Tasks, Focus, Actions, Core Navigation)
val BluePrimary = Color(0xFF4A91E8)
val BlueLight = Color(0xFF72AEF5)
val BlueSoft = Color(0xFFEFF7FF)
val BlueDarkContainer = Color(0xFF1A283D)
val BlueOnDarkContainer = Color(0xFFD4E7FF)

// LAVENDER (Skills, Learning, Insights, AI Coach)
val LavenderPrimary = Color(0xFF9075D1)
val LavenderLight = Color(0xFFAA92E5)
val LavenderSoft = Color(0xFFF7F3FF)
val LavenderDarkContainer = Color(0xFF292038)
val LavenderOnDarkContainer = Color(0xFFEADBFF)

// ------------------------------------------------------------
// 10% ACCENT COLORS (Peach, Gold, Aqua)
// ------------------------------------------------------------

// PEACH (Habits, Streaks, Daily Routine)
val PeachPrimary = Color(0xFFF5A06F)
val PeachSoft = Color(0xFFFFF0E5)
val PeachDarkContainer = Color(0xFF37231A)
val PeachOnDarkContainer = Color(0xFFFFE0D0)

// GOLD (Achievements, Badges, Celebrations, Highlights)
val GoldPrimary = Color(0xFFF4C84A)
val GoldSoft = Color(0xFFFFF7D9)
val GoldDarkContainer = Color(0xFF362C14)
val GoldOnDarkContainer = Color(0xFFFFEFA8)

// AQUA (Calendar, Resources, Timelines, Planning)
val AquaPrimary = Color(0xFF54C8C2)
val AquaSoft = Color(0xFFE5F8F7)
val AquaDarkContainer = Color(0xFF142C2A)
val AquaOnDarkContainer = Color(0xFFD0F4F2)

// ------------------------------------------------------------
// SEMANTIC FEATURE MAPPINGS
// ------------------------------------------------------------
val ColorGoals = CoralPrimary
val ColorTasks = BluePrimary
val ColorSkills = LavenderPrimary
val ColorHabits = PeachPrimary
val ColorCalendar = AquaPrimary
val ColorAchievements = GoldPrimary
val ColorFocus = BluePrimary
val ColorInsights = LavenderPrimary
val ColorAiCoach = LavenderPrimary
val ColorReviews = CoralPrimary
val ColorResources = AquaPrimary

// Category Badges (Expressive Palette - Zero Green)
val CategoryCareer = BluePrimary
val CategoryEducation = LavenderPrimary
val CategoryHealth = CoralPrimary
val CategoryFinance = AquaPrimary
val CategoryBusiness = PeachPrimary
val CategoryPersonal = LavenderPrimary
val CategoryRelationships = CoralLight
val CategoryTravel = AquaPrimary
val CategoryCreativity = GoldPrimary
val CategoryOther = FoundationLightTextSecondary

// ------------------------------------------------------------
// COMPATIBILITY ALIASES (ZERO GREEN BRANDING)
// Maps legacy green and token names to the vibrant Achiever system
// ------------------------------------------------------------
val PrimaryGreen = BluePrimary
val DarkGreen = Color(0xFF2A72CC)
val SoftGreen = BlueSoft
val PaleGreen = BlueSoft

val WarmIvory = FoundationLightBackground
val WarmCream = FoundationLightSoftSurface
val White = FoundationLightSurface

val SoftSky = AquaSoft
val SkyBlue = AquaPrimary
val SoftSunrise = GoldSoft
val SoftYellow = GoldPrimary
val SoftCoral = CoralPrimary
val SoftLavender = LavenderSoft

val PrimaryText = FoundationLightTextPrimary
val SecondaryText = FoundationLightTextSecondary
val MutedText = FoundationLightTextMuted

val SoftBorder = FoundationLightBorder
val SubtleDivider = FoundationLightSubtleSurface
val CardHighlight = FoundationLightSoftSurface

val SageGreenPrimary = BluePrimary
val SageGreenHover = DarkGreen
val SageGreenLight = BlueSoft
val SageGreenBorder = SoftBorder

val CalmSkyBlue = AquaPrimary
val CalmSkyBlueLight = AquaSoft
val CalmSkyBlueBorder = AquaSoft

val SunriseYellow = GoldSoft
val SunriseYellowLight = GoldPrimary
val SunriseYellowBorder = GoldSoft

val NaturalSuccess = BluePrimary
val NaturalSuccessLight = BlueSoft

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

val PrimaryIndigo = LavenderPrimary
val PrimaryIndigoDark = Color(0xFF6B4FB3)
val SecondaryBlue = BluePrimary
val SecondaryBlueDark = Color(0xFF2A72CC)
val WarningAmber = GoldPrimary
val SuccessGreen = BluePrimary
val DangerRed = CoralPrimary
