package com.example.moo

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.MediaPlayer
import android.os.Bundle
import android.util.Log
import android.view.View
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class MainActivity : AppCompatActivity(), SensorEventListener {

    private lateinit var sensorManager: SensorManager
    private var accelerometer: Sensor? = null
    private var mediaPlayer: MediaPlayer? = null

    private var isFacingDown = false
    private var soundPlayedForCurrentFacingDown = false
    private val Z_AXIS_THRESHOLD = -9.0f

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main) // Make sure you have a layout file

        val delayedTextView: android . widget . TextView = findViewById(R.id.delayedTextView)

        lifecycleScope.launch {
            delay(3000) // 3000 milliseconds = 3 seconds
            delayedTextView.visibility = View.VISIBLE
        }

        sensorManager = getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        mediaPlayer = MediaPlayer.create(this, R.raw.moo)
    }

    override fun onResume() {
        super.onResume()
        accelerometer?.also { accel ->
            sensorManager.registerListener(this, accel, SensorManager.SENSOR_DELAY_NORMAL)
        }
    }

    override fun onPause() {
        super.onPause()
        sensorManager.unregisterListener(this)
    }

    override fun onDestroy() {
        super.onDestroy()
        mediaPlayer?.release()
        mediaPlayer = null
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val zValue = event.values[2]

            if (zValue < Z_AXIS_THRESHOLD) {
                if (!isFacingDown) {
                    isFacingDown = true
                    soundPlayedForCurrentFacingDown = false // Reset sound played flag
                    Log.d("Sensor", "Device is facing DOWN (Z-axis: $zValue)")
                }

                if (!soundPlayedForCurrentFacingDown && !(mediaPlayer?.isPlaying == true)) {
                    Log.d("Sensor", "Playing sound.")
                    mediaPlayer?.start()
                    soundPlayedForCurrentFacingDown = true
                }
            } else {
                if (isFacingDown) {
                    Log.d("Sensor", "Device is NO LONGER facing down (Z-axis: $zValue)")
                }
                isFacingDown = false
                soundPlayedForCurrentFacingDown = false
            }
        }
    }
}