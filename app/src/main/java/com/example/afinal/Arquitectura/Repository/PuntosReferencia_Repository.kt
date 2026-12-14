package com.example.afinal.Arquitectura.Repository

import com.example.afinal.Arquitectura.Modal.PuntoReferencia_Modal
import com.example.afinal.BaseDatos.API_Conexion.API_BD

object PuntosReferencia_Repository {

    suspend fun obtenerPR(barrioSeleccionado: Int): List<PuntoReferencia_Modal> {
        val datosRecividos = API_BD.realizarConsulta( "puntos_referencia/?id_barrio=$barrioSeleccionado")

        return List(datosRecividos.length()) { posicion ->
            val registro = datosRecividos.getJSONObject(posicion)

            PuntoReferencia_Modal(
                registro.getLong("id_punto_referencia"),
                registro.getString("nombre"),
                if (registro.isNull("id_ruta")) null else registro.getInt("id_ruta"),
                if (registro.isNull("nombre_ruta"))  null else registro.getString("nombre_ruta")
            )

        }
    }
}