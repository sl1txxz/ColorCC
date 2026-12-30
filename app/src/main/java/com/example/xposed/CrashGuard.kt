package com.example.xposed

import java.io.File

/**
 * 3-crash kill-switch watchdog for System UI.
 * Stores crash count in device-protected System UI storage so ColorCC automatically
 * disables hook injection after 3 crashes to prevent System UI bootloops.
 */
object CrashGuard {
    const val MAX_CRASHES = 3
    private const val CRASH_FILE_PATH = "/data/user_de/0/com.android.systemui/files/colorcc_crashes"
    const val RESET_SHELL_COMMAND = "su -c rm $CRASH_FILE_PATH"

    private fun resolveCrashFile(overrideDir: File? = null): File {
        return if (overrideDir != null) {
            File(overrideDir, "colorcc_crashes")
        } else {
            File(CRASH_FILE_PATH)
        }
    }

    fun readCrashCount(overrideDir: File? = null): Int {
        return runCatching {
            val file = resolveCrashFile(overrideDir)
            if (!file.exists()) return 0
            file.readText().trim().lines().firstOrNull()?.toIntOrNull()?.coerceAtLeast(0) ?: 0
        }.getOrDefault(0)
    }

    fun isDisabled(overrideDir: File? = null): Boolean {
        return readCrashCount(overrideDir) >= MAX_CRASHES
    }

    fun recordCrash(reason: String, overrideDir: File? = null): Int {
        return runCatching {
            val file = resolveCrashFile(overrideDir)
            file.parentFile?.mkdirs()
            val nextCount = readCrashCount(overrideDir) + 1
            file.writeText("$nextCount\n${reason.take(280)}")
            nextCount
        }.getOrDefault(1)
    }

    fun reset(overrideDir: File? = null): Boolean {
        return runCatching {
            val file = resolveCrashFile(overrideDir)
            if (!file.exists()) true else file.delete()
        }.getOrDefault(false)
    }
}
