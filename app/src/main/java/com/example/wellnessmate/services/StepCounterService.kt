package com.example.wellnessmate.services

import android.app.Service
import android.content.Intent
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.IBinder
import android.os.Binder
import com.example.wellnessmate.data.PreferencesStore

/**
 * Step Counter Service
 * Uses accelerometer sensor to detect steps and count them
 * Implements SensorEventListener to monitor accelerometer data
 */
class StepCounterService : Service(), SensorEventListener {
    
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var preferencesStore: PreferencesStore? = null
    
    // Step detection variables
    private var lastAcceleration = 0f
    private var stepCount = 0
    private var lastStepTime = 0L
    private val stepThreshold = 1.2f // Minimum acceleration change to count as step
    private val minStepInterval = 300L // Minimum time between steps (ms)
    private var isStepDetected = false
    
    // Binder for activity communication
    private val binder = StepCounterBinder()
    
    inner class StepCounterBinder : Binder() {
        fun getService(): StepCounterService = this@StepCounterService
    }
    
    override fun onCreate() {
        super.onCreate()
        sensorManager = getSystemService(SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        preferencesStore = PreferencesStore(this)
        
        // Load saved step count for today
        stepCount = preferencesStore?.getTodayStepCount() ?: 0
    }
    
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        startStepCounting()
        return START_STICKY
    }
    
    override fun onBind(intent: Intent?): IBinder = binder
    
    /**
     * Starts monitoring accelerometer for step detection
     */
    private fun startStepCounting() {
        accelerometer?.let { sensor ->
            sensorManager?.registerListener(this, sensor, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }
    
    /**
     * Stops step counting and saves current count
     */
    fun stopStepCounting() {
        sensorManager?.unregisterListener(this)
        saveStepCount()
    }
    
    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            detectStep(event.values)
        }
    }
    
    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // Not used in this implementation
    }
    
    /**
     * Detects steps based on accelerometer data
     * Uses magnitude of acceleration vector to detect walking motion
     */
    private fun detectStep(values: FloatArray) {
        val x = values[0]
        val y = values[1]
        val z = values[2]
        
        // Calculate magnitude of acceleration vector (remove gravity)
        val acceleration = kotlin.math.sqrt(x * x + y * y + z * z) - 9.8f
        
        // Detect step based on acceleration change and timing
        val currentTime = System.currentTimeMillis()
        val accelerationChange = kotlin.math.abs(acceleration - lastAcceleration)
        
        // More sophisticated step detection
        if (!isStepDetected && accelerationChange > stepThreshold && 
            currentTime - lastStepTime > minStepInterval) {
            
            stepCount++
            lastStepTime = currentTime
            isStepDetected = true
            
            // Save step count periodically
            if (stepCount % 5 == 0) {
                saveStepCount()
            }
        } else if (accelerationChange < stepThreshold * 0.5f) {
            // Reset step detection when acceleration drops
            isStepDetected = false
        }
        
        lastAcceleration = acceleration
    }
    
    /**
     * Gets current step count for today
     */
    fun getTodayStepCount(): Int = stepCount
    
    /**
     * Resets step count for today
     */
    fun resetTodayStepCount() {
        stepCount = 0
        saveStepCount()
    }
    
    /**
     * Manually add steps for testing purposes
     */
    fun addSteps(steps: Int) {
        stepCount += steps
        saveStepCount()
    }
    
    /**
     * Saves current step count to SharedPreferences
     */
    private fun saveStepCount() {
        preferencesStore?.setTodayStepCount(stepCount)
    }
    
    override fun onDestroy() {
        super.onDestroy()
        stopStepCounting()
    }
}
