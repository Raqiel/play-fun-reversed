package com.playfun.reversed.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.interop.UIKitView
import kotlinx.cinterop.ExperimentalForeignApi
import kotlinx.coroutines.delay
import platform.AVFoundation.AVPlayer
import platform.AVFoundation.AVPlayerItem
import platform.AVFoundation.AVURLAsset
import platform.AVFoundation.currentItem
import platform.AVFoundation.currentTime
import platform.AVFoundation.duration
import platform.AVFoundation.pause
import platform.AVFoundation.play
import platform.AVFoundation.rate
import platform.AVFoundation.seekToTime
import platform.AVFAudio.AVAudioSession
import platform.AVFAudio.AVAudioSessionCategoryPlayback
import platform.AVFAudio.setActive
import platform.AVKit.AVPlayerViewController
import platform.CoreMedia.CMTimeGetSeconds
import platform.CoreMedia.CMTimeMakeWithSeconds
import platform.Foundation.NSURL
import platform.UIKit.UIView

private const val STREAM_USER_AGENT = "VLC/3.0.20 LibVLC/3.0.20"

@OptIn(
    androidx.compose.ui.ExperimentalComposeUiApi::class,
    ExperimentalForeignApi::class
)
@Composable
actual fun VideoPlayer(
    url: String,
    startPositionMs: Long,
    handle: PlayerHandle,
    onPositionChanged: (Long) -> Unit,
    modifier: Modifier
) {
    val player = remember(url) {
        val headers = mapOf<Any?, Any?>("User-Agent" to STREAM_USER_AGENT)
        val options = mapOf<Any?, Any?>("AVURLAssetHTTPHeaderFieldsKey" to headers)
        val asset = AVURLAsset(uRL = NSURL(string = url), options = options)
        AVPlayer(playerItem = AVPlayerItem(asset = asset))
    }
    val controller = remember(url) {
        AVPlayerViewController().apply {
            this.player = player
            showsPlaybackControls = false
        }
    }

    fun currentSecs(): Double {
        val s = CMTimeGetSeconds(player.currentTime())
        return if (s.isFinite()) s else 0.0
    }

    DisposableEffect(player) {
        handle.onTogglePlay = {
            if (player.rate == 0f) player.play() else player.pause()
            handle.playing = player.rate != 0f
        }
        handle.onSeekBy = { delta ->
            val target = (currentSecs() + delta / 1000.0).coerceAtLeast(0.0)
            player.seekToTime(CMTimeMakeWithSeconds(target, 1000))
        }
        handle.onSeekTo = { pos ->
            player.seekToTime(CMTimeMakeWithSeconds(pos / 1000.0, 1000))
        }
        onDispose {
            val ms = (currentSecs() * 1000).toLong()
            if (ms > 0) onPositionChanged(ms)
            player.pause()
        }
    }

    LaunchedEffect(url) {
        // Garante som mesmo com o botao de silencioso ligado
        AVAudioSession.sharedInstance().setCategory(AVAudioSessionCategoryPlayback, null)
        AVAudioSession.sharedInstance().setActive(true, null)
        if (startPositionMs > 0) {
            player.seekToTime(CMTimeMakeWithSeconds(startPositionMs / 1000.0, 1000))
        }
        player.play()
        while (true) {
            val secs = currentSecs()
            handle.playing = player.rate != 0f
            handle.positionMs = (secs * 1000).toLong()
            val durSecs = player.currentItem?.duration?.let { CMTimeGetSeconds(it) } ?: 0.0
            handle.durationMs = if (durSecs.isFinite() && durSecs > 0) (durSecs * 1000).toLong() else 0L
            if (secs > 0) onPositionChanged((secs * 1000).toLong())
            delay(1000)
        }
    }

    UIKitView(
        modifier = modifier,
        factory = {
            val container = UIView()
            controller.view.setFrame(container.bounds)
            container.addSubview(controller.view)
            container
        }
    )
}
