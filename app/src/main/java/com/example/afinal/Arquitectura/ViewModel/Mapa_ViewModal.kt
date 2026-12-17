package com.example.afinal.Arquitectura.ViewModel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableDoubleStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.ArchivoMapa.CalculadorTiempo
import com.example.afinal.ArchivoMapa.SeguimientoGPS
import com.example.afinal.Arquitectura.Repository.Camion_Repository
import com.example.afinal.BaseDatos.Almacenamiento_Local.ArchivosLocales
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject

class Mapa_ViewModal : ViewModel() {
    var barrioUsuario by mutableStateOf("")
    var ubicacionCamion by mutableStateOf<LatLng?>(null)
    var ubicacionUsuario by mutableStateOf<LatLng?>(null)
    var rutaTrazada by mutableStateOf<List<LatLng>>(emptyList())
    var proximasParadas by mutableStateOf<List<String>>(emptyList())
    var estaCargando by mutableStateOf(true)
    var minutosRestantes by mutableIntStateOf(0)
    var velocidadCamion by mutableDoubleStateOf(0.0)

    // Estados idénticos a Prueba.kt
    var estadoServicioTexto by mutableStateOf("SIN INFORMACIÓN")
    var estaEnServicio by mutableStateOf(false)

    private var camionJob: Job? = null
    private var gestorGPS: SeguimientoGPS? = null
    private var appContext: Context? = null

    fun cargarDatos(context: Context) {
        appContext = context.applicationContext
        estaCargando = true

        viewModelScope.launch(Dispatchers.IO) {
            try {
                // 1. Leer datos de sesión de la nueva arquitectura (mi_configuracion.json)
                val configJson = ArchivosLocales.leerObjetoJson(context, "mi_configuracion")
                barrioUsuario = configJson?.optString("barrio", "") ?: ""
                val rutaId = configJson?.optString("id_ruta", "1") ?: "1"

                // 2. Leer coordenadas de la calle desde puntos_ruta_cache.json
                val puntosRutaArray = GestorLocal.leer(context, "puntos_ruta_cache") ?: JSONArray()
                val listaCoordenadas = mutableListOf<LatLng>()
                for (i in 0 until puntosRutaArray.length()) {
                    val item = puntosRutaArray.get(i)
                    if (item is JSONObject) {
                        val lat = when {
                            item.has("latitude") -> item.getDouble("latitude")
                            item.has("latitud") -> item.getDouble("latitud")
                            item.has("lat") -> item.getDouble("lat")
                            else -> 0.0
                        }
                        val lng = when {
                            item.has("longitude") -> item.getDouble("longitude")
                            item.has("longitud") -> item.getDouble("longitud")
                            item.has("lng") -> item.getDouble("lng")
                            else -> 0.0
                        }
                        if (lat != 0.0 && lng != 0.0) listaCoordenadas.add(LatLng(lat, lng))
                    } else if (item is JSONArray && item.length() >= 2) {
                        val lat = item.getDouble(0)
                        val lng = item.getDouble(1)
                        if (lat != 0.0 && lng != 0.0) listaCoordenadas.add(LatLng(lat, lng))
                    }
                }
                rutaTrazada = listaCoordenadas

                // 3. Leer puntos de referencia desde puntos_referencia_cache.json
                val puntosRefArray = GestorLocal.leer(context, "puntos_referencia_cache") ?: JSONArray()
                val paradas = mutableListOf<String>()
                for (i in 0 until puntosRefArray.length()) {
                    val obj = puntosRefArray.getJSONObject(i)
                    val nombre = obj.optString("nombre", obj.optString("Nombre", ""))
                    if (nombre.isNotEmpty()) paradas.add(nombre)
                }
                proximasParadas = paradas

                intentarCalcularTiempo()
                iniciarSeguimientoCamion(rutaId)
            } catch (e: Exception) {
                Log.e("Mapa_ViewModal", "Error leyendo datos del mapa", e)
            } finally {
                estaCargando = false
            }
        }
    }

    fun iniciarGpsUsuario(context: Context) {
        gestorGPS?.detener()
        gestorGPS = SeguimientoGPS(context)
        gestorGPS?.iniciar { nuevaUbicacion ->
            ubicacionUsuario = nuevaUbicacion
            intentarCalcularTiempo()
        }
    }

    fun detenerGpsUsuario() {
        gestorGPS?.detener()
        gestorGPS = null
        ubicacionUsuario = null
    }

    private fun iniciarSeguimientoCamion(rutaId: String) {
        val idRutaInt = rutaId.toIntOrNull() ?: 1
        Camion_Repository.conectar(idRutaInt)

        camionJob?.cancel()
        camionJob = viewModelScope.launch {
            combine(
                Camion_Repository.sincronizado,
                Camion_Repository.camiones
            ) { sincronizado, camiones ->
                Pair(sincronizado, camiones)
            }.collect { (sincronizado, camiones) ->
                if (!sincronizado) {
                    estadoServicioTexto = "SIN INFORMACIÓN"
                    estaEnServicio = false
                    ubicacionCamion = null
                } else if (camiones.isNotEmpty()) {
                    val camionActivo = camiones.firstOrNull { it.estado }
                    if (camionActivo != null && camionActivo.latitud != null && camionActivo.longitud != null) {
                        estadoServicioTexto = "EN SERVICIO"
                        estaEnServicio = true
                        ubicacionCamion = LatLng(camionActivo.latitud, camionActivo.longitud)
                        velocidadCamion = camionActivo.velocidad_kmh ?: 0.0
                        intentarCalcularTiempo()
                    } else {
                        estadoServicioTexto = "INACTIVO"
                        estaEnServicio = false
                        ubicacionCamion = null
                    }
                } else {
                    estadoServicioTexto = "INACTIVO"
                    estaEnServicio = false
                    ubicacionCamion = null
                }
                verificarCargaCompleta()
            }
        }
    }

    private fun intentarCalcularTiempo() {
        val uUser = ubicacionUsuario
        val uCamion = ubicacionCamion
        val ruta = rutaTrazada

        if (uUser != null && uCamion != null && ruta.isNotEmpty()) {
            minutosRestantes = CalculadorTiempo.estimarMinutosLlegada(uCamion, uUser, ruta, velocidadCamion)
            com.example.afinal.servicios.GestorNotificacionesLlegada.verificarYEnviar(appContext, minutosRestantes)
        }
    }

    private fun verificarCargaCompleta() {
        if (rutaTrazada.isNotEmpty()) estaCargando = false
    }

    override fun onCleared() {
        super.onCleared()
        camionJob?.cancel()
        Camion_Repository.desconectar()
        gestorGPS?.detener()
    }
}
