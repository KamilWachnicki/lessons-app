package com.example.lessons.data.remote.dto

import com.google.gson.annotations.SerializedName

data class LoginRequest(
    @SerializedName("login") val login: String, @SerializedName("pass") val pass: String
)

data class ApiErrorResponse(
    @SerializedName("error") val error: String
)