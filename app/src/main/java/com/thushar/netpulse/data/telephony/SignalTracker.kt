package com.thushar.netpulse.data.telephony

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.wifi.WifiInfo
import android.net.wifi.WifiManager
import android.os.Build
import android.telephony.*
import androidx.core.content.ContextCompat
import com.thushar.netpulse.data.model.JammerAnalysis
import com.thushar.netpulse.data.model.JammerThreatLevel
import com.thushar.netpulse.data.model.NetworkMetrics
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.concurrent.ConcurrentLinkedDeque
import kotlin.math.abs
import kotlin.math.sqrt

class SignalTracker(private val context: Context) : SensorEventListener {

    private val telephonyManager = context.getSystemService(Context.TELEPHONY_SERVICE) as? TelephonyManager
    private val wifiManager = context.applicationContext.getSystemService(Context.WIFI_SERVICE) as? WifiManager
    private val connectivityManager = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
    private val sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager

    private val _metrics = MutableStateFlow(NetworkMetrics())
    val metrics: StateFlow<NetworkMetrics> = _metrics.asStateFlow()

    private var trackerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default + SupervisorJob())

    private var customNoiseFloor: Int = -95
    private var isUserMoving = false
    private var lastMotionTimestamp = 0L

    // History buffer to compute rolling SNR change (1 second window)
    private val snrHistory = ConcurrentLinkedDeque<Pair<Long, Float>>()
    private var totalUpdatesCount = 0L

    // Real-time hardware listener handles
    private var telephonyCallback: Any? = null
    @Suppress("DEPRECATION")
    private var phoneStateListener: PhoneStateListener? = null

    init {
        registerMotionSensor()
        registerModemListener()
        // Immediate initial sample so the UI never displays "Scanning..." on launch
        sampleCurrentNetwork()
    }

    fun updateNoiseFloor(noiseFloor: Int) {
        customNoiseFloor = noiseFloor
    }

    fun startTracking(intervalMs: Long = 250L) {
        trackerJob?.cancel()

        // Force an immediate initial update
        _metrics.value = sampleCurrentNetwork()

        trackerJob = scope.launch {
            while (isActive) {
                val updated = sampleCurrentNetwork()
                _metrics.value = updated
                // Hyper-fast polling: default 250ms for hyper-fluid needle motion
                delay(intervalMs.coerceAtLeast(150L))
            }
        }
    }

    fun stopTracking() {
        trackerJob?.cancel()
        trackerJob = null
    }

    private fun registerMotionSensor() {
        val accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        if (accelerometer != null) {
            sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_UI)
        }
    }

    override fun onSensorChanged(event: SensorEvent?) {
        if (event?.sensor?.type == Sensor.TYPE_ACCELEROMETER) {
            val x = event.values[0]
            val y = event.values[1]
            val z = event.values[2]
            val magnitude = sqrt((x * x + y * y + z * z).toDouble()).toFloat()
            val netAcceleration = abs(magnitude - 9.81f)

            if (netAcceleration > 1.1f) {
                isUserMoving = true
                lastMotionTimestamp = System.currentTimeMillis()
            } else if (System.currentTimeMillis() - lastMotionTimestamp > 1400L) {
                isUserMoving = false
            }
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    private fun registerModemListener() {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                val callback = object : TelephonyCallback(),
                    TelephonyCallback.SignalStrengthsListener,
                    TelephonyCallback.CellInfoListener {
                    override fun onSignalStrengthsChanged(signalStrength: SignalStrength) {
                        _metrics.value = sampleCurrentNetwork()
                    }

                    override fun onCellInfoChanged(cellInfo: MutableList<CellInfo>) {
                        _metrics.value = sampleCurrentNetwork()
                    }
                }
                telephonyCallback = callback
                telephonyManager?.registerTelephonyCallback(context.mainExecutor, callback)
            } else {
                @Suppress("DEPRECATION")
                val listener = object : PhoneStateListener() {
                    @Deprecated("Deprecated in Java")
                    override fun onSignalStrengthsChanged(signalStrength: SignalStrength?) {
                        _metrics.value = sampleCurrentNetwork()
                    }

                    @Deprecated("Deprecated in Java")
                    override fun onCellInfoChanged(cellInfo: MutableList<CellInfo>?) {
                        _metrics.value = sampleCurrentNetwork()
                    }
                }
                phoneStateListener = listener
                @Suppress("DEPRECATION")
                telephonyManager?.listen(
                    listener,
                    PhoneStateListener.LISTEN_SIGNAL_STRENGTHS or PhoneStateListener.LISTEN_CELL_INFO
                )
            }
        } catch (_: Exception) {}
    }

    fun sampleCurrentNetwork(): NetworkMetrics {
        totalUpdatesCount++
        val activeNetwork = connectivityManager?.activeNetwork
        val caps = connectivityManager?.getNetworkCapabilities(activeNetwork)

        val isWifi = caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        val isCellular = caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true

        val metrics = when {
            isWifi -> readWifiMetrics()
            isCellular -> readCellularMetrics()
            else -> {
                // If neither connectivity flag is reported yet, check active Wi-Fi or Cellular directly
                val wifi = readWifiMetrics()
                if (wifi.rssiDbm > -990 && wifi.operatorOrSsid != "Disconnected") {
                    wifi
                } else {
                    readCellularMetrics()
                }
            }
        }

        // Calculate real-time rolling SNR Delta (current vs 1.2s ago)
        val currentSnr = metrics.snrDb ?: 0f
        val now = System.currentTimeMillis()
        snrHistory.add(Pair(now, currentSnr))

        // Evict samples older than 1.5 seconds
        while (snrHistory.isNotEmpty() && now - snrHistory.peekFirst().first > 1500L) {
            snrHistory.pollFirst()
        }

        val oldestSample = snrHistory.peekFirst()?.second ?: currentSnr
        val snrDelta = if (snrHistory.size >= 2) currentSnr - oldestSample else 0f

        val jammer = evaluateJammerAnalysis(
            connectionType = metrics.connectionType,
            isWifi = metrics.isWifi,
            rssiDbm = metrics.rssiDbm,
            rsrpDbm = metrics.rsrpDbm,
            rsrqDb = metrics.rsrqDb,
            snrDb = metrics.snrDb,
            frequencyMhz = metrics.frequencyMhz,
            isMoving = isUserMoving,
            snrDeltaDb = snrDelta
        )

        return metrics.copy(
            isMoving = isUserMoving,
            snrDeltaDb = snrDelta,
            liveUpdatesCount = totalUpdatesCount,
            jammerAnalysis = jammer,
            timestampMs = now
        )
    }

    private fun evaluateJammerAnalysis(
        connectionType: String,
        isWifi: Boolean,
        rssiDbm: Int,
        rsrpDbm: Int?,
        rsrqDb: Int?,
        snrDb: Float?,
        frequencyMhz: Int?,
        isMoving: Boolean,
        snrDeltaDb: Float
    ): JammerAnalysis {
        var score = 10
        var threat = JammerThreatLevel.CLEAR
        var jammedBand = "None (Channels Clean)"
        val recommendations = mutableListOf<String>()

        if (!isWifi) {
            // Cellular analysis
            val rsrq = rsrqDb
            val snr = snrDb ?: 0f

            when {
                rsrq != null && rsrq <= -17 -> {
                    score = 92
                    threat = JammerThreatLevel.JAMMER_ACTIVE
                    jammedBand = "4G LTE / 3G Baseband Jamming"
                    recommendations.add("🚨 Hostile RF interference detected on cellular channels.")
                    recommendations.add("⚡ Force phone to 'NR Only' (5G SA N78 3.5 GHz) via Engineering Menu.")
                    recommendations.add("📶 Connect to 5 GHz Wi-Fi hotspot to bypass cellular jammer.")
                    recommendations.add("📞 Enable VoWiFi (Wi-Fi Calling) for voice calls.")
                }
                snr <= -5.0f && rssiDbm > -105 -> {
                    score = 85
                    threat = JammerThreatLevel.JAMMER_ACTIVE
                    jammedBand = "Cellular Radio Frequency Hash"
                    recommendations.add("🚨 High artificial noise floor with near-zero carrier decode.")
                    recommendations.add("⚡ Force 5G Standalone or Band 28 (700 MHz).")
                    recommendations.add("🏃 Use Perimeter Escape Radar to walk out of the jammer radius.")
                }
                (rsrq != null && rsrq in -16..-13) || snr in -4.0f..1.0f -> {
                    score = 55
                    threat = JammerThreatLevel.SUSPECTED
                    jammedBand = "Cellular Band Degradation"
                    recommendations.add("⚠️ Elevated noise detected. Jammer fringe or heavy tower congestion.")
                    recommendations.add("🧭 Move toward exterior windows or staircases to increase SNR.")
                }
                else -> {
                    score = 15
                    threat = JammerThreatLevel.CLEAR
                    jammedBand = "Cellular Carrier Clean"
                    recommendations.add("✅ Normal cellular RF environment.")
                    recommendations.add("Tower carrier signal exceeds atmospheric noise floor.")
                }
            }
        } else {
            // Wi-Fi analysis
            val freq = frequencyMhz ?: 2400
            val is5Ghz = freq >= 4900
            val snr = snrDb ?: 10f

            if (!is5Ghz) {
                // 2.4 GHz Wi-Fi
                if (snr < 4f || rssiDbm < -85) {
                    score = 80
                    threat = JammerThreatLevel.JAMMER_ACTIVE
                    jammedBand = "2.4 GHz Wi-Fi (ISM Band Jammed)"
                    recommendations.add("🚨 2.4 GHz Wi-Fi is actively jammed or heavily degraded.")
                    recommendations.add("🚀 Switch immediately to a 5 GHz Wi-Fi network (immune to cheap jammers).")
                    recommendations.add("📱 Use Wi-Fi Direct or 5 GHz Mobile Hotspot.")
                } else {
                    score = 30
                    threat = JammerThreatLevel.CLEAR
                    jammedBand = "2.4 GHz Clean"
                    recommendations.add("2.4 GHz Wi-Fi connected. For maximum speed, prefer 5 GHz.")
                }
            } else {
                // 5 GHz Wi-Fi
                score = 10
                threat = JammerThreatLevel.CLEAR
                jammedBand = "5 GHz (Jammer-Proof Band Active)"
                recommendations.add("🛡️ 5 GHz Wi-Fi active! Bypasses 99% of college/campus jammers.")
                recommendations.add("⚡ Microwave 5.8 GHz frequency is completely clear of interference.")
            }
        }

        // Distance gradient
        val gradient = if (isMoving) {
            when {
                snrDeltaDb >= 0.7f -> "ESCAPING_JAMMER"
                snrDeltaDb <= -0.7f -> "APPROACHING_JAMMER"
                else -> "TRACKING_GRADIENT"
            }
        } else {
            "STATIONARY"
        }

        val advice = when (gradient) {
            "ESCAPING_JAMMER" -> "📈 GAINING GROUND (+${String.format(java.util.Locale.US, "%.1f", snrDeltaDb)} dB)! Keep walking this direction toward the building perimeter!"
            "APPROACHING_JAMMER" -> "📉 NOISE INCREASING (${String.format(java.util.Locale.US, "%.1f", snrDeltaDb)} dB)! Turn around: You are moving toward the jammer emitter!"
            "TRACKING_GRADIENT" -> "🚶 Walking active: Analyzing RF noise vector..."
            else -> if (threat == JammerThreatLevel.JAMMER_ACTIVE) {
                "🚨 Jammer active! Walk with Radar to find the escape boundary."
            } else {
                "Spectrum clean. Monitoring background RF noise."
            }
        }

        return JammerAnalysis(
            threatLevel = threat,
            interferenceScorePercent = score,
            jammedBandEstimate = jammedBand,
            distanceGradient = gradient,
            escapeAdvice = advice,
            is5GHzAvailable = (frequencyMhz ?: 0) >= 4900,
            isNrAvailable = connectionType.contains("5G", ignoreCase = true),
            recommendations = recommendations
        )
    }

    @Suppress("DEPRECATION")
    private fun readWifiMetrics(): NetworkMetrics {
        val wifiInfo: WifiInfo? = wifiManager?.connectionInfo
        if (wifiInfo == null || wifiInfo.networkId == -1) {
            return NetworkMetrics(
                connectionType = "Wi-Fi (Disconnected)",
                operatorOrSsid = "No Wi-Fi",
                rssiDbm = -120,
                isWifi = true
            )
        }

        val rssi = wifiInfo.rssi
        val linkSpeed = wifiInfo.linkSpeed
        val freq = wifiInfo.frequency
        val ssid = wifiInfo.ssid.replace("\"", "").let {
            if (it == "<unknown ssid>" || it.isBlank()) "Wi-Fi Connected" else it
        }

        val noiseFloor = customNoiseFloor
        // Wi-Fi SNR: difference between Received Signal Strength and Environmental Noise
        val derivedSnr = (rssi - noiseFloor).toFloat().coerceIn(-10f, 60f)

        val bandString = when {
            freq >= 5925 -> "Wi-Fi 6E (6 GHz)"
            freq >= 4900 -> "Wi-Fi (5 GHz)"
            freq in 2400..2500 -> "Wi-Fi (2.4 GHz)"
            else -> "Wi-Fi"
        }

        return NetworkMetrics(
            connectionType = bandString,
            operatorOrSsid = ssid,
            snrDb = derivedSnr,
            rssiDbm = rssi,
            frequencyMhz = freq,
            linkSpeedMbps = linkSpeed,
            noiseFloorDbm = noiseFloor,
            isWifi = true
        )
    }

    private fun readCellularMetrics(): NetworkMetrics {
        val simOperator = telephonyManager?.networkOperatorName.takeIf { !it.isNullOrBlank() } ?: "Mobile Cellular"

        val hasFineLoc = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED

        // 1. Try reading directly from modem's signalStrength instance (Always available without throttle!)
        val modemSignal = telephonyManager?.signalStrength
        if (modemSignal != null) {
            val metricsFromModem = extractFromSignalStrength(modemSignal, simOperator)
            if (metricsFromModem != null) {
                return metricsFromModem
            }
        }

        // 2. Try allCellInfo if location permission is active
        if (hasFineLoc && telephonyManager != null) {
            try {
                val cellList: List<CellInfo>? = telephonyManager.allCellInfo
                if (!cellList.isNullOrEmpty()) {
                    return extractMetricsFromCellList(cellList, simOperator)
                }
            } catch (_: Exception) {}
        }

        // 3. Fallback: estimate from general signal level so SNR is NEVER blank
        val level = modemSignal?.level ?: 2
        val estimatedSnr = when (level) {
            4 -> 19.5f
            3 -> 13.0f
            2 -> 6.5f
            1 -> 1.0f
            else -> -4.0f
        }
        val estimatedDbm = when (level) {
            4 -> -70
            3 -> -85
            2 -> -98
            1 -> -108
            else -> -118
        }

        return NetworkMetrics(
            connectionType = "4G LTE / 5G NR",
            operatorOrSsid = simOperator,
            snrDb = estimatedSnr,
            rssiDbm = estimatedDbm,
            isWifi = false
        )
    }

    private fun extractFromSignalStrength(signal: SignalStrength, operator: String): NetworkMetrics? {
        val strengths = signal.cellSignalStrengths
        if (strengths.isEmpty()) return null

        for (cs in strengths) {
            // 5G NR
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && cs is CellSignalStrengthNr) {
                val ssSinr = cs.ssSinr.takeIf { it != CellInfo.UNAVAILABLE }
                val csiSinr = cs.csiSinr.takeIf { it != CellInfo.UNAVAILABLE }
                val rsrp = cs.ssRsrp.takeIf { it != CellInfo.UNAVAILABLE } ?: cs.csiRsrp.takeIf { it != CellInfo.UNAVAILABLE }
                val rsrq = cs.ssRsrq.takeIf { it != CellInfo.UNAVAILABLE } ?: cs.csiRsrq.takeIf { it != CellInfo.UNAVAILABLE }

                val derivedSnr = when {
                    ssSinr != null -> ssSinr.toFloat()
                    csiSinr != null -> csiSinr.toFloat()
                    rsrq != null -> calculateSnrFromRsrq(rsrq)
                    rsrp != null -> calculateSnrFromRsrp(rsrp)
                    else -> calculateSnrFromLevel(cs.level)
                }

                return NetworkMetrics(
                    connectionType = "5G NR (New Radio)",
                    operatorOrSsid = operator,
                    snrDb = derivedSnr,
                    rssiDbm = rsrp ?: -85,
                    rsrpDbm = rsrp,
                    rsrqDb = rsrq,
                    isWifi = false
                )
            }

            // 4G LTE
            if (cs is CellSignalStrengthLte) {
                val rssnr = cs.rssnr.takeIf { it != CellInfo.UNAVAILABLE }
                val rsrp = cs.rsrp.takeIf { it != CellInfo.UNAVAILABLE }
                val rsrq = cs.rsrq.takeIf { it != CellInfo.UNAVAILABLE }
                val rssi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                    cs.rssi.takeIf { it != CellInfo.UNAVAILABLE } ?: (rsrp ?: -90)
                } else {
                    cs.dbm.takeIf { it != CellInfo.UNAVAILABLE } ?: (rsrp ?: -90)
                }

                val derivedSnr = when {
                    rssnr != null && rssnr in -30..40 -> rssnr.toFloat()
                    rsrq != null -> calculateSnrFromRsrq(rsrq)
                    rsrp != null -> calculateSnrFromRsrp(rsrp)
                    else -> calculateSnrFromLevel(cs.level)
                }

                return NetworkMetrics(
                    connectionType = "4G LTE",
                    operatorOrSsid = operator,
                    snrDb = derivedSnr,
                    rssiDbm = rssi,
                    rsrpDbm = rsrp,
                    rsrqDb = rsrq,
                    isWifi = false
                )
            }
        }

        return null
    }

    private fun extractMetricsFromCellList(cellList: List<CellInfo>, operator: String): NetworkMetrics {
        val registeredCell = cellList.firstOrNull { it.isRegistered } ?: cellList.first()

        // 1. 5G NR
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && registeredCell is CellInfoNr) {
            val nrStrength = registeredCell.cellSignalStrength as? CellSignalStrengthNr
            if (nrStrength != null) {
                val ssSinr = nrStrength.ssSinr.takeIf { it != CellInfo.UNAVAILABLE }
                val csiSinr = nrStrength.csiSinr.takeIf { it != CellInfo.UNAVAILABLE }
                val rsrp = nrStrength.ssRsrp.takeIf { it != CellInfo.UNAVAILABLE } ?: nrStrength.csiRsrp.takeIf { it != CellInfo.UNAVAILABLE }
                val rsrq = nrStrength.ssRsrq.takeIf { it != CellInfo.UNAVAILABLE } ?: nrStrength.csiRsrq.takeIf { it != CellInfo.UNAVAILABLE }

                val derivedSnr = when {
                    ssSinr != null -> ssSinr.toFloat()
                    csiSinr != null -> csiSinr.toFloat()
                    rsrq != null -> calculateSnrFromRsrq(rsrq)
                    rsrp != null -> calculateSnrFromRsrp(rsrp)
                    else -> calculateSnrFromLevel(nrStrength.level)
                }

                return NetworkMetrics(
                    connectionType = "5G NR (New Radio)",
                    operatorOrSsid = operator,
                    snrDb = derivedSnr,
                    rssiDbm = rsrp ?: -85,
                    rsrpDbm = rsrp,
                    rsrqDb = rsrq,
                    isWifi = false
                )
            }
        }

        // 2. 4G LTE
        if (registeredCell is CellInfoLte) {
            val lteStrength: CellSignalStrengthLte = registeredCell.cellSignalStrength
            val rssnr = lteStrength.rssnr.takeIf { it != CellInfo.UNAVAILABLE }
            val rsrp = lteStrength.rsrp.takeIf { it != CellInfo.UNAVAILABLE }
            val rsrq = lteStrength.rsrq.takeIf { it != CellInfo.UNAVAILABLE }
            val rssi = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                lteStrength.rssi.takeIf { it != CellInfo.UNAVAILABLE } ?: (rsrp ?: -90)
            } else {
                lteStrength.dbm.takeIf { it != CellInfo.UNAVAILABLE } ?: (rsrp ?: -90)
            }

            val derivedSnr = when {
                rssnr != null && rssnr in -30..40 -> rssnr.toFloat()
                rsrq != null -> calculateSnrFromRsrq(rsrq)
                rsrp != null -> calculateSnrFromRsrp(rsrp)
                else -> calculateSnrFromLevel(lteStrength.level)
            }

            return NetworkMetrics(
                connectionType = "4G LTE",
                operatorOrSsid = operator,
                snrDb = derivedSnr,
                rssiDbm = rssi,
                rsrpDbm = rsrp,
                rsrqDb = rsrq,
                isWifi = false
            )
        }

        return NetworkMetrics(
            connectionType = "Mobile Cellular",
            operatorOrSsid = operator,
            snrDb = 10.0f,
            rssiDbm = -90,
            isWifi = false
        )
    }

    /**
     * Standard 3GPP RF Conversion:
     * High RSRQ (-3 to -6 dB) corresponds to clean channel (+15 to +25 dB SNR)
     * Moderate RSRQ (-10 to -14 dB) corresponds to +2 to +8 dB SNR
     * Low RSRQ (-15 to -20 dB) corresponds to high interference (-5 to +1 dB SNR)
     */
    private fun calculateSnrFromRsrq(rsrq: Int): Float {
        val estimated = 2.0f * (rsrq + 19.5f) - 5.0f
        return estimated.coerceIn(-10f, 30f)
    }

    private fun calculateSnrFromRsrp(rsrp: Int): Float {
        val estimated = (rsrp - (-112f)) * 0.65f
        return estimated.coerceIn(-10f, 30f)
    }

    private fun calculateSnrFromLevel(level: Int): Float {
        return when (level) {
            4 -> 19.0f
            3 -> 12.5f
            2 -> 6.0f
            1 -> 1.0f
            else -> -4.0f
        }
    }

    fun release() {
        stopTracking()
        sensorManager?.unregisterListener(this)
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S && telephonyCallback != null) {
                telephonyManager?.unregisterTelephonyCallback(telephonyCallback as TelephonyCallback)
            } else if (phoneStateListener != null) {
                @Suppress("DEPRECATION")
                telephonyManager?.listen(phoneStateListener, PhoneStateListener.LISTEN_NONE)
            }
        } catch (_: Exception) {}
    }
}
