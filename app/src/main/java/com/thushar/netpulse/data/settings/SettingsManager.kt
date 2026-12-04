package com.thushar.netpulse.data.settings

import android.content.Context
import android.content.SharedPreferences
import com.thushar.netpulse.data.model.AppSettings
import com.thushar.netpulse.data.model.DnsPreset
import com.thushar.netpulse.data.model.RefreshRateOption
import com.thushar.netpulse.data.model.SpeedUnit
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class SettingsManager(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences("netpulse_settings", Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    private fun loadSettings(): AppSettings {
        val refreshName = prefs.getString("refresh_rate", RefreshRateOption.NORMAL.name)
        val refreshRate = runCatching { RefreshRateOption.valueOf(refreshName ?: RefreshRateOption.NORMAL.name) }
            .getOrDefault(RefreshRateOption.NORMAL)

        val geigerAudio = prefs.getBoolean("geiger_audio", false)
        val hapticThreshold = prefs.getFloat("haptic_threshold", 13f)
        val noiseFloor = prefs.getInt("noise_floor", -95)

        val unitName = prefs.getString("speed_unit", SpeedUnit.MBPS.name)
        val speedUnit = runCatching { SpeedUnit.valueOf(unitName ?: SpeedUnit.MBPS.name) }
            .getOrDefault(SpeedUnit.MBPS)

        val dataSaver = prefs.getBoolean("data_saver", false)
        val pingCount = prefs.getInt("ping_count", 4)

        val dnsName = prefs.getString("preferred_dns", DnsPreset.CLOUDFLARE.name)
        val preferredDns = runCatching { DnsPreset.valueOf(dnsName ?: DnsPreset.CLOUDFLARE.name) }
            .getOrDefault(DnsPreset.CLOUDFLARE)

        val autoSocketClear = prefs.getBoolean("auto_socket_clear", true)

        return AppSettings(
            refreshRate = refreshRate,
            geigerAudioEnabled = geigerAudio,
            hapticThresholdDb = hapticThreshold,
            noiseFloorDbm = noiseFloor,
            speedUnit = speedUnit,
            dataSaverMode = dataSaver,
            pingSampleCount = pingCount,
            preferredDns = preferredDns,
            autoSocketClear = autoSocketClear
        )
    }

    fun updateRefreshRate(rate: RefreshRateOption) {
        prefs.edit().putString("refresh_rate", rate.name).apply()
        _settings.value = _settings.value.copy(refreshRate = rate)
    }

    fun updateGeigerAudio(enabled: Boolean) {
        prefs.edit().putBoolean("geiger_audio", enabled).apply()
        _settings.value = _settings.value.copy(geigerAudioEnabled = enabled)
    }

    fun updateHapticThreshold(threshold: Float) {
        prefs.edit().putFloat("haptic_threshold", threshold).apply()
        _settings.value = _settings.value.copy(hapticThresholdDb = threshold)
    }

    fun updateNoiseFloor(noiseFloor: Int) {
        prefs.edit().putInt("noise_floor", noiseFloor).apply()
        _settings.value = _settings.value.copy(noiseFloorDbm = noiseFloor)
    }

    fun updateSpeedUnit(unit: SpeedUnit) {
        prefs.edit().putString("speed_unit", unit.name).apply()
        _settings.value = _settings.value.copy(speedUnit = unit)
    }

    fun updateDataSaver(enabled: Boolean) {
        prefs.edit().putBoolean("data_saver", enabled).apply()
        _settings.value = _settings.value.copy(dataSaverMode = enabled)
    }

    fun updatePingSampleCount(count: Int) {
        prefs.edit().putInt("ping_count", count).apply()
        _settings.value = _settings.value.copy(pingSampleCount = count)
    }

    fun updatePreferredDns(dns: DnsPreset) {
        prefs.edit().putString("preferred_dns", dns.name).apply()
        _settings.value = _settings.value.copy(preferredDns = dns)
    }

    fun updateAutoSocketClear(enabled: Boolean) {
        prefs.edit().putBoolean("auto_socket_clear", enabled).apply()
        _settings.value = _settings.value.copy(autoSocketClear = enabled)
    }

    fun resetToDefaults() {
        prefs.edit().clear().apply()
        _settings.value = AppSettings()
    }
}
