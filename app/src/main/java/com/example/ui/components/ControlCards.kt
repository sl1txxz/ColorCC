package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.SwapVert
import androidx.compose.material.icons.rounded.Vibration
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.LocalView
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil3.compose.AsyncImage
import com.example.R
import com.example.data.LookSettings
import com.example.data.MediaTrack
import com.example.data.SoundMode
import com.example.data.TileConfig

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun ConnectivityPillCard(
    title: String,
    subtitle: String?,
    icon: ImageVector,
    isActive: Boolean,
    accentColor: Color,
    look: LookSettings,
    tilt: TiltState,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    testTagName: String,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val isDark = isSystemInDarkTheme()
    val primaryText = contentColorForGlass(look, isDark)
    val secondaryText = secondaryContentColorForGlass(look, isDark)

    val circleColor by animateColorAsState(
        targetValue = if (isActive) Color(0xFFFAFAFC) else Color.White.copy(alpha = 0.16f),
        animationSpec = spring(stiffness = 420f),
        label = "pill_circle"
    )
    val iconColor by animateColorAsState(
        targetValue = if (isActive) accentColor else primaryText,
        animationSpec = spring(stiffness = 420f),
        label = "pill_icon"
    )

    GlassSurface(
        look = look,
        shape = RoundedCornerShape(38.dp),
        tilt = tilt,
        accentTint = if (isActive) accentColor else null,
        isActive = isActive,
        cornerRadiusDp = 38.dp,
        modifier = modifier
            .height(74.dp)
            .testTag(testTagName)
            .combinedClickable(
                onClick = {
                    view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                    onTap()
                },
                onLongClick = {
                    view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                    onLongPress()
                }
            )
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(50.dp)
                    .clip(CircleShape)
                    .background(circleColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconColor,
                    modifier = Modifier.size(25.dp)
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.Center
            ) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryText,
                    maxLines = 2,
                    lineHeight = 18.sp,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Spacer(Modifier.height(2.dp))
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
fun SoundModesCard(
    soundMode: SoundMode,
    look: LookSettings,
    tilt: TiltState,
    onSelectMode: (SoundMode) -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val isDark = isSystemInDarkTheme()
    val inactiveIcon = secondaryContentColorForGlass(look, isDark)

    GlassSurface(
        look = look,
        shape = RoundedCornerShape(38.dp),
        tilt = tilt,
        accentTint = if (soundMode == SoundMode.SILENT) Color(0xFFFF453A) else null,
        isActive = soundMode == SoundMode.SILENT,
        cornerRadiusDp = 38.dp,
        modifier = modifier
            .height(74.dp)
            .testTag("sound_modes_card")
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 8.dp),
            contentAlignment = Alignment.Center
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceEvenly,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SoundMode.entries.forEach { mode ->
                    val selected = soundMode == mode
                    val icon = when (mode) {
                        SoundMode.RING -> Icons.Rounded.NotificationsActive
                        SoundMode.VIBRATE -> Icons.Rounded.Vibration
                        SoundMode.SILENT -> Icons.Rounded.NotificationsOff
                    }
                    val activeTint = when (mode) {
                        SoundMode.SILENT -> Color(0xFFE63946)
                        SoundMode.VIBRATE -> Color(0xFF3E8BFF)
                        SoundMode.RING -> Color(0xFF1F1620)
                    }
                    val pillBg by animateColorAsState(
                        targetValue = if (selected) Color(0xFFFAFAFC) else Color.Transparent,
                        animationSpec = spring(stiffness = 460f, dampingRatio = 0.72f),
                        label = "sound_mode_pill_bg"
                    )
                    IconButton(
                        onClick = {
                            view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                            onSelectMode(mode)
                        },
                        modifier = Modifier
                            .size(50.dp)
                            .clip(CircleShape)
                            .background(pillBg)
                            .testTag("sound_mode_${mode.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = icon,
                            contentDescription = mode.name,
                            tint = if (selected) activeTint else inactiveIcon,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MediaControlCard(
    track: MediaTrack,
    isPlaying: Boolean,
    look: LookSettings,
    tilt: TiltState,
    onOpenPlayer: () -> Unit,
    onOpenOutput: () -> Unit,
    onPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onNext: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val isDark = isSystemInDarkTheme()
    val primaryText = contentColorForGlass(look, isDark)
    val secondaryText = secondaryContentColorForGlass(look, isDark)
    val isInspection = LocalInspectionMode.current
    val artRes = if (track.artKey == "ocean") R.drawable.img_album_ocean else R.drawable.img_album_night

    GlassSurface(
        look = look,
        shape = RoundedCornerShape(30.dp),
        tilt = tilt,
        accentTint = Color(track.accentHex),
        isActive = isPlaying,
        cornerRadiusDp = 30.dp,
        modifier = modifier
            .height(164.dp)
            .testTag("media_card")
            .combinedClickable(
                onClick = {
                    view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                    onOpenPlayer()
                }
            )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color.White.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (isPlaying) {
                        val preview = if (isInspection) painterResource(artRes) else null
                        AsyncImage(
                            model = artRes,
                            contentDescription = track.title,
                            placeholder = preview,
                            error = preview,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                    } else {
                        Icon(
                            imageVector = Icons.Rounded.MusicNote,
                            contentDescription = null,
                            tint = primaryText.copy(alpha = 0.9f),
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
                IconButton(
                    onClick = {
                        view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                        onOpenOutput()
                    },
                    modifier = Modifier.testTag("media_card_output_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Cast,
                        contentDescription = "Media output",
                        tint = primaryText.copy(alpha = 0.9f),
                        modifier = Modifier.size(20.dp)
                    )
                }
            }

            Column {
                Text(
                    text = if (isPlaying) track.title else "Not playing",
                    style = MaterialTheme.typography.titleMedium,
                    color = primaryText,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (isPlaying) {
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodySmall,
                        color = secondaryText,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onPrev,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("media_card_prev")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipPrevious,
                        contentDescription = "Previous track",
                        tint = primaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
                IconButton(
                    onClick = onPlayPause,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("media_card_play_pause")
                ) {
                    Icon(
                        imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = if (isPlaying) "Pause" else "Play",
                        tint = primaryText,
                        modifier = Modifier.size(25.dp)
                    )
                }
                IconButton(
                    onClick = onNext,
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("media_card_next")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.SkipNext,
                        contentDescription = "Next track",
                        tint = primaryText,
                        modifier = Modifier.size(22.dp)
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun QuickTileButton(
    tile: TileConfig,
    look: LookSettings,
    tilt: TiltState,
    onTap: () -> Unit,
    onLongPress: () -> Unit,
    modifier: Modifier = Modifier
) {
    val view = LocalView.current
    val isDark = isSystemInDarkTheme()
    val systemPrimary = MaterialTheme.colorScheme.primaryContainer
    val accent = TileIconCatalog.accentColorFor(tile, look, systemPrimary)
    val labelColor = secondaryContentColorForGlass(look, isDark)
    val isTorchAmber = tile.id == "torch" && tile.isActive && look.iconColorMode == com.example.data.IconColorMode.COLOR_OS

    val scale by animateFloatAsState(
        targetValue = if (tile.isActive) 1.0f else 0.96f,
        animationSpec = spring(stiffness = 460f, dampingRatio = 0.65f),
        label = "tile_scale"
    )

    Column(
        modifier = modifier
            .padding(vertical = 4.dp)
            .testTag("tile_${tile.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .size(64.dp)
                .graphicsLayer {
                    scaleX = scale
                    scaleY = scale
                }
                .clip(CircleShape)
                .combinedClickable(
                    onClick = {
                        view.performHapticFeedback(android.view.HapticFeedbackConstants.CLOCK_TICK)
                        onTap()
                    },
                    onLongClick = {
                        view.performHapticFeedback(android.view.HapticFeedbackConstants.LONG_PRESS)
                        onLongPress()
                    }
                ),
            contentAlignment = Alignment.Center
        ) {
            when {
                isTorchAmber -> {
                    GlassSurface(
                        look = look,
                        shape = CircleShape,
                        tilt = tilt,
                        accentTint = Color(0xFFFFB703),
                        isActive = true,
                        cornerRadiusDp = 32.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(Color(0x55FFB703)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = TileIconCatalog.iconFor(tile.iconKey),
                                contentDescription = tile.label.replace("\n", " "),
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                }
                tile.isActive -> {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .clip(CircleShape)
                            .background(Color(0xFFFAFAFC)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = TileIconCatalog.iconFor(tile.iconKey),
                            contentDescription = tile.label.replace("\n", " "),
                            tint = accent,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
                else -> {
                    GlassSurface(
                        look = look,
                        shape = CircleShape,
                        tilt = tilt,
                        cornerRadiusDp = 32.dp,
                        modifier = Modifier.fillMaxSize()
                    ) {
                        Box(
                            modifier = Modifier.fillMaxSize(),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = TileIconCatalog.iconFor(tile.iconKey),
                                contentDescription = tile.label.replace("\n", " "),
                                tint = contentColorForGlass(look, isDark),
                                modifier = Modifier.size(27.dp)
                            )
                        }
                    }
                }
            }
        }

        if (look.showTileNames) {
            Spacer(Modifier.height(6.dp))
            Text(
                text = tile.label,
                style = MaterialTheme.typography.bodySmall,
                color = labelColor.copy(alpha = 0.92f),
                textAlign = TextAlign.Center,
                maxLines = 2,
                lineHeight = 14.sp,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
