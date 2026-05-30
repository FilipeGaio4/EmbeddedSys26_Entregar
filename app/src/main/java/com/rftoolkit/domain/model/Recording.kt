package com.rftoolkit.domain.model

import java.time.LocalDateTime

data class Recording(
    val id: String,
    val filename: String,
    val bitCount: Int,
    val syncPulse: Int,
    val capturedAt: LocalDateTime,
    val fileSize: Long
)
