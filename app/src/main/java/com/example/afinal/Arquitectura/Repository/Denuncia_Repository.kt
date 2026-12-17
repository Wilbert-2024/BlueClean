package com.example.afinal.Arquitectura.Repository

import android.content.Context
import com.example.afinal.Arquitectura.Modal.Denuncia_Modal
import com.example.afinal.BaseDatos.API_Conexion.API_BD

object Denuncia_Repository {
    suspend fun registrarDenuncia(contexto: Context, denuncia: Denuncia_Modal): Long {
        val datos = mapOf(
            "id_barrio" to denuncia.id_barrio.toString(),
            "tipo" to denuncia.tipo,
            "descripcion" to denuncia.descripcion,
            "direccion" to denuncia.direccion,
            "fecha_hora" to denuncia.fecha_hora
        )

        val respuesta = API_BD.realizarInsercion( contexto,  "denuncias/",datos, denuncia.imagen )

        return respuesta.getLong("id_denuncia")


    }
}