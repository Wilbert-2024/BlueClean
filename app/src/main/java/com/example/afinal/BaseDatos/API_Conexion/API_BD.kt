package com.example.afinal.BaseDatos.API_Conexion

import android.util.Log
import java.net.URL
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.net.HttpURLConnection
import org.json.JSONException
import org.json.JSONArray
import java.io.IOException

import android.content.Context
import android.net.Uri
import org.json.JSONObject
import java.util.UUID

object API_BD {
    private const val URL_BASE = "http://10.102.222.72:8081"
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

    suspend fun realizarInsercion( context: Context,  direccion: String, datos: Map<String, String>, imagen: Uri  ): JSONObject {

        return withContext(Dispatchers.IO) {

            val boundary = UUID.randomUUID().toString()

            val conexion = URL("$URL_BASE/api/$direccion").openConnection() as HttpURLConnection

            try {
                conexion.requestMethod = "POST"
                conexion.connectTimeout = 15000
                conexion.readTimeout = 60000
                conexion.doOutput = true

                conexion.setChunkedStreamingMode(8192)
                conexion.setRequestProperty("Accept","application/json")
                conexion.setRequestProperty( "Content-Type", "multipart/form-data; boundary=$boundary" )

                val tipoImagen = context.contentResolver.getType(imagen)

                val extension = when (tipoImagen) {
                    "image/jpeg" -> "jpg"
                    "image/png" -> "png"
                    "image/webp" -> "webp"
                    else -> throw IOException("Formato de imagen no permitido")
                }

                conexion.outputStream.buffered().use { salida ->

                    fun escribir(texto: String) {
                        salida.write(texto.toByteArray(Charsets.UTF_8))
                    }

                    // Enviar los campos de texto
                    datos.forEach { (campo, valor) ->

                        escribir("--$boundary\r\n")
                        escribir("Content-Disposition: form-data; name=\"$campo\"\r\n\r\n" )
                        escribir("$valor\r\n")
                    }

                    // Enviar la fotografía
                    escribir("--$boundary\r\n")
                    escribir( "Content-Disposition: form-data; " + "name=\"imagen\"; filename=\"evidencia.$extension\"\r\n" )
                    escribir("Content-Type: $tipoImagen\r\n\r\n")

                    context.contentResolver.openInputStream(imagen)?.use { entrada ->
                        entrada.copyTo(salida)
                    } ?: throw IOException("No se pudo abrir la imagen")

                    escribir("\r\n")
                    escribir("--$boundary--\r\n")

                    salida.flush()
                }

                val codigoRespuesta = conexion.responseCode

                if (codigoRespuesta !in 200..299) {

                    val mensajeError = conexion.errorStream ?.bufferedReader(Charsets.UTF_8) ?.use {
                        it.readText()

                        }  .orEmpty()

                    throw IOException( "Error HTTP $codigoRespuesta: $mensajeError" )
                }

                val respuesta = conexion.inputStream.bufferedReader(Charsets.UTF_8).use { it.readText() }

                JSONObject(respuesta)

            } catch (e: IOException) {
                Log.e(TAG, "Error al insertar en $direccion", e)
                throw e

            } catch (e: JSONException) {
                Log.e(TAG, "Respuesta JSON inválida", e)
                throw e

            } finally {
                conexion.disconnect()
            }
        }
    }

    suspend fun realizarInsercionJson(direccion: String, datos: JSONObject ): JSONObject {

        return withContext(Dispatchers.IO) {

            val conexion = URL( "$URL_BASE/api/$direccion" ).openConnection() as HttpURLConnection

            try {

                conexion.requestMethod = "POST"
                conexion.connectTimeout = 15000
                conexion.readTimeout = 15000
                conexion.doOutput = true

                conexion.setRequestProperty( "Content-Type", "application/json; charset=UTF-8")
                conexion.setRequestProperty( "Accept","application/json" )
                conexion.outputStream.bufferedWriter(  Charsets.UTF_8 ).use {
                    it.write(datos.toString())
                }

                val codigoRespuesta = conexion.responseCode

                if (codigoRespuesta !in 200..299) {

                    val mensajeError = conexion.errorStream ?.bufferedReader(Charsets.UTF_8) ?.use { it.readText() }
                        .orEmpty()
                    throw IOException( "Error HTTP $codigoRespuesta: $mensajeError")
                }

                val respuesta = conexion.inputStream .bufferedReader(Charsets.UTF_8) .use { it.readText() }
                JSONObject(respuesta)

            } finally {
                conexion.disconnect()

            }
        }
    }

}

