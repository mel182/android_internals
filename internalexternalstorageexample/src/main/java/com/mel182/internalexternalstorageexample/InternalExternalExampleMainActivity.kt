package com.mel182.internalexternalstorageexample

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.net.Uri
import android.os.Bundle
import android.os.Environment
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.lifecycleScope
import com.mel182.internalexternalstorageexample.ui.theme.AndroidInternalsTheme
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream

/**
 * Info: Understanding storage mechanisms in Android is crucial for effective app development.
 *
 * Types of Storage in Android
 * - Internal Storage: Each app has its own isolated environment for internal data inaccessible by other apps.
 * - External Storage: Shared storage, possibly on an SD card, accessible by multiple apps with specific permissions.
 *
 * Accessing Internal Storage
 * Internal storage is used for saving private app data, including cache and essential files.
 * Files here are persisted as long as the app is installed.
 * In device explorer: data -> data -> [package name]
 * It consist of the following folders:
 * - cache (will be deleted at some point)
 * - files (for persistent storage)
 *
 * Interacting with External Storage
 * External storage requires understanding scoped storage, introduced with Android 10 for
 * better privacy. Apps have a private directory here, where files are tracked and deleted
 * upon app uninstallation.
 * Location in device explorer:
 * - storage -> emulated -> 0 (can be accessed externally)
 * - storage -> emulated -> 0 -> Android -> data -> [package name] (private external storage only accessible to the app 'scoped storage')
 *
 * Important: Use it ONLY for files that you are not dependent on,               since it can be removed.
 *            since it can be removed.
 *
 * Working with Scoped Storage
 * Scoped storage introduces privacy measures, allowing each app
 * its private external directory and restricting broad access.
 *
 * Practical Use and Permissions
 * - Private app directories can be accessed without explicit permissions.
 * - For shared media files, Storage Access Framework helps request file access safely.
 *
 * Important: - Cached storage can be used to temporary stored files like images since it
 *              will be removed when resources is needed.
 *            - external storage emulated: External only accessible for the app it belongs to
 *
 * Be aware: Storage operations can become complex due to changing permissions and mechanisms across Android versions.
 *
 */
class InternalExternalExampleMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidInternalsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .verticalScroll(rememberScrollState())
                            .padding(innerPadding),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {

                        Button(onClick = {
                            lifecycleScope.launch {
                                writeToInternalStorage()
                            }
                            Toast.makeText(
                                applicationContext,
                                "Check 'files' directory in internal storage",
                                Toast.LENGTH_LONG
                            ).show()
                        }) {
                            Text(text = "Internal storage")
                        }

                        Button(onClick = {
                            lifecycleScope.launch {
                                writeToExternalStorage()
                            }
                            Toast.makeText(
                                applicationContext,
                                "Check 'Android -> data' directory in external storage",
                                Toast.LENGTH_LONG
                            ).show()
                        }) {
                            Text(text = "External storage")
                        }

                        var bitmap by remember {
                            mutableStateOf<Bitmap?>(null)
                        }
                        val launcher  = rememberLauncherForActivityResult(
                            contract = ActivityResultContracts.OpenDocument()
                        ) { uri -> // This gives us temporary access to the image
                            uri?.let {
                                lifecycleScope.launch {
                                    bitmap = readUriAsBitmap(it)
                                }
                            }
                        }

                        Button(onClick = {
                            launcher.launch(arrayOf("image/*")) // Indicating we only cares about images
                        }) {
                            Text(text = "Storage Access Framework (SAF)")
                        }

                        bitmap?.let {
                            Image(
                                bitmap = it.asImageBitmap(),
                                modifier = Modifier.fillMaxWidth(),
                                contentDescription = null
                            )
                        }
                    }
                }
            }
        }
    }

    private suspend fun readUriAsBitmap(uri: Uri): Bitmap? = withContext(Dispatchers.IO) {
        val bytes = contentResolver.openInputStream(uri)?.use { inputStream ->
            inputStream.readBytes()
        } ?: return@withContext null

        BitmapFactory.decodeByteArray(
            bytes,0,bytes.size
        )
    }

    private suspend fun writeToInternalStorage() = withContext(Dispatchers.IO) {
        //val file = File(cacheDir, "hello.txt") // For the internal cached directory
        val file = File(filesDir, "hello.txt") // For the internal file directory
        FileOutputStream(file).use { outputStream ->
            outputStream.write("hello".encodeToByteArray())
        }
    }

    private suspend fun writeToExternalStorage() = withContext(Dispatchers.IO) {
        //val downloadDirectory = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS) // For the external Download folder
        val directory = getExternalFilesDir(null) // For our private directory in the external storage
        val file = File(directory,"hello.txt") // Our dummy file for storage
        FileOutputStream(file).use { outputStream ->
            outputStream.write("hello".encodeToByteArray())
        }
    }
}
