package com.example.afinal.BaseDatos.Firebase

import com.google.firebase.messaging.FirebaseMessaging
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

object ConexionFirebase {

    suspend fun obtenerTokenFCM(): String {

        return suspendCancellableCoroutine { continuacion ->

            FirebaseMessaging.getInstance().token .addOnCompleteListener { tarea ->

               if (continuacion.isActive) {

                 if (tarea.isSuccessful) {
                      continuacion.resume(tarea.result)

                 } else {
                      continuacion.resumeWithException(tarea.exception?: Exception( "Error al obtener token FCM")  )
                 }
               }
            }
        }
    }
}