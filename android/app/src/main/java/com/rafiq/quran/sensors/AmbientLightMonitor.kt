package com.rafiq.quran.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import javax.inject.Inject
import javax.inject.Singleton

data class AmbientLightReading(
    val lux: Float = 150f,
    val hasSensor: Boolean = true
)

@Singleton
class AmbientLightMonitor @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val sensorManager: SensorManager? =
        context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    fun hasLightSensor(): Boolean {
        return sensorManager?.getDefaultSensor(Sensor.TYPE_LIGHT) != null
    }

    fun observeAmbientLux(): Flow<AmbientLightReading> = callbackFlow {
        val manager = sensorManager
        val lightSensor = manager?.getDefaultSensor(Sensor.TYPE_LIGHT)
        if (manager == null || lightSensor == null) {
            trySend(AmbientLightReading(lux = 150f, hasSensor = false))
            close()
            return@callbackFlow
        }

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                if (event.sensor.type == Sensor.TYPE_LIGHT) {
                    trySend(AmbientLightReading(lux = event.values[0], hasSensor = true))
                }
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
        }

        runCatching {
            manager.registerListener(listener, lightSensor, SensorManager.SENSOR_DELAY_NORMAL)
        }.onFailure {
            trySend(AmbientLightReading(lux = 150f, hasSensor = false))
        }
        awaitClose {
            runCatching { manager.unregisterListener(listener) }
        }
    }
}
