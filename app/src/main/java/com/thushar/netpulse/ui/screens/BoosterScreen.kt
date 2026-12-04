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
import com.thushar.netpulse.data.model.BoosterState
import com.thushar.netpulse.data.model.BoosterStepState
import com.thushar.netpulse.data.model.CrowdCongestionState
import com.thushar.netpulse.data.model.DnsBenchmark
import com.thushar.netpulse.data.model.NetworkMetrics
import com.thushar.netpulse.ui.components.CrowdTurboCard
import com.thushar.netpulse.ui.components.DeveloperHeader
import com.thushar.netpulse.ui.components.JammerShieldCard
import com.thushar.netpulse.ui.theme.*

@Composable
fun BoosterScreen(
    state: BoosterState,
    crowdState: CrowdCongestionState = CrowdCongestionState(),
    metrics: NetworkMetrics = NetworkMetrics(),
    onRunBooster: () -> Unit,
    onActivateCrowdTurbo: () -> Unit = {},
    onDeactivateCrowdTurbo: () -> Unit = {},
    onOpenSettings: () -> Unit,
    onNavigateToRadar: () -> Unit = {},
    modifier: Modifier = Modifier
) {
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

        // Header Title
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Network & Crowd Booster",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Anti-congestion airtime priority & lowest latency DNS",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // 🌟 FEATURE: Dedicated Crowd Turbo Shield Tool
        CrowdTurboCard(
            crowdState = crowdState,
            onActivateTurbo = onActivateCrowdTurbo,
            onDeactivateTurbo = onDeactivateCrowdTurbo
        )

        // 🌟 FEATURE: Jammer Shield & Spectrum Evade Tool
        JammerShieldCard(
            jammerAnalysis = metrics.jammerAnalysis,
            onNavigateToRadar = onNavigateToRadar
        )

        // 1-Tap Boost Button Card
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
                Button(
                    onClick = onRunBooster,
                    enabled = !state.isOptimizing,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonGreen,
                        contentColor = DeepObsidian,
                        disabledContainerColor = Color(0xFF1E283D),
                        disabledContentColor = TextMuted
                    )
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = if (state.isOptimizing) Icons.Default.Sync else Icons.Default.Bolt,
                            contentDescription = null
                        )
                        Text(
                            text = if (state.isOptimizing) "OPTIMIZING RADIO & DNS..." else "BOOST NETWORK NOW",
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 15.sp,
                            letterSpacing = 0.8.sp
                        )
                    }
                }

                if (state.isOptimizing) {
                    Spacer(modifier = Modifier.height(14.dp))
                    LinearProgressIndicator(
                        progress = state.progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(3.dp)),
                        color = NeonGreen,
                        trackColor = Color(0xFF1E283D)
                    )
                }

                // Optimization Summary
                state.completionSummary?.let { summary ->
                    Spacer(modifier = Modifier.height(16.dp))
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(NeonGreen.copy(alpha = 0.12f))
                            .padding(14.dp)
                    ) {
                        Text(
                            text = summary,
                            color = TextPrimary,
                            fontSize = 13.sp,
                            lineHeight = 19.sp
                        )
                    }
                }
            }
        }

        // Diagnostic Steps Checklist
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "OPTIMIZATION PIPELINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextSecondary,
                    letterSpacing = 1.sp
                )

                state.steps.forEach { step ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = step.title,
                                color = TextPrimary,
                                fontWeight = FontWeight.SemiBold,
                                fontSize = 14.sp
                            )
                            Text(
                                text = step.description,
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        when (step.state) {
                            BoosterStepState.DONE -> Icon(
                                imageVector = Icons.Default.CheckCircle,
                                contentDescription = null,
                                tint = NeonGreen,
                                modifier = Modifier.size(20.dp)
                            )
                            BoosterStepState.IN_PROGRESS -> CircularProgressIndicator(
                                modifier = Modifier.size(18.dp),
                                strokeWidth = 2.dp,
                                color = NeonCyan
                            )
                            BoosterStepState.PENDING -> Icon(
                                imageVector = Icons.Default.RadioButtonUnchecked,
                                contentDescription = null,
                                tint = TextMuted,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }
            }
        }

        // DNS Benchmark Leaderboard
        if (state.dnsList.isNotEmpty()) {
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
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "DNS LATENCY LEADERBOARD",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary,
                            letterSpacing = 1.sp
                        )
                        Text(
                            text = "Lower = Faster",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }

                    state.dnsList.sortedBy { it.latencyMs }.forEach { dns ->
                        DnsItemRow(dns = dns)
                    }

                    Spacer(modifier = Modifier.height(4.dp))

                    OutlinedButton(
                        onClick = onOpenSettings,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(10.dp),
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = NeonCyan
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text("Configure Private DNS in Android Settings", fontSize = 12.sp)
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun DnsItemRow(dns: DnsBenchmark) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(8.dp))
            .background(if (dns.isFastest) NeonGreen.copy(alpha = 0.1f) else Color.Transparent)
            .padding(horizontal = 8.dp, vertical = 6.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = dns.name,
                    color = TextPrimary,
                    fontWeight = if (dns.isFastest) FontWeight.Bold else FontWeight.Normal,
                    fontSize = 13.sp
                )
                if (dns.isFastest) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(4.dp))
                            .background(NeonGreen)
                            .padding(horizontal = 5.dp, vertical = 2.dp)
                    ) {
                        Text("FASTEST", color = DeepObsidian, fontSize = 9.sp, fontWeight = FontWeight.ExtraBold)
                    }
                }
            }
            Text(text = dns.ip, color = TextMuted, fontSize = 11.sp)
        }

        Text(
            text = "${dns.latencyMs} ms",
            color = if (dns.isFastest) NeonGreen else TextSecondary,
            fontWeight = FontWeight.Bold,
            fontSize = 13.sp
        )
    }
}
