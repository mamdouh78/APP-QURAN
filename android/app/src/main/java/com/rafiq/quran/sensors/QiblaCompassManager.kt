package com.rafiq.quran.sensors

import android.content.Context
import android.hardware.GeomagneticField
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Build
import android.view.Surface
import android.view.WindowManager
import com.rafiq.quran.data.model.QiblaCalibrationAlgorithm
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.sqrt

data class CompassReading(
    val azimuthDegrees: Float = 0f,
    val declinationDegrees: Float = 0f,
    val pitchDegrees: Float = 0f,
    val rollDegrees: Float = 0f,
    val hasSensor: Boolean = true,
    val isSimulated: Boolean = false,
    val accuracyLevel: Int = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM,
    val accuracyLabelAr: String = "دقة متوسطة",
    val magneticFieldMicroTesla: Float = 45.0f,
    val hasMagneticInterference: Boolean = false,
    val sensorSourceLabelAr: String = "مستشعر الدوران (SensorManager)"
)

private data class OrientationAngles(
    val azimuthDeg: Float,
    val pitchDeg: Float,
    val rollDeg: Float
)

/**
 * خدمة SensorManager للبوصلة وتحديد اتجاه القبلة:
 * - تدمج مستشعرات TYPE_ROTATION_VECTOR و TYPE_GAME_ROTATION_VECTOR و Accelerometer + Magnetometer.
 * - تصحّح ميلان الشاشة عبر SensorManager.remapCoordinateSystem والانحراف المغناطيسي GeomagneticField.
 * - ترصد شدة المجال المغناطيسي (µT) لتنبيه المستخدم عند وجود تشويش معدني.
 * - توفر وضع محاكاة البوصلة (Compass Simulation) للأجهزة/المحاكيات التي تفتقر لمستشعر مغناطيسي أو لاختبار الدقة.
 */
@Singleton
class QiblaCompassManager @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val simulationEnabledFlow = MutableStateFlow(false)
    private val simulatedTargetAzimuthFlow = MutableStateFlow(136f)
    private val autoSweepEnabledFlow = MutableStateFlow(false)

    fun setSimulationEnabled(enabled: Boolean) {
        simulationEnabledFlow.value = enabled
        if (!enabled) {
            autoSweepEnabledFlow.value = false
        }
    }

    fun setSimulatedAzimuth(degrees: Float) {
        simulatedTargetAzimuthFlow.value = ((degrees % 360f) + 360f) % 360f
    }

    fun setAutoSweepSimulation(enabled: Boolean) {
        if (enabled) {
            simulationEnabledFlow.value = true
        }
        autoSweepEnabledFlow.value = enabled
    }

    fun observeAzimuth(
        algorithm: QiblaCalibrationAlgorithm = QiblaCalibrationAlgorithm.STANDARD,
        latitude: Double = 21.4225,
        longitude: Double = 39.8262
    ): Flow<CompassReading> = callbackFlow {
        val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
        val rotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ROTATION_VECTOR)
        val gameRotationSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_GAME_ROTATION_VECTOR)
        val accelSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        val magnetSensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

        val hardwareAvailable = sensorManager != null && (
            rotationSensor != null ||
                gameRotationSensor != null ||
                (accelSensor != null && magnetSensor != null)
            )

        val declination = runCatching {
            GeomagneticField(
                latitude.toFloat(),
                longitude.toFloat(),
                0f,
                System.currentTimeMillis()
            ).declination
        }.getOrDefault(0f)

        var smoothedHardwareAzimuth = 0f
        var hardwareInitialized = false
        var currentAccuracy = SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM
        var currentFieldMicroTesla = 45.0f
        val gravity = FloatArray(3)
        val geomagnetic = FloatArray(3)
        var hasGravity = false
        var hasGeomagnetic = false

        val sourceLabel = when (algorithm) {
            QiblaCalibrationAlgorithm.STANDARD ->
                if (rotationSensor != null) "SensorManager · RotationVector" else "SensorManager · Accelerometer + Magnet"
            QiblaCalibrationAlgorithm.GYROSCOPE ->
                if (gameRotationSensor != null) "SensorManager · Gyroscope (GameRotation)" else "SensorManager · Gyro Fallback"
            QiblaCalibrationAlgorithm.MAGNETIC ->
                "SensorManager · Magnetometer + Declination"
        }

        val hardwareAzimuthFlow = MutableStateFlow<CompassReading?>(null)

        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                val angles: OrientationAngles = when (event.sensor.type) {
                    Sensor.TYPE_ROTATION_VECTOR,
                    Sensor.TYPE_GAME_ROTATION_VECTOR -> {
                        val rotationMatrix = FloatArray(9)
                        SensorManager.getRotationMatrixFromVector(rotationMatrix, event.values)
                        computeDisplayRemappedAngles(rotationMatrix)
                    }
                    Sensor.TYPE_ACCELEROMETER -> {
                        for (k in 0..2) {
                            gravity[k] = if (hasGravity) gravity[k] * 0.8f + event.values[k] * 0.2f else event.values[k]
                        }
                        hasGravity = true
                        if (!hasGeomagnetic) return
                        computeFallbackAngles(gravity, geomagnetic) ?: return
                    }
                    Sensor.TYPE_MAGNETIC_FIELD -> {
                        for (k in 0..2) {
                            geomagnetic[k] = if (hasGeomagnetic) geomagnetic[k] * 0.8f + event.values[k] * 0.2f else event.values[k]
                        }
                        currentFieldMicroTesla = sqrt(
                            geomagnetic[0] * geomagnetic[0] +
                                geomagnetic[1] * geomagnetic[1] +
                                geomagnetic[2] * geomagnetic[2]
                        )
                        hasGeomagnetic = true
                        if (!hasGravity) return
                        computeFallbackAngles(gravity, geomagnetic) ?: return
                    }
                    else -> return
                }

                val trueAzimuth = ((angles.azimuthDeg + declination) + 360f) % 360f
                val alpha = if (algorithm == QiblaCalibrationAlgorithm.GYROSCOPE) 0.24f else 0.16f
                smoothedHardwareAzimuth = if (!hardwareInitialized) {
                    hardwareInitialized = true
                    trueAzimuth
                } else {
                    lowPassAngle(smoothedHardwareAzimuth, trueAzimuth, alpha = alpha)
                }

                val interference = hasGeomagnetic &&
                    (currentFieldMicroTesla < 22f || currentFieldMicroTesla > 68f)

                hardwareAzimuthFlow.value = CompassReading(
                    azimuthDegrees = smoothedHardwareAzimuth,
                    declinationDegrees = declination,
                    pitchDegrees = angles.pitchDeg,
                    rollDegrees = angles.rollDeg,
                    hasSensor = true,
                    isSimulated = false,
                    accuracyLevel = currentAccuracy,
                    accuracyLabelAr = if (interference) {
                        "تشويش مغناطيسي محيط (${currentFieldMicroTesla.toInt()} µT)"
                    } else {
                        accuracyToArabic(currentAccuracy)
                    },
                    magneticFieldMicroTesla = currentFieldMicroTesla,
                    hasMagneticInterference = interference,
                    sensorSourceLabelAr = sourceLabel
                )
            }

            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
                currentAccuracy = accuracy
            }
        }

        if (hardwareAvailable && sensorManager != null) {
            runCatching {
                when (algorithm) {
                    QiblaCalibrationAlgorithm.STANDARD -> {
                        if (rotationSensor != null) {
                            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
                            magnetSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                        } else {
                            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                            magnetSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                        }
                    }
                    QiblaCalibrationAlgorithm.GYROSCOPE -> {
                        val chosen = gameRotationSensor ?: rotationSensor
                        if (chosen != null) {
                            sensorManager.registerListener(listener, chosen, SensorManager.SENSOR_DELAY_GAME)
                        } else {
                            accelSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                            magnetSensor?.let { sensorManager.registerListener(listener, it, SensorManager.SENSOR_DELAY_UI) }
                        }
                    }
                    QiblaCalibrationAlgorithm.MAGNETIC -> {
                        if (accelSensor != null && magnetSensor != null) {
                            sensorManager.registerListener(listener, accelSensor, SensorManager.SENSOR_DELAY_UI)
                            sensorManager.registerListener(listener, magnetSensor, SensorManager.SENSOR_DELAY_UI)
                        } else if (rotationSensor != null) {
                            sensorManager.registerListener(listener, rotationSensor, SensorManager.SENSOR_DELAY_UI)
                        }
                    }
                }
            }
        }

        // حلقة المحاكاة الآلية عند تفعيل الدوران التلقائي أو غياب مستشعر الجهاز
        val sweepJob = launch {
            while (true) {
                if (autoSweepEnabledFlow.value) {
                    simulatedTargetAzimuthFlow.value =
                        (simulatedTargetAzimuthFlow.value + 3f) % 360f
                }
                delay(45L)
            }
        }

        val emitterJob = launch {
            var smoothedSimAzimuth = simulatedTargetAzimuthFlow.value
            combine(
                hardwareAzimuthFlow,
                simulationEnabledFlow,
                simulatedTargetAzimuthFlow
            ) { hardware, simEnabled, simTarget ->
                val useSimulation = simEnabled || !hardwareAvailable || hardware == null
                if (useSimulation) {
                    smoothedSimAzimuth = lowPassAngle(smoothedSimAzimuth, simTarget, alpha = 0.28f)
                    CompassReading(
                        azimuthDegrees = smoothedSimAzimuth,
                        declinationDegrees = declination,
                        pitchDegrees = 0f,
                        rollDegrees = 0f,
                        hasSensor = hardwareAvailable,
                        isSimulated = true,
                        accuracyLevel = SensorManager.SENSOR_STATUS_ACCURACY_HIGH,
                        accuracyLabelAr = if (!hardwareAvailable) {
                            "محاكاة SensorManager (لا يوجد مستشعر عتادي)"
                        } else {
                            "محاكاة SensorManager نشطة"
                        },
                        magneticFieldMicroTesla = 46.2f,
                        hasMagneticInterference = false,
                        sensorSourceLabelAr = "محاكاة البوصلة · SensorManager"
                    )
                } else {
                    hardware
                }
            }.collect { reading ->
                trySend(reading)
            }
        }

        awaitClose {
            sweepJob.cancel()
            emitterJob.cancel()
            runCatching { sensorManager?.unregisterListener(listener) }
        }
    }

    @Suppress("DEPRECATION")
    private fun getDisplayRotation(): Int {
        val windowManager = context.getSystemService(Context.WINDOW_SERVICE) as? WindowManager
        return runCatching {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                context.display?.rotation ?: windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
            } else {
                windowManager?.defaultDisplay?.rotation ?: Surface.ROTATION_0
            }
        }.getOrDefault(Surface.ROTATION_0)
    }

    private fun computeDisplayRemappedAngles(rotationMatrix: FloatArray): OrientationAngles {
        val remappedMatrix = FloatArray(9)
        val (axisX, axisY) = when (getDisplayRotation()) {
            Surface.ROTATION_90 -> SensorManager.AXIS_Y to SensorManager.AXIS_MINUS_X
            Surface.ROTATION_180 -> SensorManager.AXIS_MINUS_X to SensorManager.AXIS_MINUS_Y
            Surface.ROTATION_270 -> SensorManager.AXIS_MINUS_Y to SensorManager.AXIS_X
            else -> SensorManager.AXIS_X to SensorManager.AXIS_Y
        }
        SensorManager.remapCoordinateSystem(rotationMatrix, axisX, axisY, remappedMatrix)
        val orientation = FloatArray(3)
        SensorManager.getOrientation(remappedMatrix, orientation)
        val azimuthDeg = ((Math.toDegrees(orientation[0].toDouble()) + 360.0) % 360.0).toFloat()
        val pitchDeg = Math.toDegrees(orientation[1].toDouble()).toFloat().coerceIn(-90f, 90f)
        val rollDeg = Math.toDegrees(orientation[2].toDouble()).toFloat().coerceIn(-90f, 90f)
        return OrientationAngles(azimuthDeg = azimuthDeg, pitchDeg = pitchDeg, rollDeg = rollDeg)
    }

    private fun computeFallbackAngles(gravity: FloatArray, geomagnetic: FloatArray): OrientationAngles? {
        val r = FloatArray(9)
        val i = FloatArray(9)
        if (!SensorManager.getRotationMatrix(r, i, gravity, geomagnetic)) return null
        return computeDisplayRemappedAngles(r)
    }

    private fun lowPassAngle(prev: Float, next: Float, alpha: Float): Float {
        var delta = next - prev
        if (delta > 180f) delta -= 360f
        if (delta < -180f) delta += 360f
        return ((prev + alpha * delta + 360f) % 360f)
    }

    private fun accuracyToArabic(accuracy: Int): String = when (accuracy) {
        SensorManager.SENSOR_STATUS_ACCURACY_HIGH -> "دقة عالية"
        SensorManager.SENSOR_STATUS_ACCURACY_MEDIUM -> "دقة متوسطة"
        SensorManager.SENSOR_STATUS_ACCURACY_LOW -> "تحتاج معايرة"
        else -> "تحتاج معايرة (حرّك الهاتف بشكل ∞)"
    }
}
