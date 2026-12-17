package com.example.afinal.Arquitectura.Modal

data class Camion_Modal(
    val id_camion: Int,
    val id_ruta: Int,
    val estado: Boolean,
    val ubicacion_actualizada: Boolean,
    val latitud: Double?,
    val longitud: Double?,
    val velocidad_kmh: Double?,
    val fecha: String?
)