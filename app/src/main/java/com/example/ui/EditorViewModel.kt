package com.example.ui

import android.app.Application
import android.graphics.Bitmap
import android.graphics.Typeface
import android.net.Uri
import android.provider.OpenableColumns
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.Catalogs
import com.example.data.LocalDraftStorage
import com.example.engine.AudioSynthEngine
import com.example.engine.BitmapManager
import com.example.engine.SlideshowRenderer
import com.example.engine.VideoExporter
import com.example.model.*
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class EditorUiState(
    val currentScreen: AppScreen = AppScreen.HOME,
    val homeTab: HomeTab = HomeTab.TEMPLATES,
    val project: SlideshowProject,
    val recentProjects: List<SlideshowProject> = emptyList(),
    val userProfile: UserProfile = UserProfile(),
    val generalSettings: GeneralSettings = GeneralSettings(),
    val selectedSlideIndex: Int = 0,
    val activeTab: EditorTab? = null,
    val isPlaying: Boolean = false,
    val currentTimeSec: Float = 0f,
    val totalDurationSec: Float = 0f,
    val bitmapRevision: Int = 0,
    val showTemplateSheet: Boolean = false,
    val showExportSheet: Boolean = false,
    val showTransitionSheetForIndex: Int? = null,
    val showSlotEditorForIndex: Int? = null,
    val showRenameDialog: Boolean = false,
    val showSafeZoneGuide: Boolean = false,
    val exportState: ExportState = ExportState.Idle,
    val snackbarMessage: String? = null
) {
    val selectedSlide: SlideItem?
        get() = project.slides.getOrNull(selectedSlideIndex)
}

class EditorViewModel(application: Application) : AndroidViewModel(application) {

    private val appContext = application.applicationContext
    private val draftStorage = LocalDraftStorage(appContext)
    val bitmapManager = BitmapManager(appContext)
    private val audioSynthEngine = AudioSynthEngine(appContext)
    private val videoExporter = VideoExporter(appContext, bitmapManager, audioSynthEngine)
    val typefaceCache = mutableMapOf<OverlayFont, Typeface?>()

    private val _uiState = MutableStateFlow(createInitialState())
    val uiState: StateFlow<EditorUiState> = _uiState.asStateFlow()

    private var playbackJob: Job? = null
    private var exportJob: Job? = null

    init {
        preloadSlideBitmaps(_uiState.value.project.slides)
    }

    private fun createInitialState(): EditorUiState {
        val recent = draftStorage.loadRecentProjects()
        val (profile, settings) = draftStorage.loadProfileAndSettings()
        val placeholderProject = Catalogs.createDefaultProject().copy(
            id = UUID.randomUUID().toString(),
            aspectRatio = settings.defaultAspectRatio
        )
        val (_, total) = SlideshowRenderer.buildTimeline(placeholderProject.slides)
        return EditorUiState(
            currentScreen = AppScreen.HOME,
            homeTab = HomeTab.TEMPLATES,
            project = placeholderProject,
            recentProjects = recent,
            userProfile = profile,
            generalSettings = settings,
            selectedSlideIndex = 0,
            totalDurationSec = total
        )
    }

    private val inFlightVideoBuckets = HashSet<String>()

    fun getBitmapForPreview(source: SlideSource, localTimeSec: Float = 0f): Bitmap? {
        if (source is SlideSource.UserUri && source.isVideo && localTimeSec >= 0.2f) {
            val bucketMs = ((localTimeSec.coerceAtLeast(0f) * 1000f).toLong() / 200L) * 200L
            val bucketKey = "${source.uriString}:$bucketMs"
            if (!inFlightVideoBuckets.contains(bucketKey)) {
                inFlightVideoBuckets.add(bucketKey)
                viewModelScope.launch(kotlinx.coroutines.Dispatchers.IO) {
                    bitmapManager.getVideoFrameBlocking(source.uriString, localTimeSec, 960)
                    _uiState.update { it.copy(bitmapRevision = it.bitmapRevision + 1) }
                }
            }
            val cachedFrame = bitmapManager.getVideoFrameBlockingIfCachedOnly(source.uriString, bucketMs, 960)
            if (cachedFrame != null) return cachedFrame
        }
        return bitmapManager.getCachedPreview(source)
    }

    private fun preloadSlideBitmaps(slides: List<SlideItem>) {
        viewModelScope.launch {
            var loadedAny = false
            slides.forEach { slide ->
                if (bitmapManager.getCachedPreview(slide.source) == null) {
                    bitmapManager.loadPreviewBitmap(slide.source, maxEdge = 960)
                    loadedAny = true
                }
            }
            if (loadedAny) {
                _uiState.update { it.copy(bitmapRevision = it.bitmapRevision + 1) }
            }
        }
    }

    private fun updateProject(transform: (SlideshowProject) -> SlideshowProject) {
        _uiState.update { current ->
            val updated = transform(current.project).copy(updatedAtMillis = System.currentTimeMillis())
            val (_, total) = SlideshowRenderer.buildTimeline(updated.slides)
            val clampedIdx = current.selectedSlideIndex.coerceIn(0, (updated.slides.size - 1).coerceAtLeast(0))
            val clampedTime = current.currentTimeSec.coerceIn(0f, total.coerceAtLeast(0f))
            val updatedHistory = if (current.generalSettings.autoSaveDraft) {
                draftStorage.saveProjectToHistory(updated)
            } else {
                current.recentProjects
            }
            current.copy(
                project = updated,
                recentProjects = updatedHistory,
                selectedSlideIndex = clampedIdx,
                currentTimeSec = clampedTime,
                totalDurationSec = total
            )
        }
    }

    private fun updateSelectedSlide(transform: (SlideItem) -> SlideItem) {
        val idx = _uiState.value.selectedSlideIndex
        updateProject { proj ->
            if (idx !in proj.slides.indices) return@updateProject proj
            val mutable = proj.slides.toMutableList()
            mutable[idx] = transform(mutable[idx])
            proj.copy(slides = mutable)
        }
    }

    fun togglePlayPause() {
        if (_uiState.value.isPlaying) {
            pausePlayback()
        } else {
            startPlayback()
        }
    }

    fun startPlayback() {
        val state = _uiState.value
        if (state.project.slides.isEmpty()) return
        val total = state.totalDurationSec.coerceAtLeast(0.5f)
        val startAt = if (state.currentTimeSec >= total - 0.05f) 0f else state.currentTimeSec

        playbackJob?.cancel()
        _uiState.update { it.copy(isPlaying = true, currentTimeSec = startAt) }

        audioSynthEngine.startPlayback(
            scope = viewModelScope,
            selection = state.project.musicSelection,
            startTimeSec = startAt,
            volume = state.project.musicVolume,
            fadeInOut = state.project.musicFadeInOut,
            totalDurationSec = total
        )

        playbackJob = viewModelScope.launch {
            var lastTickNs = System.nanoTime()
            while (true) {
                delay(32L)
                val nowNs = System.nanoTime()
                val dt = ((nowNs - lastTickNs) / 1_000_000_000f).coerceIn(0f, 0.1f)
                lastTickNs = nowNs

                val cur = _uiState.value
                if (!cur.isPlaying) break

                val nextTime = cur.currentTimeSec + dt
                val (slots, tot) = SlideshowRenderer.buildTimeline(cur.project.slides)
                if (nextTime >= tot) {
                    // Loop back or stop cleanly at start
                    _uiState.update { it.copy(currentTimeSec = 0f, selectedSlideIndex = 0, isPlaying = false) }
                    audioSynthEngine.stopPlayback()
                    break
                } else {
                    val activeSlide = SlideshowRenderer.findActiveSlideIndex(slots, nextTime)
                    _uiState.update {
                        it.copy(
                            currentTimeSec = nextTime,
                            selectedSlideIndex = activeSlide
                        )
                    }
                }
            }
        }
    }

    fun pausePlayback() {
        playbackJob?.cancel()
        playbackJob = null
        audioSynthEngine.stopPlayback()
        _uiState.update { it.copy(isPlaying = false) }
    }

    fun seekTo(timeSec: Float) {
        val state = _uiState.value
        val clamped = timeSec.coerceIn(0f, state.totalDurationSec.coerceAtLeast(0f))
        val (slots, _) = SlideshowRenderer.buildTimeline(state.project.slides)
        val slideIdx = SlideshowRenderer.findActiveSlideIndex(slots, clamped)
        val wasPlaying = state.isPlaying
        if (wasPlaying) {
            pausePlayback()
        }
        _uiState.update { it.copy(currentTimeSec = clamped, selectedSlideIndex = slideIdx) }
    }

    fun selectSlide(index: Int) {
        val slides = _uiState.value.project.slides
        if (index !in slides.indices) return
        val (slots, _) = SlideshowRenderer.buildTimeline(slides)
        val startSec = slots.getOrNull(index)?.startSec ?: 0f
        if (_uiState.value.isPlaying) pausePlayback()
        _uiState.update {
            it.copy(
                selectedSlideIndex = index,
                currentTimeSec = startSec + 0.35f.coerceAtMost(slides[index].durationSec * 0.4f)
            )
        }
    }

    fun selectTab(tab: EditorTab) {
        _uiState.update { state ->
            state.copy(activeTab = if (state.activeTab == tab) null else tab)
        }
    }

    fun openTextTab() {
        _uiState.update { it.copy(activeTab = EditorTab.TEKS) }
    }

    fun toggleSafeZoneGuide() {
        _uiState.update { it.copy(showSafeZoneGuide = !it.showSafeZoneGuide) }
    }

    fun closeToolPanel() {
        _uiState.update { it.copy(activeTab = null) }
    }

    fun setAspectRatio(ratio: AspectRatioOption) {
        updateProject { it.copy(aspectRatio = ratio) }
    }

    fun renameProject(newName: String) {
        val cleaned = newName.trim().take(40).ifBlank { "Proyek Slideshow" }
        updateProject { it.copy(name = cleaned) }
        _uiState.update { it.copy(showRenameDialog = false) }
    }

    fun addUserPhotos(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val currentTheme = Catalogs.VISUAL_THEMES.find { it.id == _uiState.value.project.selectedThemeId }
            ?: Catalogs.VISUAL_THEMES.first()
        val startCount = _uiState.value.project.slides.size
        val newSlides = uris.mapIndexed { idx, uri ->
            SlideItem(
                id = UUID.randomUUID().toString(),
                source = SlideSource.UserUri(uri.toString()),
                label = "Foto ${startCount + idx + 1}",
                durationSec = 3.0f,
                filter = currentTheme.defaultFilter,
                overlays = currentTheme.defaultOverlays,
                kenBurns = currentTheme.defaultKenBurns,
                transitionToNext = currentTheme.defaultTransition,
                transitionDurationSec = 0.6f,
                textOverlay = SlideTextOverlay(
                    badgeStyle = currentTheme.defaultBadge,
                    animation = currentTheme.defaultAnimation,
                    font = currentTheme.defaultFont,
                    colorHex = currentTheme.textColorHex,
                    accentColorHex = currentTheme.primaryColorHex
                )
            )
        }
        updateProject { proj -> proj.copy(slides = proj.slides + newSlides) }
        preloadSlideBitmaps(newSlides)
        selectSlide(startCount)
        showMessage("${newSlides.size} foto ditambahkan")
    }

    fun duplicateSelectedSlide() {
        val idx = _uiState.value.selectedSlideIndex
        val slides = _uiState.value.project.slides
        if (idx !in slides.indices) return
        val copy = slides[idx].copy(
            id = UUID.randomUUID().toString(),
            label = "${slides[idx].label} (Salinan)"
        )
        updateProject { proj ->
            val mutable = proj.slides.toMutableList()
            mutable.add(idx + 1, copy)
            proj.copy(slides = mutable)
        }
        selectSlide(idx + 1)
    }

    fun deleteSelectedSlide() {
        val slides = _uiState.value.project.slides
        if (slides.size <= 1) {
            showMessage("Minimal harus ada 1 slide")
            return
        }
        val idx = _uiState.value.selectedSlideIndex
        if (idx !in slides.indices) return
        updateProject { proj ->
            val mutable = proj.slides.toMutableList()
            mutable.removeAt(idx)
            proj.copy(slides = mutable)
        }
        selectSlide(idx.coerceAtMost(slides.size - 2))
    }

    fun moveSlide(fromIndex: Int, toIndex: Int) {
        val slides = _uiState.value.project.slides
        if (fromIndex !in slides.indices || toIndex !in slides.indices || fromIndex == toIndex) return
        updateProject { proj ->
            val mutable = proj.slides.toMutableList()
            val item = mutable.removeAt(fromIndex)
            mutable.add(toIndex, item)
            proj.copy(slides = mutable)
        }
        selectSlide(toIndex)
    }

    fun setSelectedSlideDuration(durationSec: Float) {
        val clamped = durationSec.coerceIn(0.5f, 10.0f)
        updateSelectedSlide { it.copy(durationSec = clamped) }
    }

    fun matchAllSlideDurations() {
        val targetDur = _uiState.value.selectedSlide?.durationSec ?: 3.0f
        updateProject { proj ->
            proj.copy(slides = proj.slides.map { it.copy(durationSec = targetDur) })
        }
        showMessage("Semua slide disamakan ke ${"%.1f".format(targetDur)} detik")
    }

    fun updateTransition(slideIndex: Int, transition: TransitionType, durationSec: Float) {
        val clampedDur = durationSec.coerceIn(0.2f, 1.5f)
        updateProject { proj ->
            if (slideIndex !in proj.slides.indices) return@updateProject proj
            val mutable = proj.slides.toMutableList()
            mutable[slideIndex] = mutable[slideIndex].copy(
                transitionToNext = transition,
                transitionDurationSec = clampedDur
            )
            proj.copy(slides = mutable)
        }
    }

    fun applyTransitionToAll(transition: TransitionType, durationSec: Float) {
        val clampedDur = durationSec.coerceIn(0.2f, 1.5f)
        var lockedCount = 0
        updateProject { proj ->
            proj.copy(
                slides = proj.slides.map {
                    if (it.isStyleLocked) {
                        lockedCount++
                        it
                    } else {
                        it.copy(transitionToNext = transition, transitionDurationSec = clampedDur)
                    }
                }
            )
        }
        val suffix = if (lockedCount > 0) " ($lockedCount slot terkunci aman)" else ""
        showMessage("Transisi ${transition.label} diterapkan$suffix")
    }

    fun updateTextOverlay(transform: (SlideTextOverlay) -> SlideTextOverlay) {
        updateSelectedSlide { slide -> slide.copy(textOverlay = transform(slide.textOverlay)) }
    }

    fun applyTextStyleToAll() {
        val src = _uiState.value.selectedSlide?.textOverlay ?: return
        var lockedCount = 0
        updateProject { proj ->
            proj.copy(
                slides = proj.slides.map { s ->
                    if (s.isStyleLocked) {
                        lockedCount++
                        s
                    } else {
                        s.copy(
                            textOverlay = s.textOverlay.copy(
                                badgeStyle = src.badgeStyle,
                                animation = src.animation,
                                font = src.font,
                                fontSizeSp = src.fontSizeSp,
                                colorHex = src.colorHex,
                                accentColorHex = src.accentColorHex,
                                strokeWidthDp = src.strokeWidthDp,
                                strokeColorHex = src.strokeColorHex,
                                shadowEnabled = src.shadowEnabled,
                                alignment = src.alignment,
                                position = src.position
                            )
                        )
                    }
                }
            )
        }
        val suffix = if (lockedCount > 0) " ($lockedCount slot terkunci aman)" else ""
        showMessage("Gaya teks diterapkan ke semua slide$suffix")
    }

    fun setFilter(filter: ColorFilterType) {
        updateSelectedSlide { it.copy(filter = filter) }
    }

    fun toggleAtmosphericOverlay(overlay: AtmosphericOverlay) {
        updateSelectedSlide { slide ->
            val next = slide.overlays.toMutableSet()
            if (!next.add(overlay)) next.remove(overlay)
            slide.copy(overlays = next)
        }
    }

    fun setKenBurns(kenBurns: KenBurnsType) {
        updateSelectedSlide { it.copy(kenBurns = kenBurns) }
    }

    fun applyFilterToAll() {
        val src = _uiState.value.selectedSlide ?: return
        var lockedCount = 0
        updateProject { proj ->
            proj.copy(
                slides = proj.slides.map {
                    if (it.isStyleLocked) {
                        lockedCount++
                        it
                    } else {
                        it.copy(filter = src.filter)
                    }
                }
            )
        }
        val suffix = if (lockedCount > 0) " ($lockedCount slot terkunci aman)" else ""
        showMessage("Filter ${src.filter.label} diterapkan$suffix")
    }

    fun applyVisualEffectsToAll() {
        val src = _uiState.value.selectedSlide ?: return
        var lockedCount = 0
        updateProject { proj ->
            proj.copy(
                slides = proj.slides.map {
                    if (it.isStyleLocked) {
                        lockedCount++
                        it
                    } else {
                        it.copy(
                            filter = src.filter,
                            overlays = src.overlays,
                            kenBurns = src.kenBurns
                        )
                    }
                }
            )
        }
        val suffix = if (lockedCount > 0) " ($lockedCount slot terkunci aman)" else ""
        showMessage("Filter & efek diterapkan$suffix")
    }

    fun addSticker(preset: StickerPreset) {
        val existingCount = _uiState.value.selectedSlide?.stickers?.size ?: 0
        val staggerY = (0.22f + (existingCount % 3) * 0.14f).coerceIn(0.15f, 0.80f)
        val sticker = StickerItem(
            id = UUID.randomUUID().toString(),
            symbol = preset.symbol,
            label = preset.label,
            normX = 0.50f,
            normY = staggerY,
            scale = 1.0f,
            isTagBadge = preset.isTagBadge,
            badgeColorHex = preset.badgeColorHex
        )
        updateSelectedSlide { slide ->
            slide.copy(stickers = slide.stickers + sticker)
        }
    }

    fun updateSticker(stickerId: String, transform: (StickerItem) -> StickerItem) {
        updateSelectedSlide { slide ->
            slide.copy(
                stickers = slide.stickers.map { st ->
                    if (st.id == stickerId) transform(st) else st
                }
            )
        }
    }

    fun removeSticker(stickerId: String) {
        updateSelectedSlide { slide ->
            slide.copy(stickers = slide.stickers.filterNot { it.id == stickerId })
        }
    }

    fun applyStickersToAll() {
        val srcStickers = _uiState.value.selectedSlide?.stickers ?: return
        var lockedCount = 0
        updateProject { proj ->
            proj.copy(
                slides = proj.slides.map { slide ->
                    if (slide.isStyleLocked) {
                        lockedCount++
                        slide
                    } else {
                        slide.copy(
                            stickers = srcStickers.map { it.copy(id = UUID.randomUUID().toString()) }
                        )
                    }
                }
            )
        }
        val suffix = if (lockedCount > 0) " ($lockedCount slot terkunci aman)" else ""
        showMessage("Stiker diterapkan ke semua slot$suffix")
    }

    fun selectMusic(selection: MusicSelection) {
        updateProject { it.copy(musicSelection = selection) }
        if (_uiState.value.isPlaying) {
            val st = _uiState.value
            audioSynthEngine.startPlayback(
                scope = viewModelScope,
                selection = selection,
                startTimeSec = st.currentTimeSec,
                volume = st.project.musicVolume,
                fadeInOut = st.project.musicFadeInOut,
                totalDurationSec = st.totalDurationSec
            )
        }
    }

    fun selectLocalMusicUri(uri: Uri) {
        val name = queryFileName(uri) ?: "Musik Lokal"
        selectMusic(MusicSelection.LocalFile(uri.toString(), name))
        showMessage("Musik lokal dipilih: $name")
    }

    fun setMusicVolume(volume: Float) {
        val clamped = volume.coerceIn(0f, 1f)
        updateProject { it.copy(musicVolume = clamped) }
        audioSynthEngine.updateVolume(clamped)
    }

    fun toggleMusicFade() {
        updateProject { it.copy(musicFadeInOut = !it.musicFadeInOut) }
    }

    fun tapBeat() {
        val state = _uiState.value
        val wasPlaying = state.isPlaying
        val tapTime = if (!wasPlaying) {
            startPlayback()
            _uiState.value.currentTimeSec
        } else {
            state.currentTimeSec
        }.coerceAtLeast(0f)

        updateProject { proj ->
            val sorted = proj.beatMarkersSec.toMutableList()
            if (sorted.none { kotlin.math.abs(it - tapTime) < 0.18f }) {
                sorted.add(tapTime)
                sorted.sort()
            }
            proj.copy(beatMarkersSec = sorted)
        }
    }

    fun clearBeats() {
        updateProject { it.copy(beatMarkersSec = emptyList()) }
        showMessage("Semua penanda beat dihapus")
    }

    fun autoSplitToBeats() {
        val rawBeats = _uiState.value.project.beatMarkersSec.sorted()
        if (rawBeats.isEmpty()) {
            showMessage("Ketuk Tap Beat mengikuti irama terlebih dahulu")
            return
        }

        val significantBeats = mutableListOf<Float>()
        rawBeats.forEach { t ->
            if (significantBeats.isEmpty()) {
                if (t >= 0.45f) significantBeats.add(t)
            } else if (t - significantBeats.last() >= 0.45f) {
                significantBeats.add(t)
            }
        }

        val intervals: List<Float> = if (significantBeats.isEmpty()) {
            // Fallback to difference between raw beats or 1.0s
            val diff = if (rawBeats.size >= 2) (rawBeats.last() - rawBeats.first()).coerceIn(0.5f, 10f) else 1.2f
            listOf(diff)
        } else if (significantBeats.size == 1) {
            listOf(significantBeats[0].coerceIn(0.5f, 10f))
        } else {
            (listOf(0f) + significantBeats).zipWithNext { a, b -> (b - a).coerceIn(0.5f, 10f) }
        }

        updateProject { proj ->
            val updatedSlides = proj.slides.mapIndexed { idx, slide ->
                val targetDur = intervals[idx % intervals.size].coerceIn(0.5f, 10f)
                val safeTransDur = slide.transitionDurationSec.coerceAtMost((targetDur * 0.4f).coerceAtLeast(0.2f))
                slide.copy(
                    durationSec = targetDur,
                    transitionDurationSec = safeTransDur
                )
            }
            proj.copy(slides = updatedSlides)
        }
        seekTo(0f)
        showMessage("Durasi ${ _uiState.value.project.slides.size } slot disinkronkan ke ${rawBeats.size} beat")
    }

    fun applyTheme(theme: VisualTheme) {
        var lockedCount = 0
        updateProject { proj ->
            proj.copy(
                selectedThemeId = theme.id,
                slides = proj.slides.map { slide ->
                    if (slide.isStyleLocked) {
                        lockedCount++
                        slide
                    } else {
                        slide.copy(
                            filter = theme.defaultFilter,
                            overlays = theme.defaultOverlays,
                            kenBurns = theme.defaultKenBurns,
                            transitionToNext = theme.defaultTransition,
                            textOverlay = slide.textOverlay.copy(
                                badgeStyle = theme.defaultBadge,
                                animation = theme.defaultAnimation,
                                font = theme.defaultFont,
                                colorHex = theme.textColorHex,
                                accentColorHex = theme.primaryColorHex
                            )
                        )
                    }
                }
            )
        }
        val msg = if (lockedCount > 0) {
            "Tema ${theme.name} diterapkan ($lockedCount slot terkunci tetap aman)"
        } else {
            "Tema ${theme.name} diterapkan"
        }
        showMessage(msg)
    }

    fun applyTemplate(template: ProjectTemplate) {
        val theme = Catalogs.VISUAL_THEMES.find { it.id == template.themeId }
            ?: Catalogs.VISUAL_THEMES.first()
        updateProject { proj ->
            val updatedSlides = proj.slides.mapIndexed { idx, slide ->
                val sample = template.sampleTitles.getOrNull(idx % template.sampleTitles.size)
                val keepUserText = slide.textOverlay.title.isNotBlank() &&
                    slide.source is SlideSource.UserUri
                slide.copy(
                    durationSec = template.slideDurationSec,
                    filter = theme.defaultFilter,
                    overlays = theme.defaultOverlays,
                    kenBurns = theme.defaultKenBurns,
                    transitionToNext = theme.defaultTransition,
                    transitionDurationSec = template.transitionDurationSec,
                    textOverlay = slide.textOverlay.copy(
                        title = if (keepUserText) slide.textOverlay.title else (sample?.first ?: slide.textOverlay.title),
                        subtitle = if (keepUserText) slide.textOverlay.subtitle else (sample?.second ?: slide.textOverlay.subtitle),
                        badgeStyle = theme.defaultBadge,
                        animation = theme.defaultAnimation,
                        font = theme.defaultFont,
                        colorHex = theme.textColorHex,
                        accentColorHex = theme.primaryColorHex
                    )
                )
            }
            proj.copy(
                name = template.name,
                aspectRatio = template.aspectRatio,
                selectedThemeId = theme.id,
                musicSelection = MusicSelection.BuiltIn(template.musicTrackId),
                slides = updatedSlides
            )
        }
        setTemplateSheetVisible(false)
        seekTo(0f)
        showMessage("Template ${template.name} siap diputar")
    }

    fun resetToDemoProject() {
        pausePlayback()
        val fresh = draftStorage.resetToDemo()
        val (_, total) = SlideshowRenderer.buildTimeline(fresh.slides)
        _uiState.update {
            it.copy(
                project = fresh,
                selectedSlideIndex = 0,
                currentTimeSec = 0f,
                totalDurationSec = total,
                showRenameDialog = false
            )
        }
        preloadSlideBitmaps(fresh.slides)
        showMessage("Proyek demo 10 slide dimuat ulang")
    }

    fun setTemplateSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(showTemplateSheet = visible) }
    }

    fun setExportSheetVisible(visible: Boolean) {
        if (visible && _uiState.value.isPlaying) pausePlayback()
        _uiState.update {
            it.copy(
                showExportSheet = visible,
                exportState = if (visible && it.exportState !is ExportState.Exporting) ExportState.Idle else it.exportState
            )
        }
    }

    fun openTransitionPicker(slideIndex: Int?) {
        _uiState.update { it.copy(showTransitionSheetForIndex = slideIndex) }
    }

    fun setRenameDialogVisible(visible: Boolean) {
        _uiState.update { it.copy(showRenameDialog = visible) }
    }

    fun startExport(is1080p: Boolean) {
        if (_uiState.value.exportState is ExportState.Exporting) return
        pausePlayback()
        val proj = _uiState.value.project
        exportJob = viewModelScope.launch {
            _uiState.update { it.copy(exportState = ExportState.Exporting(0.01f, "Memulai export...")) }
            try {
                val result = videoExporter.exportToMp4(proj, is1080p) { progress, status ->
                    _uiState.update { st ->
                        if (st.exportState is ExportState.Exporting) {
                            st.copy(exportState = ExportState.Exporting(progress, status))
                        } else st
                    }
                }
                _uiState.update {
                    it.copy(
                        exportState = ExportState.Success(
                            fileName = result.fileName,
                            uriString = result.uriString,
                            resolutionLabel = result.resolutionLabel
                        )
                    )
                }
            } catch (_: kotlinx.coroutines.CancellationException) {
                _uiState.update { it.copy(exportState = ExportState.Idle) }
                showMessage("Export dibatalkan")
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        exportState = ExportState.Error(
                            e.localizedMessage ?: "Gagal mengekspor video di perangkat ini"
                        )
                    )
                }
            }
        }
    }

    fun cancelExport() {
        exportJob?.cancel()
        exportJob = null
        _uiState.update { it.copy(exportState = ExportState.Idle) }
    }

    fun consumeSnackbar() {
        _uiState.update { it.copy(snackbarMessage = null) }
    }

    private fun showMessage(msg: String) {
        _uiState.update { it.copy(snackbarMessage = msg) }
    }

    private fun queryFileName(uri: Uri): String? {
        return try {
            appContext.contentResolver.query(uri, null, null, null, null)?.use { cursor ->
                val nameCol = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                if (nameCol >= 0 && cursor.moveToFirst()) cursor.getString(nameCol) else null
            }
        } catch (_: Exception) {
            null
        }
    }

    fun selectHomeTab(tab: HomeTab) {
        when (tab) {
            HomeTab.TEMPLATES -> _uiState.update { it.copy(homeTab = HomeTab.TEMPLATES) }
            HomeTab.CREATE -> createNewProjectAndOpenEditor()
            HomeTab.PROFILE -> _uiState.update { it.copy(homeTab = HomeTab.PROFILE) }
        }
    }

    fun openTemplateInEditor(template: ProjectTemplate) {
        pausePlayback()
        val theme = Catalogs.VISUAL_THEMES.find { it.id == template.themeId }
            ?: Catalogs.VISUAL_THEMES.first()
        val baseSlides = Catalogs.createDefaultDemoSlides().mapIndexed { idx, slide ->
            val sample = template.sampleTitles.getOrNull(idx % template.sampleTitles.size)
            slide.copy(
                durationSec = template.slideDurationSec,
                filter = theme.defaultFilter,
                overlays = theme.defaultOverlays,
                kenBurns = theme.defaultKenBurns,
                transitionToNext = theme.defaultTransition,
                transitionDurationSec = template.transitionDurationSec,
                textOverlay = slide.textOverlay.copy(
                    title = sample?.first ?: slide.textOverlay.title,
                    subtitle = sample?.second ?: slide.textOverlay.subtitle,
                    badgeStyle = theme.defaultBadge,
                    animation = theme.defaultAnimation,
                    font = theme.defaultFont,
                    colorHex = theme.textColorHex,
                    accentColorHex = theme.primaryColorHex
                )
            )
        }
        val newProj = SlideshowProject(
            id = UUID.randomUUID().toString(),
            name = template.name,
            aspectRatio = template.aspectRatio,
            slides = baseSlides,
            selectedThemeId = theme.id,
            musicSelection = MusicSelection.BuiltIn(template.musicTrackId),
            musicVolume = 0.75f,
            musicFadeInOut = true,
            updatedAtMillis = System.currentTimeMillis()
        )
        enterEditorWithProject(newProj, "Template ${template.name} terpasang")
    }

    fun createNewProjectAndOpenEditor() {
        pausePlayback()
        val settings = _uiState.value.generalSettings
        val count = _uiState.value.recentProjects.size + 1
        val newProj = Catalogs.createDefaultProject().copy(
            id = UUID.randomUUID().toString(),
            name = "Proyek Baru $count",
            aspectRatio = settings.defaultAspectRatio,
            updatedAtMillis = System.currentTimeMillis()
        )
        enterEditorWithProject(newProj, "Proyek baru dibuat")
    }

    fun openRecentProject(project: SlideshowProject) {
        pausePlayback()
        enterEditorWithProject(project, "Membuka ${project.name}")
    }

    private fun enterEditorWithProject(project: SlideshowProject, toastMsg: String) {
        val (_, total) = SlideshowRenderer.buildTimeline(project.slides)
        val history = draftStorage.saveProjectToHistory(project)
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.EDITOR,
                project = project,
                recentProjects = history,
                selectedSlideIndex = 0,
                activeTab = null,
                isPlaying = false,
                currentTimeSec = 0f,
                totalDurationSec = total,
                showTemplateSheet = false,
                showExportSheet = false,
                showTransitionSheetForIndex = null,
                showRenameDialog = false,
                exportState = ExportState.Idle,
                snackbarMessage = toastMsg
            )
        }
        preloadSlideBitmaps(project.slides)
    }

    fun returnToHome() {
        pausePlayback()
        val currentProj = _uiState.value.project.copy(updatedAtMillis = System.currentTimeMillis())
        val history = draftStorage.saveProjectToHistory(currentProj)
        _uiState.update {
            it.copy(
                currentScreen = AppScreen.HOME,
                homeTab = HomeTab.TEMPLATES,
                recentProjects = history,
                showTemplateSheet = false,
                showExportSheet = false,
                showTransitionSheetForIndex = null,
                showRenameDialog = false
            )
        }
    }

    fun deleteRecentProject(projectId: String) {
        val updated = draftStorage.deleteProjectFromHistory(projectId)
        _uiState.update {
            it.copy(
                recentProjects = updated,
                snackbarMessage = "Proyek dihapus dari riwayat"
            )
        }
    }

    fun loginProfile(name: String, email: String) {
        val cleanName = name.trim().ifBlank { "Kreator KlipSlide" }
        val cleanEmail = email.trim().ifBlank { "kreator@klipslide.lokal" }
        val profile = UserProfile(isLoggedIn = true, name = cleanName, email = cleanEmail)
        val settings = _uiState.value.generalSettings
        draftStorage.saveProfileAndSettings(profile, settings)
        _uiState.update {
            it.copy(
                userProfile = profile,
                snackbarMessage = "Masuk sebagai $cleanName"
            )
        }
    }

    fun logoutProfile() {
        val profile = UserProfile(isLoggedIn = false, name = "", email = "")
        val settings = _uiState.value.generalSettings
        draftStorage.saveProfileAndSettings(profile, settings)
        _uiState.update {
            it.copy(
                userProfile = profile,
                snackbarMessage = "Berhasil keluar akun"
            )
        }
    }

    fun updateGeneralSettings(transform: (GeneralSettings) -> GeneralSettings) {
        _uiState.update { current ->
            val next = transform(current.generalSettings)
            draftStorage.saveProfileAndSettings(current.userProfile, next)
            current.copy(generalSettings = next)
        }
    }

    fun openTikTokTemplateInEditor(template: TikTokTemplate) {
        pausePlayback()
        val slides = template.slots.mapIndexed { idx, bp ->
            SlideItem(
                id = UUID.randomUUID().toString(),
                source = bp.demoSource,
                label = bp.roleLabel,
                slotRole = bp.roleLabel,
                durationSec = bp.durationSec,
                filter = bp.filter,
                overlays = bp.overlays,
                kenBurns = bp.kenBurns,
                transitionToNext = bp.transitionToNext,
                transitionDurationSec = bp.transitionDurationSec,
                cropZoom = 1.0f,
                cropPanX = 0.0f,
                cropPanY = 0.0f,
                isStyleLocked = false,
                textOverlay = bp.textOverlay
            )
        }
        val newProj = SlideshowProject(
            id = UUID.randomUUID().toString(),
            name = template.name,
            aspectRatio = template.aspectRatio,
            slides = slides,
            selectedThemeId = template.themeId,
            musicSelection = MusicSelection.BuiltIn(template.musicTrackId),
            musicVolume = 0.78f,
            musicFadeInOut = true,
            updatedAtMillis = System.currentTimeMillis()
        )
        enterEditorWithProject(newProj, "Template Video Pendek ${template.name} (${slides.size} slot) siap!")
    }

    fun openSlotEditor(index: Int?) {
        _uiState.update { it.copy(showSlotEditorForIndex = index) }
    }

    fun replaceSlotMedia(slotIndex: Int, uri: Uri) {
        val mime = appContext.contentResolver.getType(uri) ?: ""
        val isVideo = mime.startsWith("video/")
        val name = queryFileName(uri)
        updateProject { proj ->
            if (slotIndex !in proj.slides.indices) return@updateProject proj
            val mutable = proj.slides.toMutableList()
            val cur = mutable[slotIndex]
            mutable[slotIndex] = cur.copy(
                source = SlideSource.UserUri(uri.toString(), isVideo = isVideo),
                label = name?.substringBeforeLast('.')?.take(24) ?: cur.label,
                cropZoom = 1.0f,
                cropPanX = 0.0f,
                cropPanY = 0.0f
            )
            proj.copy(slides = mutable)
        }
        val updatedSlide = _uiState.value.project.slides.getOrNull(slotIndex)
        if (updatedSlide != null) {
            preloadSlideBitmaps(listOf(updatedSlide))
        }
        showMessage(if (isVideo) "Video lokal dipasang di slot" else "Foto lokal dipasang di slot")
    }

    fun updateSlotCrop(slotIndex: Int, zoom: Float, panX: Float, panY: Float) {
        updateProject { proj ->
            if (slotIndex !in proj.slides.indices) return@updateProject proj
            val mutable = proj.slides.toMutableList()
            mutable[slotIndex] = mutable[slotIndex].copy(
                cropZoom = zoom.coerceIn(1.0f, 3.0f),
                cropPanX = panX.coerceIn(-1.0f, 1.0f),
                cropPanY = panY.coerceIn(-1.0f, 1.0f)
            )
            proj.copy(slides = mutable)
        }
    }

    fun resetSlotCrop(slotIndex: Int) {
        updateSlotCrop(slotIndex, 1.0f, 0f, 0f)
    }

    fun toggleSlotStyleLock(slotIndex: Int) {
        var nowLocked = false
        updateProject { proj ->
            if (slotIndex !in proj.slides.indices) return@updateProject proj
            val mutable = proj.slides.toMutableList()
            nowLocked = !mutable[slotIndex].isStyleLocked
            mutable[slotIndex] = mutable[slotIndex].copy(isStyleLocked = nowLocked)
            proj.copy(slides = mutable)
        }
        showMessage(if (nowLocked) "Gaya slot dikunci (aman saat ganti tema)" else "Kunci gaya slot dibuka")
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
        exportJob?.cancel()
        audioSynthEngine.stopPlayback()
    }
}
