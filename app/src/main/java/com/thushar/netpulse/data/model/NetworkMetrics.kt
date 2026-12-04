package com.thushar.netpulse.data.model

import java.util.Locale

enum class SignalQuality(val label: String, val hexColor: Long) {
    EXCELLENT("Excellent (Fastest)", 0xFF00E676),
    GOOD("Good (Stable)", 0xFF00E5FF),
    FAIR("Fair (Moderate)", 0xFFFFD600),
    POOR("Poor (High Noise)", 0xFFFF1744),
    UNKNOWN("Scanning...", 0xFF9E9E9E)
}

data class NetworkMetrics(
    val connectionType: String = "Detecting...",
    val operatorOrSsid: String = "Scanning...",
    val snrDb: Float? = null,
    val rssiDbm: Int = -999,
    val rsrpDbm: Int? = null,
    val rsrqDb: Int? = null,
    val frequencyMhz: Int? = null,
    val linkSpeedMbps: Int? = null,
    val noiseFloorDbm: Int = -95,
    val cellBand: String? = null,
    val isWifi: Boolean = false,
    val isMoving: Boolean = false,
    val snrDeltaDb: Float = 0f,
    val liveUpdatesCount: Long = 0L,
    val jammerAnalysis: JammerAnalysis = JammerAnalysis(),
    val timestampMs: Long = System.currentTimeMillis()
) {
    val quality: SignalQuality
        get() {
            val snr = snrDb
            return when {
                snr != null -> when {
                    snr >= 13f -> SignalQuality.EXCELLENT
                    snr >= 5f -> SignalQuality.GOOD
                    snr >= 0f -> SignalQuality.FAIR
                    else -> SignalQuality.POOR
                }
                rssiDbm > -990 -> when {
                    rssiDbm >= -65 -> SignalQuality.EXCELLENT
                    rssiDbm >= -75 -> SignalQuality.GOOD
                    rssiDbm >= -85 -> SignalQuality.FAIR
                    else -> SignalQuality.POOR
                }
                else -> SignalQuality.FAIR
            }
        }

    val sweetSpotFeedback: String
        get() {
            if (isMoving) {
                if (snrDeltaDb >= 0.5f) {
                    return "📈 SIGNAL GAINING (+${String.format(Locale.US, "%.1f", snrDeltaDb)} dB)! Keep walking this way!"
                } else if (snrDeltaDb <= -0.5f) {
                    return "📉 SIGNAL WEAKENING (${String.format(Locale.US, "%.1f", snrDeltaDb)} dB)! Turn around toward the previous spot."
                }
            }

            return when (quality) {
                SignalQuality.EXCELLENT -> "🔥 SWEET SPOT REACHED! Peak SNR & minimal noise. Fastest speeds here!"
                SignalQuality.GOOD -> "✅ Solid connection. Good for 4K streaming and low-ping gaming."
                SignalQuality.FAIR -> "⚠️ Moderate interference. Move closer to the window or router."
                SignalQuality.POOR -> "❌ High noise / packet loss. Move to another location!"
                SignalQuality.UNKNOWN -> "Scanning live radio telemetry..."
            }
        }
}
