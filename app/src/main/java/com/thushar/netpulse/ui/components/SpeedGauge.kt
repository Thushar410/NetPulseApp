package com.thushar.netpulse.ui.components

import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.thushar.netpulse.ui.theme.*
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun ArcGauge(
    currentValue: Float,
    maxValue: Float,
    minValue: Float = 0f,
    unit: String,
    title: String,
    accentColor: Color = NeonCyan,
    modifier: Modifier = Modifier
) {
    val progress = ((currentValue - minValue) / (maxValue - minValue)).coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = progress,
        animationSpec = tween(durationMillis = 200, easing = LinearOutSlowInEasing),
        label = "GaugeSweep"
    )

    Box(
        modifier = modifier
            .size(240.dp)
            .padding(8.dp),
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val strokeWidth = 18.dp.toPx()
            val diameter = size.minDimension - strokeWidth
            val radius = diameter / 2f
            val center = Offset(size.width / 2f, size.height / 2f)

            val startAngle = 135f
            val totalSweep = 270f

            // 1. Background Arc Track
            drawArc(
                color = Color(0xFF1E2638),
                startAngle = startAngle,
                sweepAngle = totalSweep,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 2. Active Gradient Arc
            val gradientBrush = Brush.sweepGradient(
                0.0f to NeonRed,
                0.3f to NeonYellow,
                0.7f to NeonGreen,
                1.0f to NeonCyan
            )

            drawArc(
                brush = gradientBrush,
                startAngle = startAngle,
                sweepAngle = totalSweep * animatedProgress,
                useCenter = false,
                topLeft = Offset(center.x - radius, center.y - radius),
                size = Size(diameter, diameter),
                style = Stroke(width = strokeWidth, cap = StrokeCap.Round)
            )

            // 3. Pointer Tick Dot at the end of progress
            val currentAngleRad = Math.toRadians((startAngle + totalSweep * animatedProgress).toDouble())
            val dotX = center.x + radius * cos(currentAngleRad).toFloat()
            val dotY = center.y + radius * sin(currentAngleRad).toFloat()

            drawCircle(
                color = Color.White,
                radius = 6.dp.toPx(),
                center = Offset(dotX, dotY)
            )
            drawCircle(
                color = accentColor,
                radius = 4.dp.toPx(),
                center = Offset(dotX, dotY)
            )
        }

        // Center Digital Readout
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = title.uppercase(),
                style = MaterialTheme.typography.labelSmall,
                color = TextSecondary,
                letterSpacing = 1.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = if (currentValue >= 0f) String.format(java.util.Locale.US, "%.1f", currentValue) else "--",
                style = MaterialTheme.typography.headlineLarge,
                color = TextPrimary,
                fontWeight = FontWeight.ExtraBold,
                fontSize = 38.sp
            )
            Text(
                text = unit,
                style = MaterialTheme.typography.titleMedium,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
        }
    }
}
