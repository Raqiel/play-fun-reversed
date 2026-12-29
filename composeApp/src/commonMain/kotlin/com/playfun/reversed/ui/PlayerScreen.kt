package com.playfun.reversed.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.delay

@Composable
fun PlayerScreen(
    url: String,
    title: String,
    startPositionMs: Long,
    onPositionChanged: (Long) -> Unit,
    onBack: () -> Unit
) {
    val handle = remember { PlayerHandle() }

    // Trava a tela em paisagem enquanto o player estiver aberto.
    ForceLandscape()

    // enquanto arrasta o slider, usa este valor local
    var dragging by remember { mutableStateOf(false) }
    var dragValue by remember { mutableStateOf(0f) }

    // Controles visiveis ao tocar na tela; somem sozinhos depois de alguns segundos.
    var controlsVisible by remember { mutableStateOf(true) }
    LaunchedEffect(controlsVisible, handle.playing, dragging) {
        if (controlsVisible && handle.playing && !dragging) {
            delay(3500)
            controlsVisible = false
        }
    }

    Box(modifier = Modifier.fillMaxSize().background(Color.Black)) {
        VideoPlayer(
            url = url,
            startPositionMs = startPositionMs,
            handle = handle,
            onPositionChanged = onPositionChanged,
            modifier = Modifier.fillMaxSize()
        )

        // Camada de toque: mostra/esconde os controles (sem efeito de clique).
        Box(
            modifier = Modifier.fillMaxSize().clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null
            ) { controlsVisible = !controlsVisible }
        )

        // Barra superior: voltar + titulo
        AnimatedVisibility(visible = controlsVisible, modifier = Modifier.align(Alignment.TopStart)) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(top = 28.dp, start = 4.dp, end = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar", tint = Color.White)
            }
            Text(title, color = Color.White, maxLines = 1)
        }
        }

        // Controles inferiores
        AnimatedVisibility(visible = controlsVisible, modifier = Modifier.align(Alignment.BottomCenter)) {
        Column(
            modifier = Modifier.fillMaxWidth().padding(16.dp)
        ) {
            val hasDuration = handle.durationMs > 0
            val position = if (dragging) dragValue.toLong() else handle.positionMs

            if (hasDuration) {
                Slider(
                    value = position.toFloat(),
                    valueRange = 0f..handle.durationMs.toFloat(),
                    onValueChange = {
                        dragging = true
                        dragValue = it
                    },
                    onValueChangeFinished = {
                        handle.onSeekTo(dragValue.toLong())
                        dragging = false
                    }
                )
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(fmt(position), color = Color.White, style = MaterialTheme.typography.labelMedium)
                    Text(fmt(handle.durationMs), color = Color.White, style = MaterialTheme.typography.labelMedium)
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                SkipButton("−30s") { handle.onSeekBy(-30_000) }

                Surface(
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(horizontal = 28.dp)
                ) {
                    IconButton(onClick = { handle.onTogglePlay() }, modifier = Modifier.size(64.dp)) {
                        Icon(
                            if (handle.playing) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                            contentDescription = if (handle.playing) "Pausar" else "Reproduzir",
                            tint = Color.White,
                            modifier = Modifier.size(36.dp)
                        )
                    }
                }

                SkipButton("+30s") { handle.onSeekBy(30_000) }
            }
        }
        }
    }
}

@Composable
private fun SkipButton(text: String, onClick: () -> Unit) {
    Surface(
        shape = CircleShape,
        color = Color(0x55FFFFFF),
        onClick = onClick
    ) {
        Text(
            text,
            color = Color.White,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
        )
    }
}

private fun fmt(ms: Long): String {
    val totalSec = (ms / 1000).coerceAtLeast(0)
    val h = totalSec / 3600
    val m = (totalSec % 3600) / 60
    val s = totalSec % 60
    fun p(n: Long) = if (n < 10) "0$n" else "$n"
    return if (h > 0) "$h:${p(m)}:${p(s)}" else "${p(m)}:${p(s)}"
}
