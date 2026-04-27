package com.example.lessons.data.remote.api

import com.example.lessons.data.remote.dto.LoginRequest
import com.example.lessons.data.remote.dto.TimetableResponse
import retrofit2.http.Body
import retrofit2.http.POST

interface TimetableApi {

    @POST("api/timetable")
    suspend fun getTimetable(
        @Body request: LoginRequest
    ): TimetableResponse
}