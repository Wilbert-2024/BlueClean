package com.example.afinal.servicios

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.media.RingtoneManager
import android.os.Build
import android.util.Log
import androidx.core.app.NotificationCompat
import java.text.SimpleDateFormat
import java.util.*

object GestorNotificacionesLlegada {
    private const val TAG = "GestorNotivLlegada"
    private const val PREFS_NAME = "notificaciones_llegada_prefs"

    fun verificarYEnviar(context: Context?, minutos: Int) {
        if (context == null || minutos <= 0) return
        val appContext = context.applicationContext
        val fechaHoy = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(Date())
        val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

        val clave10m = "notif_10min_$fechaHoy"
        val clave5m = "notif_5min_$fechaHoy"

        val yaEnviado10m = prefs.getBoolean(clave10m, false)
        val yaEnviado5m = prefs.getBoolean(clave5m, false)

        Log.d(TAG, "Verificando -> Minutos: $minutos | Fecha: $fechaHoy | 10m: $yaEnviado10m | 5m: $yaEnviado5m")

        if (minutos <= 5 && !yaEnviado5m) {
            prefs.edit().putBoolean(clave10m, true).putBoolean(clave5m, true).apply()
            disparar(appContext, "¡Camión muy cerca!", "El camión recolector está a 5 minutos o menos de tu ubicación.")
        } else if (minutos in 6..10 && !yaEnviado10m) {
            prefs.edit().putBoolean(clave10m, true).apply()
            disparar(appContext, "¡Camión cerca!", "El camión recolector está a 10 minutos o menos de tu ubicación.")
        }
    }

    private fun disparar(context: Context, titulo: String, mensaje: String) {
        try {
            val notificationManager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val channelId = "canal_recoleccion_v3"
            val sonidoUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val channel = NotificationChannel(channelId, "Avisos de Recolección", NotificationManager.IMPORTANCE_HIGH).apply {
                    description = "Alertas de llegada del camión"
                    enableLights(true)
                    enableVibration(true)
                    vibrationPattern = longArrayOf(0, 300, 100, 300)
                    setSound(sonidoUri, null)
                }
                notificationManager.createNotificationChannel(channel)
            }

            val notification = NotificationCompat.Builder(context, channelId)
                .setSmallIcon(android.R.drawable.ic_dialog_info)
                .setContentTitle(titulo)
                .setContentText(mensaje)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setSound(sonidoUri)
                .setVibrate(longArrayOf(0, 300, 100, 300))
                .setAutoCancel(true)
                .build()

            val notifId = System.currentTimeMillis().toInt()
            notificationManager.notify(notifId, notification)
            Log.d(TAG, "¡Notificación de llegada enviada! ID: $notifId")
        } catch (e: Exception) {
            Log.e(TAG, "Error enviando notificación: ${e.message}", e)
        }
    }
}
