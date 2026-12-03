package com.sergioariza.holocron.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// construye una sola instancia de retrofit para toda la app
object RetrofitClient {

    // unica linea que se cambia para usar el espejo: "https://swapi.py4e.com/api/"
    private const val BASE_URL = "https://swapi.dev/api/"

    // by lazy: se crea la primera vez que se usa y despues se reutiliza
    val api: StarWarsApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(StarWarsApiService::class.java)
    }
}
