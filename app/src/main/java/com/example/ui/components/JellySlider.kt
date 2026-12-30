package com.example.ui.components

import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.TransformOrigin
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.example.data.GlassStyle
import com.example.data.LookSettings
import com.example.data.NoneColorMode
import kotlin.math.abs

@Composable
fun JellyPillSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onDragStateChange: (Boolean) -> Unit = {},
    onLongPress: () -> Unit = {},
    icon: ImageVector,
    contentDescriptionText: String,
    look: LookSettings,
    tilt: TiltState,
    horizontal: Boolean = false,
    testTagName: String = "jelly_slider",
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val isSystemDark = isSystemInDarkTheme()
    val useLightFlat = look.glassStyle == GlassStyle.NONE &&
        (look.noneColorMode == NoneColorMode.LIGHT || (look.noneColorMode == NoneColorMode.AUTO && !isSystemDark))

    var isDragging by remember { mutableStateOf(false) }
    var overscroll by remember { mutableFloatStateOf(0f) }

    val animatedValue by animateFloatAsState(
        targetValue = value.coerceIn(0f, 1f),
        animationSpec = if (isDragging) {
            spring(stiffness = 1400f, dampingRatio = 1f)
        } else {
            spring(stiffness = 380f, dampingRatio = 0.72f)
        },
        label = "slider_value"
    )

    val jellyFactor = look.sliderJelly.coerceIn(0f, 1f)
    val animatedOverscroll by animateFloatAsState(
        targetValue = if (isDragging) overscroll else 0f,
        animationSpec = spring(
            stiffness = Spring.StiffnessMediumLow,
            dampingRatio = (0.62f - jellyFactor * 0.25f).coerceIn(0.32f, 0.75f)
        ),
        label = "slider_overscroll"
    )

    val pressScale by animateFloatAsState(
        targetValue = if (isDragging) 1f + 0.035f * jellyFactor else 1f,
        animationSpec = spring(stiffness = 420f, dampingRatio = 0.52f),
        label = "slider_press_scale"
    )

    val stretch = abs(animatedOverscroll) * 0.14f * jellyFactor
    val fillColor = if (useLightFlat) Color(0xFF1E1B24) else Color(0xFFF8F7FA)
    val activeIconTint = if (useLightFlat) Color(0xFFFFFFFF) else Color(0xFF23171F)
    val inactiveIconTint = if (useLightFlat) Color(0xFF1F1B24) else Color(0xFFFFFFFF)

    val shape = RoundedCornerShape(36.dp)

    Box(
        modifier = modifier
            .semantics { contentDescription = contentDescriptionText }
            .testTag(testTagName)
            .graphicsLayer {
                if (horizontal) {
                    scaleX = pressScale + stretch
                    scaleY = pressScale - stretch * 0.45f
                    translationX = animatedOverscroll * 14f * jellyFactor
                } else {
                    scaleY = pressScale + stretch
                    scaleX = pressScale - stretch * 0.45f
                    translationY = animatedOverscroll * 16f * jellyFactor
                    transformOrigin = TransformOrigin(0.5f, if (animatedOverscroll < 0) 1f else 0f)
                }
            }
            .pointerInput(onLongPress, horizontal) {
                detectTapGestures(
                    onLongPress = {
                        view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                        onLongPress()
                    }
                )
            }
            .then(
                if (horizontal) {
                    Modifier.pointerInput(Unit) {
                        detectHorizontalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                onDragStateChange(true)
                                val frac = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                                onValueChange(frac)
                            },
                            onDragEnd = {
                                isDragging = false
                                overscroll = 0f
                                onDragStateChange(false)
                            },
                            onDragCancel = {
                                isDragging = false
                                overscroll = 0f
                                onDragStateChange(false)
                            },
                            onHorizontalDrag = { change, _ ->
                                change.consume()
                                val raw = change.position.x / size.width.toFloat()
                                overscroll = when {
                                    raw > 1f -> (raw - 1f).coerceAtMost(0.4f)
                                    raw < 0f -> raw.coerceAtLeast(-0.4f)
                                    else -> 0f
                                }
                                onValueChange(raw.coerceIn(0f, 1f))
                            }
                        )
                    }
                } else {
                    Modifier.pointerInput(Unit) {
                        detectVerticalDragGestures(
                            onDragStart = { offset ->
                                isDragging = true
                                onDragStateChange(true)
                                val frac = (1f - offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                                onValueChange(frac)
                            },
                            onDragEnd = {
                                isDragging = false
                                overscroll = 0f
                                onDragStateChange(false)
                            },
                            onDragCancel = {
                                isDragging = false
                                overscroll = 0f
                                onDragStateChange(false)
                            },
                            onVerticalDrag = { change, _ ->
                                change.consume()
                                val raw = 1f - change.position.y / size.height.toFloat()
                                overscroll = when {
                                    raw > 1f -> -(raw - 1f).coerceAtMost(0.4f)
                                    raw < 0f -> -raw.coerceAtLeast(-0.4f)
                                    else -> 0f
                                }
                                onValueChange(raw.coerceIn(0f, 1f))
                            }
                        )
                    }
                }
            )
    ) {
        GlassSurface(
            look = look,
            shape = shape,
            tilt = tilt,
            cornerRadiusDp = 36.dp,
            modifier = Modifier.fillMaxSize()
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height
                if (horizontal) {
                    val fillW = (w * animatedValue).coerceIn(0f, w)
                    if (fillW > 1f) {
                        drawRoundRect(
                            color = fillColor,
                            topLeft = Offset.Zero,
                            size = Size(fillW, h),
                            cornerRadius = CornerRadius(minOf(h / 2f, fillW / 2f), minOf(h / 2f, fillW / 2f))
                        )
                    }
                } else {
                    val fillH = (h * animatedValue).coerceIn(0f, h)
                    if (fillH > 1f) {
                        val topRadius = minOf(12.dp.toPx(), fillH / 2f)
                        drawRoundRect(
                            color = fillColor,
                            topLeft = Offset(0f, h - fillH),
                            size = Size(w, fillH + topRadius),
                            cornerRadius = CornerRadius(topRadius, topRadius)
                        )
                    }
                }
            }

            val iconOnWhite = animatedValue > (if (horizontal) 0.14f else 0.22f)
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .then(
                        if (horizontal) Modifier.padding(start = 18.dp)
                        else Modifier.padding(bottom = 18.dp)
                    ),
                contentAlignment = if (horizontal) Alignment.CenterStart else Alignment.BottomCenter
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (iconOnWhite) activeIconTint else inactiveIconTint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
    }
}
