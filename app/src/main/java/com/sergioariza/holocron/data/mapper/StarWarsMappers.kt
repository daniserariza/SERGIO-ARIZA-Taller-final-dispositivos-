package com.sergioariza.holocron.data.mapper

import com.sergioariza.holocron.data.model.DetallePersonaje
import com.sergioariza.holocron.data.model.PaginaPersonajes
import com.sergioariza.holocron.data.model.Pelicula
import com.sergioariza.holocron.data.model.Personaje
import com.sergioariza.holocron.data.remote.dto.PageDto
import com.sergioariza.holocron.data.remote.dto.PeliculaDto
import com.sergioariza.holocron.data.remote.dto.PersonajeDto

// el json no trae id, se saca de la url: ".../people/1/" -> 1
fun String.idDesdeUrl(): Int = trimEnd('/').substringAfterLast('/').toInt()

// "77" -> 77.0, "1,358" -> 1358.0, "unknown" -> null
fun String.aDoubleONull(): Double? = replace(",", "").toDoubleOrNull()

// "172" -> 172, "unknown" -> null
fun String.aEnteroONull(): Int? = replace(",", "").toIntOrNull()

// "unknown" y "n/a" significan que no hay dato, se convierten en null
fun String.textoONull(): String? =
    if (equals("unknown", ignoreCase = true) || equals("n/a", ignoreCase = true)) null else this

fun PersonajeDto.toPersonaje(): Personaje = Personaje(
    id = url.idDesdeUrl(),
    nombre = name,
    genero = gender
)

fun PageDto<PersonajeDto>.toPaginaPersonajes(): PaginaPersonajes = PaginaPersonajes(
    personajes = results.map { it.toPersonaje() },
    hayMas = next != null
)

fun PersonajeDto.toDetalle(planeta: String, peliculas: List<String>): DetallePersonaje =
    DetallePersonaje(
        id = url.idDesdeUrl(),
        nombre = name,
        alturaCm = height.aEnteroONull(),
        masaKg = mass.aDoubleONull(),
        anioNacimiento = birthYear.textoONull(),
        genero = gender,
        planetaNatal = planeta.textoONull(),
        peliculas = peliculas
    )

fun PeliculaDto.toPelicula(): Pelicula = Pelicula(
    id = url.idDesdeUrl(),
    episodio = episodeId,
    titulo = title,
    director = director,
    fechaEstreno = releaseDate
)
