package com.thushar.netpulse.data.model

enum class SpeedUnit(val label: String, val factorToMbps: Float) {
    MBPS("Mbps", 1.0f),
    MB_PER_SEC("MB/s", 0.125f),
    KBPS("Kbps", 1000.0f)
}

enum class RefreshRateOption(val label: String, val intervalMs: Long) {
    FAST("Hyper-Fast (200 ms)", 200L),
    NORMAL("Live Fluid (350 ms)", 350L),
    BATTERY_SAVER("Standard (1.0 s)", 1000L)
}

enum class DnsPreset(val displayName: String, val primaryIp: String, val hostname: String) {
    CLOUDFLARE("Cloudflare DNS", "1.1.1.1", "one.one.one.one"),
    GOOGLE("Google Public DNS", "8.8.8.8", "dns.google"),
    QUAD9("Quad9 (Malware Block)", "9.9.9.9", "dns.quad9.net"),
    ADGUARD("AdGuard (Ad Blocking)", "94.140.14.14", "dns.adguard.com")
}

data class AppSettings(
    val refreshRate: RefreshRateOption = RefreshRateOption.NORMAL,
    val geigerAudioEnabled: Boolean = false,
    val hapticThresholdDb: Float = 13f,
    val noiseFloorDbm: Int = -95,
    val speedUnit: SpeedUnit = SpeedUnit.MBPS,
    val dataSaverMode: Boolean = false,
    val pingSampleCount: Int = 4,
    val preferredDns: DnsPreset = DnsPreset.CLOUDFLARE,
    val autoSocketClear: Boolean = true
)
