package com.example.device

import android.app.Activity
import android.app.NotificationManager
import android.content.Context
import android.content.Intent
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiManager
import android.os.Build
import android.provider.Settings
import android.view.HapticFeedbackConstants
import android.view.View
import com.example.data.SoundMode

class DeviceControlBridge(private val context: Context) {

    private val audioManager: AudioManager? =
        context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager

    private val cameraManager: CameraManager? =
        context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager

    private val notificationManager: NotificationManager? =
        context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager

    private val wifiManager: WifiManager? =
        context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager

    private val connectivityManager: ConnectivityManager? =
        context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager

    private val torchCameraId: String? by lazy {
        runCatching {
            cameraManager?.cameraIdList?.firstOrNull { id ->
                val chars = cameraManager.getCameraCharacteristics(id)
                chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
            }
        }.getOrNull()
    }

    val hasTorchHardware: Boolean
        get() = torchCameraId != null

    val hasNotificationPolicyAccess: Boolean
        get() = notificationManager?.isNotificationPolicyAccessGranted ?: false

    fun getNormalizedVolume(streamType: Int = AudioManager.STREAM_MUSIC): Float {
        val am = audioManager ?: return 0.5f
        val max = am.getStreamMaxVolume(streamType).coerceAtLeast(1)
        return (am.getStreamVolume(streamType).toFloat() / max.toFloat()).coerceIn(0f, 1f)
    }

    fun setNormalizedVolume(value: Float, streamType: Int = AudioManager.STREAM_MUSIC) {
        val am = audioManager ?: return
        val clamped = value.coerceIn(0f, 1f)
        val max = am.getStreamMaxVolume(streamType).coerceAtLeast(1)
        val target = (clamped * max).toInt().coerceIn(0, max)
        runCatching {
            am.setStreamVolume(streamType, target, 0)
        }
    }

    fun getRingerMode(): SoundMode {
        return when (audioManager?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> SoundMode.SILENT
            AudioManager.RINGER_MODE_VIBRATE -> SoundMode.VIBRATE
            else -> SoundMode.RING
        }
    }

    fun setRingerMode(mode: SoundMode): Boolean {
        val am = audioManager ?: return false
        return runCatching {
            val target = when (mode) {
                SoundMode.RING -> AudioManager.RINGER_MODE_NORMAL
                SoundMode.VIBRATE -> AudioManager.RINGER_MODE_VIBRATE
                SoundMode.SILENT -> AudioManager.RINGER_MODE_SILENT
            }
            if (target == AudioManager.RINGER_MODE_SILENT && !hasNotificationPolicyAccess) {
                return@runCatching false
            }
            am.ringerMode = target
            true
        }.getOrDefault(false)
    }

    fun isWifiEnabled(): Boolean {
        return runCatching { wifiManager?.isWifiEnabled ?: true }.getOrDefault(true)
    }

    fun isVpnActive(): Boolean {
        val cm = connectivityManager ?: return false
        return runCatching {
            val network = cm.activeNetwork ?: return false
            val caps = cm.getNetworkCapabilities(network) ?: return false
            caps.hasTransport(NetworkCapabilities.TRANSPORT_VPN)
        }.getOrDefault(false)
    }

    fun setTorchEnabled(enabled: Boolean, strengthFraction: Float = 1f): Boolean {
        val id = torchCameraId ?: return false
        val cm = cameraManager ?: return false
        return runCatching {
            if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val chars = cm.getCameraCharacteristics(id)
                val maxLevel = chars.get(CameraCharacteristics.FLASH_INFO_STRENGTH_MAXIMUM_LEVEL) ?: 1
                if (maxLevel > 1) {
                    val level = (strengthFraction.coerceIn(0.1f, 1f) * maxLevel).toInt().coerceIn(1, maxLevel)
                    cm.turnOnTorchWithStrengthLevel(id, level)
                } else {
                    cm.setTorchMode(id, true)
                }
            } else {
                cm.setTorchMode(id, enabled)
            }
            true
        }.getOrDefault(false)
    }

    fun applyWindowBrightness(activity: Activity?, brightness: Float) {
        val window = activity?.window ?: return
        val params = window.attributes
        params.screenBrightness = brightness.coerceIn(0.05f, 1f)
        window.attributes = params
    }

    fun openSystemSettings(action: String) {
        if (action.isBlank()) return
        runCatching {
            val intent = Intent(action).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            context.startActivity(intent)
        }.onFailure {
            runCatching {
                context.startActivity(
                    Intent(Settings.ACTION_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                )
            }
        }
    }

    fun supportsLiveRenderEffectBlur(): Boolean {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.S) return false
        return runCatching {
            val wm = context.getSystemService(Context.WINDOW_SERVICE) as? android.view.WindowManager
            wm?.isCrossWindowBlurEnabled ?: true
        }.getOrDefault(true)
    }

    /**
     * Attempts to launch AOSP System UI's native Media Output Dialog.
     * Returns false on devices/previews where the broadcast action isn't handled,
     * so callers can seamlessly fall back to ColorCC's in-app glass output sheet.
     */
    fun openAospMediaOutputDialog(): Boolean {
        return runCatching {
            val intent = Intent("com.android.systemui.action.LAUNCH_MEDIA_OUTPUT_DIALOG").apply {
                setPackage("com.android.systemui")
                putExtra("package_name", context.packageName)
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            val resolveInfo = context.packageManager.queryIntentActivities(intent, 0)
            if (resolveInfo.isNotEmpty()) {
                context.startActivity(intent)
                true
            } else {
                context.sendBroadcast(intent)
                false
            }
        }.getOrDefault(false)
    }

    fun performClickHaptic(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.CLOCK_TICK)
    }

    fun performToggleHaptic(view: View) {
        view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
    }
}
