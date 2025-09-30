package com.example.bluetoothexample.presentation.screen

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView

@Composable
fun ExoPlayerScreen(
    modifier: Modifier,
    expoPlayer: ExoPlayer
) {
    Column(
        modifier = modifier.fillMaxSize()
    ) {

        AndroidView(
            modifier = Modifier.fillMaxWidth().aspectRatio(16 /9f),
            factory = { context ->
                PlayerView(context).apply{
                    player = expoPlayer
                    val videoUrl =
                        "https://www.learningcontainer.com/wp-content/uploads/2020/05/sample-mp4-file.mp4"
                    val mediaItem = MediaItem.fromUri(videoUrl)
                    expoPlayer.setMediaItem(mediaItem)
                    expoPlayer.prepare()
                    useController = true
                }
            }
        )
        Button(onClick = {

            expoPlayer.play()
        }) {
            Text("play video")
        }
    }
}