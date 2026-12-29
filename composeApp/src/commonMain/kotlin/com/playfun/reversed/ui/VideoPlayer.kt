package com.playfun.reversed.ui

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier

/** Player nativo de cada plataforma, exposto como um unico Composable. */
@Composable
expect fun VideoPlayer(url: String, modifier: Modifier)
