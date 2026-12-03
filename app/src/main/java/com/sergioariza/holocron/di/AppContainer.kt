package com.sergioariza.holocron.di

import com.sergioariza.holocron.data.remote.RetrofitClient
import com.sergioariza.holocron.data.repository.StarWarsDataSource
import com.sergioariza.holocron.data.repository.StarWarsRepository

// inyeccion de dependencias manual: crea y comparte las dependencias
// RetrofitClient -> StarWarsApiService -> StarWarsRepository
class AppContainer {
    val repository: StarWarsDataSource by lazy { StarWarsRepository(RetrofitClient.api) }
}
