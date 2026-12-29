package com.playfun.reversed.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.playfun.reversed.data.EpisodeUi
import com.playfun.reversed.data.SeriesDetailState

@Composable
fun SeriesDetailScreen(
    detail: SeriesDetailState,
    onSelectSeason: (String) -> Unit,
    onPlayEpisode: (EpisodeUi) -> Unit,
    onBack: () -> Unit
) {
    val episodes = detail.selectedSeason?.let { detail.episodesBySeason[it] }.orEmpty()

    LazyColumn(modifier = Modifier.fillMaxSize().padding(top = 28.dp)) {
        item {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
            }
        }

        item {
            Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
                AsyncImage(
                    model = detail.poster,
                    contentDescription = detail.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.width(120.dp).aspectRatio(0.68f).clip(RoundedCornerShape(12.dp))
                )
                Column(modifier = Modifier.padding(start = 16.dp)) {
                    Text(detail.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    if (!detail.plot.isNullOrBlank()) {
                        Text(
                            detail.plot,
                            style = MaterialTheme.typography.bodySmall,
                            color = Color.Gray,
                            maxLines = 6,
                            modifier = Modifier.padding(top = 8.dp)
                        )
                    }
                }
            }
        }

        if (detail.loading) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        // Seletor de temporada (se tiver mais de uma)
        if (detail.seasons.size > 1) {
            item {
                LazyRow(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 16.dp)
                ) {
                    items(detail.seasons) { s ->
                        FilterChip(
                            selected = detail.selectedSeason == s,
                            onClick = { onSelectSeason(s) },
                            label = { Text("Temporada $s") }
                        )
                    }
                }
            }
        }

        items(episodes) { ep ->
            Row(
                modifier = Modifier.fillMaxWidth().clickable { onPlayEpisode(ep) }
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = "Reproduzir", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(28.dp))
                Text(ep.label, color = Color.White, modifier = Modifier.padding(start = 12.dp))
            }
        }

        if (!detail.loading && episodes.isEmpty()) {
            item {
                Text("Nenhum episodio encontrado.", color = Color.Gray, modifier = Modifier.padding(16.dp))
            }
        }
    }
}
