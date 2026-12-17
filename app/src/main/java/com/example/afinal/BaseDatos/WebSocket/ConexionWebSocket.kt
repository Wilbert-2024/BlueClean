package com.example.afinal.BaseDatos.WebSocket

import android.os.Handler
import android.os.Looper
import android.util.Log
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.Response
import okhttp3.WebSocket
import okhttp3.WebSocketListener
import java.util.concurrent.TimeUnit
import kotlin.random.Random

class ConexionWebSocket(private val baseUrl: String = "ws://10.102.222.72:8765/apk") {

    private val cliente = OkHttpClient.Builder().pingInterval(20, TimeUnit.SECONDS) .connectTimeout(10, TimeUnit.SECONDS)
        .build()

    private val handler = Handler(Looper.getMainLooper())
    private var webSocket: WebSocket? = null
    private var conexionActiva = false
    private var generacion = 0
    private var espera = 2000L
    private var tareaReconexion: Runnable? = null

    private var onMensajeCallback: ((String) -> Unit)? = null
    private var onEstadoCallback: ((Boolean) -> Unit)? = null

    fun conectar(idRuta: Int, recibirMensaje: (String) -> Unit, estadoConexion: (Boolean) -> Unit) {
        require(idRuta > 0)

        handler.post {
            desconectarInterno()
            conexionActiva = true
            onMensajeCallback = recibirMensaje
            onEstadoCallback = estadoConexion
            abrirConexion(idRuta, generacion)
        }
    }

    private fun abrirConexion(idRuta: Int, sesion: Int) {
        if (!conexionActiva || sesion != generacion) return

        tareaReconexion = null
        val solicitud = Request.Builder().url("$baseUrl?id_ruta=$idRuta").build()

        webSocket = cliente.newWebSocket(solicitud, object : WebSocketListener() {

            override fun onOpen(ws: WebSocket, response: Response) {

                Log.d("PRUEBA_WS", "Conexion establecida correctamente")
                handler.post {
                    if (!esConexionActual(ws, sesion)) return@post
                    espera = 2000L
                    onEstadoCallback?.invoke(true)
                    Log.d("WebSocket", "Conectado")
                }
            }

            override fun onMessage(ws: WebSocket, text: String) {
                Log.d("PRUEBA_WS", "Mensaje recibido: $text")
                handler.post {
                    if (!esConexionActual(ws, sesion)) return@post
                    onMensajeCallback?.invoke(text)
                }

            }

            override fun onFailure(ws: WebSocket, t: Throwable, response: Response?) {
                Log.e("WebSocket", "Error de conexion", t)
                handler.post {
                    if (!esConexionActual(ws, sesion)) return@post
                    webSocket = null
                    onEstadoCallback?.invoke(false)
                    programarReconexion(idRuta, sesion)
                }
            }

            override fun onClosing(ws: WebSocket, code: Int, reason: String) {
                ws.close(1000, null)
            }

            override fun onClosed(ws: WebSocket, code: Int, reason: String) {
                handler.post {
                    if (!esConexionActual(ws, sesion)) return@post
                    webSocket = null
                    onEstadoCallback?.invoke(false)

                    if (code == 1008) {
                        conexionActiva = false
                        Log.e("WebSocket", "Conexion rechazada: $reason")
                    } else {
                        programarReconexion(idRuta, sesion)
                    }
                }
            }
        })
    }

    private fun esConexionActual(ws: WebSocket, sesion: Int): Boolean {
        return conexionActiva && sesion == generacion && webSocket === ws
    }

    private fun programarReconexion(idRuta: Int, sesion: Int) {
        if (!conexionActiva || sesion != generacion || tareaReconexion != null) return

        // Evitar reconexiones simultaneas de los usuarios.
        val demora = Random.nextLong(espera / 2, espera + 1)
        espera = (espera * 2).coerceAtMost(60000L)

        val tarea = Runnable {
            tareaReconexion = null
            if (conexionActiva && sesion == generacion) abrirConexion(idRuta, sesion)
        }

        tareaReconexion = tarea
        handler.postDelayed(tarea, demora)
        Log.d("WebSocket", "Reconectando en $demora ms")
    }

    fun desconectar() {
        handler.post { desconectarInterno() }
    }

    private fun desconectarInterno() {
        conexionActiva = false
        generacion++

        tareaReconexion?.let { handler.removeCallbacks(it) }
        tareaReconexion = null

        webSocket?.cancel()
        webSocket = null
        espera = 2000L

        onEstadoCallback?.invoke(false)
        onMensajeCallback = null
        onEstadoCallback = null
    }
}