package com.thushar.netpulse.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thushar.netpulse.data.model.CrowdCongestionLevel
import com.thushar.netpulse.data.model.CrowdCongestionState
import com.thushar.netpulse.ui.theme.*

@Composable
fun CrowdTurboCard(
    crowdState: CrowdCongestionState,
    onActivateTurbo: () -> Unit,
    onDeactivateTurbo: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showLogs by remember { mutableStateOf(false) }
    val levelColor = Color(crowdState.level.hexColor)

    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(containerColor = DarkSurface)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Header Row: Title & Congestion Chip
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(38.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(levelColor.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Groups,
                            contentDescription = null,
                            tint = levelColor,
                            modifier = Modifier.size(22.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Crowd Turbo Shield",
                            style = MaterialTheme.typography.titleMedium,
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "Anti-Congestion Airtime Priority",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                }

                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(levelColor.copy(alpha = 0.2f))
                        .padding(horizontal = 10.dp, vertical = 5.dp)
                ) {
                    Text(
                        text = "${crowdState.congestionPercent}% Congested",
                        color = levelColor,
                        fontWeight = FontWeight.Bold,
                        fontSize = 12.sp
                    )
                }
            }

            // Congestion Bar
            Column(modifier = Modifier.fillMaxWidth()) {
                LinearProgressIndicator(
                    progress = crowdState.congestionPercent / 100f,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(4.dp)),
                    color = levelColor,
                    trackColor = Color(0xFF1E283D)
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = crowdState.level.label,
                        color = levelColor,
                        fontWeight = FontWeight.SemiBold,
                        fontSize = 11.sp
                    )
                    Text(
                        text = if (crowdState.isTurboActive) "🛡️ Turbo Shield Active" else "Shield Idle",
                        color = if (crowdState.isTurboActive) NeonGreen else TextMuted,
                        fontSize = 11.sp
                    )
                }
            }

            // Advice / Explanation Box
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xFF131B2A))
                    .padding(12.dp)
            ) {
                Text(
                    text = if (crowdState.isTurboActive) {
                        "🔥 High-Priority Airtime Locked! Pre-warmed sockets and DoH Port 443 are bypassing crowded middlebox queues."
                    } else {
                        crowdState.level.advice + " When many smartphones share one tower, high-end MIMO phones steal airtime. Crowd Turbo shields your throughput!"
                    },
                    style = MaterialTheme.typography.bodyMedium,
                    color = TextSecondary,
                    fontSize = 12.sp,
                    lineHeight = 17.sp
                )
            }

            // Main Action Button
            Button(
                onClick = {
                    if (crowdState.isTurboActive) onDeactivateTurbo() else onActivateTurbo()
                },
                enabled = !crowdState.isRunningTurbo,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (crowdState.isTurboActive) NeonGreen else ElectricBlue,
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
                        imageVector = when {
                            crowdState.isRunningTurbo -> Icons.Default.Sync
                            crowdState.isTurboActive -> Icons.Default.Shield
                            else -> Icons.Default.Bolt
                        },
                        contentDescription = null
                    )
                    Text(
                        text = when {
                            crowdState.isRunningTurbo -> "LOCKING CROWD AIRTIME..."
                            crowdState.isTurboActive -> "CROWD TURBO ACTIVE (TAP TO STOP)"
                            else -> "BOOST SPEED IN CROWDED PLACE"
                        },
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 13.sp,
                        letterSpacing = 0.5.sp
                    )
                }
            }

            // Active Turbo Indicators
            if (crowdState.isTurboActive) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(8.dp))
                        .background(NeonGreen.copy(alpha = 0.12f))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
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
                                .background(NeonGreen)
                        )
                        Text(
                            text = "${crowdState.warmSocketsCount} Parallel Sockets Holding Airtime",
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 11.sp
                        )
                    }
                    Text(
                        text = "+${crowdState.estimatedSpeedGainPercent}% Priority",
                        color = NeonGreen,
                        fontWeight = FontWeight.ExtraBold,
                        fontSize = 12.sp
                    )
                }
            }

            // Diagnostic Logs Toggle
            if (crowdState.logs.isNotEmpty()) {
                TextButton(
                    onClick = { showLogs = !showLogs },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (showLogs) "Hide Anti-Crowd Pipeline Logs ▲" else "View Anti-Crowd Pipeline Logs (${crowdState.logs.size}) ▼",
                        color = NeonCyan,
                        fontSize = 11.sp
                    )
                }

                AnimatedVisibility(visible = showLogs) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF0F1420))
                            .padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        crowdState.logs.forEach { log ->
                            Text(text = log, color = TextSecondary, fontSize = 11.sp)
                        }
                    }
                }
            }
        }
    }
}
