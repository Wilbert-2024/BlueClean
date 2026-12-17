package com.example.afinal

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.Arquitectura.Repository.Camion_Repository
import com.example.afinal.datos.Colores

@Composable
fun Prueba(onRegresar: () -> Unit) {
    val conectado by Camion_Repository.conectado.collectAsState()
    val sincronizado by Camion_Repository.sincronizado.collectAsState()
    val camiones by Camion_Repository.camiones.collectAsState()

    Box(
        modifier = Modifier.fillMaxSize().background(Color(0xFFF5F5F5)),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center,
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(24.dp)
        ) {
            Text(text = "Prueba WebSocket", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro)
            
            Spacer(modifier = Modifier.height(24.dp))
            
            Text(text = "Estado: ${if (conectado) "CONECTADO 🟢" else "SERVIDOR APAGADO / DESCONECTADO 🔴"}", fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(4.dp))
            Text(text = "Sincronizado: ${if (sincronizado) "SÍ ✅" else "NO ❌"}", fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text(text = "Camiones recibidos: ${camiones.size}", fontSize = 14.sp)
            Spacer(Modifier.height(4.dp))
            Text(
                text = when {
                    !sincronizado -> "SIN INFORMACIÓN"
                    camiones.isNotEmpty() -> "EN SERVICIO"
                    else -> "INACTIVO"
                },
                color = when {
                    !sincronizado -> Color.Gray
                    camiones.isNotEmpty() -> Color(0xFF2E7D32)
                    else -> Color.Red
                },
                fontWeight = FontWeight.Bold
            )

            camiones.forEach { camion ->
                Spacer(Modifier.height(12.dp))
                Text(text = "Camión: ${camion.id_camion}", fontWeight = FontWeight.Bold)
                Text(text = "Latitud: ${camion.latitud}")
                Text(text = "Longitud: ${camion.longitud}")
                Text(text = "Velocidad: ${camion.velocidad_kmh} km/h")
                Text(text = "Fecha: ${camion.fecha}")
            }
            
            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { Camion_Repository.conectar(1) },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF1E88E5))
            ) {
                Text("CONECTAR WEBSOCKET (RUTA 1)", fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(Modifier.height(12.dp))

            Button(
                onClick = { Camion_Repository.desconectar() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF757575))
            ) {
                Text("DESCONECTAR WEBSOCKET", fontWeight = FontWeight.Bold, color = Color.White)
            }

            Spacer(Modifier.height(24.dp))

            Button(
                onClick = { onRegresar() },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(containerColor = Colores.VerdePrincipal)
            ) {
                Text(text = "REGRESAR AL INICIO", fontSize = 15.sp, fontWeight = FontWeight.Bold, color = Color.White)
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VistaPreviaPrueba() {
    Prueba(onRegresar = {})
}
