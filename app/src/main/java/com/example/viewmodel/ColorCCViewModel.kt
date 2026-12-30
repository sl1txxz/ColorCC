package com.example.viewmodel

import android.app.Activity
import android.app.Application
import android.media.AudioManager
import android.provider.Settings
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDestination
import com.example.data.BlurPreset
import com.example.data.CardConfig
import com.example.data.CardType
import com.example.data.ColorCCDefaults
import com.example.data.EditorTab
import com.example.data.GlassStyle
import com.example.data.IconColorMode
import com.example.data.LookSettings
import com.example.data.MediaTrack
import com.example.data.NoneColorMode
import com.example.data.NotificationItem
import com.example.data.OverlaySheet
import com.example.data.PreferencesRepository
import com.example.data.RepeatMode
import com.example.data.SoundMode
import com.example.data.TileConfig
import android.content.ContentResolver
import android.net.Uri
import com.example.data.DiagnosticStore
import com.example.data.ModuleHealthState
import com.example.data.WallpaperPreset
import com.example.device.DeviceControlBridge
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ColorCCUiState(
    val destination: AppDestination = AppDestination.CONTROL_CENTRE,
    val editorTab: EditorTab = EditorTab.LAYOUT,
    val overlay: OverlaySheet = OverlaySheet.None,

    // Persisted customization
    val look: LookSettings = LookSettings(),
    val cards: List<CardConfig> = ColorCCDefaults.defaultCards,
    val tiles: List<TileConfig> = ColorCCDefaults.defaultTiles,
    val wallpaper: WallpaperPreset = WallpaperPreset.EMBER,

    // Draft copies inside Editor (Done saves, Cancel discards)
    val draftLook: LookSettings = LookSettings(),
    val draftCards: List<CardConfig> = ColorCCDefaults.defaultCards,
    val draftTiles: List<TileConfig> = ColorCCDefaults.defaultTiles,

    // Live panel toggles & sliders
    val wifiEnabled: Boolean = true,
    val wifiNetworkName: String = "Studio_5G",
    val bluetoothEnabled: Boolean = true,
    val bluetoothDeviceName: String = "Buds3 Pro",
    val mobileDataEnabled: Boolean = true,
    val activeSimId: String = "sim_1",
    val hotspotEnabled: Boolean = false,
    val hotspotName: String = "Galaxy-ColorCC",
    val hotspotPassword: String = "glass16flow",
    val dndTimerHours: Int? = null,
    val vpnActive: Boolean = false,

    val brightness: Float = 0.72f,
    val isDraggingBrightness: Boolean = false,
    val autoBrightness: Boolean = true,
    val darkModeEnabled: Boolean = true,
    val extraBrightness: Boolean = false,
    val adaptiveTone: Boolean = true,

    val mediaVolume: Float = 0.56f,
    val ringVolume: Float = 0.45f,
    val notifVolume: Float = 0.50f,
    val systemVolume: Float = 0.35f,
    val soundMode: SoundMode = SoundMode.SILENT,
    val torchBrightness: Float = 0.65f,

    // Media player state
    val tracks: List<MediaTrack> = ColorCCDefaults.defaultTracks,
    val currentTrackIndex: Int = 0,
    val isPlaying: Boolean = true,
    val playbackPositionSec: Int = 52,
    val shuffleEnabled: Boolean = false,
    val repeatMode: RepeatMode = RepeatMode.ONE,
    val activeAudioOutputId: String = "phone",
    val dualAudioEnabled: Boolean = false,
    val selectedWifiSsids: Set<String> = setOf("Studio_5G"),
    val connectedBtNames: Set<String> = setOf("Buds3 Pro", "Watch Ultra"),

    // Notifications shade
    val notifications: List<NotificationItem> = ColorCCDefaults.defaultNotifications,
    val statusMessage: String? = null
) {
    val currentTrack: MediaTrack
        get() = tracks.getOrElse(currentTrackIndex) { tracks.first() }

    val removedCards: List<CardConfig>
        get() {
            val activeIds = draftCards.map { it.id }.toSet()
            return ColorCCDefaults.defaultCards.filter { it.id !in activeIds }
        }

    val removedTiles: List<TileConfig>
        get() {
            val activeIds = draftTiles.map { it.id }.toSet()
            return ColorCCDefaults.allAvailableTiles.filter { it.id !in activeIds }
        }
}

class ColorCCViewModel(application: Application) : AndroidViewModel(application) {

    private val repo = PreferencesRepository(application)
    val bridge = DeviceControlBridge(application)

    private val _uiState = MutableStateFlow(ColorCCUiState())
    val uiState: StateFlow<ColorCCUiState> = _uiState.asStateFlow()
    val healthState: StateFlow<ModuleHealthState> = DiagnosticStore.healthFlow

    init {
        DiagnosticStore.initialize(application)
        viewModelScope.launch {
            repo.syncCurrentToIpc()
        }
        viewModelScope.launch {
            repo.configFlow.collect { persisted ->
                _uiState.update { state ->
                    state.copy(
                        look = persisted.look,
                        cards = persisted.cards,
                        tiles = persisted.tiles,
                        wallpaper = persisted.wallpaper,
                        activeSimId = persisted.activeSimId,
                        draftLook = if (state.destination == AppDestination.EDITOR) state.draftLook else persisted.look,
                        draftCards = if (state.destination == AppDestination.EDITOR) state.draftCards else persisted.cards,
                        draftTiles = if (state.destination == AppDestination.EDITOR) state.draftTiles else persisted.tiles
                    )
                }
            }
        }

        // Sync initial device state safely
        syncDeviceTelemetry()

        // Smooth media timeline progression when playing
        viewModelScope.launch {
            while (true) {
                delay(1000L)
                _uiState.update { state ->
                    if (!state.isPlaying) return@update state
                    val maxSec = state.currentTrack.durationSec.coerceAtLeast(1)
                    val nextPos = state.playbackPositionSec + 1
                    if (nextPos >= maxSec) {
                        when (state.repeatMode) {
                            RepeatMode.ONE -> state.copy(playbackPositionSec = 0)
                            RepeatMode.ALL -> {
                                val nextIdx = (state.currentTrackIndex + 1) % state.tracks.size
                                state.copy(currentTrackIndex = nextIdx, playbackPositionSec = 0)
                            }
                            RepeatMode.OFF -> state.copy(isPlaying = false, playbackPositionSec = 0)
                        }
                    } else {
                        state.copy(playbackPositionSec = nextPos)
                    }
                }
            }
        }
    }

    fun syncDeviceTelemetry() {
        _uiState.update { state ->
            state.copy(
                mediaVolume = bridge.getNormalizedVolume(AudioManager.STREAM_MUSIC).takeIf { it > 0f } ?: state.mediaVolume,
                ringVolume = bridge.getNormalizedVolume(AudioManager.STREAM_RING),
                notifVolume = bridge.getNormalizedVolume(AudioManager.STREAM_NOTIFICATION),
                systemVolume = bridge.getNormalizedVolume(AudioManager.STREAM_SYSTEM),
                vpnActive = bridge.isVpnActive(),
                wifiEnabled = bridge.isWifiEnabled()
            )
        }
    }

    fun clearStatusMessage() {
        _uiState.update { it.copy(statusMessage = null) }
    }

    private fun postMessage(message: String) {
        _uiState.update { it.copy(statusMessage = message) }
    }

    // Navigation & overlays
    fun openEditor(initialTab: EditorTab = EditorTab.LAYOUT) {
        _uiState.update { state ->
            state.copy(
                destination = AppDestination.EDITOR,
                editorTab = initialTab,
                overlay = OverlaySheet.None,
                draftLook = state.look,
                draftCards = state.cards,
                draftTiles = state.tiles
            )
        }
    }

    fun selectEditorTab(tab: EditorTab) {
        _uiState.update { it.copy(editorTab = tab) }
    }

    fun commitEditorChanges() {
        val current = _uiState.value
        _uiState.update { state ->
            state.copy(
                look = state.draftLook,
                cards = state.draftCards,
                tiles = state.draftTiles,
                destination = AppDestination.CONTROL_CENTRE,
                overlay = OverlaySheet.None
            )
        }
        viewModelScope.launch {
            repo.saveConfig(
                look = current.draftLook,
                cards = current.draftCards,
                tiles = current.draftTiles,
                wallpaper = current.wallpaper,
                activeSimId = current.activeSimId
            )
        }
        postMessage("Saved layout and glass look")
    }

    fun discardEditorChanges() {
        _uiState.update { state ->
            state.copy(
                destination = AppDestination.CONTROL_CENTRE,
                overlay = OverlaySheet.None,
                draftLook = state.look,
                draftCards = state.cards,
                draftTiles = state.tiles
            )
        }
    }

    fun openSettings() {
        _uiState.update { it.copy(destination = AppDestination.SETTINGS, overlay = OverlaySheet.None) }
    }

    fun openDiagnostics() {
        DiagnosticStore.initialize(getApplication())
        _uiState.update { it.copy(destination = AppDestination.DIAGNOSTICS, overlay = OverlaySheet.None) }
    }

    fun refreshDiagnostics() {
        DiagnosticStore.initialize(getApplication())
        postMessage("Refreshed ROM & hook status")
    }

    fun resetCrashCounter() {
        DiagnosticStore.resetCrashCounter(getApplication())
        postMessage("Crash counter cleared (restart System UI to retry hooks)")
    }

    fun clearDiagnosticLogs() {
        DiagnosticStore.clearLogs()
        postMessage("Cleared diagnostic logs")
    }

    fun formatLogsReport(): String = DiagnosticStore.formatLogsForExport()

    fun notifyStatus(message: String) = postMessage(message)

    fun exportBackupToUri(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = repo.buildBackupJson()
                resolver.openOutputStream(uri)?.use { out ->
                    out.write(raw.toByteArray(Charsets.UTF_8))
                } ?: error("Unable to open destination file")
                DiagnosticStore.appendLog("INFO", "Backup", "Exported ColorCC JSON backup")
            }.onSuccess {
                postMessage("Backup exported as JSON")
            }.onFailure { err ->
                DiagnosticStore.appendLog("ERROR", "Backup", "Export failed: ${err.message}")
                postMessage("Export failed: ${err.message}")
            }
        }
    }

    fun importBackupFromUri(resolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            runCatching {
                val raw = resolver.openInputStream(uri)?.use { input ->
                    input.bufferedReader(Charsets.UTF_8).readText()
                } ?: error("Unable to read selected file")
                repo.importBackupJson(raw).getOrThrow()
            }.onSuccess {
                DiagnosticStore.appendLog("INFO", "Backup", "Imported ColorCC JSON backup & synced IPC")
                postMessage("Backup restored and synced")
            }.onFailure { err ->
                DiagnosticStore.appendLog("ERROR", "Backup", "Import failed: ${err.message}")
                postMessage("Invalid backup: ${err.message}")
            }
        }
    }

    fun openMediaOutput() {
        val launchedNative = bridge.openAospMediaOutputDialog()
        if (!launchedNative) {
            showOverlay(OverlaySheet.MediaOutput)
        }
    }

    fun navigateHome() {
        _uiState.update { it.copy(destination = AppDestination.CONTROL_CENTRE, overlay = OverlaySheet.None) }
    }

    fun showOverlay(sheet: OverlaySheet) {
        _uiState.update { it.copy(overlay = sheet) }
    }

    fun dismissOverlay() {
        _uiState.update { it.copy(overlay = OverlaySheet.None) }
    }

    // Back button behavior matching ColorCC README: closes menu first, then sub-screen
    fun handleBack(): Boolean {
        val state = _uiState.value
        return when {
            state.overlay != OverlaySheet.None -> {
                dismissOverlay()
                true
            }
            state.destination == AppDestination.DIAGNOSTICS -> {
                openSettings()
                true
            }
            state.destination == AppDestination.EDITOR -> {
                discardEditorChanges()
                true
            }
            state.destination == AppDestination.SETTINGS -> {
                navigateHome()
                true
            }
            else -> false
        }
    }

    // Control Centre toggles
    fun toggleWifi() {
        _uiState.update { it.copy(wifiEnabled = !it.wifiEnabled) }
    }

    fun connectWifi(ssid: String) {
        _uiState.update { it.copy(wifiEnabled = true, wifiNetworkName = ssid, selectedWifiSsids = setOf(ssid)) }
    }

    fun toggleBluetooth() {
        _uiState.update { it.copy(bluetoothEnabled = !it.bluetoothEnabled) }
    }

    fun toggleBluetoothDevice(name: String) {
        _uiState.update { state ->
            val next = if (name in state.connectedBtNames) state.connectedBtNames - name else state.connectedBtNames + name
            state.copy(
                bluetoothEnabled = true,
                connectedBtNames = next,
                bluetoothDeviceName = next.firstOrNull() ?: "Not connected"
            )
        }
    }

    fun toggleMobileData() {
        _uiState.update { it.copy(mobileDataEnabled = !it.mobileDataEnabled) }
    }

    fun selectSim(simId: String) {
        _uiState.update { it.copy(activeSimId = simId, mobileDataEnabled = true) }
        viewModelScope.launch { repo.saveActiveSim(simId) }
    }

    fun setSoundMode(mode: SoundMode) {
        val appliedToSystem = bridge.setRingerMode(mode)
        _uiState.update { it.copy(soundMode = mode) }
        if (mode == SoundMode.SILENT && !appliedToSystem && !bridge.hasNotificationPolicyAccess) {
            postMessage("Grant Do Not Disturb access in Settings to silence system ringer")
        }
    }

    fun setBrightness(value: Float, activity: Activity?) {
        val clamped = value.coerceIn(0.05f, 1f)
        _uiState.update { it.copy(brightness = clamped) }
        bridge.applyWindowBrightness(activity, clamped)
    }

    fun setDraggingBrightness(dragging: Boolean) {
        _uiState.update { it.copy(isDraggingBrightness = dragging) }
    }

    fun toggleAutoBrightness() = _uiState.update { it.copy(autoBrightness = !it.autoBrightness) }
    fun toggleDarkModeSetting() = _uiState.update { it.copy(darkModeEnabled = !it.darkModeEnabled) }
    fun toggleExtraBrightness() = _uiState.update { it.copy(extraBrightness = !it.extraBrightness) }
    fun toggleAdaptiveTone() = _uiState.update { it.copy(adaptiveTone = !it.adaptiveTone) }

    fun setMediaVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        _uiState.update { it.copy(mediaVolume = clamped) }
        bridge.setNormalizedVolume(clamped, AudioManager.STREAM_MUSIC)
    }

    fun setRingVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        bridge.setNormalizedVolume(clamped, AudioManager.STREAM_RING)
        _uiState.update { state ->
            state.copy(
                ringVolume = clamped,
                soundMode = if (clamped <= 0.02f) SoundMode.SILENT else if (state.soundMode == SoundMode.SILENT) SoundMode.RING else state.soundMode
            )
        }
    }

    fun setNotifVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        _uiState.update { it.copy(notifVolume = clamped) }
        bridge.setNormalizedVolume(clamped, AudioManager.STREAM_NOTIFICATION)
    }

    fun setSystemVolume(value: Float) {
        val clamped = value.coerceIn(0f, 1f)
        _uiState.update { it.copy(systemVolume = clamped) }
        bridge.setNormalizedVolume(clamped, AudioManager.STREAM_SYSTEM)
    }

    fun setTorchBrightness(value: Float) {
        val clamped = value.coerceIn(0.1f, 1f)
        _uiState.update { state ->
            val updatedTiles = state.tiles.map { if (it.id == "torch") it.copy(isActive = true) else it }
            state.copy(torchBrightness = clamped, tiles = updatedTiles)
        }
        bridge.setTorchEnabled(true, clamped)
    }

    fun setDndTimer(hours: Int?) {
        _uiState.update { state ->
            val active = hours != null
            val updatedTiles = state.tiles.map { if (it.id == "dnd") it.copy(isActive = active) else it }
            state.copy(dndTimerHours = hours, tiles = updatedTiles)
        }
        postMessage(if (hours != null) "Do Not Disturb on for ${hours}h" else "Do Not Disturb turned off")
    }

    fun toggleHotspot() {
        _uiState.update { state ->
            val next = !state.hotspotEnabled
            val updated = state.tiles.map { if (it.id == "hotspot") it.copy(isActive = next) else it }
            state.copy(hotspotEnabled = next, tiles = updated)
        }
    }

    fun onTileTap(tileId: String) {
        val currentTile = _uiState.value.tiles.find { it.id == tileId } ?: return
        val nextActive = !currentTile.isActive

        if (tileId == "torch") {
            val hwOk = bridge.setTorchEnabled(nextActive, _uiState.value.torchBrightness)
            if (!hwOk && nextActive && !bridge.hasTorchHardware) {
                postMessage("Torch simulated (no flash hardware detected)")
            }
        }
        if (tileId == "hotspot") {
            _uiState.update { it.copy(hotspotEnabled = nextActive) }
        }
        if (tileId == "dark_mode") {
            _uiState.update { it.copy(darkModeEnabled = nextActive) }
        }

        _uiState.update { state ->
            val updated = state.tiles.map { if (it.id == tileId) it.copy(isActive = nextActive) else it }
            state.copy(tiles = updated)
        }
        viewModelScope.launch {
            repo.saveTiles(_uiState.value.tiles)
        }
    }

    fun onTileLongPress(tile: TileConfig) {
        when (tile.id) {
            "hotspot" -> showOverlay(OverlaySheet.HotspotMenu)
            "dnd" -> showOverlay(OverlaySheet.DndMenu)
            "torch" -> showOverlay(OverlaySheet.TorchSlider)
            else -> {
                if (tile.settingsAction.isNotBlank()) {
                    bridge.openSystemSettings(tile.settingsAction)
                } else {
                    bridge.openSystemSettings(Settings.ACTION_SETTINGS)
                }
            }
        }
    }

    // Media player controls
    fun togglePlayPause() = _uiState.update { it.copy(isPlaying = !it.isPlaying) }

    fun nextTrack() = _uiState.update { state ->
        val nextIdx = if (state.shuffleEnabled && state.tracks.size > 1) {
            (state.currentTrackIndex + 1) % state.tracks.size
        } else {
            (state.currentTrackIndex + 1) % state.tracks.size
        }
        state.copy(currentTrackIndex = nextIdx, playbackPositionSec = 0, isPlaying = true)
    }

    fun previousTrack() = _uiState.update { state ->
        if (state.playbackPositionSec > 4) {
            state.copy(playbackPositionSec = 0)
        } else {
            val prevIdx = if (state.currentTrackIndex == 0) state.tracks.lastIndex else state.currentTrackIndex - 1
            state.copy(currentTrackIndex = prevIdx, playbackPositionSec = 0, isPlaying = true)
        }
    }

    fun seekTo(fraction: Float) = _uiState.update { state ->
        val pos = (fraction.coerceIn(0f, 1f) * state.currentTrack.durationSec).toInt()
        state.copy(playbackPositionSec = pos)
    }

    fun toggleShuffle() = _uiState.update { it.copy(shuffleEnabled = !it.shuffleEnabled) }

    fun cycleRepeatMode() = _uiState.update { state ->
        val next = when (state.repeatMode) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        state.copy(repeatMode = next)
    }

    fun selectAudioOutput(id: String) = _uiState.update { it.copy(activeAudioOutputId = id) }
    fun toggleDualAudio() = _uiState.update { it.copy(dualAudioEnabled = !it.dualAudioEnabled) }

    // Notifications
    fun dismissNotification(id: String) {
        _uiState.update { state -> state.copy(notifications = state.notifications.filterNot { it.id == id }) }
    }

    fun clearAllNotifications() {
        _uiState.update { it.copy(notifications = emptyList()) }
    }

    fun restoreSampleNotifications() {
        _uiState.update { it.copy(notifications = ColorCCDefaults.defaultNotifications) }
    }

    // Wallpaper
    fun cycleWallpaper() {
        val all = WallpaperPreset.entries
        val next = all[(all.indexOf(_uiState.value.wallpaper) + 1) % all.size]
        setWallpaper(next)
    }

    fun setWallpaper(preset: WallpaperPreset) {
        _uiState.update { it.copy(wallpaper = preset) }
        viewModelScope.launch { repo.saveWallpaper(preset) }
    }

    // Editor Layout CRUD
    fun removeDraftCard(cardId: String) {
        _uiState.update { state ->
            if (state.draftCards.size <= 1) return@update state
            state.copy(draftCards = state.draftCards.filterNot { it.id == cardId })
        }
    }

    fun addDraftCard(card: CardConfig) {
        _uiState.update { state ->
            if (state.draftCards.any { it.id == card.id }) return@update state
            state.copy(draftCards = state.draftCards + card)
        }
    }

    fun resizeDraftCard(cardId: String) {
        _uiState.update { state ->
            val updated = state.draftCards.map { card ->
                if (card.id != cardId) return@map card
                when (card.type) {
                    CardType.BRIGHTNESS, CardType.VOLUME -> {
                        // Vertical pill (1x2) <-> Horizontal slider (2x1)
                        if (card.horizontal) card.copy(colSpan = 1, rowSpan = 2, horizontal = false)
                        else card.copy(colSpan = 2, rowSpan = 1, horizontal = true)
                    }
                    CardType.MEDIA -> {
                        if (card.colSpan == 2) card.copy(colSpan = 4, rowSpan = 2)
                        else card.copy(colSpan = 2, rowSpan = 2)
                    }
                    else -> {
                        if (card.colSpan == 2) card.copy(colSpan = 4, rowSpan = 1)
                        else card.copy(colSpan = 2, rowSpan = 1)
                    }
                }
            }
            state.copy(draftCards = updated)
        }
    }

    fun moveDraftCard(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            if (fromIndex !in state.draftCards.indices || toIndex !in state.draftCards.indices) return@update state
            val mutable = state.draftCards.toMutableList()
            val item = mutable.removeAt(fromIndex)
            mutable.add(toIndex, item)
            state.copy(draftCards = mutable)
        }
    }

    fun removeDraftTile(tileId: String) {
        _uiState.update { state ->
            state.copy(draftTiles = state.draftTiles.filterNot { it.id == tileId })
        }
    }

    fun addDraftTile(tile: TileConfig) {
        _uiState.update { state ->
            if (state.draftTiles.any { it.id == tile.id }) return@update state
            state.copy(draftTiles = state.draftTiles + tile)
        }
    }

    fun toggleDraftTileSize(tileId: String) {
        _uiState.update { state ->
            val updated = state.draftTiles.map { tile ->
                if (tile.id != tileId) tile
                else tile.copy(colSpan = if (tile.colSpan == 1) 2 else 1)
            }
            state.copy(draftTiles = updated)
        }
    }

    fun moveDraftTile(fromIndex: Int, toIndex: Int) {
        _uiState.update { state ->
            if (fromIndex !in state.draftTiles.indices || toIndex !in state.draftTiles.indices) return@update state
            val mutable = state.draftTiles.toMutableList()
            val item = mutable.removeAt(fromIndex)
            mutable.add(toIndex, item)
            state.copy(draftTiles = mutable)
        }
    }

    // Editor Look updates
    fun updateDraftLook(transform: (LookSettings) -> LookSettings) {
        _uiState.update { state -> state.copy(draftLook = transform(state.draftLook)) }
    }

    fun setGlassStyle(style: GlassStyle) = updateDraftLook { it.copy(glassStyle = style) }
    fun setNoneColorMode(mode: NoneColorMode) = updateDraftLook { it.copy(noneColorMode = mode) }
    fun setBlurPreset(preset: BlurPreset) = updateDraftLook { it.copy(blurPreset = preset) }
    fun setIconColorMode(mode: IconColorMode) = updateDraftLook { it.copy(iconColorMode = mode) }

    fun resetLookDraft() {
        _uiState.update { it.copy(draftLook = LookSettings()) }
        postMessage("Look settings reset")
    }

    fun resetLayoutAndLookDraft() {
        _uiState.update {
            it.copy(
                draftLook = LookSettings(),
                draftCards = ColorCCDefaults.defaultCards,
                draftTiles = ColorCCDefaults.defaultTiles
            )
        }
        postMessage("Layout, tiles, and look reset to default")
    }

    fun resetEverythingFromSettings() {
        viewModelScope.launch {
            repo.resetAll()
        }
        _uiState.update {
            it.copy(
                look = LookSettings(),
                draftLook = LookSettings(),
                cards = ColorCCDefaults.defaultCards,
                draftCards = ColorCCDefaults.defaultCards,
                tiles = ColorCCDefaults.defaultTiles,
                draftTiles = ColorCCDefaults.defaultTiles,
                wallpaper = WallpaperPreset.EMBER,
                notifications = ColorCCDefaults.defaultNotifications
            )
        }
        postMessage("ColorCC restored to factory defaults")
    }

    fun openDeviceSettings(action: String) {
        bridge.openSystemSettings(action)
    }

    fun toggleTiltShineFromSettings() {
        val next = !_uiState.value.look.tiltEdgeShine
        val updated = _uiState.value.look.copy(tiltEdgeShine = next)
        _uiState.update { it.copy(look = updated, draftLook = updated) }
        viewModelScope.launch { repo.saveLook(updated) }
    }

    fun toggleVpnBadgeFromSettings() {
        val next = !_uiState.value.look.showVpnIndicator
        val updated = _uiState.value.look.copy(showVpnIndicator = next)
        _uiState.update { it.copy(look = updated, draftLook = updated) }
        viewModelScope.launch { repo.saveLook(updated) }
    }
}
