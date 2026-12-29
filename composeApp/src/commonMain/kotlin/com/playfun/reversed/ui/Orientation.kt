package com.playfun.reversed.ui

import androidx.compose.runtime.Composable

/**
 * Trava a tela em paisagem enquanto este composable estiver na arvore (o player).
 * Ao sair, volta a orientacao anterior. No iOS e no-op (o AVPlayerViewController
 * ja gira sozinho em tela cheia).
 */
@Composable
expect fun ForceLandscape()
