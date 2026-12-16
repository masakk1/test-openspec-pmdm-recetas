package com.pmdm.recetas

import com.pmdm.recetas.ui.features.receta.Receta
import com.pmdm.recetas.ui.theme.RecetasTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTouchInput
import androidx.compose.ui.test.swipeLeft
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

/** Tests instrumentados del pager de recetas: 4 páginas, indicador y like por receta. */
class RecetaScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun elPagerMuestraCuatroRecetasConSuIndicadorDePagina() {
        composeTestRule.setContent {
            RecetasTheme {
                Receta()
            }
        }
        // Empieza en la página 0: la primera receta visible.
        composeTestRule.onNodeWithText("Magdalenas de la abuela").assertIsDisplayed()
        // Cuatro puntos de indicador, uno por página.
        for (pagina in 0..3) {
            composeTestRule.onNodeWithTag("punto_indicador_$pagina").assertExists()
        }
        composeTestRule.onNodeWithContentDescription("indicador pagina 1 activo").assertExists()
    }

    @Test
    fun desplazarseHorizontalmenteMuestraLaSiguienteRecetaYActualizaElIndicador() {
        composeTestRule.setContent {
            RecetasTheme {
                Receta()
            }
        }
        composeTestRule.onNodeWithTag("pager_receta").performTouchInput { swipeLeft() }
        composeTestRule.onNodeWithText("Pan casero con tomates secos").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("indicador pagina 2 activo").assertExists()
    }

    @Test
    fun noHayPaginaVaciaTrasLaUltimaReceta() {
        composeTestRule.setContent {
            RecetasTheme {
                Receta()
            }
        }
        // Desliza más veces que páginas: debe quedarse en la última receta.
        repeat(6) {
            composeTestRule.onNodeWithTag("pager_receta").performTouchInput { swipeLeft() }
        }
        composeTestRule.onNodeWithText("Caldo de almendras, pasas y calabaza").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("indicador pagina 4 activo").assertExists()
    }

    @Test
    fun elLikeAfectaSoloALaRecetaVisible() {
        composeTestRule.setContent {
            RecetasTheme {
                Receta()
            }
        }
        // Receta 1: 8 likes.
        composeTestRule.onNodeWithText("8").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription("Favorite").performClick()
        composeTestRule.onNodeWithText("9").assertIsDisplayed()
        // Al desplazarse, la receta 2 conserva sus 3 likes.
        composeTestRule.onNodeWithTag("pager_receta").performTouchInput { swipeLeft() }
        composeTestRule.onNodeWithText("3").assertIsDisplayed()
    }
}