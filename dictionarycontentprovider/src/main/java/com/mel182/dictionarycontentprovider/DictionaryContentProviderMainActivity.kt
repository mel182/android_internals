package com.mel182.dictionarycontentprovider

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.mel182.dictionarycontentprovider.ui.theme.AndroidInternalsTheme

/**
 * Content providers offer a pool of data that can be accessed by multiple apps, avoiding storage
 * overhead and redundancy. They allow the defining of an API to control how data can be accessed
 * and manipulated by other applications.
 *
 * Important: - Content Providers prevent data duplication.
 *            - Apps can restrict access to specific queries.
 *            - The Android OS includes built-in content providers (e.g., contacts, media store).
 *
 * In this example, we will be demonstrating building a dictionary app by using a content provider.
 * The initial code setup involves adding necessary dependencies and constructing a local database
 * using Room to manage dictionary entries.
 *
 * Defining the Data Access Object (DAO)
 * The content provider is implemented to manage and expose the dictionary data. Key functionalities
 * include handling queries and managing access permissions to ensure only authorized apps can retrieve
 * the data.
 *
 * Integrating with a Client App
 * Lastly, the client app (see module: 'dictionaryclientapp') interacts with the content provider to fetch
 * and display dictionary entries. It covers how to implement search capabilities and manage UI updates with
 * proper coroutine handling.
 */
class DictionaryContentProviderMainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AndroidInternalsTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    Greeting(
                        name = "Android",
                        modifier = Modifier.padding(innerPadding)
                    )
                }
            }
        }
    }
}

@Composable
fun Greeting(name: String, modifier: Modifier = Modifier) {
    Text(
        text = "Hello $name!",
        modifier = modifier
    )
}

@Preview(showBackground = true)
@Composable
fun GreetingPreview() {
    AndroidInternalsTheme {
        Greeting("Android")
    }
}