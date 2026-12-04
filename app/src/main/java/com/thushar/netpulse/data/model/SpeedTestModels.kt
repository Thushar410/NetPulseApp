package com.thushar.netpulse.data.model

enum class SpeedTestPhase {
    IDLE,
    PINGING,
    DOWNLOADING,
    UPLOADING,
    COMPLETED,
    ERROR
}

data class SpeedTestState(
    val phase: SpeedTestPhase = SpeedTestPhase.IDLE,
    val pingMs: Int = 0,
    val jitterMs: Int = 0,
    val downloadSpeedMbps: Float = 0f,
    val uploadSpeedMbps: Float = 0f,
    val progressPercent: Float = 0f,
    val statusText: String = "Ready to test network speed",
    val testServerName: String = "Cloudflare Global Edge",
    val isRunning: Boolean = false,
    val timestamp: Long = System.currentTimeMillis()
)
