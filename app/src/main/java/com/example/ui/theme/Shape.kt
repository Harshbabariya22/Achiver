package com.example.ui.theme

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

// ============================================================
// BOTANICAL WELLNESS ORGANIC SHAPES
// Matching the rounded, soft, friendly lifestyle card design
// ============================================================

val RadiusSmall = 12.dp
val RadiusMedium = 20.dp
val RadiusLarge = 28.dp
val RadiusExtraLarge = 36.dp

val AchieverShapes = Shapes(
    extraSmall = RoundedCornerShape(8.dp),
    small = RoundedCornerShape(RadiusSmall),
    medium = RoundedCornerShape(RadiusMedium),
    large = RoundedCornerShape(RadiusLarge),
    extraLarge = RoundedCornerShape(RadiusExtraLarge)
)
