package com.rftoolkit.domain.model

data class DeviceStatus(
    val connected: Boolean,
    val frequency: String,
    val uptimeSeconds: Int,
    val mode: String
)
