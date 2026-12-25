package com.example.assignment01

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.example.assignment01.interfaces.Callback_ScoreClicked
import com.example.assignment01.model.Score
import com.example.assignment01.ui.MapFragment
import com.example.assignment01.ui.ScoreListFragment
import com.example.assignment01.utilities.Constants
import com.example.assignment01.utilities.SignalManager

// Connects the two fragments: the list doesn't know the map and the map doesn't know the list.
class HighScoresActivity : AppCompatActivity() {

    private lateinit var scoreListFragment: ScoreListFragment
    private lateinit var mapFragment: MapFragment

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_high_scores)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        initFragments(savedInstanceState)
    }

    private fun initFragments(savedInstanceState: Bundle?) {
        // after a rotation the fragments are restored by the system, so add them only once:
        if (savedInstanceState == null) {
            supportFragmentManager
                .beginTransaction()
                .add(R.id.high_scores_FRAME_list, ScoreListFragment(), Constants.FragmentTags.TAG_SCORE_LIST)
                .add(R.id.high_scores_FRAME_map, MapFragment(), Constants.FragmentTags.TAG_MAP)
                .commitNow()
        }

        scoreListFragment =
            supportFragmentManager.findFragmentByTag(Constants.FragmentTags.TAG_SCORE_LIST) as ScoreListFragment
        mapFragment =
            supportFragmentManager.findFragmentByTag(Constants.FragmentTags.TAG_MAP) as MapFragment

        scoreListFragment.callbackScoreClicked = object : Callback_ScoreClicked {
            override fun scoreClicked(score: Score) {
                val lat = score.lat
                val lng = score.lng
                if (lat != null && lng != null)
                    mapFragment.zoom(lat, lng)
                else
                    SignalManager.getInstance().toast(getString(R.string.no_location))
            }
        }
    }
}
