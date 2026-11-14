package com.mel182.localboundservices

import android.app.Application
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

class App: Application() {

    private val applicationScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    lateinit var musicServiceController: MusicServiceController

    override fun onCreate() {
        super.onCreate()
        musicServiceController = MusicServiceController(
            context = this,
            coroutineScope = applicationScope
        )
    }

}