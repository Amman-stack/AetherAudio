package com.aetheraudio.player.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetheraudio.player.ui.theme.AmberGold
import com.aetheraudio.player.ui.theme.IceBlue
import com.aetheraudio.player.ui.theme.TextMuted
import com.aetheraudio.player.ui.theme.TextSecondary

@Composable
fun EqCurveVisualizer(
    bandLevels: List<Float>, // 10 bands (-12f to +12f)
    onBandLevelChange: (Int, Float) -> Unit,
    modifier: Modifier = Modifier,
    isBypassed: Boolean = false
) {
    val labels = remember {
        listOf("32Hz", "64", "125", "250", "500", "1k", "2k", "4k", "8k", "16kHz")
    }

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(bandLevels, isBypassed) {
                        if (!isBypassed) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                val x = change.position.x
                                val y = change.position.y
                                val numBands = bandLevels.size
                                val stepX = size.width / (numBands + 1)
                                val bandIdx = ((x - stepX / 2f) / stepX).toInt().coerceIn(0, numBands - 1)

                                val centerY = size.height / 2f
                                val maxDeltaY = size.height * 0.42f
                                val normalizedDb = -((y - centerY) / maxDeltaY) * 12f
                                onBandLevelChange(bandIdx, normalizedDb.coerceIn(-12f, 12f))
                            }
                        }
                    }
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val centerY = canvasHeight / 2f
                val maxDeltaY = canvasHeight * 0.42f
                val numBands = bandLevels.size
                val stepX = canvasWidth / (numBands + 1)

                // Background horizontal center line (0 dB)
                drawLine(
                    color = Color(0x334E5D6C),
                    start = Offset(0f, centerY),
                    end = Offset(canvasWidth, centerY),
                    strokeWidth = 1.dp.toPx()
                )

                // Background top/bottom boundary lines (±12 dB)
                drawLine(
                    color = Color(0x1A4E5D6C),
                    start = Offset(0f, centerY - maxDeltaY),
                    end = Offset(canvasWidth, centerY - maxDeltaY),
                    strokeWidth = 1.dp.toPx()
                )
                drawLine(
                    color = Color(0x1A4E5D6C),
                    start = Offset(0f, centerY + maxDeltaY),
                    end = Offset(canvasWidth, centerY + maxDeltaY),
                    strokeWidth = 1.dp.toPx()
                )

                val points = mutableListOf<Offset>()

                for (i in 0 until numBands) {
                    val px = stepX * (i + 1)
                    val db = if (isBypassed) 0f else bandLevels.getOrElse(i) { 0f }
                    val py = centerY - (db / 12f) * maxDeltaY
                    points.add(Offset(px, py))

                    // Vertical grid line behind each band
                    drawLine(
                        color = Color(0x223B4754),
                        start = Offset(px, centerY - maxDeltaY),
                        end = Offset(px, centerY + maxDeltaY),
                        strokeWidth = 1.dp.toPx()
                    )
                }

                // Construct smooth Cubic Bezier path across the points
                val curvePath = Path()
                if (points.isNotEmpty()) {
                    curvePath.moveTo(0f, points.first().y)
                    curvePath.lineTo(points.first().x, points.first().y)

                    for (i in 0 until points.size - 1) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val controlX = (p0.x + p1.x) / 2f
                        curvePath.cubicTo(
                            controlX, p0.y,
                            controlX, p1.y,
                            p1.x, p1.y
                        )
                    }
                    curvePath.lineTo(canvasWidth, points.last().y)
                }

                // Draw curve stroke with warm amber / ice blue gradient
                val strokeColor = if (isBypassed) Color(0xFF6B7280) else AmberGold
                val strokeBrush = Brush.horizontalGradient(
                    colors = if (isBypassed) {
                        listOf(Color(0xFF555D66), Color(0xFF555D66))
                    } else {
                        listOf(AmberGold, IceBlue)
                    }
                )

                drawPath(
                    path = curvePath,
                    brush = strokeBrush,
                    style = Stroke(width = 2.5.dp.toPx(), cap = StrokeCap.Round)
                )

                // Draw points / control knobs
                for ((index, point) in points.withIndex()) {
                    val ptColor = if (isBypassed) {
                        Color(0xFF7A838F)
                    } else {
                        if (index < 5) AmberGold else IceBlue
                    }

                    // Outer halo
                    drawCircle(
                        color = ptColor.copy(alpha = 0.25f),
                        radius = 8.dp.toPx(),
                        center = point
                    )
                    // Inner solid knob
                    drawCircle(
                        color = ptColor,
                        radius = 3.5.dp.toPx(),
                        center = point
                    )
                }
            }
        }

        // Frequency Labels
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 4.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            labels.forEach { label ->
                Text(
                    text = label,
                    color = TextMuted,
                    fontSize = 10.sp
                )
            }
        }
    }
}
