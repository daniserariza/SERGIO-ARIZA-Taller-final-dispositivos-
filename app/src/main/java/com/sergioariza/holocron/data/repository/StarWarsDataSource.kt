package com.sergioariza.holocron.data.repository

import com.sergioariza.holocron.data.model.DetallePersonaje
import com.sergioariza.holocron.data.model.PaginaPersonajes
import com.sergioariza.holocron.data.model.Pelicula
import com.sergioariza.holocron.data.model.Personaje

// contrato de la capa de datos que conocen los viewmodels
// gracias a esta interfaz en las pruebas se puede usar un repositorio falso
interface StarWarsDataSource {
    suspend fun obtenerPersonajes(pagina: Int): Result<PaginaPersonajes>
    suspend fun buscarPersonajes(texto: String): Result<List<Personaje>>
    suspend fun obtenerDetalle(id: Int): Result<DetallePersonaje>
    suspend fun obtenerPeliculas(): Result<List<Pelicula>>
}
