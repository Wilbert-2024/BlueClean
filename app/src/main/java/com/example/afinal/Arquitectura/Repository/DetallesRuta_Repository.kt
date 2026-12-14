package com.example.afinal.Arquitectura.Repository

import com.example.afinal.Arquitectura.Modal.DetallesRuta_Modal
import com.example.afinal.BaseDatos.API_Conexion.API_BD
import com.google.gson.GsonBuilder
import com.google.gson.JsonDeserializer
import org.json.JSONArray

object DetallesRuta_Repository {

    private val conversor = GsonBuilder().registerTypeAdapter(JSONArray::class.java,
        JsonDeserializer<JSONArray> { json, _, _ -> JSONArray(json.toString()) }).create()

    suspend fun obtenerDetallesRuta(rutaID: Int): DetallesRuta_Modal? {
        val datosRecibidos = API_BD.realizarConsulta("detalles_ruta/?id_ruta=$rutaID")
        if (datosRecibidos.length() == 0) return null
        return conversor.fromJson(
            datosRecibidos.getJSONObject(0).toString(),
            DetallesRuta_Modal::class.java
        )
    }
}
