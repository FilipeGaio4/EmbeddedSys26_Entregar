package com.rftoolkit.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "recordings")
data class RecordingEntity(
    @PrimaryKey val id: String,
    val filename: String,
    val bitCount: Int,
    val syncPulse: Int,
    val capturedAt: Long,
    val filePath: String,
    val fileSize: Long
)
