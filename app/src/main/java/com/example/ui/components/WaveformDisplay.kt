package com.example.ui.components

import androidx.compose.animation.core.FastOutSlowInEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.unit.dp
import com.example.ui.theme.BibleLeatherBorder
import com.example.ui.theme.GoldBorder
import com.example.ui.theme.GoldFoil
import com.example.ui.theme.GoldFoilBright
import com.example.ui.theme.RecordingRed

@Composable
fun LiveRecordingWaveform(
    amplitudes: List<Float>,
    isRecording: Boolean,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.7f,
        targetValue = 1.0f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "waveform_pulse"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(72.dp)
    ) {
        val barCount = amplitudes.size.coerceAtLeast(20)
        val spacing = 4.dp.toPx()
        val totalSpacing = spacing * (barCount - 1)
        val barWidth = ((size.width - totalSpacing) / barCount).coerceAtLeast(3f)
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val amp = amplitudes.getOrElse(i) { 0.1f }
            val barHeight = (size.height * amp * (if (isRecording) pulseAlpha else 0.5f))
                .coerceIn(8f, size.height)
            val x = i * (barWidth + spacing)
            val y = centerY - (barHeight / 2f)

            val brush = if (isRecording) {
                Brush.verticalGradient(
                    colors = listOf(
                        GoldFoilBright,
                        RecordingRed
                    ),
                    startY = y,
                    endY = y + barHeight
                )
            } else {
                Brush.verticalGradient(
                    colors = listOf(GoldBorder, BibleLeatherBorder)
                )
            }

            drawRoundRect(
                brush = brush,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}

@Composable
fun PlaybackWaveformPreview(
    progress: Float, // 0.0f to 1.0f
    modifier: Modifier = Modifier,
    barCount: Int = 36
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(44.dp)
    ) {
        val spacing = 3.dp.toPx()
        val totalSpacing = spacing * (barCount - 1)
        val barWidth = ((size.width - totalSpacing) / barCount).coerceAtLeast(2f)
        val centerY = size.height / 2f

        for (i in 0 until barCount) {
            val factor = kotlin.math.sin(i * 0.45).toFloat() * 0.35f +
                kotlin.math.cos(i * 0.9).toFloat() * 0.25f + 0.5f
            val barHeight = (size.height * factor.coerceIn(0.15f, 0.95f))
            val x = i * (barWidth + spacing)
            val y = centerY - (barHeight / 2f)

            val isPlayed = (i.toFloat() / barCount.toFloat()) <= progress

            val barColor = if (isPlayed) {
                GoldFoil
            } else {
                BibleLeatherBorder
            }

            drawRoundRect(
                color = barColor,
                topLeft = Offset(x, y),
                size = Size(barWidth, barHeight),
                cornerRadius = CornerRadius(barWidth / 2f, barWidth / 2f)
            )
        }
    }
}
