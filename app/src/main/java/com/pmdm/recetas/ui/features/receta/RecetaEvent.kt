package com.pmdm.recetas.ui.features.receta

/** Eventos que el ViewModel procesa; cada evento viaja con la receta pulsada. */
sealed interface RecetaEvent {
    /** El usuario pulsa el control de "me gusta" de la receta. */
    data class OnClickLike(val receta: RecetaUiState) : RecetaEvent

    /** Otro usuario aplica un "me gusta" a la receta. */
    data class OnRemoteLiked(val receta: RecetaUiState) : RecetaEvent
}