package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.unit.dp
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonDarkBg
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple

@Composable
fun NeonBackground(
    glowIntensity: Float = 1f,
    modifier: Modifier = Modifier,
    content: @Composable () -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "neon_bg")

    val floatAnim1 by infiniteTransition.animateFloat(
        initialValue = -50f,
        targetValue = 80f,
        animationSpec = infiniteRepeatable(
            animation = tween(12000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob1"
    )

    val floatAnim2 by infiniteTransition.animateFloat(
        initialValue = 40f,
        targetValue = -60f,
        animationSpec = infiniteRepeatable(
            animation = tween(15000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "blob2"
    )

    val edgePulse by infiniteTransition.animateFloat(
        initialValue = 0.20f,
        targetValue = 0.45f,
        animationSpec = infiniteRepeatable(
            animation = tween(3000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "edge_pulse"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(NeonDarkBg)
            .drawBehind {
                // Radial Dark Background
                drawRect(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color(0xFF0F0B20),
                            NeonDarkBg
                        ),
                        center = Offset(size.width * 0.5f, size.height * 0.3f),
                        radius = size.width * 0.8f
                    )
                )

                // Neon Blob 1: Cyan Top-Left
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonCyan.copy(alpha = 0.16f * glowIntensity),
                            NeonCyan.copy(alpha = 0.04f * glowIntensity),
                            Color.Transparent
                        ),
                        center = Offset(floatAnim1 * 2f, floatAnim1 * 1.5f),
                        radius = 260.dp.toPx()
                    ),
                    center = Offset(floatAnim1 * 2f, floatAnim1 * 1.5f),
                    radius = 260.dp.toPx()
                )

                // Neon Blob 2: Magenta Bottom-Right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonMagenta.copy(alpha = 0.14f * glowIntensity),
                            NeonMagenta.copy(alpha = 0.03f * glowIntensity),
                            Color.Transparent
                        ),
                        center = Offset(size.width + floatAnim2 * 1.5f, size.height + floatAnim2 * 2f),
                        radius = 280.dp.toPx()
                    ),
                    center = Offset(size.width + floatAnim2 * 1.5f, size.height + floatAnim2 * 2f),
                    radius = 280.dp.toPx()
                )

                // Neon Blob 3: Purple Center-Right
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            NeonPurple.copy(alpha = 0.12f * glowIntensity),
                            Color.Transparent
                        ),
                        center = Offset(size.width * 0.75f - floatAnim1, size.height * 0.45f + floatAnim2),
                        radius = 200.dp.toPx()
                    ),
                    center = Offset(size.width * 0.75f - floatAnim1, size.height * 0.45f + floatAnim2),
                    radius = 200.dp.toPx()
                )
            }
    ) {
        // Glowing Edge Light Border
        Canvas(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp)
        ) {
            val alpha = (edgePulse * glowIntensity).coerceIn(0.1f, 0.8f)
            drawRoundRect(
                brush = Brush.linearGradient(
                    colors = listOf(
                        NeonCyan.copy(alpha = alpha),
                        NeonPurple.copy(alpha = alpha * 0.8f),
                        NeonMagenta.copy(alpha = alpha)
                    )
                ),
                cornerRadius = androidx.compose.ui.geometry.CornerRadius(20.dp.toPx()),
                style = Stroke(width = 1.8.dp.toPx())
            )
        }

        content()
    }
}
