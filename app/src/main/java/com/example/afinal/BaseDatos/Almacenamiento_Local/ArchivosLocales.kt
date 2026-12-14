package com.example.afinal.BaseDatos.Almacenamiento_Local

import android.content.Context
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

object ArchivosLocales {
    suspend fun guardarArchivo(contexto: Context, nombreArchivo: String, datosRecibidos: JSONArray) = withContext(Dispatchers.IO) {
        val archivo = File(contexto.filesDir, "$nombreArchivo.json")
        archivo.writeText(datosRecibidos.toString(), Charsets.UTF_8)
    }

    suspend fun leerArchivo(contexto: Context, nombreArchivo: String): JSONArray? = withContext(Dispatchers.IO) {
        val archivo = File(contexto.filesDir, "$nombreArchivo.json")
        if (archivo.exists()) {
            JSONArray(archivo.readText(Charsets.UTF_8))
        } else {
            null
        }
    }

    suspend fun guardarObjetoJson(contexto: Context, nombreArchivo: String, objeto: JSONObject) = withContext(Dispatchers.IO) {
        val archivo = File(contexto.filesDir, "$nombreArchivo.json")
        archivo.writeText(objeto.toString(), Charsets.UTF_8)
    }

    suspend fun leerObjetoJson(contexto: Context, nombreArchivo: String): JSONObject? = withContext(Dispatchers.IO) {
        val archivo = File(contexto.filesDir, "$nombreArchivo.json")
        if (archivo.exists()) {
            JSONObject(archivo.readText(Charsets.UTF_8))
        } else {
            null
        }
    }

    suspend fun eliminarArchivo(contexto: Context, nombreArchivo: String): Boolean = withContext(Dispatchers.IO) {
        File(contexto.filesDir, "$nombreArchivo.json").delete()
    }

    /**
     * Estrategia Cache-First (Local-First):
     * 1. Lee primero del archivo local en el teléfono. Si existe, lo retorna al instante (0ms).
     * 2. Si no existe (primera vez), consulta la API remota, lo guarda en el teléfono y lo retorna.
     */
    suspend fun obtenerConCachePrioritaria(
        contexto: Context,
        nombreArchivo: String,
        llamadaApi: suspend () -> JSONArray
    ): JSONArray {
        val datosLocales = leerArchivo(contexto, nombreArchivo)
        if (datosLocales != null) {
            return datosLocales
        }

        val datosRemotos = llamadaApi()
        guardarArchivo(contexto, nombreArchivo, datosRemotos)
        return datosRemotos
    }
}
