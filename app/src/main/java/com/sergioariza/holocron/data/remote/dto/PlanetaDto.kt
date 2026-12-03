package com.sergioariza.holocron.data.remote.dto

// refleja el json de planets/{id}/, solo con los campos que usa la app
data class PlanetaDto(
    val name: String,
    val climate: String,
    val population: String,
    val url: String
)
