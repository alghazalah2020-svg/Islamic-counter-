package com.example.util

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class CompassSensorManager(context: Context) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager
    private val gsensor = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
    private val msensor = sensorManager?.getDefaultSensor(Sensor.TYPE_MAGNETIC_FIELD)

    private val mGravity = FloatArray(3)
    private val mGeomagnetic = FloatArray(3)
    private var azimuth = 0f

    private val _azimuthFlow = MutableStateFlow(0f)
    val azimuthFlow: StateFlow<Float> = _azimuthFlow
    
    private val _accuracyFlow = MutableStateFlow(SensorManager.SENSOR_STATUS_ACCURACY_HIGH)
    val accuracyFlow: StateFlow<Int> = _accuracyFlow

    private val _isSensorAvailable = MutableStateFlow(false)
    val isSensorAvailable: StateFlow<Boolean> = _isSensorAvailable

    private var isSimulatingAccuracy = false

    init {
        _isSensorAvailable.value = gsensor != null && msensor != null
    }

    fun start() {
        if (sensorManager == null) return
        gsensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
        msensor?.let { sensorManager.registerListener(this, it, SensorManager.SENSOR_DELAY_UI) }
    }

    fun stop() {
        sensorManager?.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event == null) return

        if (event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            System.arraycopy(event.values, 0, mGravity, 0, event.values.size)
        }
        if (event.sensor.type == Sensor.TYPE_MAGNETIC_FIELD) {
            System.arraycopy(event.values, 0, mGeomagnetic, 0, event.values.size)
        }

        val r = FloatArray(9)
        val i = FloatArray(9)
        if (SensorManager.getRotationMatrix(r, i, mGravity, mGeomagnetic)) {
            val orientation = FloatArray(3)
            SensorManager.getOrientation(r, orientation)
            azimuth = Math.toDegrees(orientation[0].toDouble()).toFloat()
            azimuth = (azimuth + 360) % 360
            _azimuthFlow.value = azimuth
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        if (sensor?.type == Sensor.TYPE_MAGNETIC_FIELD && !isSimulatingAccuracy) {
            _accuracyFlow.value = accuracy
        }
    }

    // Interactive slider rotate simulation helper
    fun simulateHeading(heading: Float) {
        _azimuthFlow.value = (heading + 360) % 360
    }

    // Connect custom interactive accuracy setter for simulator testing panels
    fun simulateAccuracy(accuracy: Int) {
        isSimulatingAccuracy = true
        _accuracyFlow.value = accuracy
    }

    fun resetAccuracySimulation() {
        isSimulatingAccuracy = false
        _accuracyFlow.value = SensorManager.SENSOR_STATUS_ACCURACY_HIGH
    }
}
