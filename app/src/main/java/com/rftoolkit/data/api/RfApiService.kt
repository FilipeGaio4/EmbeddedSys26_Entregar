package com.rftoolkit.data.api

import com.rftoolkit.data.api.models.*
import retrofit2.http.*

/**
 * REST API definition for communicating with the Raspberry Pi FastAPI server.
 */
interface RfApiService {

    /**
     * Retrieves the list of all captured signals stored on the server.
     */
    @GET("signals")
    suspend fun getSignals(): List<RFSignalResponse>

    /**
     * Issues a new command to the ESP32 via the server's command queue.
     */
    @POST("issue_command")
    suspend fun issueCommand(@Body cmd: CommandRequest): CommandStatusResponse

    /**
     * Clears all pending commands from the server queue.
     */
    @GET("clear_commands")
    suspend fun clearCommands(): CommandStatusResponse

    /**
     * Simple health check to verify server connectivity.
     */
    @GET("ping")
    suspend fun ping(): Map<String, Any>

    /**
     * Uploads a new captured signal to the server repository.
     */
    @POST("upload_signal")
    suspend fun uploadSignal(@Body signal: RFSignalResponse): CommandStatusResponse
}
