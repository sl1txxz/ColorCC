package com.example.ui.screens

import android.provider.Settings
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
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Headphones
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.NotificationsNone
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.SimCard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.activity.compose.LocalActivity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.ColorCCDefaults
import com.example.data.OverlaySheet
import com.example.ui.components.GlassSurface
import com.example.ui.components.JellyPillSlider
import com.example.ui.components.TileIconCatalog
import com.example.ui.components.TiltState
import com.example.viewmodel.ColorCCUiState
import com.example.viewmodel.ColorCCViewModel

@Composable
fun OverlayHost(
    state: ColorCCUiState,
    tilt: TiltState,
    viewModel: ColorCCViewModel
) {
    val overlay = state.overlay
    if (overlay == OverlaySheet.None) return

    when (overlay) {
        OverlaySheet.MediaPlayer -> {
            FullMediaPlayerOverlay(
                state = state,
                tilt = tilt,
                viewModel = viewModel,
                onDismiss = { viewModel.dismissOverlay() }
            )
        }
        OverlaySheet.BrightnessFull -> BrightnessFullOverlay(state, tilt, viewModel)
        OverlaySheet.VolumeFull -> VolumeFullOverlay(state, tilt, viewModel)
        OverlaySheet.TorchSlider -> TorchSliderOverlay(state, tilt, viewModel)
        OverlaySheet.WifiMenu -> WifiMenuOverlay(state, tilt, viewModel)
        OverlaySheet.BluetoothMenu -> BluetoothMenuOverlay(state, tilt, viewModel)
        OverlaySheet.MobileDataMenu -> MobileDataMenuOverlay(state, tilt, viewModel)
        OverlaySheet.HotspotMenu -> HotspotMenuOverlay(state, tilt, viewModel)
        OverlaySheet.DndMenu -> DndMenuOverlay(state, tilt, viewModel)
        OverlaySheet.MediaOutput -> MediaOutputOverlay(state, tilt, viewModel)
        OverlaySheet.AddItemSheet -> AddItemOverlay(state, tilt, viewModel)
        OverlaySheet.None -> Unit
    }
}

@Composable
private fun GlassModalFrame(
    title: String,
    icon: ImageVector,
    state: ColorCCUiState,
    tilt: TiltState,
    onDismiss: () -> Unit,
    accent: Color = Color(0xFF3E8BFF),
    footerActionLabel: String? = null,
    onFooterAction: (() -> Unit)? = null,
    content: @Composable () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black.copy(alpha = 0.50f))
            .clickable(
                indication = null,
                interactionSource = remember { MutableInteractionSource() },
                onClick = onDismiss
            ),
        contentAlignment = Alignment.Center
    ) {
        GlassSurface(
            look = state.look,
            shape = RoundedCornerShape(32.dp),
            tilt = tilt,
            accentTint = accent,
            cornerRadiusDp = 32.dp,
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 420.dp)
                .padding(horizontal = 24.dp, vertical = 32.dp)
                .clickable(
                    indication = null,
                    interactionSource = remember { MutableInteractionSource() },
                    onClick = {}
                )
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xA619131C))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(CircleShape)
                                .background(accent.copy(alpha = 0.28f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleLarge,
                            color = Color.White
                        )
                    }
                    IconButton(onClick = onDismiss, modifier = Modifier.size(48.dp)) {
                        Icon(Icons.Rounded.Close, contentDescription = "Close", tint = Color.White.copy(alpha = 0.8f))
                    }
                }

                Spacer(Modifier.height(14.dp))
                content()

                if (footerActionLabel != null && onFooterAction != null) {
                    Spacer(Modifier.height(16.dp))
                    GlassSurface(
                        look = state.look,
                        shape = RoundedCornerShape(22.dp),
                        tilt = tilt,
                        cornerRadiusDp = 22.dp,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { onFooterAction() }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Settings, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text(footerActionLabel, style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun WifiMenuOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    GlassModalFrame(
        title = "Wi-Fi",
        icon = Icons.Rounded.Wifi,
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() },
        footerActionLabel = "Open Wi-Fi settings",
        onFooterAction = { viewModel.openDeviceSettings(Settings.ACTION_WIFI_SETTINGS) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enable Wi-Fi", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Switch(checked = state.wifiEnabled, onCheckedChange = { viewModel.toggleWifi() })
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            ColorCCDefaults.sampleWifiNetworks.forEach { net ->
                val selected = state.wifiEnabled && state.wifiNetworkName == net.ssid
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable { viewModel.connectWifi(net.ssid) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(net.ssid, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text(
                            if (selected) "Connected · ${if (net.secured) "WPA3" else "Open"}" else if (net.secured) "Secured" else "Open",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "Connected", tint = Color(0xFF3E8BFF))
                    }
                }
            }
        }
    }
}

@Composable
private fun BluetoothMenuOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    GlassModalFrame(
        title = "Bluetooth",
        icon = Icons.Rounded.Bluetooth,
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() },
        footerActionLabel = "Open Bluetooth settings",
        onFooterAction = { viewModel.openDeviceSettings(Settings.ACTION_BLUETOOTH_SETTINGS) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Enable Bluetooth", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Switch(checked = state.bluetoothEnabled, onCheckedChange = { viewModel.toggleBluetooth() })
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            ColorCCDefaults.sampleBluetoothDevices.forEach { dev ->
                val connected = state.bluetoothEnabled && dev.name in state.connectedBtNames
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (connected) Color.White.copy(alpha = 0.16f) else Color.Transparent)
                        .clickable { viewModel.toggleBluetoothDevice(dev.name) }
                        .padding(horizontal = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(dev.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text(
                            "${dev.type} · ${dev.battery}% battery",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.65f)
                        )
                    }
                    Text(
                        if (connected) "Connected" else "Pair",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (connected) Color(0xFF4CA8FF) else Color.White.copy(alpha = 0.6f)
                    )
                }
            }
        }
    }
}

@Composable
private fun MobileDataMenuOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    GlassModalFrame(
        title = "Mobile data",
        icon = Icons.Rounded.SimCard,
        accent = Color(0xFF30D158),
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() },
        footerActionLabel = "Open SIM & network settings",
        onFooterAction = { viewModel.openDeviceSettings(Settings.ACTION_NETWORK_OPERATOR_SETTINGS) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            ColorCCDefaults.sampleSims.forEach { sim ->
                val selected = state.activeSimId == sim.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) Color(0x3330D158) else Color.White.copy(alpha = 0.08f))
                        .clickable { viewModel.selectSim(sim.id) }
                        .padding(14.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(sim.carrier, style = MaterialTheme.typography.titleSmall, color = Color.White)
                        Text("${sim.label} · ${sim.numberHint}", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.7f))
                    }
                    if (selected) {
                        Icon(Icons.Rounded.Check, contentDescription = "Selected SIM", tint = Color(0xFF30D158))
                    }
                }
            }
        }
    }
}

@Composable
private fun HotspotMenuOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    GlassModalFrame(
        title = "Mobile Hotspot",
        icon = Icons.Rounded.WifiTethering,
        accent = Color(0xFF3E8BFF),
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() },
        footerActionLabel = "Open Hotspot settings",
        onFooterAction = { viewModel.openDeviceSettings(Settings.ACTION_WIRELESS_SETTINGS) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Hotspot active", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                Switch(checked = state.hotspotEnabled, onCheckedChange = { viewModel.toggleHotspot() })
            }
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(18.dp))
                    .background(Color.White.copy(alpha = 0.08f))
                    .padding(14.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Text("Network name", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.65f))
                Text(state.hotspotName, style = MaterialTheme.typography.titleMedium, color = Color.White)
                Spacer(Modifier.height(4.dp))
                Text("Password", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.65f))
                Text(state.hotspotPassword, style = MaterialTheme.typography.titleMedium, color = Color.White)
            }
        }
    }
}

@Composable
private fun DndMenuOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    val options = listOf(1 to "1 hour", 2 to "2 hours", 8 to "8 hours", null to "Off")
    GlassModalFrame(
        title = "Do not disturb",
        icon = Icons.Rounded.DoNotDisturbOn,
        accent = Color(0xFF7B61FF),
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() },
        footerActionLabel = "Open DND settings",
        onFooterAction = { viewModel.openDeviceSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            options.forEach { (hours, label) ->
                val selected = state.dndTimerHours == hours
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .background(if (selected) Color(0x447B61FF) else Color.White.copy(alpha = 0.07f))
                        .clickable {
                            viewModel.setDndTimer(hours)
                            viewModel.dismissOverlay()
                        }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(label, style = MaterialTheme.typography.titleSmall, color = Color.White)
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color(0xFF9E8CFF))
                }
            }
        }
    }
}

@Composable
private fun TorchSliderOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    GlassModalFrame(
        title = "Torch brightness",
        icon = Icons.Rounded.FlashlightOn,
        accent = Color(0xFFFFB703),
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() }
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${(state.torchBrightness * 100).toInt()}%",
                style = MaterialTheme.typography.displaySmall,
                color = Color(0xFFFFD166)
            )
            Spacer(Modifier.height(14.dp))
            JellyPillSlider(
                value = state.torchBrightness,
                onValueChange = { viewModel.setTorchBrightness(it) },
                icon = Icons.Rounded.FlashlightOn,
                contentDescriptionText = "Torch brightness slider",
                look = state.look,
                tilt = tilt,
                horizontal = false,
                testTagName = "torch_brightness_slider",
                modifier = Modifier
                    .width(96.dp)
                    .height(220.dp)
            )
        }
    }
}

@Composable
private fun BrightnessFullOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    val activity = LocalActivity.current
    GlassModalFrame(
        title = "Display brightness",
        icon = Icons.Rounded.WbSunny,
        accent = Color(0xFFFFC83D),
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() },
        footerActionLabel = "Open Display settings",
        onFooterAction = { viewModel.openDeviceSettings(Settings.ACTION_DISPLAY_SETTINGS) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            JellyPillSlider(
                value = state.brightness,
                onValueChange = { viewModel.setBrightness(it, activity) },
                icon = Icons.Rounded.WbSunny,
                contentDescriptionText = "Expanded brightness slider",
                look = state.look,
                tilt = tilt,
                horizontal = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(64.dp)
            )
            SwitchRow("Auto brightness", state.autoBrightness) { viewModel.toggleAutoBrightness() }
            SwitchRow("Dark mode", state.darkModeEnabled) { viewModel.toggleDarkModeSetting() }
            SwitchRow("Extra brightness", state.extraBrightness) { viewModel.toggleExtraBrightness() }
            SwitchRow("Adaptive colour tone", state.adaptiveTone) { viewModel.toggleAdaptiveTone() }
        }
    }
}

@Composable
private fun VolumeFullOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    GlassModalFrame(
        title = "Volume mixer",
        icon = Icons.AutoMirrored.Rounded.VolumeUp,
        accent = Color(0xFF3E8BFF),
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() },
        footerActionLabel = "Open Sound settings",
        onFooterAction = { viewModel.openDeviceSettings(Settings.ACTION_SOUND_SETTINGS) }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
            LabeledVolumeSlider("Media", Icons.AutoMirrored.Rounded.VolumeUp, state.mediaVolume, state, tilt) {
                viewModel.setMediaVolume(it)
            }
            LabeledVolumeSlider("Ringtone (slide down to mute)", Icons.Rounded.NotificationsActive, state.ringVolume, state, tilt) {
                viewModel.setRingVolume(it)
            }
            LabeledVolumeSlider("Notifications", Icons.Rounded.NotificationsNone, state.notifVolume, state, tilt) {
                viewModel.setNotifVolume(it)
            }
            LabeledVolumeSlider("System", Icons.Rounded.Tune, state.systemVolume, state, tilt) {
                viewModel.setSystemVolume(it)
            }
        }
    }
}

@Composable
private fun LabeledVolumeSlider(
    label: String,
    icon: ImageVector,
    value: Float,
    state: ColorCCUiState,
    tilt: TiltState,
    onChange: (Float) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.85f))
            Text("${(value * 100).toInt()}%", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.7f))
        }
        JellyPillSlider(
            value = value,
            onValueChange = onChange,
            icon = icon,
            contentDescriptionText = "$label volume",
            look = state.look,
            tilt = tilt,
            horizontal = true,
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp)
        )
    }
}

@Composable
private fun MediaOutputOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    GlassModalFrame(
        title = "Media output",
        icon = Icons.Rounded.Headphones,
        accent = Color(state.currentTrack.accentHex),
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() }
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
            ColorCCDefaults.sampleAudioOutputs.forEach { device ->
                val selected = state.activeAudioOutputId == device.id
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(if (selected) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                        .clickable { viewModel.selectAudioOutput(device.id) }
                        .padding(horizontal = 14.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = if (device.id == "phone") Icons.Rounded.PhoneAndroid else Icons.Rounded.Headphones,
                            contentDescription = null,
                            tint = Color.White,
                            modifier = Modifier.size(22.dp)
                        )
                        Spacer(Modifier.width(12.dp))
                        Column {
                            Text(device.name, style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Text(
                                device.batteryPercent?.let { "${device.typeLabel} · $it%" } ?: device.typeLabel,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.65f)
                            )
                        }
                    }
                    if (selected) Icon(Icons.Rounded.Check, contentDescription = "Active output", tint = Color.White)
                }
            }
            HorizontalDivider(color = Color.White.copy(alpha = 0.14f))
            SwitchRow("Dual audio (play on 2 devices)", state.dualAudioEnabled) { viewModel.toggleDualAudio() }
        }
    }
}

@Composable
private fun AddItemOverlay(state: ColorCCUiState, tilt: TiltState, viewModel: ColorCCViewModel) {
    val removedCards = state.removedCards
    val removedTiles = state.removedTiles

    GlassModalFrame(
        title = "Add items",
        icon = Icons.Rounded.Add,
        accent = Color(0xFF34C759),
        state = state,
        tilt = tilt,
        onDismiss = { viewModel.dismissOverlay() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 360.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            if (removedCards.isEmpty() && removedTiles.isEmpty()) {
                Text(
                    text = "All cards and quick tiles are already placed in your control centre.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color.White.copy(alpha = 0.78f)
                )
            } else {
                if (removedCards.isNotEmpty()) {
                    Text("Cards", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.7f))
                    removedCards.forEach { card ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable { viewModel.addDraftCard(card) }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(card.type.defaultTitle, style = MaterialTheme.typography.titleSmall, color = Color.White)
                            Icon(Icons.Rounded.Add, contentDescription = "Add card", tint = Color(0xFF34C759))
                        }
                    }
                }
                if (removedTiles.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    Text("Quick tiles", style = MaterialTheme.typography.labelLarge, color = Color.White.copy(alpha = 0.7f))
                    removedTiles.forEach { tile ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .clip(RoundedCornerShape(16.dp))
                                .background(Color.White.copy(alpha = 0.10f))
                                .clickable { viewModel.addDraftTile(tile) }
                                .padding(horizontal = 14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    imageVector = TileIconCatalog.iconFor(tile.iconKey),
                                    contentDescription = null,
                                    tint = Color(tile.colorHex),
                                    modifier = Modifier.size(20.dp)
                                )
                                Spacer(Modifier.width(10.dp))
                                Text(tile.label.replace("\n", " "), style = MaterialTheme.typography.titleSmall, color = Color.White)
                            }
                            Icon(Icons.Rounded.Add, contentDescription = "Add tile", tint = Color(0xFF34C759))
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SwitchRow(label: String, checked: Boolean, onToggle: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clickable { onToggle() },
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(label, style = MaterialTheme.typography.bodyLarge, color = Color.White)
        Switch(checked = checked, onCheckedChange = { onToggle() })
    }
}
