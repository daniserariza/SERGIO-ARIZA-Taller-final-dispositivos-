# Investigación — Holocrón Galáctico

**Estudiante:** Sergio Ariza · **Código:** 43476

Cada tema responde las preguntas del taller con un máximo de 250 palabras, conectado al código del Holocrón.

---

## Tema 1 — Arquitectura recomendada por Google

**1.** Google recomienda como mínimo dos capas:
- **Capa de UI:** muestra los datos en pantalla y recibe las acciones del usuario. Tiene los elementos visuales (Composables) y los ViewModels que guardan el estado.
- **Capa de datos:** contiene la lógica para obtener y guardar datos. Está formada por repositorios y fuentes de datos (en mi caso, la API con Retrofit).

Opcionalmente existe una **capa de dominio** (casos de uso) entre ambas, para lógica de negocio que se reutiliza. El Holocrón no la necesita.

**2.** Que la capa de datos sea la "fuente única de verdad" significa que solo ella decide de dónde salen los datos y cómo se transforman. La UI no habla con la API ni corrige datos por su cuenta: le pide todo al repositorio. Si los datos cambian de origen, solo cambia esa capa.

**3.** Ubicación de mis clases:

```
CAPA DE UI
  HomeScreen, PersonajesScreen, DetalleScreen, PeliculasScreen (Composables)
  PersonajesViewModel, DetalleViewModel, PeliculasViewModel
  PersonajesUiState, DetalleUiState, PeliculasUiState, MensajesError
        |  (llama funciones suspend, recibe Result<T>)
        v
CAPA DE DATOS
  StarWarsRepository (implementa StarWarsDataSource)
  StarWarsMappers  ->  Personaje, DetallePersonaje, Pelicula
  StarWarsApiService + RetrofitClient  ->  DTOs
        |
        v
  https://swapi.dev/api/

TRANSVERSAL: AppContainer (creado por HolocronApp)
```

Ningún archivo de `data/` importa algo de `ui/`.

**Fuentes:**
- https://developer.android.com/topic/architecture
- https://developer.android.com/topic/architecture/data-layer

---

## Tema 2 — MVVM y Flujo de Datos Unidireccional

**1.** En Compose:
- **Model:** el repositorio y los modelos de dominio (`StarWarsRepository`, `Personaje`).
- **View:** las funciones `@Composable`. Solo dibujan un estado y avisan eventos (por ejemplo, `onCargarMas`).
- **ViewModel:** guarda el `UiState` en un `StateFlow`, recibe los eventos y llama al Model. No conoce Composables ni `Context`.

**2.** El ViewModel expone `StateFlow` (solo lectura) y guarda en privado el `MutableStateFlow`. Así el único que puede cambiar el estado es el ViewModel. Si la View pudiera escribirlo habría varios dueños del estado. Por ejemplo, la pantalla podría poner `Success` con una lista vacía mientras el ViewModel todavía carga, o borrar la lista justo cuando llega la página 2. Habría estados inconsistentes y difíciles de depurar. Con UDF el estado baja (ViewModel → View) y los eventos suben (View → ViewModel), y el flujo siempre se puede rastrear.

**3.** Al rotar, Android destruye y recrea la Activity y todos sus Composables, y lo que estaba en `remember` se pierde. El `ViewModel` está ligado al `ViewModelStore`, que sobrevive a cambios de configuración. La nueva pantalla obtiene la **misma instancia** del ViewModel y vuelve a leer su `StateFlow`. Lo comprobé en la prueba E5: al rotar no se repite la petición.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/libraries/architecture/viewmodel

---

## Tema 3 — Patrón Repository, DTO y Mapper

**1.** El Repository es la única puerta de entrada a los datos. Esconde de dónde vienen (Retrofit), cómo se limpian (mappers) y cómo se manejan los errores (`Result`). Si mañana la API cambiara por otra con distinto JSON, cambiarían los DTOs, el `ApiService`, los mappers y quizá el repositorio. Los ViewModels **no cambiarían**, porque siguen recibiendo `Personaje` y `DetallePersonaje` a través de `StarWarsDataSource`.

**2.** El **DTO** copia el JSON tal como llega, aunque venga "sucio". El **modelo de dominio** es la versión limpia y tipada que usa la app. Ejemplo con `mass`:

| JSON | DTO `PersonajeDto.mass` | Dominio `DetallePersonaje.masaKg` |
|---|---|---|
| `"77"` | `"77"` (String) | `77.0` |
| `"unknown"` | `"unknown"` | `null` |
| `"1,358"` | `"1,358"` | `1358.0` |

El mapper hace `replace(",", "").toDoubleOrNull()`.

**3.** La limpieza ocurre en la **capa de datos**, en `StarWarsMappers.kt`. En el Composable estaría mal por tres razones:
- La misma limpieza se repetiría en cada pantalla.
- Los Composables se recomponen muchas veces, así que se haría trabajo extra en cada recomposición.
- La View dejaría de ser "tonta" y mezclaría reglas de datos con dibujo.

La UI solo decide cómo mostrar un `null`: escribe "Desconocido".

**Fuentes:**
- https://developer.android.com/topic/architecture/data-layer
- https://square.github.io/retrofit/

---

## Tema 4 — Modelado de estados de UI

**1.** Con varios `Boolean` (`isLoading`, `hasError`) pueden existir combinaciones absurdas, como `isLoading = true` y `hasError = true` al mismo tiempo, o una lista con datos y un error de pantalla completa. Con una `sealed interface` la pantalla está **siempre en un solo estado**. Además, el `when` de Kotlin obliga a manejar todos los casos: si agrego un estado nuevo y no lo dibujo, el código no compila.

**2.** Estados posibles de la lista de personajes:
1. `Loading`: primera carga o búsqueda en curso.
2. `Success` con lista y `hayMas = true`: aparece el botón "Cargar más".
3. `Success` con `cargandoMas = true`: spinner pequeño al final.
4. `Success` con `errorPaginacion`: se conserva la lista y aparece el mensaje con "Reintentar cargar más".
5. `Success` con `hayMas = false`: última página o resultados de búsqueda, sin botón.
6. `Empty(consulta)`: la búsqueda no encontró nada.
7. `Error(mensaje)`: falló la carga inicial o la búsqueda, con botón "Reintentar".

**3.** Un "estado imposible" es una combinación que el diseño permite representar pero que nunca debería pasar. Por ejemplo, "cargando y con error a la vez", o "lista vacía con éxito pero sin consulta". La `sealed interface` los evita porque cada estado solo lleva los datos que tiene sentido: `Error` no tiene lista, `Loading` no tiene mensaje y `Empty` siempre trae la consulta.

**Fuentes:**
- https://developer.android.com/topic/architecture/ui-layer
- https://developer.android.com/topic/architecture/ui-layer/stateholders

---

## Tema 5 — Coroutines: concurrencia estructurada y peticiones en paralelo

**1.** La **concurrencia estructurada** significa que toda coroutine vive dentro de un alcance (scope) y que ese alcance no termina hasta que terminan sus hijas. Si el alcance se cancela, cancela a sus hijas, y si una hija falla, avisa al padre. Así no quedan coroutines "huérfanas".
- `viewModelScope`: alcance ligado al ViewModel. Cuando el usuario sale de la pantalla y el ViewModel se destruye, cancela todas sus peticiones.
- `coroutineScope { }`: crea un sub-alcance dentro de una función `suspend`. Espera a todas sus hijas y, si una falla, cancela las demás.

**2.**
- `launch` inicia trabajo que **no devuelve** valor ("haz esto"). Lo uso en el ViewModel para cargar y actualizar el estado.
- `async` devuelve un `Deferred<T>` cuyo resultado se obtiene con `await()`. Lo uso en el repositorio para pedir planeta y películas en paralelo y luego combinarlos.

**3.** Luke necesita 1 petición del personaje, 1 del planeta y 4 de películas, a ~300 ms cada una.
- **En secuencia:** 6 × 300 = **~1800 ms**.
- **En paralelo:** el personaje va primero (300 ms) porque de él salen las URLs. Luego planeta y películas salen a la vez y se espera la más lenta (~300 ms). Total **~600 ms**.

**4.** La cancelación funciona lanzando `CancellationException`. Si la capturo con `catch (e: Exception)` sin relanzarla, la coroutine no se entera de que fue cancelada: sigue ejecutándose y mostraría "Error" cuando el usuario solo salió de la pantalla. Por eso `safeCall` la relanza.

**Fuentes:**
- https://developer.android.com/kotlin/coroutines
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
- https://kotlinlang.org/docs/composing-suspending-functions.html

---

## Tema 6 — Manejo de errores en red

**1.**
- `IOException` aparece cuando **no hay comunicación** con el servidor. Ejemplos: `UnknownHostException` (no se pudo resolver `swapi.dev`, típico sin internet) y `SocketTimeoutException` (el servidor no respondió a tiempo).
- `HttpException` es de Retrofit y aparece cuando **sí hubo respuesta**, pero con un código de error (4xx o 5xx).

Si pido `people/17/` el servidor responde **404**, así que ocurre `HttpException`. Sin internet ocurre `UnknownHostException`, que es una `IOException`. Ambos casos los vi en Logcat durante las pruebas E1 y E4.

**2.** Si el Repository devuelve `Result<T>`, el error se vuelve un valor normal y no una excepción que puede escaparse:
- El ViewModel no necesita `try/catch`, usa `fold(onSuccess, onFailure)`.
- La firma de la función deja claro que la operación puede fallar.
- Es imposible que una excepción de red llegue sin manejar y cierre la app.

**3.** Mensajes propuestos (están en `ui/MensajesError.kt`):

| Caso | Mensaje |
|---|---|
| Sin internet | "Sin conexión. Revisa tu internet e inténtalo de nuevo." |
| Recurso no encontrado (404) | "No encontramos ese registro en el Holocrón." |
| Error del servidor (5xx) | "El servidor del Holocrón tuvo un problema (código). Inténtalo más tarde." |

**Fuentes:**
- https://square.github.io/retrofit/
- https://developer.android.com/kotlin/coroutines/coroutines-best-practices
