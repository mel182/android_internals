package com.mel182.boundservicemesssengerapiapp1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.mel182.boundservicemesssengerapiapp1.ui.theme.AndroidInternalsTheme

/**
 * A local bound service is introduced, where a binder connection is established
 * within the same app. The logic for connecting to the service is encapsulated
 * in a music service controller, allowing direct calls to playback functions.
 *
 * Using AIDL for Multi-Process Communication
 * When the requirement is for multiple apps to connect to a service, an interface
 * is needed, known as AIDL (Android Interface Design Language). However, implementing
 * AIDL can be complex.
 *
 * Important: The Messenger API simplifies using AIDL but supports only a single-threaded
 *             connection. Multiple requests can't be processed simultaneously using this approach.
 *
 * Implementing the Messenger API
 * In the example, the local binder instance is replaced with a Messenger, which enables communication
 * across different processes. A custom handler manages incoming commands, allowing for command registration,
 * song skipping, and handling client connections.
 *
 * Handling Client Connections
 * A robust mechanism is established to track connected clients, which includes sending updates about the current
 * song and handling unregistering. An enum class categorizes commands like 'next song' and 'previous song'.
 *
 * Client-Side Implementation
 * The client-side code in both apps is derived from the controller, with adjustments to ensure proper communication
 * with the service. Each client app can connect to the service, listen for events (like song changes), and handle
 * messages appropriately.
 *
 * With the implementation, both apps can connect to the same service, demonstrating effective inter-process communication.
 *
 * Security Considerations
 * Finally, security measures must be in place when exposing services. A permission is declared to restrict which apps can
 * connect to the service. This prevents unauthorized access while providing some level of safety.
 *
 * Security risks
 * Simply declaring a permission isn't entirely secure, as malicious apps could mimic it. Proper security practices will
 * be discussed later in the course.
 */
class BoundServiceMessengerApiApp1MainActivity : ComponentActivity() {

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