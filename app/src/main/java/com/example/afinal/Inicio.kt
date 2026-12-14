package com.example.afinal

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.location.LocationManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalLifecycleOwner
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import com.example.afinal.R
import com.example.afinal.ArchivoMapa.GestorPermisosMapa
import com.example.afinal.Arquitectura.ViewModel.Inicio_ViewModal
import com.example.afinal.componentes.IndicadorRuta
import com.example.afinal.componentes.VisualizadorRuta
import com.example.afinal.datos.Colores
import com.example.afinal.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun Inicio(
    onNavegarADenuncia: () -> Unit = {},
    onNavegarAAvisos: () -> Unit = {},
    cantidadNoLeidos: Int = 0
) {
    val context = LocalContext.current
    val cicloVidaOwner = LocalLifecycleOwner.current

    val vm = remember { Inicio_ViewModal() }
    var estaCargando by remember { mutableStateOf(true) }
    var mostrarRuta by remember { mutableStateOf(false) }

    // --- ESTADOS DE CONTROL DE GPS Y CÁLCULO ---
    var permisoConcedido by remember { mutableStateOf(GestorPermisosMapa.tienePermisoUbicacion(context)) }
    var gpsActivo by remember { mutableStateOf(GestorPermisosMapa.verificarGpsActivo(context)) }
    val ubicaActiva = permisoConcedido && gpsActivo
    val estaCalculando = ubicaActiva && vm.estadoServicio && vm.calculandoTiempo
    var puntosCargando by remember { mutableIntStateOf(1) }

    LaunchedEffect(estaCalculando) {
        if (estaCalculando) {
            while (true) {
                kotlinx.coroutines.delay(400L)
                puntosCargando = (puntosCargando % 3) + 1
            }
        }
    }

    // --- ANIMACIÓN DE PARPADEO Y PULSO CONTINUO MIENTRAS EL GPS ESTÉ APAGADO ---
    val transicionParpadeo = rememberInfiniteTransition(label = "pulsoAvisoGps")
    val alfaAviso by transicionParpadeo.animateFloat(
        initialValue = 1f,targetValue = 0.55f,
        animationSpec = infiniteRepeatable( animation = tween(800, easing = FastOutSlowInEasing),  repeatMode = RepeatMode.Reverse ),
        label = "alfaAviso"
    )
    val escalaAviso by transicionParpadeo.animateFloat(
        initialValue = 0.97f,targetValue = 1.03f,
        animationSpec = infiniteRepeatable( animation = tween(800, easing = FastOutSlowInEasing), repeatMode = RepeatMode.Reverse ),
        label = "escalaAviso"
    )

    val lanzadorPermiso = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { concedido ->
        permisoConcedido = concedido
        gpsActivo = GestorPermisosMapa.verificarGpsActivo(context)
        if (concedido && gpsActivo) {
            vm.iniciarGpsUsuario(context)
        } else {
            vm.detenerGpsUsuario()
        }
    }

    // Observar ciclo de vida para verificar GPS
    DisposableEffect(cicloVidaOwner.lifecycle) {
        val observador = LifecycleEventObserver { _, evento ->
            if (evento == Lifecycle.Event.ON_RESUME) {
                permisoConcedido = GestorPermisosMapa.tienePermisoUbicacion(context)
                gpsActivo = GestorPermisosMapa.verificarGpsActivo(context)
                if (permisoConcedido && gpsActivo) {
                    vm.iniciarGpsUsuario(context)
                } else {
                    vm.detenerGpsUsuario()
                }
            }
        }
        cicloVidaOwner.lifecycle.addObserver(observador)
        onDispose { cicloVidaOwner.lifecycle.removeObserver(observador) }
    }

    // Receptor nativo de cambios de GPS en tiempo real
    DisposableEffect(context) {
        val receptorGps = object : BroadcastReceiver() {
            override fun onReceive(c: Context?, intent: Intent?) {
                if (intent?.action == LocationManager.PROVIDERS_CHANGED_ACTION) {
                    val tienePermiso = GestorPermisosMapa.tienePermisoUbicacion(context)
                    val tieneGps = GestorPermisosMapa.verificarGpsActivo(context)
                    permisoConcedido = tienePermiso
                    gpsActivo = tieneGps
                    if (tienePermiso && tieneGps) {
                        vm.iniciarGpsUsuario(context)
                    } else {
                        vm.detenerGpsUsuario()
                    }
                }
            }
        }
        val filtro = IntentFilter(LocationManager.PROVIDERS_CHANGED_ACTION)
        context.registerReceiver(receptorGps, filtro)
        onDispose {
            try { context.unregisterReceiver(receptorGps) } catch (_: Exception) {}
        }
    }

    LaunchedEffect(Unit) {
        vm.cargarDatos(context)
        if (GestorPermisosMapa.tienePermisoUbicacion(context) && GestorPermisosMapa.verificarGpsActivo(context)) {
            vm.iniciarGpsUsuario(context)
        }
        estaCargando = false
    }

    VisualizadorRuta(
        mostrar = mostrarRuta,
        onDismiss = { mostrarRuta = false },
        puntosCargados = vm.puntosRutaParaVisualizador
    )

    if (estaCargando) {
        Box(modifier = Modifier.fillMaxSize().background(Colores.GrisFondo), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = Colores.VerdePrincipal, strokeWidth = 3.dp)
        }
    } else {
        Box(modifier = Modifier.fillMaxSize().background(Color(0xFFF4FBF7))) {
            // Esquina superior derecha con onda fluida
            OndaSuperior()

            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.BottomCenter) {
                OndaInferior()
            }

            Box( modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState())  ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .statusBarsPadding()
                        .padding(horizontal = 16.dp)
                        .padding(bottom = 16.dp)
                ) {
                    // --- CABECERA COMPACTA ---
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 8.dp, bottom = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hola, ${vm.nombreUsuario}",
                                fontSize = 21.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = Color(0xFF111827)
                            )
                            Spacer(modifier = Modifier.height(1.dp))
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(
                                    Icons.Default.Place,
                                    contentDescription = null,
                                    tint = Color(0xFF047857),
                                    modifier = Modifier.size(15.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = vm.barrioUsuario,
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF6B7280)
                                )
                            }
                        }

                        BadgedBox(
                            badge = {
                                if (cantidadNoLeidos > 0) {
                                    Badge(containerColor = Color(0xFFEF4444), contentColor = Color.White) {
                                        Text(text = if (cantidadNoLeidos > 99) "99+" else cantidadNoLeidos.toString())
                                    }
                                }
                            }
                        ) {
                            IconButton(
                                onClick = onNavegarAAvisos,
                                modifier = Modifier
                                    .size(38.dp)
                                    .clip(CircleShape)
                                    .background(Color(0xFFF3F4F6))
                            ) {
                                Icon(Icons.Default.Notifications, "Avisos", tint = Color(0xFF374151), modifier = Modifier.size(20.dp))
                            }
                        }
                    }

                    // --- TARJETA PRINCIPAL VERDE (HERO CARD COMPACTA) ---
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(6.dp, RoundedCornerShape(22.dp), spotColor = Color(0xFF047857).copy(0.25f)),
                        shape = RoundedCornerShape(22.dp),
                        colors = CardDefaults.cardColors(containerColor = Color(0xFF024927))
                    ) {
                        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
                            // Header interno
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(modifier = Modifier.width(3.dp).height(14.dp).background(Color(0xFF34D399), RoundedCornerShape(2.dp)))
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text(
                                        text = vm.nombreUnidad.uppercase(),
                                        fontSize = 13.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color.White,
                                        letterSpacing = 0.5.sp
                                    )
                                }

                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (vm.estadoServicio) Color(0xFFA7F3D0) else Color(0xFFFCA5A5)
                                ) {
                                    Row(
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Icon(
                                            if (vm.estadoServicio) Icons.Default.CheckCircle else Icons.Default.Cancel,
                                            contentDescription = null,
                                            tint = if (vm.estadoServicio) Color(0xFF065F46) else Color(0xFF991B1B),
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Spacer(modifier = Modifier.width(3.dp))
                                        Text(
                                            text = if (vm.estadoServicio) "En servicio" else "Inactivo",
                                            fontSize = 11.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (vm.estadoServicio) Color(0xFF065F46) else Color(0xFF991B1B)
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.height(10.dp))

                            // Centro: ETA y Camión
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column {
                                    if (estaCalculando) {
                                        Text("Calculando" + ".".repeat(puntosCargando), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBBF24))
                                    } else {
                                        val textoLlegada = if (!ubicaActiva) {
                                            vm.horarioRuta
                                        } else if (vm.estadoServicio) {
                                            when (vm.minutosRestantes) {
                                                -1 -> "Pasó"
                                                0 -> "¡Llegando!"
                                                else -> if (vm.minutosRestantes > 0) "${vm.minutosRestantes} min" else vm.horarioRuta
                                            }
                                        } else {
                                            vm.horarioRuta
                                        }

                                        Text(
                                            text = textoLlegada,
                                            fontSize = 32.sp,
                                            fontWeight = FontWeight.ExtraBold,
                                            color = Color.White
                                        )
                                    }
                                    Text(
                                        text = "Llegada estimada",
                                        fontSize = 12.sp,
                                        fontWeight = FontWeight.Medium,
                                        color = Color.White.copy(0.8f)
                                    )
                                }

                                Image(
                                    painter = painterResource(id = R.drawable.camion),
                                    contentDescription = null,
                                    modifier = Modifier.size(80.dp, 48.dp),
                                    contentScale = ContentScale.Fit
                                )
                            }

                            Spacer(modifier = Modifier.height(14.dp))

                            // Indicador gráfico de avance (Con texto blanco de origen y destino)
                            IndicadorRuta(
                                origen = vm.origenDestino.first,
                                destino = vm.origenDestino.second,
                                progreso = vm.progresoRuta,
                                estaActivo = vm.estadoServicio,
                                colorTexto = Color.White
                            )
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- TARJETA CENTRAL: DÍA DE RECOLECCIÓN DINÁMICO ---
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .shadow(4.dp, RoundedCornerShape(20.dp), spotColor = Color(0xFF047857).copy(0.12f)),
                        shape = RoundedCornerShape(20.dp),
                        colors = CardDefaults.cardColors(containerColor = Color.White)
                    ) {
                        Row(
                            modifier = Modifier.padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(16.dp))
                                    .background(if (vm.esHoyDiaRecoleccion) Color(0xFFD1FAE5) else Color(0xFFFEF3C7)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (vm.esHoyDiaRecoleccion) Icons.Default.DateRange else Icons.Default.Event,
                                    contentDescription = null,
                                    tint = if (vm.esHoyDiaRecoleccion) Color(0xFF047857) else Color(0xFFD97706),
                                    modifier = Modifier.size(26.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(14.dp))

                            Column(modifier = Modifier.weight(1f)) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(
                                        text = vm.proximoDiaRecoleccion,
                                        fontSize = 15.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        color = Color(0xFF111827)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Surface(
                                        shape = RoundedCornerShape(50),
                                        color = if (vm.esHoyDiaRecoleccion) Color(0xFFA7F3D0) else Color(0xFFFDE68A)
                                    ) {
                                        Text(
                                            text = if (vm.esHoyDiaRecoleccion) "Hoy activo" else "Próxima fecha",
                                            fontSize = 10.sp,
                                            fontWeight = FontWeight.Bold,
                                            color = if (vm.esHoyDiaRecoleccion) Color(0xFF065F46) else Color(0xFF92400E),
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 2.dp)
                                        )
                                    }
                                }
                                Spacer(modifier = Modifier.height(2.dp))
                                Text(
                                    text = if (vm.esHoyDiaRecoleccion) "Día de recolección en tu zona" else "Próximo día programado",
                                    fontSize = 13.sp,
                                    fontWeight = FontWeight.SemiBold,
                                    color = Color(0xFF374151)
                                )
                                Text(
                                    text = "${vm.horarioRuta} · ${vm.nombreUnidad}",
                                    fontSize = 11.sp,
                                    color = Color(0xFF6B7280)
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(12.dp))

                    // --- CUADRÍCULA INFERIOR (2 TARJETAS COMPACTAS CON ÍCONOS Y CUADROS ORIGINALES) ---
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        // Tarjeta 1: Lugares de la ruta
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(95.dp)
                                .shadow(3.dp, RoundedCornerShape(18.dp), spotColor = Color.Black.copy(0.04f))
                                .clickable { mostrarRuta = true },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF004527)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Route,
                                        contentDescription = null,
                                        tint = Color.White,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Lugares de la ruta",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111827),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }

                        // Tarjeta 2: Reportar incidencia
                        Card(
                            modifier = Modifier
                                .weight(1f)
                                .height(95.dp)
                                .shadow(3.dp, RoundedCornerShape(18.dp), spotColor = Color.Black.copy(0.04f))
                                .clickable { onNavegarADenuncia() },
                            shape = RoundedCornerShape(18.dp),
                            colors = CardDefaults.cardColors(containerColor = Color.White)
                        ) {
                            Column(
                                modifier = Modifier.fillMaxSize().padding(10.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.Center
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(36.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFFFFEBEE)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = Color(0xFFD32F2F),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = "Reportar incidencia",
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = Color(0xFF111827),
                                    textAlign = TextAlign.Center
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(24.dp))
                }
            }

            // --- CÁPSULA / PÍLDORA FLOTANTE MINIMALISTA OSCURA FLOTANDO ABAJO ---
            AnimatedVisibility(
                visible = !ubicaActiva,
                enter = fadeIn(tween(600)) + slideInVertically(animationSpec = tween(600), initialOffsetY = { it }),
                exit = fadeOut(tween(600)) + slideOutVertically(animationSpec = tween(600), targetOffsetY = { it }),
                modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 12.dp, start = 12.dp, end = 12.dp)
            ) {
                Surface(
                    modifier = Modifier.shadow(6.dp, CircleShape).clip(CircleShape),
                    color = Color(0xFF1E293B)
                ) {
                    Row(
                        modifier = Modifier.padding(start = 12.dp, end = 6.dp, top = 6.dp, bottom = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f, fill = false)
                        ) {
                            Icon(
                                imageVector = Icons.Default.LocationOff,
                                contentDescription = null, tint = Color(0xFFF59E0B), modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text( text = "Activa GPS para ver en tiempo real", color = Color.White, fontSize = 11.sp,fontWeight = FontWeight.Bold )
                        }

                        Spacer(Modifier.width(8.dp))

                        Surface(
                            modifier = Modifier.scale(escalaAviso).alpha(alfaAviso).clip(CircleShape)
                                .clickable {
                                    if (!permisoConcedido) {
                                        lanzadorPermiso.launch(Manifest.permission.ACCESS_FINE_LOCATION)
                                    } else if (!gpsActivo) {
                                        GestorPermisosMapa.abrirAjustesGps(context)
                                    }
                                },
                            color = Color(0xFFF59E0B)
                        ) {
                            Text(text = "Activar",color = Color.White,fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp) )
                        }
                    }
                }
            }
        }
    }
}

// --- COMPONENTES DE ESQUINAS VERDES FLUIDAS (ACENTOS DE RINCÓN) ---
@Composable
fun OndaSuperior() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(180.dp),
        contentAlignment = Alignment.TopEnd
    ) {
        Canvas(modifier = Modifier.size(260.dp, 180.dp)) {
            val width = size.width
            val height = size.height
            val path = Path().apply {
                moveTo(width * 0.2f, 0f)
                quadraticTo(width * 0.05f, height * 0.5f, width, height * 0.85f)
                lineTo(width, 0f)
                close()
            }
            drawPath(
                path = path,
                brush = Brush.radialGradient(
                    colors = listOf(Color(0xFF34D399).copy(alpha = 0.5f), Color(0xFF047857).copy(alpha = 0.3f)),
                    center = androidx.compose.ui.geometry.Offset(width, 0f),
                    radius = width
                )
            )
        }
    }
}

@Composable
fun OndaInferior() {
    Canvas(modifier = Modifier.fillMaxWidth().height(110.dp)) {
        val width = size.width
        val height = size.height

        val pathBase = Path().apply {
            moveTo(0f, height)
            lineTo(0f, height * 0.7f)
            quadraticTo(width * 0.45f, height * 0.35f, width, height * 0.6f)
            lineTo(width, height)
            close()
        }
        drawPath(
            path = pathBase,
            brush = Brush.verticalGradient(
                colors = listOf(Color(0xFF059669).copy(alpha = 0.25f), Color(0xFF047857).copy(alpha = 0.45f))
            )
        )
    }
}

@Composable
fun EstadoServicio(estaActivo: Boolean) {
    val colorBase = if (estaActivo) Colores.VerdePrincipal else Color(0xFFD32F2F)
    val transicion = rememberInfiniteTransition()
    val escala by transicion.animateFloat(0.8f, 1.4f, infiniteRepeatable(tween(1000), RepeatMode.Reverse))
    val alfa by transicion.animateFloat(1f, 0.3f, infiniteRepeatable(tween(1000), RepeatMode.Reverse))

    Row(modifier = Modifier.clip(CircleShape).background(if (estaActivo) Colores.VerdeClaro else Color(0xFFFFEBEE)).padding(horizontal = 16.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(contentAlignment = Alignment.Center) {
            Box(Modifier.size(10.dp).scale(escala).alpha(alfa).clip(CircleShape).background(colorBase))
            Box(Modifier.size(6.dp).clip(CircleShape).background(colorBase))
        }
        Spacer(Modifier.width(6.dp))
        Text(if (estaActivo) "En servicio" else "Inactivo", fontSize = 11.sp, fontWeight = FontWeight.ExtraBold, color = colorBase)
    }
}

@Preview(showBackground = true, widthDp = 390, heightDp = 844)
@Composable
fun PreviewInicio() = FinalTheme { Inicio({}) }
