package com.pmdm.recetas

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.ui.tooling.preview.Preview
import com.pmdm.recetas.ui.features.receta.Receta
import com.pmdm.recetas.ui.theme.RecetasTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RecetasTheme {
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecetaScreenPreview() {
    RecetasTheme {
        Receta()
    }
}