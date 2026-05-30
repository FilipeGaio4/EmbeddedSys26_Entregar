package com.rftoolkit.domain.model

data class CaptureResult(
    val syncPulse: Int,
    val bitCount: Int,
    val durationMs: Int,
    val bits: List<SignalBit>,
    val rawTimings: List<Int>
)
