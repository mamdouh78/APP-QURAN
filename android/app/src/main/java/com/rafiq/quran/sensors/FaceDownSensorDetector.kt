package com.rafiq.quran.sensors

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager

/**
 * يراقب مستشعر التسارع لإيقاف صوت الأذان تلقائياً عند قلب الهاتف (الشاشة لأسفل).
 */
class FaceDownSensorDetector(
    context: Context,
    private val onFaceDownConfirmed: () -> Unit
) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val accelerometer: Sensor? = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var faceDownStartMs: Long = 0L
    private var triggered = false

    fun start() {
        triggered = false
        faceDownStartMs = 0L
        accelerometer?.let { sensor ->
            runCatching {
                sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
            }
        }
    }

    fun stop() {
        runCatching {
            sensorManager?.unregisterListener(this)
        }
    }

    override fun onSensorChanged(event: SensorEvent) {
        if (triggered || event.sensor.type != Sensor.TYPE_ACCELEROMETER) return
        val z = event.values[2]
        // عندما تكون الشاشة موجهة للأسفل تكون قيمة المحور Z سالبة قريبة من -9.8 m/s²
        if (z < -8.0f) {
            val now = System.currentTimeMillis()
            if (faceDownStartMs == 0L) {
                faceDownStartMs = now
            } else if (now - faceDownStartMs >= 450L) {
                triggered = true
                onFaceDownConfirmed()
                stop()
            }
        } else {
            faceDownStartMs = 0L
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) = Unit
}
