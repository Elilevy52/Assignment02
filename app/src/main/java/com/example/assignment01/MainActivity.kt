package com.example.assignment01

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.util.Log
import android.view.View
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.widget.AppCompatImageView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.assignment01.interfaces.Callback_Tilt
import com.example.assignment01.logic.GameManager
import com.example.assignment01.model.Cell
import com.example.assignment01.model.GameMode
import com.example.assignment01.model.Score
import com.example.assignment01.model.Speed
import com.example.assignment01.utilities.Constants
import com.example.assignment01.utilities.LocationProvider
import com.example.assignment01.utilities.ScoreRepository
import com.example.assignment01.utilities.SignalManager
import com.example.assignment01.utilities.TiltDetector
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.android.material.textview.MaterialTextView

class MainActivity : AppCompatActivity() {

    private lateinit var gameManager: GameManager

    private lateinit var tiltDetector: TiltDetector

    private lateinit var gameMode: GameMode

    private lateinit var speed: Speed

    private lateinit var playerName: String

    private lateinit var main_IMG_hearts: Array<AppCompatImageView>

    // main_IMG_cells[row][lane]
    private lateinit var main_IMG_cells: Array<Array<AppCompatImageView>>

    private lateinit var main_IMG_cars: Array<AppCompatImageView>

    private lateinit var main_LBL_distance: MaterialTextView

    private lateinit var main_LBL_coins: MaterialTextView

    private lateinit var main_LBL_speed: MaterialTextView

    private lateinit var main_LBL_saving: MaterialTextView

    private lateinit var main_LAY_controls: View

    private lateinit var main_FAB_left: FloatingActionButton

    private lateinit var main_FAB_right: FloatingActionButton

    private val handler: Handler = Handler(Looper.getMainLooper())

    private val runnable = object : Runnable {
        override fun run() {
            gameTick()
            // Reschedule:
            if (!gameManager.isGameOver)
                handler.postDelayed(this, speed.delay)
        }
    }

    private val tiltCallback = object : Callback_Tilt {
        override fun tiltLeft() {
            moveCar(left = true)
        }

        override fun tiltRight() {
            moveCar(left = false)
        }

        override fun speedChanged(speed: Speed) {
            this@MainActivity.speed = speed
            refreshUI()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        findViews()
        readExtras()
        gameManager = GameManager(main_IMG_hearts.size)
        tiltDetector = TiltDetector(this, tiltCallback)
        savedInstanceState?.let { restoreInstanceState(it) }
        initViews()

        // the screen was recreated while the last score was being saved:
        if (gameManager.isGameOver)
            onGameOver()
    }

    private fun readExtras() {
        val bundle: Bundle? = intent.extras
        gameMode = GameMode.valueOf(
            bundle?.getString(Constants.BundleKeys.GAME_MODE) ?: GameMode.BUTTONS_SLOW.name
        )
        playerName = bundle?.getString(Constants.BundleKeys.PLAYER_NAME)
            ?: getString(R.string.default_player_name)
        speed = gameMode.startSpeed
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putInt(Constants.StateKeys.CAR_LANE, gameManager.carLane)
        outState.putInt(Constants.StateKeys.CRASHES, gameManager.crashes)
        outState.putInt(Constants.StateKeys.COINS, gameManager.coins)
        outState.putInt(Constants.StateKeys.TICKS, gameManager.ticks)
        outState.putIntArray(Constants.StateKeys.ROAD, gameManager.roadState)
    }

    private fun restoreInstanceState(savedInstanceState: Bundle) {
        gameManager.restore(
            carLane = savedInstanceState.getInt(Constants.StateKeys.CAR_LANE),
            crashes = savedInstanceState.getInt(Constants.StateKeys.CRASHES),
            coins = savedInstanceState.getInt(Constants.StateKeys.COINS),
            ticks = savedInstanceState.getInt(Constants.StateKeys.TICKS),
            roadState = savedInstanceState.getIntArray(Constants.StateKeys.ROAD)
        )
    }

    override fun onStart() {
        super.onStart()
        if (gameManager.isGameOver)
            return
        startTicking()
        if (isTiltMode())
            tiltDetector.start()
    }

    override fun onStop() {
        super.onStop()
        stopTicking()
        tiltDetector.stop()
    }

    private fun startTicking() {
        // never schedule the same Runnable twice
        handler.removeCallbacks(runnable)
        handler.postDelayed(runnable, speed.delay)
    }

    private fun stopTicking() {
        handler.removeCallbacks(runnable)
    }

    // a device without an accelerometer plays with the buttons:
    private fun isTiltMode(): Boolean = gameMode == GameMode.SENSORS && tiltDetector.isAvailable

    private fun initViews() {
        main_FAB_left.setOnClickListener { moveCar(left = true) }
        main_FAB_right.setOnClickListener { moveCar(left = false) }
        // no buttons in sensor mode, the road gets their space:
        main_LAY_controls.visibility = if (isTiltMode()) View.GONE else View.VISIBLE
        refreshUI()
    }

    private fun moveCar(left: Boolean) {
        if (gameManager.isGameOver)
            return
        if (left)
            gameManager.moveLeft()
        else
            gameManager.moveRight()
        refreshUI()
    }

    private fun gameTick() {
        val hit = gameManager.tick()
        refreshUI()
        if (hit == Cell.OBSTACLE)
            onCrash()
    }

    private fun onCrash() {
        SignalManager.getInstance().vibrate()
        SignalManager.getInstance().playSound(R.raw.crash)
        if (gameManager.isGameOver) {
            Log.d(Constants.Logging.GAME_STATUS, "Game Over! score: ${gameManager.score}")
            SignalManager.getInstance().toast(getString(R.string.game_over, gameManager.score))
            onGameOver()
        } else {
            Log.d(Constants.Logging.GAME_STATUS, "Crash! lives left: ${gameManager.livesLeft}")
            SignalManager.getInstance().toast(getString(R.string.crash))
        }
    }

    private fun onGameOver() {
        stopTicking()
        tiltDetector.stop()
        main_LBL_saving.visibility = View.VISIBLE

        // the location arrives later, so everything that needs it is inside the callback:
        LocationProvider(this).getLocation { location ->
            // recreated while waiting -> the new screen saves the score, not this one:
            if (isDestroyed && !isFinishing)
                return@getLocation

            ScoreRepository(applicationContext).add(
                Score(
                    name = playerName,
                    score = gameManager.score,
                    timestamp = System.currentTimeMillis(),
                    lat = location?.latitude,
                    lng = location?.longitude
                )
            )
            // the player may have already left with the back button:
            if (!isFinishing) {
                startActivity(Intent(this, HighScoresActivity::class.java))
                finish()
            }
        }
    }

    private fun refreshUI() {
        // obstacles and coins:
        main_IMG_cells.forEachIndexed { row, lanes ->
            lanes.forEachIndexed { lane, image ->
                when (gameManager.getCell(row, lane)) {
                    Cell.EMPTY -> image.visibility = View.INVISIBLE
                    Cell.OBSTACLE -> {
                        image.setImageResource(R.drawable.obstacle)
                        image.visibility = View.VISIBLE
                    }
                    Cell.COIN -> {
                        image.setImageResource(R.drawable.coin)
                        image.visibility = View.VISIBLE
                    }
                }
            }
        }
        // car:
        main_IMG_cars.forEachIndexed { lane, car ->
            car.visibility = if (lane == gameManager.carLane)
                View.VISIBLE
            else
                View.INVISIBLE
        }
        // hearts:
        main_IMG_hearts.forEachIndexed { index, heart ->
            heart.visibility = if (index < gameManager.livesLeft)
                View.VISIBLE
            else
                View.INVISIBLE
        }
        // odometer, coins and speed:
        main_LBL_distance.text = getString(R.string.distance, gameManager.distance)
        main_LBL_coins.text = gameManager.coins.toString()
        main_LBL_speed.setText(speed.label)
    }

    private fun findViews() {
        main_IMG_hearts = arrayOf(
            findViewById(R.id.main_IMG_heart0),
            findViewById(R.id.main_IMG_heart1),
            findViewById(R.id.main_IMG_heart2)
        )
        main_IMG_cells = arrayOf(
            arrayOf(
                findViewById(R.id.main_IMG_cell00),
                findViewById(R.id.main_IMG_cell01),
                findViewById(R.id.main_IMG_cell02),
                findViewById(R.id.main_IMG_cell03),
                findViewById(R.id.main_IMG_cell04)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell10),
                findViewById(R.id.main_IMG_cell11),
                findViewById(R.id.main_IMG_cell12),
                findViewById(R.id.main_IMG_cell13),
                findViewById(R.id.main_IMG_cell14)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell20),
                findViewById(R.id.main_IMG_cell21),
                findViewById(R.id.main_IMG_cell22),
                findViewById(R.id.main_IMG_cell23),
                findViewById(R.id.main_IMG_cell24)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell30),
                findViewById(R.id.main_IMG_cell31),
                findViewById(R.id.main_IMG_cell32),
                findViewById(R.id.main_IMG_cell33),
                findViewById(R.id.main_IMG_cell34)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell40),
                findViewById(R.id.main_IMG_cell41),
                findViewById(R.id.main_IMG_cell42),
                findViewById(R.id.main_IMG_cell43),
                findViewById(R.id.main_IMG_cell44)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell50),
                findViewById(R.id.main_IMG_cell51),
                findViewById(R.id.main_IMG_cell52),
                findViewById(R.id.main_IMG_cell53),
                findViewById(R.id.main_IMG_cell54)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell60),
                findViewById(R.id.main_IMG_cell61),
                findViewById(R.id.main_IMG_cell62),
                findViewById(R.id.main_IMG_cell63),
                findViewById(R.id.main_IMG_cell64)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell70),
                findViewById(R.id.main_IMG_cell71),
                findViewById(R.id.main_IMG_cell72),
                findViewById(R.id.main_IMG_cell73),
                findViewById(R.id.main_IMG_cell74)
            ),
            arrayOf(
                findViewById(R.id.main_IMG_cell80),
                findViewById(R.id.main_IMG_cell81),
                findViewById(R.id.main_IMG_cell82),
                findViewById(R.id.main_IMG_cell83),
                findViewById(R.id.main_IMG_cell84)
            )
        )
        main_IMG_cars = arrayOf(
            findViewById(R.id.main_IMG_car0),
            findViewById(R.id.main_IMG_car1),
            findViewById(R.id.main_IMG_car2),
            findViewById(R.id.main_IMG_car3),
            findViewById(R.id.main_IMG_car4)
        )
        main_LBL_distance = findViewById(R.id.main_LBL_distance)
        main_LBL_coins = findViewById(R.id.main_LBL_coins)
        main_LBL_speed = findViewById(R.id.main_LBL_speed)
        main_LBL_saving = findViewById(R.id.main_LBL_saving)
        main_LAY_controls = findViewById(R.id.main_LAY_controls)
        main_FAB_left = findViewById(R.id.main_FAB_left)
        main_FAB_right = findViewById(R.id.main_FAB_right)
    }
}
