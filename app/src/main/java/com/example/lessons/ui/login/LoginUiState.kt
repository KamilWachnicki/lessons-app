package com.example.lessons.ui.login

data class LoginUiState(
    val login: String = "",
    val pass: String = "",
    val isLoading: Boolean = false,
    val error: String? = null
)