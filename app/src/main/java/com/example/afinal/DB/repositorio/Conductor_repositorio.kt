package com.example.afinal.DB.repositorio

import com.example.afinal.DB.conexionBD.Conexion
import com.example.afinal.DB.modal.Conductor_Modal

object Conductor_repositorio {
    private const val Coleccion = "Conductores"

    fun validarPinYVincular(
        pin: String,
        fcmTokenActual: String,
        onExito: (Conductor_Modal.Datos, String) -> Unit,
        onError: (String) -> Unit
    ) {
        Conexion.db.collection(Coleccion)
            .whereEqualTo("Pin", pin)
            .get()
            .addOnSuccessListener { snapshot ->
                if (snapshot.isEmpty) {
                    onError("PIN incorrecto. Verifica con la administración.")
                    return@addOnSuccessListener
                }

                val doc = snapshot.documents.first()
                val docId = doc.id
                val conductor = doc.toObject(Conductor_Modal.Datos::class.java)

                if (conductor == null) {
                    onError("Error al obtener los datos del conductor.")
                    return@addOnSuccessListener
                }

                // CASO 1: Primera vez (tokenVinculado está vacío)
                if (conductor.tokenVinculado.isEmpty()) {
                    val mapaActualizacion = mapOf(
                        "tokenVinculado" to fcmTokenActual,
                        "estadoUso" to true
                    )
                    Conexion.db.collection(Coleccion).document(docId).update(mapaActualizacion)
                        .addOnSuccessListener {
                            val conductorActualizado = conductor.copy(tokenVinculado = fcmTokenActual, estadoUso = true)
                            onExito(conductorActualizado, docId)
                        }
                        .addOnFailureListener { e ->
                            onError("Error al vincular dispositivo: ${e.message}")
                        }
                }
                // CASO 2: Mismo teléfono
                else if (conductor.tokenVinculado == fcmTokenActual) {
                    Conexion.db.collection(Coleccion).document(docId).update("estadoUso", true)
                        .addOnSuccessListener {
                            val conductorActualizado = conductor.copy(estadoUso = true)
                            onExito(conductorActualizado, docId)
                        }
                        .addOnFailureListener { e ->
                            onError("Error al iniciar sesión: ${e.message}")
                        }
                }
                // CASO 3: PIN pertenece a otro dispositivo registrado
                else {
                    onError("Este PIN está vinculado a otro dispositivo registrado.")
                }
            }
            .addOnFailureListener { e ->
                onError("Error de conexión con la base de datos: ${e.message}")
            }
    }

    fun actualizarEstadoUso(docId: String, estadoUso: Boolean) {
        if (docId.isNotEmpty()) {
            Conexion.db.collection(Coleccion).document(docId).update("estadoUso", estadoUso)
        }
    }
}
