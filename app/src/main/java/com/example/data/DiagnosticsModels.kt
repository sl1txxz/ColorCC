package com.example.data

import kotlinx.serialization.Serializable

@Serializable
enum class HookState(val label: String) {
    ACTIVE("Active"),
    FALLBACK("Fallback"),
    MISSING("Not found"),
    STANDBY("Standby"),
    ERROR("Error")
}

@Serializable
data class HookTargetStatus(
    val target: String,
    val state: HookState,
    val detail: String,
    val updatedAtMs: Long = System.currentTimeMillis()
)

@Serializable
data class DiagnosticLogEntry(
    val timestamp: String,
    val level: String,
    val tag: String,
    val message: String
)

@Serializable
data class ModuleHealthState(
    val lsposedActive: Boolean = false,
    val androidRelease: String = "",
    val sdkInt: Int = 0,
    val romFlavor: String = "",
    val qsStack: String = "Standby (enable in LSPosed)",
    val crashCount: Int = 0,
    val maxCrashes: Int = 3,
    val blurCapable: Boolean = false,
    val hookStatuses: List<HookTargetStatus> = emptyList(),
    val logs: List<DiagnosticLogEntry> = emptyList()
) {
    val autoDisabled: Boolean
        get() = crashCount >= maxCrashes
}

@Serializable
data class ColorCCBackupPayload(
    val schemaVersion: Int = 1,
    val exportedAtMs: Long = System.currentTimeMillis(),
    val look: LookSettings = LookSettings(),
    val cards: List<CardConfig> = ColorCCDefaults.defaultCards,
    val tiles: List<TileConfig> = ColorCCDefaults.defaultTiles,
    val wallpaper: WallpaperPreset = WallpaperPreset.EMBER,
    val activeSimId: String = "sim_1"
)
