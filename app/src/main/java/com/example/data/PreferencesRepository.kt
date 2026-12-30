package com.example.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import android.net.Uri
import androidx.core.net.toUri
import com.example.ipc.ColorCCConfigProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json
import java.io.IOException

private val Context.colorCCDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "colorcc_preferences"
)

data class PersistedConfig(
    val look: LookSettings = LookSettings(),
    val cards: List<CardConfig> = ColorCCDefaults.defaultCards,
    val tiles: List<TileConfig> = ColorCCDefaults.defaultTiles,
    val wallpaper: WallpaperPreset = WallpaperPreset.EMBER,
    val activeSimId: String = "sim_1",
    val hotspotName: String = "ColorCC-AOSP",
    val hotspotPassword: String = "glass16flow"
)

class PreferencesRepository(private val context: Context) {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
        prettyPrint = true
    }

    private val providerUri: Uri = "content://${ColorCCConfigProvider.DEFAULT_AUTHORITY}".toUri()

    private object Keys {
        val LOOK_JSON = stringPreferencesKey("look_json")
        val CARDS_JSON = stringPreferencesKey("cards_json")
        val TILES_JSON = stringPreferencesKey("tiles_json")
        val WALLPAPER = stringPreferencesKey("wallpaper")
        val ACTIVE_SIM = stringPreferencesKey("active_sim")
    }

    val configFlow: Flow<PersistedConfig> = context.colorCCDataStore.data
        .catch { ex ->
            if (ex is IOException) {
                emit(androidx.datastore.preferences.core.emptyPreferences())
            } else {
                throw ex
            }
        }
        .map { prefs ->
            val look = prefs[Keys.LOOK_JSON]?.let {
                runCatching { json.decodeFromString<LookSettings>(it) }.getOrNull()
            } ?: LookSettings()

            val cards = prefs[Keys.CARDS_JSON]?.let {
                runCatching { json.decodeFromString<List<CardConfig>>(it) }.getOrNull()
            }?.takeIf { it.isNotEmpty() } ?: ColorCCDefaults.defaultCards

            val tiles = prefs[Keys.TILES_JSON]?.let {
                runCatching { json.decodeFromString<List<TileConfig>>(it) }.getOrNull()
            } ?: ColorCCDefaults.defaultTiles

            val wallpaper = prefs[Keys.WALLPAPER]?.let {
                runCatching { WallpaperPreset.valueOf(it) }.getOrNull()
            } ?: WallpaperPreset.EMBER

            val activeSim = prefs[Keys.ACTIVE_SIM] ?: "sim_1"

            PersistedConfig(
                look = look,
                cards = cards,
                tiles = tiles,
                wallpaper = wallpaper,
                activeSimId = activeSim
            )
        }

    suspend fun saveConfig(
        look: LookSettings,
        cards: List<CardConfig>,
        tiles: List<TileConfig>,
        wallpaper: WallpaperPreset,
        activeSimId: String
    ) {
        context.colorCCDataStore.edit { prefs ->
            prefs[Keys.LOOK_JSON] = json.encodeToString(look)
            prefs[Keys.CARDS_JSON] = json.encodeToString(cards)
            prefs[Keys.TILES_JSON] = json.encodeToString(tiles)
            prefs[Keys.WALLPAPER] = wallpaper.name
            prefs[Keys.ACTIVE_SIM] = activeSimId
        }
        syncToIpc(look, cards, tiles, wallpaper, activeSimId)
    }

    suspend fun saveWallpaper(wallpaper: WallpaperPreset) {
        context.colorCCDataStore.edit { prefs ->
            prefs[Keys.WALLPAPER] = wallpaper.name
        }
        syncCurrentToIpc()
    }

    suspend fun saveLook(look: LookSettings) {
        context.colorCCDataStore.edit { prefs ->
            prefs[Keys.LOOK_JSON] = json.encodeToString(look)
        }
        syncCurrentToIpc()
    }

    suspend fun saveTiles(tiles: List<TileConfig>) {
        context.colorCCDataStore.edit { prefs ->
            prefs[Keys.TILES_JSON] = json.encodeToString(tiles)
        }
        syncCurrentToIpc()
    }

    suspend fun saveActiveSim(simId: String) {
        context.colorCCDataStore.edit { prefs ->
            prefs[Keys.ACTIVE_SIM] = simId
        }
        syncCurrentToIpc()
    }

    suspend fun resetAll() {
        context.colorCCDataStore.edit { prefs ->
            prefs.clear()
        }
        syncToIpc(
            look = LookSettings(),
            cards = ColorCCDefaults.defaultCards,
            tiles = ColorCCDefaults.defaultTiles,
            wallpaper = WallpaperPreset.EMBER,
            activeSimId = "sim_1"
        )
    }

    suspend fun buildBackupJson(): String {
        val current = configFlow.first()
        val payload = ColorCCBackupPayload(
            schemaVersion = 1,
            exportedAtMs = System.currentTimeMillis(),
            look = current.look,
            cards = current.cards,
            tiles = current.tiles,
            wallpaper = current.wallpaper,
            activeSimId = current.activeSimId
        )
        return json.encodeToString(payload)
    }

    suspend fun importBackupJson(rawJson: String): Result<ColorCCBackupPayload> {
        return runCatching {
            val payload = json.decodeFromString<ColorCCBackupPayload>(rawJson)
            require(payload.cards.isNotEmpty()) { "Backup contains no control cards" }
            saveConfig(
                look = payload.look,
                cards = payload.cards,
                tiles = payload.tiles,
                wallpaper = payload.wallpaper,
                activeSimId = payload.activeSimId
            )
            payload
        }
    }

    suspend fun syncCurrentToIpc() {
        val current = configFlow.first()
        syncToIpc(current.look, current.cards, current.tiles, current.wallpaper, current.activeSimId)
    }

    private fun syncToIpc(
        look: LookSettings,
        cards: List<CardConfig>,
        tiles: List<TileConfig>,
        wallpaper: WallpaperPreset,
        activeSimId: String
    ) {
        val payload = ColorCCBackupPayload(
            schemaVersion = 1,
            exportedAtMs = System.currentTimeMillis(),
            look = look,
            cards = cards,
            tiles = tiles,
            wallpaper = wallpaper,
            activeSimId = activeSimId
        )
        DiagnosticStore.cacheLatestConfigJson(context, json.encodeToString(payload))
        runCatching {
            context.contentResolver.notifyChange(providerUri, null)
        }
    }
}
