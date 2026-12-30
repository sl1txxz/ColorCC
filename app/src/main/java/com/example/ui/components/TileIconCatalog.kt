package com.example.ui.components

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Alarm
import androidx.compose.material.icons.rounded.AirplanemodeActive
import androidx.compose.material.icons.rounded.BatteryChargingFull
import androidx.compose.material.icons.rounded.BatterySaver
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.BrightnessLow
import androidx.compose.material.icons.rounded.Cast
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DoNotDisturbOn
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.MobiledataOff
import androidx.compose.material.icons.rounded.Nfc
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.QrCodeScanner
import androidx.compose.material.icons.rounded.RemoveRedEye
import androidx.compose.material.icons.rounded.ScreenLockPortrait
import androidx.compose.material.icons.rounded.ScreenshotMonitor
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Videocam
import androidx.compose.material.icons.rounded.WifiTethering
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.data.IconColorMode
import com.example.data.LookSettings
import com.example.data.TileConfig

object TileIconCatalog {

    fun iconFor(iconKey: String): ImageVector = when (iconKey) {
        "flight" -> Icons.Rounded.AirplanemodeActive
        "curtain" -> Icons.Rounded.ScreenshotMonitor
        "hotspot" -> Icons.Rounded.WifiTethering
        "torch" -> Icons.Rounded.FlashlightOn
        "portrait" -> Icons.Rounded.ScreenLockPortrait
        "power_saving" -> Icons.Rounded.BatterySaver
        "wifi_calling" -> Icons.Rounded.PhoneInTalk
        "screen_rec" -> Icons.Rounded.Videocam
        "quick_share" -> Icons.Rounded.Share
        "scan_qr" -> Icons.Rounded.QrCodeScanner
        "multi_ctrl" -> Icons.Rounded.TouchApp
        "dark_mode" -> Icons.Rounded.DarkMode
        "mute" -> Icons.Rounded.NotificationsOff
        "alarm" -> Icons.Rounded.Alarm
        "battery_saver" -> Icons.Rounded.BatteryChargingFull
        "dnd" -> Icons.Rounded.DoNotDisturbOn
        "location" -> Icons.Rounded.LocationOn
        "sync" -> Icons.Rounded.Sync
        "nfc" -> Icons.Rounded.Nfc
        "night_light", "eye_comfort" -> Icons.Rounded.RemoveRedEye
        "aod" -> Icons.Rounded.AutoAwesome
        "extra_dim" -> Icons.Rounded.BrightnessLow
        "bedtime" -> Icons.Rounded.Bedtime
        "cast" -> Icons.Rounded.Cast
        else -> Icons.Rounded.AutoAwesome
    }

    fun accentColorFor(tile: TileConfig, look: LookSettings, systemPrimary: Color): Color {
        if (look.useMonetColors) return systemPrimary
        return when (look.iconColorMode) {
            IconColorMode.COLOR_OS -> Color(tile.colorHex)
            IconColorMode.SYSTEM -> systemPrimary
            IconColorMode.CUSTOM -> Color(look.customAccentHex)
        }
    }

    fun cardAccentColor(defaultHex: Long, look: LookSettings, systemPrimary: Color): Color {
        if (look.useMonetColors) return systemPrimary
        return when (look.iconColorMode) {
            IconColorMode.COLOR_OS -> Color(defaultHex)
            IconColorMode.SYSTEM -> systemPrimary
            IconColorMode.CUSTOM -> Color(look.customAccentHex)
        }
    }
}
