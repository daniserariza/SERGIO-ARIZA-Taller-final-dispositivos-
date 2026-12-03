package com.sergioariza.holocron.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.sergioariza.holocron.ui.theme.HolocronTema
import com.sergioariza.holocron.ui.theme.RojoPastel
import com.sergioariza.holocron.ui.theme.RojoPastelClaro

// componentes de estado que reutilizan todas las pantallas

@Composable
fun LoadingView(modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CircularProgressIndicator(
            modifier = Modifier.size(48.dp),
            color = RojoPastel,
            trackColor = RojoPastelClaro,
            strokeWidth = 5.dp
        )
        Text(
            text = "Consultando el Holocrón...",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
fun ErrorView(mensaje: String, onReintentar: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CirculoSimbolo("!")
        Text(
            text = "Algo salió mal",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
        BotonPrincipal(texto = "Reintentar", onClick = onReintentar)
    }
}

@Composable
fun EmptyView(mensaje: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(32.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        CirculoSimbolo("?")
        Text(
            text = "Sin resultados",
            style = MaterialTheme.typography.titleLarge,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            text = mensaje,
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            textAlign = TextAlign.Center
        )
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF7F5)
@Composable
private fun LoadingViewPreview() {
    HolocronTema { LoadingView() }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF7F5)
@Composable
private fun ErrorViewPreview() {
    HolocronTema {
        ErrorView(mensaje = "Sin conexión. Revisa tu internet e inténtalo de nuevo.", onReintentar = {})
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF7F5)
@Composable
private fun EmptyViewPreview() {
    HolocronTema { EmptyView(mensaje = "Ningún registro del Holocrón coincide con «xyz»") }
}
