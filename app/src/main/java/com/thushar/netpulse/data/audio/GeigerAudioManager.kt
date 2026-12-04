package com.thushar.netpulse.data.audio

import android.media.AudioManager
import android.media.ToneGenerator
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch

class GeigerAudioManager {

    private var toneGenerator: ToneGenerator? = null
    private var geigerJob: Job? = null
    private val scope = CoroutineScope(Dispatchers.Default)

    init {
        try {
            toneGenerator = ToneGenerator(AudioManager.STREAM_MUSIC, 60)
        } catch (_: Exception) {
            toneGenerator = null
        }
    }

    fun start(enabled: Boolean, currentSnrSupplier: () -> Float?) {
        stop()
        if (!enabled) return

        geigerJob = scope.launch {
            while (isActive) {
                val snr = currentSnrSupplier() ?: 0f
                // Scale interval based on SNR: higher SNR = faster ticks
                val intervalMs = when {
                    snr >= 15f -> 120L
                    snr >= 10f -> 250L
                    snr >= 5f -> 450L
                    snr >= 0f -> 700L
                    else -> 1000L
                }

                playClick()
                delay(intervalMs)
            }
        }
    }

    private fun playClick() {
        try {
            toneGenerator?.startTone(ToneGenerator.TONE_PROP_BEEP, 30)
        } catch (_: Exception) {}
    }

    fun stop() {
        geigerJob?.cancel()
        geigerJob = null
    }

    fun release() {
        stop()
        try {
            toneGenerator?.release()
            toneGenerator = null
        } catch (_: Exception) {}
    }
}
