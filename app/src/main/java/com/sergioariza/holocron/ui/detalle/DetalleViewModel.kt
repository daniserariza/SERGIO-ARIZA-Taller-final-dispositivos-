package com.sergioariza.holocron.ui.detalle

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

class DetalleViewModel(private val repository: StarWarsDataSource) : ViewModel() {

    private val _uiState = MutableStateFlow<DetalleUiState>(DetalleUiState.Loading)
    val uiState: StateFlow<DetalleUiState> = _uiState.asStateFlow()

    // id que ya se cargo o se esta cargando
    private var idCargado: Int? = null
    private var trabajoActual: Job? = null

    // la pantalla lo llama desde LaunchedEffect(id); al rotar se vuelve a llamar,
    // pero como el viewmodel sobrevive y el id es el mismo, la llamada se ignora
    fun cargar(id: Int) {
        if (id == idCargado) return
        idCargado = id
        solicitarDetalle(id)
    }

    // fuerza la recarga del ultimo id
    fun reintentar() {
        idCargado?.let { solicitarDetalle(it) }
    }

    private fun solicitarDetalle(id: Int) {
        trabajoActual?.cancel()
        trabajoActual = viewModelScope.launch {
            _uiState.value = DetalleUiState.Loading
            _uiState.value = repository.obtenerDetalle(id).fold(
                onSuccess = { DetalleUiState.Success(it) },
                onFailure = { DetalleUiState.Error(it.aMensajeUsuario()) }
            )
        }
    }

    companion object {
        val Factory: ViewModelProvider.Factory = viewModelFactory {
            initializer {
                val app = this[ViewModelProvider.AndroidViewModelFactory.APPLICATION_KEY] as HolocronApp
                DetalleViewModel(app.container.repository)
            }
        }
    }
}
