package com.rftoolkit.ui.menu

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rftoolkit.data.repository.RfRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class MenuUiState(
    val isConnected: Boolean = false,
    val frequency: String = "433.92 MHz",
    val uptimeSeconds: Int = 0,
    val connectionLabel: String = "Serial USB"
)

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val repository: RfRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(MenuUiState())
    val uiState: StateFlow<MenuUiState> = _uiState.asStateFlow()

    init {
        startStatusPolling()
    }

    private fun startStatusPolling() {
        viewModelScope.launch {
            repository.pollDeviceStatus(2000).collect { result ->
                result.onSuccess { status ->
                    _uiState.update {
                    it.copy(
                        isConnected = status.connected,
                        frequency = status.frequency,
                        uptimeSeconds = status.uptimeSeconds,
                        connectionLabel = if (status.connected) "WIFI [OK]" else "USB SERIAL"
                    )
                    }
                    }
                    result.onFailure {
                    _uiState.update { it.copy(isConnected = false, connectionLabel = "DESLIGADO") }
                    }
            }
        }
    }
}
