package com.example.afinal.Arquitectura.Repository

import android.util.Log
import com.example.afinal.Arquitectura.Modal.Camion_Modal
import com.example.afinal.BaseDatos.WebSocket.ConexionWebSocket
import com.google.gson.Gson
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject

object Camion_Repository {

    private val conexion = ConexionWebSocket()
    private val gson = Gson()
    private var rutaActual: Int? = null
    private var generacion = 0

    private val _camiones = MutableStateFlow<List<Camion_Modal>>(emptyList())
    val camiones = _camiones.asStateFlow()

    private val _conectado = MutableStateFlow(false)
    val conectado = _conectado.asStateFlow()

    private val _sincronizado = MutableStateFlow(false)
    val sincronizado = _sincronizado.asStateFlow()

    fun conectar(idRuta: Int) {
        require(idRuta > 0)
        if (rutaActual == idRuta) return

        desconectar()
        rutaActual = idRuta
        val sesion = generacion

        conexion.conectar(idRuta, { mensaje ->
            if (sesion == generacion) procesarMensaje(mensaje)
        }, { estado ->
            if (sesion == generacion) {
                _conectado.value = estado
                if (!estado) limpiarDatos()
            }
        })
    }

    private fun procesarMensaje(mensaje: String) {
        try {
            val json = JSONObject(mensaje)
            if (json.optInt("id_ruta") != rutaActual) return

            when (json.getString("evento")) {
                "snapshot" -> procesarSnapshot(json)
                "coordenadas" -> procesarCoordenadas(json)
            }
        } catch (e: Exception) {
            Log.e("Camion_Repository", "Error procesando mensaje", e)
        }
    }

    private fun procesarSnapshot(json: JSONObject) {
        if (!json.getBoolean("sincronizado")) {
            limpiarDatos()
            return
        }

        val datos = json.getJSONArray("camiones")
        val lista = mutableListOf<Camion_Modal>()

        for (i in 0 until datos.length()) {
            val camion = gson.fromJson(datos.getJSONObject(i).toString(), Camion_Modal::class.java)
            if (camion.estado && camion.id_ruta == rutaActual) lista.add(camion)
        }

        _camiones.value = lista
        _sincronizado.value = true
    }

    private fun procesarCoordenadas(json: JSONObject) {
        if (!_sincronizado.value) return

        val camion = gson.fromJson(json.toString(), Camion_Modal::class.java)
        val lista = _camiones.value.filterNot { it.id_camion == camion.id_camion }.toMutableList()

        if (camion.estado) lista.add(camion)
        _camiones.value = lista
    }

    private fun limpiarDatos() {
        _sincronizado.value = false
        _camiones.value = emptyList()
    }

    fun desconectar() {
        generacion++
        rutaActual = null
        conexion.desconectar()
        _conectado.value = false
        limpiarDatos()
    }
}