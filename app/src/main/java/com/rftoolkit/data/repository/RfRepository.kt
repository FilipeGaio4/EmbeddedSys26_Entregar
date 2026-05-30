package com.rftoolkit.data.repository

import android.content.Context
import com.rftoolkit.data.api.RfApiService
import com.rftoolkit.data.api.models.*
import com.rftoolkit.data.local.RecordingDao
import com.rftoolkit.data.local.RecordingEntity
import com.rftoolkit.domain.model.*
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.isActive
import java.io.File
import java.nio.ByteBuffer
import java.nio.ByteOrder
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Single source of truth for the application's data.
 * Coordinates between the remote FastAPI server and the local Room database.
 */
@Singleton
class RfRepository @Inject constructor(
    val api: RfApiService,
    private val recordingDao: RecordingDao,
    @ApplicationContext private val context: Context
) {

    // --- Device Status and Polling ---

    fun pollDeviceStatus(intervalMs: Long = 2000): Flow<Result<DeviceStatus>> = pollFlow(intervalMs) {
        api.ping()
        DeviceStatus(true, "433.92 MHz", 0, "idle")
    }

    fun pollCaptureStatus(intervalMs: Long = 500): Flow<Result<CaptureStatusResponse>> = flow {
        var initialCount = -1
        while (currentCoroutineContext().isActive) {
            try {
                val signals = api.getSignals()
                if (initialCount == -1) {
                    initialCount = signals.size
                }

                if (signals.size > initialCount) {
                    val latest = signals.last()
                    emit(Result.success(CaptureStatusResponse(
                        state = "captured",
                        syncUs = latest.timings.firstOrNull() ?: 0,
                        bitCount = latest.count,
                        durationMs = 0,
                        timings = latest.timings,
                        bits = latest.timings.map { if (it > 600) "1" else "0" }
                    )))
                    break
                } else {
                    emit(Result.success(CaptureStatusResponse(state = "listening")))
                }
            } catch (e: Exception) {
                emit(Result.failure(e))
            }
            delay(intervalMs)
        }
    }

    fun pollManualStatus(intervalMs: Long = 100): Flow<Result<ManualStatusResponse>> = pollFlow(intervalMs) {
        ManualStatusResponse(0, 0, 0)
    }

    fun pollJamStatus(intervalMs: Long = 100): Flow<Result<JamStatusResponse>> = pollFlow(intervalMs) {
        JamStatusResponse(true, 0, 0)
    }

    fun pollReplayStatus(intervalMs: Long = 350): Flow<Result<ReplayStatusResponse>> = pollFlow(intervalMs) {
        ReplayStatusResponse("idle", 0, 0)
    }

    private fun <T> pollFlow(intervalMs: Long, block: suspend () -> T): Flow<Result<T>> = flow {
        while (currentCoroutineContext().isActive) {
            try {
                emit(Result.success(block()))
            } catch (e: Exception) {
                emit(Result.failure(e))
            }
            delay(intervalMs)
        }
    }

    // --- Command Issuing ---

    suspend fun startCapture(): Result<Unit> = runCatching { 
        api.issueCommand(CommandRequest("SNIFF_AUTO"))
    }

    suspend fun resetCapture(): Result<Unit> = runCatching {
        api.issueCommand(CommandRequest("STOP"))
    }

    suspend fun startManualCapture(duration: Int = 10): Result<Unit> = runCatching {
        api.issueCommand(CommandRequest("SNIFF_RAW", mapOf("duration" to duration)))
    }

    suspend fun stopManualCapture(): Result<Unit> = runCatching {
        api.issueCommand(CommandRequest("STOP"))
    }

    suspend fun startJam(): Result<Unit> = runCatching {
        api.issueCommand(CommandRequest("JAM"))
    }

    suspend fun stopJam(): Result<Unit> = runCatching {
        api.issueCommand(CommandRequest("STOP"))
    }

    suspend fun triggerReplay(index: String): Result<Unit> = runCatching {
        val idx = index.toIntOrNull() ?: 0
        api.issueCommand(CommandRequest("REPLAY", mapOf("signal_index" to idx)))
    }

    // --- Local Persistence ---

    fun getRecordingsFlow(): Flow<List<Recording>> {
        return recordingDao.getAllFlow().map { entities ->
            entities.map { it.toDomain() }
        }
    }

    suspend fun getRecordingById(id: String): Recording? {
        return recordingDao.getById(id)?.toDomain()
    }

    suspend fun loadRawTimings(recording: Recording): Result<List<Int>> = runCatching {
        val entity = recordingDao.getById(recording.id) ?: throw Exception("Record not found")
        val file = File(entity.filePath)
        val bytes = file.readBytes()
        val buffer = ByteBuffer.wrap(bytes).order(ByteOrder.LITTLE_ENDIAN)
        val timings = mutableListOf<Int>()
        while (buffer.hasRemaining()) {
            timings.add(buffer.getInt())
        }
        timings
    }

    suspend fun saveSignal(
        filename: String,
        syncUs: Int,
        bitCount: Int,
        timings: List<Int>
    ): Result<String> = runCatching {
        saveSignalLocally(filename, syncUs, bitCount, timings).getOrThrow()
    }

    suspend fun saveSignalLocally(
        filename: String,
        syncUs: Int,
        bitCount: Int,
        timings: List<Int>
    ): Result<String> = runCatching {
        val id = UUID.randomUUID().toString()
        val file = File(context.filesDir, "$id.raw")
        
        val buffer = ByteBuffer.allocate(timings.size * 4).order(ByteOrder.LITTLE_ENDIAN)
        timings.forEach { buffer.putInt(it) }
        file.writeBytes(buffer.array())

        val entity = RecordingEntity(
            id = id,
            filename = filename,
            bitCount = bitCount,
            syncPulse = syncUs,
            capturedAt = System.currentTimeMillis(),
            filePath = file.absolutePath,
            fileSize = file.length()
        )
        recordingDao.insert(entity)
        id
    }

    suspend fun deleteRecording(id: String): Result<Unit> = runCatching {
        val entity = recordingDao.getById(id)
        if (entity != null) {
            File(entity.filePath).delete()
            recordingDao.delete(entity)
        }
    }

    suspend fun listSignals(): Result<List<RFSignalResponse>> = runCatching {
        api.getSignals()
    }

    private fun RecordingEntity.toDomain(): Recording {
        return Recording(
            id = id,
            filename = filename,
            bitCount = bitCount,
            syncPulse = syncPulse,
            capturedAt = LocalDateTime.ofInstant(Instant.ofEpochMilli(capturedAt), ZoneId.systemDefault()),
            fileSize = fileSize
        )
    }
}
