package com.example.assignment01

import android.app.Application
import com.example.assignment01.utilities.SignalManager

class App : Application() {
    override fun onCreate() {
        super.onCreate()
        SignalManager.init(this)
    }
}
