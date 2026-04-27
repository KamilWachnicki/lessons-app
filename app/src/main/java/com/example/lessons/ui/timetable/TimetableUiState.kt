package com.example.lessons.ui.timetable

import com.example.lessons.data.Timetable

data class TimetableUiState(
    val timetable: Timetable? = null,
    val isLoading: Boolean = true,
    val isRefreshing: Boolean = false,
    val isLoggingOut: Boolean = false,
    val error: String? = null
)
