# AGENTS.md

Guía para agentes de código que trabajen en este repositorio.

> [!IMPORTANT]
> **TODO el código se escribe en español.** Nombres de clases, funciones, variables, paquetes (excepto palabras clave del lenguaje), comentarios, cadenas de UI y documentación deben estar en español. Sigue los patrones ya existentes en el proyecto (p. ej. `Receta`, `RecetaViewModel`, `onLiked`).

## Resumen del proyecto

Aplicación Android **"recetas"**: una app educativa (curso PMDM – IES Balmis) que muestra recetas de cocina.

- **Lenguaje:** Kotlin 2.0.20, Java 17 (jvmTarget 17)
- **UI:** Jetpack Compose con Material 3 (BOM 2024.09.02)
- **AGP:** 8.6.0 · `compileSdk`/`targetSdk` 34 · `minSdk` 28
- **Namespace / applicationId:** `com.pmdm.recetas`
- **Módulos Gradle:** único módulo `:app`
- **Dependencias clave:** librerías propias del curso `com.github.pmdmiesbalmis:components` y `utilities` (v24.1, desde JitPack), `kotlinx-datetime`, `coil-compose`, `kotlin-parcelize`, `kotlinx-serialization`
- **Gestión de estado:** patrón UI-State + Eventos (estilo MVVM con `mutableStateOf`, sin Hilt; Hilt, Room, Retrofit y Navigation están definidos en `libs.versions.toml` pero comentados en `app/build.gradle.kts`, listos para activarse)
- **Workflow:** el proyecto usa **OpenSpec** (directorio `openspec/` con `specs/` y `changes/`) para gestión de cambios y especificaciones

## Arquitectura

```
app/src/main/java/com/pmdm/recetas/
├── MainActivity.kt          # ComponentActivity + enableEdgeToEdge()
├── models/                  # Modelos de dominio (Receta.kt)
├── data/                    # RecetaRepository, RepositoryConverter, mocks (DAO simulado)
│   └── mocks/               # RecetaMock, RecetaDaoMock — datos de prueba
└── ui/
    ├── theme/               # Theme, Color, Type de Compose
    ├── features/receta/     # Receta.kt (Composable), RecetaViewModel, RecetaUiState, RecetaEvent
    └── composables/         # Componentes reutilizables (p. ej. ButtonLike)
```

Convenciones del patrón de estado (importante, replicar en nuevas features):

- **`XUiState`**: `data class` inmutable con valores por defecto; funciones de extensión `toX()` / `toXUiState()` para convertir entre modelo de dominio y estado de UI (`data/RepositoryConverter.kt`, `RecetaUiState.kt`).
- **`XEvent`**: `sealed class`/enum de eventos que el ViewModel procesa en `onXEvent(evento: XEvent)`.
- **ViewModel**: expone `var xUiState by mutableStateOf(...)` y actualiza con `copy(...)`.
- Los datos actuales son **mocks** (`RecetaDaoMock`); al integrar una fuente real (Room/API), mantener la misma interfaz del repositorio.

## Comandos de configuración y desarrollo

- Sincronizar dependencias: `./gradlew --refresh-dependencies` (requiere acceso a JitPack para las librerías del curso)
- Construir la app debug: `./gradlew :app:assembleDebug`
- Construir release: `./gradlew :app:assembleRelease` (minify desactivado actualmente; ver `proguard-rules.pro`)
- Instalar en dispositivo/emulador: `./gradlew :app:installDebug`
- Limpieza: `./gradlew clean`

> [!NOTE]
> Usa siempre `./gradlew` (wrapper incluido); no asumas una instalación global de Gradle.

## Pruebas

- Unit tests (JUnit 4): `./gradlew :app:testDebugUnitTest`
- Tests instrumentados (Espresso + Compose UI test): `./gradlew :app:connectedDebugAndroidTest`
- Ejecutar una clase concreta: `./gradlew :app:testDebugUnitTest --tests com.pmdm.recetas.ExampleUnitTest`
- Tests unitarios en `app/src/test/`, instrumentados en `app/src/androidTest/`
- Añade o actualiza tests para el código que modifices, aunque no te lo pidan.

## Estilo de código

- **Idioma: español** en identifiers, comentarios y textos de UI (ver aviso inicial).
- Kotlin idiomático; Compose para toda la UI (no hay vistas XML; `themes.xml` solo define el tema base de la Activity).
- Un archivo por composable cuando aporta contexto (p. ej. `Receta.kt`); componentes compartidos en `ui/composables/`.
- Nombres: clases y componentes en PascalCase en español (`Receta`, `RecetaViewModel`, `ButtonLike`); funciones y variables en camelCase (`onRecetaEvent`, `recetaUiState`).
- Parámetros de función documentados en KDoc cuando la lógica no es obvia; comentarios también en español.
- Imports explícitos; evitar wildcards.
- Versiones de dependencias **solo** en `gradle/libs.versions.toml` (accessors `libs.…`), nunca hardcodeadas en `build.gradle.kts`.
- Las dependencias comentadas en `app/build.gradle.kts` (Hilt, KSP, Room, Retrofit, Navigation) forman parte del plan del curso: no las borres; descomenta junto con su plugin cuando se activen.

## OpenSpec (workflow de cambios)

El directorio `openspec/` sigue el workflow **spec-driven**:

- `openspec/specs/`: especificaciones actuales (aún vacías).
- `openspec/changes/`: propuestas de cambio activas y `changes/archive/` para cambios finalizados.
- `openspec/config.yaml`: esquema `spec-driven`. Al generar artefactos OpenSpec, redáctalos **en español**.
- Skills de OpenSpec disponibles en `.agents/skills/` (`openspec-propose`, `openspec-apply-change`, `openspec-archive-change`, etc.); úsalas cuando el usuario pida "openspec" o pida proponer/aplicar/archivear cambios.

Ciclo de vida de un cambio (en este orden, un skill por paso):

1. **propose** (`openspec-propose`): genera propuesta, specs delta, diseño y tareas en `openspec/changes/<nombre>/`.
2. **apply** (`openspec-apply-change`): implementa las tareas de `tasks.md` en el código.
3. **archive** (`openspec-archive-change`): fusiona los delta specs en `openspec/specs/` y mueve el cambio a `changes/archive/`.

Reglas para agentes:

- **No implementes código de un cambio sin que exista su carpeta en `openspec/changes/`** ni sin tareas escritas.
  - **Excepción (fixes triviales):** correcciones de typos, comentarios, formato o cambios que no alteran el comportamiento ni los specs se pueden implementar directamente, sin carpeta de cambio.
- No edites `openspec/specs/` directamente: se actualiza al archivear (o con `openspec-sync-specs` si se quiere sincronizar antes).
- Tras modificar un cambio, valida que sigue bien formado con `openspec validate "<nombre>"`.

Comandos útiles del CLI (`openspec`, v2.x instalado vía Homebrew):

- `openspec list`: cambios activos · `openspec list --specs`: specs actuales
- `openspec status --change "<nombre>"`: en qué punto está un cambio
- `openspec show "<nombre>"`: leer el contenido de un cambio o spec
- `openspec validate "<nombre>"` / `openspec validate --all`: comprobar formato
- `openspec doctor`: diagnóstico si algo falla

> [!NOTE]
> El contexto que leen los agentes al generar artefactos se define en `context:` de `openspec/config.yaml`; si algo debe saber todo agente sobre este proyecto, prefíjelo allí (en español) además de en este archivo.

## Convenciones de Git

### Commits

Usa Conventional Commits: `tipo: descripción` (sin alcance; de momento no usamos scopes)

- Tipos estándar: `feat`, `fix`, `docs`, `refactor`, `test`, `chore`, `ci`, `build`, `perf`
- Tipo propio del proyecto: `spec` — para todo el trabajo de OpenSpec (propuestas, specs delta, tasks, archive). Es una extensión válida de CC: la especificación solo afecta a versionado con `feat` y `fix`, y el resto de tipos están permitidos. Ten en cuenta que herramientas tipo commitlint rechazarán `spec` salvo que se añada a su configuración (`type-enum`).
- Mensaje en español, en imperativo, en minúsculas, sin punto final y de menos de 72 caracteres.
- Ejemplos:
  - `feat: añade pantalla de detalle de receta`
  - `spec: añade propuesta de la pantalla de login`
  - `spec: archivea el cambio de autenticación`
  - `fix: corrige el contador de likes al deslikear`
- Cambios incompatibles (breaking changes): añade `!` tras el tipo, p. ej. `feat!: ...`

### Ramas

Formato: `tipo/<issue>-<nombre-en-kebab-case>`, usando los mismos tipos que los commits.

- Rama de feature: `feat/12-pantalla-login`
- Las ramas secundarias usan guiones, nunca un segundo slash:
  `feat/12-pantalla-login-spec`
- Trabajo sin issue ni cambio de OpenSpec: `chore/setup-openspec`
- Las ramas secundarias se crean desde la rama de feature y se fusionan de vuelta en ella mediante PR.
  Solo la rama de feature se fusiona en `main`.

## Reglas estrictas de Git y seguridad

- **Nunca hagas push a `main`, force-push, ni fusiones PRs** salvo que te lo pidan explícitamente.
- **No hagas commit ni push salvo que te lo pidan.**
- **Nunca hagas commit de secretos ni archivos `.env`.**

> [!IMPORTANT]
> Excepción única al push directo a `main`: commits excepcionales para subir **planning** o **dailies** (reuniones diarias).
> Todo lo demás requiere PR, incluidos `PROJECT.md` y cualquier archivo de `docs/` — esos siguen la regla de no commitear en `main` sin PR.

## Consideraciones de build y despliegue

- Salida: `app/build/outputs/apk/debug/app-debug.apk`
- El release **no** tiene minificación activada (`isMinifyEnabled = false`); si se activa, revisar `app/proguard-rules.pro`.
- `packaging.resources.excludes` incluye `/META-INF/{AL2.0,LGPL2.1}`; mantenerlo.
- Repositorios en `settings.gradle.kts`: Google, Maven Central y **JitPack** (obligatorio para `com.github.pmdmiesbalmis`). `FAIL_ON_PROJECT_REPOS`: no declares repositorios en el módulo.

## Notas adicionales

- `MainActivity` usa `enableEdgeToEdge()`; ten en cuenta los insets al crear layouts nuevos.
- Hay un `@Preview` (`RecetaPreview`) en `MainActivity.kt` que instancia `RecetaViewModel` directamente: útil para validar la UI sin dispositivo.
- Imágenes de recetas se cargan con Coil (`coil-compose`); las URLs van en `urlPhoto`.
- Este documento es vivo: actualízalo a medida que el proyecto evolucione (p. ej., al activar Room/Hilt/Navigation).