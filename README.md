# Holocrón Galáctico

App Android en **Kotlin + Jetpack Compose + MVVM** que consume **SWAPI** (`https://swapi.dev/api/`) para mostrar personajes y películas de Star Wars. Taller Práctico Final de Programación para Dispositivos Móviles, Universidad de Caldas.

**Estudiante:** Sergio Ariza · **Código:** 43476

- **API usada:** `https://swapi.dev/api/` (no se usó el espejo).
- **Sin persistencia local:** los datos viven en memoria dentro de cada `ViewModel`.
- **Bonus elegido:** Opción C, pruebas unitarias del `ViewModel` con un repositorio falso (ver `ANALISIS.md`).

## Cómo correr el proyecto

1. Abrir la carpeta `Holocron/` en Android Studio.
2. Esperar la sincronización de Gradle.
3. Ejecutar la configuración `app` en un emulador o un teléfono con internet.
4. Pruebas unitarias: `./gradlew testDebugUnitTest` (o clic derecho en `app/src/test` > Run tests).

### Versiones

El enunciado sugiere `lifecycle 2.7.0`, `navigation 2.7.7` y `coroutines 1.7.3`. Como el Android Studio instalado usa AGP 9.3, Kotlin 2.2 y `compileSdk 37`, se usaron versiones más nuevas y compatibles, respetando la regla de que **todas las `androidx.lifecycle` tengan la misma versión**:

| Librería | Versión |
|---|---|
| Retrofit + converter-gson | 2.11.0 |
| kotlinx-coroutines-android | 1.9.0 |
| lifecycle-viewmodel-ktx / viewmodel-compose / runtime-compose | 2.11.0 |
| navigation-compose | 2.10.2 |
| minSdk | 26 |

Las versiones están centralizadas en `gradle/libs.versions.toml`.

## Diseño

Tema claro en **rojo pastel**, con encabezados en degradado, tarjetas redondeadas, botones tipo píldora y la fuente **Poppins**, incluida en `res/font` con licencia libre OFL. Cada personaje muestra un círculo con su inicial y el género como etiqueta.

## Pantallas

| Home | Lista de personajes | Detalle de personaje | Películas |
|---|---|---|---|
| ![Home](screenshots/parte5_pantallas/01_home.png) | ![Personajes](screenshots/parte5_pantallas/02_lista_personajes.png) | ![Detalle](screenshots/parte5_pantallas/06_detalle_luke.png) | ![Películas](screenshots/parte5_pantallas/10_peliculas_ordenadas.png) |

| Búsqueda "sky" | Búsqueda vacía "xyz" | Error sin internet | Error al paginar |
|---|---|---|---|
| ![sky](screenshots/parte5_pantallas/05_busqueda_sky.png) | ![xyz](screenshots/parte6_robustez/E3_busqueda_vacia/1_estado_vacio_xyz.png) | ![error](screenshots/parte6_robustez/E1_sin_internet/2_error_sin_conexion.png) | ![paginacion](screenshots/parte6_robustez/E2_red_al_paginar/2_error_paginacion_lista_conservada.png) |

## Organización de las evidencias

```
screenshots/
 ├── parte2_contrato_api/      navegador: people/17/ (404) y people/?search=xyz
 ├── parte5_pantallas/         las 4 pantallas, búsqueda, paginación y detalles de prueba
 ├── parte6_robustez/
 │    ├── E1_sin_internet/            capturas + logcat.txt
 │    ├── E2_red_al_paginar/          capturas + logcat.txt
 │    ├── E3_busqueda_vacia/          captura + logcat.txt
 │    ├── E4_recurso_inexistente/     capturas + logcat.txt
 │    ├── E5_rotacion/                capturas + logcat.txt
 │    └── E6_secuencial_vs_paralelo/  capturas + logcat_secuencial.txt + logcat_paralelo.txt
 └── parte7_bonus_pruebas/     resultado_pruebas.txt (14 pruebas, 0 fallos)
```

Todas las capturas se tomaron en el emulador Pixel 10 Pro XL (API 37) el 2 de diciembre de 2026. Los `logcat.txt` son la salida real de Logcat filtrada por la etiqueta `Holocron`.

## Estructura

```
com.sergioariza.holocron/
 ├── MainActivity.kt
 ├── HolocronApp.kt                 Application: crea el AppContainer
 ├── di/AppContainer.kt             inyección de dependencias manual
 ├── data/
 │    ├── remote/                   RetrofitClient, StarWarsApiService, dto/
 │    ├── mapper/StarWarsMappers.kt DTO -> modelo de dominio
 │    ├── model/                    Personaje, DetallePersonaje, Pelicula
 │    └── repository/               StarWarsDataSource (interfaz) y StarWarsRepository
 └── ui/
      ├── MensajesError.kt          excepción -> mensaje para el usuario
      ├── navigation/               HolocronNavHost (rutas home, personajes, detalle/{id}, peliculas)
      ├── home/  personajes/  detalle/  peliculas/   Screen + ViewModel + UiState
      ├── components/               LoadingView, ErrorView, EmptyView, BarraSuperior, formatos
      └── theme/Tema.kt             tema rojo pastel y fuente Poppins
```

Además de lo pedido en la sección 4.5 hay algunos archivos extra:
- `StarWarsDataSource`: interfaz para el bonus C.
- `MensajesError.kt`: la sección 4.1 del enunciado lo permite.
- `FormatosUi.kt`, `BarraSuperior.kt` y `ElementosVisuales.kt`: componentes reutilizables (formatos, encabezado, botones, avatar y etiquetas).
- `theme/Tema.kt`: el tema visual.

---

## Contrato de la API

Datos **observados** consultando la API en vivo el 2 de diciembre de 2026. Las respuestas crudas están guardadas en `docs_api_observada/`. Las capturas del navegador son `screenshots/parte2_contrato_api/people_17_404.png` y `screenshots/parte2_contrato_api/search_xyz_vacio.png`.

### 1. Campos de `people` que usa la app

| Campo JSON | Tipo en el JSON (valores observados) | Campo en el dominio | Tipo en el dominio |
|---|---|---|---|
| `name` | String (`"Luke Skywalker"`) | `nombre` | `String` |
| `height` | String (`"172"`, `"66"`, a veces `"unknown"`) | `alturaCm` | `Int?` |
| `mass` | String (`"77"`, `"unknown"` en Tarkin, `"1,358"` en Jabba) | `masaKg` | `Double?` |
| `birth_year` | String (`"19BBY"`, `"unknown"`) | `anioNacimiento` | `String?` |
| `gender` | String (`"male"`, `"female"`, `"n/a"`, `"hermaphrodite"`) | `genero` | `String` |
| `homeworld` | String con URL (`"https://swapi.dev/api/planets/1/"`) | `planetaNatal` | `String?` (nombre del planeta, no la URL) |
| `films` | Array de String con URLs (`["https://swapi.dev/api/films/1/", ...]`) | `peliculas` | `List<String>` (títulos) |
| `url` | String (`"https://swapi.dev/api/people/1/"`) | `id` | `Int` (sacado de la URL) |

El JSON **no trae un campo `id`**: se extrae de `url`.

### 2. Paginación: `people/?page=9`

Respuesta observada: `"count": 82`, `"next": null`, `"previous": "https://swapi.dev/api/people/?page=8"`, con 2 personajes (Sly Moore y Tion Medon).

Que `next` sea `null` significa que es la **última página**. El mapper convierte eso en `hayMas = false` y la app oculta el botón "Cargar más". Pedir `people/?page=99` devuelve **HTTP 404** (`{"detail":"Not found."}`). Por eso nunca se adivina el número de páginas, se usa `next`.

### 3. `people/17/`

Devuelve **HTTP 404** con el cuerpo `{"detail":"Not found."}`. Conclusión: **los ids no son consecutivos** (existen el 16 y el 18, pero no el 17). La posición de un personaje en la lista no sirve como id. El id se saca siempre de la URL con `url.trimEnd('/').substringAfterLast('/').toInt()`.

### 4. Orden de `films/`

Llegan en orden de producción: **episodio 4, 5, 6, 1, 2, 3** (A New Hope, The Empire Strikes Back, Return of the Jedi, The Phantom Menace, Attack of the Clones, Revenge of the Sith). La app las muestra **ordenadas por `episode_id` (1 a 6)**. El orden se hace en `StarWarsRepository.obtenerPeliculas()` con `sortedBy { it.episodio }`, no en el Composable.

### Otros datos observados

- `people/?search=sky` devuelve 3 resultados: Luke Skywalker, Anakin Skywalker y Shmi Skywalker.
- `people/?search=xyz` devuelve `{"count":0,"next":null,"previous":null,"results":[]}`.
- `planets/1/` es Tatooine.
- Yoda tiene `homeworld` → `planets/28/`, cuyo `name` es `"unknown"`. La app también lo limpia y muestra "Desconocido".
