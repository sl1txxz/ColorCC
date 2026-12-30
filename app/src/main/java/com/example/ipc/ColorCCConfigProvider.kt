package com.example.ipc

import android.content.ContentProvider
import android.content.ContentValues
import android.database.Cursor
import android.database.MatrixCursor
import android.net.Uri
import android.os.Bundle
import com.example.data.DiagnosticStore
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

/**
 * Lightweight ContentProvider IPC bridge allowing the LSPosed System UI process
 * to pull live ColorCC layout/look JSON and push bounded hook status + diagnostic logs.
 */
class ColorCCConfigProvider : ContentProvider() {

    private val json = Json {
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    override fun onCreate(): Boolean {
        context?.let { DiagnosticStore.initialize(it) }
        return true
    }

    override fun query(
        uri: Uri,
        projection: Array<out String>?,
        selection: String?,
        selectionArgs: Array<out String>?,
        sortOrder: String?
    ): Cursor? {
        val ctx = context ?: return null
        val payload = DiagnosticStore.readLatestConfigJson(ctx) ?: return null
        return MatrixCursor(arrayOf(KEY_JSON)).apply {
            addRow(arrayOf(payload))
        }
    }

    override fun call(method: String, arg: String?, extras: Bundle?): Bundle? {
        val ctx = context ?: return null
        return when (method) {
            METHOD_GET_CONFIG -> {
                Bundle().apply {
                    putString(KEY_JSON, DiagnosticStore.readLatestConfigJson(ctx))
                }
            }

            METHOD_REPORT_HOOK_STATUS -> {
                val target = extras?.getString("target")?.takeIf { it.isNotBlank() } ?: return null
                val state = extras.getString("state") ?: "STANDBY"
                val detail = extras.getString("detail") ?: ""
                val qsStack = extras.getString("qsStack")
                DiagnosticStore.reportHookStatus(target, state, detail, qsStack)
                Bundle().apply { putBoolean("ok", true) }
            }

            METHOD_REPORT_LOG -> {
                val level = extras?.getString("level") ?: "INFO"
                val tag = extras?.getString("tag") ?: "SystemUI"
                val message = extras?.getString("message") ?: return null
                DiagnosticStore.appendLog(level, tag, message)
                Bundle().apply { putBoolean("ok", true) }
            }

            METHOD_RESET_CRASHES -> {
                val ok = DiagnosticStore.resetCrashCounter(ctx)
                Bundle().apply { putBoolean("ok", ok) }
            }

            METHOD_GET_HEALTH -> {
                Bundle().apply {
                    putString(KEY_JSON, json.encodeToString(DiagnosticStore.healthFlow.value))
                }
            }

            else -> null
        }
    }

    override fun getType(uri: Uri): String = "application/json"

    override fun insert(uri: Uri, values: ContentValues?): Uri? = null

    override fun delete(uri: Uri, selection: String?, selectionArgs: Array<out String>?): Int = 0

    override fun update(
        uri: Uri,
        values: ContentValues?,
        selection: String?,
        selectionArgs: Array<out String>?
    ): Int = 0

    companion object {
        const val DEFAULT_AUTHORITY = "com.colorcc.app.provider"
        const val METHOD_GET_CONFIG = "get_config"
        const val METHOD_REPORT_HOOK_STATUS = "report_hook_status"
        const val METHOD_REPORT_LOG = "report_log"
        const val METHOD_RESET_CRASHES = "reset_crashes"
        const val METHOD_GET_HEALTH = "get_health"
        const val KEY_JSON = "json"
    }
}
