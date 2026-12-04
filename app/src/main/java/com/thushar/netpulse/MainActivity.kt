package com.thushar.netpulse

import android.Manifest
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thushar.netpulse.data.audio.GeigerAudioManager
import com.thushar.netpulse.data.booster.CrowdTurboEngine
import com.thushar.netpulse.data.booster.NetworkBooster
import com.thushar.netpulse.data.settings.SettingsManager
import com.thushar.netpulse.data.speedtest.SpeedTestEngine
import com.thushar.netpulse.data.telephony.SignalTracker
import com.thushar.netpulse.ui.screens.*
import com.thushar.netpulse.ui.theme.*
import kotlinx.coroutines.launch

enum class AppTab(val title: String, val icon: ImageVector) {
    HOME("Home", Icons.Default.Home),
    RADAR("SNR Radar", Icons.Default.Radar),
    SPEED_TEST("Speed", Icons.Default.Speed),
    BOOSTER("Booster", Icons.Default.Bolt),
    SETTINGS("Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {

    private lateinit var settingsManager: SettingsManager
    private lateinit var signalTracker: SignalTracker
    private lateinit var speedTestEngine: SpeedTestEngine
    private lateinit var networkBooster: NetworkBooster
    private lateinit var crowdTurboEngine: CrowdTurboEngine
    private lateinit var geigerAudioManager: GeigerAudioManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        settingsManager = SettingsManager(this)
        signalTracker = SignalTracker(this)
        speedTestEngine = SpeedTestEngine()
        networkBooster = NetworkBooster(this)
        crowdTurboEngine = CrowdTurboEngine()
        geigerAudioManager = GeigerAudioManager()

        // Apply initial noise floor calibration
        signalTracker.updateNoiseFloor(settingsManager.settings.value.noiseFloorDbm)

        setContent {
            NetPulseTheme {
                var showSplash by remember { mutableStateOf(true) }
                var currentTab by remember { mutableStateOf(AppTab.HOME) }
                var sessionPeakSnr by remember { mutableStateOf<Float?>(null) }
                val scope = rememberCoroutineScope()

                // State Collections
                val settings by settingsManager.settings.collectAsState()
                val metrics by signalTracker.metrics.collectAsState()
                val speedTestState by speedTestEngine.state.collectAsState()
                val boosterState by networkBooster.boosterState.collectAsState()
                val crowdState by crowdTurboEngine.state.collectAsState()

                // Continuously evaluate crowd congestion from incoming RF metrics
                LaunchedEffect(metrics) {
                    crowdTurboEngine.updateCongestionFromMetrics(metrics)
                }

                // Synchronize dynamic noise floor and sampling rate
                LaunchedEffect(settings.noiseFloorDbm) {
                    signalTracker.updateNoiseFloor(settings.noiseFloorDbm)
                }

                // Geiger-counter sound management
                LaunchedEffect(currentTab, settings.geigerAudioEnabled) {
                    if (currentTab == AppTab.RADAR && settings.geigerAudioEnabled) {
                        geigerAudioManager.start(true) { signalTracker.metrics.value.snrDb }
                    } else {
                        geigerAudioManager.stop()
                    }
                }

                // Runtime Permissions Launcher
                val permissionLauncher = rememberLauncherForActivityResult(
                    contract = ActivityResultContracts.RequestMultiplePermissions()
                ) {
                    signalTracker.sampleCurrentNetwork()
                }

                LaunchedEffect(Unit) {
                    permissionLauncher.launch(
                        arrayOf(
                            Manifest.permission.ACCESS_FINE_LOCATION,
                            Manifest.permission.ACCESS_COARSE_LOCATION,
                            Manifest.permission.READ_PHONE_STATE
                        )
                    )
                    signalTracker.startTracking(intervalMs = settings.refreshRate.intervalMs)
                }

                if (showSplash) {
                    SplashScreen(
                        onSplashFinished = { showSplash = false }
                    )
                } else {
                    Scaffold(
                        bottomBar = {
                            NavigationBar(
                                containerColor = DarkSurface,
                                tonalElevation = 8.dp
                            ) {
                                AppTab.entries.forEach { tab ->
                                    NavigationBarItem(
                                        selected = currentTab == tab,
                                        onClick = { currentTab = tab },
                                        icon = {
                                            Icon(
                                                imageVector = tab.icon,
                                                contentDescription = tab.title,
                                                tint = if (currentTab == tab) NeonCyan else TextMuted
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = tab.title,
                                                fontSize = 10.sp,
                                                color = if (currentTab == tab) NeonCyan else TextMuted
                                            )
                                        },
                                        colors = NavigationBarItemDefaults.colors(
                                            indicatorColor = NeonCyan.copy(alpha = 0.15f)
                                        )
                                    )
                                }
                            }
                        }
                    ) { innerPadding ->
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(DarkBackground)
                                .padding(innerPadding)
                        ) {
                            when (currentTab) {
                                AppTab.HOME -> HomeScreen(
                                    metrics = metrics,
                                    crowdState = crowdState,
                                    onNavigateToRadar = { currentTab = AppTab.RADAR },
                                    onNavigateToSpeedTest = { currentTab = AppTab.SPEED_TEST },
                                    onNavigateToBooster = { currentTab = AppTab.BOOSTER },
                                    onNavigateToSettings = { currentTab = AppTab.SETTINGS }
                                )
                                AppTab.RADAR -> SignalRadarScreen(
                                    metrics = metrics,
                                    hapticThresholdDb = settings.hapticThresholdDb,
                                    peakSnrFound = sessionPeakSnr,
                                    onPeakSnrUpdated = { newPeak -> sessionPeakSnr = newPeak }
                                )
                                AppTab.SPEED_TEST -> SpeedTestScreen(
                                    state = speedTestState,
                                    speedUnit = settings.speedUnit,
                                    onStartTest = {
                                        scope.launch {
                                            speedTestEngine.startSpeedTest(
                                                dataSaverMode = settings.dataSaverMode,
                                                pingSampleCount = settings.pingSampleCount
                                            )
                                        }
                                    }
                                )
                                AppTab.BOOSTER -> BoosterScreen(
                                    state = boosterState,
                                    crowdState = crowdState,
                                    metrics = metrics,
                                    onRunBooster = {
                                        scope.launch { networkBooster.runOptimization() }
                                    },
                                    onActivateCrowdTurbo = {
                                        scope.launch { crowdTurboEngine.activateCrowdTurbo() }
                                    },
                                    onDeactivateCrowdTurbo = {
                                        crowdTurboEngine.deactivateCrowdTurbo()
                                    },
                                    onOpenSettings = {
                                        networkBooster.openPrivateDnsSettings()
                                    },
                                    onNavigateToRadar = {
                                        currentTab = AppTab.RADAR
                                    }
                                )
                                AppTab.SETTINGS -> SettingsScreen(
                                    settingsManager = settingsManager,
                                    currentMetrics = metrics,
                                    peakSnr = sessionPeakSnr,
                                    onResetPeakSnr = { sessionPeakSnr = null }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    override fun onResume() {
        super.onResume()
        if (::signalTracker.isInitialized && ::settingsManager.isInitialized) {
            signalTracker.startTracking(intervalMs = settingsManager.settings.value.refreshRate.intervalMs)
        }
    }

    override fun onPause() {
        super.onPause()
        // Do not stop signal tracker: continue continuous live scanning in background!
        if (::geigerAudioManager.isInitialized) {
            geigerAudioManager.stop()
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        if (::signalTracker.isInitialized) {
            signalTracker.release()
        }
        if (::geigerAudioManager.isInitialized) {
            geigerAudioManager.release()
        }
        if (::crowdTurboEngine.isInitialized) {
            crowdTurboEngine.deactivateCrowdTurbo()
        }
    }
}
