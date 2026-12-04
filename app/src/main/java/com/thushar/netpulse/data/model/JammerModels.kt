package com.thushar.netpulse.data.model

enum class JammerThreatLevel(val label: String, val hexColor: Long, val badge: String) {
    CLEAR("Spectrum Clear (No Jammer)", 0xFF00E676, "CLEAN RF"),
    SUSPECTED("Elevated Noise / Interference", 0xFFFFD600, "SUSPECTED"),
    JAMMER_ACTIVE("🚨 Active RF Jammer Detected", 0xFFFF1744, "JAMMER ACTIVE")
}

data class JammerAnalysis(
    val threatLevel: JammerThreatLevel = JammerThreatLevel.CLEAR,
    val interferenceScorePercent: Int = 10,
    val jammedBandEstimate: String = "All Bands Clear",
    val distanceGradient: String = "Stationary", // "ESCAPING_JAMMER", "APPROACHING_JAMMER", "STATIONARY"
    val escapeAdvice: String = "Normal spectrum noise. Cellular and Wi-Fi channels are unobstructed.",
    val is5GHzAvailable: Boolean = false,
    val isNrAvailable: Boolean = false,
    val recommendations: List<String> = listOf(
        "Standard radio conditions detected.",
        "Both 4G/5G cellular and Wi-Fi operating within nominal thresholds."
    )
)
