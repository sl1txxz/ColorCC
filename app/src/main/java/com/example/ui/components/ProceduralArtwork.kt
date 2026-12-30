package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path

/**
 * Self-contained procedural wallpapers and album art so ColorCC renders crisp,
 * high-DPI visuals without requiring external binary JPG drawables.
 */
@Composable
fun EmberWallpaperCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF14050B),
                0.35f to Color(0xFF280814),
                0.72f to Color(0xFF1E080D),
                1.0f to Color(0xFF13060C)
            )
        )
        // Upper-left deep ruby wash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xB3591326), Color.Transparent),
                center = Offset(w * 0.22f, h * 0.16f),
                radius = w * 0.95f
            ),
            center = Offset(w * 0.22f, h * 0.16f),
            radius = w * 0.95f
        )
        // Warm crimson-amber ember core
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xD9D44914), Color(0x667C1922), Color.Transparent),
                center = Offset(w * 0.48f, h * 0.72f),
                radius = w * 0.85f
            ),
            center = Offset(w * 0.48f, h * 0.72f),
            radius = w * 0.85f
        )
        // Dark obsidian pocket for strong glass card contrast in center
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xBF0B080E), Color.Transparent),
                center = Offset(w * 0.62f, h * 0.38f),
                radius = w * 0.56f
            ),
            center = Offset(w * 0.62f, h * 0.38f),
            radius = w * 0.56f
        )
        // Bottom-right soft peach and violet bokeh orbs
        val orbs = listOf(
            Triple(Offset(w * 0.88f, h * 0.68f), w * 0.24f, Color(0x66E8B4AE)),
            Triple(Offset(w * 0.78f, h * 0.76f), w * 0.20f, Color(0x70E5A99F)),
            Triple(Offset(w * 0.95f, h * 0.84f), w * 0.28f, Color(0xB8E07BFF)),
            Triple(Offset(w * 0.64f, h * 0.94f), w * 0.26f, Color(0x66DDA0A6))
        )
        orbs.forEach { (center, radius, color) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color, color.copy(alpha = color.alpha * 0.45f), Color.Transparent),
                    center = center,
                    radius = radius
                ),
                center = center,
                radius = radius
            )
        }
    }
}

@Composable
fun AuroraWallpaperCanvas(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF060B24),
                0.5f to Color(0xFF0D1438),
                1.0f to Color(0xFF080E1E)
            )
        )
        // Deep violet upper-left curtain
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xB86231B8), Color(0x4D302580), Color.Transparent),
                center = Offset(w * 0.28f, h * 0.30f),
                radius = w * 0.82f
            ),
            center = Offset(w * 0.28f, h * 0.30f),
            radius = w * 0.82f
        )
        // Bright cyan ribbon sweeping diagonally
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xCC3CE8E0), Color(0x592A7FC9), Color.Transparent),
                center = Offset(w * 0.74f, h * 0.42f),
                radius = w * 0.64f
            ),
            center = Offset(w * 0.74f, h * 0.42f),
            radius = w * 0.64f
        )
        // Coral-peach aurora flare
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xCCF28674), Color(0x40A44286), Color.Transparent),
                center = Offset(w * 0.58f, h * 0.48f),
                radius = w * 0.46f
            ),
            center = Offset(w * 0.58f, h * 0.48f),
            radius = w * 0.46f
        )
        // Soft teal lower wash
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0x9935B8C4), Color.Transparent),
                center = Offset(w * 0.24f, h * 0.88f),
                radius = w * 0.58f
            ),
            center = Offset(w * 0.24f, h * 0.88f),
            radius = w * 0.58f
        )
        // Deep navy foreground pocket for contrast
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xB3070B1F), Color.Transparent),
                center = Offset(w * 0.46f, h * 0.72f),
                radius = w * 0.45f
            ),
            center = Offset(w * 0.46f, h * 0.72f),
            radius = w * 0.45f
        )
    }
}

@Composable
fun ProceduralAlbumArt(
    artKey: String,
    modifier: Modifier = Modifier
) {
    if (artKey == "ocean") {
        OceanSunsetArt(modifier = modifier)
    } else {
        MidnightSkylineArt(modifier = modifier)
    }
}

@Composable
private fun OceanSunsetArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val horizonY = h * 0.52f

        // Twilight sky
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF21132E),
                0.26f to Color(0xFF5D264A),
                0.44f to Color(0xFFD95645),
                0.53f to Color(0xFFFFB266),
                1.0f to Color(0xFF100B1C)
            )
        )
        // Sunset glow & sun disk
        drawCircle(
            brush = Brush.radialGradient(
                colors = listOf(Color(0xFFFFE599), Color(0xB3FF6E4A), Color.Transparent),
                center = Offset(w * 0.5f, horizonY - h * 0.04f),
                radius = w * 0.46f
            ),
            center = Offset(w * 0.5f, horizonY - h * 0.04f),
            radius = w * 0.46f
        )
        drawCircle(
            color = Color(0xFFFFF1B8),
            radius = minOf(w, h) * 0.095f,
            center = Offset(w * 0.5f, horizonY - h * 0.03f)
        )
        // Ocean body
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF391E3C),
                0.35f to Color(0xFF1B1228),
                1.0f to Color(0xFF0A0812)
            ),
            topLeft = Offset(0f, horizonY),
            size = Size(w, h - horizonY)
        )
        // Shimmering sun reflection ripples
        val shimmerLines = listOf(0.03f to 0.14f, 0.09f to 0.19f, 0.16f to 0.13f, 0.24f to 0.21f, 0.34f to 0.16f)
        shimmerLines.forEachIndexed { idx, (dy, widthFrac) ->
            val y = horizonY + h * dy
            val rw = w * widthFrac
            drawRoundRect(
                color = if (idx % 2 == 0) Color(0xD9FFD078) else Color(0xB3FF7852),
                topLeft = Offset((w - rw) / 2f, y),
                size = Size(rw, (h * 0.018f).coerceAtLeast(2f)),
                cornerRadius = CornerRadius(4f, 4f)
            )
        }
        // Layered ocean wave crests
        val backWave = Path().apply {
            moveTo(0f, horizonY + h * 0.14f)
            quadraticTo(w * 0.25f, horizonY + h * 0.06f, w * 0.52f, horizonY + h * 0.16f)
            quadraticTo(w * 0.78f, horizonY + h * 0.24f, w, horizonY + h * 0.12f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(backWave, color = Color(0x99120A20))

        val frontWave = Path().apply {
            moveTo(0f, horizonY + h * 0.28f)
            quadraticTo(w * 0.30f, horizonY + h * 0.36f, w * 0.62f, horizonY + h * 0.24f)
            quadraticTo(w * 0.84f, horizonY + h * 0.18f, w, horizonY + h * 0.30f)
            lineTo(w, h)
            lineTo(0f, h)
            close()
        }
        drawPath(frontWave, color = Color(0xCC0D0916))
    }
}

@Composable
private fun MidnightSkylineArt(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height

        // Dreamy indigo-to-violet sky
        drawRect(
            brush = Brush.verticalGradient(
                0.0f to Color(0xFF1A1F5E),
                0.42f to Color(0xFF5A399E),
                0.70f to Color(0xFFB56BD0),
                0.86f to Color(0xFFF39BB5),
                1.0f to Color(0xFF19123B)
            )
        )
        // Pastel cloud glows
        val clouds = listOf(
            Triple(Offset(w * 0.22f, h * 0.44f), w * 0.38f, Color(0x8CD58CF5)),
            Triple(Offset(w * 0.78f, h * 0.50f), w * 0.42f, Color(0x80B578F0)),
            Triple(Offset(w * 0.50f, h * 0.68f), w * 0.46f, Color(0x99FF9FC4)),
            Triple(Offset(w * 0.70f, h * 0.24f), w * 0.24f, Color(0x6684D5FF))
        )
        clouds.forEach { (center, radius, color) ->
            drawCircle(
                brush = Brush.radialGradient(
                    colors = listOf(color, Color.Transparent),
                    center = center,
                    radius = radius
                ),
                center = center,
                radius = radius
            )
        }
        // Subtle bokeh stars
        val stars = listOf(
            Offset(0.14f, 0.16f), Offset(0.32f, 0.10f), Offset(0.56f, 0.14f),
            Offset(0.76f, 0.20f), Offset(0.88f, 0.12f), Offset(0.42f, 0.28f),
            Offset(0.18f, 0.34f), Offset(0.64f, 0.36f), Offset(0.84f, 0.38f),
            Offset(0.26f, 0.52f), Offset(0.48f, 0.46f), Offset(0.72f, 0.56f)
        )
        stars.forEachIndexed { idx, pt ->
            val radius = if (idx % 4 == 0) minOf(w, h) * 0.018f else minOf(w, h) * 0.008f
            drawCircle(
                color = Color.White.copy(alpha = if (idx % 3 == 0) 0.90f else 0.55f),
                radius = radius.coerceAtLeast(1.2f),
                center = Offset(pt.x * w, pt.y * h)
            )
        }
        // City skyline silhouettes
        val buildings = listOf(
            Triple(0.00f, 0.14f, 0.28f),
            Triple(0.13f, 0.11f, 0.38f),
            Triple(0.24f, 0.09f, 0.24f),
            Triple(0.33f, 0.12f, 0.44f),
            Triple(0.45f, 0.13f, 0.20f),
            Triple(0.58f, 0.10f, 0.32f),
            Triple(0.68f, 0.14f, 0.40f),
            Triple(0.82f, 0.09f, 0.26f),
            Triple(0.90f, 0.11f, 0.34f)
        )
        buildings.forEachIndexed { idx, (leftF, widthF, heightF) ->
            val left = leftF * w
            val bw = widthF * w
            val bh = heightF * h
            val top = h - bh
            drawRect(
                color = if (idx % 2 == 0) Color(0xFF1D1546) else Color(0xFF281D5C),
                topLeft = Offset(left, top),
                size = Size(bw, bh)
            )
            // Tiny neon accent strip on select rooftops
            if (idx % 3 == 1) {
                drawRect(
                    color = if (idx == 1) Color(0xFF4CE0FF) else Color(0xFFFF69C4),
                    topLeft = Offset(left + bw * 0.15f, top + (h * 0.025f).coerceAtLeast(2f)),
                    size = Size(bw * 0.7f, (h * 0.014f).coerceAtLeast(1.5f))
                )
            }
        }
    }
}
