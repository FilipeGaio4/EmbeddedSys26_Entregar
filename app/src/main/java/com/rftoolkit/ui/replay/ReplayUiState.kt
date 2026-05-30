package com.rftoolkit.ui.replay

sealed class ReplayUiState {
    data object Idle : ReplayUiState()
    data class Transmitting(
        val currentRep: Int,
        val totalReps: Int = 5,
        val progressFraction: Float
    ) : ReplayUiState()

    data class Done(val repsCompleted: Int) : ReplayUiState()
    data class Error(val msg: String) : ReplayUiState()
}
