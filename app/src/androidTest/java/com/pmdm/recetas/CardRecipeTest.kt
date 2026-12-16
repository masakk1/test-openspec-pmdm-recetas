package com.pmdm.recetas

import com.pmdm.recetas.ui.features.receta.CardRecipe
import com.pmdm.recetas.ui.features.receta.RecetaUiState
import com.pmdm.recetas.ui.theme.RecetasTheme
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.assertCountEquals
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

/** Tests instrumentados de la tarjeta de receta. */
class CardRecipeTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val recetaConFoto = RecetaUiState(
        id = 1,
        name = "Magdalenas de la abuela",
        description = "Fabulosas magdalenas con pepitas de chocolate y un suave sabor a naranja.",
        chef = "Carlos Arguiñano",
        urlPhoto = "http://10.0.2.2/recetas/magdalenas.png",
        likes = 8,
        liked = false
    )

    private val recetaSinFoto = RecetaUiState(
        id = 4,
        name = "Caldo de almendras, pasas y calabaza",
        description = "Estupenda sopa vejetal de invierno, con un sabor exótico inmejorable",
        chef = "Mohamed Aldalay",
        urlPhoto = null,
        likes = 12,
        liked = false
    )

    @Test
    fun laTarjetaMuestraSusDatosYElContadorDeLikes() {
        composeTestRule.setContent {
            RecetasTheme {
                CardRecipe(receta = recetaConFoto, onEvent = {})
            }
        }
        composeTestRule.onNodeWithText(recetaConFoto.name).assertIsDisplayed()
        composeTestRule.onNodeWithText(recetaConFoto.description).assertIsDisplayed()
        composeTestRule.onNodeWithText(recetaConFoto.chef).assertIsDisplayed()
        composeTestRule.onNodeWithText(recetaConFoto.likes.toString()).assertIsDisplayed()
        composeTestRule.onNodeWithTag("imagen_receta").assertIsDisplayed()
    }

    @Test
    fun laRecetaSinFotoMuestraImagenPorDefectoEnElHuecoDeLaFoto() {
        composeTestRule.setContent {
            RecetasTheme {
                CardRecipe(receta = recetaSinFoto, onEvent = {})
            }
        }
        // El AsyncImage se mantiene con su contentDescription y su painter por defecto
        // (placeholder/error con local_dining_24px al ser urlPhoto nula).
        composeTestRule.onNodeWithTag("imagen_receta").assertIsDisplayed()
        composeTestRule.onNodeWithContentDescription(recetaSinFoto.name).assertExists()
        composeTestRule.onNodeWithText(recetaSinFoto.name).assertIsDisplayed()
    }
}