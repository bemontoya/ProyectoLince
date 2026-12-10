package com.example.proyectolince.ui.tour

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateRectAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.CompositingStrategy
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.proyectolince.R
import com.example.proyectolince.ui.theme.AzulPrincipal
import com.example.proyectolince.ui.theme.TextoGris
import com.example.proyectolince.ui.theme.TextoOscuro

/**
 * ============================================================
 *  ARCHIVO: TourOverlay.kt   (carpeta ui/tour)
 *  Dibuja ENCIMA de toda la app:
 *   1) un fondo oscuro con un "agujero" animado (aro) sobre el botón
 *   2) una tarjeta blanca con título, texto y botones Anterior / Siguiente
 *
 *  No sabe nada de navegación ni de DataStore: solo recibe el paso actual
 *  y avisa con callbacks (onSiguiente, onAnterior, onTerminar).
 * ============================================================
 */
@Composable
fun TourOverlay(
    pasos: List<PasoTour>,        // lista completa de consejos
    indice: Int,                  // consejo actual
    onSiguiente: () -> Unit,
    onAnterior: () -> Unit,
    onTerminar: () -> Unit
) {
    if (pasos.isEmpty()) return

    val indiceSeguro = indice.coerceIn(0, pasos.lastIndex)
    val targets = LocalTourTargets.current   // posiciones registradas por Modifier.tourTarget
    val density = LocalDensity.current

    // El botón "atrás" de Android cierra el tutorial en vez de salir de la app.
    BackHandler(onBack = onTerminar)

    // Aquí guardamos el tamaño real de la pantalla (lo llena onSizeChanged).
    var tamano by remember { mutableStateOf(IntSize.Zero) }

    Box(
        modifier = Modifier
            .fillMaxSize()
            // Cada vez que cambia el tamaño (o la primera vez que se mide), lo guardamos.
            .onSizeChanged { tamano = it }
            // Se traga los toques: así el usuario no puede tocar la app que está detrás.
            .pointerInput(Unit) { detectTapGestures { } }
    ) {
        // Tamaño de la pantalla en píxeles (para decidir si la tarjeta va arriba o abajo).
        val anchoPx = tamano.width.toFloat()
        val altoPx = tamano.height.toFloat()
        val margenPx = with(density) { 8.dp.toPx() }   // aire alrededor del botón resaltado

        // Alto máximo de la tarjeta = la pantalla convertida a dp (mínimo 240.dp si aún no se mide).
        val alturaMaxima = if (tamano.height > 0) {
            with(density) { tamano.height.toDp() }
        } else {
            480.dp
        }

        // ---------- 1) RECTÁNGULO A RESALTAR ----------
        val rectObjetivo: Rect? = targets.rects[pasos[indiceSeguro].clave]

        // Si el botón aún no está en pantalla, el aro se encoge a un punto en el centro
        // y la tarjeta se muestra centrada (así nunca se rompe).
        val destino: Rect = rectObjetivo?.inflate(margenPx)
            ?: Rect(center = Offset(anchoPx / 2f, altoPx / 2f), radius = 0f)

        // ANIMACIÓN FLUIDA: el aro "viaja" de un botón al siguiente en 500 ms.
        val rectAnimado by animateRectAsState(
            targetValue = destino,
            animationSpec = tween(durationMillis = 500, easing = FastOutSlowInEasing),
            label = "spotlight"
        )

        // Pulso: un segundo aro que se expande y se desvanece, para llamar la atención.
        val pulso by rememberInfiniteTransition(label = "pulso").animateFloat(
            initialValue = 0f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(1400, easing = LinearOutSlowInEasing),
                repeatMode = RepeatMode.Restart
            ),
            label = "pulsoValor"
        )

        // ---------- 2) FONDO OSCURO CON AGUJERO ----------
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                // Offscreen es NECESARIO para que BlendMode.Clear "perfore" el fondo.
                .graphicsLayer(compositingStrategy = CompositingStrategy.Offscreen)
        ) {
            // a) Pintamos todo oscuro.
            drawRect(color = Color(0xCC0F172A))

            if (rectAnimado.width > 1f) {
                // Esquinas: círculo en botones pequeños, píldora en filas, y tope de 32dp en bloques grandes.
                val radio = minOf(minOf(rectAnimado.width, rectAnimado.height) / 2f, 32.dp.toPx())

                // b) Perforamos el agujero (BlendMode.Clear borra lo pintado).
                drawRoundRect(
                    color = Color.Black,
                    topLeft = rectAnimado.topLeft,
                    size = rectAnimado.size,
                    cornerRadius = CornerRadius(radio),
                    blendMode = BlendMode.Clear
                )

                // c) Aro blanco fijo alrededor del agujero.
                drawRoundRect(
                    color = Color.White,
                    topLeft = rectAnimado.topLeft,
                    size = rectAnimado.size,
                    cornerRadius = CornerRadius(radio),
                    style = Stroke(width = 3.dp.toPx())
                )

                // d) Aro de pulso: crece hasta 14dp y se vuelve transparente.
                val extra = pulso * 14.dp.toPx()
                drawRoundRect(
                    color = Color.White.copy(alpha = (1f - pulso) * 0.6f),
                    topLeft = rectAnimado.topLeft - Offset(extra, extra),
                    size = Size(rectAnimado.width + extra * 2, rectAnimado.height + extra * 2),
                    cornerRadius = CornerRadius(radio + extra),
                    style = Stroke(width = 2.dp.toPx())
                )
            }
        }

        // ---------- 3) TARJETA CON EL MENSAJE ----------
        // AnimatedContent hace un fundido suave entre una tarjeta y la siguiente.
        AnimatedContent(
            targetState = indiceSeguro,
            modifier = Modifier.fillMaxSize(),
            transitionSpec = {
                fadeIn(tween(300, delayMillis = 200)) togetherWith fadeOut(tween(150))
            },
            label = "tarjeta"
        ) { i ->
            val paso = pasos[i.coerceIn(0, pasos.lastIndex)]
            val r = targets.rects[paso.clave]
            // Si el botón está en la mitad de arriba, la tarjeta va ABAJO; si no, ARRIBA.
            val tarjetaAbajo = r == null || r.center.y < altoPx / 2f

            Box(modifier = Modifier.fillMaxSize()) {
                val posicion = when {
                    // Sin posición conocida o pantalla aún sin medir: centrada.
                    r == null || tamano == IntSize.Zero -> Modifier.align(Alignment.Center)
                    // Botón arriba -> tarjeta debajo del aro.
                    tarjetaAbajo -> {
                        val topDp = (with(density) { (r.bottom + margenPx).toDp() } + 16.dp)
                            .coerceAtLeast(0.dp)
                        Modifier
                            .align(Alignment.TopCenter)
                            .padding(top = topDp)
                    }
                    // Botón abajo -> tarjeta encima del aro.
                    else -> {
                        val bottomDp = (with(density) { (altoPx - r.top + margenPx).toDp() } + 16.dp)
                            .coerceAtLeast(0.dp)
                        Modifier
                            .align(Alignment.BottomCenter)
                            .padding(bottom = bottomDp)
                    }
                }

                TarjetaConsejo(
                    paso = paso,
                    indice = i,
                    total = pasos.size,
                    onSiguiente = onSiguiente,
                    onAnterior = onAnterior,
                    onTerminar = onTerminar,
                    modifier = posicion
                        .padding(horizontal = 20.dp)
                        .fillMaxWidth()
                        // Máximo la mitad de la pantalla (importante si el usuario usa texto extragrande).
                        .heightIn(max = alturaMaxima * 0.5f)
                )
            }
        }
    }
}

/** La tarjeta blanca: "3 / 9", título, texto y botones. */
@Composable
private fun TarjetaConsejo(
    paso: PasoTour,
    indice: Int,
    total: Int,
    onSiguiente: () -> Unit,
    onAnterior: () -> Unit,
    onTerminar: () -> Unit,
    modifier: Modifier = Modifier
) {
    val esUltimo = indice == total - 1

    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(20.dp),
        color = Color.White,
        shadowElevation = 12.dp
    ) {
        Column(modifier = Modifier.padding(horizontal = 18.dp, vertical = 12.dp)) {

            // Fila superior: contador y "Saltar".
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = stringResource(R.string.tour_paso_de, indice + 1, total),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = AzulPrincipal
                )
                TextButton(
                    onClick = onTerminar,
                    contentPadding = PaddingValues(horizontal = 8.dp, vertical = 0.dp)
                ) {
                    Text(stringResource(R.string.tour_saltar), fontSize = 13.sp, color = TextoGris)
                }
            }

            // Título + texto. Si el texto es largo (o la letra muy grande) se puede desplazar.
            Column(
                modifier = Modifier
                    .weight(1f, fill = false)
                    .verticalScroll(rememberScrollState())
            ) {
                Text(
                    text = stringResource(paso.tituloRes),
                    fontSize = 18.sp,                 // título grande y legible
                    fontWeight = FontWeight.Bold,
                    color = TextoOscuro
                )
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = stringResource(paso.textoRes),
                    fontSize = 15.sp,                 // cuerpo legible
                    lineHeight = 22.sp,               // interlineado cómodo
                    color = TextoOscuro
                )
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Fila inferior: Anterior (izquierda) y Siguiente (derecha, pequeño).
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                if (indice > 0) {
                    TextButton(onClick = onAnterior) {
                        Text(
                            stringResource(R.string.tour_anterior),
                            fontSize = 14.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextoGris
                        )
                    }
                } else {
                    // En el primer consejo no hay "Anterior": dejamos un hueco para que "Siguiente" quede a la derecha.
                    Spacer(modifier = Modifier.width(1.dp))
                }

                Button(
                    onClick = onSiguiente,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = AzulPrincipal, contentColor = Color.White),
                    contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),  // botón pequeño
                    modifier = Modifier.heightIn(min = 40.dp)
                ) {
                    Text(
                        // En el último consejo el botón dice "¡Entendido!".
                        text = if (esUltimo) stringResource(R.string.tour_entendido)
                        else stringResource(R.string.tour_siguiente),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}