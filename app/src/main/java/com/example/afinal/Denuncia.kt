package com.example.afinal

import android.net.Uri
import androidx.activity.compose.BackHandler
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.*
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.graphics.*
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.*
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.AsyncImage
import com.example.afinal.ArchivoMapa.GestorPermisosMapa
import com.example.afinal.Arquitectura.Modal.Barrio_Modal
import com.example.afinal.Arquitectura.Modal.Denuncia_Modal
import com.example.afinal.Arquitectura.ViewModel.Denuncia_vistaModal
import com.example.afinal.BaseDatos.Almacenamiento_Local.ArchivosLocales
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import com.example.afinal.componente1.AvisoSinConexion
import com.example.afinal.componente1.VistaErrorCarga
import com.example.afinal.componentes.SelectorCategorias
import com.example.afinal.componentes.SelectorImagen
import com.example.afinal.componentes.SelectorOpciones
import com.example.afinal.datos.Colores
import com.example.afinal.datos.mensajeria.Mensajeria
import java.text.SimpleDateFormat
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Denuncia(onRegresar: () -> Unit, onNavegarAAvisos: () -> Unit = {}, cantidadNoLeidos: Int = 0) {
    val context = LocalContext.current
    val vm: Denuncia_vistaModal = viewModel()

    var tipo by remember { mutableStateOf("") }
    var especificarOtro by remember { mutableStateOf("") }
    var barrio by remember { mutableStateOf("") }
    var direccion by remember { mutableStateOf("") }
    var descripcion by remember { mutableStateOf("") }
    
    var imagenUri by remember { mutableStateOf<Uri?>(null) }
    var mostrarMenuImagen by remember { mutableStateOf(false) }
    var mostrarMenuTipo by remember { mutableStateOf(false) }
    var mostrarMenuBarrio by remember { mutableStateOf(false) }

    var hayInternet by remember { mutableStateOf(true) }
    var errorServidor by remember { mutableStateOf(false) }

    var listaBarriosModal by remember { mutableStateOf<List<Barrio_Modal>>(emptyList()) }

    BackHandler { onRegresar() }

    // Cargar la lista de barrios desde ListaBarrios.json
    LaunchedEffect(Unit) {
        val conectado = GestorPermisosMapa.verificarConexionInternet(context)
        hayInternet = conectado

        val arrayBarrios = GestorLocal.leer(context, "ListaBarrios")
        if (arrayBarrios != null) {
            val temporal = mutableListOf<Barrio_Modal>()
            for (i in 0 until arrayBarrios.length()) {
                val obj = arrayBarrios.getJSONObject(i)
                temporal.add(Barrio_Modal(obj.getInt("id_barrio"), obj.getString("nombre")))
            }
            listaBarriosModal = temporal
        }

        val configJson = ArchivosLocales.leerObjetoJson(context, "mi_configuracion")
        if (configJson != null && barrio.isEmpty()) {
            barrio = configJson.optString("barrio", "")
        }
    }

    // Escuchar resultado exitoso
    LaunchedEffect(vm.registroExitoso) {
        if (vm.registroExitoso) {
            Mensajeria.exito("Reporte enviado exitosamente")
            onRegresar()
        }
    }

    // Escuchar errores de red o servidor para activar VistaErrorCarga
    LaunchedEffect(vm.mensajeError) {
        if (vm.mensajeError != null) {
            errorServidor = true
        }
    }

    SelectorImagen(mostrarMenuImagen, { mostrarMenuImagen = false }, { imagenUri = it })
    SelectorCategorias(mostrarMenuTipo, { mostrarMenuTipo = false }, { tipo = it })
    SelectorOpciones("Selecciona el Barrio", listaBarriosModal.map { it.nombre }, barrio, mostrarMenuBarrio, { mostrarMenuBarrio = false }, { barrio = it })

    if (!hayInternet) {
        AvisoSinConexion(
            onReintentar = {
                val conectado = GestorPermisosMapa.verificarConexionInternet(context)
                hayInternet = conectado
            }
        )
    } else if (errorServidor) {
        VistaErrorCarga(
            onReintentar = {
                errorServidor = false
            }
        )
    } else {
        Column(modifier = Modifier.fillMaxSize().background(Color.White).statusBarsPadding()) {
            Row(modifier = Modifier.fillMaxWidth().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, "Regresar", tint = Colores.VerdePrincipal, modifier = Modifier.size(24.dp).clickable { onRegresar() })
                Text("Reportar Incidencia", Modifier.weight(1f), color = Colores.VerdePrincipal, fontSize = 18.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }

            Column(modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 24.dp)) {
                Text("Ayuda a reportar puntos con basura para que la alcaldía tome acciones", fontSize = 14.sp, color = Colores.TextoGris, textAlign = TextAlign.Center, modifier = Modifier.padding(bottom = 16.dp))

                Box(modifier = Modifier.fillMaxWidth().height(180.dp).padding(vertical = 8.dp).clickable { mostrarMenuImagen = true }, contentAlignment = Alignment.Center) {
                    if (imagenUri == null) {
                        Canvas(Modifier.fillMaxSize()) {
                            drawRoundRect(color = Color(0xFF4CAF50), style = Stroke(2f, pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 10f), 0f)), cornerRadius = CornerRadius(16.dp.toPx()))
                        }
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Box(Modifier.size(80.dp).background(Colores.VerdeClaro.copy(0.2f), CircleShape), Alignment.Center) { Icon(Icons.Default.CameraAlt, null, modifier = Modifier.size(40.dp), tint = Colores.VerdePrincipal) }
                            Text("Agrega una foto", Modifier.padding(top = 8.dp), fontWeight = FontWeight.Bold, color = Colores.TextoOscuro)
                            Text("Toma o selecciona una imagen del lugar", fontSize = 12.sp, color = Colores.TextoGris)
                        }
                    } else {
                        AsyncImage(model = imagenUri, contentDescription = null, modifier = Modifier.fillMaxSize().clip(RoundedCornerShape(16.dp)), contentScale = ContentScale.Crop)
                        Box(Modifier.fillMaxSize().padding(8.dp), contentAlignment = Alignment.TopEnd) { Icon(Icons.Default.Edit, null, tint = Color.White, modifier = Modifier.background(Colores.VerdePrincipal, CircleShape).padding(4.dp).size(20.dp)) }
                    }
                }

                CampoSeleccion("¿Que deseas reportar?", tipo, "Camión ya pasó") { mostrarMenuTipo = true }

                if (tipo == "Otro") {
                    CampoTexto("Especifique la incidencia", especificarOtro, "Escriba aquí el problema...") { especificarOtro = it }
                }

                CampoSeleccion("Selecciona el Barrio", barrio, "Santa Rosa") { mostrarMenuBarrio = true }
                CampoTexto("Dirección Exacta", direccion, "Ej: frente al Colegio primaria") { direccion = it }
                CampoTexto("Descripción", descripcion, "Agrega mas detalle del problema.......", true) { descripcion = it }

                Button(
                    onClick = {
                        val img = imagenUri
                        if (img == null) {
                            Mensajeria.error("Agrega una foto como evidencia")
                            return@Button
                        }

                        val tipoFinal = if (tipo == "Otro") especificarOtro else tipo
                        if (tipoFinal.isBlank() || barrio.isBlank() || direccion.isBlank() || descripcion.isBlank()) {
                            Mensajeria.error("Completa todos los campos requeridos para enviar tu reporte")
                            return@Button
                        }

                        val barrioEncontrado = listaBarriosModal.find { it.nombre == barrio }
                        val idBarrioInt = barrioEncontrado?.id_barrio ?: 1
                        val fechaHoraActual = SimpleDateFormat("yyyy-MM-dd HH:mm:ss", Locale.getDefault()).format(java.util.Date())

                        val denuncia = Denuncia_Modal(
                            id_barrio = idBarrioInt,
                            tipo = tipoFinal,
                            descripcion = descripcion,
                            direccion = direccion,
                            fecha_hora = fechaHoraActual,
                            imagen = img
                        )

                        vm.registrarDenuncia(context, denuncia)
                    },
                    enabled = !vm.estaCargando,
                    modifier = Modifier.fillMaxWidth().padding(vertical = 24.dp).height(54.dp),
                    shape = RoundedCornerShape(27.dp),
                    colors = ButtonDefaults.buttonColors(Colores.VerdePrincipal)
                ) {
                    if (vm.estaCargando) {
                        CircularProgressIndicator(color = Color.White, modifier = Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(10.dp))
                        Text("Enviando reporte...", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    } else {
                        Icon(Icons.AutoMirrored.Filled.Send, null, Modifier.size(20.dp), tint = Color.White)
                        Spacer(Modifier.width(8.dp))
                        Text("Enviar Reporte", fontSize = 16.sp, fontWeight = FontWeight.Bold, color = Color.White)
                    }
                }
            }
        }
    }
}

@Composable
fun CampoSeleccion(label: String, valor: String, hint: String, alHacerClic: () -> Unit) {
    Column(Modifier.padding(vertical = 8.dp).clickable { alHacerClic() }) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro, modifier = Modifier.padding(bottom = 6.dp))
        OutlinedTextField(
            value = valor, 
            onValueChange = {}, 
            modifier = Modifier.fillMaxWidth(), 
            placeholder = { Text(hint, color = Color.Gray) }, 
            trailingIcon = { Icon(Icons.Default.KeyboardArrowDown, null) }, 
            shape = RoundedCornerShape(12.dp), 
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Colores.TextoOscuro,
                unfocusedTextColor = Colores.TextoOscuro,
                focusedBorderColor = Colores.VerdePrincipal,
                unfocusedBorderColor = Colores.GrisBorde,
                disabledTextColor = Colores.TextoOscuro,
                disabledBorderColor = Colores.GrisBorde
            ), 
            readOnly = true, 
            enabled = false
        )
    }
}

@Composable
fun CampoTexto(label: String, valor: String, hint: String, largo: Boolean = false, onCambio: (String) -> Unit) {
    Column(Modifier.padding(vertical = 8.dp)) {
        Text(label, fontSize = 14.sp, fontWeight = FontWeight.Bold, color = Colores.TextoOscuro, modifier = Modifier.padding(bottom = 6.dp))
        OutlinedTextField(
            value = valor, 
            onValueChange = onCambio, 
            modifier = Modifier.fillMaxWidth().then(if(largo) Modifier.height(110.dp) else Modifier), 
            placeholder = { Text(hint, color = Color.Gray) }, 
            shape = RoundedCornerShape(12.dp), 
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Colores.TextoOscuro,
                unfocusedTextColor = Colores.TextoOscuro,
                focusedBorderColor = Colores.VerdePrincipal,
                unfocusedBorderColor = Colores.GrisBorde,
                cursorColor = Colores.VerdePrincipal
            )
        )
    }
}

@Preview(showBackground = true) @Composable fun DenunciaPreview() = Denuncia(onRegresar = {})
