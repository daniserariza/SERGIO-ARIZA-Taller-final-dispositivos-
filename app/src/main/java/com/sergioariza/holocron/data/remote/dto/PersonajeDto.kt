package com.sergioariza.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

// refleja exactamente el json de people/{id}/
// los numeros se declaran como string porque asi llegan ("172", "unknown", "1,358")
data class PersonajeDto(
    val name: String,
    val height: String,
    val mass: String,
    @SerializedName("birth_year") val birthYear: String,
    val gender: String,
    val homeworld: String,
    val films: List<String>,
    val url: String
)
