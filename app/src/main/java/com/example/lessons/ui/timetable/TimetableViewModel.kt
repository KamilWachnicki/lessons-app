package com.example.lessons.ui.timetable

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lessons.data.repository.TimetableRepository
import com.example.lessons.ui.common.toUserMessage
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class TimetableViewModel @Inject constructor(
    private val repository: TimetableRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TimetableUiState())
    val uiState: StateFlow<TimetableUiState> = _uiState.asStateFlow()

    init {
        observeCache()
        refreshIfStale()
    }

    private fun observeCache() {
        repository.getTimetable().onEach { timetable ->
            _uiState.update { it.copy(timetable = timetable, isLoading = false) }
        }.catch { e ->
            _uiState.update { it.copy(isLoading = false, error = e.toUserMessage()) }
        }.launchIn(viewModelScope)
    }

    private fun refreshIfStale() {
        viewModelScope.launch {
            if (repository.isCacheStale()) refresh()
        }
    }

    fun refresh() {
        if (_uiState.value.isRefreshing) return

        viewModelScope.launch {
            _uiState.update { it.copy(isRefreshing = true, error = null) }
            runCatching { repository.refresh() }.onFailure { e ->
                _uiState.update { it.copy(error = e.toUserMessage()) }
            }
            _uiState.update { it.copy(isRefreshing = false) }
        }
    }

    fun logout(onSuccess: () -> Unit) {
        if (_uiState.value.isLoggingOut) return

        viewModelScope.launch {
            _uiState.update { it.copy(isLoggingOut = true, error = null) }
            runCatching { repository.clearCredentials() }.onSuccess {
                onSuccess()
            }.onFailure { e ->
                _uiState.update { it.copy(error = e.toUserMessage()) }
            }
            _uiState.update { it.copy(isLoggingOut = false) }
        }
    }

    fun dismissError() {
        _uiState.update { it.copy(error = null) }
    }
}
