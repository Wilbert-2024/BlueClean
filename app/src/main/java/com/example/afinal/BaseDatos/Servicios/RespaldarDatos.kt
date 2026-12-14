package com.example.afinal.BaseDatos.Servicios

import android.content.Context
import android.util.Log
import com.example.afinal.BaseDatos.API_Conexion.API_BD
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import org.json.JSONArray

/**
 * Servicio encargado de descargar desde PostgreSQL y respaldar automáticamente en archivos JSON locales.
 * Utiliza la estrategia Network-First: Actualiza los archivos locales con datos frescos de la red
 * y recurre a la caché local únicamente cuando no hay internet (modo offline).
 */
object respaldarDatos {
    private const val TAG = "Respaldo_Datos_JSON"

    /**
     * Intenta consultar la API en vivo y actualizar el archivo local. Si falla la red, lee del archivo local.
     */
    suspend fun ejecutar(
        context: Context,
        endpoint: String,
        nombreArchivoLocal: String
    ): JSONArray {
        return try {
            Log.d(TAG, "🌐 [POSTGRESQL] Consultando datos en vivo para endpoint: '$endpoint'...")
            // 1. Intentar consultar siempre primero los datos más frescos de la API de PostgreSQL
            val datosRemotos = API_BD.realizarConsulta(endpoint)

            // 2. Si hay éxito, sobrescribir y actualizar el archivo JSON local en el teléfono
            GestorLocal.guardar(context, nombreArchivoLocal, datosRemotos)
            Log.d(TAG, "💾 [LOCAL] Archivo '$nombreArchivoLocal.json' actualizado exitosamente.")
            Log.d(TAG, "📄 [CONTENIDO JSON DE $nombreArchivoLocal]:\n${datosRemotos.toString(4)}")

            datosRemotos
        } catch (e: Exception) {
            Log.e(TAG, "❌ [ERROR] Falló la red al consultar '$endpoint'. Intentando leer respaldo local...", e)
            // 3. Si no hay internet (falla la red), usar los datos locales guardados previamente (Modo Offline)
            val datosLocales = GestorLocal.leer(context, nombreArchivoLocal)
            if (datosLocales != null && datosLocales.length() > 0) {
                Log.d(TAG, "📂 [OFFLINE] Leyendo exitosamente desde caché local '$nombreArchivoLocal.json':\n${datosLocales.toString(4)}")
                datosLocales
            } else {
                Log.e(TAG, "⚠️ [FATAL] No hay internet ni respaldo local disponible para '$endpoint'.")
                throw e
            }
        }
    }
}
