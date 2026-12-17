package com.example.afinal.Arquitectura.Modal

data class Usuario_Modal (
    val nombre: String,
    val id_barrio: Int,
    val id_ruta: Int,
    val id_punto_referencia: Long,
    val fcm_token: String?
)