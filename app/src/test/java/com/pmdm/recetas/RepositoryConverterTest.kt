package com.pmdm.recetas

import com.pmdm.recetas.data.mocks.RecetaMock
import com.pmdm.recetas.data.toReceta as mockAReceta
import com.pmdm.recetas.data.toRecetaMock
import com.pmdm.recetas.models.Receta
import com.pmdm.recetas.ui.features.receta.RecetaUiState
import com.pmdm.recetas.ui.features.receta.toReceta
import com.pmdm.recetas.ui.features.receta.toRecetaUiState
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

/** Tests de conversión ida y vuelta entre [RecetaMock], [Receta] y [RecetaUiState]. */
class RepositoryConverterTest {

    private val mockConFoto = RecetaMock(
        id = 1,
        name = "Magdalenas de la abuela",
        description = "Fabulosas magdalenas con pepitas de chocolate y un suave sabor a naranja.",
        chef = "Carlos Arguiñano",
        urlPhoto = "http://10.0.2.2/recetas/magdalenas.png",
        likes = 8,
        liked = false
    )

    private val recetaSinFoto = Receta(
        id = 4,
        name = "Caldo de almendras, pasas y calabaza",
        description = "Estupenda sopa vejetal de invierno, con un sabor exótico inmejorable",
        chef = "Mohamed Aldalay",
        urlPhoto = null,
        likes = 12,
        liked = false
    )

    @Test
    fun `mock a receta y vuelta conserva todos los datos incluido el id`() {
        val receta = mockConFoto.mockAReceta()
        assertEquals(mockConFoto.id, receta.id)
        assertEquals(mockConFoto.name, receta.name)
        assertEquals(mockConFoto.urlPhoto, receta.urlPhoto)
        assertEquals(mockConFoto.likes, receta.likes)
        assertEquals(mockConFoto, receta.toRecetaMock())
    }

    @Test
    fun `receta sin foto conserva urlPhoto nula al convertir a mock y a uiState`() {
        val mock = recetaSinFoto.toRecetaMock()
        assertNull(mock.urlPhoto)
        val uiState = recetaSinFoto.toRecetaUiState()
        assertNull(uiState.urlPhoto)
        assertEquals(recetaSinFoto.id, uiState.id)
        assertEquals(recetaSinFoto, uiState.toReceta())
    }

    @Test
    fun `uiState a receta y vuelta conserva todos los datos incluido el id`() {
        val uiState = RecetaUiState(
            id = 2,
            name = "Pan casero con tomates secos",
            description = "Novedoso pan casero con un estimulante sabor a tomates secos",
            chef = "Carlos Arguiñano",
            urlPhoto = "http://10.0.2.2/recetas/pan.png",
            likes = 3,
            liked = true
        )
        val receta = uiState.toReceta()
        assertEquals(uiState.id, receta.id)
        assertEquals(uiState.liked, receta.liked)
        assertEquals(uiState, receta.toRecetaUiState())
    }
}