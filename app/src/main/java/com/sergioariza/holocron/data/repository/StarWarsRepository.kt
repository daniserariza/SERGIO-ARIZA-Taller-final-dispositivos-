package com.sergioariza.holocron.data.repository

import android.util.Log
import com.sergioariza.holocron.data.mapper.idDesdeUrl
import com.sergioariza.holocron.data.mapper.toDetalle
import com.sergioariza.holocron.data.mapper.toPaginaPersonajes
import com.sergioariza.holocron.data.mapper.toPelicula
import com.sergioariza.holocron.data.mapper.toPersonaje
import com.sergioariza.holocron.data.model.DetallePersonaje
import com.sergioariza.holocron.data.model.PaginaPersonajes
import com.sergioariza.holocron.data.model.Pelicula
import com.sergioariza.holocron.data.model.Personaje
import com.sergioariza.holocron.data.remote.StarWarsApiService
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope

// unica puerta de entrada a los datos: llama al api, aplica los mappers,
// captura las excepciones y devuelve siempre un Result
class StarWarsRepository(private val api: StarWarsApiService) : StarWarsDataSource {

    // envuelve cualquier llamada de red para no repetir try/catch
    private suspend fun <T> safeCall(block: suspend () -> T): Result<T> =
        try {
            Result.success(block())
        } catch (e: CancellationException) {
            // la cancelacion no es un error, se relanza para que la coroutine termine bien
            throw e
        } catch (e: Exception) {
            Log.e(ETIQUETA, "Fallo de red: ${e::class.simpleName}", e)
            Result.failure(e)
        }

    override suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes> = safeCall {
        Log.d(ETIQUETA, "GET people/?page=$pagina")
        api.getPersonajes(pagina).toPaginaPersonajes()
    }

    override suspend fun buscarPersonajes(texto: String): Result<List<Personaje>> = safeCall {
        Log.d(ETIQUETA, "GET people/?search=$texto")
        api.buscarPersonajes(texto).results.map { it.toPersonaje() }
    }

    override suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje> = safeCall {
        val inicio = System.currentTimeMillis()
        Log.d(ETIQUETA, "GET people/$id/")
        val dto = api.getPersonaje(id)
        // con el personaje ya cargado, el planeta y las peliculas se piden en paralelo
        // si una falla, coroutineScope cancela las demas y el error sube a safeCall
        coroutineScope {
            val planeta = async { api.getPlaneta(dto.homeworld.idDesdeUrl()) }
            val peliculas = dto.films.map { url -> async { api.getPelicula(url.idDesdeUrl()) } }
            val detalle = dto.toDetalle(
                planeta = planeta.await().name,
                peliculas = peliculas.awaitAll().map { it.title }
            )
            Log.d(ETIQUETA, "Detalle $id en ${System.currentTimeMillis() - inicio} ms")
            detalle
        }
    }

    override suspend fun obtenerPeliculas(): Result<List<Pelicula>> = safeCall {
        Log.d(ETIQUETA, "GET films/")
        // la api las envia en orden 4, 5, 6, 1, 2, 3; aqui se ordenan por episodio
        api.getPeliculas().results
            .map { it.toPelicula() }
            .sortedBy { it.episodio }
    }

    private companion object {
        const val ETIQUETA = "Holocron"
    }
}
