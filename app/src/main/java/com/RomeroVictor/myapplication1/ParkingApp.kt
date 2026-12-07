package com.RomeroVictor.myapplication1

import android.app.Application
import com.RomeroVictor.myapplication1.di.AppContainer
import com.RomeroVictor.myapplication1.di.DefaultAppContainer

class ParkingApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = DefaultAppContainer()
    }
}
