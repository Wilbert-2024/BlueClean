package com.example.afinal.Arquitectura.Repository

import com.example.afinal.Arquitectura.Modal.Barrio_Modal
import com.example.afinal.BaseDatos.API_Conexion.API_BD

object Barrio_Repository {
    suspend fun obtenerBarrios(): List<Barrio_Modal> {
        val respuesta = API_BD.realizarConsulta("barrios/")
        return List(respuesta.length()) { posicion ->
            val registro = respuesta.getJSONObject(posicion)
            Barrio_Modal(
                registro.getInt("id_barrio"),
                registro.getString("nombre")
            )
        }
    }
}
