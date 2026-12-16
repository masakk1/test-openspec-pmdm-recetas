package com.pmdm.recetas.ui.features.receta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ElevatedCard
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.pmdm.recetas.R
import com.pmdm.recetas.ui.composables.buttonlike.ButtonLike
import com.pmdm.recetas.ui.theme.RecetasTheme

/**
 * Tarjeta de receta: foto, nombre, descripción, chef y control de "me gusta".
 * No conoce el origen del estado ([RecetaViewModel]); lo hace reutilizable y testeable.
 *
 * @param receta estado de la receta a mostrar
 * @param onEvent callback con el evento generado por la interacción del usuario
 */
@Composable
fun CardRecipe(
    receta: RecetaUiState,
    onEvent: (RecetaEvent) -> Unit
) {
    ElevatedCard(
        elevation = CardDefaults.cardElevation(
            defaultElevation = 6.dp
        )
    ) {
        Column {
            // Con model nulo (receta sin foto) o error de carga se muestra la imagen por
            // defecto; el fondo contrastante hace visible el vector blanco.
            AsyncImage(
                model = receta.urlPhoto,
                contentDescription = receta.name,
                contentScale = ContentScale.Crop,
                placeholder = painterResource(R.drawable.local_dining_24px),
                error = painterResource(R.drawable.local_dining_24px),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(200.dp)
                    .clip(shape = CardDefaults.shape)
                    .background(MaterialTheme.colorScheme.primary)
                    .testTag("imagen_receta")
            )

            Column(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.padding(8.dp)
            ) {
                Text(
                    receta.name,
                    style = MaterialTheme.typography.headlineSmall
                )
                Text(receta.description)

                Row(
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(receta.chef)
                    ButtonLike(
                        liked = receta.liked,
                        likes = receta.likes,
                        onLiked = { onEvent(RecetaEvent.OnClickLike(receta)) }
                    )
                }
            }
        }
    }
}

@Composable
@Preview(showBackground = true)
fun CardRecipePreview() {
    RecetasTheme {
        CardRecipe(
            receta = RecetaUiState(
                id = 4,
                name = "Caldo de almendras, pasas y calabaza",
                description = "Estupenda sopa vejetal de invierno, con un sabor exótico inmejorable",
                chef = "Mohamed Aldalay",
                urlPhoto = null,
                likes = 12
            ),
            onEvent = {}
        )
    }
}