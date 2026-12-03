package com.sergioariza.holocron.ui.detalle

import com.sergioariza.holocron.data.model.DetallePersonaje

sealed interface DetalleUiState {
    data object Loading : DetalleUiState
    data class Success(val detalle: DetallePersonaje) : DetalleUiState
    data class Error(val mensaje: String) : DetalleUiState
}
