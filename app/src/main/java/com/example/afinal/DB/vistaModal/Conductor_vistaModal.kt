package com.example.afinal.DB.vistaModal

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import com.example.afinal.DB.repositorio.Conductor_repositorio
import com.example.afinal.datos.mensajeria.Mensajeria
import com.google.firebase.messaging.FirebaseMessaging

class Conductor_vistaModal : ViewModel() {
    var mostrarDialogo by mutableStateOf(false)
    var sesionIniciada by mutableStateOf(false)
    var nombreChofer by mutableStateOf("")
    var unidadAsignada by mutableStateOf("")
    var rutaId by mutableStateOf("")
    var docIdConductor by mutableStateOf("")
    var estadoCamion by mutableStateOf("DESCONECTADO")
    var estaCargando by mutableStateOf(false)

    fun validarPin(pin: String) {
        if (pin.isBlank()) {
            Mensajeria.error("Ingresa tu PIN de seguridad")
            return
        }

        estaCargando = true
        FirebaseMessaging.getInstance().token.addOnCompleteListener { task ->
            val fcmToken = if (task.isSuccessful) task.result ?: "" else ""

            Conductor_repositorio.validarPinYVincular(
                pin = pin,
                fcmTokenActual = fcmToken,
                onExito = { datosConductor, docId ->
                    estaCargando = false
                    sesionIniciada = true
                    nombreChofer = datosConductor.Nombre
                    rutaId = datosConductor.ruta_id
                    unidadAsignada = "Unidad Asignada - ${datosConductor.ruta_id}"
                    docIdConductor = docId
                    Mensajeria.exito("¡Bienvenido, ${datosConductor.Nombre}!")
                },
                onError = { mensajeError ->
                    estaCargando = false
                    Mensajeria.error(mensajeError)
                }
            )
        }
    }

    fun iniciarRuta() {
        estadoCamion = "EN_SERVICIO"
        Mensajeria.exito("Ruta iniciada correctamente")
    }

    fun camionLleno() {
        estadoCamion = "LLENO_VACIANDO"
        Mensajeria.advertencia("Camión lleno. En traslado a vertedero.")
    }

    fun reanudarRuta() {
        estadoCamion = "EN_SERVICIO"
        Mensajeria.exito("Recorrido de recolección reanudado")
    }

    fun finalizarJornada() {
        if (docIdConductor.isNotEmpty()) {
            Conductor_repositorio.actualizarEstadoUso(docIdConductor, false)
        }
        sesionIniciada = false
        estadoCamion = "DESCONECTADO"
        nombreChofer = ""
        unidadAsignada = ""
        docIdConductor = ""
        Mensajeria.exito("Jornada finalizada y unidad liberada")
    }
}
