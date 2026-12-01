package com.aetheraudio.player.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetheraudio.player.ui.theme.AmberGold
import com.aetheraudio.player.ui.theme.IceBlue
import com.aetheraudio.player.ui.theme.TextMuted
import com.aetheraudio.player.ui.theme.TextSecondary
import kotlin.math.sin

@Composable
fun WaveformSeekBar(
    currentPositionMs: Long,
    durationMs: Long,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier,
    barCount: Int = 42
) {
    var isDragging by remember { mutableStateOf(false) }
    var dragProgress by remember { mutableFloatStateOf(0f) }

    val actualProgress = if (durationMs > 0) {
        (currentPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val progress = if (isDragging) dragProgress else actualProgress

    // Generate static stylized waveform heights
    val barHeights = remember(barCount) {
        List(barCount) { i ->
            val factor1 = sin(i * 0.28).toFloat()
            val factor2 = sin(i * 0.55).toFloat()
            val factor3 = sin(i * 0.12).toFloat()
            val raw = 0.35f + 0.35f * kotlin.math.abs(factor1 + factor2 * 0.5f + factor3 * 0.3f)
            raw.coerceIn(0.18f, 1.0f)
        }
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .pointerInput(durationMs) {
                    detectTapGestures { offset ->
                        val newProgress = (offset.x / size.width).coerceIn(0f, 1f)
                        onSeekTo((newProgress * durationMs).toLong())
                    }
                }
                .pointerInput(durationMs) {
                    detectDragGestures(
                        onDragStart = { offset ->
                            isDragging = true
                            dragProgress = (offset.x / size.width).coerceIn(0f, 1f)
                        },
                        onDrag = { change, _ ->
                            change.consume()
                            dragProgress = (change.position.x / size.width).coerceIn(0f, 1f)
                        },
                        onDragEnd = {
                            isDragging = false
                            onSeekTo((dragProgress * durationMs).toLong())
                        },
                        onDragCancel = {
                            isDragging = false
                        }
                    )
                }
        ) {
            val totalWidth = size.width
            val canvasHeight = size.height
            val barSpacing = totalWidth / barCount
            val barWidth = barSpacing * 0.42f
            val corner = CornerRadius(barWidth / 2f, barWidth / 2f)

            for (i in 0 until barCount) {
                val barProgress = i.toFloat() / barCount.toFloat()
                val isPlayed = barProgress <= progress

                val heightRatio = barHeights[i]
                val barHeight = canvasHeight * heightRatio
                val top = (canvasHeight - barHeight) / 2f
                val left = i * barSpacing + (barSpacing - barWidth) / 2f

                val barColor = if (isPlayed) {
                    // Transition smoothly from warm amber to ice blue
                    val colorMix = (i.toFloat() / (barCount * progress.coerceAtLeast(0.01f))).coerceIn(0f, 1f)
                    if (colorMix < 0.6f) AmberGold else IceBlue
                } else {
                    Color(0xFF2C323B) // Muted unplayed dark grey
                }

                drawRoundRect(
                    color = barColor,
                    topLeft = Offset(left, top),
                    size = Size(barWidth, barHeight),
                    cornerRadius = corner
                )
            }
        }

        // Timestamps
        val currentMs = if (isDragging) (dragProgress * durationMs).toLong() else currentPositionMs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 4.dp),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = formatDuration(currentMs),
                color = TextSecondary,
                fontSize = 12.sp
            )
            Text(
                text = formatDuration(durationMs),
                color = TextMuted,
                fontSize = 12.sp
            )
        }
    }
}

private fun formatDuration(durationMs: Long): String {
    val totalSec = (durationMs / 1000).coerceAtLeast(0)
    val minutes = totalSec / 60
    val seconds = totalSec % 60
    return "%02d:%02d".format(minutes, seconds)
}
