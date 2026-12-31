package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RgbLedMode
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/**
 * High-performance animated RGB LED Light Strip with addressable diode beads,
 * dynamic color spectrum animations, and beat-reactive glow.
 */
@Composable
fun RgbLedDeckBorder(
    mode: RgbLedMode,
    speed: Float = 1.0f,
    brightness: Float = 0.9f,
    showBeads: Boolean = true,
    beatEnergy: Float = 0.5f,
    modifier: Modifier = Modifier
) {
    if (mode == RgbLedMode.OFF) return

    val infiniteTransition = rememberInfiniteTransition(label = "rgb_deck_anim")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (3000 / speed.coerceIn(0.2f, 4f)).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "rgb_deck_progress"
    )

    Canvas(
        modifier = modifier
            .fillMaxSize()
            .testTag("rgb_led_deck_border")
    ) {
        val w = size.width
        val h = size.height
        val corner = 28.dp.toPx()
        val baseAlpha = brightness.coerceIn(0.1f, 1f)
        val pulseBoost = if (mode == RgbLedMode.BEAT_STROBE) beatEnergy * 0.5f else 0f
        val effectiveAlpha = (baseAlpha + pulseBoost).coerceIn(0.1f, 1f)

        // Generate animated colors based on mode and progress
        val borderColors = computeRgbColors(mode, animProgress, beatEnergy, effectiveAlpha)

        // 1. Soft Outer Light Spill / Halo
        drawRoundRect(
            brush = Brush.sweepGradient(
                colors = borderColors,
                center = Offset(w / 2f, h / 2f)
            ),
            topLeft = Offset(0f, 0f),
            size = Size(w, h),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = 8.dp.toPx() * (0.8f + beatEnergy * 0.4f)),
            alpha = 0.35f * effectiveAlpha
        )

        // 2. Crisp Core Light Tube
        drawRoundRect(
            brush = Brush.sweepGradient(
                colors = borderColors,
                center = Offset(w / 2f, h / 2f)
            ),
            topLeft = Offset(0f, 0f),
            size = Size(w, h),
            cornerRadius = CornerRadius(corner, corner),
            style = Stroke(width = 2.5.dp.toPx()),
            alpha = effectiveAlpha
        )

        // 3. Addressable Micro LED Diode Beads along the perimeter
        if (showBeads) {
            val perimeter = 2 * (w + h)
            val numBeads = 36
            val stepDist = perimeter / numBeads

            for (i in 0 until numBeads) {
                val dist = (i * stepDist + animProgress * perimeter * 0.25f) % perimeter
                val beadPos = calculatePointOnRoundedRect(dist, w, h, corner)
                val beadHuePhase = (i.toFloat() / numBeads + animProgress) % 1f
                val beadColor = getModeColor(mode, beadHuePhase, beatEnergy, effectiveAlpha)

                // Bead halo
                drawCircle(
                    color = beadColor.copy(alpha = 0.4f * effectiveAlpha),
                    radius = 3.5.dp.toPx() * (1f + beatEnergy * 0.3f),
                    center = beadPos
                )
                // Bead Core (Bright white center diode)
                drawCircle(
                    color = Color.White.copy(alpha = 0.9f * effectiveAlpha),
                    radius = 1.2.dp.toPx(),
                    center = beadPos
                )
            }
        }
    }
}

/**
 * Horizontal RGB LED Ambient Light Bar (Top and Bottom edge highlights)
 */
@Composable
fun RgbLedAmbientBar(
    mode: RgbLedMode,
    speed: Float = 1.0f,
    brightness: Float = 0.9f,
    beatEnergy: Float = 0.5f,
    modifier: Modifier = Modifier
) {
    if (mode == RgbLedMode.OFF) return

    val infiniteTransition = rememberInfiniteTransition(label = "rgb_bar_anim")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2500 / speed.coerceIn(0.2f, 4f)).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "rgb_bar_progress"
    )

    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(6.dp)
            .testTag("rgb_led_ambient_bar")
    ) {
        val colors = computeRgbColors(mode, animProgress, beatEnergy, brightness)
        val brush = Brush.linearGradient(
            colors = colors,
            start = Offset(0f, 0f),
            end = Offset(size.width, 0f)
        )

        // Ambient glow
        drawRect(
            brush = brush,
            topLeft = Offset(0f, 0f),
            size = size,
            alpha = (brightness * (0.7f + beatEnergy * 0.3f)).coerceIn(0f, 1f)
        )

        // Bright top line
        drawLine(
            brush = brush,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 2.dp.toPx()
        )
    }
}

/**
 * RGB LED Quick Banner Widget to display & quick-cycle active RGB lighting
 */
@Composable
fun RgbLedControlBanner(
    mode: RgbLedMode,
    speed: Float,
    brightness: Float,
    beatEnergy: Float,
    onClick: () -> Unit,
    onCycleMode: () -> Unit,
    modifier: Modifier = Modifier
) {
    val infiniteTransition = rememberInfiniteTransition(label = "rgb_badge_anim")
    val animProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 2000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rgb_badge_p"
    )

    val gradientColors = if (mode == RgbLedMode.OFF) {
        listOf(Color(0xFF22222E), Color(0xFF14141E))
    } else {
        computeRgbColors(mode, animProgress, beatEnergy, 0.9f)
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(Color(0x18FFFFFF))
            .border(
                width = 1.5.dp,
                brush = Brush.linearGradient(gradientColors),
                shape = RoundedCornerShape(18.dp)
            )
            .clickable { onClick() }
            .padding(horizontal = 16.dp, vertical = 12.dp)
            .testTag("rgb_led_control_banner")
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Animated Glowing RGB Indicator Orb
                Box(
                    modifier = Modifier
                        .size(32.dp)
                        .clip(CircleShape)
                        .background(
                            brush = Brush.sweepGradient(gradientColors)
                        )
                        .border(1.dp, Color.White.copy(alpha = 0.6f), CircleShape),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = mode.icon,
                        fontSize = 15.sp
                    )
                }

                Column {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = "RGB LED LIGHTS",
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 1.sp
                        )
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (mode == RgbLedMode.OFF) Color(0x33FFFFFF) else NeonCyan.copy(alpha = 0.2f))
                                .padding(horizontal = 6.dp, vertical = 2.dp)
                        ) {
                            Text(
                                text = if (mode == RgbLedMode.OFF) "OFF" else "ACTIVE",
                                color = if (mode == RgbLedMode.OFF) Color.Gray else NeonCyan,
                                fontSize = 9.sp,
                                fontWeight = FontWeight.Bold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }

                    Text(
                        text = "${mode.label} • ${(brightness * 100).toInt()}%% • %.1fx".format(speed),
                        color = Color.White.copy(alpha = 0.7f),
                        fontSize = 11.sp,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }

            // Quick Cycle Action Pill
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(Color(0x22FFFFFF))
                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(12.dp))
                    .clickable { onCycleMode() }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("rgb_quick_cycle_button")
            ) {
                Text(
                    text = "NEXT ✦",
                    color = NeonMagenta,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = FontFamily.Monospace
                )
            }
        }
    }
}

// -------------------------------------------------------------
// Helper Color & Math Computations
// -------------------------------------------------------------

internal fun computeRgbColors(
    mode: RgbLedMode,
    progress: Float,
    beatEnergy: Float,
    alpha: Float
): List<Color> {
    return when (mode) {
        RgbLedMode.RAINBOW_CHASE -> {
            listOf(
                Color(0xFFFF0055).copy(alpha = alpha),
                Color(0xFFFF7700).copy(alpha = alpha),
                Color(0xFFFFDD00).copy(alpha = alpha),
                Color(0xFF00FF66).copy(alpha = alpha),
                Color(0xFF00E1FF).copy(alpha = alpha),
                Color(0xFF8800FF).copy(alpha = alpha),
                Color(0xFFFF00B7).copy(alpha = alpha),
                Color(0xFFFF0055).copy(alpha = alpha)
            )
        }
        RgbLedMode.BEAT_STROBE -> {
            val strobeIntensity = (0.4f + beatEnergy * 0.6f) * alpha
            listOf(
                Color(0xFF00F0FF).copy(alpha = strobeIntensity),
                Color(0xFFFF0077).copy(alpha = strobeIntensity),
                Color(0xFF9D00FF).copy(alpha = strobeIntensity),
                Color(0xFF00FF88).copy(alpha = strobeIntensity),
                Color(0xFF00F0FF).copy(alpha = strobeIntensity)
            )
        }
        RgbLedMode.CYBER_PULSE -> {
            listOf(
                NeonCyan.copy(alpha = alpha),
                NeonMagenta.copy(alpha = alpha),
                NeonPurple.copy(alpha = alpha),
                NeonCyan.copy(alpha = alpha)
            )
        }
        RgbLedMode.COLOR_WAVE -> {
            val p = progress * 2f * PI
            val r = (sin(p) * 127 + 128).toInt().coerceIn(0, 255)
            val g = (sin(p + 2.094) * 127 + 128).toInt().coerceIn(0, 255)
            val b = (sin(p + 4.188) * 127 + 128).toInt().coerceIn(0, 255)
            listOf(
                Color(r, g, b).copy(alpha = alpha),
                Color(b, r, g).copy(alpha = alpha),
                Color(g, b, r).copy(alpha = alpha),
                Color(r, g, b).copy(alpha = alpha)
            )
        }
        RgbLedMode.PRISM_GLOW -> {
            listOf(
                Color(0xFFFF3366).copy(alpha = alpha),
                Color(0xFF33CCFF).copy(alpha = alpha),
                Color(0xFFFFCC00).copy(alpha = alpha),
                Color(0xFF9933FF).copy(alpha = alpha),
                Color(0xFFFF3366).copy(alpha = alpha)
            )
        }
        RgbLedMode.STATIC_GLOW -> {
            listOf(
                NeonCyan.copy(alpha = alpha),
                NeonMagenta.copy(alpha = alpha),
                NeonCyan.copy(alpha = alpha)
            )
        }
        RgbLedMode.OFF -> {
            listOf(Color.Transparent, Color.Transparent)
        }
    }
}

internal fun getModeColor(
    mode: RgbLedMode,
    phase: Float,
    beatEnergy: Float,
    alpha: Float
): Color {
    val p = (phase % 1f) * 2f * PI
    return when (mode) {
        RgbLedMode.RAINBOW_CHASE, RgbLedMode.COLOR_WAVE -> {
            val r = (sin(p) * 127 + 128).toInt().coerceIn(0, 255)
            val g = (sin(p + 2.094) * 127 + 128).toInt().coerceIn(0, 255)
            val b = (sin(p + 4.188) * 127 + 128).toInt().coerceIn(0, 255)
            Color(r, g, b, (alpha * 255).toInt())
        }
        RgbLedMode.BEAT_STROBE -> {
            if (phase < 0.5f) NeonCyan.copy(alpha = alpha) else NeonMagenta.copy(alpha = alpha)
        }
        RgbLedMode.CYBER_PULSE -> {
            if (phase < 0.33f) NeonCyan.copy(alpha = alpha)
            else if (phase < 0.66f) NeonMagenta.copy(alpha = alpha)
            else NeonPurple.copy(alpha = alpha)
        }
        RgbLedMode.PRISM_GLOW -> {
            Color(0xFFFF5588).copy(alpha = alpha)
        }
        RgbLedMode.STATIC_GLOW -> {
            NeonCyan.copy(alpha = alpha)
        }
        RgbLedMode.OFF -> Color.Transparent
    }
}

private fun calculatePointOnRoundedRect(
    dist: Float,
    w: Float,
    h: Float,
    r: Float
): Offset {
    val topLen = w - 2 * r
    val rightLen = h - 2 * r
    val bottomLen = w - 2 * r
    val leftLen = h - 2 * r
    val cornerLen = (PI * r / 2.0).toFloat()

    var d = dist

    // Top straight
    if (d < topLen) {
        return Offset(r + d, 0f)
    }
    d -= topLen

    // Top-Right corner
    if (d < cornerLen) {
        val angle = (d / cornerLen) * (PI / 2.0)
        return Offset(w - r + (sin(angle) * r).toFloat(), r - (cos(angle) * r).toFloat())
    }
    d -= cornerLen

    // Right straight
    if (d < rightLen) {
        return Offset(w, r + d)
    }
    d -= rightLen

    // Bottom-Right corner
    if (d < cornerLen) {
        val angle = (d / cornerLen) * (PI / 2.0)
        return Offset(w - r + (cos(angle) * r).toFloat(), h - r + (sin(angle) * r).toFloat())
    }
    d -= cornerLen

    // Bottom straight
    if (d < bottomLen) {
        return Offset(w - r - d, h)
    }
    d -= bottomLen

    // Bottom-Left corner
    if (d < cornerLen) {
        val angle = (d / cornerLen) * (PI / 2.0)
        return Offset(r - (sin(angle) * r).toFloat(), h - r + (cos(angle) * r).toFloat())
    }
    d -= cornerLen

    // Left straight
    if (d < leftLen) {
        return Offset(0f, h - r - d)
    }
    d -= leftLen

    // Top-Left corner
    val angle = (d / cornerLen.coerceAtLeast(0.01f)) * (PI / 2.0)
    return Offset(r - (cos(angle) * r).toFloat(), r - (sin(angle) * r).toFloat())
}
