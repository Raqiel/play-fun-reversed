package com.playfun.reversed

import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.viewmodel.compose.viewModel
import com.playfun.reversed.data.AppViewModel
import com.playfun.reversed.ui.HomeScreen
import com.playfun.reversed.ui.LoginScreen
import com.playfun.reversed.ui.PlayerScreen

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE50914),
    secondary = Color(0xFFB0060F),
    background = Color(0xFF0B0B0F),
    surface = Color(0xFF15151C)
)

@Composable
fun App() {
    MaterialTheme(colorScheme = DarkColors) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val vm: AppViewModel = viewModel { AppViewModel() }
            val state by vm.state.collectAsState()

            var playingUrl by remember { mutableStateOf<String?>(null) }
            var playingTitle by remember { mutableStateOf("") }

            val url = playingUrl
            when {
                url != null -> PlayerScreen(
                    url = url,
                    title = playingTitle,
                    onBack = { playingUrl = null }
                )

                state.loggedIn -> HomeScreen(
                    state = state,
                    onTab = vm::selectTab,
                    onCategory = vm::selectCategory,
                    onLogout = vm::logout,
                    onPlayLive = { s ->
                        vm.liveUrl(s)?.let { playingUrl = it; playingTitle = s.name }
                    },
                    onPlayVod = { s ->
                        vm.movieUrl(s)?.let { playingUrl = it; playingTitle = s.name }
                    }
                )

                else -> LoginScreen(
                    loading = state.loading,
                    error = state.error,
                    onLogin = vm::login
                )
            }
        }
    }
}
