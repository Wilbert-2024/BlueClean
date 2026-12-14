package com.example.afinal.DB.modal

object Conductor_Modal {
    data class Datos(
        val Nombre: String = "",
        val Pin: String = "",
        val estadoUso: Boolean = false,
        val ruta_id: String = "",
        val tokenVinculado: String = ""
    )
}
