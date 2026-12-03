package com.sergioariza.holocron.data.model

// modelo limpio del detalle; los valores desconocidos llegan como null
// y la ui decide como mostrarlos ("Desconocido")
data class DetallePersonaje(
    val id: Int,
    val nombre: String,
    val alturaCm: Int?,
    val masaKg: Double?,
    val anioNacimiento: String?,
    val genero: String,
    val planetaNatal: String?,
    val peliculas: List<String>
)
