package com.sergioariza.holocron.ui

import retrofit2.HttpException
import java.io.IOException

// traduce una excepcion tecnica a un mensaje entendible para el usuario
// vive en la capa de ui porque el texto que se muestra es decision de la ui
fun Throwable.aMensajeUsuario(): String = when (this) {
    is IOException -> "Sin conexión. Revisa tu internet e inténtalo de nuevo."
    is HttpException -> when {
        code() == 404 -> "No encontramos ese registro en el Holocrón."
        code() >= 500 -> "El servidor del Holocrón tuvo un problema (${code()}). Inténtalo más tarde."
        else -> "No pudimos obtener la información (${code()})."
    }
    else -> "Ocurrió un error inesperado."
}
