package com.example.afinal.componente1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.datos.Colores

/**
 * Componente visual reutilizable para mostrar una pantalla de carga limpia a pantalla completa.
 */
@Composable
fun VistaCargando(mensaje: String = "Cargando...") {
    Box(
        modifier = Modifier.fillMaxSize().background(Colores.GrisFondo),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            // Indicador de progreso circular con el color principal de la app
            CircularProgressIndicator(color = Colores.VerdePrincipal, strokeWidth = 3.dp)
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = mensaje, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Colores.TextoGris)
        }
    }
}
