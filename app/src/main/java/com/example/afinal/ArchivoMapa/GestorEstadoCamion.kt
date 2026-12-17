package com.example.afinal.ArchivoMapa

import com.example.afinal.Arquitectura.Repository.Camion_Repository
import com.google.android.gms.maps.model.LatLng
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

data class EstadoCamionInfo(
    val ubicacionCamion: LatLng? = null,
    val velocidadKmH: Double = 0.0,
    val mensajeEstado: String? = null,
    val estaEnServicio: Boolean = false
)

object GestorEstadoCamion {
    private val _estadoActual = MutableStateFlow(EstadoCamionInfo())
    val estadoActual: StateFlow<EstadoCamionInfo> = _estadoActual.asStateFlow()

    fun iniciarSeguimiento(idRuta: Int) {
        Camion_Repository.conectar(idRuta)
    }

    fun evaluarEstado(
        conectado: Boolean,
        sincronizado: Boolean,
        camiones: List<com.example.afinal.Arquitectura.Modal.Camion_Modal>
    ): EstadoCamionInfo {
        if (!conectado || !sincronizado) {
            val info = EstadoCamionInfo(
                ubicacionCamion = null,
                velocidadKmH = 0.0,
                mensajeEstado = "Hemos perdido conexión con el camión...",
                estaEnServicio = false
            )
            _estadoActual.value = info
            return info
        }

        val camionActivo = camiones.firstOrNull { it.estado }

        if (camionActivo == null || camionActivo.latitud == null || camionActivo.longitud == null) {
            val info = EstadoCamionInfo(
                ubicacionCamion = null,
                velocidadKmH = 0.0,
                mensajeEstado = "El camión está apagado",
                estaEnServicio = false
            )
            _estadoActual.value = info
            return info
        }

        val info = EstadoCamionInfo(
            ubicacionCamion = LatLng(camionActivo.latitud, camionActivo.longitud),
            velocidadKmH = camionActivo.velocidad_kmh ?: 0.0,
            mensajeEstado = null,
            estaEnServicio = true
        )
        _estadoActual.value = info
        return info
    }

    fun detenerSeguimiento() {
        Camion_Repository.desconectar()
        _estadoActual.value = EstadoCamionInfo()
    }
}
