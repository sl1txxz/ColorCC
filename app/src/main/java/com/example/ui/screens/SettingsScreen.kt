package com.example.ui.screens

import android.provider.Settings
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.HealthAndSafety
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Upload
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.ui.platform.LocalContext
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.R
import com.example.data.WallpaperPreset
import com.example.ui.components.GlassSurface
import com.example.ui.components.TiltState
import com.example.viewmodel.ColorCCUiState
import com.example.viewmodel.ColorCCViewModel

@Composable
fun SettingsScreen(
    state: ColorCCUiState,
    tilt: TiltState,
    viewModel: ColorCCViewModel,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri ->
        if (uri != null) {
            viewModel.exportBackupToUri(context.contentResolver, uri)
        }
    }
    val importLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            viewModel.importBackupFromUri(context.contentResolver, uri)
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .windowInsetsPadding(WindowInsets.statusBars)
            .windowInsetsPadding(WindowInsets.navigationBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            GlassSurface(
                look = state.look,
                shape = CircleShape,
                tilt = tilt,
                cornerRadiusDp = 24.dp,
                modifier = Modifier.size(48.dp)
            ) {
                IconButton(
                    onClick = { viewModel.navigateHome() },
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("settings_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                        contentDescription = stringResource(R.string.cd_back),
                        tint = Color.White
                    )
                }
            }
            Spacer(Modifier.width(14.dp))
            Text(
                text = stringResource(R.string.label_settings),
                style = MaterialTheme.typography.headlineSmall,
                color = Color.White
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth()
                .widthIn(max = 580.dp)
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // App Hero Identity Card
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(28.dp),
                tilt = tilt,
                cornerRadiusDp = 28.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(R.drawable.ic_colorcc_logo),
                        contentDescription = "ColorCC logo",
                        modifier = Modifier
                            .size(58.dp)
                            .clip(RoundedCornerShape(16.dp))
                    )
                    Spacer(Modifier.width(14.dp))
                    Column {
                        Text(
                            text = "ColorCC",
                            style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                        Text(
                            text = "Version ${BuildConfig.VERSION_NAME} · ColorOS-style glass studio",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.White.copy(alpha = 0.72f)
                        )
                        Spacer(Modifier.height(4.dp))
                        Text(
                            text = "AOSP / LineageOS 23 LSPosed module + Compose studio",
                            style = MaterialTheme.typography.bodySmall,
                            color = Color(0xFF9E8CFF)
                        )
                    }
                }
            }

            // AOSP Compatibility, Diagnostics & JSON Backup Card
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(26.dp),
                tilt = tilt,
                cornerRadiusDp = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.HealthAndSafety, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("LSPosed & backups", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    SettingsLinkRow(
                        title = "Compatibility & diagnostics",
                        subtitle = "Hook status, crash guard & exportable logs",
                        onClick = { viewModel.openDiagnostics() },
                        testTagName = "open_diagnostics_row"
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable { exportLauncher.launch("colorcc-aosp-backup.json") }
                                .padding(horizontal = 12.dp)
                                .testTag("export_backup_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Upload, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Export JSON", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.14f))
                                .clickable { importLauncher.launch(arrayOf("application/json", "text/plain")) }
                                .padding(horizontal = 12.dp)
                                .testTag("import_backup_button"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Rounded.Download, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text("Import JSON", style = MaterialTheme.typography.labelLarge, color = Color.White)
                        }
                    }
                }
            }

            // Live Blur Backdrop selector
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(26.dp),
                tilt = tilt,
                cornerRadiusDp = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Wallpaper, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Backdrop for live blur", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    WallpaperPreset.entries.forEach { preset ->
                        val selected = state.wallpaper == preset
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(56.dp)
                                .clip(RoundedCornerShape(18.dp))
                                .background(if (selected) Color.White.copy(alpha = 0.18f) else Color.White.copy(alpha = 0.06f))
                                .then(
                                    if (selected) Modifier.border(1.2.dp, Color.White.copy(alpha = 0.5f), RoundedCornerShape(18.dp))
                                    else Modifier
                                )
                                .clickable { viewModel.setWallpaper(preset) }
                                .padding(horizontal = 14.dp)
                                .testTag("wallpaper_${preset.name.lowercase()}"),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(preset.displayName, style = MaterialTheme.typography.titleSmall, color = Color.White)
                                Text(preset.subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.68f))
                            }
                            if (selected) Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color.White)
                        }
                    }
                }
            }

            // Sensors & System Integration
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(26.dp),
                tilt = tilt,
                cornerRadiusDp = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Security, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Behavior & permissions", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { viewModel.toggleTiltShineFromSettings() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Tilt edge shine sensor", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                        Switch(
                            checked = state.look.tiltEdgeShine,
                            onCheckedChange = { viewModel.toggleTiltShineFromSettings() }
                        )
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clickable { viewModel.toggleVpnBadgeFromSettings() },
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("Show VPN indicator when active", style = MaterialTheme.typography.bodyLarge, color = Color.White)
                        Switch(
                            checked = state.look.showVpnIndicator,
                            onCheckedChange = { viewModel.toggleVpnBadgeFromSettings() }
                        )
                    }
                    SettingsLinkRow(
                        title = "Do Not Disturb access",
                        subtitle = if (viewModel.bridge.hasNotificationPolicyAccess) "Granted" else "Required to silence system ringer",
                        onClick = { viewModel.openDeviceSettings(Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS) }
                    )
                    SettingsLinkRow(
                        title = "Display settings",
                        subtitle = "System dark theme & screen timeout",
                        onClick = { viewModel.openDeviceSettings(Settings.ACTION_DISPLAY_SETTINGS) }
                    )
                }
            }

            // About / Reset
            GlassSurface(
                look = state.look,
                shape = RoundedCornerShape(26.dp),
                tilt = tilt,
                cornerRadiusDp = 26.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Info, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Notes", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    }
                    Text(
                        text = "Targets Android 16 (LineageOS 23.0 / 23.2, PixelOS, and AOSP forks) via safe-reflection LSPosed hooks with automatic stock fallback and a 3-crash kill switch. Layout & look edits sync to System UI over ContentProvider IPC.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.72f)
                    )
                    Spacer(Modifier.height(4.dp))
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(48.dp)
                            .clip(CircleShape)
                            .background(Color(0x33FF4D6D))
                            .clickable { viewModel.resetEverythingFromSettings() }
                            .padding(horizontal = 16.dp)
                            .testTag("settings_reset_all_button"),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.Center
                    ) {
                        Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = Color(0xFFFF8FA3), modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text("Restore factory defaults", style = MaterialTheme.typography.labelLarge, color = Color(0xFFFF8FA3))
                    }
                }
            }

            Spacer(Modifier.height(20.dp))
        }
    }
}

@Composable
private fun SettingsLinkRow(
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTagName: String = ""
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(16.dp))
            .background(Color.White.copy(alpha = 0.06f))
            .clickable { onClick() }
            .padding(horizontal = 14.dp)
            .then(if (testTagName.isNotEmpty()) Modifier.testTag(testTagName) else Modifier),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = Color.White)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.65f))
        }
        Icon(
            imageVector = Icons.AutoMirrored.Rounded.OpenInNew,
            contentDescription = "Open settings",
            tint = Color.White.copy(alpha = 0.7f),
            modifier = Modifier.size(18.dp)
        )
    }
}
