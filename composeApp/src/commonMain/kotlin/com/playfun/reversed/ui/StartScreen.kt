package com.playfun.reversed.ui

import androidx.compose.foundation.clickable
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil3.compose.AsyncImage
import com.playfun.reversed.data.HistoryItem
import com.playfun.reversed.data.Shelf
import com.playfun.reversed.data.VodStream

@Composable
fun StartScreen(
    hero: VodStream?,
    shelves: List<Shelf>,
    history: List<HistoryItem>,
    favorites: List<HistoryItem>,
    loading: Boolean,
    onOpenVod: (VodStream) -> Unit,
    onPlaySaved: (HistoryItem) -> Unit
) {
    if (loading && shelves.isEmpty()) {
        Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
        }
        return
    }

    LazyColumn(modifier = Modifier.fillMaxSize()) {
        if (hero != null) {
            item { HeroBanner(hero, onOpenVod) }
        }

        if (history.isNotEmpty()) {
            item { SavedRow("Continuar de onde parou", history, onPlaySaved) }
        }
        if (favorites.isNotEmpty()) {
            item { SavedRow("Minha lista", favorites, onPlaySaved) }
        }

        items(shelves) { shelf ->
            VodRow(shelf.title, shelf.items, onOpenVod)
        }

        item { Box(Modifier.height(24.dp)) }
    }
}

@Composable
private fun HeroBanner(hero: VodStream, onOpen: (VodStream) -> Unit) {
    Box(modifier = Modifier.fillMaxWidth().height(460.dp)) {
        AsyncImage(
            model = hero.streamIcon,
            contentDescription = hero.name,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        // Degrade preto embaixo pra leitura
        Box(
            modifier = Modifier.fillMaxSize().background(
                Brush.verticalGradient(
                    0.45f to Color.Transparent,
                    1f to Color(0xFF0B0B0F)
                )
            )
        )
        Column(
            modifier = Modifier.align(Alignment.BottomCenter).fillMaxWidth().padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                hero.name,
                color = Color.White,
                style = MaterialTheme.typography.headlineSmall,
                fontWeight = FontWeight.Bold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            Button(
                onClick = { onOpen(hero) },
                colors = ButtonDefaults.buttonColors(containerColor = Color.White),
                modifier = Modifier.padding(top = 12.dp)
            ) {
                Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.Black)
                Text("Assistir", color = Color.Black, fontWeight = FontWeight.Bold, modifier = Modifier.padding(start = 6.dp))
            }
        }
    }
}

@Composable
private fun VodRow(title: String, items: List<VodStream>, onOpen: (VodStream) -> Unit) {
    Column(modifier = Modifier.padding(top = 14.dp)) {
        Text(
            title,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
        ) {
            items(items) { v -> Poster(v.name, v.streamIcon) { onOpen(v) } }
        }
    }
}

@Composable
private fun SavedRow(title: String, items: List<HistoryItem>, onPlay: (HistoryItem) -> Unit) {
    Column(modifier = Modifier.padding(top = 14.dp)) {
        Text(
            title,
            color = Color.White,
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 12.dp, bottom = 8.dp)
        )
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            contentPadding = androidx.compose.foundation.layout.PaddingValues(horizontal = 12.dp)
        ) {
            items(items) { h -> Poster(h.title, h.poster) { onPlay(h) } }
        }
    }
}

@Composable
private fun Poster(title: String, image: String?, onClick: () -> Unit) {
    Column(modifier = Modifier.width(118.dp).clickable(onClick = onClick)) {
        AsyncImage(
            model = image,
            contentDescription = title,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxWidth().aspectRatio(0.68f).clip(RoundedCornerShape(10.dp))
        )
        Text(
            title,
            color = Color.White,
            style = MaterialTheme.typography.bodySmall,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}
