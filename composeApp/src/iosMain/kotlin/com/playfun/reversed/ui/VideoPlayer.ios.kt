package com.playfun.reversed.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.coroutines.delay
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.currentTime
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.seekToTime
import platform.AVKit.AVPlayerViewController
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL
import platform.UIKit.UIView

@OptIn(
    androidx.compose.ui.ExperimentalComposeUiApi::class,
    kotlinx.cinterop.ExperimentalForeignApi::class
)
@Composable
actual fun VideoPlayer(
    url: String,
    startPositionMs: Long,
    onPositionChanged: (Long) -> Unit,
    modifier: Modifier
) {
    val player = remember(url) { AVPlayer(uRL = NSURL(string = url)) }
    val controller = remember(url) {
        AVPlayerViewController().apply { this.player = player }
    }

    LaunchedEffect(url) {
        if (startPositionMs > 0) {
            player.seekToTime(CMTimeMakeWithSeconds(startPositionMs / 1000.0, 1000))
        }
        player.play()
        while (true) {
            delay(5000)
            val secs = CMTimeGetSeconds(player.currentTime())
            if (secs.isFinite() && secs > 0) onPositionChanged((secs * 1000).toLong())
        }
    }

    DisposableEffect(url) {
        onDispose {
            val secs = CMTimeGetSeconds(player.currentTime())
            if (secs.isFinite() && secs > 0) onPositionChanged((secs * 1000).toLong())
            player.pause()
        }
    }

    UIKitView(
        modifier = modifier,
        factory = {
            val container = UIView()
            controller.view.setFrame(container.bounds)
            container.addSubview(controller.view)
            player.play()
            container
        }
    )
}
