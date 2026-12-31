package com.example.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.RepeatMode
import com.example.ui.theme.NeonCyan
import com.example.ui.theme.NeonDarkBg
import com.example.ui.theme.NeonMagenta
import com.example.ui.theme.NeonPurple

@Composable
fun PlaybackControls(
    isPlaying: Boolean,
    isShuffle: Boolean,
    repeatMode: RepeatMode,
    onTogglePlay: () -> Unit,
    onPrevious: () -> Unit,
    onNext: () -> Unit,
    onSkipBackward: () -> Unit,
    onSkipForward: () -> Unit,
    onToggleShuffle: () -> Unit,
    onToggleRepeat: () -> Unit,
    primaryColor: Color = NeonCyan,
    secondaryColor: Color = NeonPurple,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 8.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Main Row: Prev, -10s, Play/Pause, +10s, Next
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            // Shuffle Toggle
            IconButton(
                onClick = onToggleShuffle,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isShuffle) primaryColor.copy(alpha = 0.2f) else Color(0x12FFFFFF))
                    .border(
                        width = 1.dp,
                        color = if (isShuffle) primaryColor else Color(0x22FFFFFF),
                        shape = CircleShape
                    )
                    .testTag("shuffle_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.Shuffle,
                    contentDescription = "Shuffle",
                    tint = if (isShuffle) primaryColor else Color(0xFFAAAAAA)
                )
            }

            // Skip Backward -10s
            IconButton(
                onClick = onSkipBackward,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0x14FFFFFF))
                    .border(1.dp, Color(0x26FFFFFF), CircleShape)
                    .testTag("skip_backward_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Replay10,
                    contentDescription = "Skip -10s",
                    tint = Color.White
                )
            }

            // Previous Song
            IconButton(
                onClick = onPrevious,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x18FFFFFF))
                    .border(1.dp, Color(0x33FFFFFF), CircleShape)
                    .testTag("previous_song_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipPrevious,
                    contentDescription = "Previous Song",
                    tint = Color.White
                )
            }

            // Central Glowing Play / Pause Button
            val playScale by animateFloatAsState(
                targetValue = if (isPlaying) 1.05f else 1.0f,
                animationSpec = tween(150),
                label = "play_scale"
            )

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .scale(playScale)
                    .shadow(
                        elevation = 18.dp,
                        shape = CircleShape,
                        ambientColor = primaryColor,
                        spotColor = secondaryColor
                    )
                    .clip(CircleShape)
                    .background(
                        brush = Brush.linearGradient(
                            colors = listOf(primaryColor, secondaryColor)
                        )
                    )
                    .clickable { onTogglePlay() }
                    .testTag("play_pause_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Filled.Pause else Icons.Filled.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = NeonDarkBg,
                    modifier = Modifier.size(36.dp)
                )
            }

            // Next Song
            IconButton(
                onClick = onNext,
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(Color(0x18FFFFFF))
                    .border(1.dp, Color(0x33FFFFFF), CircleShape)
                    .testTag("next_song_button")
            ) {
                Icon(
                    imageVector = Icons.Filled.SkipNext,
                    contentDescription = "Next Song",
                    tint = Color.White
                )
            }

            // Skip Forward +10s
            IconButton(
                onClick = onSkipForward,
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .background(Color(0x14FFFFFF))
                    .border(1.dp, Color(0x26FFFFFF), CircleShape)
                    .testTag("skip_forward_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Forward10,
                    contentDescription = "Skip +10s",
                    tint = Color.White
                )
            }

            // Repeat Toggle
            IconButton(
                onClick = onToggleRepeat,
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (repeatMode != RepeatMode.OFF) primaryColor.copy(alpha = 0.2f) else Color(0x12FFFFFF))
                    .border(
                        width = 1.dp,
                        color = if (repeatMode != RepeatMode.OFF) primaryColor else Color(0x22FFFFFF),
                        shape = CircleShape
                    )
                    .testTag("repeat_button")
            ) {
                Icon(
                    imageVector = if (repeatMode == RepeatMode.ONE) Icons.Filled.RepeatOne else Icons.Filled.Repeat,
                    contentDescription = "Repeat Mode",
                    tint = if (repeatMode != RepeatMode.OFF) primaryColor else Color(0xFFAAAAAA)
                )
            }
        }
    }
}
