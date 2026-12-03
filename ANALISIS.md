# Análisis — Experimentos y pruebas de robustez

**Estudiante:** Sergio Ariza · **Código:** 43476

Todas las pruebas se hicieron el 2 de diciembre de 2026 en el emulador **Pixel 10 Pro XL (API 37)**, con la versión final de la app (diseño rojo pastel) conectada a `https://swapi.dev/api/`.

Cada escenario tiene su carpeta en `screenshots/parte6_robustez/` con las capturas y un `logcat.txt`. Ese archivo es la salida real de Logcat filtrada por la etiqueta `Holocron`, que es la que usa el repositorio para registrar cada petición y cada fallo.

---

## E1 — Sin internet desde el inicio

**Cómo lo provoqué:** cerré la app, activé el modo avión, la abrí de nuevo y entré a Personajes. Después quité el modo avión y pulsé "Reintentar".

**(a) Qué esperaba:** una pantalla de error con un mensaje de conexión entendible y, al volver la red, que "Reintentar" cargara la lista.

**(b) Qué pasó:** salió la pantalla "Algo salió mal" con el texto "Sin conexión. Revisa tu internet e inténtalo de nuevo." y el botón "Reintentar". Al quitar el modo avión y pulsar el botón, la lista cargó normalmente, empezando por Luke Skywalker. La app no se cerró en ningún momento.

```
04:08:31.369 D/Holocron: GET people/?page=1
04:08:32.095 E/Holocron: Fallo de red: UnknownHostException
04:08:57.892 D/Holocron: GET people/?page=1
```

La primera petición falla con `UnknownHostException`: sin red, el teléfono no puede resolver la dirección de `swapi.dev`. La segunda es la del botón "Reintentar", y esa sí funciona.

| Modo avión en Home | Error sin conexión | Después de reintentar |
|---|---|---|
| ![](screenshots/parte6_robustez/E1_sin_internet/1_modo_avion_activo_home.png) | ![](screenshots/parte6_robustez/E1_sin_internet/2_error_sin_conexion.png) | ![](screenshots/parte6_robustez/E1_sin_internet/3_reintentar_con_red_ok.png) |

**(c) ¿Hubo bug?** No. `UnknownHostException` es una `IOException`. El repositorio la atrapa dentro de `safeCall`, la devuelve como `Result.failure` y el ViewModel la traduce con `aMensajeUsuario()`.

---

## E2 — Se cae la red al paginar

**Cómo lo provoqué:** cargué la primera página, bajé hasta el final, activé el modo avión y pulsé "Cargar más".

**(a) Qué esperaba:** que la lista que ya estaba en pantalla no se perdiera y que solo apareciera un aviso abajo.

**(b) Qué pasó:** los 10 personajes siguieron en pantalla. Al final de la lista apareció el mensaje de conexión en rojo y el botón "Reintentar cargar más". Cuando volvió la red y pulsé ese botón, se agregaron los personajes de la página 2 (Anakin, Tarkin, Chewbacca, Han Solo, etc.) sin repetir los anteriores.

```
04:09:30.883 D/Holocron: GET people/?page=2
04:09:30.911 E/Holocron: Fallo de red: UnknownHostException
04:10:04.595 D/Holocron: GET people/?page=2
```

En el log se ve que se vuelve a pedir la **misma** página 2, no la 3. Es decir, la página solo avanza cuando la petición tiene éxito.

| Lista antes del corte | Error al paginar, lista conservada | Página 2 recuperada |
|---|---|---|
| ![](screenshots/parte6_robustez/E2_red_al_paginar/1_lista_cargada_antes.png) | ![](screenshots/parte6_robustez/E2_red_al_paginar/2_error_paginacion_lista_conservada.png) | ![](screenshots/parte6_robustez/E2_red_al_paginar/3_paginacion_recuperada.png) |

**(c) ¿Hubo bug?** No. En `cargarMas()` el error no cambia la pantalla a `Error`. Hace `estado.copy(errorPaginacion = ...)` sobre el `Success` que ya existía, así la lista se queda donde estaba.

---

## E3 — Búsqueda sin resultados

**Cómo lo provoqué:** escribí `xyz` en el buscador y pulsé "Buscar".

**(a) Qué esperaba:** un estado vacío que dijera qué se buscó, no una pantalla en blanco.

**(b) Qué pasó:** apareció "Sin resultados" con el texto "Ningún registro del Holocrón coincide con «xyz»". La API respondió `{"count":0,"next":null,"previous":null,"results":[]}`, lo mismo que se ve en el navegador (`screenshots/parte2_contrato_api/search_xyz_vacio.png`).

```
04:10:25.646 D/Holocron: GET people/?search=xyz
```

![](screenshots/parte6_robustez/E3_busqueda_vacia/1_estado_vacio_xyz.png)

Para comparar, buscar `sky` muestra exactamente 3 personajes: Luke, Anakin y Shmi Skywalker (`screenshots/parte5_pantallas/05_busqueda_sky.png`).

**(c) ¿Hubo bug?** No en la lógica. Sí encontré un detalle de uso: al pulsar "Buscar" el teclado se quedaba abierto y tapaba los resultados. Lo corregí ocultando el teclado con `LocalSoftwareKeyboardController` en `PersonajesScreen.kt`.

---

## E4 — Recurso inexistente

**Cómo lo provoqué:** agregué temporalmente un botón en Home, "Prueba E4 detalle 17", que navegaba directo a `detalle/17`.

**(a) Qué esperaba:** un mensaje de "no encontrado", sin que la app se cerrara.

**(b) Qué pasó:** se mostró "No encontramos ese registro en el Holocrón." con el botón "Reintentar".

```
04:12:19.239 D/Holocron: GET people/17/
04:12:21.138 E/Holocron: Fallo de red: HttpException
04:12:21.138 E/Holocron: retrofit2.HttpException: HTTP 404
```

A diferencia de E1, aquí el servidor **sí respondió**, pero con código 404. Por eso la excepción es `HttpException` y no `IOException`. En el navegador, `people/17/` devuelve `{"detail":"Not found."}` (`screenshots/parte2_contrato_api/people_17_404.png`).

| Botón temporal en Home | Mensaje 404 |
|---|---|
| ![](screenshots/parte6_robustez/E4_recurso_inexistente/1_boton_temporal_en_home.png) | ![](screenshots/parte6_robustez/E4_recurso_inexistente/2_mensaje_no_encontrado_404.png) |

**(c) ¿Hubo bug?** No. **El botón temporal ya fue eliminado**: la Home entregada solo tiene "Personajes" y "Películas".

---

## E5 — Rotación durante la carga

**Cómo lo provoqué:** toqué a Luke Skywalker y en el mismo instante giré el teléfono a horizontal, mientras aparecía el indicador de carga. Cuando terminó, lo regresé a vertical.

**(a) Qué esperaba:** que al rotar no se perdiera lo cargado y que la petición no se hiciera dos veces.

**(b) Qué pasó:** la primera captura quedó tomada justo durante la rotación, con el indicador "Consultando el Holocrón..." todavía en pantalla. El detalle terminó de cargar en horizontal y al volver a vertical seguía igual. En Logcat hay **una sola** petición:

```
04:11:14.912 D/Holocron: GET people/1/
04:11:15.441 D/Holocron: Detalle 1 en 529 ms
```

| Rotando mientras carga | Horizontal, detalle completo | De vuelta a vertical |
|---|---|---|
| ![](screenshots/parte6_robustez/E5_rotacion/1_rotado_mientras_carga.png) | ![](screenshots/parte6_robustez/E5_rotacion/2_horizontal_detalle_completo.png) | ![](screenshots/parte6_robustez/E5_rotacion/3_vuelta_a_vertical_sin_perder_estado.png) |

**(c) ¿Hubo bug?** No. Al rotar, la pantalla se destruye y se vuelve a crear, así que el `LaunchedEffect(id)` vuelve a llamar `cargar(1)`. Pero el `DetalleViewModel` sobrevive a la rotación y ya tiene guardado que está cargando el id 1, entonces ignora la segunda llamada (`if (id == idCargado) return`). La prueba unitaria `cargarElMismoIdDosVeces_soloHaceUnaPeticion` verifica lo mismo de forma automática.

---

## E6 — Secuencial vs. paralelo

**Cómo lo hice:** agregué temporalmente al repositorio una función `obtenerDetalleSecuencial(id)`. Hace exactamente las mismas peticiones, pero una detrás de otra: primero el personaje, luego el planeta y luego cada película dentro de un `for`, sin `async`. También puse en Home dos botones temporales para cambiar entre modo secuencial y paralelo sin recompilar.

Abrí el detalle de **Luke Skywalker (id 1)** tres veces en cada modo. Entre cada intento salí con "Volver", para que se creara un ViewModel nuevo y la consulta se repitiera de verdad. Los tiempos salen de la línea `Detalle ... en N ms` que imprime el repositorio.

| Intento | Secuencial (ms) | Paralelo (ms) |
|---|---|---|
| 1 | 655 | 305 |
| 2 | 550 | 291 |
| 3 | 561 | 291 |
| **Promedio** | **588,7** | **295,7** |

Los registros completos están en `E6_secuencial_vs_paralelo/logcat_secuencial.txt` y `logcat_paralelo.txt`.

| Detalle en modo secuencial | Detalle en modo paralelo |
|---|---|
| ![](screenshots/parte6_robustez/E6_secuencial_vs_paralelo/1_detalle_luke_secuencial.png) | ![](screenshots/parte6_robustez/E6_secuencial_vs_paralelo/2_detalle_luke_paralelo.png) |

Las dos versiones muestran exactamente la misma información. Lo único que cambia es cuánto se tarda.

**Comparación con lo que estimé en el Tema 5.** Con 300 ms por petición estimé ~1800 ms en secuencia y ~600 ms en paralelo.

- **La proporción se cumplió:** el paralelo tardó prácticamente la **mitad** que el secuencial, unos 50 % menos. Tiene sentido: en paralelo el tiempo total es "personaje + la petición más lenta del grupo", mientras que en secuencia se suman las 6.
- **Los números absolutos salieron más bajos que la estimación** porque cada petición tardó en realidad unos 100 ms y no 300 ms. Hay varias razones:
  - Retrofit usa OkHttp por debajo, y OkHttp **reutiliza la conexión** con `swapi.dev`: después de la primera petición no se repite el saludo de seguridad (TLS).
  - El servidor estaba respondiendo rápido en ese momento.
  - La red del computador era buena.
- **Por qué nunca coincide exacto:** la velocidad de internet cambia de un segundo a otro, el servidor puede estar más o menos ocupado y el emulador comparte el procesador con el computador. Además, OkHttp permite por defecto **máximo 5 peticiones simultáneas al mismo servidor**. Luke necesita justo 5 en paralelo (1 planeta + 4 películas). Un personaje con más películas haría que algunas esperaran turno.

En una sesión anterior, con la red más lenta, obtuve 855 ms en secuencial y 589 ms en paralelo. Los valores cambian según la red, pero el paralelo siempre fue más rápido.

**La función secuencial y los botones temporales ya fueron eliminados.** El repositorio entregado solo tiene `obtenerDetalle` con `async` y `awaitAll` dentro de `coroutineScope`.

---

## Otros hallazgos durante las pruebas

| Hallazgo | Causa | Qué hice |
|---|---|---|
| El detalle de Yoda mostraba `Planeta natal: unknown` | Su planeta (`planets/28/`) se llama literalmente `"unknown"` en SWAPI | El mapper ahora aplica `textoONull()` al nombre del planeta y la pantalla muestra "Desconocido" (`parte5_pantallas/09_detalle_yoda.png`) |
| El teclado tapaba los resultados de búsqueda | El teclado no se cerraba solo | Se oculta al pulsar "Buscar" |
| "Volver" podía dejar la navegación vacía si se tocaba dos veces muy rápido | Dos `popBackStack()` seguidos | Ahora solo regresa si hay una pantalla anterior (`previousBackStackEntry != null`) |

Verificaciones del Checkpoint 5.4 y 5.5 hechas en el emulador:
- Luke muestra Tatooine y 4 películas.
- Tarkin muestra peso "Desconocido".
- Jabba muestra "1.358 kg".
- Las películas salen del episodio 1 al 6.
- Al cargar las 9 páginas la lista termina en Tion Medon y el botón "Cargar más" desaparece (`parte5_pantallas/11_final_de_la_lista.png`).

---

## Bonus — Opción C: pruebas unitarias del ViewModel

Para poder probar el ViewModel sin internet hice cuatro cosas:

1. Creé la interfaz `StarWarsDataSource` con las cuatro funciones del repositorio. `StarWarsRepository` la implementa.
2. Los tres ViewModels reciben `StarWarsDataSource` en el constructor, no la clase concreta. Gracias a eso, en las pruebas puedo pasarles otra implementación.
3. Hice un `FakeRepository` (en `app/src/test/.../fake/`) que no usa la red. Devuelve lo que yo le diga: una lista, una lista vacía o una `IOException`.
4. Como `viewModelScope` trabaja sobre `Dispatchers.Main` y ese hilo no existe en la JVM, cada prueba lo reemplaza con `Dispatchers.setMain(UnconfinedTestDispatcher())` y al final lo restaura con `resetMain()`. Para eso se agregó la librería `kotlinx-coroutines-test`.

| Prueba | Qué comprueba |
|---|---|
| `alIniciar_emiteSuccessConLaPrimeraPagina` | Al crear el ViewModel queda en `Success` con 10 personajes y `hayMas = true` |
| `busquedaSinResultados_emiteEmptyConLaConsulta` | Buscar "  xyz  " da `Empty("xyz")`; también confirma que se quitan los espacios |
| `sinInternet_emiteErrorConMensajeAmigable` | Sin red queda en `Error` con el mensaje de conexión |
| `reintentar_despuesDeUnError_cargaLaLista` | Después de un error, `reintentar()` lleva a `Success` |
| `cargarMas_concatenaSinDuplicarYOcultaElBotonAlFinal` | Quedan 20 personajes sin ids repetidos y `hayMas = false` |
| `cargarMas_conError_conservaLaListaYLlenaErrorPaginacion` | Si falla la página 2, se conservan los 10 y aparece `errorPaginacion` |
| `busquedaConResultados_emiteSuccessSinPaginacion` | Una búsqueda con resultados no ofrece "Cargar más" |
| `DetalleViewModelTest` (2 pruebas) | El mismo id no se pide dos veces, y `reintentar()` sí vuelve a pedirlo |
| `StarWarsMappersTest` (5 pruebas) | Checkpoint 3.4: id desde la URL, `"1,358"` → 1358.0, `"unknown"` → null, `hayMas` según `next` |

**Resultado:** 14 pruebas, 0 fallos. El detalle está en `screenshots/parte7_bonus_pruebas/resultado_pruebas.txt`.
