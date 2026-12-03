package com.sergioariza.holocron.ui.components

import java.text.NumberFormat
import java.util.Locale

// texto que se muestra cuando el mapper dejo un valor en null
const val TEXTO_DESCONOCIDO = "Desconocido"

private val formatoNumero: NumberFormat =
    NumberFormat.getNumberInstance(Locale.forLanguageTag("es-CO")).apply {
        maximumFractionDigits = 1
    }

// 172 -> "172 cm", null -> "Desconocido"
fun formatearAltura(alturaCm: Int?): String =
    alturaCm?.let { "${formatoNumero.format(it)} cm" } ?: TEXTO_DESCONOCIDO

// 77.0 -> "77 kg", 1358.0 -> "1.358 kg", null -> "Desconocido"
fun formatearMasa(masaKg: Double?): String =
    masaKg?.let { "${formatoNumero.format(it)} kg" } ?: TEXTO_DESCONOCIDO

fun formatearTexto(valor: String?): String = valor ?: TEXTO_DESCONOCIDO

// el genero llega en ingles desde la api, aqui solo se traduce para mostrarlo
fun traducirGenero(genero: String): String = when (genero.lowercase()) {
    "male" -> "Masculino"
    "female" -> "Femenino"
    "hermaphrodite" -> "Hermafrodita"
    "none" -> "Ninguno"
    "n/a" -> "No aplica"
    "unknown" -> TEXTO_DESCONOCIDO
    else -> genero
}
