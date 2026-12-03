package com.sergioariza.holocron.ui.personajes

import com.sergioariza.holocron.data.model.Personaje

// todo lo que puede mostrar la pantalla de personajes
// como es sealed, la pantalla esta siempre en uno solo de estos estados
sealed interface PersonajesUiState {
    data object Loading : PersonajesUiState

    data class Success(
        val personajes: List<Personaje>,
        val hayMas: Boolean,
        val cargandoMas: Boolean = false,
        val errorPaginacion: String? = null
    ) : PersonajesUiState

    data class Empty(val consulta: String) : PersonajesUiState

    data class Error(val mensaje: String) : PersonajesUiState
}
