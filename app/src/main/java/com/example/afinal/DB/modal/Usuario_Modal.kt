package com.example.afinal.DB.modal

import com.google.firebase.Timestamp

object Usuario_Modal {
    data class Datos(
        val nomUsuario: String = "",
        val barrio: String = "",
        val lugarReferencia: String = "",
        val rutaId: String = "",
        val fcmToken: String = "",
        val fecha_Hora: Timestamp = Timestamp.now(),
        val estadoUso: Boolean = false,
        val accesoBloqueado: Boolean = false
    )
}
