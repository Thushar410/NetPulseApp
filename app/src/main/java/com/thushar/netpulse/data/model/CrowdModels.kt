package com.thushar.netpulse.data.model

enum class CrowdCongestionLevel(val label: String, val hexColor: Long, val advice: String) {
    LIGHT("Normal / Light Traffic", 0xFF00E676, "Tower capacity is open. Enjoy full speed!"),
    MODERATE("Moderate Crowd", 0xFF00E5FF, "Some bandwidth sharing detected. Normal speeds."),
    HEAVY_CROWD("Heavy Crowd Congestion", 0xFFFFD600, "Many phones competing for airtime! High latency."),
    CRITICAL_JAM("Extreme Network Jam", 0xFFFF1744, "Tower PRBs exhausted! Activate Crowd Turbo now.")
}

data class CrowdCongestionState(
    val congestionPercent: Int = 15,
    val level: CrowdCongestionLevel = CrowdCongestionLevel.LIGHT,
    val isTurboActive: Boolean = false,
    val isRunningTurbo: Boolean = false,
    val currentStage: String = "Crowd Shield Standing By",
    val progress: Float = 0f,
    val warmSocketsCount: Int = 0,
    val estimatedSpeedGainPercent: Int = 0,
    val logs: List<String> = emptyList()
)
