package com.example.afinal.Arquitectura.Repository

import android.util.Log
import com.example.afinal.Arquitectura.Modal.Notificacion_Modal
import com.example.afinal.BaseDatos.API_Conexion.API_BD

object Notificacion_Repository {
    suspend fun obtenerNotificaciones(fecha_instalacion: String, id_ruta: Int?): List<Notificacion_Modal> {
        var consulta = "notificaciones/?fecha_instalacion=$fecha_instalacion"

        if (id_ruta != null) { consulta += "&id_ruta=$id_ruta" }

        Log.d("NOTIF_DEBUG", "🌐 Consulta Notificaciones API: api/$consulta")
        val respuesta = API_BD.realizarConsulta(consulta)
        Log.d("NOTIF_DEBUG", "📄 Respuesta PostgreSQL (${respuesta.length()} registros):\n${respuesta.toString(4)}")

        return List(respuesta.length()) { posicion ->
            val registro = respuesta.getJSONObject(posicion)

            Notificacion_Modal(
                registro.getLong("id_notificacion"),
                if (registro.isNull("id_ruta")) null else registro.getInt("id_ruta"),
                registro.optString("destino", ""),
                registro.optString("tipo", ""),
                registro.optString("titulo", ""),
                registro.optString("mensaje", ""),
                registro.optString("fecha_hora", "")
            )
        }
    }
}
