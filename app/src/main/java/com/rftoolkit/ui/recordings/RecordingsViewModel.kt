package com.rftoolkit.ui.recordings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rftoolkit.data.repository.RfRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class RecordingsViewModel @Inject constructor(
    private val repository: RfRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecordingsUiState())
    val uiState: StateFlow<RecordingsUiState> = _uiState.asStateFlow()

    init {
        loadRecordings()
    }

    fun loadRecordings() {
        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true) }

            // Load from local DB
            repository.getRecordingsFlow().collect { recordings ->
                _uiState.update { it.copy(recordings = recordings, isLoading = false) }
            }
        }
    }

    fun deleteRecording(id: String) {
        viewModelScope.launch {
            _uiState.update { it.copy(deletingId = id) }
            delay(250) // Wait for animation
            repository.deleteRecording(id)
            _uiState.update { it.copy(deletingId = null) }
        }
    }
}
