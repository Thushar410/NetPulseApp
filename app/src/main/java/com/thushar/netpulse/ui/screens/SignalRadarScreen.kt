package com.thushar.netpulse.ui.screens

import android.content.Context
import android.os.Build
import android.os.VibrationEffect
import android.os.Vibrator
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thushar.netpulse.data.model.JammerThreatLevel
import com.thushar.netpulse.data.model.NetworkMetrics
import com.thushar.netpulse.data.model.SignalQuality
import com.thushar.netpulse.ui.components.ArcGauge
import com.thushar.netpulse.ui.components.DeveloperHeader
import com.thushar.netpulse.ui.components.RadarSweep
import com.thushar.netpulse.ui.theme.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SignalRadarScreen(
    metrics: NetworkMetrics,
    hapticThresholdDb: Float = 13f,
    peakSnrFound: Float? = null,
    onPeakSnrUpdated: (Float) -> Unit = {},
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var isWalkingModeEnabled by remember { mutableStateOf(true) }
    var hapticFeedbackEnabled by remember { mutableStateOf(true) }

    val vibrator = remember {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            val vibratorManager = context.getSystemService(Context.VIBRATOR_MANAGER_SERVICE) as? android.os.VibratorManager
            vibratorManager?.defaultVibrator
        } else {
            @Suppress("DEPRECATION")
            context.getSystemService(Context.VIBRATOR_SERVICE) as? Vibrator
        }
    }

    // Track peak SNR in this session
    LaunchedEffect(metrics.snrDb) {
        val currentSnr = metrics.snrDb
        if (currentSnr != null) {
            if (peakSnrFound == null || currentSnr > peakSnrFound) {
                onPeakSnrUpdated(currentSnr)
                if (hapticFeedbackEnabled && currentSnr >= hapticThresholdDb) {
                    // Sweet spot reached haptic vibration
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                        vibrator?.vibrate(VibrationEffect.createOneShot(120, VibrationEffect.DEFAULT_AMPLITUDE))
                    } else {
                        @Suppress("DEPRECATION")
                        vibrator?.vibrate(120)
                    }
                }
            }
        }
    }

    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DeveloperHeader()

        // Screen Header
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Live SNR Radar",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Find your physical network sweet spot",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            // Walking Mode Status
            FilterChip(
                selected = isWalkingModeEnabled,
                onClick = { isWalkingModeEnabled = !isWalkingModeEnabled },
                label = {
                    Text(
                        if (isWalkingModeEnabled) "Walking: ON" else "Walking: OFF",
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Default.DirectionsWalk,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = NeonCyan.copy(alpha = 0.2f),
                    selectedLabelColor = NeonCyan
                )
            )
        }

        // Live Radar & Gauge Display
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(18.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Live Movement & Sampling Header
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (metrics.isMoving) NeonGreen.copy(alpha = 0.15f) else Color(0xFF161E2E))
                        .padding(horizontal = 10.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(8.dp)
                                .clip(CircleShape)
                                .background(if (metrics.isMoving) NeonGreen else NeonCyan)
                        )
                        Text(
                            text = if (metrics.isMoving) "🚶 WALKING ACTIVE • HYPER SCAN" else "📍 STANDING • LIVE STREAM",
                            color = if (metrics.isMoving) NeonGreen else TextSecondary,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.4.sp
                        )
                    }
                    Text(
                        text = "Sample #${metrics.liveUpdatesCount} • 4Hz",
                        color = TextMuted,
                        fontSize = 10.sp
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))

                val currentSnr = metrics.snrDb ?: 0f
                val qualityColor = Color(metrics.quality.hexColor)

                // Interactive Radar & Dial
                RadarSweep(
                    isScanning = isWalkingModeEnabled,
                    radarColor = qualityColor
                ) {
                    ArcGauge(
                        currentValue = currentSnr,
                        maxValue = 30f,
                        minValue = -10f,
                        unit = "dB SNR",
                        title = metrics.connectionType,
                        accentColor = qualityColor
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Real-time Sweet-Spot Feedback Banner
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(12.dp))
                        .background(qualityColor.copy(alpha = 0.15f))
                        .padding(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Icon(
                            imageVector = when (metrics.quality) {
                                SignalQuality.EXCELLENT -> Icons.Default.CheckCircle
                                SignalQuality.GOOD -> Icons.Default.ThumbUp
                                SignalQuality.FAIR -> Icons.Default.Warning
                                else -> Icons.Default.ErrorOutline
                            },
                            contentDescription = null,
                            tint = qualityColor,
                            modifier = Modifier.size(24.dp)
                        )
                        Column {
                            Text(
                                text = metrics.quality.label,
                                color = qualityColor,
                                fontWeight = FontWeight.Bold,
                                fontSize = 15.sp
                            )
                            Text(
                                text = metrics.sweetSpotFeedback,
                                color = TextPrimary,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                // Live Delta Badge (when moving or signal changing)
                if (metrics.snrDeltaDb != 0f) {
                    Spacer(modifier = Modifier.height(8.dp))
                    val isGaining = metrics.snrDeltaDb > 0f
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (isGaining) NeonGreen.copy(alpha = 0.12f) else NeonRed.copy(alpha = 0.12f))
                            .padding(horizontal = 10.dp, vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (isGaining) "📈 Signal Gaining with Step" else "📉 Signal Dropping with Step",
                            color = if (isGaining) NeonGreen else NeonRed,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${if (isGaining) "+" else ""}${String.format(java.util.Locale.US, "%.1f", metrics.snrDeltaDb)} dB",
                            color = if (isGaining) NeonGreen else NeonRed,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Jammer Perimeter Escape Vector (Active when jammer or interference detected)
                if (metrics.jammerAnalysis.threatLevel != JammerThreatLevel.CLEAR) {
                    val threat = metrics.jammerAnalysis.threatLevel
                    val isJammed = threat == JammerThreatLevel.JAMMER_ACTIVE
                    val isEscaping = metrics.jammerAnalysis.distanceGradient == "ESCAPING_JAMMER"
                    val isApproaching = metrics.jammerAnalysis.distanceGradient == "APPROACHING_JAMMER"

                    Spacer(modifier = Modifier.height(8.dp))
                    Surface(
                        modifier = Modifier.fillMaxWidth(),
                        color = if (isEscaping) NeonGreen.copy(alpha = 0.15f)
                        else if (isApproaching) NeonCrimson.copy(alpha = 0.2f)
                        else Color(threat.hexColor).copy(alpha = 0.15f),
                        shape = RoundedCornerShape(10.dp),
                        border = androidx.compose.foundation.BorderStroke(
                            1.dp,
                            if (isEscaping) NeonGreen else if (isApproaching) NeonCrimson else Color(threat.hexColor)
                        )
                    ) {
                        Column(modifier = Modifier.padding(10.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = if (isEscaping) Icons.Default.DirectionsWalk else Icons.Default.Warning,
                                        contentDescription = null,
                                        tint = if (isEscaping) NeonGreen else if (isApproaching) NeonCrimson else Color(threat.hexColor),
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = if (isJammed) "JAMMER PERIMETER ESCAPE RADAR" else "INTERFERENCE NAVIGATION",
                                        color = if (isEscaping) NeonGreen else if (isApproaching) NeonCrimson else Color(threat.hexColor),
                                        fontSize = 11.sp,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = if (isEscaping) "ESCAPING" else if (isApproaching) "APPROACHING" else threat.badge,
                                    color = if (isEscaping) NeonGreen else if (isApproaching) NeonCrimson else Color(threat.hexColor),
                                    fontSize = 10.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = metrics.jammerAnalysis.escapeAdvice,
                                color = TextPrimary,
                                fontSize = 11.sp,
                                lineHeight = 15.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Peak SNR in this session
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Session Peak SNR:",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Text(
                        text = peakSnrFound?.let { "${String.format(java.util.Locale.US, "%.1f", it)} dB" } ?: "Detecting...",
                        color = NeonGreen,
                        fontWeight = FontWeight.Bold,
                        fontSize = 13.sp
                    )
                }
            }
        }

        // Standing vs Moving Mode Controls & Haptics
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Haptic Radar Vibration",
                        color = TextPrimary,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 14.sp
                    )
                    Text(
                        text = "Vibrates automatically when hitting highest SNR",
                        color = TextSecondary,
                        fontSize = 12.sp
                    )
                }
                Switch(
                    checked = hapticFeedbackEnabled,
                    onCheckedChange = { hapticFeedbackEnabled = it },
                    colors = SwitchDefaults.colors(
                        checkedThumbColor = NeonCyan,
                        checkedTrackColor = NeonCyan.copy(alpha = 0.4f)
                    )
                )
            }
        }

        // Detailed Radio Parameters Table
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = "TECHNICAL RADIO TELEMETRY",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                RadioMetricRow("Network Carrier / AP", metrics.operatorOrSsid)
                RadioMetricRow("Radio Standard", metrics.connectionType)
                RadioMetricRow(
                    "Signal RSSI",
                    if (metrics.rssiDbm > -990) "${metrics.rssiDbm} dBm" else "N/A"
                )
                metrics.rsrpDbm?.let {
                    RadioMetricRow("LTE/5G RSRP (Power)", "$it dBm")
                }
                metrics.rsrqDb?.let {
                    RadioMetricRow("LTE/5G RSRQ (Quality)", "$it dB")
                }
                metrics.linkSpeedMbps?.let {
                    RadioMetricRow("Wi-Fi Link Speed", "$it Mbps")
                }
                RadioMetricRow("Estimated Noise Floor", "${metrics.noiseFloorDbm} dBm")
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun RadioMetricRow(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(text = label, color = TextSecondary, fontSize = 13.sp)
        Text(text = value, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
    }
}
