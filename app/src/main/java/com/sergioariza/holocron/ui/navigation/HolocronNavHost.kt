package com.sergioariza.holocron.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.sergioariza.holocron.ui.detalle.DetalleScreen
import com.sergioariza.holocron.ui.home.HomeScreen
import com.sergioariza.holocron.ui.peliculas.PeliculasScreen
import com.sergioariza.holocron.ui.personajes.PersonajesScreen

// nombres de las rutas en un solo lugar para no repetir textos
object Rutas {
    const val HOME = "home"
    const val PERSONAJES = "personajes"
    const val ARGUMENTO_ID = "id"
    const val DETALLE = "detalle/{$ARGUMENTO_ID}"
    const val PELICULAS = "peliculas"

    fun detalle(id: Int) = "detalle/$id"
}

@Composable
fun HolocronNavHost() {
    val navController = rememberNavController()

    // solo regresa si hay una pantalla anterior; evita dejar la navegacion vacia con dos toques rapidos
    val volver: () -> Unit = {
        if (navController.previousBackStackEntry != null) {
            navController.popBackStack()
        }
    }

    NavHost(navController = navController, startDestination = Rutas.HOME) {
        composable(Rutas.HOME) {
            HomeScreen(
                onPersonajesClick = { navController.navigate(Rutas.PERSONAJES) },
                onPeliculasClick = { navController.navigate(Rutas.PELICULAS) }
            )
        }
        composable(Rutas.PERSONAJES) {
            PersonajesScreen(
                // solo se pasa el id, nunca el objeto completo
                onPersonajeClick = { id -> navController.navigate(Rutas.detalle(id)) },
                onVolver = volver
            )
        }
        composable(
            route = Rutas.DETALLE,
            arguments = listOf(navArgument(Rutas.ARGUMENTO_ID) { type = NavType.IntType })
        ) { entrada ->
            val id = entrada.arguments?.getInt(Rutas.ARGUMENTO_ID) ?: 0
            DetalleScreen(id = id, onVolver = volver)
        }
        composable(Rutas.PELICULAS) {
            PeliculasScreen(onVolver = volver)
        }
    }
}
