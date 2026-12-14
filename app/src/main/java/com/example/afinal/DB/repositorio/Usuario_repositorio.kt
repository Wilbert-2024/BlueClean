package com.example.afinal.DB.repositorio

import com.example.afinal.DB.conexionBD.Conexion
import com.example.afinal.DB.modal.Usuario_Modal

object Usuario_repositorio {
    private const val Coleccion = "Usuarios"

    fun guardarOActualizar(usuario: Usuario_Modal.Datos, onSuccess: () -> Unit, onError: (Exception) -> Unit) {
        if (usuario.fcmToken.isNotEmpty()) {
            Conexion.db.collection(Coleccion).document(usuario.fcmToken).set(usuario)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { exception -> onError(exception) }
        } else {
            Conexion.db.collection(Coleccion).add(usuario)
                .addOnSuccessListener { onSuccess() }
                .addOnFailureListener { exception -> onError(exception) }
        }
    }
}
