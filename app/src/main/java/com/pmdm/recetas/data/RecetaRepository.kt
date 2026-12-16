package com.pmdm.recetas.data

import com.pmdm.recetas.data.mocks.RecetaDaoMock
import com.pmdm.recetas.models.Receta

class RecetaRepository {
    val dao = RecetaDaoMock()

    /** Devuelve el catálogo completo de recetas. */
    fun get(): List<Receta> = dao.get().map { it.toReceta() }

    /**
     * Actualiza la receta con el mismo id que [recetaRemota] y devuelve la receta resultante.
     */
    fun updateReceta(recetaRemota: Receta): Receta =
        dao.updateReceta(recetaRemota.toRecetaMock()).toReceta()
}