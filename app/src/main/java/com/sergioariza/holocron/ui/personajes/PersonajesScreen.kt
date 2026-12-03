package com.sergioariza.holocron.ui.personajes

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.sergioariza.holocron.data.model.Personaje
import com.sergioariza.holocron.ui.components.AvatarInicial
import com.sergioariza.holocron.ui.components.BarraSuperior
import com.sergioariza.holocron.ui.components.BotonPrincipal
import com.sergioariza.holocron.ui.components.BotonSecundario
import com.sergioariza.holocron.ui.components.EmptyView
import com.sergioariza.holocron.ui.components.ErrorView
import com.sergioariza.holocron.ui.components.Etiqueta
import com.sergioariza.holocron.ui.components.LoadingView
import com.sergioariza.holocron.ui.components.traducirGenero
import com.sergioariza.holocron.ui.theme.HolocronTema
import com.sergioariza.holocron.ui.theme.RojoPastel
import com.sergioariza.holocron.ui.theme.RojoPastelClaro
import com.sergioariza.holocron.ui.theme.RojoProfundo

// pantalla con estado: obtiene el viewmodel y le pasa los eventos
@Composable
fun PersonajesScreen(
    onPersonajeClick: (Int) -> Unit,
    onVolver: () -> Unit,
    viewModel: PersonajesViewModel = viewModel(factory = PersonajesViewModel.Factory)
) {
    val estado by viewModel.uiState.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            BarraSuperior(
                titulo = "Personajes",
                subtitulo = "Explora los registros de la galaxia",
                onVolver = onVolver
            )
        }
    ) { relleno ->
        ContenidoPersonajes(
            estado = estado,
            onBuscar = viewModel::buscar,
            onCargarMas = viewModel::cargarMas,
            onReintentar = viewModel::reintentar,
            onPersonajeClick = onPersonajeClick,
            modifier = Modifier.padding(relleno)
        )
    }
}

// pantalla sin estado: solo dibuja lo que recibe y reporta eventos hacia arriba
@Composable
fun ContenidoPersonajes(
    estado: PersonajesUiState,
    onBuscar: (String) -> Unit,
    onCargarMas: () -> Unit,
    onReintentar: () -> Unit,
    onPersonajeClick: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // el texto escrito es estado del elemento de ui; la busqueda la ejecuta el viewmodel
    var textoBusqueda by rememberSaveable { mutableStateOf("") }
    val teclado = LocalSoftwareKeyboardController.current

    Column(modifier = modifier.fillMaxSize()) {
        BarraBusqueda(
            texto = textoBusqueda,
            onTextoChange = { textoBusqueda = it },
            onBuscar = {
                // se oculta el teclado para que se vean los resultados
                teclado?.hide()
                onBuscar(textoBusqueda)
            }
        )
        Box(modifier = Modifier.weight(1f)) {
            when (estado) {
                PersonajesUiState.Loading -> LoadingView()
                is PersonajesUiState.Error -> ErrorView(estado.mensaje, onReintentar)
                is PersonajesUiState.Empty -> EmptyView(
                    "Ningún registro del Holocrón coincide con «${estado.consulta}»"
                )
                is PersonajesUiState.Success -> ListaPersonajes(
                    estado = estado,
                    onCargarMas = onCargarMas,
                    onPersonajeClick = onPersonajeClick
                )
            }
        }
    }
}

@Composable
private fun BarraBusqueda(
    texto: String,
    onTextoChange: (String) -> Unit,
    onBuscar: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(start = 20.dp, end = 20.dp, top = 20.dp, bottom = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        OutlinedTextField(
            value = texto,
            onValueChange = onTextoChange,
            placeholder = { Text("Buscar por nombre") },
            singleLine = true,
            textStyle = MaterialTheme.typography.bodyLarge,
            shape = CircleShape,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onBuscar() }),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = RojoPastel,
                unfocusedBorderColor = RojoPastelClaro,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
                cursorColor = RojoProfundo
            ),
            modifier = Modifier.weight(1f)
        )
        BotonPrincipal(texto = "Buscar", onClick = onBuscar)
    }
}

@Composable
private fun ListaPersonajes(
    estado: PersonajesUiState.Success,
    onCargarMas: () -> Unit,
    onPersonajeClick: (Int) -> Unit
) {
    LazyColumn(
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "${estado.personajes.size} registros cargados",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        // la key es el id real del personaje (sacado de la url), nunca la posicion
        items(estado.personajes, key = { it.id }) { personaje ->
            FilaPersonaje(personaje = personaje, onClick = { onPersonajeClick(personaje.id) })
        }
        item {
            PiePaginacion(estado = estado, onCargarMas = onCargarMas)
        }
    }
}

@Composable
private fun FilaPersonaje(personaje: Personaje, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick),
        shape = MaterialTheme.shapes.medium,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            AvatarInicial(nombre = personaje.nombre)
            Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = personaje.nombre,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Etiqueta(texto = traducirGenero(personaje.genero))
            }
            Text(text = "›", color = RojoProfundo, fontWeight = FontWeight.Bold, fontSize = 26.sp)
        }
    }
}

// final de la lista: boton cargar mas, indicador de carga o error de paginacion
@Composable
private fun PiePaginacion(estado: PersonajesUiState.Success, onCargarMas: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        when {
            estado.cargandoMas -> CircularProgressIndicator(
                modifier = Modifier.size(32.dp),
                color = RojoPastel,
                trackColor = RojoPastelClaro
            )
            estado.errorPaginacion != null -> {
                Text(
                    text = estado.errorPaginacion,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.error,
                    textAlign = TextAlign.Center
                )
                BotonSecundario(texto = "Reintentar cargar más", onClick = onCargarMas)
            }
            estado.hayMas -> BotonPrincipal(
                texto = "Cargar más",
                onClick = onCargarMas,
                modifier = Modifier.fillMaxWidth()
            )
            else -> Text(
                text = "No hay más registros",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFF7F5)
@Composable
private fun ContenidoPersonajesPreview() {
    HolocronTema {
        ContenidoPersonajes(
            estado = PersonajesUiState.Success(
                personajes = listOf(
                    Personaje(1, "Luke Skywalker", "male"),
                    Personaje(5, "Leia Organa", "female")
                ),
                hayMas = true
            ),
            onBuscar = {},
            onCargarMas = {},
            onReintentar = {},
            onPersonajeClick = {}
        )
    }
}
