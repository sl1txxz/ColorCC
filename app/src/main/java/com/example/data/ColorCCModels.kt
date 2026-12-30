package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class GlassStyle(val displayName: String, val subtitle: String) {
    LIQUID("Liquid", "Clear bending glass with shifting edge shine"),
    FROSTED("Frosted", "Milky translucent blur with glowing colour"),
    OPAQUE("Opaque", "Glossy obsidian surface"),
    NONE("None", "Flat solid shapes without glass effects")
}

@Serializable
enum class NoneColorMode(val displayName: String) {
    AUTO("Follow theme"),
    DARK("Always black"),
    LIGHT("Always white")
}

@Serializable
enum class BlurPreset(val displayName: String, val strength: Float) {
    LIGHT("Light", 0.30f),
    NORMAL("Normal", 0.58f),
    STRONG("Strong", 0.88f),
    CUSTOM("Custom", -1f)
}

@Serializable
enum class IconColorMode(val displayName: String) {
    COLOR_OS("ColorOS"),
    SYSTEM("System"),
    CUSTOM("Custom")
}

@Serializable
enum class WallpaperPreset(val displayName: String, val subtitle: String) {
    EMBER("Ember", "Burgundy & warm amber bokeh"),
    AURORA("Aurora", "Midnight indigo, teal & violet"),
    PRISM("Prism", "Deep plum & soft orchid glow")
}

@Serializable
enum class CardType(val defaultTitle: String, val defaultCols: Int, val defaultRows: Int) {
    WIFI("Wi-Fi", 2, 1),
    BLUETOOTH("Bluetooth", 2, 1),
    MEDIA("Media", 2, 2),
    BRIGHTNESS("Brightness", 1, 2),
    VOLUME("Volume", 1, 2),
    SOUND_MODES("Sound modes", 2, 1),
    MOBILE_DATA("Mobile data", 2, 1)
}

@Serializable
data class CardConfig(
    val id: String,
    val type: CardType,
    val colSpan: Int = type.defaultCols,
    val rowSpan: Int = type.defaultRows,
    val horizontal: Boolean = false
)

@Serializable
data class TileConfig(
    val id: String,
    val label: String,
    val iconKey: String,
    val colorHex: Long,
    val isActive: Boolean = false,
    val supportsMenu: Boolean = false,
    val settingsAction: String = "",
    val colSpan: Int = 1
)

@Serializable
data class LookSettings(
    val glassStyle: GlassStyle = GlassStyle.LIQUID,
    val noneColorMode: NoneColorMode = NoneColorMode.DARK,
    val tint: Float = 0.24f,
    val edgeShine: Float = 0.72f,
    val edgeWidth: Float = 0.40f,
    val edgeGlow: Float = 0.35f,
    val frost: Float = 0.50f,
    val colorStrength: Float = 0.65f,
    val thickness: Float = 0.52f,
    val blurPreset: BlurPreset = BlurPreset.NORMAL,
    val customBlurStrength: Float = 0.58f,
    val tileRowsPerPage: Int = 3,
    val showTileNames: Boolean = true,
    val iconColorMode: IconColorMode = IconColorMode.COLOR_OS,
    val customAccentHex: Long = 0xFF3E8BFF,
    val sliderJelly: Float = 0.65f,
    val glassNotifications: Boolean = true,
    val liquidSheetSwipe: Boolean = true,
    val tiltEdgeShine: Boolean = true,
    val showVpnIndicator: Boolean = true,
    val useMonetColors: Boolean = false,
    val splitShadeEnabled: Boolean = true
) {
    val effectiveBlurStrength: Float
        get() = if (blurPreset == BlurPreset.CUSTOM) customBlurStrength else blurPreset.strength
}

@Serializable
enum class SoundMode {
    RING, VIBRATE, SILENT
}

@Serializable
enum class RepeatMode {
    OFF, ALL, ONE
}

@Serializable
data class MediaTrack(
    val id: String,
    val title: String,
    val artist: String,
    val durationSec: Int,
    val accentHex: Long,
    val secondaryHex: Long,
    val artKey: String
)

@Serializable
data class NotificationItem(
    val id: String,
    val appName: String,
    val title: String,
    val body: String,
    val timeAgo: String,
    val iconKey: String,
    val accentHex: Long
)

data class WifiNetwork(
    val ssid: String,
    val signalLevel: Int,
    val secured: Boolean,
    val connected: Boolean = false
)

data class BluetoothDeviceItem(
    val name: String,
    val type: String,
    val battery: Int,
    val connected: Boolean = false
)

data class SimOption(
    val id: String,
    val carrier: String,
    val label: String,
    val numberHint: String
)

data class AudioOutputDevice(
    val id: String,
    val name: String,
    val typeLabel: String,
    val batteryPercent: Int? = null
)

sealed interface OverlaySheet {
    data object None : OverlaySheet
    data object WifiMenu : OverlaySheet
    data object BluetoothMenu : OverlaySheet
    data object MobileDataMenu : OverlaySheet
    data object HotspotMenu : OverlaySheet
    data object DndMenu : OverlaySheet
    data object TorchSlider : OverlaySheet
    data object BrightnessFull : OverlaySheet
    data object VolumeFull : OverlaySheet
    data object MediaPlayer : OverlaySheet
    data object MediaOutput : OverlaySheet
    data object AddItemSheet : OverlaySheet
}

enum class AppDestination {
    CONTROL_CENTRE,
    EDITOR,
    SETTINGS,
    DIAGNOSTICS
}

enum class EditorTab(val title: String) {
    LAYOUT("Layout"),
    LOOK("Look")
}
