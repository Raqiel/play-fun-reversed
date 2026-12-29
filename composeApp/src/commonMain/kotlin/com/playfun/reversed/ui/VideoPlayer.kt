package com.playfun.reversed.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/**
 * Player nativo de cada plataforma.
 * - startPositionMs: onde comecar (retomar de onde parou); 0 = do inicio.
 * - onPositionChanged: chamado periodicamente e ao sair, com a posicao atual em ms.
 */
@Composable
expect fun VideoPlayer(
    url: String,
    startPositionMs: Long,
    onPositionChanged: (Long) -> Unit,
    modifier: Modifier
)
