package com.example.afinal.Arquitectura.Modal

import org.json.JSONArray

data class DetallesRuta_Modal (
    val id_ruta: Int,
    val nombre: String,
    val estado: Boolean,
    val hora_inicio: String,
    val hora_fin: String,
    val recorrido_inicio: String,
    val recorrido_fin: String,
    val latitud_inicio: Double?,
    val longitud_inicio: Double?,
    val latitud_fin: Double?,
    val longitud_fin: Double?,
    val dias_recoleccion: List<String>,
    val puntos_referencia: JSONArray,
    val puntos_ruta: JSONArray,
    val barrios: JSONArray
)
