package com.sergioariza.holocron.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.sergioariza.holocron.ui.theme.DegradadoEncabezado
import com.sergioariza.holocron.ui.theme.RojoOscuro
import com.sergioariza.holocron.ui.theme.RojoPastel
import com.sergioariza.holocron.ui.theme.RojoPastelClaro
import com.sergioariza.holocron.ui.theme.RojoProfundo

// boton principal: forma de pildora, fondo rojo pastel y sombra suave
@Composable
fun BotonPrincipal(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    Button(
        onClick = onClick,
        modifier = modifier
            .height(52.dp)
            .shadow(elevation = 6.dp, shape = CircleShape, spotColor = RojoPastel),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = RojoPastel, contentColor = RojoOscuro)
    ) {
        Text(text = texto, style = MaterialTheme.typography.labelLarge)
    }
}

// boton secundario: solo borde, para acciones menos importantes
@Composable
fun BotonSecundario(texto: String, onClick: () -> Unit, modifier: Modifier = Modifier) {
    OutlinedButton(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = CircleShape,
        colors = ButtonDefaults.outlinedButtonColors(contentColor = RojoProfundo)
    ) {
        Text(text = texto, style = MaterialTheme.typography.labelLarge)
    }
}

// circulo con la inicial del nombre, sirve como imagen del personaje
@Composable
fun AvatarInicial(nombre: String, tamano: Dp = 48.dp, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(tamano)
            .clip(CircleShape)
            .background(DegradadoEncabezado),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = nombre.firstOrNull()?.uppercase() ?: "?",
            color = RojoOscuro,
            fontWeight = FontWeight.Bold,
            fontSize = (tamano.value * 0.42f).sp
        )
    }
}

// etiqueta pequena con fondo rojo claro, por ejemplo para el genero
@Composable
fun Etiqueta(texto: String, modifier: Modifier = Modifier) {
    Text(
        text = texto,
        style = MaterialTheme.typography.labelMedium,
        color = RojoProfundo,
        modifier = modifier
            .clip(RoundedCornerShape(50))
            .background(RojoPastelClaro)
            .padding(horizontal = 12.dp, vertical = 4.dp)
    )
}

// circulo con un simbolo, se usa en los estados de error y vacio
@Composable
fun CirculoSimbolo(simbolo: String, modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .size(72.dp)
            .clip(CircleShape)
            .background(RojoPastelClaro),
        contentAlignment = Alignment.Center
    ) {
        Text(text = simbolo, color = RojoProfundo, fontWeight = FontWeight.Bold, fontSize = 32.sp)
    }
}

