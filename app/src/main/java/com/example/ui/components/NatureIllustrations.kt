package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.AchieverTheme

// ============================================================
// ACHIEVER NATURAL GROWTH — VECTOR NATURE ILLUSTRATIONS
// Lightweight, responsive, high-contrast, scalable vector artwork
// ============================================================

/**
 * The signature Achiever sprout / leaf mark (two organic leaves)
 */
@Composable
fun AchieverLeafLogo(
    modifier: Modifier = Modifier.size(64.dp),
    tint: Color = Color.Unspecified
) {
    val effectiveTint = if (tint != Color.Unspecified) tint else MaterialTheme.colorScheme.primary
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Stem
        val stemPath = Path().apply {
            moveTo(w * 0.42f, h * 0.88f)
            cubicTo(w * 0.45f, h * 0.70f, w * 0.48f, h * 0.50f, w * 0.50f, h * 0.35f)
        }
        drawPath(
            path = stemPath,
            color = effectiveTint,
            style = Stroke(width = w * 0.06f, cap = StrokeCap.Round)
        )

        // Right / Main Leaf
        val rightLeaf = Path().apply {
            moveTo(w * 0.48f, h * 0.45f)
            cubicTo(w * 0.65f, h * 0.38f, w * 0.88f, h * 0.20f, w * 0.88f, h * 0.12f)
            cubicTo(w * 0.75f, h * 0.10f, w * 0.52f, h * 0.22f, w * 0.46f, h * 0.42f)
            close()
        }
        drawPath(
            path = rightLeaf,
            brush = Brush.linearGradient(
                colors = listOf(effectiveTint, effectiveTint.copy(alpha = 0.85f)),
                start = Offset(w * 0.46f, h * 0.45f),
                end = Offset(w * 0.88f, h * 0.12f)
            ),
            style = Fill
        )

        // Left / Secondary Leaf
        val leftLeaf = Path().apply {
            moveTo(w * 0.46f, h * 0.55f)
            cubicTo(w * 0.30f, h * 0.50f, w * 0.14f, h * 0.32f, w * 0.18f, h * 0.22f)
            cubicTo(w * 0.28f, h * 0.22f, w * 0.42f, h * 0.38f, w * 0.46f, h * 0.52f)
            close()
        }
        drawPath(
            path = leftLeaf,
            color = effectiveTint.copy(alpha = 0.80f),
            style = Fill
        )
    }
}

/**
 * Serene Mountain Valley & Sunrise Illustration (Splash, Daily Review, Focus Mode)
 */
@Composable
fun SereneMountainLandscape(
    modifier: Modifier = Modifier
) {
    val colors = AchieverTheme.colors
    val skyBg = MaterialTheme.colorScheme.surfaceVariant
    val sunColor = colors.gold
    val mountainFar = colors.secondary.copy(alpha = 0.45f)
    val mountainMid = colors.primary.copy(alpha = 0.60f)
    val ridgeFore = colors.primary.copy(alpha = 0.90f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(sunColor.copy(alpha = 0.25f), skyBg.copy(alpha = 0.6f), skyBg),
                startY = 0f,
                endY = h
            )
        )

        // 2. Rising Sun
        drawCircle(
            color = sunColor.copy(alpha = 0.6f),
            radius = w * 0.22f,
            center = Offset(w * 0.5f, h * 0.38f)
        )

        // 3. Distant Misty Mountain Layers
        val distantMountain = Path().apply {
            moveTo(0f, h * 0.55f)
            cubicTo(w * 0.25f, h * 0.42f, w * 0.40f, h * 0.45f, w * 0.55f, h * 0.38f)
            cubicTo(w * 0.70f, h * 0.32f, w * 0.85f, h * 0.42f, w, h * 0.48f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = distantMountain,
            color = mountainFar,
            style = Fill
        )

        // 4. Midground Hills
        val midHills = Path().apply {
            moveTo(0f, h * 0.62f)
            cubicTo(w * 0.30f, h * 0.56f, w * 0.50f, h * 0.68f, w * 0.75f, h * 0.58f)
            cubicTo(w * 0.88f, h * 0.52f, w * 0.95f, h * 0.60f, w, h * 0.62f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = midHills,
            color = mountainMid,
            style = Fill
        )

        // 5. Foreground Ridge
        val foreHills = Path().apply {
            moveTo(0f, h * 0.74f)
            cubicTo(w * 0.20f, h * 0.68f, w * 0.45f, h * 0.76f, w * 0.65f, h * 0.70f)
            cubicTo(w * 0.82f, h * 0.65f, w * 0.92f, h * 0.72f, w, h * 0.75f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = foreHills,
            color = ridgeFore,
            style = Fill
        )

        // 6. Silhouette Pine Trees
        drawPineTree(Offset(w * 0.12f, h * 0.70f), w * 0.08f, h * 0.16f, ridgeFore)
        drawPineTree(Offset(w * 0.18f, h * 0.72f), w * 0.06f, h * 0.13f, ridgeFore)
        drawPineTree(Offset(w * 0.82f, h * 0.68f), w * 0.09f, h * 0.18f, ridgeFore)
        drawPineTree(Offset(w * 0.88f, h * 0.71f), w * 0.07f, h * 0.14f, ridgeFore)
    }
}

/**
 * Onboarding Hiker Overlooking Sunrise Valley
 */
@Composable
fun HikerPeacefulIllustration(
    modifier: Modifier = Modifier
) {
    val colors = AchieverTheme.colors
    val skyBg = MaterialTheme.colorScheme.surfaceVariant
    val onSurfaceColor = MaterialTheme.colorScheme.onSurface
    val sunColor = colors.gold
    val mountainFar = colors.secondary.copy(alpha = 0.45f)
    val mountainMid = colors.primary.copy(alpha = 0.65f)
    val ridgeFore = colors.primary.copy(alpha = 0.95f)

    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Sky Gradient
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(sunColor.copy(alpha = 0.25f), skyBg.copy(alpha = 0.6f), skyBg),
                startY = 0f,
                endY = h
            )
        )

        // 2. Sun Glow
        drawCircle(
            color = sunColor.copy(alpha = 0.5f),
            radius = w * 0.25f,
            center = Offset(w * 0.65f, h * 0.30f)
        )

        // 3. Valley Mountain Layer
        val valleyMountain = Path().apply {
            moveTo(0f, h * 0.45f)
            cubicTo(w * 0.35f, h * 0.32f, w * 0.55f, h * 0.40f, w, h * 0.28f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = valleyMountain,
            color = mountainFar,
            style = Fill
        )

        // 4. Overlook Cliff
        val cliffPath = Path().apply {
            moveTo(0f, h * 0.52f)
            cubicTo(w * 0.30f, h * 0.55f, w * 0.48f, h * 0.62f, w * 0.60f, h * 0.72f)
            lineTo(w * 0.52f, h)
            lineTo(0f, h)
            close()
        }
        drawPath(
            path = cliffPath,
            color = mountainMid,
            style = Fill
        )

        // 5. Right Foreground Slope
        val rightSlope = Path().apply {
            moveTo(w * 0.45f, h)
            cubicTo(w * 0.65f, h * 0.85f, w * 0.80f, h * 0.78f, w, h * 0.72f)
            lineTo(w, h)
            close()
        }
        drawPath(
            path = rightSlope,
            color = ridgeFore,
            style = Fill
        )

        // 6. Silhouette Hiker on Cliff Edge
        val hikerCenter = Offset(w * 0.42f, h * 0.54f)
        val hikerScale = w * 0.05f

        // Head
        drawCircle(
            color = onSurfaceColor,
            radius = hikerScale * 0.45f,
            center = Offset(hikerCenter.x, hikerCenter.y - hikerScale * 1.5f)
        )
        // Body / Torso
        val torso = Path().apply {
            moveTo(hikerCenter.x - hikerScale * 0.5f, hikerCenter.y - hikerScale * 0.9f)
            lineTo(hikerCenter.x + hikerScale * 0.5f, hikerCenter.y - hikerScale * 0.9f)
            lineTo(hikerCenter.x + hikerScale * 0.4f, hikerCenter.y + hikerScale * 0.3f)
            lineTo(hikerCenter.x - hikerScale * 0.4f, hikerCenter.y + hikerScale * 0.3f)
            close()
        }
        drawPath(path = torso, color = onSurfaceColor, style = Fill)
        // Backpack
        drawRoundRect(
            color = colors.coral,
            topLeft = Offset(hikerCenter.x - hikerScale * 0.9f, hikerCenter.y - hikerScale * 0.85f),
            size = Size(hikerScale * 0.55f, hikerScale * 0.9f),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(4f, 4f)
        )
        // Legs
        drawLine(
            color = onSurfaceColor,
            start = Offset(hikerCenter.x - hikerScale * 0.25f, hikerCenter.y + hikerScale * 0.3f),
            end = Offset(hikerCenter.x - hikerScale * 0.35f, hikerCenter.y + hikerScale * 1.4f),
            strokeWidth = hikerScale * 0.35f,
            cap = StrokeCap.Round
        )
        drawLine(
            color = onSurfaceColor,
            start = Offset(hikerCenter.x + hikerScale * 0.25f, hikerCenter.y + hikerScale * 0.3f),
            end = Offset(hikerCenter.x + hikerScale * 0.35f, hikerCenter.y + hikerScale * 1.4f),
            strokeWidth = hikerScale * 0.35f,
            cap = StrokeCap.Round
        )
    }
}

private fun DrawScope.drawPineTree(base: Offset, width: Float, height: Float, color: Color) {
    val treePath = Path().apply {
        // Tier 1 (Top)
        moveTo(base.x, base.y - height)
        lineTo(base.x + width * 0.35f, base.y - height * 0.65f)
        lineTo(base.x - width * 0.35f, base.y - height * 0.65f)
        close()
        // Tier 2 (Middle)
        moveTo(base.x, base.y - height * 0.75f)
        lineTo(base.x + width * 0.50f, base.y - height * 0.35f)
        lineTo(base.x - width * 0.50f, base.y - height * 0.35f)
        close()
        // Tier 3 (Base)
        moveTo(base.x, base.y - height * 0.45f)
        lineTo(base.x + width * 0.65f, base.y)
        lineTo(base.x - width * 0.65f, base.y)
        close()
    }
    drawPath(path = treePath, color = color, style = Fill)
}
