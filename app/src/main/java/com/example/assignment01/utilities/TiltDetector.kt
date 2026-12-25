package com.example.assignment01.utilities

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import com.example.assignment01.interfaces.Callback_Tilt
import com.example.assignment01.model.Speed

/**
 * Translates the accelerometer values to game actions:
 * tilt right / left -> move one lane, tilt back / forth -> change the speed.
 */
class TiltDetector(context: Context, private val callback: Callback_Tilt) : SensorEventListener {

    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
    private val accelerometer: Sensor? = sensorManager.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

    private var lastMoveTime: Long = 0L

    // how the player holds the phone when the game starts (see checkSpeed):
    private var startPosition: Float? = null
    private var speed: Speed = Speed.NORMAL

    val isAvailable: Boolean
        get() = accelerometer != null

    fun start() {
        startPosition = null // the player may hold the phone differently now
        sensorManager.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
    }

    fun stop() {
        sensorManager.unregisterListener(this)
    }

    override fun onSensorChanged(event: SensorEvent) {
        val x = event.values[0]
        val y = event.values[1]
        val z = event.values[2]
        checkMove(x)
        checkSpeed(y, z)
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {
        // not needed
    }

    // x is negative when the right side of the phone goes down.
    private fun checkMove(x: Float) {
        val tiltedRight = x < -Constants.Tilt.SIDE_THRESHOLD
        val tiltedLeft = x > Constants.Tilt.SIDE_THRESHOLD
        if (!tiltedRight && !tiltedLeft)
            return

        // the sensor sends dozens of values per second, but the car moves one lane at a time:
        val now = System.currentTimeMillis()
        if (now - lastMoveTime < Constants.Tilt.MOVE_INTERVAL)
            return
        lastMoveTime = now

        if (tiltedRight)
            callback.tiltRight()
        else
            callback.tiltLeft()
    }

    // The phone lies on a table: y = 0, z = 9.8. The phone stands up: y = 9.8, z = 0.
    // So y - z gets smaller when tilting forward and bigger when tilting back.
    private fun checkSpeed(y: Float, z: Float) {
        val position = y - z
        val start = startPosition ?: position
        startPosition = start

        val newSpeed = when {
            position < start - Constants.Tilt.SPEED_THRESHOLD -> Speed.FAST // tilted forward
            position > start + Constants.Tilt.SPEED_THRESHOLD -> Speed.SLOW // tilted back
            else -> Speed.NORMAL
        }
        if (newSpeed != speed) {
            speed = newSpeed
            callback.speedChanged(newSpeed)
        }
    }
}
