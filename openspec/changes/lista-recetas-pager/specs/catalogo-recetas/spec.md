# Spec Delta

## Purpose

Define el catálogo de recetas que la app ofrece y su contrato de datos: cómo se identifica cada
receta, cómo se expone una receta sin fotografía y qué se devuelve al actualizar una receta
concreta. Cuántas recetas hay es un detalle de la fuente de datos, no de este contrato; lo que la
pantalla muestra y cómo responde a las interacciones se describe en `navegacion-recetas`.

## ADDED Requirements

### Requirement: Catálogo con recetas identificables

El sistema SHALL exponer las recetas disponibles del catálogo, cada una con un identificador único
estable, de modo que cualquier receta pueda distinguirse del resto.

#### Scenario: Se consulta el catálogo

- **WHEN** se consulta el catálogo de recetas
- **THEN** el sistema devuelve las recetas disponibles, cada una con su identificador propio

#### Scenario: Los identificadores no se repiten

- **WHEN** se comparan los identificadores de las recetas del catálogo
- **THEN** todos ellos son distintos entre sí

### Requirement: Receta sin fotografía

El catálogo SHALL poder representar una receta sin fotografía, exponiéndola sin dirección de foto
y sin forzar una imagen inventada.

#### Scenario: Una receta del catálogo carece de foto

- **WHEN** se consulta una receta que no tiene fotografía
- **THEN** el sistema la devuelve sin dirección de foto, conservando el resto de sus datos

### Requirement: Actualización devuelve el estado resultante de la receta

Cuando se solicite la actualización de una receta, el sistema SHALL devolver esa receta con sus
datos ya actualizados, conservando su identificador.

#### Scenario: La actualización devuelve la receta actualizada

- **WHEN** se actualiza una receta
- **THEN** el sistema devuelve esa receta con sus datos actualizados

#### Scenario: La identidad se conserva al actualizar

- **WHEN** se actualiza una receta
- **THEN** la receta devuelta mantiene el identificador con el que fue pedida