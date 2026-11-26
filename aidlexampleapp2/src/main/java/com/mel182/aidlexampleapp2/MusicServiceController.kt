package com.mel182.aidlexampleapp2

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.IBinder
import com.mel182.aidlexampleapp1.IMusicService
import com.mel182.aidlexampleapp1.ISongNameChangedCallback
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MusicServiceController(
    private val context: Context
) {
    // Important: the aidl interface MUST match the one from the service which is 'com.mel182.aidlexampleapp1' and that's why the directory is named to same
    private var service: IMusicService? = null // Communication layer to the other app
    private val songChangedCallback = object: ISongNameChangedCallback.Stub() {
        override fun onSongNameChanged(name: String?) {
            // Gets trigger each time the song changes
            name?.let { songName ->
                _currentSong.update { songName }
            }
        }
    }
    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    private val _currentSong = MutableStateFlow("-")
    val currentSong = _currentSong.asStateFlow()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            this@MusicServiceController.service = IMusicService.Stub.asInterface(service) // Convert it into a Java interface so we can communicate without serializing data and such
            this@MusicServiceController.service?.registerCallback(songChangedCallback)
            // Update the current song since the callback happens only when the song changes
            _currentSong.update { this@MusicServiceController.service?.currentSongName ?: "-" }

            _isConnected.update { true }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            // Does not get triggered when we unbind from the Service, but when
            // another occurrence happens were it failed to connect to the service.
            _isConnected.update { false }
            service = null
        }

        override fun onBindingDied(name: ComponentName?) {
            super.onBindingDied(name)
            _isConnected.update { false }
            service = null
        }
    }

    fun bind() {

        if (isConnected.value)
            return // If we are already connected to the service we don't want to send an intent

        Intent("com.music.AIDL_BIND_TO_MUSIC_SERVICE").also { intent -> // Bind to the external service
            intent.`package` = "com.mel182.aidlexampleapp1" // Package name containing the service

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

        if (!isConnected.value) // Check if we already disconnect from the service
            return

        service?.unregisterCallback(songChangedCallback)

        context.unbindService(serviceConnection)
        _isConnected.update { false } // Here is where you need to handle the '_isConnected' when the user unbind from the service
    }

    fun next() {
        service?.next()
    }

    fun previous() {
        service?.previous()
    }
}