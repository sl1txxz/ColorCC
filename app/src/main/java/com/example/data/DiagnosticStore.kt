package com.example.data

import android.content.Context
import android.os.Build
import android.view.WindowManager
import androidx.core.content.edit
import com.example.xposed.CrashGuard
import com.example.xposed.SafeReflect
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * In-process diagnostic store & ROM compatibility probe.
 * Also acts as the self-hook target for `ColorCCXposedEntry` so the UI accurately
 * reports whether LSPosed has activated this module.
 */
object DiagnosticStore {

    private const val MAX_LOG_ENTRIES = 250
    private const val PREFS_NAME = "colorcc_ipc_state"
    private const val KEY_LATEST_CONFIG = "latest_config_json"
    private const val KEY_APP_CRASH_COUNT = "app_crash_count"

    private val timeFormat = SimpleDateFormat("HH:mm:ss", Locale.US)

    private val _healthFlow = MutableStateFlow(ModuleHealthState())
    val healthFlow: StateFlow<ModuleHealthState> = _healthFlow.asStateFlow()

    /**
     * Intentionally kept as a simple non-inlined method so LSPosed can hook it
     * and return `true` when the module is active in the companion app process.
     */
    @JvmStatic
    fun isModuleActiveByXposed(): Boolean = false

    fun initialize(context: Context) {
        val lineageVersion = SafeReflect.getSystemProperty("ro.lineage.version")
        val pixelOsVersion = SafeReflect.getSystemProperty("ro.pixelos.version")
            .ifBlank { SafeReflect.getSystemProperty("ro.pixel.version") }
        val romFlavor = when {
            lineageVersion.isNotBlank() -> "LineageOS $lineageVersion"
            pixelOsVersion.isNotBlank() -> "PixelOS $pixelOsVersion"
            Build.DISPLAY.contains("lineage", ignoreCase = true) -> "Lineage-based (${Build.DISPLAY})"
            Build.DISPLAY.contains("pixel", ignoreCase = true) -> "Pixel/AOSP (${Build.DISPLAY})"
            else -> "AOSP (${Build.DISPLAY})"
        }

        val blurCapable = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            runCatching {
                val wm = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
                wm?.isCrossWindowBlurEnabled ?: false
            }.getOrDefault(false)
        } else {
            false
        }

        val lsposedActive = isModuleActiveByXposed()
        val crashCount = readEffectiveCrashCount(context)

        val defaultHooks = if (_healthFlow.value.hookStatuses.isEmpty()) {
            listOf(
                HookTargetStatus("SplitShadeStateController", HookState.STANDBY, "Routes left swipe to notifications, right to ColorCC"),
                HookTargetStatus("NotificationPanelViewController", HookState.STANDBY, "Liquid sheet motion & swipe-side tracking"),
                HookTargetStatus("ShadeHeaderController", HookState.STANDBY, "Optional glass tint on AOSP shade header"),
                HookTargetStatus("QSFragmentCompose", HookState.STANDBY, "Android 16 Jetpack Compose QS fragment host"),
                HookTargetStatus("QSImpl", HookState.STANDBY, "Legacy Quick Settings view host fallback"),
                HookTargetStatus(
                    "RenderEffectBlur",
                    if (blurCapable) HookState.ACTIVE else HookState.FALLBACK,
                    if (blurCapable) "Live blur enabled on this device" else "Cross-window blur off; frosted fallback active"
                ),
                HookTargetStatus("MediaOutputDialog", HookState.STANDBY, "Triggers AOSP Media Output with in-app fallback")
            )
        } else {
            _healthFlow.value.hookStatuses
        }

        _healthFlow.update {
            it.copy(
                lsposedActive = lsposedActive,
                androidRelease = Build.VERSION.RELEASE,
                sdkInt = Build.VERSION.SDK_INT,
                romFlavor = romFlavor,
                qsStack = if (lsposedActive) it.qsStack else "Companion preview (enable in LSPosed)",
                crashCount = crashCount,
                maxCrashes = CrashGuard.MAX_CRASHES,
                blurCapable = blurCapable,
                hookStatuses = defaultHooks
            )
        }

        appendLog(
            level = "INFO",
            tag = "Init",
            message = "ROM=$romFlavor | Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT}) | LSPosed=$lsposedActive | LiveBlur=$blurCapable"
        )
    }

    fun reportHookStatus(target: String, stateRaw: String, detail: String, qsStack: String?) {
        val state = runCatching { HookState.valueOf(stateRaw.uppercase(Locale.US)) }
            .getOrDefault(HookState.STANDBY)
        val entry = HookTargetStatus(
            target = target.take(80),
            state = state,
            detail = detail.take(240)
        )
        _healthFlow.update { current ->
            val updated = current.hookStatuses
                .filterNot { it.target == entry.target } + entry
            current.copy(
                lsposedActive = true,
                qsStack = qsStack?.takeIf { it.isNotBlank() }?.take(100) ?: current.qsStack,
                hookStatuses = updated.sortedBy { it.target }
            )
        }
        appendLog("INFO", "Hook", "${entry.target} -> ${entry.state.label}: ${entry.detail}")
    }

    fun appendLog(level: String, tag: String, message: String) {
        val entry = DiagnosticLogEntry(
            timestamp = synchronized(timeFormat) { timeFormat.format(Date()) },
            level = level.take(10).uppercase(Locale.US),
            tag = tag.take(24),
            message = message.take(400)
        )
        _healthFlow.update { current ->
            val next = (current.logs + entry).takeLast(MAX_LOG_ENTRIES)
            current.copy(logs = next)
        }
    }

    fun clearLogs() {
        _healthFlow.update { it.copy(logs = emptyList()) }
        appendLog("INFO", "Log", "Diagnostic log buffer cleared")
    }

    fun formatLogsForExport(): String {
        val health = _healthFlow.value
        return buildString {
            appendLine("ColorCC Diagnostic Report")
            appendLine("ROM: ${health.romFlavor}")
            appendLine("Android: ${health.androidRelease} (SDK ${health.sdkInt})")
            appendLine("LSPosed Active: ${health.lsposedActive}")
            appendLine("QS Stack: ${health.qsStack}")
            appendLine("Crashes: ${health.crashCount}/${health.maxCrashes} (Auto-disabled=${health.autoDisabled})")
            appendLine("Live Blur Capable: ${health.blurCapable}")
            appendLine()
            appendLine("Hooks:")
            health.hookStatuses.forEach {
                appendLine("  - ${it.target} [${it.state.label}]: ${it.detail}")
            }
            appendLine()
            appendLine("Logs:")
            health.logs.forEach {
                appendLine("ColorCC: [${it.timestamp}] ${it.level}/${it.tag}: ${it.message}")
            }
        }
    }

    fun cacheLatestConfigJson(context: Context, json: String) {
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
                putString(KEY_LATEST_CONFIG, json)
            }
        }
    }

    fun readLatestConfigJson(context: Context): String? {
        return runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getString(KEY_LATEST_CONFIG, null)
        }.getOrNull()
    }

    fun readEffectiveCrashCount(context: Context): Int {
        val systemUiCount = CrashGuard.readCrashCount()
        val appCount = runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
                .getInt(KEY_APP_CRASH_COUNT, 0)
        }.getOrDefault(0)
        return maxOf(systemUiCount, appCount)
    }

    fun resetCrashCounter(context: Context): Boolean {
        val clearedDe = CrashGuard.reset()
        runCatching {
            context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE).edit {
                putInt(KEY_APP_CRASH_COUNT, 0)
            }
        }
        _healthFlow.update { it.copy(crashCount = 0) }
        appendLog(
            "INFO",
            "CrashGuard",
            if (clearedDe) "Crash counter reset (System UI + app)" else "App crash counter reset; restart System UI after root cleanup if needed"
        )
        return true
    }
}
