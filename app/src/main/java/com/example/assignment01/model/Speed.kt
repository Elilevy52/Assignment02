package com.example.assignment01.model

import com.example.assignment01.R
import com.example.assignment01.utilities.Constants

// delay = milliseconds between two steps of the road (smaller = faster).
enum class Speed(val delay: Long, val label: Int) {
    SLOW(Constants.Timer.SLOW_DELAY, R.string.speed_slow),
    NORMAL(Constants.Timer.NORMAL_DELAY, R.string.speed_normal),
    FAST(Constants.Timer.FAST_DELAY, R.string.speed_fast)
}
