# Proposal

## Why

La app solo muestra **una** receta fija (magdalenas) y el `RecetaDaoMock` guarda un único
`RecetaMock`, de modo que no hay lista que recorrer ni forma de distinguir una receta de otra.
La feature #1 (*Lista de recetas con HorizontalPager*) necesita que el modelo identifique cada
receta y que la capa de datos exponga las 4 recetas del enunciado; sobre esa base se apoyan el
ViewModel (#3) y la UI con pager (#4).

Nota de alcance: `MainActivity.setContent` está vacío hoy, pero **pintar la actividad queda fuera
de este cambio**; la UI se verifica por `@Preview` y tests instrumentados.

## What Changes

Fusión de las tres sub-issues de la feature #1 en un único cambio:

- **Modelo (#2)**: añadir `id: Int` a `RecetaMock`, `Receta` y `RecetaUiState`. `urlPhoto` ya es
  nullable en los tres tipos, no requiere cambios.
- **Data layer (#2)**: `RecetaDaoMock` pasa de un objeto a una lista con las 4 recetas del
  enunciado (la 4ª, *Caldo de almendras, pasas y calabaza*, con `urlPhoto = null`).
  `RecetaRepository` devuelve `List<Receta>` y actualiza **por id** en lugar de sustituir "la"
  receta. **BREAKING**: cambia la firma de `RecetaRepository.get()` y `updateReceta()`.
- **ViewModel (#3)**: `RecetaViewModel` pasa de un `RecetaUiState` suelto a
  `mutableStateListOf<RecetaUiState>()`, y `RecetaEvent` pasa a llevar la receta pulsada
  (`OnClickLike(receta)`, etc.). Al procesar el evento, la receta del estado se **sustituye
  completa** por la que devuelve el repositorio.
- **UI (#4)**: extraer `CardRecipe(receta, onEvent)` desde `Receta`, renderizar un
  `HorizontalPager` con la lista dentro de un `Box` de altura máxima, añadir el page indicator y
  usar la imagen por defecto `local_dining_24px` cuando `urlPhoto` es nulo.
- **Red de datos y permisos**: descomentar `INTERNET` en el manifest y permitir cleartext para
  `10.0.2.2`, sin lo cual ninguna `urlPhoto` (http) se carga.
- **Recursos**: añadir el recurso por defecto `local_dining_24px` (vector XML ya aportado) y
  **borrar `res/drawable/magdalenas.png`**, que hoy no se usa porque las fotos se cargan por HTTP
  desde `10.0.2.2`.

Fuera de alcance: persistencia real (Room), red (Retrofit), navegación entre pantallas y pintar la
UI en `MainActivity.setContent` (la actividad seguirá sin renderizar nada).

## Capabilities

### New Capabilities

El proyecto aún no tiene specs (`openspec list --specs` está vacío), así que ambas son nuevas:

- `catalogo-recetas`: el catálogo de recetas que la app ofrece y su contrato de datos. Cubre el
  modelo de dominio identificado por `id`, cómo se expone una receta sin foto y qué se devuelve al
  actualizar una receta concreta. No fija cuántas recetas hay: eso pertenece a la fuente de datos.
- `navegacion-recetas`: cómo se presentan y se recorren esas recetas. Cubre la tarjeta de receta,
  el pager horizontal, el indicador de página, la imagen por defecto cuando falta foto y el efecto
  del "me gusta" sobre la receta visible. La responsabilidad de cada capability es disjointa: el
  catálogo describe el dato, la navegación describe lo que la pantalla muestra y cómo responde.

### Modified Capabilities

Ninguna: no hay specs previas que cambien.

## Impact

- **Código**: `models/Receta.kt`, `data/mocks/RecetaMock.kt`, `data/mocks/RecetaDaoMock.kt`,
  `data/RepositoryConverter.kt`, `data/RecetaRepository.kt`,
  `ui/features/receta/RecetaUiState.kt`, `ui/features/receta/RecetaEvent.kt`,
  `ui/features/receta/RecetaViewModel.kt`, `ui/features/receta/Receta.kt` (y nuevo composable de
  tarjeta). `MainActivity.kt` **no** se modifica.
- **Recursos y manifest**: `res/drawable/local_dining_24px.xml` (recurso nuevo), borrado de
  `res/drawable/magdalenas.png` y `AndroidManifest.xml` (permiso `INTERNET` +
  `network_security_config.xml` para cleartext).
- **Dependencias**: ninguna nueva. `HorizontalPager` y el state list vienen de Compose
  Foundation, ya disponibles.
- **Tests**: los tests unitarios de modelo, DAO, repositorio y conversores; los de UI/Compose
  quedan limitados a lo verificable sin dispositivo.
- **Riesgos**: las URLs son `http://10.0.2.2/...` (emulador); si se prueba en un dispositivo
  físico las imágenes no resolverán. El cleartext debe limitarse a `10.0.2.2` y no activarse a
  nivel global.