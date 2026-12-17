package com.example.afinal.Arquitectura.ViewModel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.ArchivoMapa.CalculadorTiempo
import com.example.afinal.ArchivoMapa.GestorEstadoCamion
import com.example.afinal.ArchivoMapa.SeguimientoGPS
import com.example.afinal.Arquitectura.Repository.Camion_Repository
import com.example.afinal.BaseDatos.Almacenamiento_Local.ArchivosLocales
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import com.example.afinal.componentes.EstadoPuntoRecorrido
import com.example.afinal.componentes.PuntoRecorrido
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.time.DayOfWeek
import java.time.LocalDate

class Inicio_ViewModal : ViewModel() {
    var nombreUsuario by mutableStateOf("")
    var barrioUsuario by mutableStateOf("")
    var nombreUnidad by mutableStateOf("Camión Recolector")
    var estadoServicio by mutableStateOf(false)
    var horarioRuta by mutableStateOf("")
    var proximoDiaRecoleccion by mutableStateOf("Hoy")
    var proximoDiaNombre by mutableStateOf("Miércoles")
    var proximaFechaFutura by mutableStateOf("Lunes 14")
    var esHoyDiaRecoleccion by mutableStateOf(true)
    var esHoyFeriado by mutableStateOf(false)
    var nombreFeriadoHoy by mutableStateOf("")
    var diasRutaSet by mutableStateOf<Set<DayOfWeek>>(setOf(DayOfWeek.MONDAY, DayOfWeek.WEDNESDAY, DayOfWeek.FRIDAY))
    var puntosRutaParaVisualizador by mutableStateOf<List<PuntoRecorrido>>(emptyList())
    var origenDestino by mutableStateOf(Pair("Origen", "Destino"))
    
    // --- LÓGICA DE TIEMPO REAL Y PROGRESO ---
    var calculandoTiempo by mutableStateOf(true)
    var minutosRestantes by mutableIntStateOf(0)
    var progresoRuta by mutableFloatStateOf(0.0f)
    var velocidadCamion by mutableDoubleStateOf(0.0)
    var ubicacionUsuario by mutableStateOf<LatLng?>(null)
    var ubicacionCamion by mutableStateOf<LatLng?>(null)
    var rutaTrazada by mutableStateOf<List<LatLng>>(emptyList())

    private var camionJob: Job? = null
    private var gestorGPS: SeguimientoGPS? = null
    private var appContext: Context? = null

    fun cargarDatos(context: Context) {
        appContext = context.applicationContext
        viewModelScope.launch {
            try {
                // 1. Leer configuración local del usuario (mi_configuracion.json)
                val configJson = ArchivosLocales.leerObjetoJson(context, "mi_configuracion")
                if (configJson == null) return@launch

                nombreUsuario = configJson.optString("nomUsuario", "")
                barrioUsuario = configJson.optString("barrio", "")
                
                val nombreRuta = configJson.optString("nombreRuta", "Ruta Principal")
                val id_ruta = configJson.optInt("id_ruta", 1)

                // 2. Leer horarios desde el archivo local separado (horarios_ruta_cache.json)
                val horarioArray = GestorLocal.leer(context, "horarios_ruta_cache")
                if (horarioArray != null && horarioArray.length() > 0) {
                    val regHorario = horarioArray.getJSONObject(0)
                    nombreUnidad = regHorario.optString("nombre", nombreRuta)
                    val horaInicio = regHorario.optString("hora_inicio", "06:00")
                    val horaFin = regHorario.optString("hora_fin", "12:00")
                    horarioRuta = "$horaInicio - $horaFin"

                    val diasArray = regHorario.optJSONArray("dias_recoleccion")
                    calcularProximaRecoleccion(diasArray)
                } else {
                    nombreUnidad = nombreRuta
                    horarioRuta = "06:00 - 12:00"
                }

                // 3. Leer feriados desde feriados_cache.json
                val feriadosArray = GestorLocal.leer(context, "feriados_cache")
                if (feriadosArray != null) {
                    verificarFeriadoHoy(feriadosArray)
                }

                // 4. Leer puntos de referencia desde el archivo local separado (puntos_referencia_cache.json)
                val puntosRefArray = GestorLocal.leer(context, "puntos_referencia_cache") ?: JSONArray()
                val listaTemporal = mutableListOf<PuntoRecorrido>()
                for (i in 0 until puntosRefArray.length()) {
                    val p = puntosRefArray.getJSONObject(i)
                    listaTemporal.add(PuntoRecorrido(p.getString("nombre"), EstadoPuntoRecorrido.PROXIMO))
                }
                puntosRutaParaVisualizador = listaTemporal
                if (listaTemporal.isNotEmpty()) {
                    origenDestino = Pair(listaTemporal.first().nombre, listaTemporal.last().nombre)
                }

                // 5. Leer coordenadas del mapa desde el archivo local separado (puntos_ruta_cache.json)
                val puntosRutaArray = GestorLocal.leer(context, "puntos_ruta_cache") ?: JSONArray()
                val listaCoordenadas = mutableListOf<LatLng>()
                for (i in 0 until puntosRutaArray.length()) {
                    val pr = puntosRutaArray.getJSONObject(i)
                    listaCoordenadas.add(LatLng(pr.getDouble("latitud"), pr.getDouble("longitud")))
                }
                rutaTrazada = listaCoordenadas
                if (listaCoordenadas.isNotEmpty()) {
                    actualizarProgresoYTiempo()
                }

                // 6. Iniciar vigilancia en tiempo real usando el mismo WebSocket que usa el Mapa
                iniciarSeguimientoRealWebSocket(id_ruta)

            } catch (e: Exception) {
                e.printStackTrace()
            }
        }
    }

    private fun verificarFeriadoHoy(feriadosArray: JSONArray) {
        val hoy = LocalDate.now()
        val diaActual = hoy.dayOfMonth
        val mesActual = hoy.monthValue
        val anioActual = hoy.year

        for (i in 0 until feriadosArray.length()) {
            val f = feriadosArray.getJSONObject(i)
            val dia = f.optInt("dia", 0)
            val mes = f.optInt("mes", 0)
            val anio = f.optInt("anio", 0)

            if (dia == diaActual && mes == mesActual && (anio == 0 || anio == anioActual)) {
                esHoyFeriado = true
                nombreFeriadoHoy = f.optString("nombre", "Día feriado")
                break
            }
        }
    }

    private fun calcularProximaRecoleccion(diasArray: JSONArray?) {
        val hoy = LocalDate.now()
        val diaHoy = hoy.dayOfWeek

        val conjuntoDias = mutableSetOf<DayOfWeek>()
        if (diasArray != null) {
            for (i in 0 until diasArray.length()) {
                convertirDia(diasArray.getString(i))?.let { conjuntoDias.add(it) }
            }
        }
        if (conjuntoDias.isNotEmpty()) {
            diasRutaSet = conjuntoDias
        }

        if (diaHoy in conjuntoDias || conjuntoDias.isEmpty()) {
            esHoyDiaRecoleccion = true
            proximoDiaRecoleccion = "Hoy"
            proximoDiaNombre = "Hoy"
        } else {
            esHoyDiaRecoleccion = false
            for (i in 1..7) {
                val proximaFecha = hoy.plusDays(i.toLong())
                if (proximaFecha.dayOfWeek in conjuntoDias) {
                    val diaNombre = when (proximaFecha.dayOfWeek) {
                        DayOfWeek.MONDAY -> "Lunes"
                        DayOfWeek.TUESDAY -> "Martes"
                        DayOfWeek.WEDNESDAY -> "Miércoles"
                        DayOfWeek.THURSDAY -> "Jueves"
                        DayOfWeek.FRIDAY -> "Viernes"
                        DayOfWeek.SATURDAY -> "Sábado"
                        DayOfWeek.SUNDAY -> "Domingo"
                    }
                    proximoDiaNombre = diaNombre
                    proximoDiaRecoleccion = if (i == 1) "Mañana ($diaNombre)" else "$diaNombre ${proximaFecha.dayOfMonth}"
                    break
                }
            }
        }

        // Calcular siempre la próxima fecha futura (a partir de mañana) para la segunda tarjeta
        for (i in 1..7) {
            val proximaFecha = hoy.plusDays(i.toLong())
            if (proximaFecha.dayOfWeek in conjuntoDias) {
                val diaNombre = when (proximaFecha.dayOfWeek) {
                    DayOfWeek.MONDAY -> "Lunes"
                    DayOfWeek.TUESDAY -> "Martes"
                    DayOfWeek.WEDNESDAY -> "Miércoles"
                    DayOfWeek.THURSDAY -> "Jueves"
                    DayOfWeek.FRIDAY -> "Viernes"
                    DayOfWeek.SATURDAY -> "Sábado"
                    DayOfWeek.SUNDAY -> "Domingo"
                }
                proximaFechaFutura = if (i == 1) "Mañana ($diaNombre)" else "$diaNombre ${proximaFecha.dayOfMonth}"
                break
            }
        }
    }

    private fun convertirDia(dia: String): DayOfWeek? {
        return when (dia.lowercase().trim()) {
            "lunes" -> DayOfWeek.MONDAY; "martes" -> DayOfWeek.TUESDAY
            "miercoles", "miércoles" -> DayOfWeek.WEDNESDAY
            "jueves" -> DayOfWeek.THURSDAY; "viernes" -> DayOfWeek.FRIDAY
            "sabado", "sábado" -> DayOfWeek.SATURDAY; "domingo" -> DayOfWeek.SUNDAY
            else -> null
        }
    }

    fun iniciarGpsUsuario(context: Context) {
        gestorGPS?.detener()
        gestorGPS = SeguimientoGPS(context)
        gestorGPS?.iniciar { nuevaPos ->
            ubicacionUsuario = nuevaPos
            actualizarProgresoYTiempo()
        }
    }

    fun detenerGpsUsuario() {
        gestorGPS?.detener()
        gestorGPS = null
        ubicacionUsuario = null
    }

    private fun iniciarSeguimientoRealWebSocket(idRutaInt: Int) {
        GestorEstadoCamion.iniciarSeguimiento(idRutaInt)

        camionJob?.cancel()
        camionJob = viewModelScope.launch {
            combine(
                Camion_Repository.conectado,
                Camion_Repository.sincronizado,
                Camion_Repository.camiones
            ) { conectado, sincronizado, camiones ->
                GestorEstadoCamion.evaluarEstado(conectado, sincronizado, camiones)
            }.collect { info ->
                estadoServicio = info.estaEnServicio
                ubicacionCamion = info.ubicacionCamion
                velocidadCamion = info.velocidadKmH
                if (info.estaEnServicio) {
                    actualizarProgresoYTiempo()
                }
            }
        }
    }

    private fun actualizarProgresoYTiempo() {
        val uCamion = ubicacionCamion
        val ruta = rutaTrazada
        val uUser = ubicacionUsuario

        if (uCamion != null && ruta.isNotEmpty()) {
            // 1. Actualizar el porcentaje de la barra de avance
            progresoRuta = CalculadorTiempo.calcularPorcentajeProgreso(uCamion, ruta)
            
            // 2. Actualizar el tiempo estimado si tenemos la ubicación GPS del usuario
            if (uUser != null) {
                minutosRestantes = CalculadorTiempo.estimarMinutosLlegada(uCamion, uUser, ruta, velocidadCamion)
                calculandoTiempo = false
                com.example.afinal.servicios.GestorNotificacionesLlegada.verificarYEnviar(appContext, minutosRestantes)
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        camionJob?.cancel()
        GestorEstadoCamion.detenerSeguimiento()
        gestorGPS?.detener()
    }
}
