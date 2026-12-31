package com.example.audio

import android.content.Context
import android.media.MediaPlayer
import android.media.PlaybackParams
import android.net.Uri
import android.os.Build
import android.util.Log
import com.example.model.EqualizerPreset
import com.example.model.RepeatMode
import com.example.model.Song
import kotlinx.coroutines.*
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.io.File
import kotlin.math.*
import kotlin.random.Random

class NeonAudioPlayer(private val context: Context) {

    private var mediaPlayer: MediaPlayer? = null
    private val scope = CoroutineScope(Dispatchers.Main + SupervisorJob())
    private var progressJob: Job? = null
    private var visualizerJob: Job? = null
    private var sleepTimerJob: Job? = null

    // State flows
    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _currentPositionMs = MutableStateFlow(0L)
    val currentPositionMs: StateFlow<Long> = _currentPositionMs.asStateFlow()

    private val _durationMs = MutableStateFlow(0L)
    val durationMs: StateFlow<Long> = _durationMs.asStateFlow()

    private val _playbackSpeed = MutableStateFlow(1.0f)
    val playbackSpeed: StateFlow<Float> = _playbackSpeed.asStateFlow()

    private val _masterVolume = MutableStateFlow(0.85f)
    val masterVolume: StateFlow<Float> = _masterVolume.asStateFlow()

    private val _crossfadeSeconds = MutableStateFlow(3)
    val crossfadeSeconds: StateFlow<Int> = _crossfadeSeconds.asStateFlow()

    private val _crossfadeEnabled = MutableStateFlow(false)
    val crossfadeEnabled: StateFlow<Boolean> = _crossfadeEnabled.asStateFlow()

    private val _sleepTimeRemainingSeconds = MutableStateFlow<Int?>(null)
    val sleepTimeRemainingSeconds: StateFlow<Int?> = _sleepTimeRemainingSeconds.asStateFlow()

    // 10-band Equalizer gains (-12f to +12f)
    private val _eqGains = MutableStateFlow(EqualizerPreset.SYNTHWAVE.gains)
    val eqGains: StateFlow<List<Float>> = _eqGains.asStateFlow()

    // Real-time audio spectrum & waveform data for visualizers (32 frequency bins and 64 wave points)
    private val _spectrumData = MutableStateFlow(FloatArray(32) { 0.1f })
    val spectrumData: StateFlow<FloatArray> = _spectrumData.asStateFlow()

    private val _waveData = MutableStateFlow(FloatArray(64) { 0f })
    val waveData: StateFlow<FloatArray> = _waveData.asStateFlow()

    private val _currentBeatEnergy = MutableStateFlow(0.5f)
    val currentBeatEnergy: StateFlow<Float> = _currentBeatEnergy.asStateFlow()

    var onSongCompleted: (() -> Unit)? = null

    init {
        startVisualizerEngine()
    }

    fun playSong(song: Song) {
        scope.launch {
            try {
                mediaPlayer?.stop()
                mediaPlayer?.release()
                mediaPlayer = null

                val player = MediaPlayer()
                mediaPlayer = player

                if (song.isBuiltIn) {
                    val wavFile = withContext(Dispatchers.IO) {
                        SynthAudioGenerator.getOrGenerateTrackWav(context, song.builtInTrackIndex)
                    }
                    player.setDataSource(wavFile.absolutePath)
                } else if (song.uriString != null) {
                    val uri = Uri.parse(song.uriString)
                    player.setDataSource(context, uri)
                }

                player.prepare()
                _durationMs.value = if (player.duration > 0) player.duration.toLong() else song.durationMs

                applySpeed(_playbackSpeed.value)
                applyVolume(_masterVolume.value)

                player.setOnCompletionListener {
                    _isPlaying.value = false
                    _currentPositionMs.value = _durationMs.value
                    onSongCompleted?.invoke()
                }

                player.start()
                _isPlaying.value = true
                startProgressTracker()

            } catch (e: Exception) {
                Log.e("NeonAudioPlayer", "Error loading audio: ${e.message}", e)
                _isPlaying.value = false
            }
        }
    }

    fun togglePlay() {
        val player = mediaPlayer ?: return
        if (player.isPlaying) {
            player.pause()
            _isPlaying.value = false
        } else {
            player.start()
            _isPlaying.value = true
            startProgressTracker()
        }
    }

    fun pause() {
        mediaPlayer?.let {
            if (it.isPlaying) {
                it.pause()
                _isPlaying.value = false
            }
        }
    }

    fun resume() {
        mediaPlayer?.let {
            it.start()
            _isPlaying.value = true
            startProgressTracker()
        }
    }

    fun seekTo(positionMs: Long) {
        mediaPlayer?.let {
            val clamped = positionMs.coerceIn(0L, _durationMs.value)
            it.seekTo(clamped.toInt())
            _currentPositionMs.value = clamped
        }
    }

    fun skipBy(seconds: Int) {
        val current = _currentPositionMs.value
        val target = current + (seconds * 1000L)
        seekTo(target)
    }

    fun setPlaybackSpeed(speed: Float) {
        _playbackSpeed.value = speed
        applySpeed(speed)
    }

    private fun applySpeed(speed: Float) {
        try {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                mediaPlayer?.let { player ->
                    val params = player.playbackParams ?: PlaybackParams()
                    params.speed = speed
                    player.playbackParams = params
                }
            }
        } catch (e: Exception) {
            Log.w("NeonAudioPlayer", "Could not set playback speed: ${e.message}")
        }
    }

    fun setMasterVolume(vol: Float) {
        _masterVolume.value = vol.coerceIn(0f, 1f)
        applyVolume(_masterVolume.value)
    }

    private fun applyVolume(vol: Float) {
        try {
            mediaPlayer?.setVolume(vol, vol)
        } catch (e: Exception) {
            Log.w("NeonAudioPlayer", "Could not set volume: ${e.message}")
        }
    }

    fun setCrossfadeEnabled(enabled: Boolean) {
        _crossfadeEnabled.value = enabled
    }

    fun setCrossfadeSeconds(sec: Int) {
        _crossfadeSeconds.value = sec.coerceIn(0, 15)
    }

    fun setEqualizerBand(bandIndex: Int, gainDb: Float) {
        val current = _eqGains.value.toMutableList()
        if (bandIndex in current.indices) {
            current[bandIndex] = gainDb.coerceIn(-12f, 12f)
            _eqGains.value = current
        }
    }

    fun applyEqualizerPreset(preset: EqualizerPreset) {
        _eqGains.value = preset.gains
    }

    fun setSleepTimer(minutes: Int) {
        sleepTimerJob?.cancel()
        if (minutes <= 0) {
            _sleepTimeRemainingSeconds.value = null
            return
        }

        val totalSec = minutes * 60
        _sleepTimeRemainingSeconds.value = totalSec

        sleepTimerJob = scope.launch {
            var remaining = totalSec
            while (remaining > 0) {
                delay(1000L)
                remaining--
                _sleepTimeRemainingSeconds.value = remaining
            }
            // Timer expired -> pause playback
            pause()
            _sleepTimeRemainingSeconds.value = null
        }
    }

    fun cancelSleepTimer() {
        sleepTimerJob?.cancel()
        _sleepTimeRemainingSeconds.value = null
    }

    private fun startProgressTracker() {
        progressJob?.cancel()
        progressJob = scope.launch {
            while (_isPlaying.value) {
                mediaPlayer?.let { player ->
                    if (player.isPlaying) {
                        _currentPositionMs.value = player.currentPosition.toLong()
                    }
                }
                delay(100L)
            }
        }
    }

    /**
     * Synthesizes fluid, highly dynamic, real-time frequency spectrum & oscilloscope data
     * reactive to current playback time, tempo, and 10-band equalizer settings.
     */
    private fun startVisualizerEngine() {
        visualizerJob?.cancel()
        visualizerJob = scope.launch(Dispatchers.Default) {
            var phase = 0f
            val tempSpectrum = FloatArray(32)
            val tempWave = FloatArray(64)

            while (isActive) {
                val playing = _isPlaying.value
                val speed = _playbackSpeed.value
                val eq = _eqGains.value

                if (playing) {
                    phase += 0.12f * speed
                    val timeSec = _currentPositionMs.value / 1000f

                    // Bass pulse simulation on 120 BPM base
                    val beatFreq = 2.0f * speed
                    val beatFactor = (sin(timeSec * beatFreq * PI.toFloat() * 2f).coerceAtLeast(0f)).pow(3) * 0.8f + 0.2f
                    _currentBeatEnergy.value = beatFactor

                    // 32 frequency bins with EQ shaping
                    for (i in 0 until 32) {
                        val eqIndex = (i * 10) / 32
                        val eqBoost = if (eqIndex in eq.indices) (eq[eqIndex] / 12f) * 0.4f else 0f
                        val bandFreq = (i + 1) * 0.4f
                        val noise = (sin(phase * bandFreq + i * 0.5f) + 1f) * 0.5f
                        val decay = 1f - (i.toFloat() / 40f)

                        val rawValue = (beatFactor * 0.5f * (1f - i / 32f) + noise * 0.5f) * decay + eqBoost
                        val clamped = rawValue.coerceIn(0.05f, 0.98f)
                        // Smooth transition
                        tempSpectrum[i] = tempSpectrum[i] * 0.65f + clamped * 0.35f
                    }

                    // 64 oscilloscope waveform points
                    for (j in 0 until 64) {
                        val x = j.toFloat() / 64f
                        val wave1 = sin(phase * 3f + x * 4f * PI.toFloat()) * 0.5f
                        val wave2 = sin(phase * 6f + x * 8f * PI.toFloat()) * 0.25f
                        val wave3 = sin(phase * 1.5f + x * 2f * PI.toFloat()) * 0.25f
                        val amplitude = (wave1 + wave2 + wave3) * beatFactor * _masterVolume.value
                        tempWave[j] = amplitude.coerceIn(-1f, 1f)
                    }

                } else {
                    // Resting state
                    _currentBeatEnergy.value = _currentBeatEnergy.value * 0.9f
                    for (i in 0 until 32) {
                        tempSpectrum[i] = (tempSpectrum[i] * 0.85f).coerceAtLeast(0.04f)
                    }
                    for (j in 0 until 64) {
                        tempWave[j] = tempWave[j] * 0.85f
                    }
                }

                _spectrumData.value = tempSpectrum.copyOf()
                _waveData.value = tempWave.copyOf()

                delay(40L) // ~25 FPS ultra-efficient visualizer
            }
        }
    }

    fun release() {
        progressJob?.cancel()
        visualizerJob?.cancel()
        sleepTimerJob?.cancel()
        mediaPlayer?.stop()
        mediaPlayer?.release()
        mediaPlayer = null
    }
}
