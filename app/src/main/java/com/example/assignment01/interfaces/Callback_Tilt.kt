package com.example.assignment01.interfaces

import com.example.assignment01.model.Speed

interface Callback_Tilt {
    fun tiltLeft()
    fun tiltRight()
    fun speedChanged(speed: Speed)
}
