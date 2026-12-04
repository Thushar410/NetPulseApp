package com.thushar.netpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thushar.netpulse.data.model.SpeedTestPhase
import com.thushar.netpulse.data.model.SpeedTestState
import com.thushar.netpulse.data.model.SpeedUnit
import com.thushar.netpulse.ui.components.ArcGauge
import com.thushar.netpulse.ui.components.DeveloperHeader
import com.thushar.netpulse.ui.theme.*

@Composable
fun SpeedTestScreen(
    state: SpeedTestState,
    speedUnit: SpeedUnit = SpeedUnit.MBPS,
    onStartTest: () -> Unit,
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()

    val rawSpeedValue = when (state.phase) {
        SpeedTestPhase.DOWNLOADING -> state.downloadSpeedMbps
        SpeedTestPhase.UPLOADING -> state.uploadSpeedMbps
        SpeedTestPhase.COMPLETED -> state.downloadSpeedMbps
        else -> 0f
    }
    val currentSpeedValue = rawSpeedValue * speedUnit.factorToMbps

    val maxGauge = when (speedUnit) {
        SpeedUnit.MBPS -> 150f
        SpeedUnit.MB_PER_SEC -> 20f
        SpeedUnit.KBPS -> 150000f
    }

    val currentGaugeTitle = when (state.phase) {
        SpeedTestPhase.DOWNLOADING -> "Download"
        SpeedTestPhase.UPLOADING -> "Upload"
        SpeedTestPhase.COMPLETED -> "Peak Speed"
        else -> "Internet"
    }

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

        // Screen Title
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column {
                Text(
                    text = "Internet Speed Test",
                    style = MaterialTheme.typography.headlineMedium,
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Bandwidth & Latency Benchmark",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }

            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF1B2335))
                    .padding(horizontal = 10.dp, vertical = 6.dp)
            ) {
                Text(
                    text = state.testServerName,
                    color = NeonCyan,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
            }
        }

        // Speedometer Dial
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                ArcGauge(
                    currentValue = currentSpeedValue,
                    maxValue = maxGauge,
                    minValue = 0f,
                    unit = speedUnit.label,
                    title = currentGaugeTitle,
                    accentColor = if (state.phase == SpeedTestPhase.UPLOADING) ElectricBlue else NeonCyan
                )

                Spacer(modifier = Modifier.height(10.dp))

                Text(
                    text = state.statusText,
                    style = MaterialTheme.typography.bodyMedium,
                    color = if (state.phase == SpeedTestPhase.ERROR) NeonRed else TextSecondary,
                    fontWeight = FontWeight.Medium
                )

                if (state.isRunning) {
                    Spacer(modifier = Modifier.height(8.dp))
                    LinearProgressIndicator(
                        progress = state.progressPercent,
                        modifier = Modifier
                            .fillMaxWidth(0.7f)
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = NeonCyan,
                        trackColor = Color(0xFF1E283D)
                    )
                }
            }
        }

        // Metrics Grid (Ping, Jitter, Download, Upload)
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricBox(
                modifier = Modifier.weight(1f),
                label = "Ping Latency",
                value = if (state.pingMs > 0) "${state.pingMs} ms" else "--",
                accentColor = NeonCyan
            )
            MetricBox(
                modifier = Modifier.weight(1f),
                label = "Jitter",
                value = if (state.jitterMs > 0) "${state.jitterMs} ms" else "--",
                accentColor = NeonYellow
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            MetricBox(
                modifier = Modifier.weight(1f),
                label = "Download (${speedUnit.label})",
                value = if (state.downloadSpeedMbps > 0) "${String.format(java.util.Locale.US, "%.1f", state.downloadSpeedMbps * speedUnit.factorToMbps)} ${speedUnit.label}" else "--",
                accentColor = NeonGreen
            )
            MetricBox(
                modifier = Modifier.weight(1f),
                label = "Upload (${speedUnit.label})",
                value = if (state.uploadSpeedMbps > 0) "${String.format(java.util.Locale.US, "%.1f", state.uploadSpeedMbps * speedUnit.factorToMbps)} ${speedUnit.label}" else "--",
                accentColor = ElectricBlue
            )
        }

        // Start / Test Action Button
        Button(
            onClick = onStartTest,
            enabled = !state.isRunning,
            modifier = Modifier
                .fillMaxWidth()
                .height(54.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = NeonCyan,
                contentColor = DeepObsidian,
                disabledContainerColor = Color(0xFF1E2638),
                disabledContentColor = TextMuted
            )
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(
                    imageVector = if (state.isRunning) Icons.Default.HourglassEmpty else Icons.Default.Speed,
                    contentDescription = null
                )
                Text(
                    text = if (state.isRunning) "MEASURING BANDWIDTH..." else "START SPEED TEST",
                    fontWeight = FontWeight.ExtraBold,
                    fontSize = 15.sp,
                    letterSpacing = 0.8.sp
                )
            }
        }

        // Suitability Rating (When completed)
        if (state.phase == SpeedTestPhase.COMPLETED) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                colors = CardDefaults.cardColors(containerColor = DarkSurface)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = "NETWORK CAPABILITY VERDICT",
                        style = MaterialTheme.typography.labelSmall,
                        color = TextSecondary,
                        letterSpacing = 1.sp
                    )

                    VerdictItem(
                        activity = "4K UHD Video Streaming",
                        isCapable = state.downloadSpeedMbps >= 25f,
                        requirement = "Requires 25+ Mbps"
                    )
                    VerdictItem(
                        activity = "Competitive Online Gaming",
                        isCapable = state.pingMs in 1..40 && state.jitterMs < 10,
                        requirement = "Requires < 40ms Ping"
                    )
                    VerdictItem(
                        activity = "HD Video Conferencing (Zoom)",
                        isCapable = state.uploadSpeedMbps >= 3f,
                        requirement = "Requires 3+ Mbps Upload"
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun MetricBox(
    modifier: Modifier = Modifier,
    label: String,
    value: String,
    accentColor: Color
) {
    Card(
        modifier = modifier,
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = value,
                color = accentColor,
                fontWeight = FontWeight.Bold,
                fontSize = 17.sp
            )
        }
    }
}

@Composable
fun VerdictItem(activity: String, isCapable: Boolean, requirement: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Text(text = activity, color = TextPrimary, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
            Text(text = requirement, color = TextMuted, fontSize = 11.sp)
        }
        Text(
            text = if (isCapable) "EXCELLENT" else "CHOPPY",
            color = if (isCapable) NeonGreen else NeonYellow,
            fontWeight = FontWeight.Bold,
            fontSize = 12.sp
        )
    }
}
