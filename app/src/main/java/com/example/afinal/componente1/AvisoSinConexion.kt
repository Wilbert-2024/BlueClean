package com.example.afinal.componente1

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.WifiOff
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.datos.Colores

@Composable
fun AvisoSinConexion(onReintentar: () -> Unit) {
    Box(
        modifier = Modifier.fillMaxSize().background(Colores.GrisFondo),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(24.dp)) {
            Icon(Icons.Default.WifiOff, null, tint = Color(0xFFC02323), modifier = Modifier.size(54.dp))
            Spacer(modifier = Modifier.height(16.dp))
            Text(text = "Sin conexión a Internet", fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro)
            Spacer(modifier = Modifier.height(8.dp))
            Text(text = "¡Ups! Parece que el Internet se tomó un descanso. Verifica tu conexión y vuelve a intentarlo", fontSize = 14.sp, color = Colores.TextoGris, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(24.dp))
            Button(
                onClick = onReintentar,
                colors = ButtonDefaults.buttonColors(containerColor = Colores.VerdePrincipal),
                shape = RoundedCornerShape(12.dp)
            ) {
                Text("REINTENTAR", fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}
