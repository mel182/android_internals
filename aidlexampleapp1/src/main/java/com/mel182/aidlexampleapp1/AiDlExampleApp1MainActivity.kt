package com.mel182.aidlexampleapp1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import com.mel182.aidlexampleapp1.ui.theme.AndroidInternalsTheme

/**
 * Introducing AIDL for Multi-threading
 * AIDL (Android Interface Definition Language) allows for implementing
 * multi-threading, processing multiple commands simultaneously on different threads.
 * The video explains how migrating a service to use AIDL can reduce complexity and
 * improve efficiency compared to the Messenger API by generating a Java interface
 * to handle communication.
 *
 * Important: Migrating to AIDL can reduce complexity as it eliminates the need to manually handle the communication layer.
 *
 * Implementing AIDL Interface
 * Steps to implement an AIDL interface include modifying the build.gradle file
 * to enable AIDL, creating an AIDL folder to store Java interfaces, and using
 * Java syntax for defining service functionalities, such as music control operations.
 *
 * Important: Use Java interfaces to define functionalities that clients can access from the service.
 *
 * Handling Callbacks
 * The AIDL interface handles callbacks to manage changes, such as updating song names. The use of
 * remote callbacks ensures that clients are notified of changes, even when they occur in a different process.
 *
 * Synchronization and Race Conditions
 * Multi-threading in AIDL requires handling race conditions and using synchronized blocks to manage
 * concurrent thread execution, ensuring consistent logic execution and avoiding race conditions.
 *
 * Client-side Adjustments
 * The video demonstrates client-side changes, eliminating messengers, and utilizing the AIDL
 * interface for more direct function calls. This approach simplifies communication and allows
 * real-time updates based on service changes.
 *
 * Very important: Ensure package names match across client and server to avoid errors.
 * Note: Event if App1 dies of get killed, the service will remain active still can be used by App2
 */
class AiDlExampleApp1MainActivity : ComponentActivity() {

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