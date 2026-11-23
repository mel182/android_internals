package com.mel182.boundservicemesssengerapiapp1

import androidx.compose.foundation.basicMarquee
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.style.LineHeightStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle

@Composable
fun MusicControlsUI(
    controller: MusicServiceController, // In normal production app, this will be part of the view model, but in this example we want to keep it simple.
    modifier: Modifier = Modifier
) {

    val isConnected by controller.isConnected.collectAsStateWithLifecycle()
    val currentSong by controller.currentSong.collectAsStateWithLifecycle()

    Box(
        modifier = modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {

        val greenColor = Color(0xFF099A00)
        val (label, color) = if (isConnected) "Connected" to greenColor else "Disconnected" to Color.Red

        Column(
            modifier = Modifier.align(alignment = Alignment.TopCenter),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {

            Text(
                text = label,
                color = color,
                textAlign = TextAlign.Center
            )

            Text(
                text = "App 1",
                color = if (isSystemInDarkTheme()) Color.White else Color.Black,
                textAlign = TextAlign.Center
            )
        }

        Column(
            modifier = Modifier
                .fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(35.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = controller::previous) {
                    Icon(
                        painter = painterResource(id = R.drawable.previous_icon),
                        contentDescription = null
                    )
                }

                Text(
                    text = currentSong,
                    modifier = Modifier
                        .weight(1f)
                        .basicMarquee(),
                    textAlign = TextAlign.Center
                ) // Use all the available space it can get

                IconButton(onClick = controller::next) {
                    Icon(
                        painter = painterResource(id = R.drawable.next_icon),
                        contentDescription = null
                    )
                }
            }

            Button(
                onClick = {
                    if (isConnected) {
                        controller.unbind()
                    } else {
                        controller.bind()
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isConnected) Color.Red else greenColor,
                    contentColor = Color.White
                )
            ) {
                Text(text = if (isConnected) "Disconnect" else "Connect")
            }
        }
    }
}