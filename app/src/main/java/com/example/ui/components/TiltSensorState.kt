package com.example.ui.components

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.hardware.display.DisplayManager
import android.view.Display
import android.view.Surface
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.State
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext

@Immutable
data class TiltState(
    val x: Float = -0.35f,
    val y: Float = -0.45f
)

@Composable
fun rememberTiltState(enabled: Boolean): State<TiltState> {
    val context = LocalContext.current
    val state = remember { mutableStateOf(TiltState()) }

    DisposableEffect(context, enabled) {
        if (!enabled) {
            state.value = TiltState(x = -0.35f, y = -0.45f)
            return@DisposableEffect onDispose { }
        }

        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val displayManager = context.getSystemService(DisplayManager::class.java)
        val sensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GRAVITY)
            ?: sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        if (sensorManager == null || sensor == null) {
            return@DisposableEffect onDispose { }
        }

        var smoothX = -0.35f
        var smoothY = -0.45f

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val rotation = displayManager?.getDisplay(Display.DEFAULT_DISPLAY)?.rotation
                    ?: Surface.ROTATION_0
                val rawX: Float
                val rawY: Float
                when (rotation) {
                    Surface.ROTATION_90 -> {
                        rawX = -event.values[1]
                        rawY = event.values[0]
                    }
                    Surface.ROTATION_180 -> {
                        rawX = -event.values[0]
                        rawY = -event.values[1]
                    }
                    Surface.ROTATION_270 -> {
                        rawX = event.values[1]
                        rawY = -event.values[0]
                    }
                    else -> {
                        rawX = event.values[0]
                        rawY = event.values[1]
                    }
                }
                val targetX = (rawX / 9.8f).coerceIn(-1f, 1f)
                val targetY = ((rawY - 4.5f) / 9.8f).coerceIn(-1f, 1f)
                smoothX += (targetX - smoothX) * 0.14f
                smoothY += (targetY - smoothY) * 0.14f
                state.value = TiltState(x = smoothX, y = smoothY)
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        sensorManager.registerListener(listener, sensor, SensorManager.SENSOR_DELAY_UI)
        onDispose {
            sensorManager.unregisterListener(listener)
        }
    }

    return state
}
