package com.pmdm.recetas.ui.features.receta

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.PagerState
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.compose.material3.MaterialTheme

/**
 * Pantalla de recetas: un [HorizontalPager] de una receta por página dentro de un
 * [Box] de altura máxima, con indicador de página debajo. Empieza en la página 0.
 */
@Composable
fun Receta(recetaViewModel: RecetaViewModel = viewModel()) {
    val recetas = recetaViewModel.recetasUiState
    val pagerState = rememberPagerState(pageCount = { recetas.size })

    Column(modifier = Modifier.fillMaxWidth()) {
        // Altura finita: un pager sin altura explícita no puede medir sus páginas.
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 560.dp)
        ) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("pager_receta")
            ) { pagina ->
                CardRecipe(
                    receta = recetas[pagina],
                    onEvent = recetaViewModel::onRecetaEvent
                )
            }
        }
        IndicadorDePagos(pagerState)
    }
}

/**
 * Indicador de página propio: una fila de marcadores a partir de
 * [PagerState.pageCount] y [PagerState.currentPage], resaltando el actual.
 */
@Composable
fun IndicadorDePagos(pagerState: PagerState, modifier: Modifier = Modifier) {
    Row(
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp)
    ) {
        repeat(pagerState.pageCount) { pagina ->
            val activa = pagina == pagerState.currentPage
            Box(
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .size(if (activa) 12.dp else 8.dp)
                    .clip(CircleShape)
                    .background(
                        if (activa) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outlineVariant
                    )
                    .testTag("punto_indicador_$pagina")
                    // Accesibilidad y testabilidad: describe la página que representa.
                    .semantics {
                        contentDescription = "indicador pagina ${pagina + 1}" +
                            if (activa) " activo" else ""
                    }
            )
        }
    }
}

