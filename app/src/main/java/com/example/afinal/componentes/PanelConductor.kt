package com.example.afinal.componentes

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.afinal.datos.Colores

@Composable
fun DialogoPanelConductor(mostrar: Boolean, onDismiss: () -> Unit,
    sesionIniciada: Boolean = false, nombreChofer: String = "",
    unidadAsignada: String = "", estadoCamion: String = "",
    onValidarPin: (String) -> Unit = {},
    onIniciarRuta: () -> Unit = {},
    onCamionLleno: () -> Unit = {},
    onReanudarRuta: () -> Unit = {},
    onFinalizarJornada: () -> Unit = {}
) {
    var pinIngresado by remember { mutableStateOf("") }

    if (mostrar) {
        Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
            Surface(modifier = Modifier.fillMaxSize(), color = Colores.GrisFondo) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // --- ENCABEZADO VERDE OFICIAL DE PANTALLA ---
                    Box(
                        modifier = Modifier.fillMaxWidth().background(Colores.VerdePrincipal).statusBarsPadding().padding(horizontal = 20.dp, vertical = 16.dp)
                    ) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Box(modifier = Modifier.size(42.dp).clip(CircleShape).background(Color.White.copy(0.18f)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Default.Badge, null, tint = Color.White, modifier = Modifier.size(24.dp))
                                }
                                Spacer(Modifier.width(14.dp))
                                Column {
                                    Text("Panel del Conductor", fontSize = 20.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                    Text("Control operativo", fontSize = 12.sp, color = Color.White.copy(0.75f))
                                }
                            }
                            IconButton(onClick = onDismiss, modifier = Modifier.size(36.dp).clip(CircleShape).background(Color.White)) {
                                Icon(Icons.Default.Close, "Cerrar", tint = Colores.VerdePrincipal, modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    Column(modifier = Modifier.fillMaxSize().navigationBarsPadding().padding(16.dp).verticalScroll(rememberScrollState())) {
                        if (!sesionIniciada) {
                            // --- ESTADO 1: INGRESO DE PIN ---
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(top = 10.dp),
                                shape = RoundedCornerShape(20.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                                    Box(modifier = Modifier.size(64.dp).clip(CircleShape).background(Colores.VerdeFondoSuave), contentAlignment = Alignment.Center) {
                                        Icon(Icons.Default.VpnKey, null, tint = Colores.VerdePrincipal, modifier = Modifier.size(32.dp))
                                    }
                                    Spacer(Modifier.height(14.dp))
                                    Text("Acceso Oficial Conductor", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Colores.TextoOscuro)
                                    Text("Ingresa tu PIN asignado por la administración para vincular tu dispositivo.", fontSize = 12.sp, color = Colores.TextoGris, textAlign = TextAlign.Center, modifier = Modifier.padding(top = 4.dp, bottom = 20.dp))

                                    OutlinedTextField(
                                        value = pinIngresado,
                                        onValueChange = { if (it.length <= 6) pinIngresado = it },
                                        modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                                        placeholder = { Text("Ingresa PIN de 4 dígitos", color = Color.Gray, fontSize = 14.sp) },
                                        leadingIcon = { Icon(Icons.Default.Lock, null, tint = Colores.VerdePrincipal) },
                                        visualTransformation = PasswordVisualTransformation(),
                                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword, imeAction = ImeAction.Done),
                                        singleLine = true,
                                        shape = RoundedCornerShape(14.dp),
                                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = Colores.VerdePrincipal, unfocusedBorderColor = Colores.GrisBorde)
                                    )

                                    Button(
                                        onClick = { onValidarPin(pinIngresado) },
                                        modifier = Modifier.fillMaxWidth().height(52.dp),
                                        shape = RoundedCornerShape(14.dp),
                                        colors = ButtonDefaults.buttonColors(containerColor = Colores.VerdePrincipal)
                                    ) {
                                        Icon(Icons.Default.CheckCircle, null, modifier = Modifier.size(18.dp))
                                        Spacer(Modifier.width(8.dp))
                                        Text("INGRESAR Y VINCULAR", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Color.White)
                                    }
                                }
                            }
                        } else {
                            // --- ESTADO 2: PANEL EN CUADRÍCULA ORGANIZADA ---
                            
                            // 1. Tarjeta de Perfil
                            Card(
                                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                                shape = RoundedCornerShape(18.dp),
                                colors = CardDefaults.cardColors(containerColor = Color.White),
                                elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                            ) {
                                Column(modifier = Modifier.padding(16.dp)) {
                                    Row(verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(46.dp).clip(CircleShape).background(Colores.VerdePrincipal), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.Person, null, tint = Color.White, modifier = Modifier.size(26.dp))
                                        }
                                        Spacer(Modifier.width(12.dp))
                                        Column {
                                            Text(nombreChofer.ifEmpty { "Conductor Registrado" }, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold, color = Colores.TextoOscuro)
                                            Text(unidadAsignada.ifEmpty { "Unidad Asignada" }, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, color = Colores.VerdeSecundario)
                                        }
                                    }

                                    HorizontalDivider(modifier = Modifier.padding(vertical = 12.dp), color = Colores.GrisSeparador)

                                    // Cápsula de GPS
                                    val (textoGps, colorPunto, fondoPunto) = when (estadoCamion) {
                                        "EN_SERVICIO" -> Triple("GPS activo y transmitiendo", Colores.VerdePrincipal, Colores.VerdeClaro)
                                        "LLENO_VACIANDO" -> Triple("GPS pausado - Vaciando en vertedero", Color(0xFFD97706), Color(0xFFFEF3C7))
                                        else -> Triple("GPS desconectado", Color(0xFFD32F2F), Color(0xFFFFEBEE))
                                    }

                                    Surface(shape = RoundedCornerShape(50), color = fondoPunto, modifier = Modifier.fillMaxWidth()) {
                                        Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                                            Box(modifier = Modifier.size(10.dp).clip(CircleShape).background(colorPunto))
                                            Spacer(Modifier.width(10.dp))
                                            Text(text = textoGps, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = colorPunto)
                                        }
                                    }
                                }
                            }

                            // 2. Botón Gigante Principal de Inicio (SOLO VISIBLE CUANDO ESTÁ DESCONECTADO)
                            if (estadoCamion == "DESCONECTADO" || estadoCamion.isEmpty()) {
                                Card(
                                    onClick = onIniciarRuta,
                                    modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp),
                                    shape = RoundedCornerShape(20.dp),
                                    colors = CardDefaults.cardColors(containerColor = Colores.VerdePrincipal),
                                    elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
                                ) {
                                    Row(modifier = Modifier.padding(20.dp), verticalAlignment = Alignment.CenterVertically) {
                                        Box(modifier = Modifier.size(48.dp).clip(CircleShape).background(Color.White), contentAlignment = Alignment.Center) {
                                            Icon(Icons.Default.PlayArrow, null, tint = Colores.VerdePrincipal, modifier = Modifier.size(28.dp))
                                        }
                                        Spacer(Modifier.width(16.dp))
                                        Column {
                                            Text("INICIAR JORNADA", fontSize = 18.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
                                            Text("Comienza la jornada y activa el seguimiento", fontSize = 12.sp, color = Color.White.copy(0.85f), modifier = Modifier.padding(top = 2.dp))
                                        }
                                    }
                                }
                            }

                            // 3. Sección "Estado de la jornada" (HABILITADO SOLO MIENTRAS ESTÉ EN SERVICIO O VACIANDO)
                            if (estadoCamion == "EN_SERVICIO" || estadoCamion == "LLENO_VACIANDO") {
                                val esVaciando = estadoCamion == "LLENO_VACIANDO"

                                Text("Estado de la jornada", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro, modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))

                                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 20.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // Tarjeta Camión Lleno
                                    Card(
                                        onClick = { if (estadoCamion == "EN_SERVICIO") onCamionLleno() },
                                        modifier = Modifier.weight(1f).height(105.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = if (esVaciando) Color(0xFFF1F5F9) else Color(0xFFEA580C)),
                                        elevation = CardDefaults.cardElevation(defaultElevation = if (esVaciando) 0.dp else 2.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                            Row(verticalAlignment = Alignment.CenterVertically) {
                                                Icon(Icons.Default.DeleteSweep, null, tint = if (esVaciando) Color(0xFF64748B) else Color.White, modifier = Modifier.size(24.dp))
                                                Spacer(Modifier.width(8.dp))
                                                Text(if (esVaciando) "En vertedero" else "Camión lleno", fontSize = 13.sp, fontWeight = FontWeight.ExtraBold, color = if (esVaciando) Color(0xFF334155) else Color.White)
                                            }
                                            Text(if (esVaciando) "Vaciando basura..." else "Ir al vertedero", fontSize = 11.sp, color = if (esVaciando) Color(0xFF64748B) else Color.White.copy(0.85f))
                                        }
                                    }

                                    // Tarjeta Alertas Pausadas
                                    Card(
                                        modifier = Modifier.weight(1f).height(105.dp),
                                        shape = RoundedCornerShape(18.dp),
                                        colors = CardDefaults.cardColors(containerColor = Color.White),
                                        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                                    ) {
                                        Column(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalArrangement = Arrangement.SpaceBetween) {
                                            Icon(Icons.Default.Warning, null, tint = if (esVaciando) Color(0xFFD97706) else Colores.TextoGris, modifier = Modifier.size(24.dp))
                                            Text(
                                                text = if (esVaciando) "Alertas a vecinos pausadas" else "Alertas a vecinos activas",
                                                fontSize = 12.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro, lineHeight = 15.sp
                                            )
                                        }
                                    }
                                }

                                // 4. Sección "Acciones rápidas"
                                Text("Acciones rápidas", fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro, modifier = Modifier.padding(start = 4.dp, bottom = 10.dp))

                                Row(modifier = Modifier.fillMaxWidth().padding(bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                                    // Reanudar Recolección (VERDE VIBRANTE CUANDO ESTÁ VACIANDO)
                                    CardAccionCompacta(
                                        titulo = "Reanudar recolección",
                                        icono = Icons.Default.Replay,
                                        colorIcono = if (esVaciando) Color.White else Colores.VerdePrincipal,
                                        fondoActivo = if (esVaciando) Colores.VerdePrincipal else Color.White,
                                        colorTexto = if (esVaciando) Color.White else Colores.TextoOscuro,
                                        habilitado = esVaciando,
                                        onClick = onReanudarRuta,
                                        modifier = Modifier.weight(1f)
                                    )

                                    // Finalizar Jornada
                                    CardAccionCompacta(
                                        titulo = "Finalizar jornada",
                                        icono = Icons.Default.StopCircle,
                                        colorIcono = Colores.RojoFeriado,
                                        fondoActivo = Color(0xFFFFEBEE),
                                        colorTexto = Colores.RojoFeriado,
                                        habilitado = true,
                                        onClick = onFinalizarJornada,
                                        modifier = Modifier.weight(1f)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CardAccionCompacta(
    titulo: String,
    icono: ImageVector,
    colorIcono: Color,
    modifier: Modifier = Modifier,
    fondoActivo: Color = Color.White,
    colorTexto: Color = Colores.TextoOscuro,
    habilitado: Boolean = true,
    onClick: () -> Unit
) {
    Card(
        onClick = { if (habilitado) onClick() },
        modifier = modifier.height(72.dp),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = if (habilitado) fondoActivo else Color(0xFFF3F4F6)),
        elevation = CardDefaults.cardElevation(defaultElevation = if (habilitado) 2.dp else 0.dp)
    ) {
        Row(modifier = Modifier.padding(12.dp).fillMaxSize(), verticalAlignment = Alignment.CenterVertically) {
            Icon(icono, null, tint = if (habilitado) colorIcono else Color.Gray, modifier = Modifier.size(22.dp))
            Spacer(Modifier.width(10.dp))
            Text(titulo, fontSize = 12.sp, fontWeight = FontWeight.Bold, color = if (habilitado) colorTexto else Color.Gray, lineHeight = 15.sp)
        }
    }
}

@Preview(showBackground = true)
@Composable
fun PreviewPanelConductorIngreso() {
    DialogoPanelConductor(mostrar = true, onDismiss = {}, sesionIniciada = false)
}

@Preview(showBackground = true)
@Composable
fun PreviewPanelConductorControl() {
    DialogoPanelConductor(mostrar = true, onDismiss = {}, sesionIniciada = true, nombreChofer = "Martin Gonzalez", unidadAsignada = "Unidad Asignada - ruta_1", estadoCamion = "EN_SERVICIO")
}
