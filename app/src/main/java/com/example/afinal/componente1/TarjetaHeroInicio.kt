package com.example.afinal.componente1

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.afinal.Arquitectura.ViewModel.Inicio_ViewModal
import com.example.afinal.R
import com.example.afinal.componentes.IndicadorRuta

@Composable
fun TarjetaHeroInicio(
    vm: Inicio_ViewModal,
    ubicaActiva: Boolean,
    estaCalculando: Boolean,
    puntosCargando: Int
) {
    val esFeriado = vm.esHoyFeriado
    val colorContenedor = if (esFeriado) Color(0xFF5C4015) else Color(0xFF024927)

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .shadow(6.dp, RoundedCornerShape(22.dp), spotColor = if (esFeriado) Color(0xFF5C4015).copy(0.25f) else Color(0xFF047857).copy(0.25f)),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(containerColor = colorContenedor)
    ) {
        Column(modifier = Modifier.fillMaxWidth().padding(14.dp)) {
            // Header interno: | RUTA 1 y Pastilla Inteligente
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.width(3.dp).height(14.dp).background(if (esFeriado) Color(0xFFFBBF24) else Color(0xFF34D399), RoundedCornerShape(2.dp)))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = vm.nombreUnidad.uppercase(),
                        fontSize = 13.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White,
                        letterSpacing = 0.5.sp
                    )
                }

                // PASTILLA INTELIGENTE CON LOS 3 ESCENARIOS
                val (colorFondoPastilla, colorTextoPastilla, iconoPastilla, textoPastilla) = when {
                    esFeriado -> Quadruple(Color(0xFFFEF3C7), Color(0xFF78350F), Icons.Default.EventBusy, "Servicio suspendido")
                    vm.estadoServicio -> Quadruple(Color(0xFFA7F3D0), Color(0xFF065F46), Icons.Default.CheckCircle, "En servicio")
                    vm.esHoyDiaRecoleccion -> Quadruple(Color(0xFFE0F2FE), Color(0xFF0369A1), Icons.Default.DateRange, "Salida programada")
                    else -> Quadruple(Color(0xFFE0F2FE), Color(0xFF0369A1), Icons.Default.DateRange, "Servicio programado")
                }

                Surface(
                    shape = RoundedCornerShape(50),
                    color = colorFondoPastilla
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 3.5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            iconoPastilla,
                            contentDescription = null,
                            tint = colorTextoPastilla,
                            modifier = Modifier.size(13.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = textoPastilla,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = colorTextoPastilla
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            // Centro: Texto Principal e Imagen
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    if (esFeriado) {
                        Text(
                            text = "Día feriado",
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Hoy no habrá recolección",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(0.85f)
                        )
                    } else if (estaCalculando) {
                        Text("Calculando" + ".".repeat(puntosCargando), fontSize = 24.sp, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFBBF24))
                    } else if (vm.estadoServicio) {
                        val textoLlegada = if (!ubicaActiva) {
                            vm.horarioRuta
                        } else {
                            when (vm.minutosRestantes) {
                                -1 -> "Pasó"
                                0 -> "¡Llegando!"
                                else -> if (vm.minutosRestantes > 0) "${vm.minutosRestantes} min" else vm.horarioRuta
                            }
                        }

                        Text(
                            text = textoLlegada,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Llegada estimada",
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                            color = Color.White.copy(0.8f)
                        )
                    } else if (vm.esHoyDiaRecoleccion) {
                        Text(
                            text = "Hoy",
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Día de recolección",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(0.85f)
                        )
                    } else {
                        Text(
                            text = vm.proximoDiaNombre,
                            fontSize = 32.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = "Próxima recolección",
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White.copy(0.85f)
                        )
                    }
                }

                if (esFeriado) {
                    Box(
                        modifier = Modifier
                            .size(60.dp)
                            .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(16.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            Icons.Default.EventBusy,
                            contentDescription = null,
                            tint = Color.White.copy(0.9f),
                            modifier = Modifier.size(36.dp)
                        )
                    }
                } else {
                    Image(
                        painter = painterResource(id = R.drawable.camion),
                        contentDescription = null,
                        modifier = Modifier.size(80.dp, 48.dp),
                        contentScale = ContentScale.Fit
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Base de la Tarjeta: IndicadorRuta si está en servicio o Subtexto si no
            if (vm.estadoServicio && !esFeriado) {
                IndicadorRuta(
                    origen = vm.origenDestino.first,
                    destino = vm.origenDestino.second,
                    progreso = vm.progresoRuta,
                    estaActivo = true,
                    colorTexto = Color.White
                )
            } else {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.padding(vertical = 4.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Schedule,
                        contentDescription = null,
                        tint = Color.White.copy(0.85f),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = when {
                            esFeriado -> if (vm.nombreFeriadoHoy.isNotEmpty()) "${vm.nombreFeriadoHoy} · Servicio suspendido" else "Servicio suspendido por día festivo"
                            vm.esHoyDiaRecoleccion -> "El camión aún no ha salido"
                            else -> "${vm.horarioRuta}"
                        },
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        color = Color.White.copy(0.85f)
                    )
                }
            }
        }
    }
}

private data class Quadruple<A, B, C, D>(val first: A, val second: B, val third: C, val fourth: D)
