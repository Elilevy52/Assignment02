package com.example.assignment01

import android.Manifest
import android.content.Intent
import android.os.Bundle
import android.util.Log
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.assignment01.model.GameMode
import com.example.assignment01.utilities.Constants
import com.example.assignment01.utilities.hasLocationPermission
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText

class MenuActivity : AppCompatActivity() {

    private lateinit var menu_ET_name: TextInputEditText

    private lateinit var menu_BTN_slow: MaterialButton

    private lateinit var menu_BTN_fast: MaterialButton

    private lateinit var menu_BTN_sensors: MaterialButton

    private lateinit var menu_BTN_high_scores: MaterialButton

    // remembered while the permission dialog is open:
    private var selectedMode: GameMode = GameMode.BUTTONS_SLOW

    // must be registered before the activity starts, so it is a field:
    private val locationPermissionLauncher =
        registerForActivityResult(
            ActivityResultContracts.RequestMultiplePermissions()
        ) { permissions ->
            Log.d(Constants.Logging.LOCATION, "Permissions: $permissions")
            // the game doesn't depend on the location. No permission -> scores without location:
            startGame()
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_menu)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        savedInstanceState?.getString(Constants.StateKeys.SELECTED_MODE)?.let {
            selectedMode = GameMode.valueOf(it)
        }
        findViews()
        initViews()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString(Constants.StateKeys.SELECTED_MODE, selectedMode.name)
    }

    private fun initViews() {
        menu_BTN_slow.setOnClickListener { onModeClicked(GameMode.BUTTONS_SLOW) }
        menu_BTN_fast.setOnClickListener { onModeClicked(GameMode.BUTTONS_FAST) }
        menu_BTN_sensors.setOnClickListener { onModeClicked(GameMode.SENSORS) }
        menu_BTN_high_scores.setOnClickListener {
            startActivity(Intent(this, HighScoresActivity::class.java))
        }
    }

    private fun onModeClicked(mode: GameMode) {
        selectedMode = mode
        if (hasLocationPermission())
            startGame()
        else
            locationPermissionLauncher.launch(
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                )
            )
    }

    private fun startGame() {
        var name = menu_ET_name.text.toString().trim()
        if (name.isEmpty())
            name = getString(R.string.default_player_name)

        val bundle = Bundle()
        bundle.putString(Constants.BundleKeys.GAME_MODE, selectedMode.name)
        bundle.putString(Constants.BundleKeys.PLAYER_NAME, name)

        val intent = Intent(this, MainActivity::class.java)
        intent.putExtras(bundle)
        startActivity(intent)
    }

    private fun findViews() {
        menu_ET_name = findViewById(R.id.menu_ET_name)
        menu_BTN_slow = findViewById(R.id.menu_BTN_slow)
        menu_BTN_fast = findViewById(R.id.menu_BTN_fast)
        menu_BTN_sensors = findViewById(R.id.menu_BTN_sensors)
        menu_BTN_high_scores = findViewById(R.id.menu_BTN_high_scores)
    }
}
