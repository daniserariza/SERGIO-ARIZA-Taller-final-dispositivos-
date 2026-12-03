package com.sergioariza.holocron.data.remote.dto

// forma comun de todas las listas de swapi: count, next, previous y results
// next llega en null cuando ya no hay mas paginas
data class PageDto<T>(
    val count: Int,
    val next: String?,
    val previous: String?,
    val results: List<T>
)
