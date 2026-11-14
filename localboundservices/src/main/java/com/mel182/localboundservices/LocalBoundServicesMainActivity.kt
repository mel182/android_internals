package com.mel182.localboundservices

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.mel182.localboundservices.ui.theme.AndroidInternalsTheme

/**
 * This example specifically focuses on local bound services, which allow clients within the
 * same app to bind to a service. Key points include:
 * - Local bound services can only be accessed by the app that created them.
 * - Clients can send commands to control the service and receive data back easily.
 *
 * Services in Android, highlighting their role as background components that can execute
 * long-running tasks even if the app is not visible. Services can be used for various
 * functionalities, such as playing music while the app is in the background, akin to how
 * Spotify operates.
 *
 * In this practical example, we will implement a local bound service as a music playback
 * unit that simulates song playback. Key steps for implementation include:
 * 1. Creating a service class that manages playback and state.
 * 2. Implementing binding methods to connect and communicate with the service.
 * 3. Utilizing a StateFlow to monitor the currently playing song while ensuring responsiveness
 *    in a coroutine scope.
 *
 * The UI component is also created to interact with the service, allowing users to:
 * - View the currently playing song.
 * - Navigate between songs (previous and next).
 * - Connect and disconnect from the service using a button interface.
 */
class LocalBoundServicesMainActivity : ComponentActivity() {

    private val musicController by lazy {
        (application as App).musicServiceController
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidInternalsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    MusicControlsUI(
                        controller = musicController,
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    )
                }
            }
        }
    }
}