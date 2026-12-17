package com.example.afinal.Arquitectura.ViewModel

import android.content.Context
import android.util.Log
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.Arquitectura.Modal.Notificacion_Modal
import com.example.afinal.Arquitectura.Repository.Notificacion_Repository
import com.example.afinal.BaseDatos.Almacenamiento_Local.ArchivosLocales
import com.example.afinal.BaseDatos.Almacenamiento_Local.GestorLocal
import kotlinx.coroutines.launch
import org.json.JSONArray
import java.time.LocalDate

class Notificacion_ViewModal : ViewModel() {
    var listaNotificaciones by mutableStateOf<List<Notificacion_Modal>>(emptyList())
    var estaCargando by mutableStateOf(true)
    var idsVistos by mutableStateOf<Set<Long>>(emptySet())

    val cantidadNoLeidos: Int get() = listaNotificaciones.count { !idsVistos.contains(it.id_notificacion) }

    fun cargarNotificaciones(context: Context) {
        estaCargando = true
        viewModelScope.launch {
            try {
                // 1. Leer fecha_instalacion e id_ruta desde mi_configuracion.json
                val configJson = ArchivosLocales.leerObjetoJson(context, "mi_configuracion")
                val idRuta = configJson?.optInt("id_ruta", 1) ?: 1
                val fechaInstalacion = configJson?.optString("fecha_instalacion", "")?.takeIf { it.isNotBlank() }
                    ?: LocalDate.now().toString()

                // 2. Leer IDs de avisos vistos localmente desde avisos_vistos.json
                val vistosArray = GestorLocal.leer(context, "avisos_vistos")
                val conjuntoVistos = mutableSetOf<Long>()
                if (vistosArray != null) {
                    for (i in 0 until vistosArray.length()) {
                        conjuntoVistos.add(vistosArray.getLong(i))
                    }
                }
                idsVistos = conjuntoVistos

                // 3. Consultar la API PostgreSQL mediante Notificacion_Repository puro
                Log.d("NotificacionVM", "🌐 Consultando notificaciones en vivo de PostgreSQL para fecha_instalacion: '$fechaInstalacion', id_ruta: $idRuta")
                listaNotificaciones = Notificacion_Repository.obtenerNotificaciones(fechaInstalacion, idRuta)

            } catch (e: Exception) {
                Log.e("NotificacionVM", "Error al cargar notificaciones desde PostgreSQL: ${e.message}", e)
                listaNotificaciones = emptyList()
            } finally {
                estaCargando = false
            }
        }
    }

    fun marcarVisto(context: Context, idNotificacion: Long) {
        if (!idsVistos.contains(idNotificacion)) {
            idsVistos = idsVistos + idNotificacion
            viewModelScope.launch {
                val array = JSONArray()
                idsVistos.forEach { array.put(it) }
                GestorLocal.guardar(context, "avisos_vistos", array)
            }
        }
    }
}
