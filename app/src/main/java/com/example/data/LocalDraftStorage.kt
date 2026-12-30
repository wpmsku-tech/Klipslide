package com.example.data

import android.content.Context
import com.example.model.*
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.util.UUID

class LocalDraftStorage(private val context: Context) {

    private val projectsFile: File
        get() = File(context.filesDir, "klipslide_projects_v1.json")

    private val legacyDraftFile: File
        get() = File(context.filesDir, "klipslide_draft_v1.json")

    private val profilePrefsFile: File
        get() = File(context.filesDir, "klipslide_profile_prefs_v1.json")

    fun loadRecentProjects(): List<SlideshowProject> {
        return try {
            val list = mutableListOf<SlideshowProject>()
            if (projectsFile.exists()) {
                val arr = JSONArray(projectsFile.readText(Charsets.UTF_8))
                for (i in 0 until arr.length()) {
                    val obj = arr.optJSONObject(i) ?: continue
                    list.add(decodeProject(obj))
                }
            } else if (legacyDraftFile.exists()) {
                val obj = JSONObject(legacyDraftFile.readText(Charsets.UTF_8))
                list.add(decodeProject(obj))
            }
            list.sortedByDescending { it.updatedAtMillis }
        } catch (_: Exception) {
            emptyList()
        }
    }

    fun saveProjectToHistory(project: SlideshowProject): List<SlideshowProject> {
        val current = loadRecentProjects().toMutableList()
        val idx = current.indexOfFirst { it.id == project.id }
        if (idx >= 0) {
            current[idx] = project
        } else {
            current.add(0, project)
        }
        val trimmed = current.sortedByDescending { it.updatedAtMillis }.take(25)
        writeProjectsList(trimmed)
        return trimmed
    }

    fun deleteProjectFromHistory(projectId: String): List<SlideshowProject> {
        val updated = loadRecentProjects().filterNot { it.id == projectId }
        writeProjectsList(updated)
        return updated
    }

    private fun writeProjectsList(projects: List<SlideshowProject>) {
        try {
            val arr = JSONArray()
            projects.forEach { arr.put(encodeProject(it)) }
            val tmp = File(context.filesDir, "klipslide_projects_v1.json.tmp")
            tmp.writeText(arr.toString(), Charsets.UTF_8)
            tmp.renameTo(projectsFile)
        } catch (_: Exception) {
        }
    }

    fun loadOrDefault(): SlideshowProject {
        return loadRecentProjects().firstOrNull() ?: Catalogs.createDefaultProject()
    }

    fun save(project: SlideshowProject) {
        saveProjectToHistory(project)
    }

    fun resetToDemo(): SlideshowProject {
        val fresh = Catalogs.createDefaultProject().copy(
            id = UUID.randomUUID().toString(),
            updatedAtMillis = System.currentTimeMillis()
        )
        saveProjectToHistory(fresh)
        return fresh
    }

    fun loadProfileAndSettings(): Pair<UserProfile, GeneralSettings> {
        return try {
            if (!profilePrefsFile.exists()) {
                UserProfile() to GeneralSettings()
            } else {
                val obj = JSONObject(profilePrefsFile.readText(Charsets.UTF_8))
                val profile = UserProfile(
                    isLoggedIn = obj.optBoolean("isLoggedIn", false),
                    name = obj.optString("name", ""),
                    email = obj.optString("email", "")
                )
                val settings = GeneralSettings(
                    defaultIs1080p = obj.optBoolean("defaultIs1080p", false),
                    defaultAspectRatio = enumOrDefault(
                        obj.optString("defaultAspectRatio"),
                        AspectRatioOption.PORTRAIT_9_16
                    ),
                    autoSaveDraft = obj.optBoolean("autoSaveDraft", true)
                )
                profile to settings
            }
        } catch (_: Exception) {
            UserProfile() to GeneralSettings()
        }
    }

    fun saveProfileAndSettings(profile: UserProfile, settings: GeneralSettings) {
        try {
            val obj = JSONObject().apply {
                put("isLoggedIn", profile.isLoggedIn)
                put("name", profile.name)
                put("email", profile.email)
                put("defaultIs1080p", settings.defaultIs1080p)
                put("defaultAspectRatio", settings.defaultAspectRatio.name)
                put("autoSaveDraft", settings.autoSaveDraft)
            }
            val tmp = File(context.filesDir, "klipslide_profile_prefs_v1.json.tmp")
            tmp.writeText(obj.toString(), Charsets.UTF_8)
            tmp.renameTo(profilePrefsFile)
        } catch (_: Exception) {
        }
    }

    private fun encodeProject(project: SlideshowProject): JSONObject {
        val obj = JSONObject()
        obj.put("id", project.id)
        obj.put("name", project.name)
        obj.put("aspectRatio", project.aspectRatio.name)
        obj.put("selectedThemeId", project.selectedThemeId)
        obj.put("musicVolume", project.musicVolume.toDouble())
        obj.put("musicFadeInOut", project.musicFadeInOut)
        val beatsArr = JSONArray()
        project.beatMarkersSec.forEach { beatsArr.put(it.toDouble()) }
        obj.put("beatMarkersSec", beatsArr)
        obj.put("updatedAtMillis", project.updatedAtMillis)

        val musicObj = JSONObject()
        when (val m = project.musicSelection) {
            MusicSelection.None -> musicObj.put("type", "none")
            is MusicSelection.BuiltIn -> {
                musicObj.put("type", "builtin")
                musicObj.put("trackId", m.trackId)
            }
            is MusicSelection.LocalFile -> {
                musicObj.put("type", "local")
                musicObj.put("uri", m.uriString)
                musicObj.put("name", m.displayName)
            }
        }
        obj.put("music", musicObj)

        val slidesArr = JSONArray()
        project.slides.forEach { slide ->
            val sObj = JSONObject()
            sObj.put("id", slide.id)
            sObj.put("label", slide.label)
            sObj.put("slotRole", slide.slotRole)
            sObj.put("durationSec", slide.durationSec.toDouble())
            sObj.put("filter", slide.filter.name)
            sObj.put("kenBurns", slide.kenBurns.name)
            sObj.put("transitionToNext", slide.transitionToNext.name)
            sObj.put("transitionDurationSec", slide.transitionDurationSec.toDouble())
            sObj.put("cropZoom", slide.cropZoom.toDouble())
            sObj.put("cropPanX", slide.cropPanX.toDouble())
            sObj.put("cropPanY", slide.cropPanY.toDouble())
            sObj.put("isStyleLocked", slide.isStyleLocked)

            val srcObj = JSONObject()
            when (val src = slide.source) {
                is SlideSource.DemoDrawable -> {
                    srcObj.put("type", "drawable")
                    srcObj.put("value", src.resName)
                }
                is SlideSource.DemoProcedural -> {
                    srcObj.put("type", "proc")
                    srcObj.put("value", src.sceneId)
                }
                is SlideSource.UserUri -> {
                    srcObj.put("type", "uri")
                    srcObj.put("value", src.uriString)
                    srcObj.put("isVideo", src.isVideo)
                }
            }
            sObj.put("source", srcObj)

            val overlaysArr = JSONArray()
            slide.overlays.forEach { overlaysArr.put(it.name) }
            sObj.put("overlays", overlaysArr)

            val t = slide.textOverlay
            val tObj = JSONObject()
            tObj.put("title", t.title)
            tObj.put("subtitle", t.subtitle)
            tObj.put("badgeStyle", t.badgeStyle.name)
            tObj.put("animation", t.animation.name)
            tObj.put("font", t.font.name)
            tObj.put("fontSizeSp", t.fontSizeSp.toDouble())
            tObj.put("colorHex", t.colorHex)
            tObj.put("accentColorHex", t.accentColorHex)
            tObj.put("strokeWidthDp", t.strokeWidthDp.toDouble())
            tObj.put("strokeColorHex", t.strokeColorHex)
            tObj.put("shadowEnabled", t.shadowEnabled)
            tObj.put("alignment", t.alignment.name)
            tObj.put("position", t.position.name)
            sObj.put("textOverlay", tObj)

            val stickersArr = JSONArray()
            slide.stickers.forEach { st ->
                val stObj = JSONObject()
                stObj.put("id", st.id)
                stObj.put("symbol", st.symbol)
                stObj.put("label", st.label)
                stObj.put("normX", st.normX.toDouble())
                stObj.put("normY", st.normY.toDouble())
                stObj.put("scale", st.scale.toDouble())
                stObj.put("isTagBadge", st.isTagBadge)
                stObj.put("badgeColorHex", st.badgeColorHex)
                stickersArr.put(stObj)
            }
            sObj.put("stickers", stickersArr)

            slidesArr.put(sObj)
        }
        obj.put("slides", slidesArr)
        return obj
    }

    private fun decodeProject(obj: JSONObject): SlideshowProject {
        val ratio = enumOrDefault(obj.optString("aspectRatio"), AspectRatioOption.PORTRAIT_9_16)
        val musicObj = obj.optJSONObject("music")
        val musicSelection = when (musicObj?.optString("type")) {
            "none" -> MusicSelection.None
            "local" -> MusicSelection.LocalFile(
                uriString = musicObj.optString("uri"),
                displayName = musicObj.optString("name", "Musik Lokal")
            )
            else -> MusicSelection.BuiltIn(
                trackId = musicObj?.optString("trackId")?.ifBlank { "music_lembayung" }
                    ?: "music_lembayung"
            )
        }

        val slidesArr = obj.optJSONArray("slides") ?: JSONArray()
        val slides = mutableListOf<SlideItem>()
        for (i in 0 until slidesArr.length()) {
            val sObj = slidesArr.optJSONObject(i) ?: continue
            val srcObj = sObj.optJSONObject("source")
            val source = when (srcObj?.optString("type")) {
                "drawable" -> SlideSource.DemoDrawable(srcObj.optString("value", "sunset"))
                "proc" -> SlideSource.DemoProcedural(srcObj.optString("value", "scene_aurora"))
                "uri" -> SlideSource.UserUri(
                    uriString = srcObj.optString("value"),
                    isVideo = srcObj.optBoolean("isVideo", false)
                )
                else -> SlideSource.DemoDrawable("sunset")
            }

            val overlaysArr = sObj.optJSONArray("overlays") ?: JSONArray()
            val overlays = mutableSetOf<AtmosphericOverlay>()
            for (j in 0 until overlaysArr.length()) {
                val ov = runCatching { AtmosphericOverlay.valueOf(overlaysArr.getString(j)) }.getOrNull()
                if (ov != null) overlays.add(ov)
            }

            val tObj = sObj.optJSONObject("textOverlay")
            val textOverlay = if (tObj != null) {
                SlideTextOverlay(
                    title = tObj.optString("title", ""),
                    subtitle = tObj.optString("subtitle", ""),
                    badgeStyle = enumOrDefault(tObj.optString("badgeStyle"), TextBadgeStyle.SOLID_PILL),
                    animation = enumOrDefault(tObj.optString("animation"), TextAnimationType.FADE_UP),
                    font = enumOrDefault(tObj.optString("font"), OverlayFont.PLUS_JAKARTA),
                    fontSizeSp = tObj.optDouble("fontSizeSp", 28.0).toFloat().coerceIn(14f, 56f),
                    colorHex = tObj.optLong("colorHex", 0xFFFFFFFF),
                    accentColorHex = tObj.optLong("accentColorHex", 0xFFFF4D6D),
                    strokeWidthDp = tObj.optDouble("strokeWidthDp", 0.0).toFloat().coerceIn(0f, 10f),
                    strokeColorHex = tObj.optLong("strokeColorHex", 0xFF0A0B0F),
                    shadowEnabled = tObj.optBoolean("shadowEnabled", true),
                    alignment = enumOrDefault(tObj.optString("alignment"), TextAlignment.CENTER),
                    position = enumOrDefault(tObj.optString("position"), TextPosition.BOTTOM_CENTER)
                )
            } else {
                SlideTextOverlay()
            }

            val stickersArr = sObj.optJSONArray("stickers") ?: JSONArray()
            val stickers = mutableListOf<StickerItem>()
            for (k in 0 until stickersArr.length()) {
                val stObj = stickersArr.optJSONObject(k) ?: continue
                stickers.add(
                    StickerItem(
                        id = stObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                        symbol = stObj.optString("symbol", "✨"),
                        label = stObj.optString("label", "Stiker"),
                        normX = stObj.optDouble("normX", 0.5).toFloat().coerceIn(0.08f, 0.92f),
                        normY = stObj.optDouble("normY", 0.24).toFloat().coerceIn(0.08f, 0.92f),
                        scale = stObj.optDouble("scale", 1.0).toFloat().coerceIn(0.5f, 2.4f),
                        isTagBadge = stObj.optBoolean("isTagBadge", false),
                        badgeColorHex = stObj.optLong("badgeColorHex", 0xFFFF4D6D)
                    )
                )
            }

            slides.add(
                SlideItem(
                    id = sObj.optString("id").ifBlank { UUID.randomUUID().toString() },
                    source = source,
                    label = sObj.optString("label", "Slide ${i + 1}"),
                    slotRole = sObj.optString("slotRole", ""),
                    durationSec = sObj.optDouble("durationSec", 3.0).toFloat().coerceIn(0.5f, 10f),
                    filter = enumOrDefault(sObj.optString("filter"), ColorFilterType.NORMAL),
                    overlays = overlays,
                    kenBurns = enumOrDefault(sObj.optString("kenBurns"), KenBurnsType.ZOOM_IN_SLOW),
                    transitionToNext = enumOrDefault(sObj.optString("transitionToNext"), TransitionType.CROSSFADE),
                    transitionDurationSec = sObj.optDouble("transitionDurationSec", 0.6).toFloat().coerceIn(0.2f, 1.5f),
                    cropZoom = sObj.optDouble("cropZoom", 1.0).toFloat().coerceIn(1.0f, 3.0f),
                    cropPanX = sObj.optDouble("cropPanX", 0.0).toFloat().coerceIn(-1.0f, 1.0f),
                    cropPanY = sObj.optDouble("cropPanY", 0.0).toFloat().coerceIn(-1.0f, 1.0f),
                    isStyleLocked = sObj.optBoolean("isStyleLocked", false),
                    textOverlay = textOverlay,
                    stickers = stickers
                )
            )
        }

        val beatsArr = obj.optJSONArray("beatMarkersSec") ?: JSONArray()
        val beats = mutableListOf<Float>()
        for (b in 0 until beatsArr.length()) {
            val valSec = beatsArr.optDouble(b, -1.0).toFloat()
            if (valSec >= 0f) beats.add(valSec)
        }

        val finalSlides = if (slides.isEmpty()) Catalogs.createDefaultDemoSlides() else slides
        return SlideshowProject(
            id = obj.optString("id", UUID.randomUUID().toString()),
            name = obj.optString("name", "Cerita Senja 2026").ifBlank { "Proyek Slideshow" },
            aspectRatio = ratio,
            slides = finalSlides,
            selectedThemeId = obj.optString("selectedThemeId", "theme_sunset_warm"),
            musicSelection = musicSelection,
            musicVolume = obj.optDouble("musicVolume", 0.75).toFloat().coerceIn(0f, 1f),
            musicFadeInOut = obj.optBoolean("musicFadeInOut", true),
            beatMarkersSec = beats.sorted(),
            updatedAtMillis = obj.optLong("updatedAtMillis", System.currentTimeMillis())
        )
    }

    private inline fun <reified T : Enum<T>> enumOrDefault(name: String?, fallback: T): T {
        if (name.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(name) }.getOrDefault(fallback)
    }
}
