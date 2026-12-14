package com.example.afinal.Arquitectura.Repository

import com.example.afinal.Arquitectura.Modal.Feriados_Modal
import com.example.afinal.BaseDatos.API_Conexion.API_BD
import com.google.gson.reflect.TypeToken
import com.google.gson.Gson

object Feriados_Repository {
    private val conversor = Gson()

    suspend fun obtenerFeriados(): List<Feriados_Modal> {
        val datosRecibidos = API_BD.realizarConsulta("feriados/")
        val tipoLista = object : TypeToken<List<Feriados_Modal>>() {}.type
        return conversor.fromJson(datosRecibidos.toString(), tipoLista)
    }
}
