@file:OptIn(ExperimentalCoroutinesApi::class)

package com.mel182.localboundservices

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class MusicServiceController(
    private val context: Context,
    private val coroutineScope: CoroutineScope
) {
    private lateinit var service: MusicService

    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    val currentSong = isConnected.flatMapLatest { connected ->
        if (connected) {
            service.currentSong
        } else flowOf("-")
    }.stateIn(
        coroutineScope,
        SharingStarted.Lazily,
        "-"
    )

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            if (service is MusicService.MusicServiceBinder) {
                this@MusicServiceController.service = service.getService()
                _isConnected.update { true }
            }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            // Does not get triggered when we unbind from the Service, but when
            // another occurrence happens were it failed to connect to the service.
            _isConnected.update { false }
        }

        override fun onBindingDied(name: ComponentName?) {
            super.onBindingDied(name)
            _isConnected.update { false }
        }
    }

    fun bind() {
        Intent(context, MusicService::class.java).also { intent ->
            //intent.putExtra() // If you want to pass extra data to the service
            //To retrieve the data, you need to override the 'onStartCommand' function,
            // which contains an intent where the data can be extracted
            context.bindService(
                intent,
                serviceConnection,
                Context.BIND_AUTO_CREATE
            )
        }
    }

    fun unbind() {
        context.unbindService(serviceConnection)
        _isConnected.update { false } // Here is where you need to handle the '_isConnected' when the user unbind from the service
    }

    fun next() = service.next()

    fun previous() = service.previous()
}