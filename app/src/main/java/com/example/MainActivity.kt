package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.model.Song
import com.example.ui.components.*
import com.example.ui.dialogs.*
import com.example.ui.theme.MyApplicationTheme
import com.example.ui.theme.NeonCyan
import com.example.viewmodel.ActiveModal
import com.example.viewmodel.NeonPlayerViewModel

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MyApplicationTheme {
                NeonWaveApp()
            }
        }
    }
}

@Composable
fun NeonWaveApp(
    viewModel: NeonPlayerViewModel = viewModel()
) {
    val context = LocalContext.current

    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val currentSong by viewModel.currentSong.collectAsStateWithLifecycle()
    val glowIntensity by viewModel.glowIntensity.collectAsStateWithLifecycle()
    val activeModal by viewModel.activeModal.collectAsStateWithLifecycle()
    val toastMessage by viewModel.toastMessage.collectAsStateWithLifecycle()
    val rgbLedMode by viewModel.rgbLedMode.collectAsStateWithLifecycle()
    val rgbLedSpeed by viewModel.rgbLedSpeed.collectAsStateWithLifecycle()
    val rgbLedBrightness by viewModel.rgbLedBrightness.collectAsStateWithLifecycle()
    val beatEnergy by viewModel.beatEnergy.collectAsStateWithLifecycle()

    // File picker for adding user audio files
    val filePickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addImportedAudioFiles(uris, context)
        }
    }

    // Floating custom Toast notification
    LaunchedEffect(toastMessage) {
        toastMessage?.let {
            kotlinx.coroutines.delay(2600)
            viewModel.clearToast()
        }
    }

    val activeSong = currentSong ?: songs.first()

    NeonBackground(
        glowIntensity = glowIntensity
    ) {
        Scaffold(
            containerColor = Color.Transparent,
            contentWindowInsets = WindowInsets.safeDrawing,
            modifier = Modifier.fillMaxSize()
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                // Top RGB Ambient Light Bar
                RgbLedAmbientBar(
                    mode = rgbLedMode,
                    speed = rgbLedSpeed,
                    brightness = rgbLedBrightness,
                    beatEnergy = beatEnergy,
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(horizontal = 16.dp),
                    contentPadding = PaddingValues(top = 12.dp, bottom = 40.dp),
                    verticalArrangement = Arrangement.spacedBy(18.dp)
                ) {
                    // Header: NEON WAVE logo & Settings button
                    item {
                        HeaderSection(onOpenSettings = { viewModel.openModal(ActiveModal.SETTINGS) })
                    }

                    // RGB LED Control & Mode Quick Banner
                    item {
                        RgbLedControlBanner(
                            mode = rgbLedMode,
                            speed = rgbLedSpeed,
                            brightness = rgbLedBrightness,
                            beatEnergy = beatEnergy,
                            onClick = { viewModel.openModal(ActiveModal.RGB_LIGHTS) },
                            onCycleMode = { viewModel.cycleRgbLedMode() }
                        )
                    }

                    // Turntable Vinyl Player Deck (Scoped state)
                    item {
                        TurntableSection(
                            viewModel = viewModel,
                            activeSong = activeSong
                        )
                    }

                    // Visualizer Canvas & Mode Selector (Scoped high-frequency state)
                    item {
                        VisualizerSection(
                            viewModel = viewModel,
                            activeSong = activeSong
                        )
                    }

                    // Now Playing Info & Scrub Bar (Scoped position state)
                    item {
                        NowPlayingSection(
                            viewModel = viewModel,
                            activeSong = activeSong
                        )
                    }

                    // Playback Controls
                    item {
                        PlaybackControlsSection(
                            viewModel = viewModel,
                            activeSong = activeSong
                        )
                    }

                    // Quick Controls Row (EQ, Speed, Sleep, Crossfade)
                    item {
                        QuickControlsSection(
                            viewModel = viewModel
                        )
                    }

                    // Synced Lyrics Panel (Scoped position state)
                    item {
                        LyricsSection(
                            viewModel = viewModel,
                            activeSong = activeSong
                        )
                    }

                    // Playlist & Library Panel (Isolated from fast timers)
                    item {
                        PlaylistSection(
                            viewModel = viewModel,
                            activeSong = activeSong,
                            onAddFiles = {
                                filePickerLauncher.launch(arrayOf("audio/*", "application/ogg", "application/flac"))
                            }
                        )
                    }
                }

                // In-App Neon Toast banner
                AnimatedVisibility(
                    visible = toastMessage != null,
                    enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
                    exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 24.dp)
                ) {
                    toastMessage?.let { msg ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50.dp))
                                .background(Color(0xFF11111C))
                                .border(1.dp, NeonCyan.copy(alpha = 0.5f), RoundedCornerShape(50.dp))
                                .padding(horizontal = 20.dp, vertical = 12.dp)
                        ) {
                            Text(
                                text = msg,
                                color = Color.White,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.SemiBold,
                                fontFamily = FontFamily.Monospace
                            )
                        }
                    }
                }
            }
        }

        // Active Bottom Sheets
        ActiveModalSheets(viewModel = viewModel, activeModal = activeModal)
    }
}

@Composable
private fun HeaderSection(onOpenSettings: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 4.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = "NEON",
                color = Color.White,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )
            Text(
                text = "WAVE",
                color = NeonCyan,
                fontSize = 20.sp,
                fontWeight = FontWeight.Black,
                letterSpacing = 3.sp
            )
        }

        // Settings Button
        IconButton(
            onClick = onOpenSettings,
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0x14FFFFFF))
                .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(14.dp))
                .testTag("settings_button")
        ) {
            Icon(
                imageVector = Icons.Filled.Settings,
                contentDescription = "Settings",
                tint = Color.White
            )
        }
    }
}

@Composable
private fun TurntableSection(viewModel: NeonPlayerViewModel, activeSong: Song) {
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val beatEnergy by viewModel.beatEnergy.collectAsStateWithLifecycle()
    val rgbLedMode by viewModel.rgbLedMode.collectAsStateWithLifecycle()
    val rgbLedSpeed by viewModel.rgbLedSpeed.collectAsStateWithLifecycle()
    val rgbLedBrightness by viewModel.rgbLedBrightness.collectAsStateWithLifecycle()
    val rgbShowBeads by viewModel.rgbShowBeads.collectAsStateWithLifecycle()

    TurntableVinyl(
        isPlaying = isPlaying,
        currentSong = activeSong,
        beatEnergy = beatEnergy,
        rgbLedMode = rgbLedMode,
        rgbLedSpeed = rgbLedSpeed,
        rgbLedBrightness = rgbLedBrightness,
        rgbShowBeads = rgbShowBeads
    )
}

@Composable
private fun VisualizerSection(viewModel: NeonPlayerViewModel, activeSong: Song) {
    val visualizerMode by viewModel.visualizerMode.collectAsStateWithLifecycle()
    val spectrumData by viewModel.spectrumData.collectAsStateWithLifecycle()
    val waveData by viewModel.waveData.collectAsStateWithLifecycle()
    val beatEnergy by viewModel.beatEnergy.collectAsStateWithLifecycle()

    NeonVisualizer(
        mode = visualizerMode,
        onModeSelected = { viewModel.setVisualizerMode(it) },
        spectrumData = spectrumData,
        waveData = waveData,
        beatEnergy = beatEnergy,
        primaryColor = activeSong.primaryColor,
        secondaryColor = activeSong.secondaryColor
    )
}

@Composable
private fun NowPlayingSection(viewModel: NeonPlayerViewModel, activeSong: Song) {
    val currentPositionMs by viewModel.currentPositionMs.collectAsStateWithLifecycle()
    val durationMs by viewModel.durationMs.collectAsStateWithLifecycle()

    NowPlayingInfo(
        song = activeSong,
        currentPositionMs = currentPositionMs,
        durationMs = durationMs,
        onSeek = { viewModel.seekTo(it) },
        onToggleFavorite = { viewModel.toggleFavorite(activeSong) }
    )
}

@Composable
private fun PlaybackControlsSection(viewModel: NeonPlayerViewModel, activeSong: Song) {
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val isShuffle by viewModel.isShuffle.collectAsStateWithLifecycle()
    val repeatMode by viewModel.repeatMode.collectAsStateWithLifecycle()

    PlaybackControls(
        isPlaying = isPlaying,
        isShuffle = isShuffle,
        repeatMode = repeatMode,
        onTogglePlay = { viewModel.togglePlay() },
        onPrevious = { viewModel.previousSong() },
        onNext = { viewModel.nextSong() },
        onSkipBackward = { viewModel.skipBackward() },
        onSkipForward = { viewModel.skipForward() },
        onToggleShuffle = { viewModel.toggleShuffle() },
        onToggleRepeat = { viewModel.toggleRepeat() },
        primaryColor = activeSong.primaryColor,
        secondaryColor = activeSong.secondaryColor
    )
}

@Composable
private fun QuickControlsSection(viewModel: NeonPlayerViewModel) {
    val playbackSpeed by viewModel.playbackSpeed.collectAsStateWithLifecycle()
    val sleepRemainingSec by viewModel.sleepRemainingSeconds.collectAsStateWithLifecycle()
    val crossfadeEnabled by viewModel.crossfadeEnabled.collectAsStateWithLifecycle()
    val crossfadeSeconds by viewModel.crossfadeSeconds.collectAsStateWithLifecycle()
    val rgbLedMode by viewModel.rgbLedMode.collectAsStateWithLifecycle()

    QuickControlsRow(
        playbackSpeed = playbackSpeed,
        sleepRemainingSec = sleepRemainingSec,
        crossfadeEnabled = crossfadeEnabled,
        crossfadeSeconds = crossfadeSeconds,
        rgbLedMode = rgbLedMode,
        onOpenEq = { viewModel.openModal(ActiveModal.EQ) },
        onOpenRgb = { viewModel.openModal(ActiveModal.RGB_LIGHTS) },
        onOpenSpeed = { viewModel.openModal(ActiveModal.SPEED) },
        onOpenSleepTimer = { viewModel.openModal(ActiveModal.SLEEP) },
        onToggleCrossfade = { viewModel.toggleCrossfade() }
    )
}

@Composable
private fun LyricsSection(viewModel: NeonPlayerViewModel, activeSong: Song) {
    val currentPositionMs by viewModel.currentPositionMs.collectAsStateWithLifecycle()

    SyncedLyricsPanel(
        lyrics = activeSong.lyrics,
        currentPositionMs = currentPositionMs,
        onSeekToLyric = { viewModel.seekTo(it) },
        primaryColor = activeSong.primaryColor
    )
}

@Composable
private fun PlaylistSection(
    viewModel: NeonPlayerViewModel,
    activeSong: Song,
    onAddFiles: () -> Unit
) {
    val songs by viewModel.songs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()

    PlaylistLibraryPanel(
        songs = songs,
        currentSong = activeSong,
        isPlaying = isPlaying,
        onSongSelected = { viewModel.playSong(it) },
        onAddFilesClicked = onAddFiles,
        onDeleteSong = { viewModel.deleteSong(it) },
        onToggleFavorite = { viewModel.toggleFavorite(it) }
    )
}

@Composable
private fun ActiveModalSheets(
    viewModel: NeonPlayerViewModel,
    activeModal: ActiveModal
) {
    when (activeModal) {
        ActiveModal.EQ -> {
            val eqGains by viewModel.eqGains.collectAsStateWithLifecycle()
            EqualizerSheet(
                gains = eqGains,
                onGainChanged = { bandIdx, gain -> viewModel.setEqualizerBand(bandIdx, gain) },
                onPresetSelected = { preset -> viewModel.applyEqualizerPreset(preset) },
                onDismiss = { viewModel.closeModal() }
            )
        }
        ActiveModal.RGB_LIGHTS -> {
            val rgbLedMode by viewModel.rgbLedMode.collectAsStateWithLifecycle()
            val rgbLedSpeed by viewModel.rgbLedSpeed.collectAsStateWithLifecycle()
            val rgbLedBrightness by viewModel.rgbLedBrightness.collectAsStateWithLifecycle()
            val rgbShowBeads by viewModel.rgbShowBeads.collectAsStateWithLifecycle()

            RgbLightSheet(
                currentMode = rgbLedMode,
                speed = rgbLedSpeed,
                brightness = rgbLedBrightness,
                showBeads = rgbShowBeads,
                onModeChange = { viewModel.setRgbLedMode(it) },
                onSpeedChange = { viewModel.setRgbLedSpeed(it) },
                onBrightnessChange = { viewModel.setRgbLedBrightness(it) },
                onToggleBeads = { viewModel.toggleRgbBeads() },
                onDismiss = { viewModel.closeModal() }
            )
        }
        ActiveModal.SPEED -> {
            val playbackSpeed by viewModel.playbackSpeed.collectAsStateWithLifecycle()
            SpeedPitchSheet(
                currentSpeed = playbackSpeed,
                onSpeedChange = { viewModel.setPlaybackSpeed(it) },
                onDismiss = { viewModel.closeModal() }
            )
        }
        ActiveModal.SLEEP -> {
            val sleepRemainingSec by viewModel.sleepRemainingSeconds.collectAsStateWithLifecycle()
            SleepTimerSheet(
                remainingSeconds = sleepRemainingSec,
                onSetTimer = { viewModel.setSleepTimer(it) },
                onCancelTimer = { viewModel.cancelSleepTimer() },
                onDismiss = { viewModel.closeModal() }
            )
        }
        ActiveModal.SETTINGS -> {
            val masterVolume by viewModel.masterVolume.collectAsStateWithLifecycle()
            val crossfadeSeconds by viewModel.crossfadeSeconds.collectAsStateWithLifecycle()
            val glowIntensity by viewModel.glowIntensity.collectAsStateWithLifecycle()
            val rgbLedMode by viewModel.rgbLedMode.collectAsStateWithLifecycle()
            val rgbLedBrightness by viewModel.rgbLedBrightness.collectAsStateWithLifecycle()

            SettingsSheet(
                masterVolume = masterVolume,
                crossfadeSeconds = crossfadeSeconds,
                glowIntensity = glowIntensity,
                rgbLedMode = rgbLedMode,
                rgbLedBrightness = rgbLedBrightness,
                onVolumeChange = { viewModel.setMasterVolume(it) },
                onCrossfadeChange = { viewModel.setCrossfadeSeconds(it) },
                onGlowIntensityChange = { viewModel.setGlowIntensity(it) },
                onRgbBrightnessChange = { viewModel.setRgbLedBrightness(it) },
                onOpenRgbModal = { viewModel.openModal(ActiveModal.RGB_LIGHTS) },
                onDismiss = { viewModel.closeModal() }
            )
        }
        ActiveModal.NONE -> {}
    }
}
