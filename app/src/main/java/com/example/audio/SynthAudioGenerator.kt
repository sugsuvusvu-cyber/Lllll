package com.example.audio

import android.content.Context
import java.io.File
import java.io.FileOutputStream
import java.nio.ByteBuffer
import java.nio.ByteOrder
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

/**
 * Fast, optimized dynamic electronic Synthwave audio generator with instant WAV synthesis.
 */
object SynthAudioGenerator {

    private const val SAMPLE_RATE = 22050 // Fast generation, crisp retro synth fidelity
    private const val NUM_CHANNELS = 2 // Stereo

    fun getOrGenerateTrackWav(context: Context, trackIndex: Int): File {
        val fileName = "neon_synth_track_v2_$trackIndex.wav"
        val file = File(context.cacheDir, fileName)
        if (file.exists() && file.length() > 44) {
            return file
        }

        val durationSeconds = when (trackIndex) {
            0 -> 32 // Neon Dreams
            1 -> 30 // Midnight Highway
            2 -> 28 // Cyber City Glow
            3 -> 34 // Hyperdrive Overdrive
            else -> 26 // Solar Flare Echo
        }

        val pcmData = generateTrackPcm(trackIndex, durationSeconds)
        writeWavFile(file, pcmData, SAMPLE_RATE, NUM_CHANNELS)
        return file
    }

    private fun generateTrackPcm(trackIndex: Int, durationSeconds: Int): ByteArray {
        val totalSamples = SAMPLE_RATE * durationSeconds
        val buffer = ByteBuffer.allocate(totalSamples * NUM_CHANNELS * 2).order(ByteOrder.LITTLE_ENDIAN)

        val bpm = when (trackIndex) {
            0 -> 120.0
            1 -> 128.0
            2 -> 110.0
            3 -> 138.0
            else -> 96.0
        }
        val beatDuration = 60.0 / bpm
        val sixteenthDuration = beatDuration / 4.0

        val chordProgressions = when (trackIndex) {
            0 -> doubleArrayOf(110.0, 130.81, 146.83, 164.81) // A, C, D, E
            1 -> doubleArrayOf(130.81, 146.83, 164.81, 174.61) // C, D, E, F
            2 -> doubleArrayOf(98.0, 110.0, 123.47, 130.81) // G, A, B, C
            3 -> doubleArrayOf(146.83, 164.81, 174.61, 196.0) // D, E, F, G
            else -> doubleArrayOf(87.31, 98.0, 110.0, 130.81) // F, G, A, C
        }

        val arpNotes = doubleArrayOf(1.0, 1.25, 1.5, 1.75, 2.0, 1.5, 1.25, 1.0)
        val arpStepDuration = sixteenthDuration / 2.0

        var leadPhase = 0.0
        var bassPhase = 0.0
        var padPhase = 0.0

        val twoPi = 2.0 * PI
        val sampleRateInv = 1.0 / SAMPLE_RATE

        for (i in 0 until totalSamples) {
            val t = i * sampleRateInv
            val currentBeat = t / beatDuration
            val currentBar = (currentBeat / 4.0).toInt()
            val chordRoot = chordProgressions[(currentBar % chordProgressions.size)]

            // 1. Kick Drum
            val beatFrac = currentBeat % 1.0
            val kickEnv = exp(-beatFrac * 14.0)
            val kickFreq = 140.0 * exp(-beatFrac * 20.0) + 40.0
            val kickSample = sin(twoPi * kickFreq * beatFrac * beatDuration) * kickEnv * 0.7

            // 2. Snare
            val snareBeat = (currentBeat + 1.0) % 2.0
            val snareEnv = if (snareBeat < 0.5) exp(-snareBeat * 16.0) else 0.0
            val noise = ((i * 1103515245 + 12345) and 0x7FFFFFFF) * (2.0 / 0x7FFFFFFF) - 1.0
            val snareSample = (noise * 0.7 + sin(twoPi * 220.0 * t) * 0.3) * snareEnv * 0.45

            // 3. Bassline
            val sixteenthStep = ((t / sixteenthDuration).toInt()) % 16
            val bassPitch = if (sixteenthStep % 4 == 0) chordRoot else chordRoot * 2.0
            val bassEnv = 1.0 - (t % sixteenthDuration) / sixteenthDuration
            bassPhase += twoPi * (bassPitch * 0.5) * sampleRateInv
            val sawBass = 2.0 * ((bassPhase / twoPi) % 1.0) - 1.0
            val sqrBass = if (sin(bassPhase) > 0) 0.5 else -0.5
            val bassSample = (sawBass * 0.6 + sqrBass * 0.4) * bassEnv * 0.4

            // 4. Lead Melody
            val arpIdx = ((t / arpStepDuration).toInt()) % arpNotes.size
            val leadPitch = chordRoot * 2.0 * arpNotes[arpIdx]
            val leadEnv = exp(-((t % arpStepDuration) / arpStepDuration) * 5.0)
            leadPhase += twoPi * leadPitch * sampleRateInv
            val leadSaw = 2.0 * ((leadPhase / twoPi) % 1.0) - 1.0
            val leadSample = leadSaw * leadEnv * 0.3

            // 5. Pad
            padPhase += twoPi * chordRoot * sampleRateInv
            val padSample = (sin(padPhase) + sin(padPhase * 1.5) * 0.5) * 0.18

            // Mix
            val left = (kickSample + snareSample * 0.8 + bassSample + leadSample * 0.7 + padSample * 0.9).coerceIn(-1.0, 1.0)
            val right = (kickSample + snareSample * 0.9 + bassSample + leadSample * 0.9 + padSample * 0.8).coerceIn(-1.0, 1.0)

            buffer.putShort((left * 32000.0).toInt().toShort())
            buffer.putShort((right * 32000.0).toInt().toShort())
        }

        return buffer.array()
    }

    private fun writeWavFile(file: File, pcmData: ByteArray, sampleRate: Int, channels: Int) {
        val totalAudioLen = pcmData.size.toLong()
        val totalDataLen = totalAudioLen + 36
        val byteRate = sampleRate * channels * 2

        FileOutputStream(file).use { out ->
            val header = ByteArray(44)
            header[0] = 'R'.code.toByte()
            header[1] = 'I'.code.toByte()
            header[2] = 'F'.code.toByte()
            header[3] = 'F'.code.toByte()
            header[4] = (totalDataLen and 0xffL).toByte()
            header[5] = ((totalDataLen shr 8) and 0xffL).toByte()
            header[6] = ((totalDataLen shr 16) and 0xffL).toByte()
            header[7] = ((totalDataLen shr 24) and 0xffL).toByte()
            header[8] = 'W'.code.toByte()
            header[9] = 'A'.code.toByte()
            header[10] = 'V'.code.toByte()
            header[11] = 'E'.code.toByte()
            header[12] = 'f'.code.toByte()
            header[13] = 'm'.code.toByte()
            header[14] = 't'.code.toByte()
            header[15] = ' '.code.toByte()
            header[16] = 16
            header[17] = 0
            header[18] = 0
            header[19] = 0
            header[20] = 1
            header[21] = 0
            header[22] = channels.toByte()
            header[23] = 0
            header[24] = (sampleRate and 0xff).toByte()
            header[25] = ((sampleRate shr 8) and 0xff).toByte()
            header[26] = ((sampleRate shr 16) and 0xff).toByte()
            header[27] = ((sampleRate shr 24) and 0xff).toByte()
            header[28] = (byteRate and 0xff).toByte()
            header[29] = ((byteRate shr 8) and 0xff).toByte()
            header[30] = ((byteRate shr 16) and 0xff).toByte()
            header[31] = ((byteRate shr 24) and 0xff).toByte()
            header[32] = (channels * 2).toByte()
            header[33] = 0
            header[34] = 16
            header[35] = 0
            header[36] = 'd'.code.toByte()
            header[37] = 'a'.code.toByte()
            header[38] = 't'.code.toByte()
            header[39] = 'a'.code.toByte()
            header[40] = (totalAudioLen and 0xffL).toByte()
            header[41] = ((totalAudioLen shr 8) and 0xffL).toByte()
            header[42] = ((totalAudioLen shr 16) and 0xffL).toByte()
            header[43] = ((totalAudioLen shr 24) and 0xffL).toByte()

            out.write(header)
            out.write(pcmData)
        }
    }
}
