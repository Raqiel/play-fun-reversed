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
import com.playfun.reversed.ui.DetailsScreen
import com.playfun.reversed.ui.HomeScreen
import com.playfun.reversed.ui.LoginScreen
import com.playfun.reversed.ui.PlayerScreen

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE50914),
    secondary = Color(0xFFB0060F),
    background = Color(0xFF0B0B0F),
    surface = Color(0xFF15151C)
)

/** Item em reproducao. resumable=false para TV ao vivo (nao retoma). */
private data class PlayItem(
    val url: String,
    val title: String,
    val key: String,
    val resumable: Boolean
)

@Composable
fun App() {
    MaterialTheme(colorScheme = DarkColors) {
        Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
            val vm: AppViewModel = viewModel { AppViewModel() }
            val state by vm.state.collectAsState()

            var playing by remember { mutableStateOf<PlayItem?>(null) }

            val p = playing
            when {
                p != null -> PlayerScreen(
                    url = p.url,
                    title = p.title,
                    startPositionMs = if (p.resumable) vm.getPosition(p.key) else 0L,
                    onPositionChanged = { if (p.resumable) vm.savePosition(p.key, it) },
                    onBack = { playing = null }
                )

                state.detail != null -> DetailsScreen(
                    detail = state.detail!!,
                    onPlay = {
                        val d = state.detail!!
                        playing = PlayItem(d.playUrl, d.title, d.playKey, d.resumable)
                        vm.closeDetail()
                    },
                    onBack = vm::closeDetail
                )

                state.loggedIn -> HomeScreen(
                    state = state,
                    onTab = vm::selectTab,
                    onCategory = vm::selectCategory,
                    onQuery = vm::setQuery,
                    onLogout = vm::logout,
                    onPlayLive = { s ->
                        vm.liveUrl(s)?.let {
                            playing = PlayItem(it, s.name, "live_${s.streamId}", resumable = false)
                        }
                    },
                    onPlayVod = { s -> vm.openVodDetail(s) }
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
