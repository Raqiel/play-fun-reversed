package com.playfun.reversed.ui

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier

/**
 * Controle compartilhado do player: o overlay (Compose) le o estado e chama as
 * acoes; cada plataforma (ExoPlayer / AVPlayer) preenche as acoes e atualiza o estado.
 */
class PlayerHandle {
    var playing by mutableStateOf(true)
    var positionMs by mutableStateOf(0L)
    var durationMs by mutableStateOf(0L)

    // Preenchidos pela implementacao nativa:
    var onTogglePlay: () -> Unit = {}
    var onSeekBy: (Long) -> Unit = {}
    var onSeekTo: (Long) -> Unit = {}
}

/**
 * Superficie de video nativa de cada plataforma (sem controles do sistema;
 * os controles sao desenhados por cima em Compose, usando o PlayerHandle).
 * - startPositionMs: onde comecar (retomar); 0 = do inicio.
 * - onPositionChanged: chamado periodicamente e ao sair, com a posicao atual em ms.
 */
@Composable
expect fun VideoPlayer(
    url: String,
    startPositionMs: Long,
    handle: PlayerHandle,
    onPositionChanged: (Long) -> Unit,
    modifier: Modifier
)
