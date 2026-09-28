package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ============================================================
// MODERN SQUIRCLE GEOMETRY & CORNER RADII
// Crisp, modern, tactile card curvatures matching modern UI standards
// ============================================================

val RadiusExtraSmall = 8.dp
val RadiusSmall = 12.dp
val RadiusMedium = 16.dp
val RadiusLarge = 24.dp
val RadiusExtraLarge = 32.dp

val AchieverShapes = Shapes(
    extraSmall = RoundedCornerShape(RadiusExtraSmall),
    small = RoundedCornerShape(RadiusSmall),
    medium = RoundedCornerShape(RadiusMedium),
    large = RoundedCornerShape(RadiusLarge),
    extraLarge = RoundedCornerShape(RadiusExtraLarge)
)
