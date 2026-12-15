# Spec Delta

## Purpose

Describe cómo se presentan y se recorren las recetas del catálogo en pantalla: la tarjeta de cada
receta, la navegación horizontal entre ellas, el indicador de página y el recurso que se muestra
cuando una receta no tiene fotografía.

## ADDED Requirements

### Requirement: Tarjeta de receta

Cada receta SHALL presentarse en una tarjeta que muestre su fotografía, su nombre, su descripción,
su autor y su control de "me gusta" con el número de likes.

#### Scenario: Se muestra una receta completa

- **WHEN** una receta se presenta en pantalla
- **THEN** la tarjeta muestra su foto, nombre, descripción, autor y el contador de likes

### Requirement: Navegación horizontal entre recetas

La app SHALL permitir desplazarse entre las recetas del catálogo mediante un desplazamiento
horizontal, mostrando una receta por página y empezando en la primera.

#### Scenario: Apertura de la app

- **WHEN** el usuario abre la app
- **THEN** se muestra la primera receta del catálogo

#### Scenario: Desplazamiento a la siguiente receta

- **WHEN** el usuario desliza horizontalmente
- **THEN** se muestra la siguiente receta del catálogo

#### Scenario: Se llega a la última receta

- **WHEN** el usuario sigue deslizando desde la penúltima receta
- **THEN** se muestra la última receta del catálogo y no aparece una página vacía

### Requirement: Indicador de página

La app SHALL indicar en qué página del catálogo se encuentra el usuario y cuántas páginas hay en
total.

#### Scenario: El indicador refleja la página visible

- **WHEN** el usuario se desplaza a otra receta
- **THEN** el indicador resalta la posición correspondiente a la receta visible

### Requirement: Imagen por defecto sin fotografía

Cuando una receta no tenga fotografía, la app SHALL mostrar un recurso de imagen por defecto en
lugar del área de la foto.

#### Scenario: Receta sin foto

- **WHEN** se presenta una receta sin fotografía
- **THEN** la tarjeta muestra la imagen por defecto en el hueco de la foto

#### Scenario: Receta con foto

- **WHEN** se presenta una receta con fotografía
- **THEN** la tarjeta muestra la fotografía de la receta

### Requirement: El "me gusta" afecta a la receta visible

Cuando el usuario pulse el control de "me gusta", la app SHALL alterar únicamente la receta
presentada, y el control SHALL reflejar el estado de esa receta.

#### Scenario: Se pulsa el control de "me gusta"

- **WHEN** el usuario pulsa el control en la receta visible
- **THEN** el contador de esa receta cambia y el control muestra el estado pulsado

#### Scenario: Las demás recetas no se ven afectadas

- **WHEN** el usuario pulsa el control en la receta visible
- **THEN** al desplazarse a otra receta, esta conserva sus propios likes y su estado previo

### Requirement: Simulación de otro usuario

La app SHALL poder aplicar un "me gusta" procedente de otro usuario a una receta concreta, sin
alterar el resto del catálogo.

#### Scenario: Otro usuario pulsa "me gusta"

- **WHEN** se aplica un "me gusta" externo a una receta
- **THEN** solo el contador de esa receta aumenta y su estado de "me gusta" propio no cambia