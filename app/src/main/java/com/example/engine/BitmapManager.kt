package com.example.engine

import android.content.Context
import android.graphics.*
import android.media.ExifInterface
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import com.example.data.Catalogs
import com.example.model.SlideSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.cos
import kotlin.math.max
import kotlin.math.min
import kotlin.math.sin

class BitmapManager(private val context: Context) {

    private val previewCache: LruCache<String, Bitmap> = object : LruCache<String, Bitmap>(
        minOf((Runtime.getRuntime().maxMemory() / 1024L / 6L).toInt(), 48 * 1024)
    ) {
        override fun sizeOf(key: String, value: Bitmap): Int {
            return (value.byteCount / 1024).coerceAtLeast(1)
        }
    }

    fun getCachedPreview(source: SlideSource): Bitmap? = previewCache.get(source.cacheKey())

    fun getVideoFrameBlockingIfCachedOnly(uriString: String, bucketMs: Long, maxEdge: Int): Bitmap? {
        val key = "vframe:$uriString:$bucketMs:$maxEdge"
        return previewCache.get(key)?.takeIf { !it.isRecycled }
    }

    fun getVideoFrameBlocking(uriString: String, timeSec: Float, maxEdge: Int): Bitmap? {
        val bucketMs = ((timeSec.coerceAtLeast(0f) * 1000f).toLong() / 200L) * 200L
        val key = "vframe:$uriString:$bucketMs:$maxEdge"
        previewCache.get(key)?.let { if (!it.isRecycled) return it }
        val bmp = decodeVideoFrame(Uri.parse(uriString), bucketMs * 1000L, maxEdge)
        if (bmp != null) {
            previewCache.put(key, bmp)
        }
        return bmp ?: previewCache.get("video:$uriString")
    }

    suspend fun loadPreviewBitmap(source: SlideSource, maxEdge: Int = 960): Bitmap? {
        val key = source.cacheKey()
        previewCache.get(key)?.let { if (!it.isRecycled) return it }
        return withContext(Dispatchers.IO) {
            val bmp = decodeSource(source, maxEdge)
            if (bmp != null) {
                previewCache.put(key, bmp)
            }
            bmp
        }
    }

    fun loadBitmapBlocking(source: SlideSource, maxEdge: Int): Bitmap? {
        if (maxEdge <= 960) {
            previewCache.get(source.cacheKey())?.let { if (!it.isRecycled) return it }
        }
        return decodeSource(source, maxEdge)
    }

    private fun decodeSource(source: SlideSource, maxEdge: Int): Bitmap? {
        return when (source) {
            is SlideSource.DemoDrawable -> {
                val resId = Catalogs.DEMO_DRAWABLE_MAP[source.resName] ?: return null
                decodeDrawableDownsampled(resId, maxEdge)
            }
            is SlideSource.DemoProcedural -> {
                generateProceduralBitmap(source.sceneId, maxEdge)
            }
            is SlideSource.UserUri -> {
                if (source.isVideo) {
                    decodeVideoFrame(Uri.parse(source.uriString), 500_000L, maxEdge)
                } else {
                    decodeUriDownsampled(Uri.parse(source.uriString), maxEdge)
                }
            }
        }
    }

    private fun decodeVideoFrame(uri: Uri, timeUs: Long, maxEdge: Int): Bitmap? {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(context, uri)
            val durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            val targetUs = if (durationMs > 0L) {
                (timeUs % (durationMs * 1000L)).coerceAtLeast(0L)
            } else {
                timeUs.coerceAtLeast(0L)
            }
            val raw = retriever.getFrameAtTime(targetUs, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                ?: retriever.getFrameAtTime(0L)
                ?: return null
            scaleDownIfNeeded(raw, maxEdge)
        } catch (_: Exception) {
            null
        } finally {
            try {
                retriever.release()
            } catch (_: Exception) {
            }
        }
    }

    private fun decodeDrawableDownsampled(resId: Int, maxEdge: Int): Bitmap? {
        val opts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        BitmapFactory.decodeResource(context.resources, resId, opts)
        opts.inSampleSize = calculateInSampleSize(opts.outWidth, opts.outHeight, maxEdge)
        opts.inJustDecodeBounds = false
        opts.inPreferredConfig = Bitmap.Config.ARGB_8888
        val raw = BitmapFactory.decodeResource(context.resources, resId, opts) ?: return null
        return scaleDownIfNeeded(raw, maxEdge)
    }

    private fun decodeUriDownsampled(uri: Uri, maxEdge: Int): Bitmap? {
        return try {
            val boundsOpts = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, boundsOpts)
            }
            if (boundsOpts.outWidth <= 0 || boundsOpts.outHeight <= 0) return null

            val decodeOpts = BitmapFactory.Options().apply {
                inSampleSize = calculateInSampleSize(boundsOpts.outWidth, boundsOpts.outHeight, maxEdge)
                inPreferredConfig = Bitmap.Config.ARGB_8888
            }
            val raw = context.contentResolver.openInputStream(uri)?.use { stream ->
                BitmapFactory.decodeStream(stream, null, decodeOpts)
            } ?: return null

            val rotationDegrees = context.contentResolver.openInputStream(uri)?.use { stream ->
                val exif = ExifInterface(stream)
                when (exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                    ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                    ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                    ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                    else -> 0f
                }
            } ?: 0f

            val oriented = if (rotationDegrees != 0f) {
                val matrix = Matrix().apply { postRotate(rotationDegrees) }
                val rotated = Bitmap.createBitmap(raw, 0, 0, raw.width, raw.height, matrix, true)
                if (rotated != raw) raw.recycle()
                rotated
            } else {
                raw
            }
            scaleDownIfNeeded(oriented, maxEdge)
        } catch (_: Exception) {
            null
        }
    }

    private fun scaleDownIfNeeded(src: Bitmap, maxEdge: Int): Bitmap {
        val maxDim = max(src.width, src.height)
        if (maxDim <= maxEdge) return src
        val ratio = maxEdge.toFloat() / maxDim.toFloat()
        val targetW = (src.width * ratio).toInt().coerceAtLeast(1)
        val targetH = (src.height * ratio).toInt().coerceAtLeast(1)
        val scaled = Bitmap.createScaledBitmap(src, targetW, targetH, true)
        if (scaled != src) src.recycle()
        return scaled
    }

    private fun calculateInSampleSize(width: Int, height: Int, maxEdge: Int): Int {
        var inSampleSize = 1
        var curW = width
        var curH = height
        while (max(curW, curH) > maxEdge * 2) {
            inSampleSize *= 2
            curW /= 2
            curH /= 2
        }
        return inSampleSize
    }

    private fun generateProceduralBitmap(sceneId: String, maxEdge: Int): Bitmap {
        val w = (maxEdge * 0.72f).toInt().coerceAtLeast(480)
        val h = maxEdge.coerceAtLeast(640)
        val bmp = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888)
        val c = Canvas(bmp)
        val p = Paint(Paint.ANTI_ALIAS_FLAG)

        when (sceneId) {
            "scene_aurora" -> {
                p.shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    intArrayOf(0xFF070B1E.toInt(), 0xFF141B41.toInt(), 0xFF2D1657.toInt(), 0xFF0B2545.toInt()),
                    floatArrayOf(0f, 0.35f, 0.7f, 1f),
                    Shader.TileMode.CLAMP
                )
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)

                // Aurora ribbons
                val ribbon = Paint(Paint.ANTI_ALIAS_FLAG)
                ribbon.shader = RadialGradient(
                    w * 0.35f, h * 0.38f, w * 0.85f,
                    intArrayOf(0xAA2EE6D6.toInt(), 0x669D4EDD.toInt(), 0x00000000),
                    floatArrayOf(0f, 0.45f, 1f),
                    Shader.TileMode.CLAMP
                )
                c.drawCircle(w * 0.35f, h * 0.38f, w * 0.85f, ribbon)

                ribbon.shader = RadialGradient(
                    w * 0.72f, h * 0.62f, w * 0.7f,
                    intArrayOf(0x99FF4D6D.toInt(), 0x444CC9F0.toInt(), 0x00000000),
                    floatArrayOf(0f, 0.5f, 1f),
                    Shader.TileMode.CLAMP
                )
                c.drawCircle(w * 0.72f, h * 0.62f, w * 0.7f, ribbon)

                // Starfield
                val starPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = Color.WHITE }
                for (i in 0 until 90) {
                    val sx = ((i * 73 + 19) % 1000) / 1000f * w
                    val sy = ((i * 137 + 41) % 1000) / 1000f * h
                    val r = 1.2f + (i % 4) * 0.9f
                    starPaint.alpha = 90 + (i % 5) * 35
                    c.drawCircle(sx, sy, r, starPaint)
                }
            }

            "scene_geometric" -> {
                p.shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    intArrayOf(0xFF16131D.toInt(), 0xFF28172B.toInt(), 0xFF111927.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)

                val shapes = Paint(Paint.ANTI_ALIAS_FLAG)
                shapes.shader = LinearGradient(
                    0f, h * 0.2f, w.toFloat(), h * 0.8f,
                    intArrayOf(0xFFFF4D6D.toInt(), 0xFFFFB703.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                val path = Path().apply {
                    moveTo(w * 0.15f, h * 0.22f)
                    lineTo(w * 0.88f, h * 0.36f)
                    lineTo(w * 0.52f, h * 0.78f)
                    close()
                }
                c.drawPath(path, shapes)

                val circlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = w * 0.025f
                    color = 0xCC2EE6D6.toInt()
                }
                c.drawCircle(w * 0.62f, h * 0.44f, w * 0.28f, circlePaint)
                c.drawCircle(w * 0.34f, h * 0.64f, w * 0.16f, circlePaint)
            }

            "scene_coffee" -> {
                p.shader = LinearGradient(
                    0f, 0f, 0f, h.toFloat(),
                    intArrayOf(0xFF3E2723.toInt(), 0xFF6D4C41.toInt(), 0xFFD7CCC8.toInt()),
                    floatArrayOf(0f, 0.55f, 1f),
                    Shader.TileMode.CLAMP
                )
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)

                val glow = Paint(Paint.ANTI_ALIAS_FLAG)
                glow.shader = RadialGradient(
                    w * 0.5f, h * 0.46f, w * 0.6f,
                    intArrayOf(0xAAFFE0B2.toInt(), 0x33D4A373.toInt(), 0x00000000),
                    null,
                    Shader.TileMode.CLAMP
                )
                c.drawCircle(w * 0.5f, h * 0.46f, w * 0.6f, glow)

                // Stylized latte cup rings
                val ring = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    style = Paint.Style.STROKE
                    strokeWidth = w * 0.018f
                    color = 0xEEFFF8EE.toInt()
                }
                c.drawCircle(w * 0.5f, h * 0.48f, w * 0.24f, ring)
                ring.alpha = 130
                c.drawCircle(w * 0.5f, h * 0.48f, w * 0.16f, ring)
                ring.alpha = 80
                c.drawCircle(w * 0.5f, h * 0.48f, w * 0.08f, ring)
            }

            "scene_ocean_prism" -> {
                p.shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    intArrayOf(0xFFA2D2FF.toInt(), 0xFFFFAFCC.toInt(), 0xFFBDE0FE.toInt(), 0xFF2EC4B6.toInt()),
                    floatArrayOf(0f, 0.35f, 0.7f, 1f),
                    Shader.TileMode.CLAMP
                )
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)

                val wavePaint = Paint(Paint.ANTI_ALIAS_FLAG)
                for (layer in 0 until 4) {
                    val baseY = h * (0.45f + layer * 0.12f)
                    val wavePath = Path().apply {
                        moveTo(0f, h.toFloat())
                        lineTo(0f, baseY)
                        val steps = 20
                        for (s in 0..steps) {
                            val x = w * s / steps.toFloat()
                            val y = baseY + sin(s * 0.6 + layer * 1.1).toFloat() * (h * 0.035f)
                            lineTo(x, y)
                        }
                        lineTo(w.toFloat(), h.toFloat())
                        close()
                    }
                    wavePaint.color = Color.argb(55 + layer * 25, 255, 255, 255)
                    c.drawPath(wavePath, wavePaint)
                }
            }

            else -> { // scene_celebration
                p.shader = LinearGradient(
                    0f, 0f, w.toFloat(), h.toFloat(),
                    intArrayOf(0xFF1A0B2E.toInt(), 0xFF431259.toInt(), 0xFF7B2CBF.toInt()),
                    null,
                    Shader.TileMode.CLAMP
                )
                c.drawRect(0f, 0f, w.toFloat(), h.toFloat(), p)

                val burst = Paint(Paint.ANTI_ALIAS_FLAG)
                val colors = intArrayOf(
                    0xCCFF4D6D.toInt(),
                    0xCCFFB703.toInt(),
                    0xCC2EE6D6.toInt(),
                    0xCCFFAFCC.toInt()
                )
                for (i in 0 until 28) {
                    val angle = i * 0.45
                    val dist = w * (0.12f + (i % 6) * 0.09f)
                    val cx = w * 0.5f + cos(angle).toFloat() * dist
                    val cy = h * 0.48f + sin(angle).toFloat() * dist * 1.25f
                    val radius = w * (0.03f + (i % 4) * 0.025f)
                    burst.color = colors[i % colors.size]
                    c.drawCircle(cx, cy, radius, burst)
                }
            }
        }
        return bmp
    }
}
