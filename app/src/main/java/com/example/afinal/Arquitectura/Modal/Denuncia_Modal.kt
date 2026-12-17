package com.example.afinal.Arquitectura.Modal

import android.net.Uri


data class Denuncia_Modal (
    val id_barrio: Int,
    val tipo: String,
    val descripcion: String,
    val direccion: String,
    val fecha_hora: String,
    val imagen: Uri
)