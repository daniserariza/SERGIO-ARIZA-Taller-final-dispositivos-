package com.sergioariza.holocron.ui.personajes

import com.sergioariza.holocron.data.model.Personaje
import com.sergioariza.holocron.fake.FakeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import java.io.IOException

// pruebas del viewmodel con un repositorio falso (bonus opcion c)
@OptIn(ExperimentalCoroutinesApi::class)
class PersonajesViewModelTest {

    private lateinit var repositorioFalso: FakeRepository

    @Before
    fun preparar() {
        // viewModelScope usa Dispatchers.Main, que en la jvm se reemplaza por uno de prueba
        Dispatchers.setMain(UnconfinedTestDispatcher())
        repositorioFalso = FakeRepository()
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    @Test
    fun alIniciar_emiteSuccessConLaPrimeraPagina() {
        val viewModel = PersonajesViewModel(repositorioFalso)
        val estado = viewModel.uiState.value
        assertTrue(estado is PersonajesUiState.Success)
        estado as PersonajesUiState.Success
        assertEquals(10, estado.personajes.size)
        assertTrue(estado.hayMas)
    }

    @Test
    fun busquedaSinResultados_emiteEmptyConLaConsulta() {
        val viewModel = PersonajesViewModel(repositorioFalso)
        repositorioFalso.resultadosBusqueda = emptyList()
        viewModel.buscar("  xyz  ")
        assertEquals(PersonajesUiState.Empty("xyz"), viewModel.uiState.value)
    }

    @Test
    fun sinInternet_emiteErrorConMensajeAmigable() {
        repositorioFalso.errorEnLista = IOException("sin red")
        val viewModel = PersonajesViewModel(repositorioFalso)
        assertEquals(
            PersonajesUiState.Error("Sin conexión. Revisa tu internet e inténtalo de nuevo."),
            viewModel.uiState.value
        )
    }

    @Test
    fun reintentar_despuesDeUnError_cargaLaLista() {
        repositorioFalso.errorEnLista = IOException("sin red")
        val viewModel = PersonajesViewModel(repositorioFalso)
        repositorioFalso.errorEnLista = null
        viewModel.reintentar()
        assertTrue(viewModel.uiState.value is PersonajesUiState.Success)
    }

    @Test
    fun cargarMas_concatenaSinDuplicarYOcultaElBotonAlFinal() {
        val viewModel = PersonajesViewModel(repositorioFalso)
        viewModel.cargarMas()
        val estado = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(20, estado.personajes.size)
        assertEquals(estado.personajes.size, estado.personajes.map { it.id }.distinct().size)
        assertFalse(estado.hayMas)
    }

    @Test
    fun cargarMas_conError_conservaLaListaYLlenaErrorPaginacion() {
        val viewModel = PersonajesViewModel(repositorioFalso)
        repositorioFalso.errorEnPaginacion = IOException("sin red")
        viewModel.cargarMas()
        val estado = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(10, estado.personajes.size)
        assertTrue(estado.errorPaginacion != null)
    }

    @Test
    fun busquedaConResultados_emiteSuccessSinPaginacion() {
        val viewModel = PersonajesViewModel(repositorioFalso)
        repositorioFalso.resultadosBusqueda = listOf(Personaje(1, "Luke Skywalker", "male"))
        viewModel.buscar("sky")
        val estado = viewModel.uiState.value as PersonajesUiState.Success
        assertEquals(1, estado.personajes.size)
        assertFalse(estado.hayMas)
    }
}
