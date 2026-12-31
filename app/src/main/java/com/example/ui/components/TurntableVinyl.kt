package com.example.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.RgbLedMode
import com.example.model.Song
import com.example.ui.theme.NeonCyan
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

@Composable
fun TurntableVinyl(
    isPlaying: Boolean,
    currentSong: Song,
    beatEnergy: Float = 0.5f,
    rgbLedMode: RgbLedMode = RgbLedMode.RAINBOW_CHASE,
    rgbLedSpeed: Float = 1.0f,
    rgbLedBrightness: Float = 0.9f,
    rgbShowBeads: Boolean = true,
    modifier: Modifier = Modifier
) {
    // Hardware accelerated continuous rotation without triggering compose recompositions
    val infiniteTransition = rememberInfiniteTransition(label = "vinyl_rot")
    val animatedRotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "vinyl_angle"
    )

    // RGB Underglow animation progress
    val rgbAnimProgress by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(
                durationMillis = (2800 / rgbLedSpeed.coerceIn(0.2f, 4f)).toInt(),
                easing = LinearEasing
            ),
            repeatMode = RepeatMode.Restart
        ),
        label = "rgb_underglow_rot"
    )

    // Tonearm smooth rotation (Rest: 25f, Playing: 48f)
    val tonearmAngle by animateFloatAsState(
        targetValue = if (isPlaying) 48f else 25f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessLow
        ),
        label = "tonearm"
    )

    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(340.dp)
            .clip(RoundedCornerShape(28.dp))
            .background(
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x18FFFFFF),
                        Color(0x06FFFFFF)
                    )
                )
            )
            .border(
                width = 1.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0x33FFFFFF),
                        Color(0x0FFFFFFF),
                        currentSong.primaryColor.copy(alpha = 0.3f)
                    )
                ),
                shape = RoundedCornerShape(28.dp)
            )
            .testTag("turntable_vinyl_card"),
        contentAlignment = Alignment.Center
    ) {
        // RGB LED Deck Outer Border Light Strip
        RgbLedDeckBorder(
            mode = rgbLedMode,
            speed = rgbLedSpeed,
            brightness = rgbLedBrightness,
            showBeads = rgbShowBeads,
            beatEnergy = beatEnergy
        )

        // Dynamic Ambient Glow & RGB Underglow Platter Ring
        Canvas(modifier = Modifier.size(310.dp)) {
            val glowRadius = (size.width / 2f) * (0.75f + (beatEnergy * 0.25f))
            
            if (rgbLedMode != RgbLedMode.OFF) {
                val rgbColors = computeRgbColors(rgbLedMode, rgbAnimProgress, beatEnergy, rgbLedBrightness)
                // RGB Underglow sweep halo
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = rgbColors,
                        center = center
                    ),
                    center = center,
                    radius = 135.dp.toPx() * (1f + beatEnergy * 0.12f),
                    alpha = 0.45f * rgbLedBrightness
                )

                // Addressable RGB LED Underglow Beaded Ring
                if (rgbShowBeads) {
                    val ringRadius = 126.dp.toPx()
                    val numPlatterLeds = 24
                    for (i in 0 until numPlatterLeds) {
                        val angle = (i.toFloat() / numPlatterLeds + rgbAnimProgress) * (2 * PI)
                        val lx = center.x + (cos(angle) * ringRadius).toFloat()
                        val ly = center.y + (sin(angle) * ringRadius).toFloat()
                        val ledPos = Offset(lx, ly)
                        val ledColor = getModeColor(rgbLedMode, (i.toFloat() / numPlatterLeds + rgbAnimProgress) % 1f, beatEnergy, rgbLedBrightness)
                        
                        // LED Glow
                        drawCircle(
                            color = ledColor.copy(alpha = 0.6f * rgbLedBrightness),
                            radius = 4.dp.toPx() * (1f + beatEnergy * 0.2f),
                            center = ledPos
                        )
                        // LED Specular Core
                        drawCircle(
                            color = Color.White.copy(alpha = 0.9f * rgbLedBrightness),
                            radius = 1.4.dp.toPx(),
                            center = ledPos
                        )
                    }
                }
            } else {
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            currentSong.primaryColor.copy(alpha = 0.22f),
                            currentSong.secondaryColor.copy(alpha = 0.08f),
                            Color.Transparent
                        ),
                        center = center,
                        radius = glowRadius
                    ),
                    center = center,
                    radius = glowRadius
                )
            }
        }

        // Vinyl Record Disk with RenderNode rotation (Zero recomposition cost)
        Box(
            modifier = Modifier
                .size(240.dp)
                .graphicsLayer {
                    rotationZ = if (isPlaying) animatedRotation else 0f
                }
                .shadow(
                    elevation = 20.dp,
                    shape = CircleShape,
                    ambientColor = currentSong.primaryColor,
                    spotColor = currentSong.secondaryColor
                )
                .clip(CircleShape)
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val centerOffset = Offset(size.width / 2f, size.height / 2f)
                val maxRadius = size.width / 2f

                // Deep Black Vinyl Body
                drawCircle(
                    color = Color(0xFF0D0D12),
                    radius = maxRadius,
                    center = centerOffset
                )

                // Vinyl Concentric Grooves
                for (r in 45..110 step 10) {
                    drawCircle(
                        color = Color(0xFF1E1E28),
                        radius = (r / 120f) * maxRadius,
                        center = centerOffset,
                        style = Stroke(width = 1.2f)
                    )
                }

                // Vinyl Sheen / Light Reflection (Cone Gradient Simulation)
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            Color.Transparent,
                            Color(0x1AFFFFFF),
                            Color.Transparent,
                            Color(0x1AFFFFFF),
                            Color.Transparent
                        ),
                        center = centerOffset
                    ),
                    radius = maxRadius,
                    center = centerOffset
                )

                // Outer Neon Edge Ring
                drawCircle(
                    brush = Brush.sweepGradient(
                        colors = listOf(
                            currentSong.primaryColor.copy(alpha = 0.5f),
                            currentSong.secondaryColor.copy(alpha = 0.5f),
                            currentSong.primaryColor.copy(alpha = 0.5f)
                        ),
                        center = centerOffset
                    ),
                    radius = maxRadius - 2f,
                    center = centerOffset,
                    style = Stroke(width = 2f)
                )

                // Center Label (Retro Neon Core)
                val labelRadius = maxRadius * 0.38f
                drawCircle(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            Color.White,
                            currentSong.secondaryColor,
                            currentSong.primaryColor,
                            Color(0xFF0D0D12)
                        ),
                        center = centerOffset,
                        radius = labelRadius
                    ),
                    radius = labelRadius,
                    center = centerOffset
                )

                // Center Spindle Pin Hole
                drawCircle(
                    color = Color.White,
                    radius = 5.dp.toPx(),
                    center = centerOffset
                )
            }
        }

        // Tonearm / Stylus
        Canvas(
            modifier = Modifier.fillMaxSize()
        ) {
            // Anchor Pivot Point on Top-Right
            val pivotX = size.width - 32.dp.toPx()
            val pivotY = 48.dp.toPx()

            // Draw Pivot Base (Metallic Cylinder)
            drawCircle(
                color = Color(0xFF333344),
                radius = 16.dp.toPx(),
                center = Offset(pivotX, pivotY)
            )
            drawCircle(
                color = Color(0xFFEEEEEE),
                radius = 8.dp.toPx(),
                center = Offset(pivotX, pivotY)
            )
            drawCircle(
                color = NeonCyan,
                radius = 16.dp.toPx(),
                center = Offset(pivotX, pivotY),
                style = Stroke(width = 1.5.dp.toPx())
            )

            // Calculate Arm Endpoint based on tonearmAngle
            val rad = Math.toRadians((180f - tonearmAngle).toDouble())
            val armLength = 140.dp.toPx()
            val endX = (pivotX + cos(rad) * armLength).toFloat()
            val endY = (pivotY + sin(rad) * armLength).toFloat()

            // Metallic Chrome Arm Rod
            drawLine(
                brush = Brush.linearGradient(
                    colors = listOf(Color(0xFFDDDDDD), Color(0xFF888899), Color(0xFFFFFFFF)),
                    start = Offset(pivotX, pivotY),
                    end = Offset(endX, endY)
                ),
                start = Offset(pivotX, pivotY),
                end = Offset(endX, endY),
                strokeWidth = 4.dp.toPx()
            )

            // Stylus Cartridge Head
            drawCircle(
                color = if (isPlaying) NeonCyan else Color(0xFFCCCCCC),
                radius = 6.dp.toPx(),
                center = Offset(endX, endY)
            )
            if (isPlaying) {
                // Glow dot on needle
                drawCircle(
                    color = NeonCyan.copy(alpha = 0.4f),
                    radius = 11.dp.toPx(),
                    center = Offset(endX, endY)
                )
            }
        }
    }
}
