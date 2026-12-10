package com.example.proyectolince.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.proyectolince.data.TourPreferences
import com.example.proyectolince.ui.tour.TourPasos
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch


data class TourUiState(
    val activo: Boolean = false,
    val indice: Int = 0
)


class TourViewModel(application: Application) : AndroidViewModel(application) {

    private val preferencias = TourPreferences(application)


    private val _estado = MutableStateFlow(TourUiState())
    val estado: StateFlow<TourUiState> = _estado.asStateFlow()

    private var yaRevisado = false


    val totalPasos: Int = TourPasos.lista.size


    fun iniciarSiEsPrimeraVez() {
        if (yaRevisado) return
        yaRevisado = true
        viewModelScope.launch {
            val yaLoVio = preferencias.tourVisto.first()
            if (!yaLoVio) {
                // Pequeña espera para que Servicios termine de dibujarse
                // y todos los botones ya hayan registrado su posición.
                delay(800)
                _estado.value = TourUiState(activo = true, indice = 0)
            }
        }
    }


    fun reiniciar() {
        _estado.value = TourUiState(activo = true, indice = 0)
    }


    fun siguiente() {
        val actual = _estado.value
        if (actual.indice < totalPasos - 1) {
            _estado.value = actual.copy(indice = actual.indice + 1)
        } else {
            terminar()
        }
    }


    fun anterior() {
        val actual = _estado.value
        if (actual.indice > 0) {
            _estado.value = actual.copy(indice = actual.indice - 1)
        }
    }


    fun terminar() {
        _estado.value = TourUiState(activo = false, indice = 0)
        viewModelScope.launch { preferencias.marcarVisto() }
    }
}