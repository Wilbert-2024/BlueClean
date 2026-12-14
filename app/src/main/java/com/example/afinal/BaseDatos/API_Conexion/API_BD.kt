package com.example.afinal.BaseDatos.API_Conexion

import android.util.Log
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import org.json.JSONException
import org.json.JSONArray
import java.io.IOException

object API_BD {
    private const val URL_BASE = "http://10.102.222.72:8000"
    private const val TAG = "Conexion_API"

    suspend fun realizarConsulta (direcciion: String): JSONArray {
        return withContext(Dispatchers.IO) {
            val conexion = URL("$URL_BASE/api/$direcciion").openConnection() as HttpURLConnection

            try {
                conexion.requestMethod = "GET"
                conexion.connectTimeout = 10000
                conexion.readTimeout = 10000
                conexion.setRequestProperty("Accept", "application/json")

                val codigoRespuesta = conexion.responseCode
                if (codigoRespuesta !in 200..299){
                    val mensajeError  = conexion.errorStream ?. bufferedReader(Charsets.UTF_8)?. use { it.readText() }. orEmpty()
                    Log.e(TAG, "Error HTTP $codigoRespuesta en $direcciion: $codigoRespuesta")
                    throw IOException("Error HTTP $codigoRespuesta: $mensajeError")
                }

                val respuesta = conexion.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }

                JSONArray(respuesta)


            } catch (e: IOException) {
                Log.e(TAG, "Fallo de red o HTTP en $direcciion", e)
                throw e
            } catch (e: JSONException){
                Log.e(TAG, "La respuesta no es un JSONArray válido en $direcciion", e)
                throw e
            } finally {
                conexion.disconnect()
            }
        }
    }


}

