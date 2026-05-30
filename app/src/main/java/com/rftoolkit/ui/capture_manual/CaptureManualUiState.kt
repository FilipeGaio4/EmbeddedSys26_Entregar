package com.rftoolkit.ui.capture_manual

sealed class CaptureManualUiState {
    data object Idle : CaptureManualUiState()
    data class Recording(
        val samples: Int,
        val elapsedSeconds: Float,
        val bufferPercent: Int
    ) : CaptureManualUiState()

    data class Stopped(
        val samples: Int,
        val elapsedSeconds: Float,
        val timings: List<Int> = emptyList()
    ) : CaptureManualUiState()

    data class Saved(val filename: String) : CaptureManualUiState()
    data class Error(val msg: String) : CaptureManualUiState()
}
