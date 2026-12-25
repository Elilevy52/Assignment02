package com.example.assignment01.utilities

object Constants {
    object GameLogic {
        const val ROWS: Int = 9
        const val LANES: Int = 5
        const val START_LANE: Int = 2

        // a new obstacle / coin appears every ... ticks:
        const val OBSTACLE_INTERVAL: Int = 2
        const val COIN_INTERVAL: Int = 3

        const val METERS_PER_TICK: Int = 10
        const val COIN_VALUE: Int = 50
    }

    object Timer {
        const val SLOW_DELAY: Long = 750L
        const val NORMAL_DELAY: Long = 550L
        const val FAST_DELAY: Long = 325L
        const val VIBRATION_DURATION: Long = 300L
    }

    object Tilt {
        // left / right, in m/s^2 (about 15 degrees):
        const val SIDE_THRESHOLD: Float = 2.5f
        // minimum time between two lane moves while the phone stays tilted:
        const val MOVE_INTERVAL: Long = 300L
        // back / forth, the change from the way the player held the phone at the start:
        const val SPEED_THRESHOLD: Float = 4f
    }

    object Location {
        const val MAX_AGE: Long = 60_000L
    }

    object HighScores {
        const val MAX_SCORES: Int = 10
        const val MAP_ZOOM: Float = 15f
    }

    object SP_KEYS {
        const val DATA_FILE: String = "HIGH_SCORES_FILE"
        const val SCORES_KEY: String = "SCORES_KEY"
    }

    object BundleKeys {
        const val GAME_MODE: String = "GAME_MODE"
        const val PLAYER_NAME: String = "PLAYER_NAME"
    }

    object StateKeys {
        const val CAR_LANE: String = "CAR_LANE"
        const val CRASHES: String = "CRASHES"
        const val COINS: String = "COINS"
        const val TICKS: String = "TICKS"
        const val ROAD: String = "ROAD"
        const val SELECTED_MODE: String = "SELECTED_MODE"
    }

    object FragmentTags {
        const val TAG_SCORE_LIST: String = "SCORE_LIST_FRAGMENT"
        const val TAG_MAP: String = "MAP_FRAGMENT"
    }

    object Logging {
        const val GAME_STATUS: String = "Game Status"
        const val LOCATION: String = "Location"
    }
}
