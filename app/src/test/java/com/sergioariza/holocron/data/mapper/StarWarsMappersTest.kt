package com.sergioariza.holocron.data.mapper

import com.sergioariza.holocron.data.remote.dto.PageDto
import com.sergioariza.holocron.data.remote.dto.PeliculaDto
import com.sergioariza.holocron.data.remote.dto.PersonajeDto
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

// verificaciones del checkpoint 3.4 y de la limpieza de datos sucios
class StarWarsMappersTest {

    @Test
    fun idDesdeUrl_extraeElIdDeLaUrl() {
        assertEquals(1, "https://swapi.dev/api/people/1/".idDesdeUrl())
        assertEquals(10, "https://swapi.dev/api/planets/10/".idDesdeUrl())
    }

    @Test
    fun aDoubleONull_limpiaComasYDesconocidos() {
        assertEquals(1358.0, "1,358".aDoubleONull())
        assertNull("unknown".aDoubleONull())
        assertEquals(77.0, "77".aDoubleONull())
    }

    @Test
    fun toDetalle_convierteValoresDesconocidosEnNull() {
        val tarkin = personajeDto(nombre = "Wilhuff Tarkin", masa = "unknown", url = "https://swapi.dev/api/people/12/")
        val detalle = tarkin.toDetalle(planeta = "Eriadu", peliculas = listOf("A New Hope"))
        assertEquals(12, detalle.id)
        assertNull(detalle.masaKg)
        assertEquals(180, detalle.alturaCm)
        assertNull(detalle.anioNacimiento)
    }

    @Test
    fun toPaginaPersonajes_usaNextParaSaberSiHayMas() {
        val conSiguiente = PageDto(82, "https://swapi.dev/api/people/?page=2", null, listOf(personajeDto()))
        val ultima = PageDto(82, null, "https://swapi.dev/api/people/?page=8", listOf(personajeDto()))
        assertTrue(conSiguiente.toPaginaPersonajes().hayMas)
        assertFalse(ultima.toPaginaPersonajes().hayMas)
    }

    @Test
    fun toPelicula_conservaElNumeroDeEpisodio() {
        val dto = PeliculaDto("A New Hope", 4, "George Lucas", "1977-05-25", "https://swapi.dev/api/films/1/")
        val pelicula = dto.toPelicula()
        assertEquals(1, pelicula.id)
        assertEquals(4, pelicula.episodio)
    }

    private fun personajeDto(
        nombre: String = "Luke Skywalker",
        masa: String = "77",
        url: String = "https://swapi.dev/api/people/1/"
    ) = PersonajeDto(
        name = nombre,
        height = "180",
        mass = masa,
        birthYear = "unknown",
        gender = "male",
        homeworld = "https://swapi.dev/api/planets/1/",
        films = emptyList(),
        url = url
    )
}
