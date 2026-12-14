package com.example.afinal.Arquitectura.Modal

data class Notificacion_Modal (
    val id_notificacion: Long,
    val id_ruta: Int?,
    val destino: String,
    val tipo: String,
    val titulo: String,
    val mensaje: String,
    val fecha_hora: String
)