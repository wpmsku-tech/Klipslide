package com.example.engine

import android.content.Context
import android.graphics.*
import android.text.Layout
import android.text.StaticLayout
import android.text.TextPaint
import androidx.core.content.res.ResourcesCompat
import com.example.model.*
import kotlin.math.*

data class SlideTimelineSlot(
    val index: Int,
    val slide: SlideItem,
    val startSec: Float,
    val endSec: Float,
    val transitionDurationSec: Float
)

object SlideshowRenderer {

    fun buildTimeline(slides: List<SlideItem>): Pair<List<SlideTimelineSlot>, Float> {
        if (slides.isEmpty()) return emptyList<SlideTimelineSlot>() to 0f
        val slots = ArrayList<SlideTimelineSlot>(slides.size)
        var cursor = 0f
        for (i in slides.indices) {
            val s = slides[i]
            val dur = s.durationSec.coerceIn(0.5f, 10f)
            val nextDur = if (i < slides.lastIndex) slides[i + 1].durationSec.coerceIn(0.5f, 10f) else dur
            val maxTrans = min(dur * 0.45f, nextDur * 0.45f)
            val transDur = if (i < slides.lastIndex && s.transitionToNext != TransitionType.CUT) {
                s.transitionDurationSec.coerceIn(0.2f, 1.5f).coerceAtMost(maxTrans)
            } else {
                0f
            }
            slots.add(
                SlideTimelineSlot(
                    index = i,
                    slide = s,
                    startSec = cursor,
                    endSec = cursor + dur,
                    transitionDurationSec = transDur
                )
            )
            cursor += dur
        }
        return slots to cursor
    }

    fun findActiveSlideIndex(slots: List<SlideTimelineSlot>, timeSec: Float): Int {
        if (slots.isEmpty()) return 0
        val t = timeSec.coerceAtLeast(0f)
        for (slot in slots) {
            if (t < slot.endSec) return slot.index
        }
        return slots.lastIndex
    }

    fun renderFrame(
        context: Context,
        canvas: Canvas,
        width: Int,
        height: Int,
        project: SlideshowProject,
        timeSec: Float,
        bitmapProvider: (SlideSource, Float) -> Bitmap?,
        typefaceCache: MutableMap<OverlayFont, Typeface?>
    ) {
        canvas.drawColor(0xFF0A0B0F.toInt())
        if (project.slides.isEmpty() || width <= 0 || height <= 0) return

        val (slots, totalDuration) = buildTimeline(project.slides)
        val clampedTime = timeSec.coerceIn(0f, (totalDuration - 0.001f).coerceAtLeast(0f))
        val activeIdx = findActiveSlideIndex(slots, clampedTime)
        val slotA = slots[activeIdx]
        val slideA = slotA.slide
        val slideDurationA = (slotA.endSec - slotA.startSec).coerceAtLeast(0.1f)
        val localTimeA = (clampedTime - slotA.startSec).coerceIn(0f, slideDurationA)
        val progressA = (localTimeA / slideDurationA).coerceIn(0f, 1f)

        val transDur = slotA.transitionDurationSec
        val inTransition = transDur > 0.01f &&
            activeIdx < slots.lastIndex &&
            clampedTime >= (slotA.endSec - transDur)

        val bmpA = bitmapProvider(slideA.source, localTimeA)

        if (!inTransition) {
            drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, clampedTime)
            drawTextOverlay(context, canvas, width, height, slideA.textOverlay, localTimeA, slideDurationA, typefaceCache)
            drawStickers(canvas, width, height, slideA.stickers, alphaMultiplier = 1f)
        } else {
            val slotB = slots[activeIdx + 1]
            val slideB = slotB.slide
            val slideDurationB = (slotB.endSec - slotB.startSec).coerceAtLeast(0.1f)
            val transElapsed = (clampedTime - (slotA.endSec - transDur)).coerceIn(0f, transDur)
            val t = smoothStep((transElapsed / transDur).coerceIn(0f, 1f))
            val progressB = (transElapsed / slideDurationB).coerceIn(0f, 1f)
            val bmpB = bitmapProvider(slideB.source, transElapsed)

            drawTransitionPair(
                canvas = canvas,
                width = width,
                height = height,
                bmpA = bmpA,
                slideA = slideA,
                progressA = progressA,
                bmpB = bmpB,
                slideB = slideB,
                progressB = progressB,
                t = t,
                transition = slideA.transitionToNext,
                globalTimeSec = clampedTime
            )

            // Crossfade text overlays cleanly during transition
            if (t < 0.55f) {
                val mult = 1f - (t / 0.55f)
                canvas.save()
                drawTextOverlay(
                    context, canvas, width, height,
                    slideA.textOverlay, localTimeA, slideDurationA, typefaceCache,
                    alphaMultiplier = mult
                )
                drawStickers(canvas, width, height, slideA.stickers, alphaMultiplier = mult)
                canvas.restore()
            }
            if (t > 0.35f) {
                val mult = ((t - 0.35f) / 0.65f).coerceIn(0f, 1f)
                canvas.save()
                drawTextOverlay(
                    context, canvas, width, height,
                    slideB.textOverlay, transElapsed, slideDurationB, typefaceCache,
                    alphaMultiplier = mult
                )
                drawStickers(canvas, width, height, slideB.stickers, alphaMultiplier = mult)
                canvas.restore()
            }
        }
    }

    private fun drawTransitionPair(
        canvas: Canvas,
        width: Int,
        height: Int,
        bmpA: Bitmap?,
        slideA: SlideItem,
        progressA: Float,
        bmpB: Bitmap?,
        slideB: SlideItem,
        progressB: Float,
        t: Float,
        transition: TransitionType,
        globalTimeSec: Float
    ) {
        val w = width.toFloat()
        val h = height.toFloat()

        when (transition) {
            TransitionType.CUT -> {
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
            }
            TransitionType.CROSSFADE -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec, alpha = 255)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec, alpha = (t * 255).toInt())
            }
            TransitionType.FADE_BLACK -> {
                if (t < 0.5f) {
                    val alphaA = ((1f - t * 2f) * 255).toInt().coerceIn(0, 255)
                    drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec, alpha = alphaA)
                } else {
                    val alphaB = (((t - 0.5f) * 2f) * 255).toInt().coerceIn(0, 255)
                    drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec, alpha = alphaB)
                }
            }
            TransitionType.FLASH_WHITE -> {
                if (t < 0.5f) {
                    drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                    val whiteAlpha = ((t * 2f) * 255).toInt().coerceIn(0, 255)
                    canvas.drawColor(Color.argb(whiteAlpha, 255, 255, 255))
                } else {
                    drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                    val whiteAlpha = ((1f - (t - 0.5f) * 2f) * 255).toInt().coerceIn(0, 255)
                    canvas.drawColor(Color.argb(whiteAlpha, 255, 255, 255))
                }
            }
            TransitionType.SLIDE_LEFT -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.save()
                canvas.translate(w * (1f - t), 0f)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.SLIDE_RIGHT -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.save()
                canvas.translate(-w * (1f - t), 0f)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.SLIDE_UP -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.save()
                canvas.translate(0f, h * (1f - t))
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.SLIDE_DOWN -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.save()
                canvas.translate(0f, -h * (1f - t))
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.PUSH_LEFT -> {
                canvas.save()
                canvas.translate(-w * t, 0f)
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.restore()

                canvas.save()
                canvas.translate(w * (1f - t), 0f)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.ZOOM_IN -> {
                canvas.save()
                val punchA = 1f + t * 0.65f
                canvas.scale(punchA, punchA, w / 2f, h / 2f)
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec, alpha = ((1f - t) * 255).toInt())
                canvas.restore()

                canvas.save()
                val punchB = 0.78f + t * 0.22f
                canvas.scale(punchB, punchB, w / 2f, h / 2f)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec, alpha = (t * 255).toInt())
                canvas.restore()

                val impact = sin(t * PI).toFloat()
                if (impact > 0.1f) {
                    canvas.drawColor(Color.argb((impact * 38).toInt(), 255, 255, 255))
                }
            }
            TransitionType.ZOOM_OUT -> {
                canvas.save()
                val scaleA = 1f - t * 0.3f
                canvas.scale(scaleA, scaleA, w / 2f, h / 2f)
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec, alpha = ((1f - t) * 255).toInt())
                canvas.restore()

                canvas.save()
                val scaleB = 1.35f - t * 0.35f
                canvas.scale(scaleB, scaleB, w / 2f, h / 2f)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec, alpha = (t * 255).toInt())
                canvas.restore()
            }
            TransitionType.SPIN_ZOOM -> {
                if (t < 0.5f) {
                    val p = t * 2f
                    canvas.save()
                    canvas.translate(w / 2f, h / 2f)
                    canvas.rotate(p * 18f)
                    canvas.scale(1f + p * 0.4f, 1f + p * 0.4f)
                    canvas.translate(-w / 2f, -h / 2f)
                    drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec, alpha = ((1f - p) * 255).toInt())
                    canvas.restore()
                } else {
                    val p = (t - 0.5f) * 2f
                    canvas.save()
                    canvas.translate(w / 2f, h / 2f)
                    canvas.rotate(-(1f - p) * 18f)
                    canvas.scale(1.35f - p * 0.35f, 1.35f - p * 0.35f)
                    canvas.translate(-w / 2f, -h / 2f)
                    drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec, alpha = (p * 255).toInt())
                    canvas.restore()
                }
            }
            TransitionType.WIPE_LEFT -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.save()
                canvas.clipRect(w * (1f - t), 0f, w, h)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.WIPE_RIGHT -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.save()
                canvas.clipRect(0f, 0f, w * t, h)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.WIPE_UP -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.save()
                canvas.clipRect(0f, h * (1f - t), w, h)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.WIPE_DOWN -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.save()
                canvas.clipRect(0f, 0f, w, h * t)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.SPLIT_HORIZONTAL -> {
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.save()
                canvas.clipRect(0f, 0f, w, h * 0.5f)
                canvas.translate(0f, -h * 0.5f * t)
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.restore()

                canvas.save()
                canvas.clipRect(0f, h * 0.5f, w, h)
                canvas.translate(0f, h * 0.5f * t)
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.restore()
            }
            TransitionType.SPLIT_VERTICAL -> {
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.save()
                canvas.clipRect(0f, 0f, w * 0.5f, h)
                canvas.translate(-w * 0.5f * t, 0f)
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.restore()

                canvas.save()
                canvas.clipRect(w * 0.5f, 0f, w, h)
                canvas.translate(w * 0.5f * t, 0f)
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                canvas.restore()
            }
            TransitionType.IRIS_CIRCLE -> {
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec)
                val maxR = hypot(w * 0.5f, h * 0.5f)
                val clipPath = Path().apply {
                    addCircle(w * 0.5f, h * 0.5f, maxR * t, Path.Direction.CW)
                }
                canvas.save()
                canvas.clipPath(clipPath)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec)
                canvas.restore()
            }
            TransitionType.BLUR_DISSOLVE -> {
                // Optical soft glow dissolve compatible with all Canvas backends
                val peak = sin(t * PI).toFloat()
                canvas.save()
                val sA = 1f + t * 0.08f
                canvas.scale(sA, sA, w / 2f, h / 2f)
                drawSlideWithEffects(canvas, width, height, bmpA, slideA, progressA, globalTimeSec, alpha = ((1f - t) * 255).toInt())
                canvas.restore()

                canvas.save()
                val sB = 1.08f - t * 0.08f
                canvas.scale(sB, sB, w / 2f, h / 2f)
                drawSlideWithEffects(canvas, width, height, bmpB, slideB, progressB, globalTimeSec, alpha = (t * 255).toInt())
                canvas.restore()

                if (peak > 0.05f) {
                    canvas.drawColor(Color.argb((peak * 45).toInt(), 255, 248, 240))
                }
            }
        }
    }

    private fun drawSlideWithEffects(
        canvas: Canvas,
        width: Int,
        height: Int,
        bitmap: Bitmap?,
        slide: SlideItem,
        progress: Float,
        globalTimeSec: Float,
        alpha: Int = 255
    ) {
        val clampedAlpha = alpha.coerceIn(0, 255)
        if (clampedAlpha <= 0) return

        val w = width.toFloat()
        val h = height.toFloat()

        if (bitmap == null || bitmap.isRecycled) {
            val fallbackPaint = Paint().apply {
                color = 0xFF1C1F2A.toInt()
                this.alpha = clampedAlpha
            }
            canvas.drawRect(0f, 0f, w, h, fallbackPaint)
            return
        }

        val bw = bitmap.width.toFloat()
        val bh = bitmap.height.toFloat()
        val baseScale = max(w / bw, h / bh)

        val (kbScale, panXFactor, panYFactor) = computeKenBurns(slide.kenBurns, progress)
        val manualZoom = slide.cropZoom.coerceIn(1.0f, 3.0f)
        val totalScale = baseScale * kbScale * manualZoom

        val drawW = bw * totalScale
        val drawH = bh * totalScale
        val excessX = (drawW - w).coerceAtLeast(0f)
        val excessY = (drawH - h).coerceAtLeast(0f)

        val manualPanShiftX = slide.cropPanX.coerceIn(-1f, 1f) * (excessX * 0.5f + w * 0.15f * (manualZoom - 1f))
        val manualPanShiftY = slide.cropPanY.coerceIn(-1f, 1f) * (excessY * 0.5f + h * 0.15f * (manualZoom - 1f))

        val left = ((w - drawW) * 0.5f + panXFactor * excessX * 0.35f + manualPanShiftX)
            .coerceIn(w - drawW, 0f)
        val top = ((h - drawH) * 0.5f + panYFactor * excessY * 0.35f + manualPanShiftY)
            .coerceIn(h - drawH, 0f)

        val matrix = Matrix().apply {
            setScale(totalScale, totalScale)
            postTranslate(left, top)
        }

        val paint = Paint(Paint.ANTI_ALIAS_FLAG or Paint.FILTER_BITMAP_FLAG).apply {
            this.alpha = clampedAlpha
            colorFilter = createColorFilter(slide.filter)
        }

        canvas.save()
        canvas.clipRect(0f, 0f, w, h)
        canvas.drawBitmap(bitmap, matrix, paint)

        // Atmospheric overlays
        if (slide.overlays.contains(AtmosphericOverlay.LIGHT_LEAK)) {
            drawLightLeak(canvas, w, h, globalTimeSec, clampedAlpha)
        }
        if (slide.overlays.contains(AtmosphericOverlay.BOKEH)) {
            drawBokeh(canvas, w, h, globalTimeSec, clampedAlpha)
        }
        if (slide.overlays.contains(AtmosphericOverlay.FILM_GRAIN)) {
            drawFilmGrain(canvas, w, h, globalTimeSec, clampedAlpha)
        }
        if (slide.overlays.contains(AtmosphericOverlay.VIGNETTE)) {
            drawVignette(canvas, w, h, clampedAlpha)
        }
        canvas.restore()
    }

    private fun computeKenBurns(type: KenBurnsType, p: Float): Triple<Float, Float, Float> {
        val e = smoothStep(p)
        return when (type) {
            KenBurnsType.NONE -> Triple(1.0f, 0f, 0f)
            KenBurnsType.ZOOM_IN_SLOW -> Triple(1.0f + e * 0.14f, 0f, 0f)
            KenBurnsType.ZOOM_OUT_SLOW -> Triple(1.16f - e * 0.14f, 0f, 0f)
            KenBurnsType.PAN_LEFT -> Triple(1.14f, 1f - 2f * e, 0f)
            KenBurnsType.PAN_RIGHT -> Triple(1.14f, -1f + 2f * e, 0f)
            KenBurnsType.PAN_UP -> Triple(1.14f, 0f, 1f - 2f * e)
            KenBurnsType.PAN_DOWN -> Triple(1.14f, 0f, -1f + 2f * e)
            KenBurnsType.DIAGONAL_TL_BR -> Triple(1.16f, -0.8f + 1.6f * e, -0.8f + 1.6f * e)
            KenBurnsType.DIAGONAL_BR_TL -> Triple(1.16f, 0.8f - 1.6f * e, 0.8f - 1.6f * e)
            KenBurnsType.PULSE_DRAMATIC -> {
                val pulse = sin(p * PI).toFloat()
                Triple(1.02f + pulse * 0.14f, 0f, 0f)
            }
        }
    }

    private fun createColorFilter(filter: ColorFilterType): ColorMatrixColorFilter? {
        if (filter == ColorFilterType.NORMAL) return null
        val cm = ColorMatrix()
        when (filter) {
            ColorFilterType.NORMAL -> Unit
            ColorFilterType.WARM_GOLDEN -> {
                cm.set(floatArrayOf(
                    1.15f, 0f, 0f, 0f, 12f,
                    0f, 1.04f, 0f, 0f, 4f,
                    0f, 0f, 0.84f, 0f, -8f,
                    0f, 0f, 0f, 1f, 0f
                ))
            }
            ColorFilterType.COOL_CYBER -> {
                cm.set(floatArrayOf(
                    0.88f, 0f, 0f, 0f, -6f,
                    0f, 1.05f, 0f, 0f, 4f,
                    0f, 0f, 1.22f, 0f, 14f,
                    0f, 0f, 0f, 1f, 0f
                ))
            }
            ColorFilterType.NOIR_BW -> {
                cm.setSaturation(0f)
                val contrast = ColorMatrix(floatArrayOf(
                    1.28f, 0f, 0f, 0f, -24f,
                    0f, 1.28f, 0f, 0f, -24f,
                    0f, 0f, 1.28f, 0f, -24f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(contrast)
            }
            ColorFilterType.VINTAGE_SEPIA -> {
                cm.setSaturation(0.25f)
                val sepia = ColorMatrix(floatArrayOf(
                    1.12f, 0.16f, 0.04f, 0f, 10f,
                    0.06f, 0.96f, 0.04f, 0f, 4f,
                    0.02f, 0.04f, 0.72f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(sepia)
            }
            ColorFilterType.PASTEL_DREAM -> {
                cm.setSaturation(0.82f)
                val lift = ColorMatrix(floatArrayOf(
                    0.96f, 0f, 0f, 0f, 18f,
                    0f, 0.96f, 0f, 0f, 16f,
                    0f, 0f, 1.02f, 0f, 20f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(lift)
            }
            ColorFilterType.VIVID_POP -> {
                cm.setSaturation(1.38f)
                val contrast = ColorMatrix(floatArrayOf(
                    1.12f, 0f, 0f, 0f, -10f,
                    0f, 1.12f, 0f, 0f, -10f,
                    0f, 0f, 1.12f, 0f, -10f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(contrast)
            }
            ColorFilterType.TEAL_ORANGE -> {
                cm.set(floatArrayOf(
                    1.18f, -0.05f, -0.05f, 0f, 8f,
                    0.02f, 1.02f, 0.04f, 0f, 0f,
                    -0.08f, 0.08f, 1.16f, 0f, 6f,
                    0f, 0f, 0f, 1f, 0f
                ))
            }
            ColorFilterType.FADED_FILM -> {
                cm.setSaturation(0.75f)
                val fade = ColorMatrix(floatArrayOf(
                    0.9f, 0f, 0f, 0f, 22f,
                    0f, 0.9f, 0f, 0f, 20f,
                    0f, 0f, 0.92f, 0f, 24f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(fade)
            }
            ColorFilterType.DRAMATIC_CONTRAST -> {
                cm.setSaturation(1.08f)
                val dramatic = ColorMatrix(floatArrayOf(
                    1.32f, 0f, 0f, 0f, -28f,
                    0f, 1.32f, 0f, 0f, -28f,
                    0f, 0f, 1.32f, 0f, -28f,
                    0f, 0f, 0f, 1f, 0f
                ))
                cm.postConcat(dramatic)
            }
        }
        return ColorMatrixColorFilter(cm)
    }

    private fun drawVignette(canvas: Canvas, w: Float, h: Float, alpha: Int) {
        val cx = w * 0.5f
        val cy = h * 0.5f
        val r = hypot(cx, cy) * 1.05f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                cx, cy, r,
                intArrayOf(0x00000000, Color.argb((alpha * 0.12f).toInt(), 0, 0, 0), Color.argb((alpha * 0.58f).toInt(), 0, 0, 0)),
                floatArrayOf(0.45f, 0.78f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, paint)
    }

    private fun drawLightLeak(canvas: Canvas, w: Float, h: Float, timeSec: Float, alpha: Int) {
        val lx = w * (0.15f + 0.25f * sin(timeSec * 0.9f))
        val ly = h * (0.18f + 0.12f * cos(timeSec * 0.7f))
        val radius = max(w, h) * 0.72f
        val paint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            shader = RadialGradient(
                lx, ly, radius,
                intArrayOf(
                    Color.argb((alpha * 0.34f).toInt(), 255, 130, 60),
                    Color.argb((alpha * 0.16f).toInt(), 255, 65, 110),
                    0x00000000
                ),
                floatArrayOf(0f, 0.45f, 1f),
                Shader.TileMode.CLAMP
            )
        }
        canvas.drawRect(0f, 0f, w, h, paint)
    }

    private fun drawBokeh(canvas: Canvas, w: Float, h: Float, timeSec: Float, alpha: Int) {
        val paint = Paint(Paint.ANTI_ALIAS_FLAG)
        for (i in 0 until 14) {
            val seed = i * 1.37f
            val bx = w * ((0.1f + 0.8f * ((i * 37 % 100) / 100f)) + 0.04f * sin(timeSec * 0.8f + seed))
            val by = h * ((0.12f + 0.76f * ((i * 53 % 100) / 100f)) + 0.05f * cos(timeSec * 0.65f + seed))
            val br = min(w, h) * (0.03f + (i % 4) * 0.022f)
            val tint = when (i % 3) {
                0 -> Color.argb((alpha * 0.20f).toInt(), 255, 220, 160)
                1 -> Color.argb((alpha * 0.18f).toInt(), 120, 235, 255)
                else -> Color.argb((alpha * 0.16f).toInt(), 255, 140, 190)
            }
            paint.color = tint
            canvas.drawCircle(bx, by, br, paint)
        }
    }

    private fun drawFilmGrain(canvas: Canvas, w: Float, h: Float, timeSec: Float, alpha: Int) {
        val frameSeed = (timeSec * 24f).toInt()
        val dotPaint = Paint().apply {
            color = Color.argb((alpha * 0.12f).toInt(), 255, 255, 255)
            strokeWidth = max(1.2f, w / 480f)
        }
        val count = 130
        for (i in 0 until count) {
            val h1 = ((i * 1103515245 + frameSeed * 12345) ushr 16) and 0x7FFF
            val h2 = ((i * 214013 + frameSeed * 2531011) ushr 16) and 0x7FFF
            val x = (h1 % 1000) / 1000f * w
            val y = (h2 % 1000) / 1000f * h
            canvas.drawPoint(x, y, dotPaint)
        }
    }

    private fun drawTextOverlay(
        context: Context,
        canvas: Canvas,
        width: Int,
        height: Int,
        overlay: SlideTextOverlay,
        localTimeSec: Float,
        slideDurationSec: Float,
        typefaceCache: MutableMap<OverlayFont, Typeface?>,
        alphaMultiplier: Float = 1f
    ) {
        if (overlay.title.isBlank() && overlay.subtitle.isBlank()) return

        val w = width.toFloat()
        val h = height.toFloat()
        val scale = min(w, h) / 420f
        val entryWindow = min(0.55f, slideDurationSec * 0.35f).coerceAtLeast(0.15f)
        val exitWindow = min(0.32f, slideDurationSec * 0.25f).coerceAtLeast(0.12f)
        val animProgress = (localTimeSec / entryWindow).coerceIn(0f, 1f)
        val remainingSec = (slideDurationSec - localTimeSec).coerceAtLeast(0f)
        val outProgress = (remainingSec / exitWindow).coerceIn(0f, 1f)

        var animAlpha = alphaMultiplier
        var offsetX = 0f
        var offsetY = 0f
        var textScale = 1f
        var clipRevealFactor = 1f
        var displayedTitle = overlay.title

        when (overlay.animation) {
            TextAnimationType.NONE -> Unit
            TextAnimationType.FADE_UP -> {
                val e = easeOutCubic(animProgress)
                animAlpha *= e * outProgress
                offsetY = (1f - e) * 28f * scale - (1f - outProgress) * 16f * scale
            }
            TextAnimationType.TYPEWRITER -> {
                val typeP = (localTimeSec / min(1.1f, slideDurationSec * 0.65f)).coerceIn(0f, 1f)
                val count = (overlay.title.length * typeP).toInt().coerceIn(0, overlay.title.length)
                displayedTitle = overlay.title.substring(0, count)
                if (count < overlay.title.length && ((localTimeSec * 4).toInt() % 2 == 0)) {
                    displayedTitle += "|"
                }
                animAlpha *= outProgress
            }
            TextAnimationType.ZOOM_POP -> {
                val e = easeOutBack(animProgress)
                val outE = smoothStep(outProgress)
                animAlpha *= animProgress.coerceIn(0f, 1f) * outE
                textScale = (0.55f + 0.45f * e) * (0.72f + 0.28f * outE)
            }
            TextAnimationType.SLIDE_LEFT -> {
                val e = easeOutCubic(animProgress)
                val outE = smoothStep(outProgress)
                animAlpha *= e * outE
                offsetX = (1f - e) * 84f * scale - (1f - outE) * 68f * scale
            }
            TextAnimationType.SLIDE_RIGHT -> {
                val e = easeOutCubic(animProgress)
                val outE = smoothStep(outProgress)
                animAlpha *= e * outE
                offsetX = -(1f - e) * 84f * scale + (1f - outE) * 68f * scale
            }
            TextAnimationType.BOUNCE_IN -> {
                // Slam / Zoom: fast impact slam-down + settle + zoom-out exit
                val e = easeOutCubic(animProgress)
                val slamSettle = 1f + (1f - e) * 0.85f
                val outE = smoothStep(outProgress)
                animAlpha *= min(1f, animProgress * 2.4f) * outE
                textScale = slamSettle * (0.78f + 0.22f * outE)
            }
            TextAnimationType.GLITCH_PULSE -> {
                // Glitch / Shake ringan on entry & exit + brief pulse
                val outE = smoothStep(outProgress)
                animAlpha *= min(1f, animProgress * 2.6f) * outE
                val inShake = (1f - animProgress).coerceAtLeast(0f)
                val outShake = (1f - outProgress).coerceAtLeast(0f)
                val shakeAmp = max(inShake, outShake)
                val rapidX = sin(localTimeSec * 44f)
                val rapidY = cos(localTimeSec * 37f)
                if (shakeAmp > 0.05f) {
                    offsetX = rapidX * 7f * scale * shakeAmp
                    offsetY = rapidY * 3.5f * scale * shakeAmp
                } else if (abs(sin(localTimeSec * 9f)) > 0.93f) {
                    offsetX = sin(localTimeSec * 29f) * 3.5f * scale
                }
            }
            TextAnimationType.CINEMA_REVEAL -> {
                val e = easeOutCubic(animProgress)
                animAlpha *= e * outProgress
                clipRevealFactor = min(e, outProgress)
            }
            TextAnimationType.WAVE_FLOAT -> {
                animAlpha *= min(1f, animProgress * 1.8f) * outProgress
                offsetY = sin(localTimeSec * 2.6f) * 6f * scale
            }
        }

        val finalAlpha = (animAlpha.coerceIn(0f, 1f) * 255).toInt()
        if (finalAlpha <= 0) return

        val tf = typefaceCache.getOrPut(overlay.font) {
            runCatching { ResourcesCompat.getFont(context, overlay.font.fontRes) }.getOrNull()
        }

        val titleSizePx = overlay.fontSizeSp * scale
        val subSizePx = (overlay.fontSizeSp * 0.56f).coerceAtLeast(11f) * scale

        val titlePaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = overlay.colorHex.toInt()
            alpha = finalAlpha
            textSize = titleSizePx
            typeface = tf ?: Typeface.DEFAULT_BOLD
            isFakeBoldText = true
            if (overlay.shadowEnabled) {
                setShadowLayer(6f * scale, 0f, 2f * scale, Color.argb((finalAlpha * 0.6f).toInt(), 0, 0, 0))
            }
        }

        val subPaint = TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
            color = Color.argb((finalAlpha * 0.92f).toInt(), Color.red(overlay.colorHex.toInt()), Color.green(overlay.colorHex.toInt()), Color.blue(overlay.colorHex.toInt()))
            textSize = subSizePx
            typeface = tf ?: Typeface.DEFAULT
            if (overlay.shadowEnabled) {
                setShadowLayer(4f * scale, 0f, 1.5f * scale, Color.argb((finalAlpha * 0.52f).toInt(), 0, 0, 0))
            }
        }

        val hasStroke = overlay.strokeWidthDp > 0.1f
        val strokeColorInt = overlay.strokeColorHex.toInt()
        val titleStrokePaint = if (hasStroke) {
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
                strokeWidth = overlay.strokeWidthDp * 2.2f * scale
                color = Color.argb(finalAlpha, Color.red(strokeColorInt), Color.green(strokeColorInt), Color.blue(strokeColorInt))
                textSize = titleSizePx
                typeface = tf ?: Typeface.DEFAULT_BOLD
                isFakeBoldText = true
            }
        } else null

        val subStrokePaint = if (hasStroke) {
            TextPaint(Paint.ANTI_ALIAS_FLAG).apply {
                style = Paint.Style.STROKE
                strokeJoin = Paint.Join.ROUND
                strokeCap = Paint.Cap.ROUND
                strokeWidth = (overlay.strokeWidthDp * 1.4f * scale).coerceAtLeast(1.5f * scale)
                color = Color.argb((finalAlpha * 0.92f).toInt(), Color.red(strokeColorInt), Color.green(strokeColorInt), Color.blue(strokeColorInt))
                textSize = subSizePx
                typeface = tf ?: Typeface.DEFAULT
            }
        } else null

        val maxTextWidth = (w * 0.82f).toInt().coerceAtLeast(100)
        val layoutAlign = when (overlay.alignment) {
            TextAlignment.LEFT -> Layout.Alignment.ALIGN_NORMAL
            TextAlignment.CENTER -> Layout.Alignment.ALIGN_CENTER
            TextAlignment.RIGHT -> Layout.Alignment.ALIGN_OPPOSITE
        }

        val titleLayout = if (displayedTitle.isNotBlank()) {
            StaticLayout.Builder.obtain(displayedTitle, 0, displayedTitle.length, titlePaint, maxTextWidth)
                .setAlignment(layoutAlign)
                .setLineSpacing(0f, 1.05f)
                .build()
        } else null

        val titleStrokeLayout = if (displayedTitle.isNotBlank() && titleStrokePaint != null) {
            StaticLayout.Builder.obtain(displayedTitle, 0, displayedTitle.length, titleStrokePaint, maxTextWidth)
                .setAlignment(layoutAlign)
                .setLineSpacing(0f, 1.05f)
                .build()
        } else null

        val subLayout = if (overlay.subtitle.isNotBlank()) {
            StaticLayout.Builder.obtain(overlay.subtitle, 0, overlay.subtitle.length, subPaint, maxTextWidth)
                .setAlignment(layoutAlign)
                .setLineSpacing(0f, 1.1f)
                .build()
        } else null

        val subStrokeLayout = if (overlay.subtitle.isNotBlank() && subStrokePaint != null) {
            StaticLayout.Builder.obtain(overlay.subtitle, 0, overlay.subtitle.length, subStrokePaint, maxTextWidth)
                .setAlignment(layoutAlign)
                .setLineSpacing(0f, 1.1f)
                .build()
        } else null

        val titleActualW = titleLayout?.let { maxLineWidth(it) } ?: 0f
        val subActualW = subLayout?.let { maxLineWidth(it) } ?: 0f
        val contentW = max(titleActualW, subActualW).coerceAtLeast(60f)
        val contentH = (titleLayout?.height?.toFloat() ?: 0f) +
            (if (titleLayout != null && subLayout != null) 6f * scale else 0f) +
            (subLayout?.height?.toFloat() ?: 0f)

        val padX = 18f * scale
        val padY = 12f * scale
        val boxW = (contentW + padX * 2f).coerceAtMost(w * 0.9f)
        val boxH = contentH + padY * 2f

        val anchorX = w * overlay.position.normX
        val anchorY = h * overlay.position.normY

        val boxLeft = when {
            overlay.position.normX <= 0.15f -> anchorX
            overlay.position.normX >= 0.85f -> anchorX - boxW
            else -> anchorX - boxW * 0.5f
        }.coerceIn(w * 0.04f, (w * 0.96f - boxW).coerceAtLeast(w * 0.04f))

        val boxTop = (anchorY - boxH * 0.5f).coerceIn(h * 0.05f, (h * 0.95f - boxH).coerceAtLeast(h * 0.05f))

        canvas.save()
        val cx = boxLeft + boxW * 0.5f + offsetX
        val cy = boxTop + boxH * 0.5f + offsetY
        canvas.translate(cx, cy)
        canvas.scale(textScale, textScale)
        canvas.translate(-boxW * 0.5f, -boxH * 0.5f)

        if (clipRevealFactor < 0.999f) {
            canvas.clipRect(0f, 0f, boxW * clipRevealFactor, boxH)
        }

        drawBadgeBackground(canvas, boxW, boxH, overlay.badgeStyle, overlay.accentColorHex.toInt(), finalAlpha, scale)

        // Draw text lines centered inside the box vertically, respecting alignment horizontally
        val innerOffsetX = when (overlay.alignment) {
            TextAlignment.LEFT -> padX
            TextAlignment.CENTER -> (boxW - maxTextWidth) * 0.5f
            TextAlignment.RIGHT -> boxW - padX - maxTextWidth
        }

        var cursorY = padY
        if (titleLayout != null) {
            canvas.save()
            canvas.translate(innerOffsetX, cursorY)
            titleStrokeLayout?.draw(canvas)
            titleLayout.draw(canvas)
            canvas.restore()
            cursorY += titleLayout.height + 6f * scale
        }
        if (subLayout != null) {
            canvas.save()
            canvas.translate(innerOffsetX, cursorY)
            subStrokeLayout?.draw(canvas)
            subLayout.draw(canvas)
            canvas.restore()
        }

        canvas.restore()
    }

    private fun drawStickers(
        canvas: Canvas,
        width: Int,
        height: Int,
        stickers: List<StickerItem>,
        alphaMultiplier: Float
    ) {
        if (stickers.isEmpty()) return
        val minDim = min(width, height).toFloat().coerceAtLeast(1f)
        val unit = minDim / 360f
        val alphaInt = (255f * alphaMultiplier.coerceIn(0f, 1f)).toInt().coerceIn(0, 255)
        if (alphaInt <= 2) return

        for (st in stickers) {
            val cx = width * st.normX.coerceIn(0.08f, 0.92f)
            val cy = height * st.normY.coerceIn(0.08f, 0.92f)
            val s = st.scale.coerceIn(0.5f, 2.4f)

            canvas.save()
            canvas.translate(cx, cy)

            if (st.isTagBadge) {
                val badgePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 20f * unit * s
                    typeface = Typeface.DEFAULT_BOLD
                    color = Color.argb(alphaInt, 255, 255, 255)
                    textAlign = Paint.Align.CENTER
                }
                val textW = badgePaint.measureText(st.symbol)
                val padX = 14f * unit * s
                val padY = 8f * unit * s
                val fm = badgePaint.fontMetrics
                val textH = fm.descent - fm.ascent
                val rect = RectF(
                    -(textW * 0.5f + padX),
                    -(textH * 0.5f + padY),
                    textW * 0.5f + padX,
                    textH * 0.5f + padY
                )
                val c = st.badgeColorHex.toInt()
                val bgPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(alphaInt, Color.red(c), Color.green(c), Color.blue(c))
                    setShadowLayer(8f * unit, 0f, 3f * unit, Color.argb((alphaInt * 0.45f).toInt(), 0, 0, 0))
                }
                canvas.drawRoundRect(rect, rect.height() * 0.45f, rect.height() * 0.45f, bgPaint)
                val baseline = -(fm.ascent + fm.descent) * 0.5f
                canvas.drawText(st.symbol, 0f, baseline, badgePaint)
            } else {
                val emojiPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    textSize = 42f * unit * s
                    textAlign = Paint.Align.CENTER
                    alpha = alphaInt
                    setShadowLayer(6f * unit, 0f, 2f * unit, Color.argb((alphaInt * 0.4f).toInt(), 0, 0, 0))
                }
                val fm = emojiPaint.fontMetrics
                val baseline = -(fm.ascent + fm.descent) * 0.5f
                canvas.drawText(st.symbol, 0f, baseline, emojiPaint)
            }

            canvas.restore()
        }
    }

    private fun maxLineWidth(layout: StaticLayout): Float {
        var maxW = 0f
        for (i in 0 until layout.lineCount) {
            maxW = max(maxW, layout.getLineWidth(i))
        }
        return maxW
    }

    private fun drawBadgeBackground(
        canvas: Canvas,
        boxW: Float,
        boxH: Float,
        style: TextBadgeStyle,
        accent: Int,
        alpha: Int,
        scale: Float
    ) {
        val rect = RectF(0f, 0f, boxW, boxH)
        val r = 14f * scale
        val p = Paint(Paint.ANTI_ALIAS_FLAG)
        val aR = Color.red(accent)
        val aG = Color.green(accent)
        val aB = Color.blue(accent)

        when (style) {
            TextBadgeStyle.NONE -> Unit
            TextBadgeStyle.SOLID_PILL -> {
                p.color = Color.argb((alpha * 0.88f).toInt(), aR, aG, aB)
                canvas.drawRoundRect(rect, boxH * 0.45f, boxH * 0.45f, p)
            }
            TextBadgeStyle.OUTLINE_BOX -> {
                p.color = Color.argb((alpha * 0.35f).toInt(), 10, 11, 15)
                canvas.drawRoundRect(rect, r, r, p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 2.5f * scale
                p.color = Color.argb(alpha, aR, aG, aB)
                canvas.drawRoundRect(rect, r, r, p)
            }
            TextBadgeStyle.GLASS_BLUR -> {
                p.color = Color.argb((alpha * 0.56f).toInt(), 18, 20, 28)
                canvas.drawRoundRect(rect, r, r, p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 1.4f * scale
                p.color = Color.argb((alpha * 0.35f).toInt(), 255, 255, 255)
                canvas.drawRoundRect(rect, r, r, p)
            }
            TextBadgeStyle.NEON_GLOW -> {
                p.color = Color.argb((alpha * 0.65f).toInt(), 8, 10, 18)
                canvas.drawRoundRect(rect, r, r, p)
                p.style = Paint.Style.STROKE
                p.strokeWidth = 3f * scale
                p.color = Color.argb(alpha, aR, aG, aB)
                p.setShadowLayer(14f * scale, 0f, 0f, Color.argb(alpha, aR, aG, aB))
                canvas.drawRoundRect(rect, r, r, p)
            }
            TextBadgeStyle.RIBBON_TAG -> {
                p.color = Color.argb((alpha * 0.72f).toInt(), 14, 16, 23)
                canvas.drawRoundRect(rect, 6f * scale, 6f * scale, p)
                val bar = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    color = Color.argb(alpha, aR, aG, aB)
                }
                canvas.drawRect(0f, 0f, 6f * scale, boxH, bar)
            }
            TextBadgeStyle.CINEMA_BAR -> {
                p.color = Color.argb((alpha * 0.78f).toInt(), 0, 0, 0)
                canvas.drawRect(0f, 0f, boxW, boxH, p)
                val line = Paint().apply {
                    color = Color.argb(alpha, aR, aG, aB)
                    strokeWidth = 2f * scale
                }
                canvas.drawLine(0f, 0f, boxW, 0f, line)
                canvas.drawLine(0f, boxH, boxW, boxH, line)
            }
            TextBadgeStyle.BRUTAL_SHADOW -> {
                val shadowRect = RectF(5f * scale, 5f * scale, boxW + 5f * scale, boxH + 5f * scale)
                p.color = Color.argb(alpha, aR, aG, aB)
                canvas.drawRect(shadowRect, p)
                p.color = Color.argb((alpha * 0.94f).toInt(), 18, 20, 26)
                canvas.drawRect(rect, p)
            }
            TextBadgeStyle.GRADIENT_POP -> {
                p.shader = LinearGradient(
                    0f, 0f, boxW, boxH,
                    Color.argb((alpha * 0.92f).toInt(), aR, aG, aB),
                    Color.argb((alpha * 0.92f).toInt(), (aR / 2 + 80).coerceAtMost(255), (aG / 2 + 40).coerceAtMost(255), 220),
                    Shader.TileMode.CLAMP
                )
                canvas.drawRoundRect(rect, r, r, p)
            }
            TextBadgeStyle.MINIMAL_UNDERLINE -> {
                p.color = Color.argb(alpha, aR, aG, aB)
                canvas.drawRoundRect(
                    RectF(boxW * 0.15f, boxH - 4f * scale, boxW * 0.85f, boxH),
                    2f * scale, 2f * scale, p
                )
            }
        }
    }

    private fun smoothStep(x: Float): Float {
        val c = x.coerceIn(0f, 1f)
        return c * c * (3f - 2f * c)
    }

    private fun easeOutCubic(x: Float): Float {
        val inv = 1f - x.coerceIn(0f, 1f)
        return 1f - inv * inv * inv
    }

    private fun easeOutBack(x: Float): Float {
        val c1 = 1.70158f
        val c3 = c1 + 1f
        val t = x.coerceIn(0f, 1f) - 1f
        return 1f + c3 * t * t * t + c1 * t * t
    }

    private fun easeOutBounce(x: Float): Float {
        var t = x.coerceIn(0f, 1f)
        val n1 = 7.5625f
        val d1 = 2.75f
        return when {
            t < 1f / d1 -> n1 * t * t
            t < 2f / d1 -> {
                t -= 1.5f / d1
                n1 * t * t + 0.75f
            }
            t < 2.5f / d1 -> {
                t -= 2.25f / d1
                n1 * t * t + 0.9375f
            }
            else -> {
                t -= 2.625f / d1
                n1 * t * t + 0.984375f
            }
        }
    }
}
