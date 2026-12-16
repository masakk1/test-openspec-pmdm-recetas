package com.pmdm.recetas.data

import com.pmdm.recetas.data.mocks.RecetaMock
import com.pmdm.recetas.models.Receta

fun RecetaMock.toReceta() = Receta(
    id = id,
    name = name,
    description = description,
    chef = chef,
    urlPhoto = urlPhoto,
    likes = likes,
    liked = liked
)

fun Receta.toRecetaMock() = RecetaMock(
    id = id,
    name = name,
    description = description,
    chef = chef,
    urlPhoto = urlPhoto,
    likes = likes,
    liked = liked
)