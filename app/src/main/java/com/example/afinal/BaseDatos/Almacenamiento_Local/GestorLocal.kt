package com.example.afinal.BaseDatos.Almacenamiento_Local

import android.content.Context
import org.json.JSONArray

/**
 * Gestor unificado y genérico para la lectura, escritura y eliminación de archivos JSON locales.
 * Centraliza el almacenamiento offline evitando la duplicación de código.
 */
object GestorLocal {
    
    /** Guarda un JSONArray en un archivo JSON local en el almacenamiento interno privado. */
    suspend fun guardar(context: Context, nombreArchivo: String, jsonArray: JSONArray) {
        ArchivosLocales.guardarArchivo(context, nombreArchivo, jsonArray)
    }

    /** Lee un JSONArray desde el archivo JSON local del teléfono. Retorna null si no existe. */
    suspend fun leer(context: Context, nombreArchivo: String): JSONArray? {
        return ArchivosLocales.leerArchivo(context, nombreArchivo)
    }

    /** Elimina un archivo JSON local existente. */
    suspend fun eliminar(context: Context, nombreArchivo: String): Boolean {
        return ArchivosLocales.eliminarArchivo(context, nombreArchivo)
    }

    /**
     * Estrategia Cache-First (Local-First):
     * 1. Lee primero del archivo local en el teléfono. Si existe, lo retorna al instante (0ms).
     * 2. Si no existe, ejecuta la llamada a la base de datos (PostgreSQL API), lo guarda en el teléfono y lo retorna.
     */
    suspend fun obtenerConRespaldoLocal(
        context: Context,
        nombreArchivo: String,
        llamadaApi: suspend () -> JSONArray
    ): JSONArray {
        // 1. Buscar local primero
        val datosLocales = leer(context, nombreArchivo)
        if (datosLocales != null && datosLocales.length() > 0) {
            return datosLocales
        }

        // 2. Si no hay local, llamar a la API de PostgreSQL, guardar y retornar
        val datosRemotos = llamadaApi()
        guardar(context, nombreArchivo, datosRemotos)
        return datosRemotos
    }
}
