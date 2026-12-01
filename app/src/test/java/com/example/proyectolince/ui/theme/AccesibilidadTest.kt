package com.example.proyectolince.ui.theme

import org.junit.Assert.assertEquals
import org.junit.Test

class AccesibilidadTest {
    @Test fun nivelesValidos() {
        listOf(1f, 1.15f, 1.30f, 1.50f).forEach { assertEquals(it, escalaValida(it), 0f) }
    }
    @Test fun valorInvalidoVuelveANormal() {
        listOf(-1f, 0f, 2f, Float.NaN, Float.POSITIVE_INFINITY).forEach {
            assertEquals(1f, escalaValida(it), 0f)
        }
    }
}
