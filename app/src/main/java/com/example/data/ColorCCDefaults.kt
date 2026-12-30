package com.example.data

import android.provider.Settings

object ColorCCDefaults {

    val defaultCards: List<CardConfig> = listOf(
        CardConfig(id = "card_wifi", type = CardType.WIFI, colSpan = 2, rowSpan = 1),
        CardConfig(id = "card_bluetooth", type = CardType.BLUETOOTH, colSpan = 2, rowSpan = 1),
        CardConfig(id = "card_media", type = CardType.MEDIA, colSpan = 2, rowSpan = 2),
        CardConfig(id = "card_brightness", type = CardType.BRIGHTNESS, colSpan = 1, rowSpan = 2),
        CardConfig(id = "card_volume", type = CardType.VOLUME, colSpan = 1, rowSpan = 2),
        CardConfig(id = "card_sound_modes", type = CardType.SOUND_MODES, colSpan = 2, rowSpan = 1),
        CardConfig(id = "card_mobile_data", type = CardType.MOBILE_DATA, colSpan = 2, rowSpan = 1)
    )

    val allAvailableTiles: List<TileConfig> = listOf(
        // Page 1 — ColorCC layout with AOSP Android 16 defaults (Night Light, Extra Dim, Screen recorder, Scan QR code)
        TileConfig("flight", "Flight\nmode", "flight", 0xFFFF9F1C, isActive = false, settingsAction = Settings.ACTION_AIRPLANE_MODE_SETTINGS),
        TileConfig("night_light", "Night Light", "night_light", 0xFFFFB703, isActive = false, settingsAction = Settings.ACTION_DISPLAY_SETTINGS),
        TileConfig("hotspot", "Mobile\nHotspot", "hotspot", 0xFF3E8BFF, isActive = false, supportsMenu = true, settingsAction = Settings.ACTION_WIRELESS_SETTINGS),
        TileConfig("torch", "Torch", "torch", 0xFFFFC83D, isActive = true, supportsMenu = true),
        TileConfig("portrait", "Portrait", "portrait", 0xFF4CC9F0, isActive = false, settingsAction = Settings.ACTION_DISPLAY_SETTINGS),
        TileConfig("power_saving", "Power\nsaving", "power_saving", 0xFF34C759, isActive = false, settingsAction = Settings.ACTION_BATTERY_SAVER_SETTINGS),
        TileConfig("extra_dim", "Extra dim", "extra_dim", 0xFFFF6B9E, isActive = false, settingsAction = Settings.ACTION_ACCESSIBILITY_SETTINGS),
        TileConfig("screen_rec", "Screen recorder", "screen_rec", 0xFFFF5E5B, isActive = false, settingsAction = Settings.ACTION_SETTINGS),
        TileConfig("quick_share", "Quick Share", "quick_share", 0xFF2B7FFF, isActive = true, settingsAction = Settings.ACTION_SETTINGS),
        TileConfig("scan_qr", "Scan QR code", "scan_qr", 0xFFA56EFF, isActive = false, settingsAction = Settings.ACTION_SETTINGS),
        TileConfig("wifi_calling", "Wi-Fi Calling", "wifi_calling", 0xFF2B7FFF, isActive = true, settingsAction = Settings.ACTION_WIFI_SETTINGS),
        TileConfig("dark_mode", "Dark mode", "dark_mode", 0xFF2B7FFF, isActive = true, settingsAction = Settings.ACTION_DISPLAY_SETTINGS),

        // Page 2 — additional AOSP & ColorCC tiles
        TileConfig("mute", "Mute", "mute", 0xFFFF4D94, isActive = true, settingsAction = Settings.ACTION_SOUND_SETTINGS),
        TileConfig("alarm", "Alarm", "alarm", 0xFFFF8C42, isActive = false, settingsAction = Settings.ACTION_DATE_SETTINGS),
        TileConfig("battery_saver", "Battery Saver", "battery_saver", 0xFF30D158, isActive = false, settingsAction = Settings.ACTION_BATTERY_SAVER_SETTINGS),
        TileConfig("dnd", "Do not disturb", "dnd", 0xFF7B61FF, isActive = false, supportsMenu = true, settingsAction = Settings.ACTION_NOTIFICATION_POLICY_ACCESS_SETTINGS),
        TileConfig("location", "Location", "location", 0xFF20C997, isActive = true, settingsAction = Settings.ACTION_LOCATION_SOURCE_SETTINGS),
        TileConfig("sync", "Sync", "sync", 0xFF3E8BFF, isActive = true, settingsAction = Settings.ACTION_SYNC_SETTINGS),
        TileConfig("nfc", "NFC", "nfc", 0xFF00B4D8, isActive = false, settingsAction = Settings.ACTION_NFC_SETTINGS),
        TileConfig("curtain", "Screen curtain", "curtain", 0xFF7C8CFF, isActive = false, settingsAction = Settings.ACTION_DISPLAY_SETTINGS),
        TileConfig("aod", "Always On", "aod", 0xFF8E7CFF, isActive = false, settingsAction = Settings.ACTION_DISPLAY_SETTINGS),
        TileConfig("multi_ctrl", "Multi control", "multi_ctrl", 0xFF2B7FFF, isActive = false, settingsAction = Settings.ACTION_SETTINGS),
        TileConfig("bedtime", "Bedtime", "bedtime", 0xFF5E60CE, isActive = false, settingsAction = Settings.ACTION_DISPLAY_SETTINGS),
        TileConfig("cast", "Smart View", "cast", 0xFF4CC9F0, isActive = false, settingsAction = Settings.ACTION_CAST_SETTINGS)
    )

    val defaultTiles: List<TileConfig> = allAvailableTiles

    val defaultTracks: List<MediaTrack> = listOf(
        MediaTrack(
            id = "track_1",
            title = "Midnight Skyline",
            artist = "Velvet Pulse",
            durationSec = 156,
            accentHex = 0xFF9E8CFF,
            secondaryHex = 0xFFC77DFF,
            artKey = "night"
        ),
        MediaTrack(
            id = "track_2",
            title = "Horizon Glow",
            artist = "Kaito Drift",
            durationSec = 214,
            accentHex = 0xFFFF7A59,
            secondaryHex = 0xFFFFC15E,
            artKey = "ocean"
        )
    )

    val defaultNotifications: List<NotificationItem> = listOf(
        NotificationItem(
            id = "notif_1",
            appName = "ColorCC",
            title = "Liquid glass engine active",
            body = "Tilt your phone to see specular highlights shift along each card edge.",
            timeAgo = "now",
            iconKey = "glass",
            accentHex = 0xFF9E8CFF
        ),
        NotificationItem(
            id = "notif_2",
            appName = "Messages",
            title = "Maya Lin",
            body = "That new blur theme looks crisp! Send me the tint preset values.",
            timeAgo = "4m",
            iconKey = "message",
            accentHex = 0xFF3E8BFF
        ),
        NotificationItem(
            id = "notif_3",
            appName = "Music",
            title = "Midnight Skyline · Velvet Pulse",
            body = "Tap the media card to expand the full-screen glass player.",
            timeAgo = "12m",
            iconKey = "music",
            accentHex = 0xFFFF5E8E
        )
    )

    val sampleWifiNetworks: List<WifiNetwork> = listOf(
        WifiNetwork("Studio_5G", 4, true, connected = true),
        WifiNetwork("ColorOS_Lab", 3, true),
        WifiNetwork("Guest_WiFi", 2, false),
        WifiNetwork("FiberHome_2.4G", 1, true)
    )

    val sampleBluetoothDevices: List<BluetoothDeviceItem> = listOf(
        BluetoothDeviceItem("Buds3 Pro", "Audio", 88, connected = true),
        BluetoothDeviceItem("Watch Ultra", "Wearable", 74, connected = true),
        BluetoothDeviceItem("Sony WH-1000XM5", "Headphones", 62, connected = false),
        BluetoothDeviceItem("Keychron K3", "Keyboard", 95, connected = false)
    )

    val sampleSims: List<SimOption> = listOf(
        SimOption("sim_1", "SIM 1 · Vodafone", "5G Auto · Primary data", "•••• 4821"),
        SimOption("sim_2", "SIM 2 · Orange", "4G LTE · Roaming ready", "•••• 9104")
    )

    val sampleAudioOutputs: List<AudioOutputDevice> = listOf(
        AudioOutputDevice("phone", "This phone", "Speaker", null),
        AudioOutputDevice("buds", "Buds3 Pro", "Bluetooth LE", 88),
        AudioOutputDevice("xm5", "WH-1000XM5", "LDAC Audio", 62)
    )

    val customColorSwatches: List<Long> = listOf(
        0xFF3E8BFF, // Ocean Blue
        0xFF9E8CFF, // Iris Violet
        0xFFFF4D94, // Rose Magenta
        0xFFFF8C42, // Sunset Amber
        0xFF30D158, // Emerald Green
        0xFF00C2D1, // Aqua Cyan
        0xFFFF5E5B, // Coral Red
        0xFFFFC83D  // Solar Gold
    )
}
