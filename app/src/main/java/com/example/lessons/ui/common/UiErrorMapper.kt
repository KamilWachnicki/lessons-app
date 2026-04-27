package com.example.lessons.ui.common

import com.example.lessons.data.remote.ApiException
import java.io.IOException
import java.net.SocketTimeoutException

fun Throwable.toUserMessage(): String = when (this) {
    is ApiException -> message?.takeIf { it.isNotBlank() } ?: "Wystapil nieoczekiwany blad"
    is SocketTimeoutException -> "Przekroczono czas oczekiwania na odpowiedz"
    is IOException -> "Brak polaczenia z internetem"
    else -> "Wystapil nieoczekiwany blad"
}
