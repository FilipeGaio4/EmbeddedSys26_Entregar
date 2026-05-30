package com.rftoolkit.ui.jam

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rftoolkit.data.repository.RfRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class JamViewModel @Inject constructor(
    private val repository: RfRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<JamUiState>(JamUiState.Inactive)
    val uiState: StateFlow<JamUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null

    fun startJam() {
        viewModelScope.launch {
            val result = repository.startJam()
            result.onSuccess {
                _uiState.value = JamUiState.Active(0f, 0)
                startPolling()
            }.onFailure { e ->
                _uiState.value = JamUiState.Error("Erro ao iniciar jam: ${e.message}")
            }
        }
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            repository.pollJamStatus(100).collect { result ->
                result.onSuccess { status ->
                    if (status.active) {
                        _uiState.value = JamUiState.Active(
                            elapsedSeconds = status.elapsedMs / 1000f,
                            pulseCount = status.pulseCount
                        )
                    } else {
                        _uiState.value = JamUiState.Inactive
                        pollingJob?.cancel()
                    }
                }
            }
        }
    }

    fun stopJam() {
        pollingJob?.cancel()
        viewModelScope.launch {
            repository.stopJam()
            _uiState.value = JamUiState.Inactive
        }
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
        // Best-effort stop jam when leaving
        if (_uiState.value is JamUiState.Active) {
            viewModelScope.launch {
                repository.stopJam()
            }
        }
    }
}
