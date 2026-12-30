package com.example.engine

import android.content.ContentValues
import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import android.media.*
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.core.content.FileProvider
import com.example.model.OverlayFont
import com.example.model.SlideSource
import com.example.model.SlideshowProject
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext
import java.io.File
import java.nio.ByteBuffer
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import kotlin.coroutines.coroutineContext
import kotlin.math.max

class VideoExporter(
    private val context: Context,
    private val bitmapManager: BitmapManager,
    private val audioSynthEngine: AudioSynthEngine
) {

    data class ExportResult(
        val fileName: String,
        val uriString: String,
        val resolutionLabel: String
    )

    private data class PendingMuxSample(
        val isVideo: Boolean,
        val data: ByteArray,
        val size: Int,
        val ptsUs: Long,
        val flags: Int
    )

    suspend fun exportToMp4(
        project: SlideshowProject,
        is1080p: Boolean,
        onProgress: (Float, String) -> Unit
    ): ExportResult = withContext(Dispatchers.Default) {
        val (outW, outH) = project.aspectRatio.resolutionFor(is1080p)
        val resLabel = if (is1080p) "1080p (${outW}×${outH})" else "720p (${outW}×${outH})"
        val fps = 30
        val (_, totalDurationSec) = SlideshowRenderer.buildTimeline(project.slides)
        val safeDuration = totalDurationSec.coerceAtLeast(1.5f)
        val totalFrames = (safeDuration * fps).toInt().coerceAtLeast(1)

        val timestamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        val fileName = "KlipSlide_$timestamp.mp4"
        val tempFile = File(context.cacheDir, "export_tmp_$timestamp.mp4")

        // Preload slide bitmaps at target resolution for fast, low-RAM rendering
        onProgress(0.03f, "Menyiapkan aset foto...")
        val maxEdge = max(outW, outH)
        val exportBitmaps = HashMap<String, Bitmap?>()
        val typefaceCache = HashMap<OverlayFont, Typeface?>()
        project.slides.forEach { slide ->
            coroutineContext.ensureActive()
            val key = slide.source.cacheKey()
            if (!exportBitmaps.containsKey(key)) {
                exportBitmaps[key] = bitmapManager.loadBitmapBlocking(slide.source, maxEdge)
            }
        }

        // Prepare audio PCM if selected
        onProgress(0.08f, "Meracik trek audio...")
        val audioPcm: ShortArray? = audioSynthEngine.generateExportPcm(
            selection = project.musicSelection,
            totalDurationSec = safeDuration,
            volume = project.musicVolume,
            fadeInOut = project.musicFadeInOut
        )
        val hasAudio = audioPcm != null && audioPcm.isNotEmpty()

        var videoEncoder: MediaCodec? = null
        var audioEncoder: MediaCodec? = null
        var muxer: MediaMuxer? = null
        val frameBitmap = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888)
        val frameCanvas = Canvas(frameBitmap)
        val pixelArray = IntArray(outW * outH)

        try {
            val videoFormat = MediaFormat.createVideoFormat(MediaFormat.MIMETYPE_VIDEO_AVC, outW, outH).apply {
                setInteger(MediaFormat.KEY_COLOR_FORMAT, MediaCodecInfo.CodecCapabilities.COLOR_FormatYUV420Flexible)
                setInteger(MediaFormat.KEY_BIT_RATE, if (is1080p) 8_000_000 else 4_500_000)
                setInteger(MediaFormat.KEY_FRAME_RATE, fps)
                setInteger(MediaFormat.KEY_I_FRAME_INTERVAL, 2)
            }
            videoEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_VIDEO_AVC).apply {
                configure(videoFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                start()
            }

            if (hasAudio) {
                val audioFormat = MediaFormat.createAudioFormat(
                    MediaFormat.MIMETYPE_AUDIO_AAC,
                    AudioSynthEngine.SAMPLE_RATE,
                    1
                ).apply {
                    setInteger(MediaFormat.KEY_AAC_PROFILE, MediaCodecInfo.CodecProfileLevel.AACObjectLC)
                    setInteger(MediaFormat.KEY_BIT_RATE, 128_000)
                    setInteger(MediaFormat.KEY_MAX_INPUT_SIZE, 16384)
                }
                audioEncoder = MediaCodec.createEncoderByType(MediaFormat.MIMETYPE_AUDIO_AAC).apply {
                    configure(audioFormat, null, null, MediaCodec.CONFIGURE_FLAG_ENCODE)
                    start()
                }
            }

            val activeMuxer = MediaMuxer(tempFile.absolutePath, MediaMuxer.OutputFormat.MUXER_OUTPUT_MPEG_4)
            muxer = activeMuxer
            var videoTrackIndex = -1
            var audioTrackIndex = -1
            var muxerStarted = false
            val pendingSamples = mutableListOf<PendingMuxSample>()

            fun tryStartMuxer() {
                if (!muxerStarted && videoTrackIndex >= 0 && (!hasAudio || audioTrackIndex >= 0)) {
                    activeMuxer.start()
                    muxerStarted = true
                    for (sample in pendingSamples) {
                        val info = MediaCodec.BufferInfo().apply {
                            set(0, sample.size, sample.ptsUs, sample.flags)
                        }
                        val trackIdx = if (sample.isVideo) videoTrackIndex else audioTrackIndex
                        activeMuxer.writeSampleData(trackIdx, ByteBuffer.wrap(sample.data, 0, sample.size), info)
                    }
                    pendingSamples.clear()
                }
            }

            val videoInfo = MediaCodec.BufferInfo()
            val audioInfo = MediaCodec.BufferInfo()
            var videoInputDone = false
            var videoOutputDone = false
            var audioInputDone = !hasAudio
            var audioOutputDone = !hasAudio

            var frameIndex = 0
            var audioSampleCursor = 0
            val audioTotalSamples = audioPcm?.size ?: 0

            while (!videoOutputDone || !audioOutputDone) {
                coroutineContext.ensureActive()

                // Feed Video Frame
                if (!videoInputDone) {
                    val inIdx = videoEncoder.dequeueInputBuffer(5000)
                    if (inIdx >= 0) {
                        if (frameIndex >= totalFrames) {
                            videoEncoder.queueInputBuffer(
                                inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM
                            )
                            videoInputDone = true
                        } else {
                            val timeSec = frameIndex.toFloat() / fps.toFloat()
                            SlideshowRenderer.renderFrame(
                                context = context,
                                canvas = frameCanvas,
                                width = outW,
                                height = outH,
                                project = project,
                                timeSec = timeSec,
                                bitmapProvider = { src, localSec ->
                                    if (src is SlideSource.UserUri && src.isVideo) {
                                        bitmapManager.getVideoFrameBlocking(src.uriString, localSec, maxEdge)
                                            ?: exportBitmaps[src.cacheKey()]
                                    } else {
                                        exportBitmaps[src.cacheKey()]
                                    }
                                },
                                typefaceCache = typefaceCache
                            )
                            frameBitmap.getPixels(pixelArray, 0, outW, 0, 0, outW, outH)

                            val ptsUs = (frameIndex.toLong() * 1_000_000L) / fps.toLong()
                            val inputImage = try { videoEncoder.getInputImage(inIdx) } catch (_: Exception) { null }
                            if (inputImage != null) {
                                fillYuvImageFromArgb(inputImage, pixelArray, outW, outH)
                                inputImage.close()
                                val bufSize = outW * outH * 3 / 2
                                videoEncoder.queueInputBuffer(inIdx, 0, bufSize, ptsUs, 0)
                            } else {
                                val inBuf = videoEncoder.getInputBuffer(inIdx)!!
                                val written = fillNv12BufferFromArgb(inBuf, pixelArray, outW, outH)
                                videoEncoder.queueInputBuffer(inIdx, 0, written, ptsUs, 0)
                            }

                            frameIndex++
                            val pct = 0.10f + 0.85f * (frameIndex.toFloat() / totalFrames.toFloat())
                            onProgress(pct.coerceIn(0.1f, 0.95f), "Merender frame $frameIndex / $totalFrames")
                        }
                    }
                }

                // Drain Video Output
                if (!videoOutputDone) {
                    val outIdx = videoEncoder.dequeueOutputBuffer(videoInfo, 5000)
                    when {
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            videoTrackIndex = muxer.addTrack(videoEncoder.outputFormat)
                            tryStartMuxer()
                        }
                        outIdx >= 0 -> {
                            val outBuf = videoEncoder.getOutputBuffer(outIdx)
                            if (outBuf != null && videoInfo.size > 0 && (videoInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                outBuf.position(videoInfo.offset)
                                outBuf.limit(videoInfo.offset + videoInfo.size)
                                if (muxerStarted) {
                                    muxer.writeSampleData(videoTrackIndex, outBuf, videoInfo)
                                } else {
                                    val copy = ByteArray(videoInfo.size)
                                    outBuf.get(copy)
                                    pendingSamples.add(PendingMuxSample(true, copy, videoInfo.size, videoInfo.presentationTimeUs, videoInfo.flags))
                                }
                            }
                            videoEncoder.releaseOutputBuffer(outIdx, false)
                            if ((videoInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                videoOutputDone = true
                            }
                        }
                    }
                }

                // Feed Audio Samples
                if (hasAudio && audioEncoder != null && !audioInputDone) {
                    val inIdx = audioEncoder.dequeueInputBuffer(3000)
                    if (inIdx >= 0) {
                        if (audioSampleCursor >= audioTotalSamples) {
                            audioEncoder.queueInputBuffer(inIdx, 0, 0, 0L, MediaCodec.BUFFER_FLAG_END_OF_STREAM)
                            audioInputDone = true
                        } else {
                            val inBuf = audioEncoder.getInputBuffer(inIdx)!!
                            inBuf.clear()
                            val maxShorts = inBuf.remaining() / 2
                            val count = minOf(1024, maxShorts, audioTotalSamples - audioSampleCursor)
                            val ptsUs = (audioSampleCursor.toLong() * 1_000_000L) / AudioSynthEngine.SAMPLE_RATE.toLong()
                            for (i in 0 until count) {
                                val s = audioPcm!![audioSampleCursor + i].toInt()
                                inBuf.put((s and 0xFF).toByte())
                                inBuf.put(((s shr 8) and 0xFF).toByte())
                            }
                            audioSampleCursor += count
                            audioEncoder.queueInputBuffer(inIdx, 0, count * 2, ptsUs, 0)
                        }
                    }
                }

                // Drain Audio Output
                if (hasAudio && audioEncoder != null && !audioOutputDone) {
                    val outIdx = audioEncoder.dequeueOutputBuffer(audioInfo, 3000)
                    when {
                        outIdx == MediaCodec.INFO_OUTPUT_FORMAT_CHANGED -> {
                            audioTrackIndex = muxer.addTrack(audioEncoder.outputFormat)
                            tryStartMuxer()
                        }
                        outIdx >= 0 -> {
                            val outBuf = audioEncoder.getOutputBuffer(outIdx)
                            if (outBuf != null && audioInfo.size > 0 && (audioInfo.flags and MediaCodec.BUFFER_FLAG_CODEC_CONFIG) == 0) {
                                outBuf.position(audioInfo.offset)
                                outBuf.limit(audioInfo.offset + audioInfo.size)
                                if (muxerStarted) {
                                    muxer.writeSampleData(audioTrackIndex, outBuf, audioInfo)
                                } else {
                                    val copy = ByteArray(audioInfo.size)
                                    outBuf.get(copy)
                                    pendingSamples.add(PendingMuxSample(false, copy, audioInfo.size, audioInfo.presentationTimeUs, audioInfo.flags))
                                }
                            }
                            audioEncoder.releaseOutputBuffer(outIdx, false)
                            if ((audioInfo.flags and MediaCodec.BUFFER_FLAG_END_OF_STREAM) != 0) {
                                audioOutputDone = true
                            }
                        }
                    }
                }
            }

            onProgress(0.97f, "Menyimpan video ke Galeri...")
            try { muxer.stop() } catch (_: Exception) {}
            try { muxer.release() } catch (_: Exception) {}
            muxer = null

            val savedUri = saveTempMp4ToDevice(tempFile, fileName)
            onProgress(1.0f, "Selesai!")
            ExportResult(fileName = fileName, uriString = savedUri, resolutionLabel = resLabel)
        } finally {
            try { videoEncoder?.stop() } catch (_: Exception) {}
            try { videoEncoder?.release() } catch (_: Exception) {}
            try { audioEncoder?.stop() } catch (_: Exception) {}
            try { audioEncoder?.release() } catch (_: Exception) {}
            try { muxer?.release() } catch (_: Exception) {}
            if (!frameBitmap.isRecycled) frameBitmap.recycle()
            exportBitmaps.values.forEach { bmp ->
                if (bmp != null && !bmp.isRecycled && bitmapManager.getCachedPreview(SlideSource.DemoDrawable("")) != bmp) {
                    // Only recycle bitmaps not held in previewCache; previewCache manages its own lifecycle
                }
            }
            if (tempFile.exists()) {
                tempFile.delete()
            }
        }
    }

    private fun saveTempMp4ToDevice(tempFile: File, fileName: String): String {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val resolver = context.contentResolver
            val values = ContentValues().apply {
                put(MediaStore.Video.Media.DISPLAY_NAME, fileName)
                put(MediaStore.Video.Media.MIME_TYPE, "video/mp4")
                put(MediaStore.Video.Media.RELATIVE_PATH, "${Environment.DIRECTORY_MOVIES}/KlipSlide")
                put(MediaStore.Video.Media.IS_PENDING, 1)
            }
            val uri = resolver.insert(MediaStore.Video.Media.EXTERNAL_CONTENT_URI, values)
            if (uri != null) {
                resolver.openOutputStream(uri)?.use { out ->
                    tempFile.inputStream().use { input -> input.copyTo(out) }
                }
                values.clear()
                values.put(MediaStore.Video.Media.IS_PENDING, 0)
                resolver.update(uri, values, null, null)
                return uri.toString()
            }
        }
        val moviesDir = context.getExternalFilesDir(Environment.DIRECTORY_MOVIES) ?: context.filesDir
        if (!moviesDir.exists()) moviesDir.mkdirs()
        val destFile = File(moviesDir, fileName)
        tempFile.copyTo(destFile, overwrite = true)
        return FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            destFile
        ).toString()
    }

    private fun fillYuvImageFromArgb(image: Image, argb: IntArray, width: Int, height: Int) {
        val planes = image.planes
        val yBuf = planes[0].buffer
        val uBuf = planes[1].buffer
        val vBuf = planes[2].buffer
        val yRowStride = planes[0].rowStride
        val yPixelStride = planes[0].pixelStride
        val uRowStride = planes[1].rowStride
        val uPixelStride = planes[1].pixelStride
        val vRowStride = planes[2].rowStride
        val vPixelStride = planes[2].pixelStride

        for (j in 0 until height) {
            val yRowOffset = j * yRowStride
            val uvRowOffsetU = (j shr 1) * uRowStride
            val uvRowOffsetV = (j shr 1) * vRowStride
            val argbRowOffset = j * width
            for (i in 0 until width) {
                val c = argb[argbRowOffset + i]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF

                val y = ((66 * r + 129 * g + 25 * b + 128) shr 8) + 16
                yBuf.put(yRowOffset + i * yPixelStride, y.coerceIn(0, 255).toByte())

                if ((j and 1) == 0 && (i and 1) == 0) {
                    val u = ((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128
                    val v = ((112 * r - 94 * g - 18 * b + 128) shr 8) + 128
                    val uvCol = i shr 1
                    uBuf.put(uvRowOffsetU + uvCol * uPixelStride, u.coerceIn(0, 255).toByte())
                    vBuf.put(uvRowOffsetV + uvCol * vPixelStride, v.coerceIn(0, 255).toByte())
                }
            }
        }
    }

    private fun fillNv12BufferFromArgb(buffer: ByteBuffer, argb: IntArray, width: Int, height: Int): Int {
        buffer.clear()
        val frameSize = width * height
        var yIndex = 0
        var uvIndex = frameSize
        for (j in 0 until height) {
            for (i in 0 until width) {
                val c = argb[j * width + i]
                val r = (c shr 16) and 0xFF
                val g = (c shr 8) and 0xFF
                val b = c and 0xFF
                val y = (((66 * r + 129 * g + 25 * b + 128) shr 8) + 16).coerceIn(0, 255)
                buffer.put(yIndex++, y.toByte())
                if ((j and 1) == 0 && (i and 1) == 0 && uvIndex + 1 < buffer.capacity()) {
                    val u = (((-38 * r - 74 * g + 112 * b + 128) shr 8) + 128).coerceIn(0, 255)
                    val v = (((112 * r - 94 * g - 18 * b + 128) shr 8) + 128).coerceIn(0, 255)
                    buffer.put(uvIndex++, u.toByte())
                    buffer.put(uvIndex++, v.toByte())
                }
            }
        }
        return frameSize * 3 / 2
    }
}
