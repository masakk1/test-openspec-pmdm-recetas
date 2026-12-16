package com.pmdm.recetas

import com.pmdm.recetas.ui.features.receta.RecetaEvent
import com.pmdm.recetas.ui.features.receta.RecetaViewModel
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotSame
import org.junit.Test

/** Tests del ViewModel: lista observable y sustitución de la receta pulsada. */
class RecetaViewModelTest {

    @Test
    fun `el estado inicial carga las cuatro recetas del catálogo`() {
        val viewModel = RecetaViewModel()
        assertEquals(4, viewModel.recetasUiState.size)
        assertEquals(listOf(1, 2, 3, 4), viewModel.recetasUiState.map { it.id })
    }

    @Test
    fun `el like afecta solo a la receta pulsada y la sustituye entera`() {
        val viewModel = RecetaViewModel()
        val pulsada = viewModel.recetasUiState.first { it.id == 1 }
        val otrasAntes = viewModel.recetasUiState.filter { it.id != 1 }

        viewModel.onRecetaEvent(RecetaEvent.OnClickLike(pulsada))

        val nueva = viewModel.recetasUiState.first { it.id == 1 }
        // El elemento se sustituye completo: mismo id, datos conservados y like aplicado.
        assertEquals(pulsada.copy(liked = true, likes = pulsada.likes + 1), nueva)
        assertNotSame(pulsada, nueva)
        // Las demás recetas conservan sus datos.
        assertEquals(otrasAntes, viewModel.recetasUiState.filter { it.id != 1 })
    }

    @Test
    fun `el unlike devuelve el estado anterior de la receta pulsada`() {
        val viewModel = RecetaViewModel()
        val pulsada = viewModel.recetasUiState.first { it.id == 1 }
        viewModel.onRecetaEvent(RecetaEvent.OnClickLike(pulsada))
        viewModel.onRecetaEvent(
            RecetaEvent.OnClickLike(viewModel.recetasUiState.first { it.id == 1 })
        )
        val deVuelta = viewModel.recetasUiState.first { it.id == 1 }
        assertEquals(pulsada, deVuelta)
        assertFalse(deVuelta.liked)
    }

    @Test
    fun `otro usuario pulsa like sin alterar el estado propio ni el resto del catálogo`() {
        val viewModel = RecetaViewModel()
        val otrasAntes = viewModel.recetasUiState.filter { it.id != 3 }
        val pulsada = viewModel.recetasUiState.first { it.id == 3 }

        viewModel.onRecetaEvent(RecetaEvent.OnRemoteLiked(pulsada))

        val nueva = viewModel.recetasUiState.first { it.id == 3 }
        assertEquals(pulsada.likes + 1, nueva.likes)
        // El estado de "me gusta" propio no cambia.
        assertEquals(pulsada.liked, nueva.liked)
        assertEquals(otrasAntes, viewModel.recetasUiState.filter { it.id != 3 })
    }
}