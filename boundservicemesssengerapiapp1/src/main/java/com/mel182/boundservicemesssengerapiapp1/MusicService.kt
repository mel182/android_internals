package com.mel182.boundservicemesssengerapiapp1

import android.app.Service
import android.content.Intent
import android.os.Bundle
import android.os.DeadObjectException
import android.os.Handler
import android.os.IBinder
import android.os.Looper
import android.os.Message
import android.os.Messenger
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class MusicService : Service() {

    private val clients = mutableListOf<Messenger>()
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var serverMessenger: Messenger? = null

    private val _currentSongIndex = MutableStateFlow(0)

    // since mutable state flow are not parcelize and cannot be sent
    // to the client in a bundle we have to do it like this
    override fun onCreate() {
        super.onCreate()
        _currentSongIndex
            .onEach { index ->
                // If processing this task for instance is computable heavy you can put in a
                // separate thread, but make sure sending the message task happens on a single
                // thread and that is the main looper (see IncomingHandler inner class for more info)
                val currentSong = songs[index]
                clients.forEach { client ->
                    sendCurrentSongName(clientMessenger = client, songName = currentSong)
                }
            }.launchIn(serviceScope)
    }

    fun previous() {
        if (_currentSongIndex.value == 0) {
            _currentSongIndex.update { songs.lastIndex }
        } else {
            _currentSongIndex.value--
        }
    }

    fun next() {
        if (_currentSongIndex.value == songs.lastIndex) {
            _currentSongIndex.update { 0 }
        } else {
            _currentSongIndex.value++
        }
    }

    private fun sendCurrentSongName(clientMessenger: Messenger, songName: String) {

        val message = Message.obtain(
            null,
            MusicServiceClientEvent.SONG_CHANGED.what
        )
        message.data = Bundle().apply {
            putString(MusicServiceClientEvent.SONG_CHANGED.name, songName)
        }

        try {
            clientMessenger.send(message)
        } catch (e: DeadObjectException) {
            println("${this::class.java.simpleName} - (DeadObjectException) ${e.message}")
            clients.remove(clientMessenger)
        }
    }

    override fun onBind(intent: Intent?): IBinder {

        return serverMessenger?.binder ?: run {
            val messenger = Messenger(
                IncomingHandler(
                    musicServiceCommandInterface = object : MusicServiceCommandInterface {

                        override fun sendCurrentSongName(clientMessenger: Messenger) {
                            this@MusicService.sendCurrentSongName(
                                clientMessenger = clientMessenger,
                                songName = songs[_currentSongIndex.value]
                            )
                        }

                        override val clients: MutableList<Messenger>
                            get() = this@MusicService.clients

                        override fun next() {
                            this@MusicService.next()
                        }

                        override fun previous() {
                            this@MusicService.previous()
                        }
                    }
                )
            )
            serverMessenger = messenger
            messenger.binder
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.coroutineContext.cancelChildren()
    }

    // Inner class in some cases might lead to memory leaks
    class IncomingHandler(
        private val musicServiceCommandInterface: MusicServiceCommandInterface
    ) : Handler(Looper.getMainLooper()) {

        override fun handleMessage(msg: Message) {
            super.handleMessage(msg)
            val command = MusicServiceCommand.entries.find { it.what == msg.what }
                ?: throw IllegalArgumentException("Invalid command.")
            when (command) {
                MusicServiceCommand.NEXT -> musicServiceCommandInterface.next()
                MusicServiceCommand.PREVIOUS -> musicServiceCommandInterface.previous()
                MusicServiceCommand.REGISTER -> {
                    val clientMessenger = msg.replyTo // Client messenger were it needs to reply to
                    if (clientMessenger != null && !musicServiceCommandInterface.clients.contains(
                            clientMessenger
                        )
                    ) {
                        musicServiceCommandInterface.clients.add(clientMessenger)
                        musicServiceCommandInterface.sendCurrentSongName(clientMessenger)
                    }
                }

                MusicServiceCommand.UNREGISTER -> {
                    musicServiceCommandInterface.clients.remove(msg.replyTo)
                }
            }
        }
    }

    interface MusicServiceCommandInterface {
        val clients: MutableList<Messenger>
        fun next()
        fun previous()
        fun sendCurrentSongName(clientMessenger: Messenger)
    }
}