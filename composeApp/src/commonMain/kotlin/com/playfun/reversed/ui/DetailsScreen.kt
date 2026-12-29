package com.playfun.reversed.ui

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import com.playfun.reversed.data.DetailState

@Composable
fun DetailsScreen(
    detail: DetailState,
    onPlay: () -> Unit,
    onToggleFav: () -> Unit,
    onBack: () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(top = 28.dp)
    ) {
        // Voltar
        IconButton(onClick = onBack) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Voltar")
        }

        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            AsyncImage(
                model = detail.poster,
                contentDescription = detail.title,
                contentScale = ContentScale.Crop,
                modifier = Modifier.width(130.dp).aspectRatio(0.68f).clip(RoundedCornerShape(12.dp))
            )
            Column(modifier = Modifier.padding(start = 16.dp)) {
                Text(detail.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)

                // Linha de metadados
                val meta = buildList {
                    detail.year?.let { add(it) }
                    detail.genre?.let { add(it) }
                    detail.duration?.let { add(it) }
                }.joinToString("  •  ")
                if (meta.isNotEmpty()) {
                    Text(meta, style = MaterialTheme.typography.bodyMedium, color = Color.Gray,
                        modifier = Modifier.padding(top = 6.dp))
                }

                if (detail.rating.isNotBlank() && detail.rating != "0") {
                    Row(modifier = Modifier.padding(top = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFFC107),
                            modifier = Modifier.size(18.dp))
                        Text("  ${detail.rating}", style = MaterialTheme.typography.bodyMedium)
                    }
                }
            }
        }

        // Reproduzir (branco) + Minha lista
        Button(
            onClick = onPlay,
            colors = ButtonDefaults.buttonColors(containerColor = Color.White),
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 16.dp).height(52.dp)
        ) {
            Icon(Icons.Filled.PlayArrow, contentDescription = null, tint = Color.Black)
            Text("  Reproduzir", color = Color.Black, fontWeight = FontWeight.Bold)
        }
        OutlinedButton(
            onClick = onToggleFav,
            modifier = Modifier.fillMaxWidth().padding(start = 16.dp, end = 16.dp, top = 10.dp).height(48.dp)
        ) {
            Icon(
                if (detail.favorite) Icons.Filled.Check else Icons.Filled.Add,
                contentDescription = null
            )
            Text(if (detail.favorite) "  Na minha lista" else "  Minha lista")
        }

        // Sinopse
        Box(modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp)) {
            when {
                detail.loadingInfo -> Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(modifier = Modifier.size(18.dp))
                    Text("  Carregando informacoes...", color = Color.Gray)
                }
                detail.plot != null -> Text(detail.plot, style = MaterialTheme.typography.bodyMedium)
                else -> Text("Sem sinopse disponivel.", color = Color.Gray)
            }
        }
    }
}
