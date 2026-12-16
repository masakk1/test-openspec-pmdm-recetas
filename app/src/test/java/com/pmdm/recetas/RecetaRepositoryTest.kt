package com.pmdm.recetas

import com.pmdm.recetas.data.RecetaRepository
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotSame
import org.junit.Test

/** Tests del repositorio: catálogo completo y actualización por id. */
class RecetaRepositoryTest {

    @Test
    fun `get devuelve el catálogo completo`() {
        val recetas = RecetaRepository().get()
        assertEquals(4, recetas.size)
        assertEquals(listOf(1, 2, 3, 4), recetas.map { it.id })
    }

    @Test
    fun `updateReceta localiza por id y devuelve la receta actualizada`() {
        val repositorio = RecetaRepository()
        val original = repositorio.get().first { it.id == 2 }
        val actualizada = repositorio.updateReceta(original.copy(likes = original.likes + 1))

        assertEquals(original.id, actualizada.id)
        assertEquals(original.likes + 1, actualizada.likes)
        // La receta del catálogo refleja la actualización.
        assertEquals(actualizada, repositorio.get().first { it.id == 2 })
    }

    @Test
    fun `la actualización no altera las demás recetas`() {
        val repositorio = RecetaRepository()
        val antes = repositorio.get()
        val original = antes.first { it.id == 3 }
        repositorio.updateReceta(original.copy(liked = true, likes = original.likes + 1))

        val despues = repositorio.get().filter { it.id != 3 }
        val anterioresOtras = antes.filter { it.id != 3 }
        assertEquals(anterioresOtras, despues)
        assertNotSame(antes.first { it.id == 3 }, repositorio.get().first { it.id == 3 })
    }
}