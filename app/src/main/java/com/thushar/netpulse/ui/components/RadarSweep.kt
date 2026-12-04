package com.thushar.netpulse.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.size
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.thushar.netpulse.ui.theme.NeonCyan
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun RadarSweep(
    isScanning: Boolean,
    radarColor: Color = NeonCyan,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit = {}
) {
    val infiniteTransition = rememberInfiniteTransition(label = "RadarTransition")

    val rotationAngle by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2400, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "RadarSweepAngle"
    )

    val pulseRadiusFactor by infiniteTransition.animateFloat(
        initialValue = 0.3f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1800, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "PulseFactor"
    )

    Box(
        modifier = modifier.size(260.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val center = Offset(size.width / 2f, size.height / 2f)
            val maxRadius = size.minDimension / 2f

            // Concentric Radar Rings
            listOf(0.25f, 0.5f, 0.75f, 1.0f).forEach { fraction ->
                drawCircle(
                    color = Color(0xFF1E283D),
                    radius = maxRadius * fraction,
                    center = center,
                    style = Stroke(width = 1.5.dp.toPx())
                )
            }

            // Crosshairs
            drawLine(
                color = Color(0xFF1A2234),
                start = Offset(center.x, center.y - maxRadius),
                end = Offset(center.x, center.y + maxRadius),
                strokeWidth = 1.dp.toPx()
            )
            drawLine(
                color = Color(0xFF1A2234),
                start = Offset(center.x - maxRadius, center.y),
                end = Offset(center.x + maxRadius, center.y),
                strokeWidth = 1.dp.toPx()
            )

            if (isScanning) {
                // Expanding Pulse Ring
                drawCircle(
                    color = radarColor.copy(alpha = (1f - pulseRadiusFactor).coerceIn(0f, 0.6f)),
                    radius = maxRadius * pulseRadiusFactor,
                    center = center,
                    style = Stroke(width = 2.dp.toPx())
                )

                // Rotating Scanning Beam
                val angleRad = Math.toRadians(rotationAngle.toDouble())
                val beamEnd = Offset(
                    center.x + maxRadius * cos(angleRad).toFloat(),
                    center.y + maxRadius * sin(angleRad).toFloat()
                )

                drawLine(
                    brush = Brush.linearGradient(
                        colors = listOf(Color.Transparent, radarColor.copy(alpha = 0.8f)),
                        start = center,
                        end = beamEnd
                    ),
                    start = center,
                    end = beamEnd,
                    strokeWidth = 3.dp.toPx()
                )
            }
        }

        // Child Content (e.g. Center SNR display)
        content()
    }
}
