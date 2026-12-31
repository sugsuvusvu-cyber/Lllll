package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VisualizerMode
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun NeonVisualizer(
    mode: VisualizerMode,
    onModeSelected: (VisualizerMode) -> Unit,
    spectrumData: FloatArray,
    waveData: FloatArray,
    beatEnergy: Float,
    primaryColor: Color = NeonCyan,
    secondaryColor: Color = NeonMagenta,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0x16FFFFFF),
                        Color(0x08FFFFFF)
                    )
                )
            )
            .border(
                width = 1.dp,
                color = Color(0x22FFFFFF),
                shape = RoundedCornerShape(25.dp)
            )
            .padding(14.dp)
            .testTag("neon_visualizer_panel")
    ) {
        // Visualizer Canvas Display
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(130.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0x55030309))
                .border(
                    width = 1.dp,
                    color = Color(0x1AFFFFFF),
                    shape = RoundedCornerShape(18.dp)
                )
                .padding(8.dp)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val w = size.width
                val h = size.height

                when (mode) {
                    VisualizerMode.BARS -> {
                        val barCount = 28
                        val spacing = 4.dp.toPx()
                        val barWidth = (w - (spacing * (barCount - 1))) / barCount

                        for (i in 0 until barCount) {
                            val dataIdx = (i * spectrumData.size) / barCount
                            val rawAmp = spectrumData.getOrElse(dataIdx) { 0.1f }
                            val barHeight = (rawAmp * h * 0.9f).coerceIn(4.dp.toPx(), h)
                            val left = i * (barWidth + spacing)
                            val top = h - barHeight

                            // Gradient Bar
                            drawRoundRect(
                                brush = Brush.verticalGradient(
                                    colors = listOf(
                                        secondaryColor,
                                        primaryColor
                                    ),
                                    startY = top,
                                    endY = h
                                ),
                                topLeft = Offset(left, top),
                                size = Size(barWidth, barHeight),
                                cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                            )

                            // Peak Cap Dot
                            drawCircle(
                                color = Color.White,
                                radius = 1.5.dp.toPx(),
                                center = Offset(left + barWidth / 2f, top)
                            )
                        }
                    }

                    VisualizerMode.WAVE -> {
                        val path = Path()
                        val glowPath = Path()
                        val points = waveData.size
                        val stepX = w / (points - 1).coerceAtLeast(1)
                        val midY = h / 2f

                        for (i in 0 until points) {
                            val amp = waveData.getOrElse(i) { 0f }
                            val x = i * stepX
                            val y = midY + (amp * midY * 0.85f)
                            if (i == 0) {
                                path.moveTo(x, y)
                                glowPath.moveTo(x, y)
                            } else {
                                path.lineTo(x, y)
                                glowPath.lineTo(x, y)
                            }
                        }

                        // Wide Glow Wave
                        drawPath(
                            path = glowPath,
                            brush = Brush.horizontalGradient(
                                colors = listOf(primaryColor, secondaryColor, primaryColor)
                            ),
                            style = Stroke(width = 6.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round),
                            alpha = 0.35f
                        )

                        // Sharp Center Wave
                        drawPath(
                            path = path,
                            color = Color.White,
                            style = Stroke(width = 2.dp.toPx(), cap = androidx.compose.ui.graphics.StrokeCap.Round)
                        )

                        // Floating center pulse
                        drawCircle(
                            color = primaryColor.copy(alpha = 0.6f),
                            radius = 6.dp.toPx() + (beatEnergy * 6.dp.toPx()),
                            center = Offset(w / 2f, midY)
                        )
                    }

                    VisualizerMode.CIRCLE -> {
                        val centerX = w / 2f
                        val centerY = h / 2f
                        val baseRadius = 26.dp.toPx() + (beatEnergy * 8.dp.toPx())
                        val numRays = 32

                        // Central Neon Ring
                        drawCircle(
                            brush = Brush.radialGradient(
                                colors = listOf(primaryColor.copy(alpha = 0.4f), Color.Transparent),
                                center = Offset(centerX, centerY),
                                radius = baseRadius * 1.5f
                            ),
                            center = Offset(centerX, centerY),
                            radius = baseRadius * 1.5f
                        )
                        drawCircle(
                            color = primaryColor,
                            center = Offset(centerX, centerY),
                            radius = baseRadius,
                            style = Stroke(width = 2.dp.toPx())
                        )

                        // Radial frequency spokes
                        for (i in 0 until numRays) {
                            val angle = (i.toFloat() / numRays) * (2 * PI.toFloat())
                            val specIdx = (i * spectrumData.size) / numRays
                            val amp = spectrumData.getOrElse(specIdx) { 0.1f }
                            val rayLen = 8.dp.toPx() + (amp * 28.dp.toPx())

                            val startX = centerX + cos(angle) * baseRadius
                            val startY = centerY + sin(angle) * baseRadius
                            val endX = centerX + cos(angle) * (baseRadius + rayLen)
                            val endY = centerY + sin(angle) * (baseRadius + rayLen)

                            drawLine(
                                brush = Brush.linearGradient(
                                    colors = listOf(primaryColor, secondaryColor),
                                    start = Offset(startX, startY),
                                    end = Offset(endX, endY)
                                ),
                                start = Offset(startX, startY),
                                end = Offset(endX, endY),
                                strokeWidth = 2.5.dp.toPx(),
                                cap = androidx.compose.ui.graphics.StrokeCap.Round
                            )
                        }
                    }

                    VisualizerMode.LIQUID -> {
                        val path1 = Path()
                        val path2 = Path()
                        val midY = h * 0.55f

                        path1.moveTo(0f, h)
                        path2.moveTo(0f, h)

                        val steps = 30
                        val stepX = w / steps

                        for (i in 0..steps) {
                            val x = i * stepX
                            val idx = (i * spectrumData.size) / (steps + 1)
                            val amp = spectrumData.getOrElse(idx) { 0.1f }

                            val wave1Y = midY - (sin(i * 0.4f + beatEnergy * 2f) * 16.dp.toPx()) - (amp * 20.dp.toPx())
                            val wave2Y = midY + 8.dp.toPx() - (cos(i * 0.35f - beatEnergy * 2f) * 14.dp.toPx()) - (amp * 16.dp.toPx())

                            if (i == 0) {
                                path1.lineTo(0f, wave1Y)
                                path2.lineTo(0f, wave2Y)
                            } else {
                                path1.lineTo(x, wave1Y)
                                path2.lineTo(x, wave2Y)
                            }
                        }

                        path1.lineTo(w, h)
                        path1.close()
                        path2.lineTo(w, h)
                        path2.close()

                        // Layer 1: Purple Liquid
                        drawPath(
                            path = path2,
                            brush = Brush.verticalGradient(
                                colors = listOf(NeonPurple.copy(alpha = 0.5f), NeonPurple.copy(alpha = 0.1f)),
                                startY = 0f,
                                endY = h
                            ),
                            style = Fill
                        )

                        // Layer 2: Cyan Fluid
                        drawPath(
                            path = path1,
                            brush = Brush.verticalGradient(
                                colors = listOf(primaryColor.copy(alpha = 0.7f), secondaryColor.copy(alpha = 0.15f)),
                                startY = 0f,
                                endY = h
                            ),
                            style = Fill
                        )
                    }
                }
            }
        }

        Spacer(modifier = Modifier.height(10.dp))

        // Mode Switcher Tabs
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            VisualizerMode.values().forEach { modeOption ->
                val isSelected = mode == modeOption
                val animBorderColor by animateColorAsState(
                    targetValue = if (isSelected) primaryColor else Color(0x22FFFFFF),
                    label = "tab_border"
                )
                val animTextColor by animateColorAsState(
                    targetValue = if (isSelected) Color.White else Color(0xFF888899),
                    label = "tab_text"
                )

                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(30.dp))
                        .background(
                            if (isSelected) primaryColor.copy(alpha = 0.15f) else Color(0x0DFFFFFF)
                        )
                        .border(
                            width = 1.dp,
                            color = animBorderColor,
                            shape = RoundedCornerShape(30.dp)
                        )
                        .clickable { onModeSelected(modeOption) }
                        .padding(vertical = 8.dp)
                        .testTag("vis_tab_${modeOption.name.lowercase()}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = modeOption.label,
                        color = animTextColor,
                        fontSize = 11.sp,
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                        fontFamily = FontFamily.Monospace,
                        letterSpacing = 1.sp
                    )
                }
            }
        }
    }
}
