package com.sergioariza.holocron.data.remote.dto

import com.google.gson.annotations.SerializedName

// refleja el json de films/{id}/
// episode_id es el unico numero que la api envia como numero y no como texto
data class PeliculaDto(
    val title: String,
    @SerializedName("episode_id") val episodeId: Int,
    val director: String,
    @SerializedName("release_date") val releaseDate: String,
    val url: String
)
