package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.model.LyricLine
import com.example.model.Song

object SampleTracks {

    val defaultTracks: List<Song> = listOf(
        Song(
            id = "track_1",
            title = "NEON DREAMS",
            artist = "Cyber Mirage",
            album = "Outrun 2084",
            durationMs = 60000L,
            isBuiltIn = true,
            builtInTrackIndex = 0,
            genre = "Synthwave",
            bpm = 120,
            format = "SYNTH • 44.1kHz",
            primaryColor = Color(0xFF00EAFF),
            secondaryColor = Color(0xFFFF2BD6),
            lyrics = listOf(
                LyricLine(0L, "♪ Laser grids pulse beneath the digital sky ♪"),
                LyricLine(4000L, "Electric whispers in the chrome-lit night"),
                LyricLine(8500L, "Cruising the highway past holographic towers"),
                LyricLine(13000L, "Neon horizons burning through the dark"),
                LyricLine(18000L, "♪ Synths awaken in the city of sparks ♪"),
                LyricLine(24000L, "Feel the bassline echo in your veins"),
                LyricLine(30000L, "Midnight racers breaking through the rain"),
                LyricLine(36000L, "Static memories, forever we ride"),
                LyricLine(42000L, "Into the retro future side by side"),
                LyricLine(48000L, "♪ Neon dreams will never fade away ♪"),
                LyricLine(54000L, "✦ Glowing in the purple night ✦")
            )
        ),
        Song(
            id = "track_2",
            title = "MIDNIGHT HIGHWAY",
            artist = "Lazer Runner",
            album = "Velocity Core",
            durationMs = 65000L,
            isBuiltIn = true,
            builtInTrackIndex = 1,
            genre = "Retrowave",
            bpm = 128,
            format = "SYNTH • 44.1kHz",
            primaryColor = Color(0xFF8B5CFF),
            secondaryColor = Color(0xFF00EAFF),
            lyrics = listOf(
                LyricLine(0L, "♪ Headlights slicing through the midnight fog ♪"),
                LyricLine(5000L, "The speedometer climbs into the red"),
                LyricLine(10000L, "Tachometer soaring to the beat"),
                LyricLine(16000L, "Endless asphalt stretching ahead"),
                LyricLine(22000L, "♪ Synthesizers screaming in the dark ♪"),
                LyricLine(28000L, "No rearview mirror, no looking back"),
                LyricLine(34000L, "Chasing the dawn on a cybernetic track"),
                LyricLine(40000L, "Turbos spooling in the purple glow"),
                LyricLine(46000L, "Faster than the frequency of time"),
                LyricLine(52000L, "♪ Midnight highway taking us home ♪")
            )
        ),
        Song(
            id = "track_3",
            title = "CYBER CITY GLOW",
            artist = "Tokyo 2099",
            album = "Shinjuku Rain",
            durationMs = 55000L,
            isBuiltIn = true,
            builtInTrackIndex = 2,
            genre = "Darksynth",
            bpm = 110,
            format = "SYNTH • 44.1kHz",
            primaryColor = Color(0xFFFF2BD6),
            secondaryColor = Color(0xFF00EAFF),
            lyrics = listOf(
                LyricLine(0L, "♪ Raindrops reflect on the neon signs ♪"),
                LyricLine(4500L, "Silhouettes moving through cyber lanes"),
                LyricLine(9500L, "Whispers of AI in the rainy breeze"),
                LyricLine(15000L, "Lost in the glow of the mega-screens"),
                LyricLine(21000L, "♪ Subwoofers pulsing under the street ♪"),
                LyricLine(27000L, "Data streams flowing like water"),
                LyricLine(33000L, "We find our sanctuary in the beat"),
                LyricLine(39000L, "A digital romance in the dark"),
                LyricLine(45000L, "♪ Cyber city forever in glow ♪")
            )
        ),
        Song(
            id = "track_4",
            title = "HYPERDRIVE OVERDRIVE",
            artist = "Pulse Velocity",
            album = "Quantum Leap",
            durationMs = 70000L,
            isBuiltIn = true,
            builtInTrackIndex = 3,
            genre = "Future Synth",
            bpm = 138,
            format = "SYNTH • 44.1kHz",
            primaryColor = Color(0xFF00EAFF),
            secondaryColor = Color(0xFF8B5CFF),
            lyrics = listOf(
                LyricLine(0L, "♪ Systems initialized • Thrusters armed ♪"),
                LyricLine(6000L, "Warp gate open, countdown begins"),
                LyricLine(12000L, "Three, two, one — engage hyperdrive!"),
                LyricLine(18000L, "♪ Cosmic frequencies tearing the sky ♪"),
                LyricLine(24000L, "Traveling at the speed of light"),
                LyricLine(30000L, "Stardust trails in our wake"),
                LyricLine(36000L, "Galactic bass shaking the ship"),
                LyricLine(44000L, "We breach the perimeter of sound"),
                LyricLine(52000L, "♪ Infinite overdrive! ♪")
            )
        ),
        Song(
            id = "track_5",
            title = "SOLAR FLARE ECHO",
            artist = "Astral Grid",
            album = "Cosmic Neon",
            durationMs = 50000L,
            isBuiltIn = true,
            builtInTrackIndex = 4,
            genre = "Ambient Neon",
            bpm = 96,
            format = "SYNTH • 44.1kHz",
            primaryColor = Color(0xFFFFA500),
            secondaryColor = Color(0xFFFF2BD6),
            lyrics = listOf(
                LyricLine(0L, "♪ Floating through the stellar breeze ♪"),
                LyricLine(5000L, "Warm solar waves wash over the horizon"),
                LyricLine(11000L, "Echoes of a forgotten radio station"),
                LyricLine(17000L, "Drifting in silent neon orbits"),
                LyricLine(24000L, "♪ Peaceful synths soothing the mind ♪"),
                LyricLine(31000L, "Breathe in the calm stellar light"),
                LyricLine(38000L, "The universe plays its lullaby"),
                LyricLine(45000L, "✦ Rest now in the neon cosmos ✦")
            )
        )
    )
}
