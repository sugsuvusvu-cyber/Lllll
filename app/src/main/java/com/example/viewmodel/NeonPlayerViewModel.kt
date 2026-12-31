package com.example.viewmodel

import android.app.Application
import android.content.Context
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.Log
import androidx.compose.ui.graphics.Color
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.audio.NeonAudioPlayer
import com.example.data.SampleTracks
import com.example.model.*
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.io.File
import kotlin.random.Random

enum class ActiveModal {
    NONE,
    EQ,
    SPEED,
    SLEEP,
    RGB_LIGHTS,
    SETTINGS
}

class NeonPlayerViewModel(application: Application) : AndroidViewModel(application) {

    private val audioPlayer = NeonAudioPlayer(application.applicationContext)

    // UI & Playback states
    val isPlaying: StateFlow<Boolean> = audioPlayer.isPlaying
    val currentPositionMs: StateFlow<Long> = audioPlayer.currentPositionMs
    val durationMs: StateFlow<Long> = audioPlayer.durationMs
    val playbackSpeed: StateFlow<Float> = audioPlayer.playbackSpeed
    val masterVolume: StateFlow<Float> = audioPlayer.masterVolume
    val crossfadeEnabled: StateFlow<Boolean> = audioPlayer.crossfadeEnabled
    val crossfadeSeconds: StateFlow<Int> = audioPlayer.crossfadeSeconds
    val sleepRemainingSeconds: StateFlow<Int?> = audioPlayer.sleepTimeRemainingSeconds
    val eqGains: StateFlow<List<Float>> = audioPlayer.eqGains
    val spectrumData: StateFlow<FloatArray> = audioPlayer.spectrumData
    val waveData: StateFlow<FloatArray> = audioPlayer.waveData
    val beatEnergy: StateFlow<Float> = audioPlayer.currentBeatEnergy

    // Playlist State
    private val _songs = MutableStateFlow<List<Song>>(SampleTracks.defaultTracks)
    val songs: StateFlow<List<Song>> = _songs.asStateFlow()

    private val _currentSongIndex = MutableStateFlow(0)
    val currentSongIndex: StateFlow<Int> = _currentSongIndex.asStateFlow()

    val currentSong: StateFlow<Song?> = combine(_songs, _currentSongIndex) { list, idx ->
        if (idx in list.indices) list[idx] else list.firstOrNull()
    }.stateIn(viewModelScope, SharingStarted.Eagerly, SampleTracks.defaultTracks.first())

    // Visualizer Mode
    private val _visualizerMode = MutableStateFlow(VisualizerMode.BARS)
    val visualizerMode: StateFlow<VisualizerMode> = _visualizerMode.asStateFlow()

    // Shuffle & Repeat Mode
    private val _isShuffle = MutableStateFlow(false)
    val isShuffle: StateFlow<Boolean> = _isShuffle.asStateFlow()

    private val _repeatMode = MutableStateFlow(RepeatMode.OFF)
    val repeatMode: StateFlow<RepeatMode> = _repeatMode.asStateFlow()

    // Visual Glow Intensity
    private val _glowIntensity = MutableStateFlow(1.0f)
    val glowIntensity: StateFlow<Float> = _glowIntensity.asStateFlow()

    // RGB LED Lighting States
    private val _rgbLedMode = MutableStateFlow(RgbLedMode.RAINBOW_CHASE)
    val rgbLedMode: StateFlow<RgbLedMode> = _rgbLedMode.asStateFlow()

    private val _rgbLedSpeed = MutableStateFlow(1.0f)
    val rgbLedSpeed: StateFlow<Float> = _rgbLedSpeed.asStateFlow()

    private val _rgbLedBrightness = MutableStateFlow(0.9f)
    val rgbLedBrightness: StateFlow<Float> = _rgbLedBrightness.asStateFlow()

    private val _rgbShowBeads = MutableStateFlow(true)
    val rgbShowBeads: StateFlow<Boolean> = _rgbShowBeads.asStateFlow()

    // Active Modal Sheet
    private val _activeModal = MutableStateFlow(ActiveModal.NONE)
    val activeModal: StateFlow<ActiveModal> = _activeModal.asStateFlow()

    // Toast message for user feedback
    private val _toastMessage = MutableStateFlow<String?>(null)
    val toastMessage: StateFlow<String?> = _toastMessage.asStateFlow()

    init {
        audioPlayer.onSongCompleted = {
            handleSongCompletion()
        }
    }

    fun playSong(song: Song) {
        val index = _songs.value.indexOfFirst { it.id == song.id }
        if (index != -1) {
            _currentSongIndex.value = index
        }
        audioPlayer.playSong(song)
    }

    fun togglePlay() {
        if (audioPlayer.isPlaying.value) {
            audioPlayer.togglePlay()
        } else {
            val song = currentSong.value
            if (song != null) {
                if (audioPlayer.currentPositionMs.value == 0L) {
                    audioPlayer.playSong(song)
                } else {
                    audioPlayer.togglePlay()
                }
            }
        }
    }

    fun seekTo(positionMs: Long) {
        audioPlayer.seekTo(positionMs)
    }

    fun skipBackward() {
        audioPlayer.skipBy(-10)
    }

    fun skipForward() {
        audioPlayer.skipBy(10)
    }

    fun nextSong() {
        val list = _songs.value
        if (list.isEmpty()) return

        val nextIdx = if (_isShuffle.value) {
            Random.nextInt(list.size)
        } else {
            (_currentSongIndex.value + 1) % list.size
        }
        _currentSongIndex.value = nextIdx
        audioPlayer.playSong(list[nextIdx])
    }

    fun previousSong() {
        val list = _songs.value
        if (list.isEmpty()) return

        // If played more than 3s, restart current song, else go to previous
        if (currentPositionMs.value > 3000L) {
            audioPlayer.seekTo(0L)
            return
        }

        val prevIdx = if (_isShuffle.value) {
            Random.nextInt(list.size)
        } else {
            if (_currentSongIndex.value - 1 < 0) list.size - 1 else _currentSongIndex.value - 1
        }
        _currentSongIndex.value = prevIdx
        audioPlayer.playSong(list[prevIdx])
    }

    private fun handleSongCompletion() {
        when (_repeatMode.value) {
            RepeatMode.ONE -> {
                currentSong.value?.let { audioPlayer.playSong(it) }
            }
            RepeatMode.ALL -> {
                nextSong()
            }
            RepeatMode.OFF -> {
                if (_currentSongIndex.value < _songs.value.size - 1) {
                    nextSong()
                }
            }
        }
    }

    fun toggleShuffle() {
        _isShuffle.value = !_isShuffle.value
        showToast(if (_isShuffle.value) "Shuffle Mode On" else "Shuffle Mode Off")
    }

    fun toggleRepeat() {
        _repeatMode.value = when (_repeatMode.value) {
            RepeatMode.OFF -> RepeatMode.ALL
            RepeatMode.ALL -> RepeatMode.ONE
            RepeatMode.ONE -> RepeatMode.OFF
        }
        val msg = when (_repeatMode.value) {
            RepeatMode.OFF -> "Repeat Off"
            RepeatMode.ALL -> "Repeat All Songs"
            RepeatMode.ONE -> "Repeat Current Song"
        }
        showToast(msg)
    }

    fun setVisualizerMode(mode: VisualizerMode) {
        _visualizerMode.value = mode
    }

    fun setPlaybackSpeed(speed: Float) {
        audioPlayer.setPlaybackSpeed(speed)
        showToast("Speed: %.2fx".format(speed))
    }

    fun setMasterVolume(vol: Float) {
        audioPlayer.setMasterVolume(vol)
    }

    fun toggleCrossfade() {
        val newState = !audioPlayer.crossfadeEnabled.value
        audioPlayer.setCrossfadeEnabled(newState)
        showToast(if (newState) "Crossfade Enabled (${audioPlayer.crossfadeSeconds.value}s)" else "Crossfade Disabled")
    }

    fun setCrossfadeSeconds(sec: Int) {
        audioPlayer.setCrossfadeSeconds(sec)
    }

    fun setEqualizerBand(bandIndex: Int, gainDb: Float) {
        audioPlayer.setEqualizerBand(bandIndex, gainDb)
    }

    fun applyEqualizerPreset(preset: EqualizerPreset) {
        audioPlayer.applyEqualizerPreset(preset)
        showToast("EQ Preset: ${preset.name}")
    }

    fun setSleepTimer(minutes: Int) {
        audioPlayer.setSleepTimer(minutes)
        showToast("Sleep timer set for $minutes minutes")
    }

    fun cancelSleepTimer() {
        audioPlayer.cancelSleepTimer()
        showToast("Sleep timer cancelled")
    }

    fun setGlowIntensity(intensity: Float) {
        _glowIntensity.value = intensity
    }

    fun setRgbLedMode(mode: RgbLedMode) {
        _rgbLedMode.value = mode
        showToast("RGB Mode: ${mode.label}")
    }

    fun cycleRgbLedMode() {
        val allModes = RgbLedMode.values()
        val currentIdx = allModes.indexOf(_rgbLedMode.value)
        val nextIdx = (currentIdx + 1) % allModes.size
        _rgbLedMode.value = allModes[nextIdx]
        showToast("RGB: ${allModes[nextIdx].label}")
    }

    fun setRgbLedSpeed(speed: Float) {
        _rgbLedSpeed.value = speed
    }

    fun setRgbLedBrightness(brightness: Float) {
        _rgbLedBrightness.value = brightness
    }

    fun toggleRgbBeads() {
        _rgbShowBeads.value = !_rgbShowBeads.value
        showToast(if (_rgbShowBeads.value) "LED Diode Beads Visible" else "Smooth Neon Tube")
    }

    fun openModal(modal: ActiveModal) {
        _activeModal.value = modal
    }

    fun closeModal() {
        _activeModal.value = ActiveModal.NONE
    }

    fun toggleFavorite(song: Song) {
        val updated = _songs.value.map {
            if (it.id == song.id) it.copy(isFavorite = !it.isFavorite) else it
        }
        _songs.value = updated
    }

    fun deleteSong(song: Song) {
        val updated = _songs.value.filter { it.id != song.id }
        _songs.value = updated
        showToast("Removed \"${song.title}\"")
    }

    fun addImportedAudioFiles(uris: List<Uri>, context: Context) {
        viewModelScope.launch {
            val newSongs = mutableListOf<Song>()
            val neonColors = listOf(
                Pair(Color(0xFF00EAFF), Color(0xFFFF2BD6)),
                Pair(Color(0xFF8B5CFF), Color(0xFF00EAFF)),
                Pair(Color(0xFFFF2BD6), Color(0xFFFFA500)),
                Pair(Color(0xFF00FF88), Color(0xFF00EAFF)),
                Pair(Color(0xFFFFE600), Color(0xFFFF2BD6))
            )

            for (uri in uris) {
                try {
                    val retriever = MediaMetadataRetriever()
                    retriever.setDataSource(context, uri)

                    val title = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_TITLE)
                        ?: uri.lastPathSegment?.substringAfterLast('/')?.substringBeforeLast('.')
                        ?: "Audio Track"
                    val artist = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ARTIST) ?: "Unknown Artist"
                    val album = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_ALBUM) ?: "Local Audio"
                    val genre = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_GENRE) ?: "Electronic"
                    val durStr = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                    val durationMs = durStr?.toLongOrNull() ?: 180000L
                    retriever.release()

                    val colorPair = neonColors[Random.nextInt(neonColors.size)]

                    val newSong = Song(
                        id = "user_${System.currentTimeMillis()}_${Random.nextInt(1000)}",
                        title = title,
                        artist = artist,
                        album = album,
                        durationMs = durationMs,
                        uriString = uri.toString(),
                        isBuiltIn = false,
                        genre = genre,
                        format = "AUDIO • LOCAL",
                        primaryColor = colorPair.first,
                        secondaryColor = colorPair.second,
                        lyrics = listOf(
                            LyricLine(0L, "♪ $title ♪"),
                            LyricLine(durationMs / 4, "Artist: $artist"),
                            LyricLine(durationMs / 2, "Album: $album"),
                            LyricLine((durationMs * 3) / 4, "Enjoy the Neon Wave experience ✦")
                        )
                    )
                    newSongs.add(newSong)
                } catch (e: Exception) {
                    Log.e("NeonPlayerVM", "Error parsing URI: $uri", e)
                }
            }

            if (newSongs.isNotEmpty()) {
                _songs.value = _songs.value + newSongs
                showToast("Added ${newSongs.size} song(s) to Library!")
            }
        }
    }

    fun showToast(msg: String) {
        _toastMessage.value = msg
    }

    fun clearToast() {
        _toastMessage.value = null
    }

    override fun onCleared() {
        super.onCleared()
        audioPlayer.release()
    }
}
