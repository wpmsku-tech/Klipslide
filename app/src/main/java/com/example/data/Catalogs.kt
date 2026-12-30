package com.example.data

import com.example.R
import com.example.model.*
import java.util.UUID

object Catalogs {

    val DEMO_DRAWABLE_MAP: Map<String, Int> = mapOf(
        "sunset" to R.drawable.img_demo_sunset_1798626914335,
        "city" to R.drawable.img_demo_city_1798626916102,
        "product" to R.drawable.img_demo_product_1798626916361,
        "wedding" to R.drawable.img_demo_wedding_1798626915094,
        "mountain" to R.drawable.img_demo_mountain_1798626915921
    )

    val VISUAL_THEMES: List<VisualTheme> = listOf(
        VisualTheme(
            id = "theme_minimalist",
            name = "Minimalist",
            subtitle = "Bersih, lapang, tipografi rapi",
            primaryColorHex = 0xFFFFFFFF,
            secondaryColorHex = 0xFFE2E6F0,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.NORMAL,
            defaultOverlays = emptySet(),
            defaultKenBurns = KenBurnsType.ZOOM_IN_SLOW,
            defaultTransition = TransitionType.CROSSFADE,
            defaultBadge = TextBadgeStyle.MINIMAL_UNDERLINE,
            defaultAnimation = TextAnimationType.FADE_UP,
            defaultFont = OverlayFont.PLUS_JAKARTA
        ),
        VisualTheme(
            id = "theme_promo_produk",
            name = "Promo Produk",
            subtitle = "Tegas, cerah, siap konversi",
            primaryColorHex = 0xFFFF4D6D,
            secondaryColorHex = 0xFFFFB703,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.VIVID_POP,
            defaultOverlays = setOf(AtmosphericOverlay.LIGHT_LEAK),
            defaultKenBurns = KenBurnsType.PULSE_DRAMATIC,
            defaultTransition = TransitionType.SLIDE_LEFT,
            defaultBadge = TextBadgeStyle.SOLID_PILL,
            defaultAnimation = TextAnimationType.ZOOM_POP,
            defaultFont = OverlayFont.BEBAS_NEUE
        ),
        VisualTheme(
            id = "theme_travel_vlog",
            name = "Travel Vlog",
            subtitle = "Hangat, petualangan sinematik",
            primaryColorHex = 0xFF2EE6D6,
            secondaryColorHex = 0xFFFF9F1C,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.TEAL_ORANGE,
            defaultOverlays = setOf(AtmosphericOverlay.VIGNETTE, AtmosphericOverlay.LIGHT_LEAK),
            defaultKenBurns = KenBurnsType.PAN_RIGHT,
            defaultTransition = TransitionType.PUSH_LEFT,
            defaultBadge = TextBadgeStyle.RIBBON_TAG,
            defaultAnimation = TextAnimationType.SLIDE_RIGHT,
            defaultFont = OverlayFont.MONTSERRAT
        ),
        VisualTheme(
            id = "theme_wedding",
            name = "Wedding",
            subtitle = "Romantis, lembut, abadi",
            primaryColorHex = 0xFFF4D5C6,
            secondaryColorHex = 0xFFE6B8A2,
            textColorHex = 0xFFFFF8F3,
            defaultFilter = ColorFilterType.PASTEL_DREAM,
            defaultOverlays = setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.LIGHT_LEAK),
            defaultKenBurns = KenBurnsType.ZOOM_OUT_SLOW,
            defaultTransition = TransitionType.BLUR_DISSOLVE,
            defaultBadge = TextBadgeStyle.OUTLINE_BOX,
            defaultAnimation = TextAnimationType.WAVE_FLOAT,
            defaultFont = OverlayFont.PLAYFAIR
        ),
        VisualTheme(
            id = "theme_cinematic_noir",
            name = "Cinematic Noir",
            subtitle = "Monokrom dramatis & berkarakter",
            primaryColorHex = 0xFFE5E5E5,
            secondaryColorHex = 0xFF8C8C8C,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.NOIR_BW,
            defaultOverlays = setOf(AtmosphericOverlay.VIGNETTE, AtmosphericOverlay.FILM_GRAIN),
            defaultKenBurns = KenBurnsType.ZOOM_IN_SLOW,
            defaultTransition = TransitionType.FADE_BLACK,
            defaultBadge = TextBadgeStyle.CINEMA_BAR,
            defaultAnimation = TextAnimationType.CINEMA_REVEAL,
            defaultFont = OverlayFont.PLAYFAIR
        ),
        VisualTheme(
            id = "theme_neon_cyberpunk",
            name = "Neon Cyberpunk",
            subtitle = "Futuristik cyan & magenta",
            primaryColorHex = 0xFF00F5D4,
            secondaryColorHex = 0xFFF15BB5,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.COOL_CYBER,
            defaultOverlays = setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.VIGNETTE),
            defaultKenBurns = KenBurnsType.DIAGONAL_TL_BR,
            defaultTransition = TransitionType.SPIN_ZOOM,
            defaultBadge = TextBadgeStyle.NEON_GLOW,
            defaultAnimation = TextAnimationType.GLITCH_PULSE,
            defaultFont = OverlayFont.SPACE_GROTESK
        ),
        VisualTheme(
            id = "theme_vintage_film",
            name = "Vintage Film",
            subtitle = "Nostalgia 35mm sepia klasik",
            primaryColorHex = 0xFFE9C46A,
            secondaryColorHex = 0xFFD4A373,
            textColorHex = 0xFFFFF3E0,
            defaultFilter = ColorFilterType.VINTAGE_SEPIA,
            defaultOverlays = setOf(AtmosphericOverlay.FILM_GRAIN, AtmosphericOverlay.VIGNETTE),
            defaultKenBurns = KenBurnsType.PAN_LEFT,
            defaultTransition = TransitionType.CROSSFADE,
            defaultBadge = TextBadgeStyle.GLASS_BLUR,
            defaultAnimation = TextAnimationType.TYPEWRITER,
            defaultFont = OverlayFont.JETBRAINS_MONO
        ),
        VisualTheme(
            id = "theme_pastel_aesthetic",
            name = "Pastel Aesthetic",
            subtitle = "Manis, cerah, dreamy lembut",
            primaryColorHex = 0xFFFFAFCC,
            secondaryColorHex = 0xFFA2D2FF,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.PASTEL_DREAM,
            defaultOverlays = setOf(AtmosphericOverlay.BOKEH),
            defaultKenBurns = KenBurnsType.PAN_UP,
            defaultTransition = TransitionType.WIPE_UP,
            defaultBadge = TextBadgeStyle.SOLID_PILL,
            defaultAnimation = TextAnimationType.BOUNCE_IN,
            defaultFont = OverlayFont.PACIFICO
        ),
        VisualTheme(
            id = "theme_corporate_bold",
            name = "Corporate Bold",
            subtitle = "Profesional, modern, kredibel",
            primaryColorHex = 0xFF3A86FF,
            secondaryColorHex = 0xFF8338EC,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.DRAMATIC_CONTRAST,
            defaultOverlays = setOf(AtmosphericOverlay.VIGNETTE),
            defaultKenBurns = KenBurnsType.ZOOM_IN_SLOW,
            defaultTransition = TransitionType.WIPE_LEFT,
            defaultBadge = TextBadgeStyle.BRUTAL_SHADOW,
            defaultAnimation = TextAnimationType.SLIDE_LEFT,
            defaultFont = OverlayFont.MONTSERRAT
        ),
        VisualTheme(
            id = "theme_sunset_warm",
            name = "Sunset Warm",
            subtitle = "Senja keemasan yang hangat",
            primaryColorHex = 0xFFFF7B00,
            secondaryColorHex = 0xFFFF4D6D,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.WARM_GOLDEN,
            defaultOverlays = setOf(AtmosphericOverlay.LIGHT_LEAK, AtmosphericOverlay.VIGNETTE),
            defaultKenBurns = KenBurnsType.ZOOM_IN_SLOW,
            defaultTransition = TransitionType.CROSSFADE,
            defaultBadge = TextBadgeStyle.GRADIENT_POP,
            defaultAnimation = TextAnimationType.FADE_UP,
            defaultFont = OverlayFont.PLUS_JAKARTA
        ),
        VisualTheme(
            id = "theme_indie_kopi",
            name = "Indie Kopi",
            subtitle = "Hangat kafe senja & akustik",
            primaryColorHex = 0xFFD4A373,
            secondaryColorHex = 0xFFFAEDCD,
            textColorHex = 0xFFFFF8EE,
            defaultFilter = ColorFilterType.FADED_FILM,
            defaultOverlays = setOf(AtmosphericOverlay.FILM_GRAIN),
            defaultKenBurns = KenBurnsType.PAN_DOWN,
            defaultTransition = TransitionType.FADE_BLACK,
            defaultBadge = TextBadgeStyle.GLASS_BLUR,
            defaultAnimation = TextAnimationType.TYPEWRITER,
            defaultFont = OverlayFont.PLAYFAIR
        ),
        VisualTheme(
            id = "theme_retro_vhs",
            name = "Retro VHS",
            subtitle = "Gaya kaset 90-an penuh energi",
            primaryColorHex = 0xFFFF006E,
            secondaryColorHex = 0xFF3A86FF,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.FADED_FILM,
            defaultOverlays = setOf(AtmosphericOverlay.FILM_GRAIN, AtmosphericOverlay.LIGHT_LEAK),
            defaultKenBurns = KenBurnsType.DIAGONAL_BR_TL,
            defaultTransition = TransitionType.FLASH_WHITE,
            defaultBadge = TextBadgeStyle.BRUTAL_SHADOW,
            defaultAnimation = TextAnimationType.GLITCH_PULSE,
            defaultFont = OverlayFont.JETBRAINS_MONO
        ),
        VisualTheme(
            id = "theme_luxury_gold",
            name = "Luxury Gold",
            subtitle = "Mewah, elegan, aksen emas",
            primaryColorHex = 0xFFD4AF37,
            secondaryColorHex = 0xFFF3E5AB,
            textColorHex = 0xFFFFFBE6,
            defaultFilter = ColorFilterType.DRAMATIC_CONTRAST,
            defaultOverlays = setOf(AtmosphericOverlay.VIGNETTE, AtmosphericOverlay.BOKEH),
            defaultKenBurns = KenBurnsType.ZOOM_OUT_SLOW,
            defaultTransition = TransitionType.IRIS_CIRCLE,
            defaultBadge = TextBadgeStyle.OUTLINE_BOX,
            defaultAnimation = TextAnimationType.CINEMA_REVEAL,
            defaultFont = OverlayFont.PLAYFAIR
        ),
        VisualTheme(
            id = "theme_sport_energy",
            name = "Sport Energy",
            subtitle = "Dinamis, cepat, penuh adrenalin",
            primaryColorHex = 0xFFFF3B30,
            secondaryColorHex = 0xFFFFCC00,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.VIVID_POP,
            defaultOverlays = emptySet(),
            defaultKenBurns = KenBurnsType.PULSE_DRAMATIC,
            defaultTransition = TransitionType.ZOOM_IN,
            defaultBadge = TextBadgeStyle.GRADIENT_POP,
            defaultAnimation = TextAnimationType.ZOOM_POP,
            defaultFont = OverlayFont.BEBAS_NEUE
        ),
        VisualTheme(
            id = "theme_nature_fresh",
            name = "Nature Fresh",
            subtitle = "Hijau alami, sejuk, menenangkan",
            primaryColorHex = 0xFF2EC4B6,
            secondaryColorHex = 0xFF80ED99,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.NORMAL,
            defaultOverlays = setOf(AtmosphericOverlay.LIGHT_LEAK),
            defaultKenBurns = KenBurnsType.PAN_UP,
            defaultTransition = TransitionType.SPLIT_HORIZONTAL,
            defaultBadge = TextBadgeStyle.RIBBON_TAG,
            defaultAnimation = TextAnimationType.WAVE_FLOAT,
            defaultFont = OverlayFont.PLUS_JAKARTA
        ),
        VisualTheme(
            id = "theme_urban_street",
            name = "Urban Street",
            subtitle = "Kontras tajam gaya streetwear",
            primaryColorHex = 0xFFFFBE0B,
            secondaryColorHex = 0xFFFB5607,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.TEAL_ORANGE,
            defaultOverlays = setOf(AtmosphericOverlay.VIGNETTE),
            defaultKenBurns = KenBurnsType.PAN_LEFT,
            defaultTransition = TransitionType.SLIDE_UP,
            defaultBadge = TextBadgeStyle.BRUTAL_SHADOW,
            defaultAnimation = TextAnimationType.SLIDE_LEFT,
            defaultFont = OverlayFont.BEBAS_NEUE
        ),
        VisualTheme(
            id = "theme_editorial_vogue",
            name = "Editorial Mode",
            subtitle = "Gaya majalah fashion berkelas",
            primaryColorHex = 0xFFF8F9FA,
            secondaryColorHex = 0xFFCED4DA,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.FADED_FILM,
            defaultOverlays = setOf(AtmosphericOverlay.VIGNETTE),
            defaultKenBurns = KenBurnsType.ZOOM_IN_SLOW,
            defaultTransition = TransitionType.SPLIT_VERTICAL,
            defaultBadge = TextBadgeStyle.CINEMA_BAR,
            defaultAnimation = TextAnimationType.CINEMA_REVEAL,
            defaultFont = OverlayFont.PLAYFAIR
        ),
        VisualTheme(
            id = "theme_kids_playful",
            name = "Kids Playful",
            subtitle = "Ceria, warna-warni, seru",
            primaryColorHex = 0xFFFF595E,
            secondaryColorHex = 0xFFFFCA3A,
            textColorHex = 0xFFFFFFFF,
            defaultFilter = ColorFilterType.VIVID_POP,
            defaultOverlays = setOf(AtmosphericOverlay.BOKEH),
            defaultKenBurns = KenBurnsType.DIAGONAL_TL_BR,
            defaultTransition = TransitionType.ZOOM_OUT,
            defaultBadge = TextBadgeStyle.SOLID_PILL,
            defaultAnimation = TextAnimationType.BOUNCE_IN,
            defaultFont = OverlayFont.PACIFICO
        ),
        VisualTheme(
            id = "theme_midnight_lofi",
            name = "Midnight Lo-Fi",
            subtitle = "Ungu malam santai & tenang",
            primaryColorHex = 0xFF9D4EDD,
            secondaryColorHex = 0xFF4CC9F0,
            textColorHex = 0xFFF3E8FF,
            defaultFilter = ColorFilterType.COOL_CYBER,
            defaultOverlays = setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.FILM_GRAIN),
            defaultKenBurns = KenBurnsType.ZOOM_OUT_SLOW,
            defaultTransition = TransitionType.BLUR_DISSOLVE,
            defaultBadge = TextBadgeStyle.GLASS_BLUR,
            defaultAnimation = TextAnimationType.WAVE_FLOAT,
            defaultFont = OverlayFont.SPACE_GROTESK
        ),
        VisualTheme(
            id = "theme_ramadhan_berkah",
            name = "Harmoni Nusantara",
            subtitle = "Hangat emas & zamrud elegan",
            primaryColorHex = 0xFF10B981,
            secondaryColorHex = 0xFFF59E0B,
            textColorHex = 0xFFFFFBEB,
            defaultFilter = ColorFilterType.WARM_GOLDEN,
            defaultOverlays = setOf(AtmosphericOverlay.LIGHT_LEAK, AtmosphericOverlay.BOKEH),
            defaultKenBurns = KenBurnsType.ZOOM_IN_SLOW,
            defaultTransition = TransitionType.IRIS_CIRCLE,
            defaultBadge = TextBadgeStyle.GRADIENT_POP,
            defaultAnimation = TextAnimationType.FADE_UP,
            defaultFont = OverlayFont.MONTSERRAT
        )
    )

    val PROJECT_TEMPLATES: List<ProjectTemplate> = listOf(
        ProjectTemplate(
            id = "tpl_story_reels",
            name = "Story Vertikal 9:16",
            category = "Sosial Media",
            aspectRatio = AspectRatioOption.PORTRAIT_9_16,
            themeId = "theme_sunset_warm",
            musicTrackId = "music_lembayung",
            slideDurationSec = 2.6f,
            transitionDurationSec = 0.5f,
            sampleTitles = listOf(
                "CERITA HARI INI" to "Momen singkat penuh makna",
                "SENJA DI PANTAI" to "Langit jingga tak terlupakan",
                "KOTA NEON" to "Ritme malam yang hidup",
                "DETAIL FAVORIT" to "Estetika dalam genggaman",
                "SAMPAI JUMPA" to "Simpan kenangan terbaikmu"
            )
        ),
        ProjectTemplate(
            id = "tpl_promo_diskon",
            name = "Promo Diskon",
            category = "Bisnis & Jualan",
            aspectRatio = AspectRatioOption.SQUARE_1_1,
            themeId = "theme_promo_produk",
            musicTrackId = "music_neon_malam",
            slideDurationSec = 2.4f,
            transitionDurationSec = 0.4f,
            sampleTitles = listOf(
                "DISKON HINGGA 50%" to "Khusus akhir pekan ini!",
                "KOLEKSI TERBARU" to "Desain premium & tahan lama",
                "STOK TERBATAS" to "Dapatkan sebelum kehabisan",
                "GRATIS ONGKIR" to "Ke seluruh Indonesia",
                "PESAN SEKARANG" to "Klik tautan di bio kami"
            )
        ),
        ProjectTemplate(
            id = "tpl_travel_highlight",
            name = "Travel Highlight",
            category = "Perjalanan",
            aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            themeId = "theme_travel_vlog",
            musicTrackId = "music_angin_bukit",
            slideDurationSec = 3.2f,
            transitionDurationSec = 0.7f,
            sampleTitles = listOf(
                "JEJAK NUSANTARA" to "Petualangan menuju puncak",
                "CAHAYA PAGI" to "Samudra awan di atas gunung",
                "PESONA ALAM" to "Ketenangan di tepi samudra",
                "KOTA MALAM" to "Menyusuri sudut kota baru",
                "PERJALANAN BERLANJUT" to "Sampai jumpa di destinasi berikutnya"
            )
        ),
        ProjectTemplate(
            id = "tpl_wedding",
            name = "Wedding",
            category = "Momen Spesial",
            aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            themeId = "theme_wedding",
            musicTrackId = "music_pagi_tenang",
            slideDurationSec = 4.0f,
            transitionDurationSec = 1.0f,
            sampleTitles = listOf(
                "HARI BAHAGIA KAMI" to "Awal babak baru bersama",
                "JANJI SUCI" to "Dua hati dalam satu langkah",
                "SENYUM & DOA" to "Terima kasih atas kehadiranmu",
                "CINTA ABADI" to "Kenangan indah sepanjang masa",
                "TERIMA KASIH" to "Salam hangat dari kami berdua"
            )
        ),
        ProjectTemplate(
            id = "tpl_portofolio",
            name = "Portofolio",
            category = "Kreatif & Kerja",
            aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            themeId = "theme_minimalist",
            musicTrackId = "music_harmoni_minimal",
            slideDurationSec = 3.0f,
            transitionDurationSec = 0.6f,
            sampleTitles = listOf(
                "PORTOFOLIO KARYA" to "Kurasi visual & desain terpilih",
                "IDENTITAS MEREK" to "Pendekatan bersih & fungsional",
                "FOTOGRAFI PRODUK" to "Detail cahaya & komposisi presisi",
                "EKSPLORASI VISUAL" to "Mengubah ide menjadi nyata",
                "MARI BERKOLABORASI" to "Hubungi untuk proyek berikutnya"
            )
        ),
        ProjectTemplate(
            id = "tpl_ulang_tahun",
            name = "Ulang Tahun",
            category = "Perayaan",
            aspectRatio = AspectRatioOption.SQUARE_1_1,
            themeId = "theme_kids_playful",
            musicTrackId = "music_kristal_es",
            slideDurationSec = 2.8f,
            transitionDurationSec = 0.5f,
            sampleTitles = listOf(
                "SELAMAT ULANG TAHUN!" to "Semoga selalu bahagia & sehat",
                "TAHUN PENUH TAWA" to "Momen seru tak terlupakan",
                "DOA TERBAIK" to "Semua impian segera tercapai",
                "TERUS BERSINAR" to "Jadilah versi terbaik dirimu",
                "CHEERS!" to "Rayakan hari spesialmu hari ini"
            )
        ),
        ProjectTemplate(
            id = "tpl_flash_sale",
            name = "Flash Sale Kilat",
            category = "Bisnis & Jualan",
            aspectRatio = AspectRatioOption.PORTRAIT_9_16,
            themeId = "theme_sport_energy",
            musicTrackId = "music_neon_malam",
            slideDurationSec = 2.0f,
            transitionDurationSec = 0.3f,
            sampleTitles = listOf(
                "FLASH SALE 12.12" to "Cuma 24 jam saja!",
                "HARGA SPESIAL" to "Potongan langsung di keranjang",
                "KUALITAS TERBAIK" to "Ribuan ulasan bintang lima"
            )
        ),
        ProjectTemplate(
            id = "tpl_daily_vlog",
            name = "Daily Vlog Aesthetic",
            category = "Sosial Media",
            aspectRatio = AspectRatioOption.PORTRAIT_9_16,
            themeId = "theme_indie_kopi",
            musicTrackId = "music_kopi_hangat",
            slideDurationSec = 3.0f,
            transitionDurationSec = 0.6f,
            sampleTitles = listOf(
                "PAGI YANG TENANG" to "Secangkir kopi & cahaya hangat",
                "CATATAN HARIAN" to "Hal-hal kecil yang bikin bahagia",
                "PENUTUP HARI" to "Istirahat dan bersyukur"
            )
        ),
        ProjectTemplate(
            id = "tpl_kuliner_cafe",
            name = "Kuliner & Cafe",
            category = "Bisnis & Jualan",
            aspectRatio = AspectRatioOption.SQUARE_1_1,
            themeId = "theme_sunset_warm",
            musicTrackId = "music_kopi_hangat",
            slideDurationSec = 2.8f,
            transitionDurationSec = 0.5f,
            sampleTitles = listOf(
                "MENU SIGNATURE" to "Diracik segar setiap hari",
                "RASA AUTENTIK" to "Bahan pilihan kualitas terbaik",
                "KUNJUNGI KAMI" to "Buka setiap hari 08.00 - 22.00"
            )
        ),
        ProjectTemplate(
            id = "tpl_launching_produk",
            name = "Launching Produk",
            category = "Bisnis & Jualan",
            aspectRatio = AspectRatioOption.PORTRAIT_9_16,
            themeId = "theme_luxury_gold",
            musicTrackId = "music_bintang_jatuh",
            slideDurationSec = 2.8f,
            transitionDurationSec = 0.6f,
            sampleTitles = listOf(
                "MEMPERKENALKAN" to "Inovasi terbaru tahun ini",
                "DESAIN ELEGAN" to "Dibuat dengan standar tinggi",
                "HADIR SEKARANG" to "Jadilah yang pertama memiliki"
            )
        ),
        ProjectTemplate(
            id = "tpl_recap_bali",
            name = "Recap Liburan",
            category = "Perjalanan",
            aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            themeId = "theme_nature_fresh",
            musicTrackId = "music_ombak_laut",
            slideDurationSec = 3.2f,
            transitionDurationSec = 0.7f,
            sampleTitles = listOf(
                "LIBURAN MUSIM INI" to "Keluar sejenak dari rutinitas",
                "SUARA OMBAK" to "Energi baru dari alam bebas",
                "KENANGAN TERBAIK" to "Sampai jumpa di perjalanan berikut"
            )
        ),
        ProjectTemplate(
            id = "tpl_company_profile",
            name = "Company Profile",
            category = "Kreatif & Kerja",
            aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            themeId = "theme_corporate_bold",
            musicTrackId = "music_harmoni_minimal",
            slideDurationSec = 3.5f,
            transitionDurationSec = 0.6f,
            sampleTitles = listOf(
                "VISI & MISI KAMI" to "Membangun solusi masa depan",
                "INOVASI BERKELANJUTAN" to "Dipercaya oleh ratusan mitra",
                "HUBUNGI TIM KAMI" to "Siap bertumbuh bersama Anda"
            )
        ),
        ProjectTemplate(
            id = "tpl_undangan_digital",
            name = "Undangan Digital",
            category = "Momen Spesial",
            aspectRatio = AspectRatioOption.PORTRAIT_9_16,
            themeId = "theme_pastel_aesthetic",
            musicTrackId = "music_pagi_tenang",
            slideDurationSec = 3.5f,
            transitionDurationSec = 0.8f,
            sampleTitles = listOf(
                "UNDANGAN SPESIAL" to "Dengan penuh rasa syukur",
                "WAKTU & LOKASI" to "Akhir pekan ini • Pukul 10.00 WIB",
                "KEHADIRAN ANDA" to "Menjadi kebahagiaan bagi kami"
            )
        ),
        ProjectTemplate(
            id = "tpl_showcase_foto",
            name = "Showcase Fotografi",
            category = "Kreatif & Kerja",
            aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            themeId = "theme_cinematic_noir",
            musicTrackId = "music_hutan_hujan",
            slideDurationSec = 3.5f,
            transitionDurationSec = 0.8f,
            sampleTitles = listOf(
                "GALERI MONOKROM" to "Cerita di balik cahaya & bayangan",
                "EKSPOSUR & RASA" to "Merekam waktu dalam satu frame",
                "EDISI KOLEKTOR" to "Karya fotografi original"
            )
        ),
        ProjectTemplate(
            id = "tpl_review_skincare",
            name = "Review Skincare",
            category = "Sosial Media",
            aspectRatio = AspectRatioOption.PORTRAIT_9_16,
            themeId = "theme_pastel_aesthetic",
            musicTrackId = "music_kristal_es",
            slideDurationSec = 2.6f,
            transitionDurationSec = 0.5f,
            sampleTitles = listOf(
                "RUTINITAS PAGI" to "Kulit sehat & bercahaya alami",
                "TEKSTUR RINGAN" to "Cepat meresap tanpa lengket",
                "HASIL NYATA" to "Wajib coba minggu ini!"
            )
        ),
        ProjectTemplate(
            id = "tpl_quote_motivasi",
            name = "Quote Motivasi",
            category = "Sosial Media",
            aspectRatio = AspectRatioOption.SQUARE_1_1,
            themeId = "theme_midnight_lofi",
            musicTrackId = "music_bintang_jatuh",
            slideDurationSec = 3.2f,
            transitionDurationSec = 0.8f,
            sampleTitles = listOf(
                "LANGKAH KECIL" to "Konsistensi mengalahkan kecepatan",
                "FOKUS PADA PROSES" to "Setiap hari adalah kesempatan baru",
                "PERCAYA DIRI" to "Kamu mampu melangkah lebih jauh"
            )
        ),
        ProjectTemplate(
            id = "tpl_wisuda",
            name = "Wisuda & Kenangan",
            category = "Momen Spesial",
            aspectRatio = AspectRatioOption.LANDSCAPE_16_9,
            themeId = "theme_vintage_film",
            musicTrackId = "music_angin_bukit",
            slideDurationSec = 3.4f,
            transitionDurationSec = 0.7f,
            sampleTitles = listOf(
                "HARI KELULUSAN" to "Akhir perjalanan, awal petualangan",
                "TERIMA KASIH" to "Untuk keluarga & sahabat tercinta",
                "MASA DEPAN CERAH" to "Terus melangkah penuh semangat"
            )
        ),
        ProjectTemplate(
            id = "tpl_konser_musik",
            name = "Event Musik / Malam",
            category = "Perayaan",
            aspectRatio = AspectRatioOption.PORTRAIT_9_16,
            themeId = "theme_neon_cyberpunk",
            musicTrackId = "music_neon_malam",
            slideDurationSec = 2.2f,
            transitionDurationSec = 0.35f,
            sampleTitles = listOf(
                "MALAM TANPA BATAS" to "Lampu, musik, dan euforia",
                "ENERGI PANGGUNG" to "Momen terbaik bersama teman",
                "SAMPAI JUMPA LAGI" to "Nantikan keseruan berikutnya"
            )
        ),
        ProjectTemplate(
            id = "tpl_katalog_fashion",
            name = "Katalog Fashion",
            category = "Bisnis & Jualan",
            aspectRatio = AspectRatioOption.SQUARE_1_1,
            themeId = "theme_editorial_vogue",
            musicTrackId = "music_harmoni_minimal",
            slideDurationSec = 2.8f,
            transitionDurationSec = 0.6f,
            sampleTitles = listOf(
                "KOLEKSI MUSIM INI" to "Potongan rapi, bahan premium",
                "GAYA SEHARI-HARI" to "Nyaman dari pagi hingga malam",
                "LIHAT KATALOG" to "Tersedia ukuran S hingga XL"
            )
        ),
        ProjectTemplate(
            id = "tpl_perayaan_tahun_baru",
            name = "Perayaan & Tahun Baru",
            category = "Perayaan",
            aspectRatio = AspectRatioOption.PORTRAIT_9_16,
            themeId = "theme_ramadhan_berkah",
            musicTrackId = "music_bintang_jatuh",
            slideDurationSec = 2.8f,
            transitionDurationSec = 0.6f,
            sampleTitles = listOf(
                "KILAS BALIK" to "Terima kasih atas semua kenangan",
                "HARAPAN BARU" to "Melangkah dengan semangat baru",
                "SELAMAT MERAYAKAN" to "Kebahagiaan untuk kita semua"
            )
        )
    )

    val BUILT_IN_MUSIC_TRACKS: List<BuiltInMusicTrack> = listOf(
        BuiltInMusicTrack(
            id = "music_lembayung",
            title = "Lembayung Senja",
            mood = "Hangat • Ambient Pad",
            bpm = 76,
            baseFreqHz = 220.0f, // A3
            scaleSemitones = listOf(0, 2, 4, 7, 9, 12),
            waveType = SynthWaveType.WARM_PAD,
            accentColorHex = 0xFFFF7B00
        ),
        BuiltInMusicTrack(
            id = "music_neon_malam",
            title = "Neon Malam",
            mood = "Enerjik • Synthwave Pulse",
            bpm = 112,
            baseFreqHz = 146.83f, // D3
            scaleSemitones = listOf(0, 3, 5, 7, 10, 12),
            waveType = SynthWaveType.SYNTHWAVE_PULSE,
            accentColorHex = 0xFF00F5D4
        ),
        BuiltInMusicTrack(
            id = "music_pagi_tenang",
            title = "Pagi Tenang",
            mood = "Romantis • Lonceng Lembut",
            bpm = 68,
            baseFreqHz = 261.63f, // C4
            scaleSemitones = listOf(0, 4, 7, 11, 14, 12),
            waveType = SynthWaveType.SOFT_BELL,
            accentColorHex = 0xFFF4D5C6
        ),
        BuiltInMusicTrack(
            id = "music_ombak_laut",
            title = "Ombak Laut",
            mood = "Dalam • Drone Samudra",
            bpm = 60,
            baseFreqHz = 164.81f, // E3
            scaleSemitones = listOf(0, 2, 7, 9, 12, 14),
            waveType = SynthWaveType.OCEAN_DRONE,
            accentColorHex = 0xFF2EE6D6
        ),
        BuiltInMusicTrack(
            id = "music_hutan_hujan",
            title = "Hutan Hujan",
            mood = "Alami • Pluck & Kabut",
            bpm = 82,
            baseFreqHz = 196.0f, // G3
            scaleSemitones = listOf(0, 2, 4, 7, 9, 14),
            waveType = SynthWaveType.PLUCK_MIST,
            accentColorHex = 0xFF2AD68B
        ),
        BuiltInMusicTrack(
            id = "music_kopi_hangat",
            title = "Kopi Hangat",
            mood = "Santai • Akord Lo-Fi",
            bpm = 78,
            baseFreqHz = 174.61f, // F3
            scaleSemitones = listOf(0, 4, 7, 9, 11, 14),
            waveType = SynthWaveType.LOFI_CHORD,
            accentColorHex = 0xFFD4A373
        ),
        BuiltInMusicTrack(
            id = "music_kristal_es",
            title = "Kristal Es",
            mood = "Ceria • Arpeggio Berkilau",
            bpm = 96,
            baseFreqHz = 293.66f, // D4
            scaleSemitones = listOf(0, 2, 4, 7, 11, 12),
            waveType = SynthWaveType.SHIMMER_ARP,
            accentColorHex = 0xFFA2D2FF
        ),
        BuiltInMusicTrack(
            id = "music_bintang_jatuh",
            title = "Bintang Jatuh",
            mood = "Dreamy • Space Pad",
            bpm = 72,
            baseFreqHz = 207.65f, // G#3
            scaleSemitones = listOf(0, 3, 7, 10, 14, 15),
            waveType = SynthWaveType.SPACE_PAD,
            accentColorHex = 0xFF9D4EDD
        ),
        BuiltInMusicTrack(
            id = "music_angin_bukit",
            title = "Angin Bukit",
            mood = "Travel • Harmoni Terbuka",
            bpm = 88,
            baseFreqHz = 246.94f, // B3
            scaleSemitones = listOf(0, 2, 7, 12, 14, 19),
            waveType = SynthWaveType.FOLK_FIFTHS,
            accentColorHex = 0xFFFFB703
        ),
        BuiltInMusicTrack(
            id = "music_harmoni_minimal",
            title = "Harmoni Minimal",
            mood = "Elegan • Piano Synth",
            bpm = 84,
            baseFreqHz = 220.0f, // A3
            scaleSemitones = listOf(0, 3, 7, 10, 12, 19),
            waveType = SynthWaveType.CLEAN_PIANO,
            accentColorHex = 0xFFFFFFFF
        )
    )

    fun createDefaultDemoSlides(): List<SlideItem> = listOf(
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoDrawable("sunset"),
            label = "Senja Tropis",
            durationSec = 3.0f,
            filter = ColorFilterType.WARM_GOLDEN,
            overlays = setOf(AtmosphericOverlay.LIGHT_LEAK, AtmosphericOverlay.VIGNETTE),
            kenBurns = KenBurnsType.ZOOM_IN_SLOW,
            transitionToNext = TransitionType.CROSSFADE,
            transitionDurationSec = 0.6f,
            textOverlay = SlideTextOverlay(
                title = "SENJA NUSANTARA",
                subtitle = "Cahaya emas di tepi samudra",
                badgeStyle = TextBadgeStyle.GRADIENT_POP,
                animation = TextAnimationType.FADE_UP,
                font = OverlayFont.PLUS_JAKARTA,
                fontSizeSp = 28f,
                colorHex = 0xFFFFFFFF,
                accentColorHex = 0xFFFF7B00,
                alignment = TextAlignment.CENTER,
                position = TextPosition.BOTTOM_CENTER
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoDrawable("mountain"),
            label = "Puncak Awan",
            durationSec = 3.0f,
            filter = ColorFilterType.TEAL_ORANGE,
            overlays = setOf(AtmosphericOverlay.VIGNETTE),
            kenBurns = KenBurnsType.PAN_RIGHT,
            transitionToNext = TransitionType.PUSH_LEFT,
            transitionDurationSec = 0.6f,
            textOverlay = SlideTextOverlay(
                title = "DI ATAS AWAN",
                subtitle = "Pagi tenang di puncak gunung",
                badgeStyle = TextBadgeStyle.RIBBON_TAG,
                animation = TextAnimationType.SLIDE_RIGHT,
                font = OverlayFont.MONTSERRAT,
                fontSizeSp = 26f,
                colorHex = 0xFFFFFFFF,
                accentColorHex = 0xFF2EE6D6,
                alignment = TextAlignment.LEFT,
                position = TextPosition.LOWER_THIRD
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoDrawable("city"),
            label = "Kota Neon",
            durationSec = 2.8f,
            filter = ColorFilterType.COOL_CYBER,
            overlays = setOf(AtmosphericOverlay.BOKEH),
            kenBurns = KenBurnsType.DIAGONAL_TL_BR,
            transitionToNext = TransitionType.SPIN_ZOOM,
            transitionDurationSec = 0.5f,
            textOverlay = SlideTextOverlay(
                title = "RITME MALAM",
                subtitle = "Pantulan cahaya kota yang hidup",
                badgeStyle = TextBadgeStyle.NEON_GLOW,
                animation = TextAnimationType.GLITCH_PULSE,
                font = OverlayFont.SPACE_GROTESK,
                fontSizeSp = 28f,
                colorHex = 0xFFFFFFFF,
                accentColorHex = 0xFF00F5D4,
                alignment = TextAlignment.CENTER,
                position = TextPosition.CENTER
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoDrawable("product"),
            label = "Studio Produk",
            durationSec = 2.8f,
            filter = ColorFilterType.VIVID_POP,
            overlays = setOf(AtmosphericOverlay.LIGHT_LEAK),
            kenBurns = KenBurnsType.ZOOM_OUT_SLOW,
            transitionToNext = TransitionType.WIPE_LEFT,
            transitionDurationSec = 0.5f,
            textOverlay = SlideTextOverlay(
                title = "ESENSI ALAMI",
                subtitle = "Minimalis • Bersih • Elegan",
                badgeStyle = TextBadgeStyle.SOLID_PILL,
                animation = TextAnimationType.ZOOM_POP,
                font = OverlayFont.BEBAS_NEUE,
                fontSizeSp = 32f,
                colorHex = 0xFFFFFFFF,
                accentColorHex = 0xFFFF4D6D,
                alignment = TextAlignment.CENTER,
                position = TextPosition.TOP_CENTER
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoDrawable("wedding"),
            label = "Taman Cahaya",
            durationSec = 3.2f,
            filter = ColorFilterType.PASTEL_DREAM,
            overlays = setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.LIGHT_LEAK),
            kenBurns = KenBurnsType.PAN_UP,
            transitionToNext = TransitionType.BLUR_DISSOLVE,
            transitionDurationSec = 0.7f,
            textOverlay = SlideTextOverlay(
                title = "Momen Indah",
                subtitle = "Abadikan setiap detik berharga",
                badgeStyle = TextBadgeStyle.OUTLINE_BOX,
                animation = TextAnimationType.WAVE_FLOAT,
                font = OverlayFont.PLAYFAIR,
                fontSizeSp = 28f,
                colorHex = 0xFFFFF8F3,
                accentColorHex = 0xFFF4D5C6,
                alignment = TextAlignment.CENTER,
                position = TextPosition.BOTTOM_CENTER
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoProcedural("scene_aurora"),
            label = "Aurora Malam",
            durationSec = 2.8f,
            filter = ColorFilterType.NORMAL,
            overlays = setOf(AtmosphericOverlay.BOKEH),
            kenBurns = KenBurnsType.PAN_LEFT,
            transitionToNext = TransitionType.IRIS_CIRCLE,
            transitionDurationSec = 0.6f,
            textOverlay = SlideTextOverlay(
                title = "SPEKTRUM MALAM",
                subtitle = "Gradasi warna tanpa batas",
                badgeStyle = TextBadgeStyle.GLASS_BLUR,
                animation = TextAnimationType.FADE_UP,
                font = OverlayFont.SPACE_GROTESK,
                fontSizeSp = 26f,
                colorHex = 0xFFFFFFFF,
                accentColorHex = 0xFF9D4EDD,
                alignment = TextAlignment.CENTER,
                position = TextPosition.MIDDLE_LEFT
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoProcedural("scene_geometric"),
            label = "Prisma Modern",
            durationSec = 2.6f,
            filter = ColorFilterType.DRAMATIC_CONTRAST,
            overlays = setOf(AtmosphericOverlay.VIGNETTE),
            kenBurns = KenBurnsType.PULSE_DRAMATIC,
            transitionToNext = TransitionType.SPLIT_HORIZONTAL,
            transitionDurationSec = 0.5f,
            textOverlay = SlideTextOverlay(
                title = "DESAIN BERANI",
                subtitle = "Kontras tajam & penuh energi",
                badgeStyle = TextBadgeStyle.BRUTAL_SHADOW,
                animation = TextAnimationType.SLIDE_LEFT,
                font = OverlayFont.BEBAS_NEUE,
                fontSizeSp = 30f,
                colorHex = 0xFFFFFFFF,
                accentColorHex = 0xFFFFB703,
                alignment = TextAlignment.CENTER,
                position = TextPosition.CENTER
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoProcedural("scene_coffee"),
            label = "Kafe Hangat",
            durationSec = 2.8f,
            filter = ColorFilterType.VINTAGE_SEPIA,
            overlays = setOf(AtmosphericOverlay.FILM_GRAIN, AtmosphericOverlay.VIGNETTE),
            kenBurns = KenBurnsType.PAN_DOWN,
            transitionToNext = TransitionType.FADE_BLACK,
            transitionDurationSec = 0.6f,
            textOverlay = SlideTextOverlay(
                title = "Cerita Hangat",
                subtitle = "Suasana santai di sudut ruang",
                badgeStyle = TextBadgeStyle.MINIMAL_UNDERLINE,
                animation = TextAnimationType.TYPEWRITER,
                font = OverlayFont.JETBRAINS_MONO,
                fontSizeSp = 24f,
                colorHex = 0xFFFFF3E0,
                accentColorHex = 0xFFD4A373,
                alignment = TextAlignment.LEFT,
                position = TextPosition.BOTTOM_LEFT
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoProcedural("scene_ocean_prism"),
            label = "Ombak Pastel",
            durationSec = 2.8f,
            filter = ColorFilterType.PASTEL_DREAM,
            overlays = setOf(AtmosphericOverlay.LIGHT_LEAK),
            kenBurns = KenBurnsType.DIAGONAL_BR_TL,
            transitionToNext = TransitionType.FLASH_WHITE,
            transitionDurationSec = 0.5f,
            textOverlay = SlideTextOverlay(
                title = "Santai Sejenak",
                subtitle = "Nikmati alur warna lembut",
                badgeStyle = TextBadgeStyle.SOLID_PILL,
                animation = TextAnimationType.BOUNCE_IN,
                font = OverlayFont.PACIFICO,
                fontSizeSp = 28f,
                colorHex = 0xFFFFFFFF,
                accentColorHex = 0xFF2EE6D6,
                alignment = TextAlignment.CENTER,
                position = TextPosition.TOP_CENTER
            )
        ),
        SlideItem(
            id = UUID.randomUUID().toString(),
            source = SlideSource.DemoProcedural("scene_celebration"),
            label = "Finale Studio",
            durationSec = 3.2f,
            filter = ColorFilterType.VIVID_POP,
            overlays = setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.VIGNETTE),
            kenBurns = KenBurnsType.ZOOM_IN_SLOW,
            transitionToNext = TransitionType.CROSSFADE,
            transitionDurationSec = 0.6f,
            textOverlay = SlideTextOverlay(
                title = "SIAP DIBAGIKAN",
                subtitle = "100% Offline • Export MP4 HD",
                badgeStyle = TextBadgeStyle.CINEMA_BAR,
                animation = TextAnimationType.CINEMA_REVEAL,
                font = OverlayFont.PLUS_JAKARTA,
                fontSizeSp = 28f,
                colorHex = 0xFFFFFFFF,
                accentColorHex = 0xFFFF4D6D,
                alignment = TextAlignment.CENTER,
                position = TextPosition.CENTER
            )
        )
    )

    fun createDefaultProject(): SlideshowProject = SlideshowProject(
        id = "default_project",
        name = "Cerita Senja 2026",
        aspectRatio = AspectRatioOption.PORTRAIT_9_16,
        slides = createDefaultDemoSlides(),
        selectedThemeId = "theme_sunset_warm",
        musicSelection = MusicSelection.BuiltIn("music_lembayung"),
        musicVolume = 0.75f,
        musicFadeInOut = true
    )

    val STICKER_PRESETS: List<StickerPreset> = listOf(
        StickerPreset("🔥", "Api Viral"),
        StickerPreset("✨", "Kilau"),
        StickerPreset("❤️", "Hati"),
        StickerPreset("⭐", "Bintang"),
        StickerPreset("💯", "100%"),
        StickerPreset("🎉", "Pesta"),
        StickerPreset("👇", "Tunjuk Bawah"),
        StickerPreset("🛒", "Keranjang"),
        StickerPreset("⚡", "Kilat"),
        StickerPreset("🎵", "Musik"),
        StickerPreset("📍", "Lokasi"),
        StickerPreset("😍", "Suka"),
        StickerPreset("POV", "Badge POV", isTagBadge = true, badgeColorHex = 0xFF9D4EDD),
        StickerPreset("NEW", "Badge Baru", isTagBadge = true, badgeColorHex = 0xFF2EE6D6),
        StickerPreset("SALE", "Badge Diskon", isTagBadge = true, badgeColorHex = 0xFFFF4D6D),
        StickerPreset("VIRAL", "Badge Viral", isTagBadge = true, badgeColorHex = 0xFFFFB703)
    )

    // Helper extension inside Catalogs to keep theme list clean
    private val TransitionType.Companion_Unused: Unit get() = Unit
    private val BOUNCE_TRANSITION_PLACEHOLDER = TransitionType.ZOOM_OUT
}

private val TransitionType.Companion_Placeholder: Unit get() = Unit
private val TransitionType.BOUNCE_TRANSITION_PLACEHOLDER: TransitionType get() = TransitionType.ZOOM_OUT
