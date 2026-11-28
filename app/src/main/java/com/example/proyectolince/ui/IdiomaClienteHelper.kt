package com.example.proyectolince.ui

data class InfoIdiomaCliente(
    val pais: String,
    val idioma: String,
    val bandera: String
)

private val CLIENTES_PAIS_POR_ID: Map<Int, String> = mapOf(
    1 to "Reino Unido",
    2 to "Chile",
    3 to "Estados Unidos",
    4 to "Reino Unido",
    5 to "España",
    6 to "Francia",
    7 to "México",
    8 to "Reino Unido",
    9 to "Canadá",
    10 to "Alemania",
    11 to "Argentina",
    12 to "Francia",
    13 to "Alemania",
    14 to "Argentina",
    15 to "Canadá",
    16 to "Brasil",
    17 to "Brasil",
    18 to "España",
    19 to "España",
    20 to "Brasil",
    21 to "Estados Unidos",
    22 to "Reino Unido",
    23 to "Chile",
    24 to "Canadá",
    25 to "Canadá",
    26 to "Brasil",
    27 to "Reino Unido",
    28 to "Brasil",
    29 to "Estados Unidos",
    30 to "Estados Unidos",
    31 to "Francia",
    32 to "España",
    33 to "México",
    34 to "Francia",
    35 to "Francia",
    36 to "Reino Unido",
    37 to "Alemania",
    38 to "México",
    39 to "Canadá",
    40 to "Canadá"
)

private val CLIENTES_PAIS_POR_NOMBRE: Map<String, String> = mapOf(
    "andino tours" to "Brasil",
    "andino viajes" to "Estados Unidos",
    "andino voyages" to "Chile",
    "araucaria expediciones" to "Reino Unido",
    "araucaria explorers" to "Brasil",
    "araucaria journeys" to "Brasil",
    "araucaria trails" to "Alemania",
    "araucaria voyages" to "Estados Unidos",
    "austral explorers" to "Reino Unido",
    "austral voyages" to "España",
    "boreal expediciones" to "España",
    "boreal journeys" to "Canadá",
    "cobalto tours" to "Alemania",
    "cobalto viajes" to "Canadá",
    "cobalto voyages" to "Reino Unido",
    "condor trails" to "Reino Unido",
    "condor travel partners" to "Canadá",
    "copihue journeys" to "Francia",
    "copihue trails" to "Estados Unidos",
    "glaciar explorers" to "España",
    "glaciar tours" to "Francia",
    "lenga trails" to "Francia",
    "meridiano tours" to "Chile",
    "nevado expediciones" to "Canadá",
    "nevado tours" to "Estados Unidos",
    "nevado voyages" to "México",
    "nandu explorers" to "Alemania",
    "nandu journeys" to "México",
    "nandu trails" to "Canadá",
    "nandu travel partners" to "Argentina",
    "nandu viajes" to "Francia",
    "nandu voyages" to "Francia",
    "patagon tours" to "Reino Unido",
    "patagon trails" to "Brasil",
    "pehuen explorers" to "España",
    "pehuen trails" to "Reino Unido",
    "pehuen viajes" to "México",
    "pehuen voyages" to "Canadá",
    "quillay tours" to "Argentina",
    "quillay trails" to "Brasil"
)

fun obtenerIdiomaCliente(
    clienteId: Int? = null,
    clienteNombre: String? = null,
    paisApi: String? = null
): InfoIdiomaCliente {
    val paisResuelto = paisApi?.takeIf { it.isNotBlank() }
        ?: clienteId?.let { CLIENTES_PAIS_POR_ID[it] }
        ?: clienteNombre?.let { nombre ->
            val clave = nombre
                .replace("(Demo)", "", ignoreCase = true)
                .trim()
                .lowercase()
                .replace("á", "a").replace("é", "e").replace("í", "i")
                .replace("ó", "o").replace("ú", "u").replace("ñ", "n")
            CLIENTES_PAIS_POR_NOMBRE[clave]
        }
        ?: "Chile"

    return when (paisResuelto.trim().lowercase()) {
        "estados unidos", "reino unido", "canadá", "canada" ->
            InfoIdiomaCliente(pais = paisResuelto, idioma = "Inglés", bandera = "🇺🇸")
        "brasil" ->
            InfoIdiomaCliente(pais = paisResuelto, idioma = "Portugués", bandera = "🇧🇷")
        "francia" ->
            InfoIdiomaCliente(pais = paisResuelto, idioma = "Francés", bandera = "🇫🇷")
        "alemania" ->
            InfoIdiomaCliente(pais = paisResuelto, idioma = "Alemán", bandera = "🇩🇪")
        else ->
            InfoIdiomaCliente(pais = paisResuelto, idioma = "Español", bandera = "🇨🇱")
    }
}