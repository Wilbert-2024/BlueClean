package com.example.afinal.Arquitectura.Repository

import com.example.afinal.Arquitectura.Modal.Usuario_Modal
import com.example.afinal.BaseDatos.API_Conexion.API_BD
import org.json.JSONObject

object Usuario_Repository {

    suspend fun registrarUsuario(usuario: Usuario_Modal ): Long {

        val datos = JSONObject().apply {
            put("nombre", usuario.nombre)
            put("id_barrio", usuario.id_barrio)
            put("id_ruta", usuario.id_ruta)

            put("id_punto_referencia", usuario.id_punto_referencia )

            put("fcm_token",usuario.fcm_token ?: JSONObject.NULL )
        }

        val respuesta = API_BD.realizarInsercionJson("usuarios/",datos )

        return respuesta.getLong("id_usuario")
    }
}