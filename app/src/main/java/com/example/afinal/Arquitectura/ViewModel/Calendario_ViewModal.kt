package com.example.afinal.Arquitectura.ViewModel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.BaseDatos.Almacenamiento_Local.ArchivosLocales
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONArray
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth

class Calendario_ViewModal : ViewModel() {
    var barrio by mutableStateOf("")
    var diasRuta by mutableStateOf<Set<DayOfWeek>>(emptySet())
    var horaInicio by mutableStateOf("06:00")
    var horaFin by mutableStateOf("12:00")
    var estaCargando by mutableStateOf(true)
    var fechasFeriadas by mutableStateOf<Map<LocalDate, String>>(emptyMap())
    var mesActual by mutableStateOf(YearMonth.now())
    var diaSeleccionado by mutableStateOf<LocalDate>(LocalDate.now())

    fun mesAnterior() { mesActual = mesActual.minusMonths(1) }
    fun mesSiguiente() { mesActual = mesActual.plusMonths(1) }
    fun seleccionarDia(fecha: LocalDate) { diaSeleccionado = fecha }

    fun cargarDatos(context: Context) {
        estaCargando = true
        viewModelScope.launch {
            try {
                // 1. Leer y procesar archivos locales en hilo secundario IO
                val resultado = withContext(Dispatchers.IO) {
                    var barrioNombre = ""
                    var inicio = "06:00"
                    var fin = "12:00"
                    val conjuntoDias = mutableSetOf<DayOfWeek>()
                    var feriadosMap = emptyMap<LocalDate, String>()

                    val configJson = ArchivosLocales.leerObjetoJson(context, "mi_configuracion")
                    Log.d("CalendarioDebug", "📄 mi_configuracion leída: $configJson")
                    
                    if (configJson != null) {
                        barrioNombre = configJson.optString("barrio", "")

                        // Leer el archivo de horarios
                        val horarioArray = GestorLocal.leer(context, "horarios_ruta_cache")
                        Log.d("CalendarioDebug", "⏰ horarios_ruta_cache leído: $horarioArray")

                        if (horarioArray != null && horarioArray.length() > 0) {
                            val registro = horarioArray.getJSONObject(0)
                            inicio = registro.optString("hora_inicio", "06:00")
                            fin = registro.optString("hora_fin", "12:00")

                            val diasArray = registro.optJSONArray("dias_recoleccion")
                            Log.d("CalendarioDebug", "📅 diasArray extraído: $diasArray")
                            if (diasArray != null) {
                                for (i in 0 until diasArray.length()) {
                                    val diaStr = diasArray.getString(i)
                                    convertirDia(diaStr)?.let { conjuntoDias.add(it) }
                                }
                            }
                        }
                    }

                    // Leer feriados desde feriados_cache.json
                    val feriadosArray = GestorLocal.leer(context, "feriados_cache")
                    Log.d("CalendarioDebug", "📅 feriados_cache leído con ${feriadosArray?.length()} registros")
                    if (feriadosArray != null) {
                        feriadosMap = procesarFeriadosJsonMapa(feriadosArray.toString())
                    }

                    ResultadoCargaCalendario(barrioNombre, conjuntoDias, inicio, fin, feriadosMap)
                }

                // 2. Asignación de los estados en el hilo principal (Main Thread) para forzar la recomposición en Compose
                barrio = resultado.barrio
                diasRuta = resultado.diasRuta
                horaInicio = resultado.horaInicio
                horaFin = resultado.horaFin
                fechasFeriadas = resultado.fechasFeriadas
                estaCargando = false

                Log.d("CalendarioDebug", "✅ [MAIN THREAD] Estados asignados - Días de ruta: $diasRuta | Feriados: ${fechasFeriadas.size}")

            } catch (e: Exception) {
                Log.e("CalendarioVM", "Error cargando datos locales: ${e.message}", e)
                estaCargando = false
            }
        }
    }

    private fun procesarFeriadosJsonMapa(json: String): Map<LocalDate, String> {
        try {
            val array = JSONArray(json)
            val hoy = LocalDate.now()
            val anioActual = hoy.year
            val feriadosMap = mutableMapOf<LocalDate, String>()

            for (i in 0 until array.length()) {
                val f = array.getJSONObject(i)
                val dia = f.getInt("dia")
                val mes = f.getInt("mes")
                val anio = f.optInt("anio", 0)
                val nombre = f.getString("nombre")

                if (dia in 1..31 && mes in 1..12) {
                    if (anio == 0) {
                        feriadosMap[LocalDate.of(anioActual, mes, dia)] = nombre
                        feriadosMap[LocalDate.of(anioActual + 1, mes, dia)] = nombre
                    } else if (anio >= anioActual) {
                        feriadosMap[LocalDate.of(anio, mes, dia)] = nombre
                    }
                }
            }
            return feriadosMap
        } catch (e: Exception) {
            Log.e("CalendarioVM", "Error procesando JSON de feriados: ${e.message}", e)
            return emptyMap()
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

    private data class ResultadoCargaCalendario(
        val barrio: String,
        val diasRuta: Set<DayOfWeek>,
        val horaInicio: String,
        val horaFin: String,
        val fechasFeriadas: Map<LocalDate, String>
    )
}
