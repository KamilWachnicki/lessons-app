package com.example.lessons

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lessons.data.repository.TimetableRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MainUiState(
    val isCheckingAuth: Boolean = true,
    val isLoggedIn: Boolean = false
)

@HiltViewModel
class MainViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MainUiState())
    val uiState: StateFlow<MainUiState> = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            val hasCredentials = runCatching {
                repository.getSavedCredentials() != null
            }.getOrDefault(false)
            _uiState.update {
                it.copy(
                    isCheckingAuth = false,
                    isLoggedIn = hasCredentials
                )
            }
        }
    }

    fun onLoginSuccess() {
        _uiState.update { it.copy(isLoggedIn = true) }
    }

    fun onLogout() {
        _uiState.update { it.copy(isLoggedIn = false) }
    }
}
