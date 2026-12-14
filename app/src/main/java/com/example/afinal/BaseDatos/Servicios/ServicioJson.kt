package com.example.afinal.BaseDatos.Servicios

import android.content.Context
import com.example.afinal.BaseDatos.API_Conexion.API_BD
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import org.json.JSONArray

/**
 * Servicio universal y genérico para procesar consultas remotas a PostgreSQL
 * y respaldarlas automáticamente en archivos JSON locales del teléfono.
 */
object ServicioJson {

    /**
     * Extrae de la API remota o de la caché local utilizando la estrategia Cache-First.
     */
    suspend fun procesarDatoRemoto( context: Context, endpoint: String,  nombreArchivoLocal: String ): JSONArray {
        // 1. Leer primero del archivo local en el teléfono
        val datosLocales = GestorLocal.leer(context, nombreArchivoLocal)
        if (datosLocales != null && datosLocales.length() > 0) {
            return datosLocales
        }

        // 2. Si no hay local, consultar la API de PostgreSQL, guardar y retornar
        val datosRemotos = API_BD.realizarConsulta(endpoint)
        GestorLocal.guardar(context, nombreArchivoLocal, datosRemotos)
        return datosRemotos
    }
}
