package com.rftoolkit.ui.replay

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rftoolkit.data.repository.RfRepository
import com.rftoolkit.domain.model.Recording
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class ReplayViewModel @Inject constructor(
    private val repository: RfRepository,
    savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val recordingId: String = checkNotNull(savedStateHandle["id"])
    val filename: String = checkNotNull(savedStateHandle["filename"])

    private val _uiState = MutableStateFlow<ReplayUiState>(ReplayUiState.Idle)
    val uiState: StateFlow<ReplayUiState> = _uiState.asStateFlow()

    private var pollingJob: Job? = null
    private var recording: Recording? = null
    private val _rawTimings = MutableStateFlow<List<Int>>(emptyList())
    val rawTimings: StateFlow<List<Int>> = _rawTimings

    init {
        loadData()
    }

    private fun loadData() {
        viewModelScope.launch {
            val rec = repository.getRecordingById(recordingId)
            if (rec != null) {
                recording = rec
                repository.loadRawTimings(rec).onSuccess {
                    _rawTimings.value = it
                }
            }
        }
    }

    fun startReplay(reps: Int = 5) {
        _uiState.value = ReplayUiState.Transmitting(0, reps, 0f)
        pollingJob?.cancel()

        viewModelScope.launch {
            // Replay needs an index, we use the recordingId if it's numeric or default to 0
            repository.triggerReplay(recordingId)
        }

        pollingJob = viewModelScope.launch {
            repository.pollReplayStatus(350).collect { result ->
                result.onSuccess { status ->
                    when (status.state) {
                        "transmitting" -> {
                            _uiState.value = ReplayUiState.Transmitting(
                                currentRep = status.currentRep,
                                totalReps = status.totalReps,
                                progressFraction = status.currentRep.toFloat() / status.totalReps.toFloat()
                            )
                        }
                        "done" -> {
                            _uiState.value = ReplayUiState.Done(status.totalReps)
                            pollingJob?.cancel()
                        }
                        "error" -> {
                            _uiState.value = ReplayUiState.Error("Erro na transmissão")
                            pollingJob?.cancel()
                        }
                    }
                }
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
        pollingJob?.cancel()
    }
}
