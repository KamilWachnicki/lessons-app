package com.example.lessons.data.remote.dto

import com.google.gson.annotations.SerializedName

data class TimetableResponse(
    @SerializedName("hours") val hours: List<String>,
    @SerializedName("table") val table: Map<String, List<LessonDto?>>
)

data class StatusDetailsDto(
    @SerializedName("nrLekcji") val nrLekcji: String? = null
)

data class LessonDto(
    @SerializedName("subject") val subject: String?,
    @SerializedName("teacher") val teacher: String,
    @SerializedName("room") val room: String?,
    @SerializedName("time") val time: String,
    @SerializedName("status") val status: String,
    @SerializedName("statusDetails") val statusDetails: StatusDetailsDto?
)
