package com.example.proyectolince.ui.tour

import androidx.annotation.StringRes
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.mutableStateMapOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.composed
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.layout.boundsInRoot
import androidx.compose.ui.layout.onGloballyPositioned
import com.example.proyectolince.R

data class PasoTour(
    val clave: String,
    val ruta: String,
    @StringRes val tituloRes: Int,
    @StringRes val textoRes: Int
)


object TourPasos {
    val lista = listOf(
        // ---------- Pantalla SERVICIOS ----------
        PasoTour("filtros_fecha", "servicios", R.string.tour_fecha_titulo, R.string.tour_fecha_texto),
        PasoTour("filtros_tipo", "servicios", R.string.tour_tipo_titulo, R.string.tour_tipo_texto),
        PasoTour("barra_nav", "servicios", R.string.tour_nav_titulo, R.string.tour_nav_texto),
        PasoTour("campana", "servicios", R.string.tour_campana_titulo, R.string.tour_campana_texto),
        // ---------- Pantalla NOTIFICACIONES ----------
        PasoTour("buscador_notif", "notificaciones", R.string.tour_buscador_titulo, R.string.tour_buscador_texto),
        // ---------- Pantalla DISPONIBILIDAD ----------
        PasoTour("interruptor_disp", "disponibilidad", R.string.tour_interruptor_titulo, R.string.tour_interruptor_texto),
        PasoTour("calendario_disp", "disponibilidad", R.string.tour_calendario_titulo, R.string.tour_calendario_texto),
        // ---------- Pantalla PERFIL ----------
        PasoTour("editar_perfil", "perfil", R.string.tour_editar_titulo, R.string.tour_editar_texto),
        PasoTour("tamano_texto", "perfil", R.string.tour_tamano_titulo, R.string.tour_tamano_texto)
    )
}


@Stable
class TourTargets {
    val rects = mutableStateMapOf<String, Rect>()
}

val LocalTourTargets = compositionLocalOf { TourTargets() }

fun Modifier.tourTarget(clave: String): Modifier = composed {
    val targets = LocalTourTargets.current

    // Al salir de la composición, olvidamos la posición guardada.
    DisposableEffect(clave) {
        onDispose { targets.rects.remove(clave) }
    }

    onGloballyPositioned { coordenadas ->
        if (coordenadas.isAttached) {
            val nuevo = coordenadas.boundsInRoot()
            // Solo escribimos si cambió, para no provocar redibujados innecesarios.
            if (targets.rects[clave] != nuevo) targets.rects[clave] = nuevo
        }
    }
}