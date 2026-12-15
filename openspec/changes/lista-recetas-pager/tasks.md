# Tasks

## 1. Modelo con identidad

- [ ] 1.1 Añadir `id: Int` a `RecetaMock`, `Receta` y `RecetaUiState` y completar los conversores
  (`toReceta()`, `toRecetaMock()`, `toRecetaUiState()`); verificar con `./gradlew
  :app:assembleDebug` en verde.
- [ ] 1.2 Añadir tests de conversión ida y vuelta (`RecetaMock` ↔ `Receta` ↔ `RecetaUiState`,
  incluido `id` y `urlPhoto` nulo); verificar que pasan con `./gradlew :app:testDebugUnitTest`.

## 2. Capa de datos con las 4 recetas

- [ ] 2.1 Convertir `RecetaDaoMock` en una lista con las 4 recetas del enunciado (ids 1-4; la 4ª,
  *Caldo de almendras, pasas y calabaza*, con `urlPhoto = null`); verificar con tests del DAO:
  4 recetas, ids únicos y la 4ª sin foto (`./gradlew :app:testDebugUnitTest`).
- [ ] 2.2 Cambiar `RecetaRepository` a `get(): List<Receta>` y `updateReceta(receta: Receta): Receta`
  localizando y sustituyendo por `id`; verificar con tests del repositorio: devuelve la lista y la
  actualización no altera las demás recetas.

## 3. ViewModel con lista observable

- [ ] 3.1 Sustituir el `RecetaUiState` suelto por `mutableStateListOf<RecetaUiState>()` inicializado
  desde el repositorio; verificar que `:app` compila (`./gradlew :app:assembleDebug`) y que un test
  carga las 4 recetas en el estado.
- [ ] 3.2 Convertir `RecetaEvent` en eventos con la receta pulsada (`OnClickLike(receta)`,
  `OnRemoteLiked(receta)`) y, en `onRecetaEvent`, localizar por `id` y **sustituir la receta
  completa** por la que devuelve el repositorio; verificar con test de ViewModel: el like afecta solo
  a la receta pulsada y el elemento se sustituye entero (`./gradlew :app:testDebugUnitTest`).

## 4. Recursos y red

- [ ] 4.1 Copiar `local_dining_24px.xml` (vector 24dp aportado) a
  `app/src/main/res/drawable/`; verificar que el recurso resuelve desde `R.drawable`.
- [ ] 4.2 Borrar `app/src/main/res/drawable/magdalenas.png` (no se usa, las fotos vienen por HTTP);
  verificar que no queda ninguna referencia al recurso y que `./gradlew :app:assembleDebug` compila.
- [ ] 4.3 Descomentar `INTERNET` en `AndroidManifest.xml` y añadir
  `res/xml/network_security_config.xml` con cleartext permitido solo para `10.0.2.2`; verificar en
  preview/test que una `urlPhoto` http se solicita (sin cleartext global).

## 5. UI con pager

- [ ] 5.1 Extraer `CardRecipe(receta: RecetaUiState, onEvent: (RecetaEvent) -> Unit)` desde `Receta`,
  moviendo foto, nombre, descripción, chef y `ButtonLike`; verificar con su `@Preview` y con la
  compilación.
- [ ] 5.2 Renderizar la lista en un `HorizontalPager` dentro de un `Box` de altura máxima, empezando
  en la página 0; verificar en emulador el desplazamiento entre las 4 recetas y que no hay página
  vacía tras la última.
- [ ] 5.3 Añadir el indicador de página a partir de `pagerState.pageCount` / `currentPage`; verificar
  en emulador que resalta la posición de la receta visible.
- [ ] 5.4 Definir la imagen por defecto en el propio `AsyncImage`: `placeholder` y `error` con
  `local_dining_24px`, escalada al alto de la zona de foto y con `colorFilter`/fondo contrastante
  para que el vector blanco se vea; verificar en el preview de la receta 4 (`urlPhoto = null`) que se
  muestra la imagen por defecto y que la receta con foto muestra su foto.
- [ ] 5.5 Renombrar los dos `RecetaPreview` existentes (`RecetaScreenPreview`, `CardRecipePreview`)
  al extraer `CardRecipe`; **no** se toca `MainActivity.setContent` (fuera de alcance); verificar que
  ambos previews renderizan con nombres distintos.
- [ ] 5.6 Añadir tests de Compose UI (instrumentados) para la tarjeta y el pager: 4 páginas,
  indicador y receta sin foto con imagen por defecto; verificar con
  `./gradlew :app:connectedDebugAndroidTest`.

## 6. Verificación de integración

- [ ] 6.1 Verificación de integración sin abrir la actividad: ejecutar `./gradlew
  :app:assembleDebug`, `./gradlew :app:testDebugUnitTest` y `./gradlew
  :app:connectedDebugAndroidTest`; comprobar en los tests de Compose y en los previews que se
  recorren las 4 recetas, que el like afecta solo a la receta pulsada y que las demás conservan sus
  datos (criterio de aceptación de la feature #1 cubierto en lo verificable sin `setContent`).

## Workflow follow-up

- Crear la rama `feat/1-lista-recetas-pager` desde `main` y abrir PR (sin fusionar ni commitear en
  `main` salvo petición explícita).
- Commits en Conventional Commits en español: `feat: ...` para el código y `spec: ...` para los
  artefactos de OpenSpec.
- Archivear el cambio (`openspec-archive-change`) cuando el PR esté revisado, para fusionar los delta
  specs en `openspec/specs/`.