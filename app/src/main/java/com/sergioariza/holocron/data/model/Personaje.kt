package com.sergioariza.holocron.data.model

// modelo limpio que usa la lista de personajes
data class Personaje(
    val id: Int,
    val nombre: String,
    val genero: String
)

// una pagina ya convertida: los personajes y si existe una pagina siguiente
data class PaginaPersonajes(
    val personajes: List<Personaje>,
    val hayMas: Boolean
)
