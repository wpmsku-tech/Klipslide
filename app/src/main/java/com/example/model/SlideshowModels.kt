package com.example.model

import androidx.annotation.FontRes
import com.example.R

enum class AspectRatioOption(
    val label: String,
    val ratio: Float,
    val width720: Int,
    val height720: Int,
    val width1080: Int,
    val height1080: Int
) {
    PORTRAIT_9_16("9:16", 9f / 16f, 720, 1280, 1080, 1920),
    SQUARE_1_1("1:1", 1f, 720, 720, 1080, 1080),
    LANDSCAPE_16_9("16:9", 16f / 9f, 1280, 720, 1920, 1080);

    fun resolutionFor(is1080p: Boolean): Pair<Int, Int> {
        return if (is1080p) width1080 to height1080 else width720 to height720
    }
}

sealed interface SlideSource {
    data class DemoDrawable(val resName: String) : SlideSource
    data class DemoProcedural(val sceneId: String) : SlideSource
    data class UserUri(val uriString: String, val isVideo: Boolean = false) : SlideSource

    fun cacheKey(): String = when (this) {
        is DemoDrawable -> "drawable:$resName"
        is DemoProcedural -> "proc:$sceneId"
        is UserUri -> if (isVideo) "video:$uriString" else "uri:$uriString"
    }
}

enum class TextBadgeStyle(val label: String) {
    NONE("Tanpa Badge"),
    SOLID_PILL("Pil Solid"),
    OUTLINE_BOX("Bingkai Garis"),
    GLASS_BLUR("Kaca Gelap"),
    NEON_GLOW("Neon Glow"),
    RIBBON_TAG("Pita Label"),
    CINEMA_BAR("Bar Sinema"),
    BRUTAL_SHADOW("Bayangan Tegas"),
    GRADIENT_POP("Gradien Pop"),
    MINIMAL_UNDERLINE("Garis Bawah")
}

enum class TextAnimationType(val label: String) {
    NONE("Statis"),
    FADE_UP("Muncul Naik"),
    TYPEWRITER("Typewriter"),
    ZOOM_POP("Pop"),
    SLIDE_LEFT("Slide Kiri"),
    SLIDE_RIGHT("Slide Kanan"),
    BOUNCE_IN("Slam / Zoom"),
    GLITCH_PULSE("Glitch / Shake"),
    CINEMA_REVEAL("Buka Sinema"),
    WAVE_FLOAT("Melayang Halus")
}

enum class TextPosition(val label: String, val normX: Float, val normY: Float) {
    TOP_LEFT("Atas Kiri", 0.08f, 0.14f),
    TOP_CENTER("Atas Tengah", 0.50f, 0.14f),
    TOP_RIGHT("Atas Kanan", 0.92f, 0.14f),
    MIDDLE_LEFT("Tengah Kiri", 0.08f, 0.48f),
    CENTER("Tengah", 0.50f, 0.48f),
    MIDDLE_RIGHT("Tengah Kanan", 0.92f, 0.48f),
    BOTTOM_LEFT("Bawah Kiri", 0.08f, 0.80f),
    BOTTOM_CENTER("Bawah Tengah", 0.50f, 0.80f),
    BOTTOM_RIGHT("Bawah Kanan", 0.92f, 0.80f),
    LOWER_THIRD("Lower Third", 0.08f, 0.72f)
}

enum class TextAlignment(val label: String) {
    LEFT("Kiri"),
    CENTER("Tengah"),
    RIGHT("Kanan")
}

enum class OverlayFont(val label: String, @FontRes val fontRes: Int) {
    PLUS_JAKARTA("Jakarta", R.font.plus_jakarta_sans),
    BEBAS_NEUE("Bebas", R.font.bebas_neue),
    PLAYFAIR("Playfair", R.font.playfair_display),
    PACIFICO("Pacifico", R.font.pacifico),
    MONTSERRAT("Montserrat", R.font.montserrat),
    SPACE_GROTESK("Grotesk", R.font.space_grotesk),
    JETBRAINS_MONO("Mono", R.font.jetbrains_mono)
}

enum class ColorFilterType(val label: String) {
    NORMAL("Asli"),
    WARM_GOLDEN("Emas Hangat"),
    COOL_CYBER("Biru Dingin"),
    NOIR_BW("Hitam Putih"),
    VINTAGE_SEPIA("Sepia Klasik"),
    PASTEL_DREAM("Pastel Lembut"),
    VIVID_POP("Warna Tajam"),
    TEAL_ORANGE("Teal Orange"),
    FADED_FILM("Film Pudar"),
    DRAMATIC_CONTRAST("Kontras Dramatis")
}

enum class AtmosphericOverlay(val label: String) {
    VIGNETTE("Vignette"),
    FILM_GRAIN("Film Grain"),
    LIGHT_LEAK("Light Leak"),
    BOKEH("Bokeh")
}

enum class KenBurnsType(val label: String) {
    NONE("Diam"),
    ZOOM_IN_SLOW("Zoom Masuk"),
    ZOOM_OUT_SLOW("Zoom Keluar"),
    PAN_LEFT("Geser Kiri"),
    PAN_RIGHT("Geser Kanan"),
    PAN_UP("Geser Atas"),
    PAN_DOWN("Geser Bawah"),
    DIAGONAL_TL_BR("Diagonal Kanan"),
    DIAGONAL_BR_TL("Diagonal Kiri"),
    PULSE_DRAMATIC("Denyut Sinema")
}

enum class TransitionType(val label: String) {
    CUT("Cut"),
    CROSSFADE("Crossfade"),
    FADE_BLACK("Flash Hitam"),
    SLIDE_LEFT("Slide Kiri"),
    SLIDE_RIGHT("Slide Kanan"),
    SLIDE_UP("Slide Atas"),
    SLIDE_DOWN("Slide Bawah"),
    ZOOM_IN("Zoom Punch"),
    ZOOM_OUT("Zoom Out"),
    WIPE_LEFT("Wipe Kiri"),
    WIPE_RIGHT("Wipe Kanan"),
    WIPE_UP("Wipe Atas"),
    WIPE_DOWN("Wipe Bawah"),
    BLUR_DISSOLVE("Blur Dissolve"),
    FLASH_WHITE("Flash Putih"),
    SPIN_ZOOM("Putar Zoom"),
    SPLIT_HORIZONTAL("Belah Horizontal"),
    SPLIT_VERTICAL("Belah Vertikal"),
    PUSH_LEFT("Dorong Kiri"),
    IRIS_CIRCLE("Lingkaran Iris")
}

data class SlideTextOverlay(
    val title: String = "",
    val subtitle: String = "",
    val badgeStyle: TextBadgeStyle = TextBadgeStyle.SOLID_PILL,
    val animation: TextAnimationType = TextAnimationType.FADE_UP,
    val font: OverlayFont = OverlayFont.PLUS_JAKARTA,
    val fontSizeSp: Float = 28f,
    val colorHex: Long = 0xFFFFFFFF,
    val accentColorHex: Long = 0xFFFF4D6D,
    val strokeWidthDp: Float = 0f,
    val strokeColorHex: Long = 0xFF0A0B0F,
    val shadowEnabled: Boolean = true,
    val alignment: TextAlignment = TextAlignment.CENTER,
    val position: TextPosition = TextPosition.BOTTOM_CENTER
)

data class StickerPreset(
    val symbol: String,
    val label: String,
    val isTagBadge: Boolean = false,
    val badgeColorHex: Long = 0xFFFF4D6D
)

data class StickerItem(
    val id: String,
    val symbol: String,
    val label: String,
    val normX: Float = 0.5f,
    val normY: Float = 0.24f,
    val scale: Float = 1.0f,
    val isTagBadge: Boolean = false,
    val badgeColorHex: Long = 0xFFFF4D6D
)

data class SlideItem(
    val id: String,
    val source: SlideSource,
    val label: String,
    val slotRole: String = "",
    val durationSec: Float = 3.0f,
    val filter: ColorFilterType = ColorFilterType.NORMAL,
    val overlays: Set<AtmosphericOverlay> = setOf(AtmosphericOverlay.VIGNETTE),
    val kenBurns: KenBurnsType = KenBurnsType.ZOOM_IN_SLOW,
    val transitionToNext: TransitionType = TransitionType.CROSSFADE,
    val transitionDurationSec: Float = 0.6f,
    val cropZoom: Float = 1.0f,
    val cropPanX: Float = 0.0f,
    val cropPanY: Float = 0.0f,
    val isStyleLocked: Boolean = false,
    val textOverlay: SlideTextOverlay = SlideTextOverlay(),
    val stickers: List<StickerItem> = emptyList()
)

data class SlotBlueprint(
    val roleLabel: String,
    val demoSource: SlideSource,
    val durationSec: Float,
    val filter: ColorFilterType,
    val overlays: Set<AtmosphericOverlay>,
    val kenBurns: KenBurnsType,
    val transitionToNext: TransitionType,
    val transitionDurationSec: Float,
    val textOverlay: SlideTextOverlay
)

data class TikTokTemplate(
    val id: String,
    val name: String,
    val badgeTag: String,
    val subtitle: String,
    val themeId: String,
    val musicTrackId: String,
    val aspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val previewDrawableKey: String,
    val slots: List<SlotBlueprint>
)

data class VisualTheme(
    val id: String,
    val name: String,
    val subtitle: String,
    val primaryColorHex: Long,
    val secondaryColorHex: Long,
    val textColorHex: Long,
    val defaultFilter: ColorFilterType,
    val defaultOverlays: Set<AtmosphericOverlay>,
    val defaultKenBurns: KenBurnsType,
    val defaultTransition: TransitionType,
    val defaultBadge: TextBadgeStyle,
    val defaultAnimation: TextAnimationType,
    val defaultFont: OverlayFont
)

data class ProjectTemplate(
    val id: String,
    val name: String,
    val category: String,
    val aspectRatio: AspectRatioOption,
    val themeId: String,
    val musicTrackId: String,
    val slideDurationSec: Float,
    val transitionDurationSec: Float,
    val sampleTitles: List<Pair<String, String>>
)

data class BuiltInMusicTrack(
    val id: String,
    val title: String,
    val mood: String,
    val bpm: Int,
    val baseFreqHz: Float,
    val scaleSemitones: List<Int>,
    val waveType: SynthWaveType,
    val accentColorHex: Long
)

enum class SynthWaveType {
    WARM_PAD,
    SYNTHWAVE_PULSE,
    SOFT_BELL,
    OCEAN_DRONE,
    PLUCK_MIST,
    LOFI_CHORD,
    SHIMMER_ARP,
    SPACE_PAD,
    FOLK_FIFTHS,
    CLEAN_PIANO
}

sealed interface MusicSelection {
    data object None : MusicSelection
    data class BuiltIn(val trackId: String) : MusicSelection
    data class LocalFile(val uriString: String, val displayName: String) : MusicSelection
}

data class SlideshowProject(
    val id: String,
    val name: String,
    val aspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val slides: List<SlideItem>,
    val selectedThemeId: String = "theme_sunset_warm",
    val musicSelection: MusicSelection = MusicSelection.BuiltIn("music_lembayung"),
    val musicVolume: Float = 0.8f,
    val musicFadeInOut: Boolean = true,
    val beatMarkersSec: List<Float> = emptyList(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

enum class EditorTab(val label: String) {
    TEMPLATE("Template"),
    TEKS("Teks"),
    MUSIK("Musik"),
    EFEK("Efek"),
    FILTER("Filter"),
    TRANSISI("Transisi"),
    STIKER("Stiker")
}

enum class AppScreen {
    HOME,
    EDITOR
}

enum class HomeTab(val label: String) {
    TEMPLATES("Pilih Tema/Template"),
    CREATE("Buat"),
    PROFILE("Profil")
}

data class UserProfile(
    val isLoggedIn: Boolean = false,
    val name: String = "",
    val email: String = ""
)

data class GeneralSettings(
    val defaultIs1080p: Boolean = false,
    val defaultAspectRatio: AspectRatioOption = AspectRatioOption.PORTRAIT_9_16,
    val autoSaveDraft: Boolean = true
)

sealed interface ExportState {
    data object Idle : ExportState
    data class Exporting(val progress: Float, val statusText: String) : ExportState
    data class Success(val fileName: String, val uriString: String, val resolutionLabel: String) : ExportState
    data class Error(val message: String) : ExportState
}
