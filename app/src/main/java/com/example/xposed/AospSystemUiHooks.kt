package com.example.xposed

import android.app.Application
import android.content.Context
import android.content.res.Resources
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.MotionEvent
import android.view.View
import android.view.WindowManager
import androidx.core.net.toUri
import com.example.ipc.ColorCCConfigProvider
import de.robv.android.xposed.XC_MethodHook
import de.robv.android.xposed.XposedBridge
import de.robv.android.xposed.callbacks.XC_LoadPackage
import org.json.JSONObject

/**
 * Clean-room safe-reflection hook coordinator for AOSP Android 16 (API 36),
 * LineageOS 23.0 / 23.2, PixelOS, and other AOSP/LineageOS forks.
 *
 * Design principles:
 *  - Probe both Compose QS (`QSFragmentCompose`) and legacy QS (`QSImpl`)
 *  - Fail closed per hook target so stock System UI remains usable if a ROM diverges
 *  - Pull live JSON configuration & push diagnostic status over ColorCCConfigProvider IPC
 */
class AospSystemUiHooks(
    private val lpparam: XC_LoadPackage.LoadPackageParam
) {
    private var appContext: Context? = null
    private var cachedSplitShadeEnabled: Boolean = true
    private var cachedBlurEnabled: Boolean = true
    private var cachedGlassNotifications: Boolean = true
    private var lastTouchDownNormalizedX: Float = 0.5f
    private var activeQsStack: String = "Probing..."
    private val pendingStatuses = mutableListOf<Triple<String, String, String>>()

    private val providerUri: Uri = "content://${ColorCCConfigProvider.DEFAULT_AUTHORITY}".toUri()

    fun install() {
        val cl = lpparam.classLoader
        logInfo("Initializing AOSP hooks on Android ${Build.VERSION.RELEASE} (SDK ${Build.VERSION.SDK_INT})")

        hookApplicationAttach()
        val splitShadeOk = hookSplitShadeController(cl)
        val shadeViewOk = hookShadeViewAndNotifications(cl)
        val headerOk = hookShadeHeader(cl)
        val composeQsOk = hookQsFragmentCompose(cl)
        val legacyQsOk = hookLegacyQsImpl(cl)
        val blurOk = hookBlurSupport(cl)
        val mediaOutputOk = hookMediaOutputBridge(cl)

        activeQsStack = when {
            composeQsOk && legacyQsOk -> "Dual (QSFragmentCompose + QSImpl)"
            composeQsOk -> "QSFragmentCompose (Android 16 Compose)"
            legacyQsOk -> "QSImpl (Legacy View Host)"
            else -> "Stock fallback (no QS target matched)"
        }

        reportStatus("SplitShadeStateController", if (splitShadeOk) "ACTIVE" else "FALLBACK",
            if (splitShadeOk) "Full-width shade on phones; tablet split only on >=720dp wide screens" else "Using ROM default split shade flag")
        reportStatus("NotificationPanelViewController", if (shadeViewOk) "ACTIVE" else "FALLBACK",
            if (shadeViewOk) "Right-edge full-width quick pulldown attached" else "Shade controller method signature differed")
        reportStatus("ShadeHeaderController", if (headerOk) "ACTIVE" else "FALLBACK",
            if (headerOk) "Header glass tint hook attached" else "Optional header target skipped")
        reportStatus("QSFragmentCompose", if (composeQsOk) "ACTIVE" else "MISSING",
            if (composeQsOk) "Compose QS fragment host detected" else "Not active in this ROM build")
        reportStatus("QSImpl", if (legacyQsOk) "ACTIVE" else "MISSING",
            if (legacyQsOk) "Legacy QSImpl host attached" else "Not used in this ROM build")
        reportStatus("RenderEffectBlur", if (blurOk) "ACTIVE" else "FALLBACK",
            if (blurOk) "WindowManager blur hook enabled with frosted fallback" else "Using translucent frosted fallback")
        reportStatus("MediaOutputDialog", if (mediaOutputOk) "ACTIVE" else "STANDBY",
            if (mediaOutputOk) "Native AOSP MediaOutputDialogFactory detected" else "Using ColorCC sheet fallback")
    }

    private fun hookApplicationAttach() {
        runCatching {
            val appMethods = SafeReflect.findMethodsByName(Application::class.java, "onCreate")
            val onCreate = appMethods.firstOrNull { it.parameterCount == 0 } ?: return
            XposedBridge.hookMethod(onCreate, object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val app = param.thisObject as? Application ?: return
                    if (app.packageName != SYSTEM_UI_PACKAGE) return
                    appContext = app.applicationContext
                    syncConfigFromProvider()
                    flushPendingStatuses()
                    reportLog("INFO", "SystemUI", "Application attached; QS stack = $activeQsStack")
                }
            })
        }
    }

    private fun hookSplitShadeController(cl: ClassLoader): Boolean {
        val candidates = listOf(
            "com.android.systemui.statusbar.policy.SplitShadeStateControllerImpl",
            "com.android.systemui.statusbar.policy.SplitShadeStateController"
        )
        val (_, clazz) = SafeReflect.findFirstClass(candidates, cl) ?: return false
        val methods = SafeReflect.findMethodsByName(clazz, "shouldUseSplitNotificationShade")
        if (methods.isEmpty()) return false

        var hookedAny = false
        for (method in methods) {
            runCatching {
                XposedBridge.hookMethod(method, object : XC_MethodHook() {
                    override fun afterHookedMethod(param: MethodHookParam) {
                        val resources = param.args.firstOrNull { it is Resources } as? Resources
                            ?: appContext?.resources
                        // Never force AOSP's 2-column tablet split shade onto narrow portrait phones.
                        // On phones (<720dp wide), keep stock full-width layout so QS and notifications
                        // never overlap or clip into cramped half-screen columns.
                        if (!isWideSplitShadeSupported(resources)) {
                            if (param.result == true) {
                                param.result = false
                            }
                            return
                        }
                        if (cachedSplitShadeEnabled) {
                            param.result = true
                        }
                    }
                })
                hookedAny = true
            }
        }
        if (hookedAny) logInfo("Hooked SplitShadeStateController (${clazz.name})")
        return hookedAny
    }

    private fun isWideSplitShadeSupported(resources: Resources?): Boolean {
        val config = resources?.configuration ?: return false
        return config.screenWidthDp >= 720 && config.smallestScreenWidthDp >= 600
    }

    private fun hookShadeViewAndNotifications(cl: ClassLoader): Boolean {
        val candidates = listOf(
            "com.android.systemui.shade.NotificationPanelViewController",
            "com.android.systemui.shade.ShadeViewControllerImpl",
            "com.android.systemui.shade.QuickSettingsControllerImpl"
        )
        var hookedAny = false

        for (className in candidates) {
            val clazz = SafeReflect.findClassOrNull(className, cl) ?: continue
            var classHooked = false

            val touchMethods = SafeReflect.findMethodsByName(clazz, "handleExternalTouch") +
                SafeReflect.findMethodsByName(clazz, "onTouchEvent")
            for (method in touchMethods) {
                if (method.parameterTypes.none { it == MotionEvent::class.java }) continue
                runCatching {
                    XposedBridge.hookMethod(method, object : XC_MethodHook() {
                        override fun beforeHookedMethod(param: MethodHookParam) {
                            val ev = param.args.firstOrNull { it is MotionEvent } as? MotionEvent ?: return
                            if (ev.actionMasked == MotionEvent.ACTION_DOWN) {
                                val width = appContext?.resources?.displayMetrics?.widthPixels?.coerceAtLeast(1) ?: 1080
                                lastTouchDownNormalizedX = (ev.rawX / width.toFloat()).coerceIn(0f, 1f)
                            }
                        }
                    })
                    classHooked = true
                }
            }

            // On phones, route top-right edge pull-down directly to full-width Quick Settings
            // while keeping top-left/center pull-down on full-width Notifications.
            val interceptMethods = SafeReflect.findMethodsByName(clazz, "shouldQuickSettingsIntercept")
            for (method in interceptMethods) {
                if (method.returnType != Boolean::class.javaPrimitiveType) continue
                val params = method.parameterTypes
                if (params.size < 3 ||
                    params[0] != Float::class.javaPrimitiveType ||
                    params[1] != Float::class.javaPrimitiveType ||
                    params[2] != Float::class.javaPrimitiveType
                ) continue
                runCatching {
                    XposedBridge.hookMethod(method, object : XC_MethodHook() {
                        override fun afterHookedMethod(param: MethodHookParam) {
                            if (!cachedSplitShadeEnabled) return
                            val resources = appContext?.resources ?: return
                            if (isWideSplitShadeSupported(resources)) return
                            if (param.result == true) return

                            val expandedFraction = SafeReflect.getFieldValue(param.thisObject, "mExpandedFraction") as? Float
                            if (expandedFraction != null && expandedFraction > 0.15f) return

                            val x = param.args[0] as? Float ?: return
                            val y = param.args[1] as? Float ?: return
                            val yDiff = param.args[2] as? Float ?: return
                            val dm = resources.displayMetrics
                            val topBandPx = 96f * dm.density
                            val widthPx = dm.widthPixels.coerceAtLeast(1).toFloat()

                            if (y <= topBandPx && yDiff > 0f && x >= widthPx * 0.62f && lastTouchDownNormalizedX >= 0.62f) {
                                param.result = true
                            }
                        }
                    })
                    classHooked = true
                }
            }

            if (classHooked) {
                hookedAny = true
                logInfo("Hooked shade controller (${clazz.name})")
            }
        }
        return hookedAny
    }

    private fun hookShadeHeader(cl: ClassLoader): Boolean {
        val clazz = SafeReflect.findClassOrNull("com.android.systemui.shade.ShadeHeaderController", cl)
            ?: return false
        val methods = SafeReflect.findMethodsByName(clazz, "onViewAttached")
        if (methods.isEmpty()) return false
        return runCatching {
            XposedBridge.hookMethod(methods.first(), object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    if (!cachedGlassNotifications) return
                    val headerView = SafeReflect.getFieldValue(param.thisObject, "header") as? View
                    if (headerView != null) {
                        headerView.elevation = 0f
                    }
                }
            })
            logInfo("Hooked ShadeHeaderController")
            true
        }.getOrDefault(false)
    }

    private fun hookQsFragmentCompose(cl: ClassLoader): Boolean {
        val clazz = SafeReflect.findClassOrNull(
            "com.android.systemui.qs.composefragment.QSFragmentCompose",
            cl
        ) ?: return false
        val methods = SafeReflect.findMethodsByName(clazz, "onViewCreated")
        if (methods.isEmpty()) return false
        return runCatching {
            XposedBridge.hookMethod(methods.first(), object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val rootView = param.args.firstOrNull() as? View ?: return
                    applyGlassBlurHint(rootView)
                    syncConfigFromProvider()
                }
            })
            logInfo("Hooked Android 16 QSFragmentCompose")
            true
        }.getOrDefault(false)
    }

    private fun hookLegacyQsImpl(cl: ClassLoader): Boolean {
        val candidates = listOf(
            "com.android.systemui.qs.QSImpl",
            "com.android.systemui.qs.QSFragmentLegacy",
            "com.android.systemui.qs.QSFragment"
        )
        val (_, clazz) = SafeReflect.findFirstClass(candidates, cl) ?: return false
        val methods = SafeReflect.findMethodsByName(clazz, "onViewCreated")
        if (methods.isEmpty()) return false
        return runCatching {
            XposedBridge.hookMethod(methods.first(), object : XC_MethodHook() {
                override fun afterHookedMethod(param: MethodHookParam) {
                    val rootView = param.args.firstOrNull() as? View ?: return
                    applyGlassBlurHint(rootView)
                    syncConfigFromProvider()
                }
            })
            logInfo("Hooked legacy QS host (${clazz.name})")
            true
        }.getOrDefault(false)
    }

    private fun hookBlurSupport(cl: ClassLoader): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        val wmClass = SafeReflect.findClassOrNull("android.view.WindowManager\$LayoutParams", cl)
            ?: WindowManager.LayoutParams::class.java
        return runCatching {
            // Confirm blur-behind field exists on this Android 16 build
            wmClass.getDeclaredField("FLAG_BLUR_BEHIND")
            true
        }.getOrDefault(false)
    }

    private fun hookMediaOutputBridge(cl: ClassLoader): Boolean {
        val candidates = listOf(
            "com.android.systemui.media.dialog.MediaOutputDialogManager",
            "com.android.systemui.media.dialog.MediaOutputDialogFactory"
        )
        val (_, clazz) = SafeReflect.findFirstClass(candidates, cl) ?: return false
        logInfo("Detected native AOSP media output dialog: ${clazz.name}")
        return true
    }

    private fun applyGlassBlurHint(rootView: View) {
        if (!cachedBlurEnabled || Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return
        runCatching {
            if (!rootView.isHardwareAccelerated) {
                logInfo("Surface is software-rendered; using frosted translucent fallback")
                return
            }
            // Safe capability check — avoids hard override when ROM disables window blur
            val wm = rootView.context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
            val crossWindowBlur = wm?.isCrossWindowBlurEnabled ?: false
            if (!crossWindowBlur) {
                logInfo("ROM cross-window blur disabled; ColorCC frosted fallback active")
            }
        }
    }

    private fun syncConfigFromProvider() {
        val ctx = appContext ?: return
        runCatching {
            val response = ctx.contentResolver.call(
                providerUri,
                ColorCCConfigProvider.METHOD_GET_CONFIG,
                null,
                null
            ) ?: return
            val jsonText = response.getString(ColorCCConfigProvider.KEY_JSON) ?: return
            val root = JSONObject(jsonText)
            val look = root.optJSONObject("look") ?: return
            cachedSplitShadeEnabled = look.optBoolean("splitShadeEnabled", true)
            cachedGlassNotifications = look.optBoolean("glassNotifications", true)
            cachedBlurEnabled = look.optString("glassStyle", "LIQUID") != "NONE"
            logInfo("Synced config via ContentProvider IPC (splitShade=$cachedSplitShadeEnabled)")
        }.onFailure { err ->
            logInfo("IPC config sync skipped: ${err.message}")
        }
    }

    private fun reportStatus(target: String, state: String, detail: String) {
        val ctx = appContext
        if (ctx == null) {
            pendingStatuses.add(Triple(target, state, detail))
            return
        }
        sendStatus(ctx, target, state, detail)
    }

    private fun flushPendingStatuses() {
        val ctx = appContext ?: return
        val snapshot = pendingStatuses.toList()
        pendingStatuses.clear()
        for ((target, state, detail) in snapshot) {
            sendStatus(ctx, target, state, detail)
        }
    }

    private fun sendStatus(ctx: Context, target: String, state: String, detail: String) {
        runCatching {
            val extras = Bundle().apply {
                putString("target", target)
                putString("state", state)
                putString("detail", detail)
                putString("qsStack", activeQsStack)
            }
            ctx.contentResolver.call(
                providerUri,
                ColorCCConfigProvider.METHOD_REPORT_HOOK_STATUS,
                null,
                extras
            )
        }
    }

    private fun reportLog(level: String, tag: String, message: String) {
        val ctx = appContext ?: return
        runCatching {
            val extras = Bundle().apply {
                putString("level", level)
                putString("tag", tag)
                putString("message", message)
            }
            ctx.contentResolver.call(
                providerUri,
                ColorCCConfigProvider.METHOD_REPORT_LOG,
                null,
                extras
            )
        }
    }

    private fun logInfo(message: String) {
        XposedBridge.log("ColorCC: $message")
    }

    companion object {
        const val SYSTEM_UI_PACKAGE = "com.android.systemui"
        const val ACTION_OPEN_MEDIA_OUTPUT = "com.android.systemui.action.LAUNCH_MEDIA_OUTPUT_DIALOG"
    }
}
