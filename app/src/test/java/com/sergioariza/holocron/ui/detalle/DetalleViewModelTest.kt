package com.sergioariza.holocron.ui.detalle

import com.sergioariza.holocron.fake.FakeRepository
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Before
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class DetalleViewModelTest {

    @Before
    fun preparar() {
        Dispatchers.setMain(UnconfinedTestDispatcher())
    }

    @After
    fun limpiar() {
        Dispatchers.resetMain()
    }

    // simula la rotacion: LaunchedEffect vuelve a llamar cargar con el mismo id
    @Test
    fun cargarElMismoIdDosVeces_soloHaceUnaPeticion() {
        val repositorioFalso = FakeRepository()
        val viewModel = DetalleViewModel(repositorioFalso)
        viewModel.cargar(1)
        viewModel.cargar(1)
        assertEquals(1, repositorioFalso.llamadasDetalle)
    }

    @Test
    fun reintentar_fuerzaUnaNuevaPeticion() {
        val repositorioFalso = FakeRepository()
        val viewModel = DetalleViewModel(repositorioFalso)
        viewModel.cargar(1)
        viewModel.reintentar()
        assertEquals(2, repositorioFalso.llamadasDetalle)
    }
}
