package com.sergioariza.holocron.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.sergioariza.holocron.ui.theme.DegradadoEncabezado
import com.sergioariza.holocron.ui.theme.RojoOscuro

// encabezado con degradado rojo pastel y esquinas inferiores redondeadas
// si recibe onVolver muestra el boton "Volver"
@Composable
fun BarraSuperior(titulo: String, subtitulo: String? = null, onVolver: (() -> Unit)? = null) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(bottomStart = 28.dp, bottomEnd = 28.dp))
            .background(DegradadoEncabezado)
            .statusBarsPadding()
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        if (onVolver != null) {
            Row(
                modifier = Modifier
                    .clip(CircleShape)
                    .background(Color.White.copy(alpha = 0.55f))
                    .clickable(onClick = onVolver)
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(text = "‹  Volver", style = MaterialTheme.typography.labelLarge, color = RojoOscuro)
            }
        }
        Text(text = titulo, style = MaterialTheme.typography.headlineMedium, color = RojoOscuro)
        if (subtitulo != null) {
            Text(
                text = subtitulo,
                style = MaterialTheme.typography.bodyMedium,
                color = RojoOscuro.copy(alpha = 0.75f)
            )
        }
    }
}
