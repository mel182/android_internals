package com.mel182.aidlexampleapp1

import android.app.Service
import android.content.Intent
import android.os.IBinder
import android.os.RemoteCallbackList
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update

class MusicService : Service() {

    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private val _currentSongIndex = MutableStateFlow(0)
    private val callbacks =
        RemoteCallbackList<ISongNameChangedCallback>() // the remote callback instance of the 'ISongNameChangedCallback' interface

    private val lock = Any() // Lock to handle thread-safe since calls can come
    // from different thread and all at the same time.

    // since mutable state flow are not parcelize and cannot be sent
    // to the client in a bundle we have to do it like this
    override fun onCreate() {
        super.onCreate()
        _currentSongIndex
            .onEach { index ->
                val currentSong = songs[index]
                broadcastSongName(songName = currentSong)
            }.launchIn(serviceScope)
    }

    private fun broadcastSongName(songName: String) { // Helper function to broadcast song name
        val callbackCount = callbacks.beginBroadcast()
        val failedCallbacks = mutableListOf<ISongNameChangedCallback>()
        for (index in 0 until callbackCount) {
            val callback = callbacks.getBroadcastItem(index)
            try {
                callback.onSongNameChanged(songName)
            }catch (e: Exception) {
                failedCallbacks.add(callback)

                e.printStackTrace()
            }
        }
        callbacks.finishBroadcast()

        failedCallbacks.forEach {
            callbacks.unregister(it) // If it fails or cancelled unregister it
        }
    }

    fun previous() {
        synchronized(lock) {
            if (_currentSongIndex.value == 0) {
                _currentSongIndex.update { songs.lastIndex }
            } else {
                _currentSongIndex.value--
            }
        }
    }

    fun next() {
        synchronized(lock) {
            if (_currentSongIndex.value == songs.lastIndex) {
                _currentSongIndex.update { 0 }
            } else {
                _currentSongIndex.value++
            }
        }
    }


    override fun onBind(intent: Intent?): IBinder {
        // You can also return different IBinder interface
        // Example:
        // when(intent?.action) {
       //     "BIND_TO_MUSIC" -> //Bind to 'IMusicService'
       //     "ACTION2" -> //Bind to 'ACTION2' interface
       //  }

        // Stub() makes simple to implement since if we use the interface we need to implement all the required functions.
        // Using Stub() we only needs to implement the function we declare in the interface
        return object : IMusicService.Stub() {
            override fun next() {
                this@MusicService.next()
            }

            override fun previous() {
                this@MusicService.previous()
            }

            override fun getCurrentSongName(): String = songs[_currentSongIndex.value]

            override fun registerCallback(callback: ISongNameChangedCallback?) {
                // Since all client are running in a different process, we need to use the Android Remote callback to register them
                callbacks.register(callback)
            }

            override fun unregisterCallback(callback: ISongNameChangedCallback?) {
                callbacks.unregister(callback)
            }
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.coroutineContext.cancelChildren()
    }
}