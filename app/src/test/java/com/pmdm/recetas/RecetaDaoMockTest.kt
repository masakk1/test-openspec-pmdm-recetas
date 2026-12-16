package com.pmdm.recetas

import com.pmdm.recetas.data.mocks.RecetaDaoMock
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tests del DAO simulado: catálogo de 4 recetas con ids únicos. */
class RecetaDaoMockTest {

    @Test
    fun `el dao devuelve cuatro recetas con ids únicos`() {
        val recetas = RecetaDaoMock().get()
        assertEquals(4, recetas.size)
        assertEquals(4, recetas.map { it.id }.toSet().size)
    }

    @Test
    fun `la cuarta receta es el caldo de almendras y no tiene foto`() {
        val cuarta = RecetaDaoMock().get().first { it.id == 4 }
        assertEquals("Caldo de almendras, pasas y calabaza", cuarta.name)
        assertNull(cuarta.urlPhoto)
    }
}