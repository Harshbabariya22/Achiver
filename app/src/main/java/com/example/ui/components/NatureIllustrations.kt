package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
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
import com.example.ui.theme.DarkGreen
import com.example.ui.theme.PaleGreen
import com.example.ui.theme.PrimaryGreen
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SoftCoral
import com.example.ui.theme.SoftGreen
import com.example.ui.theme.SoftSky
import com.example.ui.theme.SoftSunrise
import com.example.ui.theme.SoftYellow
import com.example.ui.theme.WarmCream
import com.example.ui.theme.WarmIvory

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
    tint: Color = PrimaryGreen
) {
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
            color = tint,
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
                colors = listOf(tint, tint.copy(alpha = 0.85f)),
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
            color = tint.copy(alpha = 0.80f),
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
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // 1. Soft Warm Sunrise Sky
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(SoftYellow.copy(alpha = 0.6f), WarmCream, WarmIvory),
                startY = 0f,
                endY = h
            )
        )

        // 2. Rising Sun
        drawCircle(
            color = SoftSunrise.copy(alpha = 0.7f),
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
            color = SoftSky.copy(alpha = 0.75f),
            style = Fill
        )

        // 4. Midground Soft Sage Hills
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
            color = SoftGreen,
            style = Fill
        )

        // 5. Foreground Forest Ridge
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
            color = DarkGreen.copy(alpha = 0.85f),
            style = Fill
        )

        // 6. Silhouette Pine Trees
        drawPineTree(Offset(w * 0.12f, h * 0.70f), w * 0.08f, h * 0.16f, DarkGreen)
        drawPineTree(Offset(w * 0.18f, h * 0.72f), w * 0.06f, h * 0.13f, DarkGreen)
        drawPineTree(Offset(w * 0.82f, h * 0.68f), w * 0.09f, h * 0.18f, DarkGreen)
        drawPineTree(Offset(w * 0.88f, h * 0.71f), w * 0.07f, h * 0.14f, DarkGreen)
    }
}

/**
 * Onboarding Hiker Overlooking Sunrise Valley
 */
@Composable
fun HikerPeacefulIllustration(
    modifier: Modifier = Modifier
) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Sky & Sunrise Glow
        drawRect(
            brush = Brush.verticalGradient(
                colors = listOf(SoftYellow.copy(alpha = 0.5f), WarmCream, WarmIvory),
                startY = 0f,
                endY = h
            )
        )

        // Warm sun
        drawCircle(
            color = SoftSunrise.copy(alpha = 0.8f),
            radius = w * 0.20f,
            center = Offset(w * 0.72f, h * 0.28f)
        )

        // Rolling Valley
        val valley = Path().apply {
            moveTo(0f, h * 0.58f)
            cubicTo(w * 0.35f, h * 0.48f, w * 0.65f, h * 0.55f, w, h * 0.48f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = valley, color = SoftGreen.copy(alpha = 0.85f))

        // Foreground Rock Cliff where the hiker sits
        val cliff = Path().apply {
            moveTo(0f, h * 0.45f)
            cubicTo(w * 0.25f, h * 0.46f, w * 0.42f, h * 0.56f, w * 0.52f, h * 0.68f)
            cubicTo(w * 0.56f, h * 0.74f, w * 0.58f, h * 0.85f, w * 0.58f, h)
            lineTo(0f, h)
            close()
        }
        drawPath(path = cliff, color = DarkGreen)

        // Seated Hiker Silhouette
        val hikerCenter = Offset(w * 0.34f, h * 0.45f)
        // Head
        drawCircle(
            color = Color(0xFF2A231C),
            radius = w * 0.035f,
            center = Offset(hikerCenter.x, hikerCenter.y - h * 0.08f)
        )
        // Torso / Backpack
        val body = Path().apply {
            moveTo(hikerCenter.x - w * 0.03f, hikerCenter.y - h * 0.045f)
            lineTo(hikerCenter.x + w * 0.04f, hikerCenter.y - h * 0.04f)
            lineTo(hikerCenter.x + w * 0.05f, hikerCenter.y + h * 0.02f)
            lineTo(hikerCenter.x - w * 0.04f, hikerCenter.y + h * 0.02f)
            close()
        }
        drawPath(path = body, color = Color(0xFF384A3E))

        // Seated legs
        val legs = Path().apply {
            moveTo(hikerCenter.x - w * 0.02f, hikerCenter.y + h * 0.02f)
            lineTo(hikerCenter.x + w * 0.08f, hikerCenter.y + h * 0.04f)
            lineTo(hikerCenter.x + w * 0.09f, hikerCenter.y + h * 0.09f)
            lineTo(hikerCenter.x + w * 0.06f, hikerCenter.y + h * 0.09f)
            lineTo(hikerCenter.x + w * 0.04f, hikerCenter.y + h * 0.05f)
            close()
        }
        drawPath(path = legs, color = Color(0xFF233228))

        // Backpack on back
        drawCircle(
            color = Color(0xFF4A6856),
            radius = w * 0.04f,
            center = Offset(hikerCenter.x - w * 0.035f, hikerCenter.y - h * 0.02f)
        )
    }
}

private fun DrawScope.drawPineTree(
    base: Offset,
    treeWidth: Float,
    treeHeight: Float,
    color: Color
) {
    val tree = Path().apply {
        moveTo(base.x, base.y - treeHeight)
        lineTo(base.x + treeWidth / 2f, base.y)
        lineTo(base.x - treeWidth / 2f, base.y)
        close()
    }
    drawPath(path = tree, color = color)
}
