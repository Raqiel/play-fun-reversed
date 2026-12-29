package com.playfun.reversed.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

@Composable
actual fun VideoPlayer(
    url: String,
    startPositionMs: Long,
    onPositionChanged: (Long) -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    val player = remember { ExoPlayer.Builder(context).build() }

    LaunchedEffect(url) {
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        if (startPositionMs > 0) player.seekTo(startPositionMs)
        player.playWhenReady = true
        // Salva a posicao a cada 5s enquanto assiste
        while (true) {
            delay(5000)
            val pos = player.currentPosition
            if (pos > 0) onPositionChanged(pos)
        }
    }

    DisposableEffect(Unit) {
        onDispose {
            val pos = player.currentPosition
            if (pos > 0) onPositionChanged(pos)
            player.release()
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = true
            }
        }
    )
}
