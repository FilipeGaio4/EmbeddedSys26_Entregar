package com.rftoolkit.data.api.models

import com.google.gson.annotations.SerializedName

data class BaseResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("message") val message: String? = null
)

data class DeviceStatusResponse(
    @SerializedName("connected") val connected: Boolean,
    @SerializedName("frequency") val frequency: String,
    @SerializedName("uptime_s") val uptimeSeconds: Int,
    @SerializedName("mode") val mode: String
)

data class CaptureStatusResponse(
    @SerializedName("state") val state: String,
    @SerializedName("sync_us") val syncUs: Int = 0,
    @SerializedName("bit_count") val bitCount: Int = 0,
    @SerializedName("duration_ms") val durationMs: Int = 0,
    @SerializedName("timings") val timings: List<Int> = emptyList(),
    @SerializedName("bits") val bits: List<String> = emptyList()
)

data class ManualStatusResponse(
    @SerializedName("samples") val samples: Int,
    @SerializedName("elapsed_ms") val elapsedMs: Int,
    @SerializedName("buffer_percent") val bufferPercent: Int
)

data class ManualResultResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("samples") val samples: Int,
    @SerializedName("elapsed_ms") val elapsedMs: Int,
    @SerializedName("timings") val timings: List<Int> = emptyList()
)

data class SignalResponse(
    @SerializedName("id") val id: String,
    @SerializedName("filename") val filename: String,
    @SerializedName("bit_count") val bitCount: Int,
    @SerializedName("sync_us") val syncUs: Int,
    @SerializedName("captured_at") val capturedAt: Long,
    @SerializedName("file_size") val fileSize: Long
)

data class SaveSignalRequest(
    @SerializedName("filename") val filename: String,
    @SerializedName("sync_us") val syncUs: Int,
    @SerializedName("bit_count") val bitCount: Int,
    @SerializedName("timings") val timings: List<Int>
)

data class SaveSignalResponse(
    @SerializedName("success") val success: Boolean,
    @SerializedName("id") val id: String,
    @SerializedName("message") val message: String? = null
)

data class ReplayStatusResponse(
    @SerializedName("state") val state: String,
    @SerializedName("current_rep") val currentRep: Int,
    @SerializedName("total_reps") val totalReps: Int
)

data class JamStatusResponse(
    @SerializedName("active") val active: Boolean,
    @SerializedName("elapsed_ms") val elapsedMs: Int,
    @SerializedName("pulse_count") val pulseCount: Int
)

// The "REAL" server models
data class RFSignalResponse(
    @SerializedName("name") val name: String,
    @SerializedName("timings") val timings: List<Int>,
    @SerializedName("count") val count: Int,
    @SerializedName("timestamp") val timestamp: Double? = null
)

data class CommandRequest(
    @SerializedName("action") val action: String,
    @SerializedName("params") val params: Map<String, Any>? = null
)

data class CommandStatusResponse(
    @SerializedName("status") val status: String,
    @SerializedName("queue_size") val queueSize: Int? = null
)
