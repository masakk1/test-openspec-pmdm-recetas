# Design

## Context

Ver [proposal.md](proposal.md) para la motivación. Situación actual que condiciona el enfoque:

- `RecetaDaoMock` guarda **un** `RecetaMock` y `updateReceta` lo sustituye entero.
- `RecetaRepository.get()` devuelve una receta y su único consumidor es `RecetaViewModel`
  (`recetaUiState` con `mutableStateOf`).
- `RecetaEvent` es un `sealed interface` con dos `data object` sin datos.
- `Receta` (composable) recibe el `RecetaViewModel` y lee su estado directamente; no hay
  composable de tarjeta extraído.
- `MainActivity.setContent` está **vacío** y su implementación queda **fuera de alcance**: la UI se
  verificará por `@Preview` y tests instrumentados, no abriendo la app. Hay dos funciones llamadas
  `RecetaPreview` (una en `com.pmdm.recetas`, otra en `...ui.features.receta`), que hoy conviven
  porque están en packages distintos.
- `urlPhoto` ya es `String?` en `Receta`, `RecetaMock` y `RecetaUiState`.
- En `res/drawable/` existe solo `magdalenas.png`; las fotos del enunciado vienen por HTTP desde
  `http://10.0.2.2/recetas/*.png`, no de assets locales.
- El manifest tiene `INTERNET` comentado y ninguna política de cleartext.
- No hay specs previas ni Room/Navigation activas (siguen comentadas en `build.gradle.kts`).

## Goals / Non-Goals

**Goals:**

- Una única identidad por receta que sirva igual para el mock actual y para un futuro `@Entity` de
  Room (sin cambiar la forma del repositorio después).
- Que el cambio deje la app **compilando**: modelo → datos → ViewModel → UI en el mismo PR, porque
  la firma del repositorio rompe a su único consumidor.
- Que la UI sea verificable sin depender de la actividad (previews y tests instrumentados).
- Mantener el patrón UI-State + Eventos del proyecto (sin Hilt, sin inyección).

**Non-Goals:**

- Persistencia real (Room), red (Retrofit), Navigation entre pantallas.
- Animaciones del pager, caché de imágenes ni offline.
- Cambios de tema/colores o soporte de tablet/landscaping más allá de lo que imponga el pager.
- Pintar la UI en `MainActivity.setContent`: la actividad seguirá sin renderizar nada tras este
  cambio.

## Decisions

### 1. Identidad por `id: Int` en el modelo

`RecetaMock`, `Receta` y `RecetaUiState` ganan `id: Int`. El DAO guarda una `MutableList` y
localiza por id.

- *Alternativa descartada — `name` como clave*: no añade campos, pero es frágil (dos recetas con el
  mismo nombre colisionarían) y obliga a renombrar si el enunciado cambia un texto.
- *Alternativa descartada — pasar la lista completa al repositorio*: el ViewModel tendría que
  reconstruir el catálogo entero en cada like; la fuente de verdad se duplicaría en la UI.
- *Alternativa descartada — actualizar por índice de página*: acopla la data layer al pager y
  rompe al cambiar el orden de las recetas.
- Con `id`, el futuro `@Entity` de Room tendrá su `@PrimaryKey` sin rediseñar nada.

### 2. El evento viaja con la receta; la resolución y el replace son por id

La issue #3 pide `OnClickLike(receta: RecetaUiState)`; el id acordado en (1) se usa **dentro** del
ViewModel/repositorio para localizar la receta. Así el enunciado y la decisión de identidad
conviven: la UI no necesita saber el mecanismo de búsqueda.

`RecetaEvent` pasa de `data object` a `data class` con la receta pulsada:
`OnClickLike(receta)`, `OnRemoteLiked(receta)`.

### 3. Sustituir el elemento completo, no mutar likes

En `onRecetaEvent` se localiza la receta por id y se **reemplaza** por el objeto que devuelve el
repositorio. La issue #3 lo explica: si solo se modifica el número de likes, la vista no se
redibuja. El ViewModel sigue siendo la fuente de verdad; el DAO mock no conserva estado propio más
allí de la lista.

### 4. `mutableStateListOf<RecetaUiState>` (SnapshotStateList)

Opción 2 del enunciado, explícitamente **no** la lista inmutable. Se inicializa con
`repository.get().map { it.toRecetaUiState() }` convertida a `MutableList`, y se reemplaza por
índice/`id` con operaciones del snapshot list (`[indice] = nueva`).

- *Alternativa descartada — lista inmutable + `copy`*: obligaría a reasignar la lista entera en
  cada like y a que la UI reciba una lista nueva, con recomposiciones más amplias.

### 5. Repositorio: `get(): List<Receta>` y `updateReceta(receta: Receta): Receta`

El repositorio devuelve la lista y, al actualizar, **devuelve la receta resultante** para que el
ViewModel sustituya el elemento (decisión 3). Es un **BREAKING** de firma; se asume porque este
mismo PR modifica al único consumidor.

### 6. UI: `CardRecipe` extraído y `HorizontalPager` en un `Box`

- `CardRecipe(receta: RecetaUiState, onEvent: (RecetaEvent) -> Unit)` recibe el código actual de
  `Receta` y **no** el ViewModel: la tarjeta no conoce el origen del estado, lo que la hace
  reutilizable y testeable.
- `Receta` (o `RecetaScreen`) recibe la lista y el `onEvent`, y renderiza un `HorizontalPager`
  dentro de un `Box` de altura máxima, con el indicador fuera del área de las páginas. La altura
  finita es necesaria: un pager sin altura explícita dentro de un `Column` no puede medir sus
  páginas.
- No se toca `MainActivity`: la pantalla se ejercita desde los `@Preview`, que se renombran
  (`RecetaScreenPreview`, `CardRecipePreview`) para dejar de compartir nombre al extraer
  `CardRecipe`.

### 7. Indicador de página propio

Compose Foundation no trae un indicador para `HorizontalPager`. Se dibuja una `Row` de marcadores
a partir de `pagerState.pageCount` y `pagerState.currentPage`, resaltando el actual.

- *Alternativa descartada — `TabRow`/`ScrollableTabRow`:* es navegación de pestañas con texto, no
  un indicador de páginas de contenido.
- *Alternativa descartada — `LazyRow` con snap:* pierde el concepto de "página actual" y el
  indicador tendría que deducirse de la posición de scroll.

### 8. Imagen por defecto definida en el propio `AsyncImage`

Un único `AsyncImage` con `placeholder = painterResource(R.drawable.local_dining_24px)` y
`error = painterResource(R.drawable.local_dining_24px)`. En Coil 2.7.0 (versión del proyecto) un
`model` nulo deja el painter en estado vacío, que pinta el `placeholder`; el `error` cubre además
una carga http que falle. No se ramifica con `if (urlPhoto != null)`.

- *Alternativa descartada — rama explícita con `Image` + `painterResource`:* duplica el composable
  y el estado de carga; el comportamiento ya lo da Coil.

El recurso aportado es un **vector de 24dp con `fillColor` blanco**: sobre un fondo claro sería
invisible. Se montará con `colorFilter`/fondo contrastante y escalado al alto de la zona de foto,
no a 24dp sueltos.

### 9. Cleartext acotado a `10.0.2.2`

Se descomenta `INTERNET` y se permite cleartext **solo** para `10.0.2.2` mediante
`res/xml/network_security_config.xml` referenciado desde el manifest.

- *Alternativa descartada — `android:usesCleartextTraffic="true"` global*: desactiva la protección
  para todos los dominios; innecesario y peor práctica.

### 10. Tests

JUnit 4 en `app/src/test/` para DAO (4 recetas, ids únicos, 4ª sin foto, update por id),
repositorio (lista y devolución de la receta actualizada) y conversores
(`toReceta()`, `toRecetaMock()`, `toRecetaUiState()`). El ViewModel es testeable en JVM porque
`mutableStateOf`/snapshot list funcionan fuera del runtime de Android; si el entorno lo impidiera,
el test del replace completo pasa a instrumentado.

## Risks / Trade-offs

- [Las URLs `http://10.0.2.2/...` solo resuelven en emulador] → cleartext acotado a ese host y
  verificación en emulador; en dispositivo físico las fotos no cargarán y se verá la imagen por
  defecto solo cuando falte `urlPhoto`.
- [El vector por defecto es blanco y puede quedar invisible] → contenedor con fondo contrastante o
  `ColorFilter` (decisión 8).
- [BREAKING en `RecetaRepository` deja `:app` sin compilar entre tareas] → las tareas de modelo,
  data y ViewModel se cierran en un mismo commit verde (`./gradlew :app:assembleDebug` +
  `:app:testDebugUnitTest`) antes de tocar la UI.
- [Sustituir el objeto completo puede descartar datos locales de la receta] → el ViewModel es la
  única fuente de verdad del estado; el DAO mock no guarda nada derivado.
- [`setContent` sigue vacío y la feature no se podrá verificar abriendo la app] → verificación por
  `@Preview` (render del preview con la tool de previews) y tests instrumentados de Compose.
- [El `placeholder` de Coil depende del comportamiento con `model` nulo de la versión] → fijado a
  Coil 2.7.0 del proyecto y comprobado en preview/test con la receta 4.
- [Dos `RecetaPreview` con el mismo nombre en packages distintos] → renombrar al extraer
  `CardRecipe`, para que los previews no se confundan al editar.

## Migration Plan

No hay datos persistentes que migrar (fuente mock). El orden de aplicación es modelo → data →
ViewModel → UI → manifest/recursos, con build verde tras cada bloque. Rollback: revert del PR, sin
efectos residuales en dispositivo más allá de la reinstalación de la APK anterior.

## Open Questions

- ¿El servidor `10.0.2.2` del curso ya sirve las cuatro imágenes (`magdalenas.png`, `pan.png`,
  `ensalada.png`)? No cambia specs ni tareas: solo afecta a la verificación manual de las fotos.
Ninguna: la eliminación de `res/drawable/magdalenas.png` ya está decidida y tiene tarea propia.