package com.sergioariza.holocron.fake

import com.sergioariza.holocron.data.model.DetallePersonaje
import com.sergioariza.holocron.data.model.PaginaPersonajes
import com.sergioariza.holocron.data.model.Pelicula
import com.sergioariza.holocron.data.model.Personaje
import com.sergioariza.holocron.data.repository.StarWarsDataSource
import java.io.IOException

// repositorio falso con respuestas controladas, no toca la red
class FakeRepository : StarWarsDataSource {

    var errorEnLista: Throwable? = null
    var errorEnPaginacion: Throwable? = null
    var resultadosBusqueda: List<Personaje> = emptyList()
    var llamadasDetalle = 0

    private val pagina1 = (1..10).map { Personaje(it, "Personaje $it", "male") }
    private val pagina2 = (11..20).map { Personaje(it + 1, "Personaje ${it + 1}", "female") }

    override suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> {
        if (pagina == 1) {
            errorEnLista?.let { return Result.failure(it) }
            return Result.success(PaginaPersonajes(pagina1, hayMas = true))
        }
        errorEnPaginacion?.let { return Result.failure(it) }
        return Result.success(PaginaPersonajes(pagina2, hayMas = false))
    }

    override suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> =
        Result.success(resultadosBusqueda)

    override suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> {
        llamadasDetalle++
        return Result.success(
            DetallePersonaje(id, "Luke Skywalker", 172, 77.0, "19BBY", "male", "Tatooine", listOf("A New Hope"))
        )
    }

    override suspend fun obtenerPeliculas(): Result<List<Pelicula>> =
        Result.failure(IOException("sin red"))
}
