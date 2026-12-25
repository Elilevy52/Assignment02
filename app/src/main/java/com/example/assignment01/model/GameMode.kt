package com.example.assignment01.model

// The three options of the menu.
enum class GameMode(val startSpeed: Speed) {
    BUTTONS_SLOW(Speed.SLOW),
    BUTTONS_FAST(Speed.FAST),
    SENSORS(Speed.NORMAL)
}
