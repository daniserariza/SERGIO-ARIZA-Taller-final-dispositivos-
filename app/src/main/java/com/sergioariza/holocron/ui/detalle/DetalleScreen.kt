package com.sergioariza.holocron.ui.detalle

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sergioariza.holocron.data.model.DetallePersonaje
import com.sergioariza.holocron.ui.components.AvatarInicial
import com.sergioariza.holocron.ui.components.BarraSuperior
import com.sergioariza.holocron.ui.components.ErrorView
import com.sergioariza.holocron.ui.components.Etiqueta
import com.sergioariza.holocron.ui.components.LoadingView
import com.sergioariza.holocron.ui.components.formatearAltura
import com.sergioariza.holocron.ui.components.formatearMasa
import com.sergioariza.holocron.ui.components.formatearTexto
import com.sergioariza.holocron.ui.components.traducirGenero
import com.sergioariza.holocron.ui.theme.HolocronTema
import com.sergioariza.holocron.ui.theme.RojoPastelClaro
import com.sergioariza.holocron.ui.theme.RojoProfundo

@Composable
fun DetalleScreen(
    id: Int,
    onVolver: () -> Unit,
    viewModel: DetalleViewModel = viewModel(factory = DetalleViewModel.Factory)
) {
    // se ejecuta al entrar y otra vez si se rota; el viewmodel ignora el id repetido
    LaunchedEffect(id) {
        viewModel.cargar(id)
    }
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = { BarraSuperior(titulo = "Detalle", subtitulo = "Ficha del personaje", onVolver = onVolver) }
    ) { relleno ->
        val modificador = Modifier.padding(relleno)
        when (val estadoActual = estado) {
            DetalleUiState.Loading -> LoadingView(modificador)
            is DetalleUiState.Error -> ErrorView(estadoActual.mensaje, viewModel::reintentar, modificador)
            is DetalleUiState.Success -> ContenidoDetalle(estadoActual.detalle, modificador)
        }
    }
}

@Composable
fun ContenidoDetalle(detalle: DetallePersonaje, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(20.dp),
        verticalArrangement = Arrangement.spacedBy(20.dp)
    ) {
        // cabecera con avatar, nombre y genero
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            AvatarInicial(nombre = detalle.nombre, tamano = 88.dp)
            Text(
                text = detalle.nombre,
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onBackground,
                textAlign = TextAlign.Center
            )
            Etiqueta(texto = traducirGenero(detalle.genero))
        }

        // tres datos principales en recuadros
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            RecuadroDato("Altura", formatearAltura(detalle.alturaCm), Modifier.weight(1f))
            RecuadroDato("Peso", formatearMasa(detalle.masaKg), Modifier.weight(1f))
            RecuadroDato("Nacimiento", formatearTexto(detalle.anioNacimiento), Modifier.weight(1f))
        }

        TarjetaSeccion(titulo = "Planeta natal") {
            Text(
                text = formatearTexto(detalle.planetaNatal),
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        TarjetaSeccion(titulo = "Películas (${detalle.peliculas.size})") {
            detalle.peliculas.forEachIndexed { indice, titulo ->
                if (indice > 0) HorizontalDivider(modifier = Modifier.padding(vertical = 10.dp), color = RojoPastelClaro)
                FilaPelicula(numero = indice + 1, titulo = titulo)
            }
        }
    }
}

@Composable
private fun RecuadroDato(etiqueta: String, valor: String, modifier: Modifier = Modifier) {
    Card(
        modifier = modifier,
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 16.dp, horizontal = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Text(
                text = valor,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.SemiBold,
                color = RojoProfundo,
                textAlign = TextAlign.Center
            )
            Text(
                text = etiqueta,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun TarjetaSeccion(titulo: String, contenido: @Composable () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(text = titulo, style = MaterialTheme.typography.labelLarge, color = RojoProfundo)
            contenido()
        }
    }
}

@Composable
private fun FilaPelicula(numero: Int, titulo: String) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(
            modifier = Modifier
                .size(30.dp)
                .clip(CircleShape)
                .background(RojoPastelClaro),
            contentAlignment = Alignment.Center
        ) {
            Text(text = "$numero", style = MaterialTheme.typography.labelMedium, color = RojoProfundo)
        }
        Text(text = titulo, style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.onSurface)
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF7F5)
@Composable
private fun ContenidoDetallePreview() {
    HolocronTema {
        ContenidoDetalle(
            DetallePersonaje(
                id = 1,
                nombre = "Luke Skywalker",
                alturaCm = 172,
                masaKg = 77.0,
                anioNacimiento = "19BBY",
                genero = "male",
                planetaNatal = "Tatooine",
                peliculas = listOf("A New Hope", "The Empire Strikes Back")
            )
        )
    }
}
