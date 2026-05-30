package com.rftoolkit.ui.capture_auto

import com.rftoolkit.domain.model.SignalBit

sealed class CaptureAutoUiState {
    data object Listening : CaptureAutoUiState()
    data class Captured(
        val syncPulse: Int,
        val bitCount: Int,
        val durationMs: Int,
        val bits: List<SignalBit>,
        val rawTimings: List<Int>,
        val serverIndex: Int? = null
    ) : CaptureAutoUiState()

    data object Saving : CaptureAutoUiState()
    data class Saved(val filename: String) : CaptureAutoUiState()
    data class Error(val msg: String) : CaptureAutoUiState()
}
