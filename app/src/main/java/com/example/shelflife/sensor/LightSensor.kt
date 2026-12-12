package com.example.shelflife.sensor

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

// Reads the ambient light sensor and says whether the room is dark.
// Same lifecycle setup as ShakeDetector: only listens while the app is on screen.
class LightSensor(context: Context) : SensorEventListener, DefaultLifecycleObserver {

    private val sensorManager =
        context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val light: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_LIGHT)

    val isAvailable: Boolean
        get() = light != null

    private val _isDark = MutableStateFlow(false)
    val isDark: StateFlow<Boolean> = _isDark.asStateFlow()

    override fun onResume(owner: LifecycleOwner) {
        light ?: return
        sensorManager.registerListener(this, light, SensorManager.SENSOR_DELAY_NORMAL)
    }

    override fun onPause(owner: LifecycleOwner) = stop()

    fun stop() = sensorManager.unregisterListener(this)

    override fun onSensorChanged(event: SensorEvent) {
        val lux = event.values[0]
        // Two thresholds so the theme doesn't flicker when the light sits near one value
        if (lux < DARK_BELOW) _isDark.value = true
        else if (lux > LIGHT_ABOVE) _isDark.value = false
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // don't need this
    }

    companion object {
        // A dim room is roughly 10-50 lux, normal indoor light a few hundred
        private const val DARK_BELOW = 15f
        private const val LIGHT_ABOVE = 40f
    }
}
