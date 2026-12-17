package com.example.afinal

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.BaseDatos.Almacenamiento_Local.ArchivosLocales
import com.example.afinal.componentes.DialogoPanelConductor
import com.example.afinal.datos.Colores

@Composable
fun PantallaAjustes(
    onCambiarUbicacion: () -> Unit
) {
    val contexto = LocalContext.current
    var nomUsuario by remember { mutableStateOf("Usuario") }
    var barrioUsuario by remember { mutableStateOf("Santa Rosa") }
    var lugarReferencia by remember { mutableStateOf("Referencia") }
    var notificacionesActivadas by remember { mutableStateOf(true) }
    var mostrarPanelConductor by remember { mutableStateOf(false) }

    LaunchedEffect(Unit) {
        val configJson = ArchivosLocales.leerObjetoJson(contexto, "mi_configuracion")
        if (configJson != null) {
            nomUsuario = configJson.optString("nomUsuario", "Usuario")
            barrioUsuario = configJson.optString("barrio", "Santa Rosa")
            lugarReferencia = configJson.optString("lugarReferencia", "Referencia")
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier.fillMaxSize().background(Colores.GrisFondo).verticalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 24.dp)
        ) {
            Text(text = "Ajustes y Configuración", fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Colores.VerdePrincipal)
            Text(text = "Gestiona tus preferencias de ubicación y aplicación.", fontSize = 13.sp, color = Colores.TextoGris, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))

            // --- TARJETA 1: DATOS DEL USUARIO Y UBICACIÓN ---
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Colores.BlancoTarjeta),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Box(modifier = Modifier.size(44.dp).clip(CircleShape).background(Colores.VerdeClaro), contentAlignment = Alignment.Center) {
                            Icon(Icons.Default.Person, null, tint = Colores.VerdePrincipal, modifier = Modifier.size(24.dp))
                        }
                        Spacer(Modifier.width(14.dp))
                        Column {
                            Text(text = nomUsuario, fontSize = 18.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro)
                            Text(text = "Usuario registrado", fontSize = 12.sp, color = Colores.TextoGris)
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    HorizontalDivider(color = Colores.GrisBorde, thickness = 1.dp)
                    Spacer(Modifier.height(16.dp))

                    ItemDetalleUbicacion(Icons.Default.LocationOn, "Barrio Asignado", barrioUsuario)
                    Spacer(Modifier.height(12.dp))
                    ItemDetalleUbicacion(Icons.Default.Place, "Lugar de Referencia", lugarReferencia)

                    Spacer(Modifier.height(18.dp))
                    Button(
                        onClick = onCambiarUbicacion,
                        modifier = Modifier.fillMaxWidth().height(46.dp),
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Colores.VerdeClaro)
                    ) {
                        Icon(Icons.Default.EditLocation, null, tint = Colores.VerdePrincipal, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(text = "Cambiar Barrio o Ubicación", color = Colores.VerdePrincipal, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }

            // --- TARJETA 2: PREFERENCIAS Y NOTIFICACIONES ---
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Colores.BlancoTarjeta),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.NotificationsActive, null, tint = Colores.VerdePrincipal, modifier = Modifier.size(20.dp))
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(text = "Notificaciones de Llegada", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro)
                                Text(text = "Avisar cuando el camión esté cerca", fontSize = 11.sp, color = Colores.TextoGris)
                            }
                        }
                        Switch(
                            checked = notificacionesActivadas,
                            onCheckedChange = { notificacionesActivadas = it },
                            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = Colores.VerdePrincipal)
                        )
                    }
                }
            }

            // --- TARJETA 3: INFORMACIÓN DE LA APLICACIÓN ---
            Card(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = Colores.BlancoTarjeta),
                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(text = "Información de la App", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro, modifier = Modifier.padding(bottom = 12.dp))
                    ItemInfoApp(Icons.Default.Info, "Versión del Sistema", "1.0.0 (PostgreSQL Architecture)")
                    Spacer(Modifier.height(10.dp))
                    ItemInfoApp(Icons.Default.Security, "Privacidad", "Tus datos de ubicación están protegidos localmente.")
                }
            }

            Spacer(Modifier.height(16.dp))
            OutlinedButton(
                onClick = { mostrarPanelConductor = true },
                modifier = Modifier.fillMaxWidth().height(48.dp),
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = Colores.TextoGris),
                border = BorderStroke(1.dp, Colores.GrisBorde)
            ) {
                Icon(Icons.Default.Badge, null, modifier = Modifier.size(18.dp))
                Spacer(Modifier.width(8.dp))
                Text(text = "ACCESO CONDUCTOR Y OPERACIÓN", fontSize = 13.sp, fontWeight = FontWeight.Bold)
            }
        }

        // --- DIÁLOGO Y PANEL DEL CONDUCTOR ---
        DialogoPanelConductor(
            mostrar = mostrarPanelConductor,
            onDismiss = { mostrarPanelConductor = false },
            sesionIniciada = false,
            nombreChofer = "Conductor",
            unidadAsignada = "Ruta 1",
            estadoCamion = "Inactivo",
            onValidarPin = { true },
            onIniciarRuta = {},
            onCamionLleno = {},
            onReanudarRuta = {},
            onFinalizarJornada = {}
        )
    }
}

@Composable
private fun ItemDetalleUbicacion(icono: ImageVector, titulo: String, valor: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icono, null, tint = Colores.TextoGris, modifier = Modifier.size(18.dp))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(text = titulo, fontSize = 11.sp, color = Colores.TextoGris)
            Text(text = valor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Colores.TextoOscuro)
        }
    }
}

@Composable
private fun ItemInfoApp(icono: ImageVector, titulo: String, valor: String) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.Top) {
        Icon(icono, null, tint = Colores.TextoGris, modifier = Modifier.size(18.dp).padding(top = 2.dp))
        Spacer(Modifier.width(10.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(text = titulo, fontSize = 11.sp, color = Colores.TextoGris)
            Text(text = valor, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, color = Colores.TextoOscuro)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun VistaPreviaPantallaAjustes() {
    PantallaAjustes(onCambiarUbicacion = {})
}
