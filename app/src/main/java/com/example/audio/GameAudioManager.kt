package com.example.audio

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.exp
import kotlin.math.sin

class GameAudioManager {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Volatile
    private var musicVolume: Float = 0.45f

    @Volatile
    private var sfxVolume: Float = 0.70f

    @Volatile
    private var isResumed: Boolean = false

    private var ambientJob: Job? = null

    fun setMusicVolume(volume: Float) {
        musicVolume = volume.coerceIn(0f, 1f)
        if (musicVolume <= 0.01f) {
            stopAmbient()
        } else if (isResumed && ambientJob?.isActive != true) {
            startAmbient()
        }
    }

    fun setSfxVolume(volume: Float) {
        sfxVolume = volume.coerceIn(0f, 1f)
    }

    fun onResume() {
        isResumed = true
        if (musicVolume > 0.01f) {
            startAmbient()
        }
    }

    fun onPause() {
        isResumed = false
        stopAmbient()
    }

    fun playUiClick(isConfirm: Boolean = false) {
        val vol = sfxVolume
        if (vol <= 0.01f) return
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val durationMs = if (isConfirm) 190 else 85
                val numSamples = (sampleRate * durationMs) / 1000
                val pcm = ShortArray(numSamples)
                val baseFreq = if (isConfirm) 587.33 else 440.0
                val secondFreq = if (isConfirm) 880.0 else 659.25

                for (i in 0 until numSamples) {
                    val t = i.toDouble() / sampleRate
                    val env = exp(-t * (if (isConfirm) 14.0 else 28.0))
                    val wave = 0.65 * sin(2.0 * PI * baseFreq * t) +
                        0.35 * sin(2.0 * PI * secondFreq * t)
                    pcm[i] = (wave * env * vol * 0.25 * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playStaticPcm(sampleRate, durationMs, pcm)
            }
        }
    }

    fun playSwordSlash() {
        val vol = sfxVolume
        if (vol <= 0.01f) return
        playToneSequence(durationMs = 135, startFreq = 420.0, endFreq = 160.0, amp = vol * 0.28)
    }

    fun playMagicCast() {
        val vol = sfxVolume
        if (vol <= 0.01f) return
        playToneSequence(durationMs = 260, startFreq = 523.25, endFreq = 1046.5, amp = vol * 0.24)
    }

    fun playDialogueAdvance() {
        val vol = sfxVolume
        if (vol <= 0.01f) return
        playToneSequence(durationMs = 55, startFreq = 698.46, endFreq = 783.99, amp = vol * 0.14)
    }

    private fun playToneSequence(
        durationMs: Int,
        startFreq: Double,
        endFreq: Double,
        amp: Double
    ) {
        scope.launch {
            runCatching {
                val sampleRate = 22050
                val numSamples = (sampleRate * durationMs) / 1000
                val pcm = ShortArray(numSamples)
                var phase = 0.0
                for (i in 0 until numSamples) {
                    val progress = i.toDouble() / numSamples.coerceAtLeast(1)
                    val freq = startFreq + (endFreq - startFreq) * progress
                    phase += 2.0 * PI * freq / sampleRate
                    val env = (1.0 - progress) * exp(-progress * 2.2)
                    val wave = 0.72 * sin(phase) + 0.28 * sin(phase * 1.5)
                    pcm[i] = (wave * env * amp * Short.MAX_VALUE).toInt()
                        .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                }
                playStaticPcm(sampleRate, durationMs, pcm)
            }
        }
    }

    private suspend fun playStaticPcm(sampleRate: Int, durationMs: Int, pcm: ShortArray) {
        val minBuf = AudioTrack.getMinBufferSize(
            sampleRate,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        )
        val track = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(sampleRate)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(maxOf(minBuf, pcm.size * 2))
            .setTransferMode(AudioTrack.MODE_STATIC)
            .build()

        track.write(pcm, 0, pcm.size)
        track.play()
        kotlinx.coroutines.delay(durationMs.toLong() + 30L)
        track.stop()
        track.release()
    }

    private fun startAmbient() {
        if (ambientJob?.isActive == true) return
        ambientJob = scope.launch {
            runCatching {
                val sampleRate = 22050
                val chunkSamples = sampleRate / 4 // 250ms chunks
                val minBuf = AudioTrack.getMinBufferSize(
                    sampleRate,
                    AudioFormat.CHANNEL_OUT_MONO,
                    AudioFormat.ENCODING_PCM_16BIT
                )
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_GAME)
                            .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setSampleRate(sampleRate)
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(maxOf(minBuf, chunkSamples * 4))
                    .setTransferMode(AudioTrack.MODE_STREAM)
                    .build()

                track.play()
                val buffer = ShortArray(chunkSamples)
                var sampleIndex = 0L

                // Soft fantasy D-minor9 / A-minor astral drone pad
                while (isActive && isResumed && musicVolume > 0.01f) {
                    val vol = musicVolume * 0.10f
                    for (i in 0 until chunkSamples) {
                        val t = (sampleIndex + i).toDouble() / sampleRate
                        val swell = 0.72 + 0.28 * sin(2.0 * PI * 0.09 * t)
                        val pad = 0.45 * sin(2.0 * PI * 146.83 * t) + // D3
                            0.30 * sin(2.0 * PI * 220.00 * t) +     // A3
                            0.25 * sin(2.0 * PI * 261.63 * t) +     // C4
                            0.18 * sin(2.0 * PI * 329.63 * t)       // E4
                        buffer[i] = (pad * swell * vol * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt()).toShort()
                    }
                    track.write(buffer, 0, chunkSamples)
                    sampleIndex += chunkSamples
                }
                track.stop()
                track.release()
            }
        }
    }

    private fun stopAmbient() {
        ambientJob?.cancel()
        ambientJob = null
    }
}
