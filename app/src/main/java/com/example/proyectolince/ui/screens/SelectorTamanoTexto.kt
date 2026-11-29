package com.example.proyectolince.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectolince.R
import com.example.proyectolince.ui.theme.*

@Composable
internal fun SelectorTamanoTexto() {
    val escala = LocalEscalaTexto.current
    val cambiar = LocalCambiarEscalaTexto.current
    val nombres = listOf(R.string.texto_normal, R.string.texto_mediano, R.string.texto_grande, R.string.texto_extra)
    Column(Modifier.fillMaxWidth().padding(12.dp)) {
        Text(stringResource(R.string.accesibilidad_titulo), fontWeight = FontWeight.Bold, fontSize = 16.sp)
        Text(stringResource(R.string.accesibilidad_descripcion), fontSize = 13.sp)
        Column(Modifier.selectableGroup()) {
            escalasTexto.forEachIndexed { index, valor ->
                Row(
                    Modifier.fillMaxWidth().heightIn(min = 48.dp)
                        .selectable(selected = escala == valor, onClick = { cambiar(valor) }, role = Role.RadioButton)
                        .padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    RadioButton(selected = escala == valor, onClick = null)
                    Spacer(Modifier.width(12.dp))
                    Text(stringResource(nombres[index]), modifier = Modifier.weight(1f), fontSize = 14.sp)
                }
            }
        }
        Text(stringResource(R.string.accesibilidad_muestra), fontSize = 16.sp)
        TextButton(onClick = { cambiar(1f) }) { Text(stringResource(R.string.accesibilidad_restablecer)) }
    }
}
