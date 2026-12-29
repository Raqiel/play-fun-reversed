package com.playfun.reversed.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerLayer
import platform.AVFoundation.play
import platform.AVKit.AVPlayerViewController
import platform.Foundation.NSURL
import platform.UIKit.UIView

@OptIn(
    androidx.compose.ui.ExperimentalComposeUiApi::class,
    kotlinx.cinterop.ExperimentalForeignApi::class
)
@Composable
actual fun VideoPlayer(url: String, modifier: Modifier) {
    val player = remember(url) {
        AVPlayer(uRL = NSURL(string = url))
    }
    val controller = remember(url) {
        AVPlayerViewController().apply { this.player = player }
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
