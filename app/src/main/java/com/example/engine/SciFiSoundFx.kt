package com.example.engine

import android.media.AudioAttributes
import android.media.AudioFormat
import android.media.AudioTrack
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import kotlin.math.PI
import kotlin.math.sin

/**
 * Lightweight synthesized sci-fi sound FX engine using official Android AudioTrack.
 * Zero external audio assets needed; generates crisp mecha UI chimes & click tones on demand.
 */
class SciFiSoundFx {
    private val sampleRate = 22050
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    @Volatile
    var enabled: Boolean = true

    fun playClick() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(1100f, 1500f, 28, 0.22f)
            )
        )
    }

    fun playModeSwitch(isDiablo: Boolean) {
        if (!enabled) return
        if (isDiablo) {
            playToneSequence(
                listOf(
                    ToneSpec(220f, 440f, 90, 0.28f),
                    ToneSpec(440f, 880f, 120, 0.30f),
                    ToneSpec(660f, 1320f, 140, 0.24f)
                )
            )
        } else {
            playToneSequence(
                listOf(
                    ToneSpec(580f, 780f, 65, 0.22f),
                    ToneSpec(780f, 1040f, 80, 0.20f)
                )
            )
        }
    }

    fun playBootChime() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(320f, 480f, 90, 0.20f),
                ToneSpec(480f, 720f, 90, 0.22f),
                ToneSpec(720f, 1080f, 160, 0.24f)
            )
        )
    }

    fun playRadarComplete() {
        if (!enabled) return
        playToneSequence(
            listOf(
                ToneSpec(880f, 1175f, 75, 0.20f),
                ToneSpec(1175f, 1760f, 130, 0.22f)
            )
        )
    }

    private data class ToneSpec(
        val startHz: Float,
        val endHz: Float,
        val durationMs: Int,
        val gain: Float
    )

    private fun playToneSequence(specs: List<ToneSpec>) {
        scope.launch {
            runCatching {
                val totalSamples = specs.sumOf { (sampleRate * it.durationMs) / 1000 }
                val pcm = ShortArray(totalSamples)
                var offset = 0
                var phase = 0.0

                for (spec in specs) {
                    val count = (sampleRate * spec.durationMs) / 1000
                    for (i in 0 until count) {
                        val t = i.toFloat() / count.coerceAtLeast(1)
                        val freq = spec.startHz + (spec.endHz - spec.startHz) * t
                        // Smooth attack/release envelope to avoid speaker clicks
                        val env = when {
                            t < 0.12f -> t / 0.12f
                            t > 0.78f -> (1f - t) / 0.22f
                            else -> 1f
                        }
                        phase += 2.0 * PI * freq / sampleRate
                        val sample = (sin(phase) * env * spec.gain * Short.MAX_VALUE).toInt()
                            .coerceIn(Short.MIN_VALUE.toInt(), Short.MAX_VALUE.toInt())
                        pcm[offset + i] = sample.toShort()
                    }
                    offset += count
                }

                val byteSize = pcm.size * 2
                val track = AudioTrack.Builder()
                    .setAudioAttributes(
                        AudioAttributes.Builder()
                            .setUsage(AudioAttributes.USAGE_ASSISTANCE_SONIFICATION)
                            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                            .build()
                    )
                    .setAudioFormat(
                        AudioFormat.Builder()
                            .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                            .setSampleRate(sampleRate)
                            .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                            .build()
                    )
                    .setBufferSizeInBytes(byteSize)
                    .setTransferMode(AudioTrack.MODE_STATIC)
                    .build()

                track.write(pcm, 0, pcm.size)
                track.play()
                val sleepMs = specs.sumOf { it.durationMs.toLong() } + 80L
                Thread.sleep(sleepMs)
                track.release()
            }
        }
    }
}
