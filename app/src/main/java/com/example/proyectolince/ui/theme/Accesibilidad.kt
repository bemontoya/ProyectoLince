package com.example.proyectolince.ui.theme

import android.content.Context
import androidx.compose.runtime.*
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.unit.Density

internal val escalasTexto = listOf(1f, 1.15f, 1.30f, 1.50f)
internal fun escalaValida(valor: Float): Float = if (valor in escalasTexto) valor else 1f

internal class PreferenciaTexto(context: Context) {
    private val prefs = context.applicationContext.getSharedPreferences("accesibilidad", Context.MODE_PRIVATE)
    fun leer(): Float = escalaValida(prefs.getFloat("escala_texto", 1f))
    fun guardar(valor: Float) { prefs.edit().putFloat("escala_texto", escalaValida(valor)).apply() }
}

internal val LocalEscalaTexto = compositionLocalOf { 1f }
internal val LocalCambiarEscalaTexto = compositionLocalOf<(Float) -> Unit> { {} }

@Composable
fun ProveedorAccesibilidad(content: @Composable () -> Unit) {
    val context = LocalContext.current
    val preferencia = remember(context.applicationContext) { PreferenciaTexto(context) }
    var escala by remember(preferencia) { mutableFloatStateOf(preferencia.leer()) }
    val base = LocalDensity.current
    val densidad = remember(base, escala) {
        if (escala == 1f) base else Density(base.density, base.fontScale * escala)
    }
    CompositionLocalProvider(
        LocalDensity provides densidad,
        LocalEscalaTexto provides escala,
        LocalCambiarEscalaTexto provides { valor: Float ->
            escala = escalaValida(valor)
            preferencia.guardar(escala)
        },
        content = content
    )
}
