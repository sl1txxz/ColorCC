package com.example.xposed

import android.os.Build
import com.example.BuildConfig
import de.robv.android.xposed.IXposedHookLoadPackage
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage

/**
 * Primary LSPosed entry point referenced by `assets/xposed_init`.
 * Handles:
 *  1) Self-hook inside the ColorCC companion app so Diagnostics reflects real LSPosed activation.
 *  2) Guarded hook initialization inside `com.android.systemui` on AOSP Android 16 / LineageOS 23.x.
 */
class ColorCCXposedEntry : IXposedHookLoadPackage {

    override fun handleLoadPackage(lpparam: XC_LoadPackage.LoadPackageParam) {
        when (lpparam.packageName) {
            BuildConfig.APPLICATION_ID, "com.example" -> hookSelfActivation(lpparam)
            AospSystemUiHooks.SYSTEM_UI_PACKAGE -> hookSystemUi(lpparam)
        }
    }

    private fun hookSelfActivation(lpparam: XC_LoadPackage.LoadPackageParam) {
        runCatching {
            val clazz = SafeReflect.findClassOrNull("com.example.data.DiagnosticStore", lpparam.classLoader)
                ?: return
            val method = SafeReflect.findMethodOrNull(clazz, "isModuleActiveByXposed") ?: return
            XposedBridge.hookMethod(method, object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    param.result = true
                }
            })
            XposedBridge.log("ColorCC: Self-hook active inside companion app")
        }
    }

    private fun hookSystemUi(lpparam: XC_LoadPackage.LoadPackageParam) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU) {
            XposedBridge.log("ColorCC: Unsupported Android API ${Build.VERSION.SDK_INT}; leaving stock System UI untouched")
            return
        }

        if (CrashGuard.isDisabled()) {
            val count = CrashGuard.readCrashCount()
            XposedBridge.log("ColorCC: Auto-disabled after $count crashes. Run '${CrashGuard.RESET_SHELL_COMMAND}' or reset in ColorCC Diagnostics.")
            return
        }

        runCatching {
            val romName = SafeReflect.getSystemProperty("ro.lineage.version")
                .ifBlank { SafeReflect.getSystemProperty("ro.build.display.id", Build.DISPLAY) }
            XposedBridge.log("ColorCC: Attaching to System UI on ROM=$romName (SDK ${Build.VERSION.SDK_INT})")
            AospSystemUiHooks(lpparam).install()
        }.onFailure { err ->
            val crashes = CrashGuard.recordCrash(err.message ?: err.javaClass.simpleName)
            XposedBridge.log("ColorCC: Hook failure ($crashes/${CrashGuard.MAX_CRASHES}): ${err.message}")
            XposedBridge.log(err)
        }
    }
}
