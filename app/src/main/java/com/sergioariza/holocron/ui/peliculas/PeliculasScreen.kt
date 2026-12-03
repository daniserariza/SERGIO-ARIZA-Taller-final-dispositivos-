package com.sergioariza.holocron.ui.peliculas

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sergioariza.holocron.data.model.Pelicula
import com.sergioariza.holocron.ui.components.BarraSuperior
import com.sergioariza.holocron.ui.components.ErrorView
import com.sergioariza.holocron.ui.components.Etiqueta
import com.sergioariza.holocron.ui.components.LoadingView
import com.sergioariza.holocron.ui.theme.DegradadoEncabezado
import com.sergioariza.holocron.ui.theme.HolocronTema
import com.sergioariza.holocron.ui.theme.RojoOscuro

@Composable
fun PeliculasScreen(
    onVolver: () -> Unit,
    viewModel: PeliculasViewModel = viewModel(factory = PeliculasViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraSuperior(titulo = "Películas", subtitulo = "La saga ordenada por episodio", onVolver = onVolver)
        }
    ) { relleno ->
        val modificador = Modifier.padding(relleno)
        when (val estadoActual = estado) {
            PeliculasUiState.Loading -> LoadingView(modificador)
            is PeliculasUiState.Error -> ErrorView(estadoActual.mensaje, viewModel::reintentar, modificador)
            is PeliculasUiState.Success -> ListaPeliculas(estadoActual.peliculas, modificador)
        }
    }
}

// la lista ya llega ordenada por episodio desde el repositorio, aqui solo se dibuja
@Composable
fun ListaPeliculas(peliculas: List<Pelicula>, modifier: Modifier = Modifier) {
    LazyColumn(
        modifier = modifier,
        contentPadding = PaddingValues(20.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        items(peliculas, key = { it.id }) { pelicula ->
            TarjetaPelicula(pelicula)
        }
    }
}

@Composable
private fun TarjetaPelicula(pelicula: Pelicula) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // insignia con el numero de episodio
            Column(
                modifier = Modifier
                    .size(64.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DegradadoEncabezado),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.Center
            ) {
                Text(text = "EP", fontSize = 11.sp, fontWeight = FontWeight.SemiBold, color = RojoOscuro.copy(alpha = 0.7f))
                Text(text = "${pelicula.episodio}", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = RojoOscuro)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Text(
                    text = "Episodio ${pelicula.episodio} — ${pelicula.titulo}",
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Director: ${pelicula.director}",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Etiqueta(texto = "Estreno: ${pelicula.fechaEstreno}")
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF7F5)
@Composable
private fun ListaPeliculasPreview() {
    HolocronTema {
        ListaPeliculas(
            listOf(
                Pelicula(4, 1, "The Phantom Menace", "George Lucas", "1999-05-19"),
                Pelicula(1, 4, "A New Hope", "George Lucas", "1977-05-25")
            )
        )
    }
}
