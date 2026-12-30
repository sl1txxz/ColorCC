package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawWithContent
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.R
import com.example.data.GlassStyle
import com.example.data.LookSettings
import com.example.data.NoneColorMode
import com.example.data.WallpaperPreset
import kotlin.math.abs

@Composable
fun GlassBackdrop(
    wallpaper: WallpaperPreset,
    blurStrength: Float,
    modifier: Modifier = Modifier,
    darkenAlpha: Float = 0.20f,
    dimBrightness: Float = 1f,
    content: @Composable BoxScope.() -> Unit
) {
    val blurDp: Dp = (6f + blurStrength.coerceIn(0f, 1f) * 30f).dp
    val isInspection = LocalInspectionMode.current
    val view = androidx.compose.ui.platform.LocalView.current
    val canUseRenderEffect = android.os.Build.VERSION.SDK_INT >= android.os.Build.VERSION_CODES.S &&
        (isInspection || view.isHardwareAccelerated)
    val blurModifier = if (canUseRenderEffect) {
        Modifier.blur(blurDp, edgeTreatment = BlurredEdgeTreatment.Rectangle)
    } else {
        Modifier
    }

    Box(modifier = modifier.fillMaxSize()) {
        when (wallpaper) {
            WallpaperPreset.EMBER -> {
                val previewPainter = if (isInspection) painterResource(R.drawable.img_wallpaper_ember) else null
                AsyncImage(
                    model = R.drawable.img_wallpaper_ember,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            WallpaperPreset.AURORA -> {
                val previewPainter = if (isInspection) painterResource(R.drawable.img_wallpaper_aurora) else null
                AsyncImage(
                    model = R.drawable.img_wallpaper_aurora,
                    contentDescription = null,
                    placeholder = previewPainter,
                    error = previewPainter,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                )
            }
            WallpaperPreset.PRISM -> {
                Canvas(
                    modifier = Modifier
                        .fillMaxSize()
                        .then(blurModifier)
                ) {
                    drawRect(
                        brush = Brush.verticalGradient(
                            colors = listOf(
                                Color(0xFF140D1E),
                                Color(0xFF28122F),
                                Color(0xFF170D1D)
                            )
                        )
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xCC9E4BFF), Color.Transparent),
                            center = Offset(size.width * 0.18f, size.height * 0.22f),
                            radius = size.width * 0.72f
                        ),
                        center = Offset(size.width * 0.18f, size.height * 0.22f),
                        radius = size.width * 0.72f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xB8FF5D8F), Color.Transparent),
                            center = Offset(size.width * 0.86f, size.height * 0.56f),
                            radius = size.width * 0.68f
                        ),
                        center = Offset(size.width * 0.86f, size.height * 0.56f),
                        radius = size.width * 0.68f
                    )
                    drawCircle(
                        brush = Brush.radialGradient(
                            colors = listOf(Color(0xA64CC9F0), Color.Transparent),
                            center = Offset(size.width * 0.32f, size.height * 0.86f),
                            radius = size.width * 0.64f
                        ),
                        center = Offset(size.width * 0.32f, size.height * 0.86f),
                        radius = size.width * 0.64f
                    )
                }
            }
        }

        // Frosted translucent fallback layer when hardware RenderEffect blur is unavailable
        if (!canUseRenderEffect) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xCC1E1622))
            )
        }

        // Subtle atmospheric vignette so glass cards pop cleanly
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Color.Black.copy(alpha = darkenAlpha * 0.9f),
                            Color.Black.copy(alpha = darkenAlpha * 0.55f),
                            Color.Black.copy(alpha = darkenAlpha * 1.15f)
                        )
                    )
                )
        )

        content()

        // Dim overlay feedback while dragging brightness slider
        if (dimBrightness < 0.99f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = ((1f - dimBrightness) * 0.42f).coerceIn(0f, 0.45f)))
            )
        }
    }
}

@Composable
fun GlassSurface(
    look: LookSettings,
    shape: Shape,
    modifier: Modifier = Modifier,
    tilt: TiltState = TiltState(),
    accentTint: Color? = null,
    isActive: Boolean = false,
    cornerRadiusDp: Dp = 30.dp,
    content: @Composable BoxScope.() -> Unit
) {
    val systemDark = isSystemInDarkTheme()
    val useLightFlat = look.glassStyle == GlassStyle.NONE &&
        (look.noneColorMode == NoneColorMode.LIGHT || (look.noneColorMode == NoneColorMode.AUTO && !systemDark))

    val baseFillColor = when (look.glassStyle) {
        GlassStyle.LIQUID -> Color.White.copy(alpha = (0.07f + look.tint * 0.24f).coerceIn(0.05f, 0.36f))
        GlassStyle.FROSTED -> Color(0xFFF3ECF0).copy(alpha = (0.14f + look.frost * 0.28f).coerceIn(0.12f, 0.46f))
        GlassStyle.OPAQUE -> Color(0xFF141115).copy(alpha = (0.74f + look.tint * 0.22f).coerceIn(0.68f, 0.96f))
        GlassStyle.NONE -> if (useLightFlat) Color(0xFFF6F5F8) else Color(0xFF18161C)
    }

    val highlightAlpha = when (look.glassStyle) {
        GlassStyle.LIQUID -> (0.28f + look.edgeShine * 0.46f).coerceIn(0f, 0.85f)
        GlassStyle.FROSTED -> (0.20f + look.edgeShine * 0.30f).coerceIn(0f, 0.65f)
        GlassStyle.OPAQUE -> (0.14f + look.edgeShine * 0.28f).coerceIn(0f, 0.50f)
        GlassStyle.NONE -> 0f
    }

    val glowAlpha = when (look.glassStyle) {
        GlassStyle.LIQUID -> (look.edgeGlow * 0.34f).coerceIn(0f, 0.45f)
        GlassStyle.FROSTED -> (look.edgeGlow * 0.40f).coerceIn(0f, 0.50f)
        GlassStyle.OPAQUE -> (look.edgeGlow * 0.16f).coerceIn(0f, 0.25f)
        GlassStyle.NONE -> 0f
    }

    val tintMix = if (accentTint != null && look.glassStyle != GlassStyle.NONE) {
        val strength = (look.colorStrength * if (isActive) 0.42f else 0.18f).coerceIn(0f, 0.55f)
        accentTint.copy(alpha = strength)
    } else {
        null
    }

    val strokePxBase = (0.8f + look.edgeWidth * 1.9f).dp
    val innerThicknessAlpha = (0.04f + look.thickness * 0.14f).coerceIn(0f, 0.24f)

    Box(
        modifier = modifier
            .clip(shape)
            .background(baseFillColor)
            .drawWithContent {
                val w = size.width
                val h = size.height
                val r = cornerRadiusDp.toPx().coerceAtMost(minOf(w, h) / 2f)

                // Ambient accent color glow inside glass
                if (tintMix != null) {
                    drawRect(
                        brush = Brush.radialGradient(
                            colors = listOf(tintMix, Color.Transparent),
                            center = Offset(w * (0.5f + tilt.x * 0.18f), h * (0.35f + tilt.y * 0.18f)),
                            radius = maxOf(w, h) * 0.85f
                        )
                    )
                }

                // Subtle curved thickness sheen inside Liquid / Frosted glass
                if (look.glassStyle == GlassStyle.LIQUID || look.glassStyle == GlassStyle.FROSTED) {
                    drawRect(
                        brush = Brush.linearGradient(
                            colors = listOf(
                                Color.White.copy(alpha = innerThicknessAlpha * (0.9f + (if (tilt.y < 0) abs(tilt.y) * 0.35f else 0f))),
                                Color.Transparent,
                                Color.White.copy(alpha = innerThicknessAlpha * 0.45f)
                            ),
                            start = Offset(w * (0.2f - tilt.x * 0.35f), 0f),
                            end = Offset(w * (0.8f + tilt.x * 0.35f), h)
                        )
                    )
                }

                drawContent()

                // Specular edge shine border + edge glow shifted by device tilt
                if (look.glassStyle != GlassStyle.NONE && highlightAlpha > 0.01f) {
                    val strokeW = strokePxBase.toPx()
                    val sx = w * (0.15f - tilt.x * 0.42f)
                    val sy = h * (0.05f - tilt.y * 0.38f)
                    val ex = w * (0.85f + tilt.x * 0.42f)
                    val ey = h * (0.95f + tilt.y * 0.38f)

                    if (glowAlpha > 0.01f) {
                        val glowColor = (accentTint ?: Color.White).copy(alpha = glowAlpha)
                        drawRoundRect(
                            color = glowColor,
                            topLeft = Offset(strokeW * 0.8f, strokeW * 0.8f),
                            size = Size(w - strokeW * 1.6f, h - strokeW * 1.6f),
                            cornerRadius = CornerRadius(r, r),
                            style = Stroke(width = strokeW * 2.8f)
                        )
                    }

                    val edgeBrush = Brush.linearGradient(
                        colors = listOf(
                            Color.White.copy(alpha = highlightAlpha),
                            Color.White.copy(alpha = highlightAlpha * 0.14f),
                            Color.White.copy(alpha = highlightAlpha * 0.08f),
                            Color.White.copy(alpha = highlightAlpha * 0.72f)
                        ),
                        start = Offset(sx, sy),
                        end = Offset(ex, ey)
                    )

                    drawRoundRect(
                        brush = edgeBrush,
                        topLeft = Offset(strokeW / 2f, strokeW / 2f),
                        size = Size(w - strokeW, h - strokeW),
                        cornerRadius = CornerRadius(r, r),
                        style = Stroke(width = strokeW)
                    )
                }
            },
        content = content
    )
}

fun contentColorForGlass(look: LookSettings, isSystemDark: Boolean): Color {
    return if (look.glassStyle == GlassStyle.NONE &&
        (look.noneColorMode == NoneColorMode.LIGHT || (look.noneColorMode == NoneColorMode.AUTO && !isSystemDark))
    ) {
        Color(0xFF17141A)
    } else {
        Color(0xFFFFFFFF)
    }
}

fun secondaryContentColorForGlass(look: LookSettings, isSystemDark: Boolean): Color {
    return if (look.glassStyle == GlassStyle.NONE &&
        (look.noneColorMode == NoneColorMode.LIGHT || (look.noneColorMode == NoneColorMode.AUTO && !isSystemDark))
    ) {
        Color(0xFF5D5766)
    } else {
        Color(0xB8FFFFFF)
    }
}
