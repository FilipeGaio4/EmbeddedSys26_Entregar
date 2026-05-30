package com.rftoolkit.ui.jam

sealed class JamUiState {
    data object Inactive : JamUiState()
    data class Active(
        val elapsedSeconds: Float,
        val pulseCount: Int
    ) : JamUiState()

    data class Error(val msg: String) : JamUiState()
}
