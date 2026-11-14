package com.mel182.localboundservices

import android.app.Service
import android.content.Intent
import android.os.Binder
import android.os.IBinder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancelChildren
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update

class MusicService: Service() {

    private val binder = MusicServiceBinder()
    private val serviceScope = CoroutineScope(Dispatchers.Main + SupervisorJob())

    private val _currentSongIndex = MutableStateFlow(0)
    val currentSong = _currentSongIndex
        .map {
            val test = songs[it]
            test
        }
        .stateIn(
            serviceScope,
            SharingStarted.Lazily,
            songs[_currentSongIndex.value]
        )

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

    override fun onBind(intent: Intent?): IBinder = binder

    inner class MusicServiceBinder: Binder() {
        // We configure this inner class in a way to get access to the main service
        fun getService(): MusicService = this@MusicService
    }

    override fun onDestroy() {
        super.onDestroy()
        serviceScope.coroutineContext.cancelChildren()
    }
}