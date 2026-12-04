package com.thushar.netpulse.data.booster

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.provider.Settings
import android.widget.Toast

object JammerEvadeHelper {

    /**
     * Opens the native Android hidden Radio Info menu (where users can force 'NR only'
     * or 'LTE only' to bypass 4G LTE/2G jamming).
     * Specifically tuned with multiple intents for Xiaomi / HyperOS / MIUI devices.
     */
    fun openRadioEngineeringMenu(context: Context) {
        val candidates = listOf(
            Pair("com.android.settings", "com.android.settings.RadioInfo"),
            Pair("com.android.settings", "com.android.settings.Settings\$TestingSettingsActivity"),
            Pair("com.android.settings", "com.android.settings.TestingSettings"),
            Pair("com.android.phone", "com.android.phone.settings.RadioInfo")
        )

        for ((pkg, cls) in candidates) {
            try {
                val intent = Intent(Intent.ACTION_MAIN).apply {
                    setClassName(pkg, cls)
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {}
        }

        // Try direct dialer launch with secret code *#*#4636#*#*
        try {
            val dialIntent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:" + Uri.encode("*#*#4636#*#*"))).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(dialIntent)
            Toast.makeText(
                context,
                "Dial *#*#4636#*#* -> Phone Info -> Set 'NR only' to bypass jammer!",
                Toast.LENGTH_LONG
            ).show()
            return
        } catch (_: Exception) {}

        // Fallback: Copy code to clipboard & open Network Settings
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            val clip = ClipData.newPlainText("Radio Code", "*#*#4636#*#*")
            clipboard?.setPrimaryClip(clip)

            Toast.makeText(
                context,
                "Code *#*#4636#*#* copied! Open dialer and paste to enter Phone Info.",
                Toast.LENGTH_LONG
            ).show()

            val netIntent = Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(netIntent)
        } catch (e: Exception) {
            Toast.makeText(context, "Dial *#*#4636#*#* in Phone app to force 5G NR.", Toast.LENGTH_LONG).show()
        }
    }

    /**
     * Binds app sockets strictly to Wi-Fi, completely bypassing jammed cellular radio interface.
     */
    fun forceBindProcessToWifi(context: Context): Boolean {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager ?: return false
        val wifiNetwork = cm.allNetworks.firstOrNull { network ->
            val caps = cm.getNetworkCapabilities(network)
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true
        }

        return if (wifiNetwork != null) {
            cm.bindProcessToNetwork(wifiNetwork)
            true
        } else {
            false
        }
    }

    /**
     * Restores default Android system network routing.
     */
    fun releaseNetworkBinding(context: Context) {
        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        cm?.bindProcessToNetwork(null)
    }

    /**
     * Opens Wi-Fi settings so user can switch from jammed 2.4 GHz to 5 GHz.
     */
    fun openWifiSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_WIFI_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            Toast.makeText(context, "Please open Settings -> Wi-Fi manually", Toast.LENGTH_SHORT).show()
        }
    }

    /**
     * Opens Mobile Network settings to configure VoWiFi (Wi-Fi Calling).
     */
    fun openVoWifiSettings(context: Context) {
        try {
            val intent = Intent(Settings.ACTION_NETWORK_OPERATOR_SETTINGS).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            try {
                val intent = Intent(Settings.ACTION_WIRELESS_SETTINGS).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
            } catch (_: Exception) {}
        }
    }

    /**
     * Opens Mobile Hotspot Tethering settings so user can configure 5 GHz AP Band.
     */
    fun openHotspotSettings(context: Context) {
        val actions = listOf(
            "android.settings.TETHER_SETTINGS",
            Settings.ACTION_WIRELESS_SETTINGS
        )
        for (action in actions) {
            try {
                val intent = Intent(action).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK
                }
                context.startActivity(intent)
                return
            } catch (_: Exception) {}
        }
    }
}
