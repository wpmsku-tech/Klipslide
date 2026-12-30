package com.example.engine

import android.content.Context
import android.media.*
import android.net.Uri
import com.example.data.Catalogs
import com.example.model.BuiltInMusicTrack
import com.example.model.MusicSelection
import com.example.model.SynthWaveType
import kotlinx.coroutines.*
import java.nio.ByteOrder
import kotlin.math.*

class AudioSynthEngine(private val context: Context) {

    companion object {
        const val SAMPLE_RATE = 44100
    }

    private var previewJob: Job? = null
    private var mediaPlayer: MediaPlayer? = null
    private var audioTrack: AudioTrack? = null

    fun startPlayback(
        scope: CoroutineScope,
        selection: MusicSelection,
        startTimeSec: Float,
        volume: Float,
        fadeInOut: Boolean,
        totalDurationSec: Float
    ) {
        stopPlayback()
        when (selection) {
            MusicSelection.None -> Unit
            is MusicSelection.BuiltIn -> {
                val track = Catalogs.BUILT_IN_MUSIC_TRACKS.find { it.id == selection.trackId } ?: return
                startSynthStream(scope, track, startTimeSec, volume, fadeInOut, totalDurationSec)
            }
            is MusicSelection.LocalFile -> {
                startLocalPlayer(Uri.parse(selection.uriString), startTimeSec, volume)
            }
        }
    }

    fun updateVolume(volume: Float) {
        val v = volume.coerceIn(0f, 1f)
        mediaPlayer?.setVolume(v, v)
        audioTrack?.setVolume(v)
    }

    fun stopPlayback() {
        previewJob?.cancel()
        previewJob = null
        try {
            audioTrack?.pause()
            audioTrack?.flush()
            audioTrack?.release()
        } catch (_: Exception) {
        }
        audioTrack = null

        try {
            mediaPlayer?.stop()
            mediaPlayer?.release()
        } catch (_: Exception) {
        }
        mediaPlayer = null
    }

    private fun startLocalPlayer(uri: Uri, startTimeSec: Float, volume: Float) {
        try {
            val mp = MediaPlayer().apply {
                setAudioAttributes(
                    AudioAttributes.Builder()
                        .setUsage(AudioAttributes.USAGE_MEDIA)
                        .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                        .build()
                )
                setDataSource(context, uri)
                isLooping = true
                val v = volume.coerceIn(0f, 1f)
                setVolume(v, v)
                prepare()
                if (duration > 0) {
                    seekTo(((startTimeSec * 1000f).toInt()) % duration)
                }
                start()
            }
            mediaPlayer = mp
        } catch (_: Exception) {
            mediaPlayer = null
        }
    }

    private fun startSynthStream(
        scope: CoroutineScope,
        track: BuiltInMusicTrack,
        startTimeSec: Float,
        volume: Float,
        fadeInOut: Boolean,
        totalDurationSec: Float
    ) {
        val minBuf = AudioTrack.getMinBufferSize(
            SAMPLE_RATE,
            AudioFormat.CHANNEL_OUT_MONO,
            AudioFormat.ENCODING_PCM_16BIT
        ).coerceAtLeast(4096)

        val at = AudioTrack.Builder()
            .setAudioAttributes(
                AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_MEDIA)
                    .setContentType(AudioAttributes.CONTENT_TYPE_MUSIC)
                    .build()
            )
            .setAudioFormat(
                AudioFormat.Builder()
                    .setSampleRate(SAMPLE_RATE)
                    .setEncoding(AudioFormat.ENCODING_PCM_16BIT)
                    .setChannelMask(AudioFormat.CHANNEL_OUT_MONO)
                    .build()
            )
            .setBufferSizeInBytes(minBuf)
            .setTransferMode(AudioTrack.MODE_STREAM)
            .build()

        at.setVolume(volume.coerceIn(0f, 1f))
        at.play()
        audioTrack = at

        previewJob = scope.launch(Dispatchers.Default) {
            val chunkSamples = 1024
            val buffer = ShortArray(chunkSamples)
            var sampleCursor = (startTimeSec * SAMPLE_RATE).toLong().coerceAtLeast(0L)
            while (isActive) {
                fillSynthSamples(
                    track = track,
                    startSampleIndex = sampleCursor,
                    out = buffer,
                    volume = 1f, // AudioTrack handles live volume
                    fadeInOut = fadeInOut,
                    totalDurationSec = totalDurationSec
                )
                val written = at.write(buffer, 0, chunkSamples)
                if (written < 0) break
                sampleCursor += chunkSamples
            }
        }
    }

    fun generateExportPcm(
        selection: MusicSelection,
        totalDurationSec: Float,
        volume: Float,
        fadeInOut: Boolean
    ): ShortArray? {
        val totalSamples = (totalDurationSec * SAMPLE_RATE).toInt().coerceAtLeast(SAMPLE_RATE)
        return when (selection) {
            MusicSelection.None -> null
            is MusicSelection.BuiltIn -> {
                val track = Catalogs.BUILT_IN_MUSIC_TRACKS.find { it.id == selection.trackId } ?: return null
                val out = ShortArray(totalSamples)
                fillSynthSamples(track, 0L, out, volume, fadeInOut, totalDurationSec)
                out
            }
            is MusicSelection.LocalFile -> {
                decodeLocalAudioToMonoPcm(
                    uri = Uri.parse(selection.uriString),
                    targetSamples = totalSamples,
                    volume = volume,
                    fadeInOut = fadeInOut,
                    totalDurationSec = totalDurationSec
                )
            }
        }
    }

    private fun fillSynthSamples(
        track: BuiltInMusicTrack,
        startSampleIndex: Long,
        out: ShortArray,
        volume: Float,
        fadeInOut: Boolean,
        totalDurationSec: Float
    ) {
        val beatSec = 60.0 / track.bpm.toDouble()
        val scale = track.scaleSemitones
        val base = track.baseFreqHz.toDouble()
        val chordRoots = intArrayOf(0, 4, 3, 2) // ambient progression indices in scale

        for (i in out.indices) {
            val idx = startSampleIndex + i
            val t = idx.toDouble() / SAMPLE_RATE.toDouble()
            val beatPos = t / beatSec
            val barIdx = (beatPos / 4.0).toInt()
            val beatInBar = beatPos % 4.0
            val chordIdx = chordRoots[barIdx % chordRoots.size]

            val rootSemitone = scale[chordIdx % scale.size]
            val fifthSemitone = scale[(chordIdx + 2) % scale.size]
            val colorSemitone = scale[(chordIdx + 4) % scale.size]

            val fRoot = base * 2.0.pow(rootSemitone / 12.0)
            val fFifth = base * 2.0.pow(fifthSemitone / 12.0)
            val fColor = base * 2.0.pow(colorSemitone / 12.0)
            val melStep = (beatPos * 2.0).toInt()
            val fMel = base * 2.0 * 2.0.pow(scale[(melStep + barIdx) % scale.size] / 12.0)

            val notePhase = (beatPos * 2.0) % 1.0
            val pluckEnv = exp(-notePhase * 4.5) * min(1.0, notePhase * 24.0)
            val padEnv = 0.72 + 0.28 * sin(2.0 * PI * (beatInBar / 4.0) - PI / 2.0)

            var sample = when (track.waveType) {
                SynthWaveType.WARM_PAD -> {
                    0.35 * padEnv * sin(2.0 * PI * fRoot * t) +
                        0.22 * padEnv * sin(2.0 * PI * fFifth * t + 0.4) +
                        0.16 * padEnv * sin(2.0 * PI * fColor * t) +
                        0.20 * pluckEnv * sin(2.0 * PI * fMel * t)
                }
                SynthWaveType.SYNTHWAVE_PULSE -> {
                    val bass = if (sin(2.0 * PI * (fRoot * 0.5) * t) > 0) 0.25 else -0.25
                    val bassEnv = exp(-((beatPos * 2.0) % 1.0) * 5.0)
                    0.32 * bass * bassEnv +
                        0.26 * padEnv * sin(2.0 * PI * fFifth * t) +
                        0.25 * pluckEnv * sin(2.0 * PI * fMel * t)
                }
                SynthWaveType.SOFT_BELL -> {
                    0.30 * padEnv * sin(2.0 * PI * fRoot * t) +
                        0.34 * pluckEnv * (sin(2.0 * PI * fMel * t) + 0.35 * sin(4.0 * PI * fMel * t))
                }
                SynthWaveType.OCEAN_DRONE -> {
                    val lfo = 0.5 + 0.5 * sin(2.0 * PI * 0.12 * t)
                    0.40 * lfo * sin(2.0 * PI * (fRoot * 0.5) * t) +
                        0.28 * sin(2.0 * PI * fRoot * t) +
                        0.18 * (1.0 - lfo) * sin(2.0 * PI * fFifth * t)
                }
                SynthWaveType.PLUCK_MIST -> {
                    0.28 * padEnv * sin(2.0 * PI * fRoot * t) +
                        0.32 * pluckEnv * sin(2.0 * PI * fMel * t) +
                        0.16 * pluckEnv * sin(2.0 * PI * (fColor * 2.0) * t)
                }
                SynthWaveType.LOFI_CHORD -> {
                    val wobble = 1.0 + 0.003 * sin(2.0 * PI * 1.4 * t)
                    0.30 * padEnv * sin(2.0 * PI * fRoot * wobble * t) +
                        0.22 * padEnv * sin(2.0 * PI * fFifth * wobble * t) +
                        0.20 * padEnv * sin(2.0 * PI * fColor * wobble * t) +
                        0.16 * pluckEnv * sin(2.0 * PI * fMel * t)
                }
                SynthWaveType.SHIMMER_ARP -> {
                    val arpPhase = (beatPos * 4.0) % 1.0
                    val arpEnv = exp(-arpPhase * 4.0) * min(1.0, arpPhase * 30.0)
                    0.24 * padEnv * sin(2.0 * PI * fRoot * t) +
                        0.36 * arpEnv * sin(2.0 * PI * fMel * t)
                }
                SynthWaveType.SPACE_PAD -> {
                    0.34 * padEnv * sin(2.0 * PI * fRoot * t) +
                        0.24 * sin(2.0 * PI * (fFifth * 1.002) * t) +
                        0.20 * sin(2.0 * PI * fColor * t)
                }
                SynthWaveType.FOLK_FIFTHS -> {
                    0.30 * padEnv * sin(2.0 * PI * fRoot * t) +
                        0.26 * padEnv * sin(2.0 * PI * fFifth * t) +
                        0.28 * pluckEnv * sin(2.0 * PI * fMel * t)
                }
                SynthWaveType.CLEAN_PIANO -> {
                    val pianoEnv = exp(-notePhase * 3.2) * min(1.0, notePhase * 40.0)
                    0.28 * padEnv * sin(2.0 * PI * fRoot * t) +
                        0.38 * pianoEnv * (sin(2.0 * PI * fMel * t) + 0.25 * sin(4.0 * PI * fMel * t))
                }
            }

            var fadeMul = 1.0
            if (fadeInOut && totalDurationSec > 1.5f) {
                val fadeLen = min(1.2, totalDurationSec * 0.2)
                if (t < fadeLen) fadeMul *= (t / fadeLen)
                val remain = totalDurationSec - t
                if (remain < fadeLen) fadeMul *= (remain / fadeLen).coerceIn(0.0, 1.0)
            }

            val finalVal = tanh(sample * 1.2) * volume * fadeMul * 0.75
            out[i] = (finalVal * 32767.0).toInt().coerceIn(-32767, 32767).toShort()
        }
    }

    private fun decodeLocalAudioToMonoPcm(
        uri: Uri,
        targetSamples: Int,
        volume: Float,
        fadeInOut: Boolean,
        totalDurationSec: Float
    ): ShortArray? {
        val extractor = MediaExtractor()
        var codec: MediaCodec? = null
        return try {
            extractor.setDataSource(context, uri, null)
            var audioTrackIndex = -1
            var format: MediaFormat? = null
            for (i in 0 until extractor.trackCount) {
                val f = extractor.getTrackFormat(i)
                val mime = f.getString(MediaFormat.KEY_MIME) ?: ""
                if (mime.startsWith("audio/")) {
                    audioTrackIndex = i
                    format = f
                    break
                }
            }
            if (audioTrackIndex < 0 || format == null) return null

            extractor.selectTrack(audioTrackIndex)
            val mime = format.getString(MediaFormat.KEY_MIME) ?: return null
            val srcRate = format.getInteger(MediaFormat.KEY_SAMPLE_RATE)
            val srcChannels = format.getInteger(MediaFormat.KEY_CHANNEL_COUNT).coerceAtLeast(1)

            codec = MediaCodec.createDecoderByType(mime)
            codec.configure(format, null, null, 0)
            codec.start()

            val decodedMono = ArrayList<Short>(min(targetSamples, SAMPLE_RATE * 30))
            val info = MediaCodec.BufferInfo()
            var inputDone = false
            var outputDone = false
            val maxSourceSamplesNeeded = ((targetSamples.toLong() * srcRate) / SAMPLE_RATE).toInt() + srcRate

            while (!outputDone && decodedMono.size < maxSourceSamplesNeeded) {
                if (!inputDone) {
                    val inIdx = codec.dequeueInputBuffer(5000)
                    if (inIdx >= 0) {
                        val inBuf = codec.getInputBuffer(inIdx)!!
                        val sampleSize = extractor.readSampleData(inBuf, 0)
                        if (sampleSize < 0) {
                            codec.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            inputDone = true
                        } else {
                            codec.queueInputBuffer(inIdx, 0, sampleSize, extractor.sampleTime, 0)
                            extractor.advance()
                        }
                    }
                }

                val outIdx = codec.dequeueOutputBuffer(info, 5000)
                if (outIdx >= 0) {
                    val outBuf = codec.getOutputBuffer(outIdx)
                    if (outBuf != null && info.size > 0) {
                        outBuf.position(info.offset)
                        outBuf.limit(info.offset + info.size)
                        val shortBuf = outBuf.order(ByteOrder.LITTLE_ENDIAN).asShortBuffer()
                        val frameShorts = ShortArray(shortBuf.remaining())
                        shortBuf.get(frameShorts)
                        var idx = 0
                        while (idx + srcChannels - 1 < frameShorts.size) {
                            var sum = 0
                            for (c in 0 until srcChannels) {
                                sum += frameShorts[idx + c]
                            }
                            decodedMono.add((sum / srcChannels).toShort())
                            idx += srcChannels
                        }
                    }
                    codec.releaseOutputBuffer(outIdx, false)
                    if ((info.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                        outputDone = true
                    }
                }
            }

            if (decodedMono.isEmpty()) return null

            // Resample & loop to targetSamples at 44100Hz
            val out = ShortArray(targetSamples)
            val ratio = srcRate.toDouble() / SAMPLE_RATE.toDouble()
            for (i in 0 until targetSamples) {
                val srcPos = (i * ratio) % decodedMono.size
                val s0 = decodedMono[srcPos.toInt()]
                val t = i.toDouble() / SAMPLE_RATE.toDouble()
                var fadeMul = 1.0
                if (fadeInOut && totalDurationSec > 1.5f) {
                    val fadeLen = min(1.2, totalDurationSec * 0.2)
                    if (t < fadeLen) fadeMul *= (t / fadeLen)
                    val remain = totalDurationSec - t
                    if (remain < fadeLen) fadeMul *= (remain / fadeLen).coerceIn(0.0, 1.0)
                }
                out[i] = (s0 * volume * fadeMul).toInt().coerceIn(-32767, 32767).toShort()
            }
            out
        } catch (_: Exception) {
            null
        } finally {
            try {
                codec?.stop()
                codec?.release()
            } catch (_: Exception) {
            }
            try {
                extractor.release()
            } catch (_: Exception) {
            }
        }
    }
}
