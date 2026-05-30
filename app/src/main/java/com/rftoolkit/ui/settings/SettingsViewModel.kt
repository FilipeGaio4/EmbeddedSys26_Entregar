package com.rftoolkit.ui.settings

import android.content.SharedPreferences
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rftoolkit.data.repository.RfRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

data class SettingsUiState(
    val ipAddress: String = "192.168.4.1",
    val connectionMode: String = "WiFi",
    val testResult: String? = null,
    val isTesting: Boolean = false
)

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val prefs: SharedPreferences,
    private val repository: RfRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState: StateFlow<SettingsUiState> = _uiState.asStateFlow()

    init {
        val savedIp = prefs.getString("esp_ip", "192.168.4.1") ?: "192.168.4.1"
        _uiState.update { it.copy(ipAddress = savedIp) }
    }

    fun updateIpAddress(ip: String) {
        _uiState.update { it.copy(ipAddress = ip, testResult = null) }
    }

    fun saveSettings() {
        prefs.edit().putString("esp_ip", _uiState.value.ipAddress).apply()
    }

    fun testConnection() {
        _uiState.update { it.copy(isTesting = true, testResult = null) }
        viewModelScope.launch {
            try {
                val status = repository.api.ping()
                _uiState.update {
                    it.copy(
                        isTesting = false,
                        testResult = "CONECTADO: SERVIDOR ONLINE"
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isTesting = false,
                        testResult = "FALHA: ${e.message}"
                    )
                }
            }
        }
    }
}
