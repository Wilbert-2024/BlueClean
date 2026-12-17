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
import com.example.afinal.Arquitectura.Modal.Usuario_Modal
import com.example.afinal.Arquitectura.Repository.PuntosReferencia_Repository
import com.example.afinal.Arquitectura.Repository.Usuario_Repository
import com.example.afinal.BaseDatos.API_Conexion.API_BD
import com.example.afinal.BaseDatos.Almacenamiento_Local.ArchivosLocales
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import com.example.afinal.BaseDatos.Firebase.ConexionFirebase
import com.example.afinal.BaseDatos.Servicios.respaldarDatos
import com.example.afinal.datos.mensajeria.Mensajeria
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch
import org.json.JSONArray
import org.json.JSONObject
import java.time.LocalDate

class ConfiguracionInicial_ViewModal : ViewModel() {

    var listaBarrios by mutableStateOf<List<Barrio_Modal>>(emptyList())
    var listaPuntosReferencia by mutableStateOf<List<PuntoReferencia_Modal>>(emptyList())

    var nombreUsuario by mutableStateOf("")
    var barrioSeleccionado by mutableStateOf("")
    var lugarSeleccionado by mutableStateOf("")
    var rutaIdSeleccionada by mutableStateOf("")

    var estaCargando by mutableStateOf(false)
    var errorCarga by mutableStateOf(false)
    var mostrarSelectorLugares by mutableStateOf(false)

    fun cargarBarrios(context: Context) {
        estaCargando = true
        errorCarga = false
        viewModelScope.launch {
            try {
                Log.d("ConfiguracionInicial", "🌐 [POSTGRESQL] Extrayendo barrios en vivo de la API...")
                val respuestaJson = API_BD.realizarConsulta("barrios/")

                GestorLocal.guardar(context, "ListaBarrios", respuestaJson)
                Log.d("ConfiguracionInicial", "💾 [LOCAL] Archivo 'ListaBarrios.json' actualizado con ${respuestaJson.length()} barrios.")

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
                Log.e("ConfiguracionInicial", "❌ Error al cargar barrios en vivo", e)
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
            rutaIdSeleccionada = (punto.id_ruta ?: 1).toString()
        }

        mostrarSelectorLugares = false
    }

    /**
     * Función independiente que descarga y refresca todos los datos
     * remotos desde PostgreSQL.
     */
    suspend fun actualizarDatosRemotos(context: Context, id_ruta: Int): String {

        // 1. Descargar datos remotos desde PostgreSQL
        val detalleRutaJson = respaldarDatos.ejecutar(
            context,
            "detalles_ruta/?id_ruta=$id_ruta",
            "ruta_${id_ruta}_detalles"
        )

        val feriadosJson = respaldarDatos.ejecutar(
            context,
            "feriados/",
            "feriados_cache"
        )

        respaldarDatos.ejecutar(context, "barrios/", "ListaBarrios")

        val nombreRuta = if (detalleRutaJson.length() > 0) {
            detalleRutaJson.getJSONObject(0).optString("nombre", "Ruta Principal")
        } else {
            "Ruta Principal"
        }

        // 2. Separar y guardar cada categoría en su archivo JSON independiente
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

        return nombreRuta
    }

    fun finalizarConfiguracion(context: Context, onExito: () -> Unit) {

        // NUEVO: Evitar dos registros simultáneos
        if (estaCargando) return

        estaCargando = true

        viewModelScope.launch {
            try {

                // Leer si ya existía una configuración previa en el teléfono
                val configPrevia = ArchivosLocales.leerObjetoJson(
                    context,
                    "mi_configuracion"
                )

                // Determinar si tenemos datos nuevos o debemos preservar los anteriores
                val usuarioFinal = if (nombreUsuario.isNotBlank())
                    nombreUsuario
                else
                    configPrevia?.optString("nomUsuario", "") ?: ""

                val barrioFinal = if (barrioSeleccionado.isNotBlank())
                    barrioSeleccionado
                else
                    configPrevia?.optString("barrio", "") ?: ""

                val lugarFinal = if (lugarSeleccionado.isNotBlank())
                    lugarSeleccionado
                else
                    configPrevia?.optString("lugarReferencia", "") ?: ""

                if (usuarioFinal.isBlank() || barrioFinal.isBlank() || lugarFinal.isBlank()) {
                    estaCargando = false
                    Mensajeria.error("Completa tu nombre, barrio y lugar de referencia")
                    return@launch
                }

                val barrioObj = listaBarrios.find { it.nombre == barrioFinal }

                val idBarrio = barrioObj?.id_barrio
                    ?: configPrevia?.optInt("id_barrio", 0)
                    ?: 0

                val id_ruta = if (rutaIdSeleccionada.isNotBlank()) {
                    rutaIdSeleccionada.replace("ruta_", "").toIntOrNull() ?: 1
                } else {
                    configPrevia?.optInt("id_ruta", 1) ?: 1
                }

                // Preservar fecha de instalación o asignarla hoy si es primera vez
                val fechaInstalacionFinal = configPrevia
                    ?.optString("fecha_instalacion", "")
                    ?.takeIf { it.isNotBlank() }
                    ?: LocalDate.now().toString()

                // 1. Refrescar todos los archivos remotos de PostgreSQL
                // (horarios, feriados, mapas)
                val nombreRuta = actualizarDatosRemotos(context, id_ruta)


                // ==========================================
                // NUEVO: REGISTRO DE USUARIO EN POSTGRESQL
                // ==========================================

                // Recuperar el ID y token si el usuario ya fue registrado anteriormente
                var idUsuario = configPrevia?.optLong("id_usuario", 0L) ?: 0L
                var tokenFCM: String? = configPrevia?.optString("fcm_token", "")?.takeIf { it.isNotBlank() }

                // Obtener el identificador del punto de referencia seleccionado
                val puntoSeleccionado = listaPuntosReferencia.find {
                    it.nombre == lugarFinal
                }

                val idPuntoReferencia = puntoSeleccionado?.id_punto_referencia
                    ?: if (barrioSeleccionado.isBlank() && lugarSeleccionado.isBlank()) {
                        configPrevia?.optLong("id_punto_referencia", 0L) ?: 0L
                    } else {
                        0L
                    }

                // Registrar solamente si el usuario no tiene un ID guardado
                if (idUsuario <= 0L) {

                    if (idBarrio <= 0 || id_ruta <= 0 || idPuntoReferencia <= 0L) {
                        Mensajeria.error("Selecciona un barrio y punto de referencia válido")
                        estaCargando = false
                        return@launch
                    }

                    // TOKEN FCM:
                    // Obtener el token del dispositivo desde ConexionFirebase.kt
                    tokenFCM = try {
                        ConexionFirebase.obtenerTokenFCM()
                    } catch (e: Exception) {
                        Log.w("ConfiguracionInicial", "No se pudo obtener token FCM: ${e.message}")
                        null
                    }

                    // TOKEN FCM:
                    // Preparar los datos del usuario incluyendo el token
                    val usuario = Usuario_Modal(
                        nombre = usuarioFinal,
                        id_barrio = idBarrio,
                        id_ruta = id_ruta,
                        id_punto_referencia = idPuntoReferencia,
                        fcm_token = tokenFCM
                    )

                    // NUEVO: REGISTRO DE USUARIO
                    // Enviar los datos y el token FCM mediante POST a Django.
                    // PostgreSQL guarda el usuario y la API devuelve su ID.
                    idUsuario = Usuario_Repository.registrarUsuario(usuario)
                }

                // ==========================================
                // FIN DEL REGISTRO DE USUARIO
                // ==========================================


                // 2. Guardar o preservar la configuración personal
                // en mi_configuracion.json

                val configuracionUsuario = JSONObject().apply {

                    // NUEVO: ALMACENAMIENTO LOCAL
                    // Guardar el ID generado por PostgreSQL
                    put("id_usuario", idUsuario)

                    // NUEVO: ALMACENAMIENTO LOCAL
                    // Guardar el identificador del punto de referencia
                    put("id_punto_referencia", idPuntoReferencia)

                    // NUEVO: RESPALDO LOCAL DEL TOKEN FCM
                    put("fcm_token", tokenFCM ?: JSONObject.NULL)

                    // CAMPOS ORIGINALES
                    put("nomUsuario", usuarioFinal)
                    put("barrio", barrioFinal)
                    put("id_barrio", idBarrio)
                    put("lugarReferencia", lugarFinal)
                    put("id_ruta", id_ruta)
                    put("nombreRuta", nombreRuta)
                    put("fecha_instalacion", fechaInstalacionFinal)
                }

                ArchivosLocales.guardarObjetoJson(
                    context,
                    "mi_configuracion",
                    configuracionUsuario
                )

                Log.d("JSON_DEBUG", "👤 [mi_configuracion.json actualizado]:\n${configuracionUsuario.toString(4)}")

                estaCargando = false
                onExito()

            } catch (e: CancellationException) {

                // NUEVO: Respetar la cancelación de la corrutina
                estaCargando = false
                throw e

            } catch (e: Exception) {

                estaCargando = false
                e.printStackTrace()
                Mensajeria.error("Error al guardar la configuración local")
            }
        }
    }
}
