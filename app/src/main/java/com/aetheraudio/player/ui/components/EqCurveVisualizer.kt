package com.aetheraudio.player.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.aetheraudio.player.ui.theme.AmberGold
import com.aetheraudio.player.ui.theme.GlassBorderSubtle
import com.aetheraudio.player.ui.theme.IceBlue
import com.aetheraudio.player.ui.theme.TextMuted
import kotlin.math.abs

@Composable
fun EqCurveVisualizer(
    bandLevels: List<Float>, // 10 bands (-12f to +12f)
    onBandPreview: (Int, Float) -> Unit,
    onBandsCommit: (List<Float>) -> Unit,
    modifier: Modifier = Modifier,
    isBypassed: Boolean = false
) {
    val labels = remember {
        listOf("32Hz", "64", "125", "250", "500", "1k", "2k", "4k", "8k", "16kHz")
    }
    val fullFreqLabels = remember {
        listOf("32 Hz", "64 Hz", "125 Hz", "250 Hz", "500 Hz", "1 kHz", "2 kHz", "4 kHz", "8 kHz", "16 kHz")
    }

    val haptics = LocalHapticFeedback.current
    var isDragging by remember { mutableStateOf(false) }
    var activeBandIndex by remember { mutableIntStateOf(-1) }

    // Local butter-smooth state decoupled from DataStore roundtrips while dragging
    val localBands = remember {
        mutableStateListOf<Float>().apply {
            addAll(if (bandLevels.size == 10) bandLevels else List(10) { 0f })
        }
    }

    // Sync from ViewModel only when user is NOT actively dragging
    LaunchedEffect(bandLevels) {
        if (!isDragging && bandLevels.size == 10) {
            for (i in 0 until 10) {
                localBands[i] = bandLevels[i]
            }
        }
    }

    // Smooth animated display levels when switching presets (instant when dragging)
    val animatedBands = List(10) { idx ->
        val target = if (isBypassed) 0f else localBands.getOrElse(idx) { 0f }
        if (isDragging) {
            target
        } else {
            val anim by animateFloatAsState(
                targetValue = target,
                animationSpec = spring(
                    dampingRatio = Spring.DampingRatioNoBouncy,
                    stiffness = Spring.StiffnessMediumLow
                ),
                label = "eqBand$idx"
            )
            anim
        }
    }

    val latestOnPreview by rememberUpdatedState(onBandPreview)
    val latestOnCommit by rememberUpdatedState(onBandsCommit)

    Column(modifier = modifier.fillMaxWidth()) {
        // Active band floating readout badge (iPhone-style live feedback)
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(26.dp),
            contentAlignment = Alignment.Center
        ) {
            androidx.compose.animation.AnimatedVisibility(
                visible = activeBandIndex in 0..9 && !isBypassed,
                enter = fadeIn(),
                exit = fadeOut()
            ) {
                val safeIdx = activeBandIndex.coerceIn(0, 9)
                val dbVal = localBands.getOrElse(safeIdx) { 0f }
                val sign = if (dbVal > 0.05f) "+" else ""
                Box(
                    modifier = Modifier
                        .clip(CircleShape)
                        .background(Color(0x99241E15), CircleShape)
                        .border(0.8.dp, AmberGold.copy(alpha = 0.45f), CircleShape)
                        .padding(horizontal = 12.dp, vertical = 3.dp)
                ) {
                    Text(
                        text = "${fullFreqLabels[safeIdx]}  •  $sign%.1f dB".format(dbVal),
                        color = AmberGold,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(4.dp))

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(150.dp)
        ) {
            Canvas(
                modifier = Modifier
                    .matchParentSize()
                    .pointerInput(isBypassed) {
                        if (isBypassed) return@pointerInput
                        awaitEachGesture {
                            val down = awaitFirstDown(requireUnconsumed = false)
                            down.consume()

                            val numBands = 10
                            val stepX = size.width.toFloat() / (numBands + 1)
                            val centerY = size.height / 2f
                            val maxDeltaY = size.height * 0.40f

                            fun computeBandAndDb(pos: Offset): Pair<Int, Float> {
                                val bandIdx = ((pos.x - stepX / 2f) / stepX)
                                    .toInt()
                                    .coerceIn(0, numBands - 1)
                                val rawDb = -((pos.y - centerY) / maxDeltaY) * 12f
                                // Magnetic snap close to 0.0 dB for effortless flat tuning
                                val snappedDb = if (abs(rawDb) < 0.45f) 0f else rawDb.coerceIn(-12f, 12f)
                                return bandIdx to snappedDb
                            }

                            isDragging = true
                            val (initialBand, initialDb) = computeBandAndDb(down.position)
                            activeBandIndex = initialBand
                            localBands[initialBand] = initialDb
                            latestOnPreview(initialBand, initialDb)
                            haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)

                            var prevBand = initialBand
                            var prevZero = initialDb == 0f

                            while (true) {
                                val event = awaitPointerEvent()
                                val change = event.changes.firstOrNull { it.id == down.id }
                                    ?: event.changes.firstOrNull()
                                    ?: break

                                if (!change.pressed) {
                                    change.consume()
                                    break
                                }
                                change.consume()

                                val (bandIdx, dbVal) = computeBandAndDb(change.position)
                                if (bandIdx != prevBand || (dbVal == 0f && !prevZero)) {
                                    haptics.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                                }
                                prevBand = bandIdx
                                prevZero = dbVal == 0f

                                activeBandIndex = bandIdx
                                localBands[bandIdx] = dbVal
                                latestOnPreview(bandIdx, dbVal)
                            }

                            isDragging = false
                            activeBandIndex = -1
                            latestOnCommit(localBands.toList())
                        }
                    }
            ) {
                val canvasWidth = size.width
                val canvasHeight = size.height
                val centerY = canvasHeight / 2f
                val maxDeltaY = canvasHeight * 0.40f
                val numBands = 10
                val stepX = canvasWidth / (numBands + 1)

                // Horizontal reference grid (+12, +6, 0, -6, -12 dB)
                listOf(-1f, -0.5f, 0f, 0.5f, 1f).forEach { ratio ->
                    val y = centerY + ratio * maxDeltaY
                    drawLine(
                        color = if (ratio == 0f) Color(0x4D64748B) else Color(0x1E4E5D6C),
                        start = Offset(0f, y),
                        end = Offset(canvasWidth, y),
                        strokeWidth = if (ratio == 0f) 1.2.dp.toPx() else 0.8.dp.toPx()
                    )
                }

                val points = ArrayList<Offset>(numBands)
                for (i in 0 until numBands) {
                    val px = stepX * (i + 1)
                    val db = animatedBands[i]
                    val py = centerY - (db / 12f) * maxDeltaY
                    points.add(Offset(px, py))

                    val isBandActive = activeBandIndex == i
                    drawLine(
                        color = if (isBandActive) AmberGold.copy(alpha = 0.55f) else Color(0x283B4754),
                        start = Offset(px, centerY - maxDeltaY),
                        end = Offset(px, centerY + maxDeltaY),
                        strokeWidth = if (isBandActive) 1.6.dp.toPx() else 1.dp.toPx()
                    )
                }

                // Smooth Cubic Bezier curve + soft translucent area fill
                val curvePath = Path()
                val fillPath = Path()
                if (points.isNotEmpty()) {
                    curvePath.moveTo(0f, points.first().y)
                    curvePath.lineTo(points.first().x, points.first().y)

                    fillPath.moveTo(0f, canvasHeight)
                    fillPath.lineTo(0f, points.first().y)
                    fillPath.lineTo(points.first().x, points.first().y)

                    for (i in 0 until points.size - 1) {
                        val p0 = points[i]
                        val p1 = points[i + 1]
                        val controlX = (p0.x + p1.x) / 2f
                        curvePath.cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
                        fillPath.cubicTo(controlX, p0.y, controlX, p1.y, p1.x, p1.y)
                    }

                    curvePath.lineTo(canvasWidth, points.last().y)
                    fillPath.lineTo(canvasWidth, points.last().y)
                    fillPath.lineTo(canvasWidth, canvasHeight)
                    fillPath.close()
                }

                val fillBrush = Brush.verticalGradient(
                    colors = if (isBypassed) {
                        listOf(Color(0x18555D66), Color.Transparent)
                    } else {
                        listOf(AmberGold.copy(alpha = 0.24f), IceBlue.copy(alpha = 0.08f), Color.Transparent)
                    }
                )
                drawPath(path = fillPath, brush = fillBrush)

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
                    style = Stroke(width = 2.8.dp.toPx(), cap = StrokeCap.Round)
                )

                // Control knobs
                for ((index, point) in points.withIndex()) {
                    val isActive = activeBandIndex == index
                    val ptColor = when {
                        isBypassed -> Color(0xFF7A838F)
                        index < 5 -> AmberGold
                        else -> IceBlue
                    }

                    drawCircle(
                        color = ptColor.copy(alpha = if (isActive) 0.42f else 0.22f),
                        radius = if (isActive) 13.dp.toPx() else 8.dp.toPx(),
                        center = point
                    )
                    drawCircle(
                        color = Color(0xFF0E1218),
                        radius = if (isActive) 6.dp.toPx() else 4.5.dp.toPx(),
                        center = point
                    )
                    drawCircle(
                        color = ptColor,
                        radius = if (isActive) 4.8.dp.toPx() else 3.2.dp.toPx(),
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
            labels.forEachIndexed { index, label ->
                val isSelected = activeBandIndex == index
                Text(
                    text = label,
                    color = if (isSelected) AmberGold else TextMuted,
                    fontSize = 10.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                )
            }
        }
    }
}
