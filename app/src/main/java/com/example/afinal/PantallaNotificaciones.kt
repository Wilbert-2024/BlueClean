package com.example.afinal

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.afinal.Arquitectura.Modal.Notificacion_Modal
import com.example.afinal.Arquitectura.ViewModel.Notificacion_ViewModal
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale

@Composable
fun PantallaNotificaciones(vm: Notificacion_ViewModal = remember { Notificacion_ViewModal() }) {
    val context = LocalContext.current
    var mensajeSeleccionado by remember { mutableStateOf<Notificacion_Modal?>(null) }
    var filtroSeleccionado by remember { mutableStateOf("TODAS") }

    LaunchedEffect(Unit) { vm.cargarNotificaciones(context) }

    val listaFiltrada = when (filtroSeleccionado) {
        "EMERGENCIA" -> vm.listaNotificaciones.filter { it.tipo.uppercase() == "EMERGENCIA" }
        "ALERTA" -> vm.listaNotificaciones.filter { it.tipo.uppercase() == "ALERTA" }
        "NOVEDAD" -> vm.listaNotificaciones.filter { it.tipo.uppercase() == "NOVEDAD" }
        else -> vm.listaNotificaciones
    }

    val hoy = LocalDate.now()
    val ayer = hoy.minusDays(1)
    val agrupadas = listaFiltrada.groupBy { aviso ->
        val fecha = try {
            LocalDateTime.parse(aviso.fecha_hora.replace(" ", "T")).toLocalDate()
        } catch (_: Exception) {
            LocalDate.now()
        }
        when (fecha) {
            hoy -> "Hoy"
            ayer -> "Ayer"
            else -> fecha.format(DateTimeFormatter.ofPattern("dd 'de' MMMM", Locale("es", "NI")))
        }
    }

    Column(modifier = Modifier.fillMaxSize().background(Color(0xFFFBFBFB))) {
        // Título Estilo Moderno
        Text(text = "Centro de Avisos", fontSize = 28.sp, fontWeight = FontWeight.Black, color = Color.Black, modifier = Modifier.statusBarsPadding().padding(horizontal = 24.dp, vertical = 20.dp))

        // Fila de Filtros (Chips con iconos)
        Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()).padding(horizontal = 20.dp, vertical = 8.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            FilterChipIcon("Todas", Icons.Default.GridView, filtroSeleccionado == "TODAS") { filtroSeleccionado = "TODAS" }
            FilterChipIcon("Alertas", Icons.Default.NotificationsActive, filtroSeleccionado == "ALERTA") { filtroSeleccionado = "ALERTA" }
            FilterChipIcon("Novedades", Icons.AutoMirrored.Filled.VolumeUp, filtroSeleccionado == "NOVEDAD") { filtroSeleccionado = "NOVEDAD" }
            FilterChipIcon("Emergencias", Icons.Default.ErrorOutline, filtroSeleccionado == "EMERGENCIA") { filtroSeleccionado = "EMERGENCIA" }
        }

        if (vm.estaCargando) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) { CircularProgressIndicator(color = Color(0xFF004527)) }
        } else if (listaFiltrada.isEmpty()) {
            CajaVacia()
        } else {
            LazyColumn(modifier = Modifier.fillMaxSize().padding(horizontal = 20.dp), contentPadding = PaddingValues(bottom = 100.dp)) {
                agrupadas.forEach { (fecha, avisos) ->
                    item { Text(text = fecha, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(vertical = 16.dp)) }
                    items(avisos) { aviso ->
                        val esVisto = vm.idsVistos.contains(aviso.id_notificacion)
                        TarjetaAvisoDiseñoNuevo(aviso, esVisto) {
                            mensajeSeleccionado = aviso
                            if (!esVisto) vm.marcarVisto(context, aviso.id_notificacion)
                        }
                        Spacer(Modifier.height(12.dp))
                    }
                }
            }
        }
    }

    mensajeSeleccionado?.let { PopUpDetalleModerno(it) { mensajeSeleccionado = null } }
}

@Composable
fun FilterChipIcon(texto: String, icono: ImageVector, seleccionado: Boolean, onClick: () -> Unit) {
    val colorBase = if (seleccionado) Color(0xFF004527) else Color.White
    val contenido = if (seleccionado) Color.White else Color.Black
    
    Surface(
        modifier = Modifier.clip(RoundedCornerShape(12.dp)).clickable { onClick() },
        color = colorBase,
        border = if (!seleccionado) BorderStroke(1.dp, Color(0xFFE0E0E0)) else null,
        shadowElevation = if (seleccionado) 4.dp else 0.dp
    ) {
        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = if(seleccionado) Color.White else obtenerColorPorTexto(texto), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text(texto, color = contenido, fontSize = 13.sp, fontWeight = FontWeight.Bold)
        }
    }
}

fun formatearHora(fechaHoraStr: String): String {
    return try {
        val limpia = fechaHoraStr.split(".")[0]
        val partes = limpia.split(" ")
        if (partes.size >= 2) {
            val horaPartes = partes[1].split(":")
            val h = horaPartes[0].toInt()
            val m = horaPartes[1]
            val amPm = if (h >= 12) "PM" else "AM"
            val h12 = if (h % 12 == 0) 12 else h % 12
            "$h12:$m $amPm"
        } else {
            fechaHoraStr.take(5)
        }
    } catch (_: Exception) {
        "10:00 AM"
    }
}

@Composable
fun TarjetaAvisoDiseñoNuevo(aviso: Notificacion_Modal, esVisto: Boolean, onClick: () -> Unit) {
    val config = obtenerConfiguracionTipo(aviso.tipo)
    val horaStr = formatearHora(aviso.fecha_hora)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(3.dp, RoundedCornerShape(18.dp), spotColor = Color.Black.copy(0.05f))
            .clickable { onClick() },
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(config.color.copy(alpha = 0.12f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(config.icono, null, tint = config.color, modifier = Modifier.size(24.dp))
            }
            
            Spacer(modifier = Modifier.width(12.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        color = config.color.copy(alpha = 0.12f),
                        shape = RoundedCornerShape(6.dp)
                    ) {
                        Text(
                            text = aviso.tipo.uppercase(),
                            color = config.color,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                        )
                    }

                    Row(verticalAlignment = Alignment.CenterVertically) {
                        if (!esVisto) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .clip(CircleShape)
                                    .background(config.color)
                            )
                            Spacer(Modifier.width(6.dp))
                        }
                        Text(text = horaStr, fontSize = 11.sp, fontWeight = FontWeight.Bold, color = Color(0xFF6B7280))
                    }
                }
                
                Spacer(Modifier.height(4.dp))

                Text(
                    text = aviso.titulo,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = Color(0xFF111827),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Spacer(Modifier.height(2.dp))

                Text(
                    text = aviso.mensaje,
                    fontSize = 12.sp,
                    color = Color(0xFF4B5563),
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis,
                    lineHeight = 16.sp
                )
            }

            Spacer(Modifier.width(8.dp))
            Icon(Icons.Default.ChevronRight, null, tint = Color(0xFF9CA3AF), modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun PopUpDetalleModerno(aviso: Notificacion_Modal, onCerrar: () -> Unit) {
    val config = obtenerConfiguracionTipo(aviso.tipo)

    Dialog(onDismissRequest = onCerrar, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Box(modifier = Modifier.fillMaxWidth(0.9f).wrapContentHeight(), contentAlignment = Alignment.TopCenter) {
            Card(
                modifier = Modifier.padding(top = 45.dp).fillMaxWidth().shadow(24.dp, RoundedCornerShape(32.dp)),
                shape = RoundedCornerShape(32.dp),
                colors = CardDefaults.cardColors(containerColor = Color.White)
            ) {
                Column(modifier = Modifier.padding(28.dp).padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Surface(color = config.color.copy(alpha = 0.1f), shape = RoundedCornerShape(50)) {
                        Text(text = aviso.tipo, color = config.color, fontSize = 11.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(horizontal = 14.dp, vertical = 4.dp))
                    }

                    Text(text = aviso.titulo, fontSize = 24.sp, fontWeight = FontWeight.Black, color = Color.Black, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 16.dp))
                    Text(text = aviso.fecha_hora, fontSize = 12.sp, color = Color.Gray, modifier = Modifier.padding(top = 8.dp))
                    
                    Box(modifier = Modifier.padding(vertical = 24.dp).fillMaxWidth().height(1.dp).background(Color(0xFFEEEEEE)))
                    
                    Text(text = aviso.mensaje, fontSize = 16.sp, color = Color(0xFF444444), lineHeight = 26.sp, textAlign = TextAlign.Center)
                    
                    Text(text = "Agradecemos su comprensión y colaboración.", fontSize = 14.sp, color = Color.Gray, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 32.dp))
                    Text(text = "— Alcaldía de Ciudad Limpia", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.Black, modifier = Modifier.padding(top = 8.dp))

                    Spacer(Modifier.height(32.dp))
                    Button(
                        onClick = onCerrar,
                        modifier = Modifier.fillMaxWidth().height(56.dp),
                        shape = RoundedCornerShape(16.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF004527))
                    ) {
                        Text("Entendido", fontWeight = FontWeight.Bold, fontSize = 16.sp, color = Color.White)
                    }
                }
            }

            // Icono Circular que sobresale
            Surface(modifier = Modifier.size(90.dp), shape = CircleShape, color = config.color, border = BorderStroke(6.dp, Color.White), shadowElevation = 8.dp) {
                Box(contentAlignment = Alignment.Center) { Icon(config.icono, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
            }
        }
    }
}

@Composable
fun CajaVacia() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(Icons.Default.NotificationsNone, null, modifier = Modifier.size(80.dp), tint = Color(0xFFEEEEEE))
            Spacer(Modifier.height(16.dp))
            Text("No hay mensajes aquí", color = Color.LightGray, fontWeight = FontWeight.Bold)
        }
    }
}

private fun obtenerColorPorTexto(t: String) = when(t) {
    "Alertas" -> Color(0xFFFFA000)
    "Novedades" -> Color(0xFF2E7D32)
    "Emergencias" -> Color(0xFFD32F2F)
    else -> Color.Black
}

data class TipoConfig(val icono: ImageVector, val color: Color)
private fun obtenerConfiguracionTipo(tipo: String) = when (tipo.uppercase()) {
    "EMERGENCIA" -> TipoConfig(Icons.Default.ErrorOutline, Color(0xFFD32F2F))
    "ALERTA" -> TipoConfig(Icons.Default.NotificationsActive, Color(0xFFFFA000))
    "NOVEDAD" -> TipoConfig(Icons.AutoMirrored.Filled.VolumeUp, Color(0xFF2E7D32))
    else -> TipoConfig(Icons.Default.Notifications, Color(0xFF004527))
}
