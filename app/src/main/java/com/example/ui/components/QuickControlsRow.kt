package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.RgbLedMode
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonMutedText
import com.example.ui.theme.NeonPurple

@Composable
fun QuickControlsRow(
    playbackSpeed: Float,
    sleepRemainingSec: Int?,
    crossfadeEnabled: Boolean,
    crossfadeSeconds: Int,
    rgbLedMode: RgbLedMode,
    onOpenEq: () -> Unit,
    onOpenRgb: () -> Unit,
    onOpenSpeed: () -> Unit,
    onOpenSleepTimer: () -> Unit,
    onToggleCrossfade: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(25.dp))
            .background(Color(0x12FFFFFF))
            .border(
                width = 1.dp,
                color = Color(0x22FFFFFF),
                shape = RoundedCornerShape(25.dp)
            )
            .padding(16.dp)
            .testTag("quick_controls_panel")
    ) {
        // Panel Title Row
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Quick Controls",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 0.5.sp
            )

            // Sleep Timer Status Text
            val sleepText = if (sleepRemainingSec != null && sleepRemainingSec > 0) {
                val mins = sleepRemainingSec / 60
                val secs = sleepRemainingSec % 60
                "Sleep: %02d:%02d".format(mins, secs)
            } else {
                "Sleep Off"
            }

            Text(
                text = sleepText,
                color = if (sleepRemainingSec != null) NeonCyan else NeonMutedText,
                fontSize = 11.sp,
                fontFamily = FontFamily.Monospace
            )
        }

        Spacer(modifier = Modifier.height(12.dp))

        // 5 Action Buttons
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // EQ Action Button
            QuickActionButton(
                icon = "🎚",
                label = "EQ",
                subText = "10-Band",
                accentColor = NeonCyan,
                onClick = onOpenEq,
                modifier = Modifier.weight(1f),
                tag = "quick_action_eq"
            )

            // RGB LED Lights Action Button
            QuickActionButton(
                icon = rgbLedMode.icon,
                label = "RGB FX",
                subText = if (rgbLedMode == RgbLedMode.OFF) "Off" else rgbLedMode.label.take(6),
                accentColor = if (rgbLedMode == RgbLedMode.OFF) NeonMutedText else Color(0xFFFF00B7),
                onClick = onOpenRgb,
                modifier = Modifier.weight(1f),
                tag = "quick_action_rgb"
            )

            // Speed Action Button
            QuickActionButton(
                icon = "⚡",
                label = "Speed",
                subText = "%.2fx".format(playbackSpeed),
                accentColor = NeonPurple,
                onClick = onOpenSpeed,
                modifier = Modifier.weight(1f),
                tag = "quick_action_speed"
            )

            // Sleep Action Button
            QuickActionButton(
                icon = "🌙",
                label = "Sleep",
                subText = if (sleepRemainingSec != null) "${sleepRemainingSec / 60}m" else "Off",
                accentColor = NeonMagenta,
                onClick = onOpenSleepTimer,
                modifier = Modifier.weight(1f),
                tag = "quick_action_sleep"
            )

            // Crossfade Action Button
            QuickActionButton(
                icon = "🔀",
                label = "Cross",
                subText = if (crossfadeEnabled) "${crossfadeSeconds}s" else "Off",
                accentColor = if (crossfadeEnabled) NeonCyan else NeonMutedText,
                onClick = onToggleCrossfade,
                modifier = Modifier.weight(1f),
                tag = "quick_action_crossfade"
            )
        }
    }
}

@Composable
private fun QuickActionButton(
    icon: String,
    label: String,
    subText: String,
    accentColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    tag: String
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(Color(0x14FFFFFF))
            .border(
                width = 1.dp,
                color = Color(0x22FFFFFF),
                shape = RoundedCornerShape(16.dp)
            )
            .clickable { onClick() }
            .padding(vertical = 10.dp, horizontal = 4.dp)
            .testTag(tag),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Text(
                text = icon,
                fontSize = 18.sp
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = subText,
                color = accentColor,
                fontSize = 10.sp,
                fontFamily = FontFamily.Monospace
            )
        }
    }
}
