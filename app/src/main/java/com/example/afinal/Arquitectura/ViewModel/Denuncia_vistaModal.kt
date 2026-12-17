package com.example.afinal.Arquitectura.ViewModel

import android.content.Context
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.afinal.Arquitectura.Modal.Denuncia_Modal
import com.example.afinal.Arquitectura.Repository.Denuncia_Repository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class Denuncia_vistaModal : ViewModel() {

    var estaCargando by mutableStateOf(false)
        private set

    var registroExitoso by mutableStateOf(false)
        private set

    var mensajeError by mutableStateOf<String?>(null)
        private set

    var idDenuncia by mutableStateOf<Long?>(null)
        private set

    fun registrarDenuncia(
        context: Context,
        denuncia: Denuncia_Modal
    ) {

        if (estaCargando) return

        estaCargando = true
        registroExitoso = false
        mensajeError = null
        idDenuncia = null

        viewModelScope.launch {

            try {

                idDenuncia = Denuncia_Repository.registrarDenuncia(
                    context.applicationContext,
                    denuncia
                )

                registroExitoso = true

            } catch (e: CancellationException) {
                throw e

            } catch (e: Exception) {

                mensajeError = e.message
                    ?: "No se pudo registrar la denuncia"

            } finally {

                estaCargando = false
            }
        }
    }
}