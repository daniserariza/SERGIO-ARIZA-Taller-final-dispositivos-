package com.sergioariza.holocron.ui.home

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sergioariza.holocron.ui.theme.DegradadoEncabezado
import com.sergioariza.holocron.ui.theme.HolocronTema
import com.sergioariza.holocron.ui.theme.RojoOscuro
import com.sergioariza.holocron.ui.theme.RojoPastelClaro
import com.sergioariza.holocron.ui.theme.RojoProfundo

// pantalla inicial: no consume red, solo navega
@Composable
fun HomeScreen(onPersonajesClick: () -> Unit, onPeliculasClick: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        EncabezadoHome()
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 28.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Text(
                text = "¿Qué quieres explorar?",
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
            TarjetaMenu(
                letra = "P",
                titulo = "Personajes",
                descripcion = "Busca y conoce a los 82 personajes de la saga",
                onClick = onPersonajesClick
            )
            TarjetaMenu(
                letra = "F",
                titulo = "Películas",
                descripcion = "Las 6 películas ordenadas por episodio",
                onClick = onPeliculasClick
            )
        }
        Spacer(modifier = Modifier.weight(1f))
        Text(
            text = "Datos de SWAPI · The Star Wars API",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier
                .align(Alignment.CenterHorizontally)
                .padding(bottom = 32.dp)
        )
    }
}

@Composable
private fun EncabezadoHome() {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 36.dp, bottomEnd = 36.dp))
            .background(DegradadoEncabezado)
            .statusBarsPadding()
            .padding(horizontal = 24.dp, vertical = 40.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "ARCHIVO GALÁCTICO",
            style = MaterialTheme.typography.labelMedium,
            color = RojoOscuro.copy(alpha = 0.7f),
            letterSpacing = 2.sp
        )
        Text(
            text = "Holocrón\nGaláctico",
            style = MaterialTheme.typography.headlineLarge,
            color = RojoOscuro
        )
        Text(
            text = "Personajes, planetas y películas de Star Wars en un solo lugar.",
            style = MaterialTheme.typography.bodyLarge,
            color = RojoOscuro.copy(alpha = 0.8f)
        )
    }
}

// tarjeta grande que funciona como boton de navegacion
@Composable
private fun TarjetaMenu(letra: String, titulo: String, descripcion: String, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.large,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(56.dp)
                    .clip(RoundedCornerShape(18.dp))
                    .background(DegradadoEncabezado),
                contentAlignment = Alignment.Center
            ) {
                Text(text = letra, color = RojoOscuro, fontWeight = FontWeight.Bold, fontSize = 24.sp)
            }
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(2.dp)) {
                Text(text = titulo, style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onSurface)
                Text(text = descripcion, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(RojoPastelClaro),
                contentAlignment = Alignment.Center
            ) {
                Text(text = "›", color = RojoProfundo, fontWeight = FontWeight.Bold, fontSize = 22.sp)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
private fun HomeScreenPreview() {
    HolocronTema { HomeScreen(onPersonajesClick = {}, onPeliculasClick = {}) }
}
