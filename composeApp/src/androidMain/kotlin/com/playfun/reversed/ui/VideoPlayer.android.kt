package com.playfun.reversed.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.datasource.DefaultHttpDataSource
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.exoplayer.source.DefaultMediaSourceFactory
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import kotlinx.coroutines.delay

private const val STREAM_USER_AGENT = "VLC/3.0.20 LibVLC/3.0.20"

@Composable
actual fun VideoPlayer(
    url: String,
    startPositionMs: Long,
    handle: PlayerHandle,
    onPositionChanged: (Long) -> Unit,
    modifier: Modifier
) {
    val context = LocalContext.current
    val player = remember {
        val httpFactory = DefaultHttpDataSource.Factory()
            .setUserAgent(STREAM_USER_AGENT)
            .setAllowCrossProtocolRedirects(true)
        ExoPlayer.Builder(context)
            .setMediaSourceFactory(DefaultMediaSourceFactory(httpFactory))
            .build()
    }

    // Liga as acoes do overlay ao player
    DisposableEffect(player) {
        handle.onTogglePlay = {
            player.playWhenReady = !player.playWhenReady
            handle.playing = player.playWhenReady
        }
        handle.onSeekBy = { delta ->
            val target = (player.currentPosition + delta).coerceIn(0, player.duration.coerceAtLeast(0))
            player.seekTo(target)
        }
        handle.onSeekTo = { pos -> player.seekTo(pos) }
        onDispose {
            val pos = player.currentPosition
            if (pos > 0) onPositionChanged(pos)
            player.release()
        }
    }

    LaunchedEffect(url) {
        player.setMediaItem(MediaItem.fromUri(url))
        player.prepare()
        if (startPositionMs > 0) player.seekTo(startPositionMs)
        player.playWhenReady = true
        while (true) {
            handle.playing = player.playWhenReady
            handle.positionMs = player.currentPosition.coerceAtLeast(0)
            handle.durationMs = player.duration.coerceAtLeast(0)
            if (player.currentPosition > 0) onPositionChanged(player.currentPosition)
            delay(1000)
        }
    }

    AndroidView(
        modifier = modifier,
        factory = { ctx ->
            PlayerView(ctx).apply {
                this.player = player
                useController = false
                resizeMode = AspectRatioFrameLayout.RESIZE_MODE_FIT
            }
        }
    )
}
