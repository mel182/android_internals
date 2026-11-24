package com.mel182.aidlexampleapp2

import android.app.Application

class App: Application() {

//    private val applicationScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    lateinit var musicServiceController: MusicServiceController

    override fun onCreate() {
        super.onCreate()
        musicServiceController = MusicServiceController(
            context = this
        )
    }
}