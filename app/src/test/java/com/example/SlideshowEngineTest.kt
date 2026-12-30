package com.example

import android.content.Context
import android.graphics.Bitmap
import android.graphics.Canvas
import android.graphics.Typeface
import androidx.test.core.app.ApplicationProvider
import com.example.data.Catalogs
import com.example.data.LocalDraftStorage
import com.example.data.TikTokTemplatesCatalog
import com.example.engine.BitmapManager
import com.example.engine.SlideshowRenderer
import com.example.model.*
import org.junit.Assert.*
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class SlideshowEngineTest {

    @Test
    fun `catalogs meet exact counts`() {
        assertEquals(10, Catalogs.createDefaultDemoSlides().size)
        assertEquals(20, Catalogs.VISUAL_THEMES.size)
        assertEquals(20, Catalogs.PROJECT_TEMPLATES.size)
        assertEquals(15, TikTokTemplatesCatalog.TIKTOK_TEMPLATES.size)
        assertEquals(10, Catalogs.BUILT_IN_MUSIC_TRACKS.size)
        assertEquals(20, TransitionType.entries.size)
        assertEquals(10, ColorFilterType.entries.size)
        assertEquals(4, AtmosphericOverlay.entries.size)
        assertEquals(10, KenBurnsType.entries.size)
        assertEquals(10, TextBadgeStyle.entries.size)
        assertEquals(10, TextAnimationType.entries.size)
        assertEquals(10, TextPosition.entries.size)
        assertEquals(
            listOf("Template", "Teks", "Musik", "Efek", "Filter", "Transisi", "Stiker"),
            EditorTab.entries.map { it.label }
        )
        assertEquals(16, Catalogs.STICKER_PRESETS.size)
    }

    @Test
    fun `all 15 slot templates have distinct structures and 9_16 ratio without brand names`() {
        val expectedNames = setOf(
            "POV/Storytime", "Photo Dump", "Before/After", "Katalog Produk",
            "Travel Aesthetic", "Lyrics/Quote Mood", "Fit Check/OOTD", "Ucapan & Countdown",
            "Unboxing", "Tutorial Cepat", "Meme/Reaksi", "Kuliner",
            "Motivasi Pagi", "Kenangan Keluarga", "Promo UMKM"
        )
        val templates = TikTokTemplatesCatalog.TIKTOK_TEMPLATES
        assertEquals(expectedNames, templates.map { it.name }.toSet())
        val forbiddenTerms = listOf("tiktok", "capcut", "animoto", "reels", "instagram", "youtube", "shorts")
        templates.forEach { tpl ->
            assertEquals(AspectRatioOption.PORTRAIT_9_16, tpl.aspectRatio)
            assertTrue("${tpl.name} should have >= 4 slots", tpl.slots.size >= 4)
            assertTrue("${tpl.name} should have music track", tpl.musicTrackId.isNotBlank())
            forbiddenTerms.forEach { term ->
                assertFalse("Template ${tpl.name} contains $term", tpl.name.lowercase().contains(term))
                assertFalse("Subtitle ${tpl.subtitle} contains $term", tpl.subtitle.lowercase().contains(term))
                tpl.slots.forEach { slot ->
                    assertFalse("Slot title contains $term", slot.textOverlay.title.lowercase().contains(term))
                }
            }
        }
        Catalogs.PROJECT_TEMPLATES.forEach { tpl ->
            forbiddenTerms.forEach { term ->
                assertFalse("Project template ${tpl.name} contains $term", tpl.name.lowercase().contains(term))
            }
        }
        assertTrue(templates.map { it.slots.size }.toSet().size >= 3)
    }

    @Test
    fun `local draft storage roundtrips project and slot crop lock offline`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val storage = LocalDraftStorage(context)
        val baseSlides = Catalogs.createDefaultDemoSlides().toMutableList()
        baseSlides[0] = baseSlides[0].copy(
            source = SlideSource.UserUri("content://media/external/video/media/42", isVideo = true),
            slotRole = "Hook POV",
            cropZoom = 1.85f,
            cropPanX = -0.35f,
            cropPanY = 0.42f,
            isStyleLocked = true,
            textOverlay = baseSlides[0].textOverlay.copy(
                title = "Hook Viral",
                strokeWidthDp = 5.5f,
                strokeColorHex = 0xFF0A0B0F,
                shadowEnabled = false
            ),
            durationSec = 0.8f,
            stickers = listOf(
                StickerItem(
                    id = "st_1",
                    symbol = "POV",
                    label = "Badge POV",
                    normX = 0.35f,
                    normY = 0.25f,
                    scale = 1.3f,
                    isTagBadge = true,
                    badgeColorHex = 0xFF9D4EDD
                ),
                StickerItem(
                    id = "st_2",
                    symbol = "🔥",
                    label = "Api Viral",
                    normX = 0.72f,
                    normY = 0.65f,
                    scale = 1.1f
                )
            )
        )
        val project = Catalogs.createDefaultProject().copy(
            name = "Liburan Jogja",
            aspectRatio = AspectRatioOption.SQUARE_1_1,
            slides = baseSlides,
            musicSelection = MusicSelection.BuiltIn("music_kopi_hangat"),
            beatMarkersSec = listOf(0.8f, 1.6f, 2.5f, 3.4f)
        )
        storage.save(project)

        val loaded = storage.loadOrDefault()
        assertEquals("Liburan Jogja", loaded.name)
        assertEquals(AspectRatioOption.SQUARE_1_1, loaded.aspectRatio)
        assertEquals(10, loaded.slides.size)
        assertEquals(MusicSelection.BuiltIn("music_kopi_hangat"), loaded.musicSelection)
        assertEquals(listOf(0.8f, 1.6f, 2.5f, 3.4f), loaded.beatMarkersSec)

        val firstSlide = loaded.slides.first()
        assertTrue(firstSlide.source is SlideSource.UserUri && (firstSlide.source as SlideSource.UserUri).isVideo)
        assertEquals("Hook POV", firstSlide.slotRole)
        assertEquals(0.8f, firstSlide.durationSec, 0.01f)
        assertEquals(5.5f, firstSlide.textOverlay.strokeWidthDp, 0.01f)
        assertFalse(firstSlide.textOverlay.shadowEnabled)
        assertEquals(1.85f, firstSlide.cropZoom, 0.01f)
        assertEquals(-0.35f, firstSlide.cropPanX, 0.01f)
        assertEquals(0.42f, firstSlide.cropPanY, 0.01f)
        assertTrue(firstSlide.isStyleLocked)
        assertEquals(2, firstSlide.stickers.size)
        assertEquals("POV", firstSlide.stickers[0].symbol)
        assertTrue(firstSlide.stickers[0].isTagBadge)
        assertEquals("🔥", firstSlide.stickers[1].symbol)

        val recent = storage.loadRecentProjects()
        assertTrue(recent.any { it.name == "Liburan Jogja" })

        val profile = UserProfile(isLoggedIn = true, name = "Raka", email = "raka@lokal.id")
        val settings = GeneralSettings(defaultIs1080p = true, defaultAspectRatio = AspectRatioOption.LANDSCAPE_16_9, autoSaveDraft = false)
        storage.saveProfileAndSettings(profile, settings)
        val (loadedProfile, loadedSettings) = storage.loadProfileAndSettings()
        assertTrue(loadedProfile.isLoggedIn)
        assertEquals("Raka", loadedProfile.name)
        assertTrue(loadedSettings.defaultIs1080p)
        assertEquals(AspectRatioOption.LANDSCAPE_16_9, loadedSettings.defaultAspectRatio)
        assertFalse(loadedSettings.autoSaveDraft)
    }

    @Test
    fun `renderer draws frames with stickers stroke shadow and beat transitions without error`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val baseProject = Catalogs.createDefaultProject()
        val withStage2 = baseProject.slides.mapIndexed { idx, s ->
            when (idx) {
                0 -> s.copy(
                    durationSec = 1.2f,
                    transitionToNext = TransitionType.FLASH_WHITE,
                    transitionDurationSec = 0.4f,
                    textOverlay = s.textOverlay.copy(
                        title = "Teks Stroke",
                        strokeWidthDp = 6f,
                        strokeColorHex = 0xFF0A0B0F,
                        shadowEnabled = true,
                        animation = TextAnimationType.BOUNCE_IN
                    ),
                    stickers = listOf(
                        StickerItem("s_$idx", "POV", "Badge POV", 0.5f, 0.25f, 1.2f, isTagBadge = true),
                        StickerItem("e_$idx", "✨", "Kilau", 0.25f, 0.7f, 1.0f)
                    )
                )
                1 -> s.copy(
                    durationSec = 1.4f,
                    transitionToNext = TransitionType.ZOOM_IN,
                    transitionDurationSec = 0.4f,
                    textOverlay = s.textOverlay.copy(
                        title = "Glitch Test",
                        strokeWidthDp = 4f,
                        shadowEnabled = false,
                        animation = TextAnimationType.GLITCH_PULSE
                    )
                )
                else -> s
            }
        }
        val project = baseProject.copy(slides = withStage2)
        val bitmapManager = BitmapManager(context)
        val typefaceCache = mutableMapOf<OverlayFont, Typeface?>()
        val (_, totalDur) = SlideshowRenderer.buildTimeline(project.slides)
        assertTrue(totalDur > 15f)

        val outBmp = Bitmap.createBitmap(360, 640, Bitmap.Config.ARGB_8888)
        val canvas = Canvas(outBmp)

        val sampleTimes = listOf(0.15f, 0.95f, 1.05f, 2.35f, 5.9f, totalDur - 0.3f)
        for (t in sampleTimes) {
            SlideshowRenderer.renderFrame(
                context = context,
                canvas = canvas,
                width = 360,
                height = 640,
                project = project,
                timeSec = t,
                bitmapProvider = { src, _ -> bitmapManager.loadBitmapBlocking(src, 480) },
                typefaceCache = typefaceCache
            )
        }
        outBmp.recycle()
    }

    @Test
    fun `viewmodel beat sync tap auto split clear and text quick actions work`() {
        val app = ApplicationProvider.getApplicationContext<android.app.Application>()
        val vm = com.example.ui.EditorViewModel(app)

        vm.openTextTab()
        assertEquals(EditorTab.TEKS, vm.uiState.value.activeTab)

        assertFalse(vm.uiState.value.showSafeZoneGuide)
        vm.toggleSafeZoneGuide()
        assertTrue(vm.uiState.value.showSafeZoneGuide)

        vm.seekTo(0.8f)
        vm.tapBeat()
        vm.seekTo(1.6f)
        vm.tapBeat()
        vm.seekTo(2.6f)
        vm.tapBeat()
        assertEquals(3, vm.uiState.value.project.beatMarkersSec.size)

        vm.autoSplitToBeats()
        val syncedSlides = vm.uiState.value.project.slides
        assertEquals(0.8f, syncedSlides[0].durationSec, 0.02f)
        assertEquals(0.8f, syncedSlides[1].durationSec, 0.02f)
        assertEquals(1.0f, syncedSlides[2].durationSec, 0.02f)

        vm.clearBeats()
        assertTrue(vm.uiState.value.project.beatMarkersSec.isEmpty())
    }
}
