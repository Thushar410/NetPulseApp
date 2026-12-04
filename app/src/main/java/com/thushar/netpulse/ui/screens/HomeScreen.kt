package com.thushar.netpulse.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thushar.netpulse.data.model.CrowdCongestionState
import com.thushar.netpulse.data.model.NetworkMetrics
import com.thushar.netpulse.ui.components.DeveloperHeader
import com.thushar.netpulse.ui.components.JammerShieldCard
import com.thushar.netpulse.ui.theme.*
import java.util.Locale

@Composable
fun HomeScreen(
    metrics: NetworkMetrics,
    crowdState: CrowdCongestionState = CrowdCongestionState(),
    onNavigateToRadar: () -> Unit,
    onNavigateToSpeedTest: () -> Unit,
    onNavigateToBooster: () -> Unit,
    onNavigateToSettings: (() -> Unit)? = null
) {
    val scrollState = rememberScrollState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Developer Credit Top Bar with Settings Shortcut
        DeveloperHeader(onSettingsClick = onNavigateToSettings)

        // Active Connection Header Card
        NetworkStatusCard(metrics = metrics)

        // RF Anti-Jammer & Spectrum Evade Shield Card
        JammerShieldCard(
            jammerAnalysis = metrics.jammerAnalysis,
            onNavigateToRadar = onNavigateToRadar
        )

        // Main Feature Cards
        Text(
            text = "OPTIMIZATION TOOLS",
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            letterSpacing = 1.sp
        )

        // 1. SNR Sweet-Spot Finder Card
        FeatureCard(
            title = "Live SNR Walking Radar",
            subtitle = if (metrics.snrDb != null) "Current SNR: ${String.format(Locale.US, "%.1f", metrics.snrDb)} dB" else "Track signal quality live",
            badgeText = "PRIMARY TOOL",
            icon = Icons.Default.Radar,
            accentColor = NeonCyan,
            onClick = onNavigateToRadar
        )

        // 2. Crowd Turbo Anti-Congestion Shield
        FeatureCard(
            title = "Crowd Turbo Shield",
            subtitle = "${crowdState.congestionPercent}% Spectrum Jam • ${crowdState.level.label}",
            badgeText = if (crowdState.isTurboActive) "ACTIVE" else "ANTI-CROWD",
            icon = Icons.Default.Groups,
            accentColor = Color(crowdState.level.hexColor),
            onClick = onNavigateToBooster
        )

        // 3. Internet Speed Booster
        FeatureCard(
            title = "DNS & Socket Optimizer",
            subtitle = "Flush socket cache & switch to fastest DNS",
            badgeText = "1-TAP BOOST",
            icon = Icons.Default.Bolt,
            accentColor = NeonGreen,
            onClick = onNavigateToBooster
        )

        // 4. Internet Speed Test
        FeatureCard(
            title = "Speed & Latency Test",
            subtitle = "Test ping, download & upload bandwidth",
            badgeText = "ACCURATE",
            icon = Icons.Default.Speed,
            accentColor = ElectricBlue,
            onClick = onNavigateToSpeedTest
        )

        // Educational Insight Card: Why SNR Matters
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(modifier = Modifier.padding(16.dp)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Lightbulb,
                        contentDescription = null,
                        tint = NeonYellow,
                        modifier = Modifier.size(20.dp)
                    )
                    Text(
                        text = "Why Signal Bars Lie & SNR Matters",
                        style = MaterialTheme.typography.titleMedium,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.height(8.dp))
                Text(
                    text = "Raw 'Signal Bars' only measure power, not quality. If background radio noise and interference are high, speeds drop drastically even with 5 bars.\n\nSNR (Signal-to-Noise Ratio) measures true clean throughput. Walking just 2–3 meters into a higher SNR spot can double your internet speed!",
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary
                )
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun NetworkStatusCard(metrics: NetworkMetrics) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = metrics.operatorOrSsid,
                        style = MaterialTheme.typography.titleLarge,
                        color = TextPrimary,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = metrics.connectionType,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }

                // Signal Quality Chip
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(metrics.quality.hexColor).copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = metrics.quality.label,
                        color = Color(metrics.quality.hexColor),
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(14.dp))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(1.dp)
                    .background(Color(0xFF222B3D))
            )
            Spacer(modifier = Modifier.height(14.dp))

            // Quick Stats Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceAround
            ) {
                QuickMetricItem(
                    label = "SNR Quality",
                    value = metrics.snrDb?.let { "${String.format(Locale.US, "%.1f", it)} dB" } ?: "N/A",
                    color = NeonCyan
                )
                QuickMetricItem(
                    label = "Raw Signal",
                    value = if (metrics.rssiDbm > -990) "${metrics.rssiDbm} dBm" else "N/A",
                    color = TextPrimary
                )
                QuickMetricItem(
                    label = "Band/Freq",
                    value = metrics.frequencyMhz?.let { "$it MHz" } ?: (if (metrics.isWifi) "Wi-Fi" else "Cellular"),
                    color = TextSecondary
                )
            }
        }
    }
}

@Composable
fun QuickMetricItem(label: String, value: String, color: Color) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(text = label, style = MaterialTheme.typography.labelSmall, color = TextMuted)
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = MaterialTheme.typography.bodyLarge,
            color = color,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun FeatureCard(
    title: String,
    subtitle: String,
    badgeText: String,
    icon: ImageVector,
    accentColor: Color,
    onClick: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Box(
                    modifier = Modifier
                        .size(48.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(accentColor.copy(alpha = 0.15f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = accentColor,
                        modifier = Modifier.size(26.dp)
                    )
                }

                Column {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text(
                            text = title,
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = TextSecondary
                    )
                }
            }

            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = null,
                tint = TextMuted
            )
        }
    }
}
