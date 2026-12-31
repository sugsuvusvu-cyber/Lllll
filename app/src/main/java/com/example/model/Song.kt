package com.example.model

import androidx.compose.ui.graphics.Color

data class LyricLine(
    val timestampMs: Long,
    val text: String
)

data class Song(
    val id: String,
    val title: String,
    val artist: String,
    val album: String = "Neon Wave Sessions",
    val durationMs: Long,
    val uriString: String? = null,
    val isBuiltIn: Boolean = true,
    val builtInTrackIndex: Int = 0,
    val lyrics: List<LyricLine> = emptyList(),
    val genre: String = "Synthwave",
    val bpm: Int = 120,
    val format: String = "FLAC 24-bit",
    val primaryColor: Color = Color(0xFF00EAFF),
    val secondaryColor: Color = Color(0xFFFF2BD6),
    val isFavorite: Boolean = false
)

enum class VisualizerMode(val label: String) {
    BARS("BARS"),
    WAVE("WAVE"),
    CIRCLE("CIRCLE"),
    LIQUID("LIQUID")
}

enum class RgbLedMode(val label: String, val description: String, val icon: String) {
    RAINBOW_CHASE("Rainbow Chase", "Addressable rainbow chasing LED diodes", "🌈"),
    BEAT_STROBE("Beat Strobe", "Pulsing multi-color strobe reacting to audio beat", "⚡"),
    CYBER_PULSE("Cyber Pulse", "Deep cyber neon cyan, magenta & purple pulse", "🔮"),
    COLOR_WAVE("Color Wave", "Smooth dynamic chromatic wave sequence", "🌊"),
    PRISM_GLOW("Prism Glow", "Prismatic RGB ambient underglow", "✨"),
    STATIC_GLOW("Solid RGB", "Vibrant ambient backlight illumination", "💡"),
    OFF("Lights Off", "Turn off RGB LED light animations", "⏻")
}

enum class RepeatMode {
    OFF,
    ALL,
    ONE
}

data class EqualizerBand(
    val frequencyLabel: String,
    val centerFreqHz: Int,
    val gainDb: Float // -12f to +12f
)

data class EqualizerPreset(
    val name: String,
    val gains: List<Float> // 10 values for the 10 bands
) {
    companion object {
        val FLAT = EqualizerPreset("FLAT", listOf(0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f, 0f))
        val BASS = EqualizerPreset("BASS", listOf(9f, 8f, 6f, 3f, 1f, 0f, 0f, 0f, 1f, 2f))
        val VOCAL = EqualizerPreset("VOCAL", listOf(-2f, -1f, 0f, 3f, 6f, 7f, 5f, 3f, 1f, 0f))
        val NIGHT = EqualizerPreset("NIGHT", listOf(4f, 3f, 2f, 1f, 0f, 0f, 2f, 4f, 6f, 7f))
        val SYNTHWAVE = EqualizerPreset("SYNTH", listOf(8f, 7f, 4f, 1f, 2f, 4f, 6f, 8f, 7f, 8f))
        val ROCK = EqualizerPreset("ROCK", listOf(6f, 4f, 2f, 0f, -1f, 1f, 3f, 5f, 6f, 7f))
    }
}
