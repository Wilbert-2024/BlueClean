package com.example.afinal.Arquitectura.ViewModel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.Arquitectura.Modal.Barrio_Modal
import com.example.afinal.Arquitectura.Modal.PuntoReferencia_Modal
import com.example.afinal.Arquitectura.Repository.PuntosReferencia_Repository
import com.example.afinal.BaseDatos.API_Conexion.API_BD
import com.example.afinal.BaseDatos.Almacenamiento_Local.ArchivosLocales
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import com.example.afinal.BaseDatos.Servicios.respaldarDatos
import com.example.afinal.datos.mensajeria.Mensajeria
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class Barrio_ViewModal : ViewModel() {
    var listaBarrios by mutableStateOf<List<Barrio_Modal>>(emptyList())
    var listaPuntosReferencia by mutableStateOf<List<PuntoReferencia_Modal>>(emptyList())
    
    var nombreUsuario by mutableStateOf("")
    var barrioSeleccionado by mutableStateOf("")
    var lugarSeleccionado by mutableStateOf("")
    var rutaIdSeleccionada by mutableStateOf("")
    
    var estaCargando by mutableStateOf(false)
    var errorCarga by mutableStateOf(false)
    var mostrarSelectorLugares by mutableStateOf(false)

    fun cargarDatosExistentes(context: Context) {
        viewModelScope.launch {
            val jsonConfig = ArchivosLocales.leerObjetoJson(context, "mi_configuracion")
            if (jsonConfig != null) {
                nombreUsuario = jsonConfig.optString("nomUsuario", "")
                barrioSeleccionado = jsonConfig.optString("barrio", "")
                lugarSeleccionado = jsonConfig.optString("lugarReferencia", "")
                val id_ruta = jsonConfig.optInt("id_ruta", 1)
                rutaIdSeleccionada = "ruta_$id_ruta"
            }
        }
    }

    fun cargarBarrios(context: Context) {
        estaCargando = true
        errorCarga = false
        viewModelScope.launch {
            try {
                Log.d("SeleccionBarrio", "🌐 [POSTGRESQL] Extrayendo barrios en vivo de la API...")
                val respuestaJson = API_BD.realizarConsulta("barrios/")

                GestorLocal.guardar(context, "ListaBarrios", respuestaJson)
                Log.d("SeleccionBarrio", "💾 [LOCAL] Archivo 'ListaBarrios.json' actualizado con ${respuestaJson.length()} barrios.")

                listaBarrios = List(respuestaJson.length()) { posicion ->
                    val registro = respuestaJson.getJSONObject(posicion)
                    Barrio_Modal(
                        registro.getInt("id_barrio"),
                        registro.getString("nombre")
                    )
                }
                errorCarga = false
            } catch (e: Exception) {
                e.printStackTrace()
                Log.e("SeleccionBarrio", "❌ Error al cargar barrios en vivo", e)
                errorCarga = true
            } finally {
                estaCargando = false
            }
        }
    }

    fun seleccionarBarrioPorNombre(nombreBarrio: String) {
        barrioSeleccionado = nombreBarrio
        val barrioEncontrado = listaBarrios.find { it.nombre == nombreBarrio }
        if (barrioEncontrado == null) {
            Mensajeria.error("Barrio no encontrado")
            return
        }

        estaCargando = true
        viewModelScope.launch {
            try {
                val puntos = PuntosReferencia_Repository.obtenerPR(barrioEncontrado.id_barrio)
                listaPuntosReferencia = puntos
                estaCargando = false
                if (puntos.isNotEmpty()) {
                    mostrarSelectorLugares = true
                } else {
                    Mensajeria.error("No hay puntos de referencia en este barrio")
                }
            } catch (e: Exception) {
                estaCargando = false
                e.printStackTrace()
                Mensajeria.error("Error al obtener puntos de referencia")
            }
        }
    }

    fun seleccionarLugar(nombreLugar: String) {
        lugarSeleccionado = nombreLugar
        val punto = listaPuntosReferencia.find { it.nombre == nombreLugar }
        if (punto != null) {
            rutaIdSeleccionada = "ruta_${punto.id_ruta ?: 1}"
        }
        mostrarSelectorLugares = false
    }

    fun finalizarConfiguracion(context: Context, onExito: () -> Unit) {
        if (nombreUsuario.isBlank() || barrioSeleccionado.isBlank() || lugarSeleccionado.isBlank()) {
            Mensajeria.error("Completa tu nombre, barrio y lugar de referencia")
            return
        }

        estaCargando = true
        viewModelScope.launch {
            try {
                val barrioObj = listaBarrios.find { it.nombre == barrioSeleccionado }
                val idBarrio = barrioObj?.id_barrio ?: 0
                val id_ruta = rutaIdSeleccionada.replace("ruta_", "").toIntOrNull() ?: 1

                // 1. Descargar datos remotos desde PostgreSQL
                val detalleRutaJson = respaldarDatos.ejecutar(context, "detalles_ruta/?id_ruta=$id_ruta", "ruta_${id_ruta}_detalles")
                val feriadosJson = respaldarDatos.ejecutar(context, "feriados/", "feriados_cache")
                respaldarDatos.ejecutar(context, "barrios/", "ListaBarrios")

                val nombreRuta = if (detalleRutaJson.length() > 0) {
                    detalleRutaJson.getJSONObject(0).optString("nombre", "Ruta Principal")
                } else {
                    "Ruta Principal"
                }

                // 2. SEPARAR Y GUARDAR CADA COSA EN SU ARCHIVO JSON INDEPENDIENTE
                if (detalleRutaJson.length() > 0) {
                    val registro = detalleRutaJson.getJSONObject(0)

                    // A. Archivo exclusivo para días feriados
                    GestorLocal.guardar(context, "feriados_cache", feriadosJson)
                    Log.d("JSON_DEBUG", "📅 [feriados_cache.json]:\n${feriadosJson.toString(4)}")

                    // B. Archivo exclusivo para coordenadas del mapa (puntos_ruta)
                    val jsonPuntosRuta = registro.optJSONArray("puntos_ruta") ?: JSONArray()
                    GestorLocal.guardar(context, "puntos_ruta_cache", jsonPuntosRuta)
                    Log.d("JSON_DEBUG", "🗺️ [puntos_ruta_cache.json]:\n${jsonPuntosRuta.toString(4)}")

                    // C. Archivo exclusivo para puntos de referencia y lugares
                    val jsonPuntosRef = registro.optJSONArray("puntos_referencia") ?: JSONArray()
                    GestorLocal.guardar(context, "puntos_referencia_cache", jsonPuntosRef)
                    Log.d("JSON_DEBUG", "📍 [puntos_referencia_cache.json]:\n${jsonPuntosRef.toString(4)}")

                    // D. Archivo exclusivo para horarios y días de recolección
                    val jsonHorario = JSONArray().apply {
                        put(JSONObject().apply {
                            put("nombre", nombreRuta)
                            put("hora_inicio", registro.optString("hora_inicio", "06:00"))
                            put("hora_fin", registro.optString("hora_fin", "12:00"))
                            put("dias_recoleccion", registro.optJSONArray("dias_recoleccion") ?: JSONArray())
                        })
                    }
                    GestorLocal.guardar(context, "horarios_ruta_cache", jsonHorario)
                    Log.d("JSON_DEBUG", "⏰ [horarios_ruta_cache.json]:\n${jsonHorario.toString(4)}")
                }

                // E. Archivo exclusivo para la configuración personal del usuario
                val configuracionUsuario = JSONObject().apply {
                    put("nomUsuario", nombreUsuario)
                    put("barrio", barrioSeleccionado)
                    put("id_barrio", idBarrio)
                    put("lugarReferencia", lugarSeleccionado)
                    put("id_ruta", id_ruta)
                    put("nombreRuta", nombreRuta)
                }
                ArchivosLocales.guardarObjetoJson(context, "mi_configuracion", configuracionUsuario)
                Log.d("JSON_DEBUG", "👤 [mi_configuracion.json]:\n${configuracionUsuario.toString(4)}")

                estaCargando = false
                onExito()
            } catch (e: Exception) {
                estaCargando = false
                e.printStackTrace()
                Mensajeria.error("Error al guardar la configuración local")
            }
        }
    }
}
