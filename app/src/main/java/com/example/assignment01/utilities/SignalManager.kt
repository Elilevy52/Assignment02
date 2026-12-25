package com.example.assignment01.utilities

import android.content.Context
import android.media.MediaPlayer
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import android.os.VibratorManager
import android.widget.Toast

// Everything that signals the player: toast, vibration and sound.
class SignalManager private constructor(context: Context) {
    private val context: Context = context.applicationContext

    // a field and not a local variable, so the sound isn't cut in the middle by the garbage collector:
    private var mediaPlayer: MediaPlayer? = null

    enum class ToastLength(val length: Int) {
        SHORT(Toast.LENGTH_SHORT),
        LONG(Toast.LENGTH_LONG)
    }

    companion object {
        @Volatile
        private var instance: SignalManager? = null

        fun init(context: Context): SignalManager {
            return instance ?: synchronized(this) {
                instance ?: SignalManager(context).also { instance = it }
            }
        }

        fun getInstance(): SignalManager {
            return instance ?: throw IllegalStateException(
                "SignalManager must be initialized by calling init(context) before use."
            )
        }
    }

    fun toast(text: String, duration: ToastLength = ToastLength.SHORT) {
        Toast.makeText(context, text, duration.length).show()
    }

    fun vibrate() {
        val vibrator: Vibrator =
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val vibratorManager = context.getSystemService(
                    Context.VIBRATOR_MANAGER_SERVICE
                ) as VibratorManager
                vibratorManager.defaultVibrator
            } else {
                @Suppress("DEPRECATION")
                context.getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
            }

        vibrator.vibrate(
            VibrationEffect.createOneShot(
                Constants.Timer.VIBRATION_DURATION,
                VibrationEffect.DEFAULT_AMPLITUDE
            )
        )
    }

    fun playSound(sound: Int) {
        mediaPlayer?.release() // stop the previous sound, if it is still playing
        // create() returns null if the sound can't be played - the game goes on without it:
        mediaPlayer = MediaPlayer.create(context, sound)
        mediaPlayer?.start()
    }
}
