package com.playfun.reversed.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Logout
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.playfun.reversed.data.HistoryItem
import com.playfun.reversed.data.LiveStream
import com.playfun.reversed.data.Tab
import com.playfun.reversed.data.UiState
import com.playfun.reversed.data.VodStream

@Composable
fun HomeScreen(
    state: UiState,
    onTab: (Tab) -> Unit,
    onCategory: (String?) -> Unit,
    onQuery: (String) -> Unit,
    onLogout: () -> Unit,
    onPlayLive: (LiveStream) -> Unit,
    onPlayVod: (VodStream) -> Unit,
    onOpenSeries: (com.playfun.reversed.data.SeriesStream) -> Unit,
    onPlayHistory: (HistoryItem) -> Unit
) {
    val q = state.query.trim()

    Column(modifier = Modifier.fillMaxSize().padding(top = 32.dp)) {
        // Barra superior
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Play Fun", color = MaterialTheme.colorScheme.primary, style = MaterialTheme.typography.titleLarge)
            Box(Modifier.weight(1f))
            IconButton(onClick = onLogout) {
                Icon(Icons.Filled.Logout, contentDescription = "Sair")
            }
        }

        // Busca
        OutlinedTextField(
            value = state.query,
            onValueChange = onQuery,
            singleLine = true,
            leadingIcon = { Icon(Icons.Filled.Search, contentDescription = null) },
            trailingIcon = {
                if (state.query.isNotEmpty()) {
                    IconButton(onClick = { onQuery("") }) {
                        Icon(Icons.Filled.Close, contentDescription = "Limpar")
                    }
                }
            },
            placeholder = { Text("Pesquisar...") },
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 4.dp)
        )

        // Abas
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 12.dp, vertical = 8.dp)) {
            TabButton("Inicio", state.tab == Tab.HOME) { onTab(Tab.HOME) }
            TabButton("Filmes", state.tab == Tab.VOD) { onTab(Tab.VOD) }
            TabButton("Series", state.tab == Tab.SERIES) { onTab(Tab.SERIES) }
            TabButton("Ao Vivo", state.tab == Tab.LIVE) { onTab(Tab.LIVE) }
        }

        val homeFeed = state.tab == Tab.HOME && q.isEmpty()

        // Categorias (escondidas na busca e na tela inicial)
        if (q.isEmpty() && state.tab != Tab.HOME) {
            LazyRow(
                modifier = Modifier.fillMaxWidth().padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
            ) {
                items(state.categories) { cat ->
                    FilterChip(
                        selected = state.selectedCategory == cat.categoryId,
                        onClick = { onCategory(cat.categoryId) },
                        label = { Text(cat.categoryName, maxLines = 1) }
                    )
                }
            }
        }

        if (state.error != null) {
            Text(state.error, color = Color(0xFFFF6B6B), modifier = Modifier.padding(16.dp))
        }

        if (q.isNotEmpty() && state.searching) {
            Text("Carregando catalogo...", color = Color.Gray, modifier = Modifier.padding(horizontal = 16.dp, vertical = 4.dp))
        }

        if (homeFeed) {
            // Tela inicial estilo Netflix: destaque + trilhos.
            StartScreen(
                hero = state.hero,
                shelves = state.homeShelves,
                history = state.history,
                favorites = state.favorites,
                loading = state.homeLoading,
                onOpenVod = onPlayVod,
                onPlaySaved = onPlayHistory
            )
        } else {
            // Grade de itens (busca ou navegacao por categoria)
            LazyVerticalGrid(
                columns = GridCells.Adaptive(minSize = 110.dp),
                modifier = Modifier.fillMaxSize(),
                contentPadding = androidx.compose.foundation.layout.PaddingValues(12.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val searching = q.isNotEmpty()
                when (state.tab) {
                    // Na tela inicial so se cai aqui quando esta buscando (filmes).
                    Tab.HOME, Tab.VOD -> {
                        val base = if (searching) state.allVod else state.vod
                        items(base.filter { !searching || it.name.contains(q, ignoreCase = true) }) {
                            PosterCard(it.name, it.streamIcon) { onPlayVod(it) }
                        }
                    }

                    Tab.LIVE -> {
                        val base = if (searching) state.allLive else state.live
                        items(base.filter { !searching || it.name.contains(q, ignoreCase = true) }) {
                            PosterCard(it.name, it.streamIcon, square = true) { onPlayLive(it) }
                        }
                    }

                    Tab.SERIES -> {
                        val base = if (searching) state.allSeries else state.series
                        items(base.filter { !searching || it.name.contains(q, ignoreCase = true) }) {
                            PosterCard(it.name, it.cover) { onOpenSeries(it) }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun TabButton(text: String, selected: Boolean, onClick: () -> Unit) {
    val color = if (selected) MaterialTheme.colorScheme.primary else Color.Gray
    Text(
        text = text,
        color = color,
        style = MaterialTheme.typography.titleMedium,
        modifier = Modifier.padding(end = 20.dp).clickable(onClick = onClick)
    )
}

@Composable
private fun PosterCard(title: String, image: String?, square: Boolean = false, onClick: () -> Unit) {
    Column(modifier = Modifier.clickable(onClick = onClick)) {
        AsyncImage(
            model = image,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier
                .fillMaxWidth()
                .aspectRatio(if (square) 1f else 0.68f)
                .clip(RoundedCornerShape(10.dp))
        )
        Text(
            title,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp).height(34.dp)
        )
    }
}
