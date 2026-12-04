package com.thushar.netpulse.data.model

data class DnsBenchmark(
    val name: String,
    val ip: String,
    val latencyMs: Long,
    val isFastest: Boolean = false
)

enum class BoosterStepState {
    PENDING,
    IN_PROGRESS,
    DONE
}

data class BoosterStep(
    val title: String,
    val description: String,
    val state: BoosterStepState = BoosterStepState.PENDING
)

data class BoosterState(
    val isOptimizing: Boolean = false,
    val progress: Float = 0f,
    val steps: List<BoosterStep> = emptyList(),
    val dnsList: List<DnsBenchmark> = emptyList(),
    val recommendedDns: DnsBenchmark? = null,
    val completionSummary: String? = null
)
