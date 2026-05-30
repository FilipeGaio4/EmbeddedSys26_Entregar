package com.rftoolkit.ui.capture_manual

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rftoolkit.data.repository.RfRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import javax.inject.Inject

@HiltViewModel
class CaptureManualViewModel @Inject constructor(
    private val repository: RfRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CaptureManualUiState>(CaptureManualUiState.Idle)
    val uiState: StateFlow<CaptureManualUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null

    fun startRecording() {
        viewModelScope.launch {
            val result = repository.startManualCapture()
            result.onSuccess {
                _uiState.value = CaptureManualUiState.Recording(0, 0f, 0)
                startPolling()
            }.onFailure { e ->
                _uiState.value = CaptureManualUiState.Error("Erro ao iniciar: ${e.message}")
            }
        }
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = viewModelScope.launch {
            repository.pollManualStatus(100).collect { result ->
                result.onSuccess { status ->
                    _uiState.value = CaptureManualUiState.Recording(
                        samples = status.samples,
                        elapsedSeconds = status.elapsedMs / 1000f,
                        bufferPercent = status.bufferPercent
                    )
                }
            }
        }
    }

    fun stopRecording() {
        pollingJob?.cancel()
        viewModelScope.launch {
            val result = repository.stopManualCapture()
            result.onSuccess { response ->
                // The server doesn't provide these fields in the STOP response for main.py
                // So we'll use 0/empty or maintain the last known state
                _uiState.value = CaptureManualUiState.Stopped(
                    samples = 0,
                    elapsedSeconds = 0f,
                    timings = emptyList()
                )
            }.onFailure { e ->
                _uiState.value = CaptureManualUiState.Error("Erro ao parar: ${e.message}")
            }
        }
    }

    fun saveRecording() {
        val state = _uiState.value
        if (state !is CaptureManualUiState.Stopped) return

        viewModelScope.launch {
            val timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
            )
            val filename = "manual_$timestamp.raw"

            val result = repository.saveSignalLocally(
                filename = filename,
                syncUs = 0,
                bitCount = state.samples,
                timings = state.timings
            )

            result.onSuccess {
                _uiState.value = CaptureManualUiState.Saved(filename)
            }.onFailure { e ->
                _uiState.value = CaptureManualUiState.Error("Erro ao guardar: ${e.message}")
            }
        }
    }

    fun reset() {
        pollingJob?.cancel()
        _uiState.value = CaptureManualUiState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}
