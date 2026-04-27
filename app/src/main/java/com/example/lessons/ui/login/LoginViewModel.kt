package com.example.lessons.ui.login

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lessons.data.repository.TimetableRepository
import com.example.lessons.ui.common.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class LoginViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onLoginChange(value: String) = _uiState.update { it.copy(login = value, error = null) }
    fun onPassChange(value: String) = _uiState.update { it.copy(pass = value, error = null) }

    fun login(onSuccess: () -> Unit) {
        if (_uiState.value.isLoading) return

        val state = _uiState.value
        if (state.login.isBlank() || state.pass.isBlank()) {
            _uiState.update { it.copy(error = "Wypelnij wszystkie pola") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            runCatching {
                repository.fetchAndStore(
                    state.login.trim(),
                    state.pass
                )
            }.onSuccess { onSuccess() }
                .onFailure { e -> _uiState.update { it.copy(error = e.toUserMessage()) } }
            _uiState.update { it.copy(isLoading = false) }
        }
    }

}
