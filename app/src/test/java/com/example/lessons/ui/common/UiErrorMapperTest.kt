package com.example.lessons.ui.common

import com.example.lessons.data.remote.ApiException
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.IOException
import java.net.SocketTimeoutException

class UiErrorMapperTest {

    @Test
    fun `maps api exception message`() {
        val result = ApiException("Blad serwera").toUserMessage()
        assertEquals("Blad serwera", result)
    }

    @Test
    fun `maps timeout exception`() {
        val result = SocketTimeoutException().toUserMessage()
        assertEquals("Przekroczono czas oczekiwania na odpowiedz", result)
    }

    @Test
    fun `maps io exception`() {
        val result = IOException().toUserMessage()
        assertEquals("Brak polaczenia z internetem", result)
    }
}
