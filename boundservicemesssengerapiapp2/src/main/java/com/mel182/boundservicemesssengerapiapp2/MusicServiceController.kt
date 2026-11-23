package com.mel182.boundservicemesssengerapiapp2

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.ServiceConnection
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class MusicServiceController(
    private val context: Context
) {
    private var serverMessenger: Messenger? = null
    private val clientMessenger = Messenger(
        ClientIncomingHandler(
            onSongChanged = { songName ->
                _currentSong.update { songName }
            }
        )
    )

    private val _isConnected = MutableStateFlow(false)
    val isConnected = _isConnected.asStateFlow()

    private val _currentSong = MutableStateFlow("-")
    val currentSong = _currentSong.asStateFlow()

    private val serviceConnection = object : ServiceConnection {
        override fun onServiceConnected(name: ComponentName?, service: IBinder?) {
            serverMessenger = Messenger(service)

            // Register to service
            val registerMessage = Message.obtain(null, MusicServiceCommand.REGISTER.what)
            registerMessage.replyTo = clientMessenger // Set our client instance so the server
            // knows to which client it need to response to,
            // Since by default it is not set
            serverMessenger?.send(registerMessage)
            _isConnected.update { true }
        }

        override fun onServiceDisconnected(name: ComponentName?) {
            // Does not get triggered when we unbind from the Service, but when
            // another occurrence happens were it failed to connect to the service.
            _isConnected.update { false }
            serverMessenger = null
        }

        override fun onBindingDied(name: ComponentName?) {
            super.onBindingDied(name)
            _isConnected.update { false }
            serverMessenger = null
        }
    }

    fun bind() {
        Intent("com.music.BIND_TO_MUSIC_SERVICE").also { intent -> // Bind to the external service
            intent.`package` = "com.mel182.boundservicemesssengerapiapp1" // Package name containing the service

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
        val unregisterMessage = Message.obtain(null, MusicServiceCommand.UNREGISTER.what)
        unregisterMessage.replyTo =
            clientMessenger // To tell the service which client wants to unregister
        serverMessenger?.send(unregisterMessage)

        context.unbindService(serviceConnection)
        _isConnected.update { false } // Here is where you need to handle the '_isConnected' when the user unbind from the service
    }

    fun next() {
        val nextMessage = Message.obtain(null, MusicServiceCommand.NEXT.what)
        nextMessage.replyTo = clientMessenger // Not necessary required by it is a good practice
        // to set it in case the server needs to reply back to the client.
        serverMessenger?.send(nextMessage)
    }

    fun previous() {
        val previousMessage = Message.obtain(null, MusicServiceCommand.PREVIOUS.what)
        previousMessage.replyTo = clientMessenger // Not necessary required by it is a good practice
        // to set it in case the server needs to reply back to the client.
        serverMessenger?.send(previousMessage)
    }

    class ClientIncomingHandler(
        private val onSongChanged: (String) -> Unit
    ) : Handler(Looper.getMainLooper()) {
        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            val event = MusicServiceClientEvent.entries.find { it.what == msg.what }
                ?: throw IllegalArgumentException("Invalid event")
            when (event) {
                MusicServiceClientEvent.SONG_CHANGED -> {
                    val songName =
                        msg.data.getString(MusicServiceClientEvent.SONG_CHANGED.name) ?: return
                    onSongChanged(songName)
                }
            }
        }
    }
}

enum class MusicServiceClientEvent(val what: Int) {
    SONG_CHANGED(0)
}