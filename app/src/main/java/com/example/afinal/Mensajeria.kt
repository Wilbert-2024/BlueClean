package com.example.afinal

import android.app.NotificationChannel
import android.app.NotificationManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

class Mensajeria: FirebaseMessagingService (){
    override fun onMessageReceived(mensajes: RemoteMessage) {
        super.onMessageReceived(mensajes)

        val titulo = mensajes.notification?.title ?: "Notificacion"
        val cuerpo = mensajes.notification?.body ?: ""

        val canalID = "canal:_notificaciones"
        val MensajesNotificaciones = getSystemService(NOTIFICATION_SERVICE) as NotificationManager


        //crear notificacion
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O){
            val canal = NotificationChannel(canalID, "Notificaciones", NotificationManager.IMPORTANCE_HIGH)
            MensajesNotificaciones.createNotificationChannel(canal)
        }


        // contruccion  y mostrar las notificaciones visual
        val notificacionm = NotificationCompat.Builder(this, canalID)
            .setSmallIcon(R.drawable.baseline_info_24)
            .setContentTitle(titulo)
            .setContentText(cuerpo)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .build()

        MensajesNotificaciones.notify(System.currentTimeMillis().toInt(), notificacionm)


          }
}