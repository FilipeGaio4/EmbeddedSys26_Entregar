package com.rftoolkit.ui.capture_auto

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rftoolkit.data.api.models.CommandRequest
import com.rftoolkit.data.repository.RfRepository
import com.rftoolkit.domain.model.SignalBit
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
class CaptureAutoViewModel @Inject constructor(
    private val repository: RfRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow<CaptureAutoUiState>(CaptureAutoUiState.Listening)
    val uiState: StateFlow<CaptureAutoUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null
    private var lastSavedId: String? = null

    init {
        startListening()
    }

    fun startListening() {
        _uiState.value = CaptureAutoUiState.Listening
        pollingJob?.cancel()

        viewModelScope.launch {
            repository.startCapture()
        }

        pollingJob = viewModelScope.launch {
            repository.pollCaptureStatus(500).collect { result ->
                result.onSuccess { status ->
                    when (status.state) {
                        "captured" -> {
                            val bits = status.bits.map { SignalBit.fromString(it) }
                            
                            // Use repository.api safely if available or use repository method
                            val signals = try { repository.listSignals().getOrNull() ?: emptyList() } catch (e: Exception) { emptyList() }
                            val index = if (signals.isNotEmpty()) signals.size - 1 else null

                            _uiState.value = CaptureAutoUiState.Captured(
                                syncPulse = status.syncUs,
                                bitCount = status.bitCount,
                                durationMs = status.durationMs,
                                bits = bits,
                                rawTimings = status.timings,
                                serverIndex = index
                            )
                            pollingJob?.cancel()
                        }
                        "error" -> {
                            _uiState.value = CaptureAutoUiState.Error("Erro na captura")
                            pollingJob?.cancel()
                        }
                    }
                }
            }
        }
    }

    fun saveCapture() {
        val state = _uiState.value
        if (state !is CaptureAutoUiState.Captured) return

        _uiState.value = CaptureAutoUiState.Saving

        viewModelScope.launch {
            val timestamp = LocalDateTime.now().format(
                DateTimeFormatter.ofPattern("yyyyMMdd_HHmmss")
            )
            val filename = "capture_$timestamp.raw"

            val result = repository.saveSignal(
                filename = filename,
                syncUs = state.syncPulse,
                bitCount = state.bitCount,
                timings = state.rawTimings
            )

            result.onSuccess { id ->
                lastSavedId = id
                _uiState.value = CaptureAutoUiState.Saved(filename)
            }.onFailure {
                _uiState.value = CaptureAutoUiState.Error("Erro ao guardar")
            }
        }
    }

    fun triggerImmediateReplay() {
        val currentState = _uiState.value
        if (currentState is CaptureAutoUiState.Captured) {
            val index = currentState.serverIndex
            if (index != null) {
                viewModelScope.launch {
                    try {
                        repository.triggerReplay(index.toString())
                    } catch (e: Exception) {
                        // Log or show error
                    }
                }
            }
        }
    }

    fun resetCapture() {
        pollingJob?.cancel()
        viewModelScope.launch {
            repository.resetCapture()
            startListening()
        }
    }

    fun getLastSavedId(): String? = lastSavedId

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}
