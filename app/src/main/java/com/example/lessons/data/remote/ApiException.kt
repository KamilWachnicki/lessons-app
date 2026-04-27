package com.example.lessons.data.remote

import com.example.lessons.data.remote.dto.ApiErrorResponse
import com.google.gson.Gson
import retrofit2.HttpException

/** Wraps a server-side error message parsed from { "error": "..." }. */
class ApiException(message: String?) : Exception(message)

private val gson = Gson()

fun HttpException.toApiException(): ApiException {
    val raw = response()?.errorBody()?.string()
    val msg = runCatching {
        gson.fromJson(raw, ApiErrorResponse::class.java).error
    }.getOrNull() ?: message()
    return ApiException(msg ?: "Unknown server error")
}
