package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeDown
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Shuffle
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalInspectionMode
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.example.R
import com.example.data.OverlaySheet
import com.example.data.RepeatMode
import com.example.ui.components.GlassSurface
import com.example.ui.components.TiltState
import com.example.viewmodel.ColorCCUiState
import com.example.viewmodel.ColorCCViewModel

@Composable
fun FullMediaPlayerOverlay(
    state: ColorCCUiState,
    tilt: TiltState,
    viewModel: ColorCCViewModel,
    onDismiss: () -> Unit
) {
    val track = state.currentTrack
    val accent = Color(track.accentHex)
    val artRes = if (track.artKey == "ocean") R.drawable.img_album_ocean else R.drawable.img_album_night
    val isInspection = LocalInspectionMode.current

    val progress = if (track.durationSec > 0) {
        (state.playbackPositionSec.toFloat() / track.durationSec.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.44f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        GlassSurface(
            look = state.look,
            shape = RoundedCornerShape(36.dp),
            tilt = tilt,
            accentTint = accent,
            isActive = state.isPlaying,
            cornerRadiusDp = 36.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 24.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = { /* Consume click inside card */ }
                )
                .testTag("full_media_player_card")
        ) {
            Box(modifier = Modifier.fillMaxWidth()) {
                // Background artwork fading smoothly into frosted glass body
                val preview = if (isInspection) painterResource(artRes) else null
                AsyncImage(
                    model = artRes,
                    contentDescription = track.title,
                    placeholder = preview,
                    error = preview,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(340.dp)
                        .align(Alignment.TopCenter)
                )

                // Smooth atmospheric scrim dissolving art into tinted glass
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(342.dp)
                        .align(Alignment.TopCenter)
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.42f to Color(0x28181326),
                                0.78f to accent.copy(alpha = 0.42f).compositeOverDark(),
                                1.0f to Color(0xD8272235)
                            )
                        )
                )

                // Top-right music app icon badge (matching player.png)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(16.dp)
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(accent.copy(alpha = 0.92f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MusicNote,
                        contentDescription = "Music app",
                        tint = Color.White,
                        modifier = Modifier.size(22.dp)
                    )
                }

                // Controls column sitting over faded artwork into lower glass
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.verticalGradient(
                                0.0f to Color.Transparent,
                                0.48f to Color.Transparent,
                                0.54f to Color(0xC8252031),
                                1.0f to Color(0xEC2E293A)
                            )
                        )
                        .padding(top = 246.dp, start = 22.dp, end = 22.dp, bottom = 24.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = track.title,
                        style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        textAlign = TextAlign.Center
                    )
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = track.artist,
                        style = MaterialTheme.typography.bodyLarge,
                        color = Color.White.copy(alpha = 0.85f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )

                    Spacer(Modifier.height(18.dp))

                    // Album-art-accented seek bar
                    Slider(
                        value = progress,
                        onValueChange = { viewModel.seekTo(it) },
                        colors = SliderDefaults.colors(
                            thumbColor = Color.Transparent,
                            activeTrackColor = accent,
                            inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("player_seek_bar")
                    )

                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 4.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = formatSec(state.playbackPositionSec),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = formatSec(track.durationSec),
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                    }

                    Spacer(Modifier.height(14.dp))

                    // Playback controls row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceEvenly,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = { viewModel.toggleShuffle() },
                            modifier = Modifier.size(48.dp).testTag("player_shuffle")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Shuffle,
                                contentDescription = stringResource(R.string.cd_shuffle),
                                tint = if (state.shuffleEnabled) accent else Color.White.copy(alpha = 0.75f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.previousTrack() },
                            modifier = Modifier.size(48.dp).testTag("player_prev")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipPrevious,
                                contentDescription = stringResource(R.string.cd_previous_track),
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }

                        // Large circular glass Play/Pause button
                        GlassSurface(
                            look = state.look,
                            shape = CircleShape,
                            tilt = tilt,
                            cornerRadiusDp = 38.dp,
                            modifier = Modifier
                                .size(74.dp)
                                .clickable { viewModel.togglePlayPause() }
                                .testTag("player_play_pause")
                        ) {
                            Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (state.isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = stringResource(R.string.cd_play_pause),
                                    tint = Color.White,
                                    modifier = Modifier.size(34.dp)
                                )
                            }
                        }

                        IconButton(
                            onClick = { viewModel.nextTrack() },
                            modifier = Modifier.size(48.dp).testTag("player_next")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.SkipNext,
                                contentDescription = stringResource(R.string.cd_next_track),
                                tint = Color.White,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        IconButton(
                            onClick = { viewModel.cycleRepeatMode() },
                            modifier = Modifier.size(48.dp).testTag("player_repeat")
                        ) {
                            Icon(
                                imageVector = if (state.repeatMode == RepeatMode.ONE) {
                                    Icons.Rounded.RepeatOne
                                } else {
                                    Icons.Rounded.Repeat
                                },
                                contentDescription = stringResource(R.string.cd_repeat),
                                tint = if (state.repeatMode != RepeatMode.OFF) Color.White else Color.White.copy(alpha = 0.55f),
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(Modifier.height(14.dp))

                    // Per-player volume slider
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeDown,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.72f),
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Slider(
                            value = state.mediaVolume,
                            onValueChange = { viewModel.setMediaVolume(it) },
                            colors = SliderDefaults.colors(
                                thumbColor = Color.White,
                                activeTrackColor = Color.White.copy(alpha = 0.85f),
                                inactiveTrackColor = Color.White.copy(alpha = 0.25f)
                            ),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("player_volume_slider")
                        )
                        Spacer(Modifier.width(8.dp))
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                            contentDescription = null,
                            tint = Color.White.copy(alpha = 0.85f),
                            modifier = Modifier.size(20.dp)
                        )
                    }

                    Spacer(Modifier.height(12.dp))

                    // Media output pill button
                    GlassSurface(
                        look = state.look,
                        shape = RoundedCornerShape(24.dp),
                        tilt = tilt,
                        cornerRadiusDp = 24.dp,
                        modifier = Modifier
                            .height(48.dp)
                            .clickable { viewModel.openMediaOutput() }
                            .testTag("player_media_output_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 22.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Cast,
                                contentDescription = stringResource(R.string.cd_media_output),
                                tint = Color.White,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(8.dp))
                            Text(
                                text = stringResource(R.string.label_media_output),
                                style = MaterialTheme.typography.labelLarge,
                                color = Color.White
                            )
                        }
                    }
                }
            }
        }
    }
}

private fun formatSec(totalSec: Int): String {
    val s = totalSec.coerceAtLeast(0)
    val mins = s / 60
    val rem = s % 60
    return "$mins:${rem.toString().padStart(2, '0')}"
}

private fun Color.compositeOverDark(): Color {
    return Color(
        red = (red * alpha + 0.14f * (1f - alpha)).coerceIn(0f, 1f),
        green = (green * alpha + 0.12f * (1f - alpha)).coerceIn(0f, 1f),
        blue = (blue * alpha + 0.20f * (1f - alpha)).coerceIn(0f, 1f),
        alpha = 0.72f
    )
}
