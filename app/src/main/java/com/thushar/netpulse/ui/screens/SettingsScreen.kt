package com.thushar.netpulse.ui.screens

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thushar.netpulse.data.booster.JammerEvadeHelper
import com.thushar.netpulse.data.model.*
import com.thushar.netpulse.data.settings.SettingsManager
import com.thushar.netpulse.ui.components.DeveloperHeader
import com.thushar.netpulse.ui.theme.*

@Composable
fun SettingsScreen(
    settingsManager: SettingsManager,
    currentMetrics: NetworkMetrics,
    peakSnr: Float?,
    onResetPeakSnr: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    val clipboardManager = LocalClipboardManager.current
    val settings by settingsManager.settings.collectAsState()
    val scrollState = rememberScrollState()

    var showCopiedSnackbar by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(DarkBackground)
            .verticalScroll(scrollState)
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        DeveloperHeader()

        // Page Header
        Column(modifier = Modifier.fillMaxWidth()) {
            Text(
                text = "Settings & Preferences",
                style = MaterialTheme.typography.headlineMedium,
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "Customize radar telemetry, speed limits & booster",
                style = MaterialTheme.typography.bodyMedium,
                color = TextSecondary
            )
        }

        // ==========================================
        // SECTION 1: SNR Radar & Walking Mode Tuning
        // ==========================================
        SettingsSectionHeader(
            title = "1. SNR RADAR & WALKING MODE",
            icon = Icons.Default.Radar,
            accentColor = NeonCyan
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Refresh Rate Option
                Text(
                    text = "Radar Sampling Refresh Rate",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    RefreshRateOption.entries.forEach { option ->
                        val isSelected = settings.refreshRate == option
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else Color(0xFF1E283D))
                                .clickable { settingsManager.updateRefreshRate(option) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = when (option) {
                                    RefreshRateOption.FAST -> "200ms"
                                    RefreshRateOption.NORMAL -> "350ms"
                                    RefreshRateOption.BATTERY_SAVER -> "1.0s"
                                },
                                color = if (isSelected) NeonCyan else TextMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                DividerLine()

                // Geiger Audio Toggle
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Geiger-Counter Audio Clicks 🔊",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Ticks faster & higher-pitched as you approach sweet spots",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.geigerAudioEnabled,
                        onCheckedChange = { settingsManager.updateGeigerAudio(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonCyan,
                            checkedTrackColor = NeonCyan.copy(alpha = 0.4f)
                        )
                    )
                }

                DividerLine()

                // Sweet-Spot Haptic Threshold
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Haptic Vibration Trigger",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "+${settings.hapticThresholdDb.toInt()} dB SNR",
                            color = NeonGreen,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Phone pulses when signal quality exceeds this threshold",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(10f to "Mild (+10 dB)", 13f to "Optimal (+13 dB)", 16f to "Peak (+16 dB)").forEach { (thresh, label) ->
                            val isSelected = settings.hapticThresholdDb == thresh
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NeonGreen.copy(alpha = 0.2f) else Color(0xFF1E283D))
                                    .clickable { settingsManager.updateHapticThreshold(thresh) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) NeonGreen else TextMuted,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }

                DividerLine()

                // Noise Floor Calibration
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "Wi-Fi Noise Floor Calibration",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "${settings.noiseFloorDbm} dBm",
                            color = TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Urban environments have higher noise (-90 dBm) than rural (-100 dBm)",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf(-90 to "Urban (-90)", -95 to "Default (-95)", -100 to "Rural (-100)").forEach { (noise, label) ->
                            val isSelected = settings.noiseFloorDbm == noise
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isSelected) NeonCyan.copy(alpha = 0.2f) else Color(0xFF1E283D))
                                    .clickable { settingsManager.updateNoiseFloor(noise) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (isSelected) NeonCyan else TextMuted,
                                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                    fontSize = 11.sp
                                )
                            }
                        }
                    }
                }
            }
        }

        // ==========================================
        // SECTION 2: Speed Test Preferences
        // ==========================================
        SettingsSectionHeader(
            title = "2. SPEED TEST PREFERENCES",
            icon = Icons.Default.Speed,
            accentColor = ElectricBlue
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Speed Units
                Text(
                    text = "Display Speed Unit",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    SpeedUnit.entries.forEach { unit ->
                        val isSelected = settings.speedUnit == unit
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ElectricBlue.copy(alpha = 0.25f) else Color(0xFF1E283D))
                                .clickable { settingsManager.updateSpeedUnit(unit) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = unit.label,
                                color = if (isSelected) ElectricBlue else TextMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 12.sp
                            )
                        }
                    }
                }

                DividerLine()

                // Data Saver Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Data Saver Mode (Lite Test)",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Uses 8 MB payload instead of 25 MB to protect mobile data quotas",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.dataSaverMode,
                        onCheckedChange = { settingsManager.updateDataSaver(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = ElectricBlue,
                            checkedTrackColor = ElectricBlue.copy(alpha = 0.4f)
                        )
                    )
                }

                DividerLine()

                // Ping Sample Count
                Text(
                    text = "Ping Probes Count",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(3 to "3 Probes (Fast)", 5 to "5 Probes (Standard)", 10 to "10 Probes (Deep)").forEach { (count, label) ->
                        val isSelected = settings.pingSampleCount == count
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (isSelected) ElectricBlue.copy(alpha = 0.25f) else Color(0xFF1E283D))
                                .clickable { settingsManager.updatePingSampleCount(count) }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (isSelected) ElectricBlue else TextMuted,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                fontSize = 10.sp
                            )
                        }
                    }
                }
            }
        }

        // ==========================================
        // SECTION 3: Booster & DNS Presets
        // ==========================================
        SettingsSectionHeader(
            title = "3. BOOSTER & DNS PRESETS",
            icon = Icons.Default.Bolt,
            accentColor = NeonGreen
        )

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.cardColors(containerColor = DarkSurface)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                Text(
                    text = "Default Preferred DNS Server",
                    color = TextPrimary,
                    fontWeight = FontWeight.SemiBold,
                    fontSize = 14.sp
                )

                DnsPreset.entries.forEach { preset ->
                    val isSelected = settings.preferredDns == preset
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (isSelected) NeonGreen.copy(alpha = 0.15f) else Color(0xFF192133))
                            .clickable { settingsManager.updatePreferredDns(preset) }
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = preset.displayName,
                                color = if (isSelected) NeonGreen else TextPrimary,
                                fontWeight = FontWeight.Bold,
                                fontSize = 13.sp
                            )
                            Text(
                                text = "${preset.primaryIp}  •  ${preset.hostname}",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        IconButton(
                            onClick = {
                                clipboardManager.setText(AnnotatedString(preset.hostname))
                                showCopiedSnackbar = true
                            },
                            modifier = Modifier.size(32.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.ContentCopy,
                                contentDescription = "Copy Private DNS hostname",
                                tint = NeonCyan,
                                modifier = Modifier.size(16.dp)
                            )
                        }
                    }
                }

                DividerLine()

                // Auto Socket Clear
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Auto-Clear Socket Lag on Launch",
                            color = TextPrimary,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 14.sp
                        )
                        Text(
                            text = "Flushes stale connections and cached sockets every time app starts",
                            color = TextMuted,
                            fontSize = 12.sp
                        )
                    }
                    Switch(
                        checked = settings.autoSocketClear,
                        onCheckedChange = { settingsManager.updateAutoSocketClear(it) },
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = NeonGreen,
                            checkedTrackColor = NeonGreen.copy(alpha = 0.4f)
                        )
                    )
                }
            }
        }

        // ==========================================
        // SECTION 4: Developer Profile & Branding
        // ==========================================
        SettingsSectionHeader(
            title = "4. DEVELOPER PROFILE & ACTIONS",
            icon = Icons.Default.Person,
            accentColor = NeonYellow
        )

        // Developer Showcase Card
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
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(50.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(NeonCyan.copy(alpha = 0.2f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Code,
                            contentDescription = null,
                            tint = NeonCyan,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    Column {
                        Text(
                            text = "Thushar K H",
                            color = TextPrimary,
                            fontWeight = FontWeight.ExtraBold,
                            fontSize = 18.sp
                        )
                        Text(
                            text = "BCA with AI, Big Data Analysis and Cyber Security",
                            color = NeonGreen,
                            fontWeight = FontWeight.SemiBold,
                            fontSize = 12.sp,
                            lineHeight = 16.sp
                        )
                        Text(
                            text = "NetPulse SNR v1.0.0 (Release Build)",
                            color = TextMuted,
                            fontSize = 11.sp
                        )
                    }
                }

                // Interactive Contact Badges
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1B2335))
                            .clickable {
                                val intent = Intent(Intent.ACTION_VIEW, Uri.parse("https://instagram.com/_7hushar_"))
                                context.startActivity(intent)
                            }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.CameraAlt,
                                contentDescription = "Instagram",
                                tint = Color(0xFFE1306C),
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "@_7hushar_",
                                color = TextPrimary,
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1.3f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF1B2335))
                            .clickable {
                                val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:thushar2132l@gmail.com"))
                                context.startActivity(intent)
                            }
                            .padding(horizontal = 8.dp, vertical = 8.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.Email,
                                contentDescription = "Email",
                                tint = NeonCyan,
                                modifier = Modifier.size(15.dp)
                            )
                            Text(
                                text = "thushar2132l@gmail.com",
                                color = TextPrimary,
                                fontSize = 10.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                DividerLine()

                // Reset Peak SNR Button
                OutlinedButton(
                    onClick = onResetPeakSnr,
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonRed)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = if (peakSnr != null) "Reset Peak SNR Session (${String.format(java.util.Locale.US, "%.1f", peakSnr)} dB)" else "Reset Peak SNR Session",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Radio Engineering Menu (*#*#4636#*#*) for 5G Band Locking / Jammer Evade
                OutlinedButton(
                    onClick = { JammerEvadeHelper.openRadioEngineeringMenu(context) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.outlinedButtonColors(contentColor = NeonPurple)
                ) {
                    Icon(
                        imageVector = Icons.Default.SettingsCell,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Phone Radio Info (*#*#4636#*#*)",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                // Share Diagnostics Report
                Button(
                    onClick = {
                        shareDiagnostics(context, currentMetrics, peakSnr)
                    },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = NeonCyan,
                        contentColor = DeepObsidian
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Share Network Diagnostics Report",
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold
                    )
                }

                // Reset to Defaults
                TextButton(
                    onClick = { settingsManager.resetToDefaults() },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Restore All Default Settings",
                        color = TextMuted,
                        fontSize = 12.sp
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(20.dp))
    }
}

@Composable
fun SettingsSectionHeader(
    title: String,
    icon: ImageVector,
    accentColor: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        modifier = Modifier.padding(top = 8.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = accentColor,
            modifier = Modifier.size(18.dp)
        )
        Text(
            text = title,
            style = MaterialTheme.typography.labelSmall,
            color = accentColor,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
fun DividerLine() {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Color(0xFF202A3D))
    )
}

private fun shareDiagnostics(context: Context, metrics: NetworkMetrics, peakSnr: Float?) {
    val report = buildString {
        appendLine("📡 NetPulse SNR Diagnostics Report")
        appendLine("Engineered by Thushar K H")
        appendLine("BCA with AI, Big Data Analysis and Cyber Security")
        appendLine("Instagram: @_7hushar_ | Email: thushar2132l@gmail.com")
        appendLine("---------------------------------------")
        appendLine("• Connected Network: ${metrics.operatorOrSsid} (${metrics.connectionType})")
        appendLine("• Signal RSSI: ${if (metrics.rssiDbm > -990) "${metrics.rssiDbm} dBm" else "N/A"}")
        metrics.snrDb?.let {
            appendLine("• Current SNR: ${String.format(java.util.Locale.US, "%.1f", it)} dB (${metrics.quality.label})")
        }
        peakSnr?.let {
            appendLine("• Session Peak SNR: ${String.format(java.util.Locale.US, "%.1f", it)} dB (Sweet Spot)")
        }
        metrics.linkSpeedMbps?.let {
            appendLine("• Link Bandwidth: $it Mbps")
        }
        appendLine("---------------------------------------")
        appendLine("Measured accurately with NetPulse SNR")
    }

    val sendIntent = Intent().apply {
        action = Intent.ACTION_SEND
        putExtra(Intent.EXTRA_TEXT, report)
        type = "text/plain"
    }
    val shareIntent = Intent.createChooser(sendIntent, "Share NetPulse Diagnostics")
    context.startActivity(shareIntent)
}
