package com.example.proyectolince.ui

import androidx.annotation.DrawableRes
import com.example.proyectolince.R
import java.text.Normalizer

@DrawableRes
fun obtenerImagenExcursion(descripcion: String, oficinaNombre: String = ""): Int {
    val texto = Normalizer.normalize("$descripcion $oficinaNombre", Normalizer.Form.NFD)
        .replace("\\p{InCombiningDiacriticalMarks}+".toRegex(), "")
        .lowercase()

    return when {
        // Puerto Varas (PUX)
        "volcan osorno" in texto || "osorno" in texto -> R.drawable.img_volcan_osorno
        "frutillar" in texto -> R.drawable.img_frutillar
        "petrohue" in texto -> R.drawable.img_saltos_petrohue
        "chiloe" in texto -> R.drawable.img_chiloe
        "angelmo" in texto || "puerto montt" in texto -> R.drawable.img_puerto_montt_angelmo
        "puerto varas" in texto -> R.drawable.img_puerto_varas

        // Santiago (SCL)
        "cajon del maipo" in texto -> R.drawable.img_cajon_del_maipo
        "valle nevado" in texto -> R.drawable.img_valle_nevado
        "vina del mar" in texto -> R.drawable.img_vina_del_mar
        "valparaiso" in texto -> R.drawable.img_valparaiso
        "vinedos del maipo" in texto || "vinedos" in texto -> R.drawable.img_vinedos_maipo
        "santiago" in texto -> R.drawable.img_city_tour_santiago

        // Punta Arenas (PUQ)
        "estancia patagonica" in texto -> R.drawable.img_estancia_patagonica
        "seno otway" in texto || "pinguinera" in texto -> R.drawable.img_pinguinera_seno_otway
        "fuerte bulnes" in texto -> R.drawable.img_fuerte_bulnes
        "punta arenas" in texto -> R.drawable.img_punta_arenas

        // Respaldo genérico
        else -> R.drawable.img_excursion_default
    }
}