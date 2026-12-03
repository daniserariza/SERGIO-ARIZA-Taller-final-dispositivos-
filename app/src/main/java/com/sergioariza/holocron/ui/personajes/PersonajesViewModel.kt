package com.sergioariza.holocron.ui.personajes

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.sergioariza.holocron.HolocronApp
import com.sergioariza.holocron.data.repository.StarWarsDataSource
import com.sergioariza.holocron.ui.aMensajeUsuario
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class PersonajesViewModel(private val repository: StarWarsDataSource) : ViewModel() {

    // el estado solo se modifica aqui adentro; la vista recibe una version de solo lectura
    private val _uiState = MutableStateFlow<PersonajesUiState>(PersonajesUiState.Loading)
    val uiState: StateFlow<PersonajesUiState> = _uiState.asStateFlow()

    private var paginaActual = 1

    // texto de la ultima busqueda; vacio significa que se esta viendo la lista paginada
    private var ultimaConsulta = ""

    // coroutine en curso de lista o busqueda, se cancela si empieza otra operacion
    private var trabajoActual: Job? = null

    init {
        cargarPrimeraPagina()
    }

    fun cargarMas() {
        val estado = _uiState.value
        // solo pagina si hay lista, quedan paginas y no hay otra carga en curso
        if (estado !is PersonajesUiState.Success || !estado.hayMas || estado.cargandoMas) return

        _uiState.value = estado.copy(cargandoMas = true, errorPaginacion = null)
        val paginaSiguiente = paginaActual + 1

        trabajoActual = viewModelScope.launch {
            repository.obtenerPersonajes(paginaSiguiente).fold(
                onSuccess = { pagina ->
                    paginaActual = paginaSiguiente
                    _uiState.value = estado.copy(
                        // se concatena a la lista actual; distinctBy evita ids repetidos
                        personajes = (estado.personajes + pagina.personajes).distinctBy { it.id },
                        hayMas = pagina.hayMas,
                        cargandoMas = false,
                        errorPaginacion = null
                    )
                },
                onFailure = { error ->
                    // se conserva la lista que ya estaba cargada y solo se avisa del fallo
                    _uiState.value = estado.copy(
                        cargandoMas = false,
                        errorPaginacion = error.aMensajeUsuario()
                    )
                }
            )
        }
    }

    fun buscar(texto: String) {
        val consulta = texto.trim()
        ultimaConsulta = consulta
        if (consulta.isBlank()) {
            cargarPrimeraPagina()
        } else {
            ejecutarBusqueda(consulta)
        }
    }

    // repite la ultima operacion de pantalla completa que fallo: lista o busqueda
    fun reintentar() {
        if (ultimaConsulta.isBlank()) {
            cargarPrimeraPagina()
        } else {
            ejecutarBusqueda(ultimaConsulta)
        }
    }

    private fun cargarPrimeraPagina() {
        trabajoActual?.cancel()
        trabajoActual = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            paginaActual = 1
            _uiState.value = repository.obtenerPersonajes(paginaActual).fold(
                onSuccess = { PersonajesUiState.Success(it.personajes, it.hayMas) },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    private fun ejecutarBusqueda(consulta: String) {
        trabajoActual?.cancel()
        trabajoActual = viewModelScope.launch {
            _uiState.value = PersonajesUiState.Loading
            _uiState.value = repository.buscarPersonajes(consulta).fold(
                onSuccess = { personajes ->
                    if (personajes.isEmpty()) {
                        PersonajesUiState.Empty(consulta)
                    } else {
                        PersonajesUiState.Success(personajes, hayMas = false)
                    }
                },
                onFailure = { PersonajesUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    companion object {
        // le explica a android como construir este viewmodel con su repositorio
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                PersonajesViewModel(app.container.repository)
            }
        }
    }
}
