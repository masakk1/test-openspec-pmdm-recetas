package com.pmdm.recetas.ui.features.receta

import androidx.compose.runtime.mutableStateListOf
import androidx.lifecycle.ViewModel
import com.pmdm.recetas.data.RecetaRepository

class RecetaViewModel : ViewModel() {
    private val repository = RecetaRepository()

    /** Lista observable de recetas; el ViewModel es la fuente de verdad del estado. */
    val recetasUiState = mutableStateListOf<RecetaUiState>()

    init {
        recetasUiState.addAll(repository.get().map { it.toRecetaUiState() })
    }

    /**
     * Localiza la receta por id y sustituye el elemento completo por el que
     * devuelve el repositorio, para que la vista se redibuje.
     */
    private fun sustituirReceta(nuevaReceta: RecetaUiState) {
        val indice = recetasUiState.indexOfFirst { it.id == nuevaReceta.id }
        if (indice >= 0) {
            recetasUiState[indice] = nuevaReceta
        }
    }

    fun onRecetaEvent(evento: RecetaEvent) {
        when (evento) {
            is RecetaEvent.OnClickLike -> {
                val receta = evento.receta
                val actualizada = repository.updateReceta(
                    receta.toReceta().copy(
                        liked = !receta.liked,
                        likes = receta.likes + if (receta.liked) -1 else 1
                    )
                )
                sustituirReceta(actualizada.toRecetaUiState())
            }

            is RecetaEvent.OnRemoteLiked -> {
                val receta = evento.receta
                // Otro usuario pulsa like: solo aumenta el contador; el estado propio no cambia.
                val actualizada = repository.updateReceta(
                    receta.toReceta().copy(likes = receta.likes + 1)
                )
                sustituirReceta(actualizada.toRecetaUiState())
            }
        }
    }
}