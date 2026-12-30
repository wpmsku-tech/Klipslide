package com.example.data

import com.example.model.*

object TikTokTemplatesCatalog {

    private fun slot(
        role: String,
        src: SlideSource,
        dur: Float,
        filter: ColorFilterType,
        overlays: Set<AtmosphericOverlay>,
        kb: KenBurnsType,
        tr: TransitionType,
        trDur: Float,
        title: String,
        sub: String,
        badge: TextBadgeStyle,
        anim: TextAnimationType,
        font: OverlayFont,
        pos: TextPosition,
        align: TextAlignment = TextAlignment.CENTER,
        size: Float = 26f,
        color: Long = 0xFFFFFFFF,
        accent: Long = 0xFFFF4D6D
    ) = SlotBlueprint(
        roleLabel = role,
        demoSource = src,
        durationSec = dur,
        filter = filter,
        overlays = overlays,
        kenBurns = kb,
        transitionToNext = tr,
        transitionDurationSec = trDur,
        textOverlay = SlideTextOverlay(
            title = title,
            subtitle = sub,
            badgeStyle = badge,
            animation = anim,
            font = font,
            fontSizeSp = size,
            colorHex = color,
            accentColorHex = accent,
            alignment = align,
            position = pos
        )
    )

    val TIKTOK_TEMPLATES: List<TikTokTemplate> = listOf(
        // 1. POV/Storytime (5 slots, narrative pacing)
        TikTokTemplate(
            id = "tt_pov_storytime",
            name = "POV/Storytime",
            badgeTag = "Story • 5 Slot",
            subtitle = "Alur cerita dramatis dari hook hingga plot twist",
            themeId = "theme_cinematic_noir",
            musicTrackId = "music_bintang_jatuh",
            previewDrawableKey = "city",
            slots = listOf(
                slot(
                    "Hook POV", SlideSource.DemoDrawable("city"), 2.4f,
                    ColorFilterType.COOL_CYBER, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.FADE_BLACK, 0.4f,
                    "POV: JAM 11 MALAM", "Niatnya cuma beli kopi sebentar...",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.TYPEWRITER,
                    OverlayFont.SPACE_GROTESK, TextPosition.TOP_CENTER, accent = 0xFF00F5D4
                ),
                slot(
                    "Awal Kejadian", SlideSource.DemoProcedural("scene_coffee"), 2.8f,
                    ColorFilterType.FADED_FILM, setOf(AtmosphericOverlay.FILM_GRAIN),
                    KenBurnsType.PAN_LEFT, TransitionType.SLIDE_LEFT, 0.35f,
                    "TERNYATA RAME BANGET", "Ketemu teman lama yang udah 3 tahun nggak ketemu",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.FADE_UP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.MIDDLE_LEFT, TextAlignment.LEFT, accent = 0xFFFF4D6D
                ),
                slot(
                    "Klimaks Cerita", SlideSource.DemoDrawable("sunset"), 3.0f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.FLASH_WHITE, 0.3f,
                    "NGOBROL SAMPAI LUPA WAKTU", "Dari cerita kerjaan sampai rencana liburan bareng",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.SLIDE_RIGHT,
                    OverlayFont.MONTSERRAT, TextPosition.LOWER_THIRD, TextAlignment.LEFT, accent = 0xFFFFB703
                ),
                slot(
                    "Plot Twist", SlideSource.DemoDrawable("mountain"), 2.6f,
                    ColorFilterType.TEAL_ORANGE, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.ZOOM_IN, 0.4f,
                    "BESOKNYA LANGSUNG GAS!", "Spontan beli tiket buat akhir pekan ini",
                    TextBadgeStyle.BRUTAL_SHADOW, TextAnimationType.ZOOM_POP,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 30f, accent = 0xFF2EE6D6
                ),
                slot(
                    "Penutup", SlideSource.DemoProcedural("scene_aurora"), 3.0f,
                    ColorFilterType.NORMAL, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.5f,
                    "MORAL OF THE STORY", "Kadang rencana dadakan justru paling berkesan",
                    TextBadgeStyle.CINEMA_BAR, TextAnimationType.CINEMA_REVEAL,
                    OverlayFont.PLAYFAIR, TextPosition.BOTTOM_CENTER, accent = 0xFF9D4EDD
                )
            )
        ),

        // 2. Photo Dump (8 quick rhythmic slots)
        TikTokTemplate(
            id = "tt_photo_dump",
            name = "Photo Dump",
            badgeTag = "Beat • 8 Slot",
            subtitle = "Potongan cepat ala recap mingguan kekinian",
            themeId = "theme_indie_kopi",
            musicTrackId = "music_kopi_hangat",
            previewDrawableKey = "sunset",
            slots = listOf(
                slot(
                    "Sampul Dump", SlideSource.DemoDrawable("sunset"), 2.0f,
                    ColorFilterType.FADED_FILM, setOf(AtmosphericOverlay.FILM_GRAIN),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CUT, 0.2f,
                    "WEEKLY PHOTO DUMP", "Edisi bulan ini ✨",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.FADE_UP,
                    OverlayFont.JETBRAINS_MONO, TextPosition.CENTER, accent = 0xFFFFB703
                ),
                slot(
                    "Momen 2", SlideSource.DemoProcedural("scene_coffee"), 1.6f,
                    ColorFilterType.VINTAGE_SEPIA, setOf(AtmosphericOverlay.FILM_GRAIN),
                    KenBurnsType.PAN_RIGHT, TransitionType.SLIDE_LEFT, 0.25f,
                    "01 • KOPI PAGI", "",
                    TextBadgeStyle.MINIMAL_UNDERLINE, TextAnimationType.SLIDE_LEFT,
                    OverlayFont.JETBRAINS_MONO, TextPosition.TOP_LEFT, TextAlignment.LEFT, 22f, accent = 0xFFD4A373
                ),
                slot(
                    "Momen 3", SlideSource.DemoDrawable("product"), 1.6f,
                    ColorFilterType.PASTEL_DREAM, emptySet(),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.WIPE_UP, 0.25f,
                    "02 • MEJA KERJA", "",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_RIGHT, TextAlignment.RIGHT, 22f, accent = 0xFFFFAFCC
                ),
                slot(
                    "Momen 4", SlideSource.DemoDrawable("city"), 1.6f,
                    ColorFilterType.COOL_CYBER, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.PAN_UP, TransitionType.FLASH_WHITE, 0.25f,
                    "03 • MALAM DI KOTA", "",
                    TextBadgeStyle.NEON_GLOW, TextAnimationType.GLITCH_PULSE,
                    OverlayFont.SPACE_GROTESK, TextPosition.TOP_RIGHT, TextAlignment.RIGHT, 22f, accent = 0xFF00F5D4
                ),
                slot(
                    "Momen 5", SlideSource.DemoDrawable("mountain"), 1.6f,
                    ColorFilterType.TEAL_ORANGE, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.DIAGONAL_TL_BR, TransitionType.PUSH_LEFT, 0.25f,
                    "04 • JALAN PAGI", "",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.ZOOM_POP,
                    OverlayFont.MONTSERRAT, TextPosition.BOTTOM_LEFT, TextAlignment.LEFT, 22f, accent = 0xFF2EE6D6
                ),
                slot(
                    "Momen 6", SlideSource.DemoDrawable("wedding"), 1.6f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PAN_DOWN, TransitionType.CROSSFADE, 0.3f,
                    "05 • MALAM MINGGU", "",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.PACIFICO, TextPosition.CENTER, size = 24f, accent = 0xFFFF4D6D
                ),
                slot(
                    "Momen 7", SlideSource.DemoProcedural("scene_ocean_prism"), 1.6f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PAN_LEFT, TransitionType.SLIDE_UP, 0.25f,
                    "06 • LANGIT SORE", "",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.TOP_CENTER, size = 22f, accent = 0xFFA2D2FF
                ),
                slot(
                    "Penutup", SlideSource.DemoProcedural("scene_celebration"), 2.2f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.4f,
                    "SAMPAI MINGGU DEPAN!", "Simpan momen kecil setiap hari",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.BOUNCE_IN,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFFFF4D6D
                )
            )
        ),

        // 3. Before/After (4 slots with sharp reveal)
        TikTokTemplate(
            id = "tt_before_after",
            name = "Before/After",
            badgeTag = "Transform • 4 Slot",
            subtitle = "Perbandingan kontras sebelum & sesudah transformasi",
            themeId = "theme_sport_energy",
            musicTrackId = "music_neon_malam",
            previewDrawableKey = "product",
            slots = listOf(
                slot(
                    "Intro Masalah", SlideSource.DemoProcedural("scene_geometric"), 2.0f,
                    ColorFilterType.NOIR_BW, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.WIPE_LEFT, 0.35f,
                    "SEBELUM VS SESUDAH", "Lihat perubahannya dalam 10 detik!",
                    TextBadgeStyle.BRUTAL_SHADOW, TextAnimationType.ZOOM_POP,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 32f, accent = 0xFFFFB703
                ),
                slot(
                    "Before", SlideSource.DemoProcedural("scene_coffee"), 2.8f,
                    ColorFilterType.FADED_FILM, setOf(AtmosphericOverlay.FILM_GRAIN, AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.NONE, TransitionType.FLASH_WHITE, 0.25f,
                    "BEFORE", "Kondisi awal sebelum disentuh",
                    TextBadgeStyle.CINEMA_BAR, TextAnimationType.SLIDE_RIGHT,
                    OverlayFont.BEBAS_NEUE, TextPosition.TOP_LEFT, TextAlignment.LEFT, 34f, accent = 0xFF9399AD
                ),
                slot(
                    "Proses / Transisi", SlideSource.DemoDrawable("city"), 1.8f,
                    ColorFilterType.DRAMATIC_CONTRAST, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.SPIN_ZOOM, 0.4f,
                    "PROSES TRANSFORMASI...", "Tunggu hasilnya!",
                    TextBadgeStyle.NEON_GLOW, TextAnimationType.GLITCH_PULSE,
                    OverlayFont.SPACE_GROTESK, TextPosition.CENTER, size = 28f, accent = 0xFFFF4D6D
                ),
                slot(
                    "After Reveal", SlideSource.DemoDrawable("product"), 3.5f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.LIGHT_LEAK, AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.CROSSFADE, 0.5f,
                    "AFTER ✨", "Hasil akhir lebih rapi, cerah & estetik!",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.BOUNCE_IN,
                    OverlayFont.BEBAS_NEUE, TextPosition.BOTTOM_CENTER, size = 36f, accent = 0xFF2EE6D6
                )
            )
        ),

        // 4. Katalog Produk (6 high-converting showcase slots)
        TikTokTemplate(
            id = "tt_katalog_racun",
            name = "Katalog Produk",
            badgeTag = "Produk • 6 Slot",
            subtitle = "Pamerkan fitur unggulan, harga, dan ajakan checkout",
            themeId = "theme_promo_produk",
            musicTrackId = "music_neon_malam",
            previewDrawableKey = "product",
            slots = listOf(
                slot(
                    "Hook Produk", SlideSource.DemoDrawable("product"), 2.2f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.ZOOM_IN, 0.35f,
                    "PRODUK PILIHAN WAJIB PUNYA!", "Bikin hidup jauh lebih praktis",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.BOUNCE_IN,
                    OverlayFont.BEBAS_NEUE, TextPosition.TOP_CENTER, size = 30f, accent = 0xFFFF4D6D
                ),
                slot(
                    "Detail 1", SlideSource.DemoProcedural("scene_geometric"), 2.2f,
                    ColorFilterType.DRAMATIC_CONTRAST, emptySet(),
                    KenBurnsType.PAN_LEFT, TransitionType.SLIDE_LEFT, 0.3f,
                    "DESAIN PREMIUM", "Bahan kokoh & warna tahan lama",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.SLIDE_LEFT,
                    OverlayFont.MONTSERRAT, TextPosition.LOWER_THIRD, TextAlignment.LEFT, accent = 0xFFFFB703
                ),
                slot(
                    "Detail 2", SlideSource.DemoDrawable("sunset"), 2.2f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.PAN_RIGHT, TransitionType.WIPE_RIGHT, 0.3f,
                    "RINGAN DIBAWA", "Cocok untuk kerja maupun traveling",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFF2EE6D6
                ),
                slot(
                    "Varian Warna", SlideSource.DemoProcedural("scene_ocean_prism"), 2.2f,
                    ColorFilterType.PASTEL_DREAM, emptySet(),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.SPLIT_VERTICAL, 0.35f,
                    "5 PILIHAN WARNA", "Pilih favorit sesuai gayamu",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.ZOOM_POP,
                    OverlayFont.SPACE_GROTESK, TextPosition.CENTER, accent = 0xFFFF4D6D
                ),
                slot(
                    "Harga Promo", SlideSource.DemoDrawable("product"), 2.5f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.FLASH_WHITE, 0.3f,
                    "DISKON 40% HARI INI", "Mulai Rp 79.000 aja!",
                    TextBadgeStyle.BRUTAL_SHADOW, TextAnimationType.BOUNCE_IN,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 34f, accent = 0xFFFFB703
                ),
                slot(
                    "CTA Keranjang", SlideSource.DemoProcedural("scene_celebration"), 2.4f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.CROSSFADE, 0.4f,
                    "CEK KERANJANG KUNING ↙", "Stok terbatas sebelum kehabisan!",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.GLITCH_PULSE,
                    OverlayFont.BEBAS_NEUE, TextPosition.BOTTOM_CENTER, size = 30f, accent = 0xFFFF4D6D
                )
            )
        ),

        // 5. Travel Aesthetic (6 scenic slots)
        TikTokTemplate(
            id = "tt_travel_aesthetic",
            name = "Travel Aesthetic",
            badgeTag = "Travel • 6 Slot",
            subtitle = "Recap perjalanan sinematik dengan nuansa teal & senja",
            themeId = "theme_travel_vlog",
            musicTrackId = "music_angin_bukit",
            previewDrawableKey = "mountain",
            slots = listOf(
                slot(
                    "Judul Destinasi", SlideSource.DemoDrawable("mountain"), 3.0f,
                    ColorFilterType.TEAL_ORANGE, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.IRIS_CIRCLE, 0.6f,
                    "ESCAPE TO PARADISE", "Catatan perjalanan akhir pekan",
                    TextBadgeStyle.MINIMAL_UNDERLINE, TextAnimationType.CINEMA_REVEAL,
                    OverlayFont.PLAYFAIR, TextPosition.CENTER, size = 30f, accent = 0xFF2EE6D6
                ),
                slot(
                    "Pagi di Puncak", SlideSource.DemoDrawable("mountain"), 2.6f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PAN_RIGHT, TransitionType.PUSH_LEFT, 0.5f,
                    "05:30 WIB", "Menyambut matahari di atas awan",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.JETBRAINS_MONO, TextPosition.TOP_LEFT, TextAlignment.LEFT, 22f, accent = 0xFFFF9F1C
                ),
                slot(
                    "Pantai Senja", SlideSource.DemoDrawable("sunset"), 2.8f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK, AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.PAN_LEFT, TransitionType.BLUR_DISSOLVE, 0.6f,
                    "SUARA OMBAK", "Angin sore yang bikin betah",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.MONTSERRAT, TextPosition.BOTTOM_CENTER, accent = 0xFFFFB703
                ),
                slot(
                    "Sudut Kota", SlideSource.DemoDrawable("city"), 2.6f,
                    ColorFilterType.TEAL_ORANGE, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.DIAGONAL_TL_BR, TransitionType.WIPE_LEFT, 0.5f,
                    "EXPLORE MALAM", "Kuliner & jalan kaki tanpa tujuan",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.SLIDE_RIGHT,
                    OverlayFont.PLUS_JAKARTA, TextPosition.LOWER_THIRD, TextAlignment.LEFT, accent = 0xFF2EE6D6
                ),
                slot(
                    "Pemandangan Laut", SlideSource.DemoProcedural("scene_ocean_prism"), 2.6f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PAN_UP, TransitionType.CROSSFADE, 0.6f,
                    "TENANG SEJENAK", "Isi ulang energi dari alam",
                    TextBadgeStyle.NONE, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.PACIFICO, TextPosition.CENTER, size = 30f, accent = 0xFFFFFFFF
                ),
                slot(
                    "Outro Travel", SlideSource.DemoProcedural("scene_aurora"), 3.0f,
                    ColorFilterType.COOL_CYBER, setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.FADE_BLACK, 0.6f,
                    "NEXT DESTINATION?", "Tulis rekomendasimu di komentar!",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.SPACE_GROTESK, TextPosition.BOTTOM_CENTER, accent = 0xFF2EE6D6
                )
            )
        ),

        // 6. Lyrics/Quote Mood (6 moody lyric slots)
        TikTokTemplate(
            id = "tt_lyrics_quote",
            name = "Lyrics/Quote Mood",
            badgeTag = "Mood • 6 Slot",
            subtitle = "Lirik lagu atau kutipan puitis di tengah layar",
            themeId = "theme_midnight_lofi",
            musicTrackId = "music_lembayung",
            previewDrawableKey = "city",
            slots = listOf(
                slot(
                    "Bait 1", SlideSource.DemoProcedural("scene_aurora"), 2.8f,
                    ColorFilterType.COOL_CYBER, setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.BLUR_DISSOLVE, 0.7f,
                    "\"Pelan-pelan saja...\"", "Tidak semua hal harus selesai hari ini",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.PLAYFAIR, TextPosition.CENTER, accent = 0xFF9D4EDD
                ),
                slot(
                    "Bait 2", SlideSource.DemoDrawable("city"), 2.8f,
                    ColorFilterType.FADED_FILM, setOf(AtmosphericOverlay.FILM_GRAIN, AtmosphericOverlay.BOKEH),
                    KenBurnsType.PAN_LEFT, TransitionType.CROSSFADE, 0.7f,
                    "\"Di bawah lampu kota\"", "Kita belajar melepaskan lelah",
                    TextBadgeStyle.MINIMAL_UNDERLINE, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.PLAYFAIR, TextPosition.MIDDLE_LEFT, TextAlignment.LEFT, accent = 0xFF4CC9F0
                ),
                slot(
                    "Bait 3", SlideSource.DemoDrawable("sunset"), 2.8f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.BLUR_DISSOLVE, 0.7f,
                    "\"Langit selalu berganti\"", "Setelah hujan pasti ada senja",
                    TextBadgeStyle.NONE, TextAnimationType.CINEMA_REVEAL,
                    OverlayFont.PACIFICO, TextPosition.CENTER, size = 30f, accent = 0xFFFFB703
                ),
                slot(
                    "Bait 4", SlideSource.DemoProcedural("scene_ocean_prism"), 2.8f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.PAN_UP, TransitionType.CROSSFADE, 0.7f,
                    "\"Tarik napas dalam\"", "Kamu sudah melangkah sejauh ini",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFFA2D2FF
                ),
                slot(
                    "Bait 5", SlideSource.DemoDrawable("mountain"), 2.8f,
                    ColorFilterType.NOIR_BW, setOf(AtmosphericOverlay.VIGNETTE, AtmosphericOverlay.FILM_GRAIN),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.FADE_BLACK, 0.8f,
                    "\"Esok masih menanti\"", "Dengan cerita yang lebih indah",
                    TextBadgeStyle.CINEMA_BAR, TextAnimationType.TYPEWRITER,
                    OverlayFont.JETBRAINS_MONO, TextPosition.CENTER, size = 24f, accent = 0xFFFFFFFF
                ),
                slot(
                    "Judul Lagu / Credit", SlideSource.DemoProcedural("scene_aurora"), 2.6f,
                    ColorFilterType.COOL_CYBER, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.NONE, TransitionType.CROSSFADE, 0.6f,
                    "SIMPAN UNTUK DIRI SENDIRI", "♪ Lembayung Senja • Lo-Fi",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.SPACE_GROTESK, TextPosition.BOTTOM_CENTER, size = 24f, accent = 0xFF9D4EDD
                )
            )
        ),

        // 7. Fit Check/OOTD (5 fashion-forward slots)
        TikTokTemplate(
            id = "tt_fit_check",
            name = "Fit Check/OOTD",
            badgeTag = "OOTD • 5 Slot",
            subtitle = "Tampilkan full look, atasan, bawahan, hingga aksesori",
            themeId = "theme_editorial_vogue",
            musicTrackId = "music_harmoni_minimal",
            previewDrawableKey = "wedding",
            slots = listOf(
                slot(
                    "Full Look", SlideSource.DemoDrawable("wedding"), 2.4f,
                    ColorFilterType.FADED_FILM, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.SPLIT_VERTICAL, 0.4f,
                    "FIT CHECK HARI INI", "Casual Clean Aesthetic",
                    TextBadgeStyle.CINEMA_BAR, TextAnimationType.CINEMA_REVEAL,
                    OverlayFont.PLAYFAIR, TextPosition.TOP_CENTER, size = 28f, accent = 0xFFF8F9FA
                ),
                slot(
                    "Top / Outer", SlideSource.DemoDrawable("product"), 2.2f,
                    ColorFilterType.NORMAL, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PAN_UP, TransitionType.SLIDE_LEFT, 0.35f,
                    "ATASAN: LINEN SHIRT", "Adem & gampang dipadukan",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.SLIDE_LEFT,
                    OverlayFont.MONTSERRAT, TextPosition.MIDDLE_RIGHT, TextAlignment.RIGHT, 24f, accent = 0xFFFFB703
                ),
                slot(
                    "Detail Aksesori", SlideSource.DemoProcedural("scene_geometric"), 2.0f,
                    ColorFilterType.DRAMATIC_CONTRAST, emptySet(),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.WIPE_UP, 0.35f,
                    "AKSESORI & JAM", "Sentuhan minimalis warna netral",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.ZOOM_POP,
                    OverlayFont.SPACE_GROTESK, TextPosition.BOTTOM_LEFT, TextAlignment.LEFT, 24f, accent = 0xFF2EE6D6
                ),
                slot(
                    "Sepatu / Tas", SlideSource.DemoDrawable("city"), 2.2f,
                    ColorFilterType.TEAL_ORANGE, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.PAN_RIGHT, TransitionType.PUSH_LEFT, 0.35f,
                    "SNEAKERS PUTIH", "Nyaman buat jalan seharian",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.SLIDE_RIGHT,
                    OverlayFont.BEBAS_NEUE, TextPosition.LOWER_THIRD, TextAlignment.LEFT, 28f, accent = 0xFFFF4D6D
                ),
                slot(
                    "Rating Outfit", SlideSource.DemoDrawable("sunset"), 2.6f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.5f,
                    "NILAI OOTD INI?", "1 - 10 tulis di kolom komentar!",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.BOUNCE_IN,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFFFFFFFF
                )
            )
        ),

        // 8. Ucapan & Countdown (5 festive countdown slots)
        TikTokTemplate(
            id = "tt_ucapan_countdown",
            name = "Ucapan & Countdown",
            badgeTag = "Event • 5 Slot",
            subtitle = "Hitung mundur 3-2-1 menuju ucapan spesial",
            themeId = "theme_ramadhan_berkah",
            musicTrackId = "music_kristal_es",
            previewDrawableKey = "wedding",
            slots = listOf(
                slot(
                    "Hitungan 3", SlideSource.DemoProcedural("scene_celebration"), 1.6f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.ZOOM_IN, 0.3f,
                    "3", "Siap-siap momen spesial...",
                    TextBadgeStyle.NEON_GLOW, TextAnimationType.ZOOM_POP,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 48f, accent = 0xFFFF4D6D
                ),
                slot(
                    "Hitungan 2", SlideSource.DemoProcedural("scene_aurora"), 1.6f,
                    ColorFilterType.COOL_CYBER, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.ZOOM_IN, 0.3f,
                    "2", "Hampir tiba...",
                    TextBadgeStyle.NEON_GLOW, TextAnimationType.ZOOM_POP,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 48f, accent = 0xFF2EE6D6
                ),
                slot(
                    "Hitungan 1", SlideSource.DemoDrawable("sunset"), 1.6f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.FLASH_WHITE, 0.3f,
                    "1", "Satu detik lagi!",
                    TextBadgeStyle.NEON_GLOW, TextAnimationType.ZOOM_POP,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 48f, accent = 0xFFFFB703
                ),
                slot(
                    "Ucapan Utama", SlideSource.DemoDrawable("wedding"), 3.2f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.IRIS_CIRCLE, 0.6f,
                    "SELAMAT MERAYAKAN!", "Semoga penuh kebahagiaan & keberkahan",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.BOUNCE_IN,
                    OverlayFont.PACIFICO, TextPosition.CENTER, size = 30f, accent = 0xFF10B981
                ),
                slot(
                    "Doa & Penutup", SlideSource.DemoProcedural("scene_celebration"), 3.0f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.6f,
                    "SALAM HANGAT", "Dari kami sekeluarga ❤️",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.PLAYFAIR, TextPosition.BOTTOM_CENTER, accent = 0xFFF59E0B
                )
            )
        ),

        // 9. Unboxing (5 reveal slots)
        TikTokTemplate(
            id = "tt_unboxing",
            name = "Unboxing",
            badgeTag = "Review • 5 Slot",
            subtitle = "Buka paket dari kotak tersegel sampai tes langsung",
            themeId = "theme_pastel_aesthetic",
            musicTrackId = "music_kristal_es",
            previewDrawableKey = "product",
            slots = listOf(
                slot(
                    "Paket Tiba", SlideSource.DemoProcedural("scene_ocean_prism"), 2.2f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.SLIDE_UP, 0.35f,
                    "UNBOXING PAKET BARU!", "Akhirnya sampai juga setelah ditunggu",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.BOUNCE_IN,
                    OverlayFont.PLUS_JAKARTA, TextPosition.TOP_CENTER, accent = 0xFFFF4D6D
                ),
                slot(
                    "Buka Kotak", SlideSource.DemoDrawable("product"), 2.4f,
                    ColorFilterType.NORMAL, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PAN_DOWN, TransitionType.SPLIT_HORIZONTAL, 0.4f,
                    "PACKING RAPI & AMAN", "Dapat bubble wrap tebal + kartu garansi",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.MONTSERRAT, TextPosition.BOTTOM_CENTER, accent = 0xFF2EE6D6
                ),
                slot(
                    "Isi Dalam Box", SlideSource.DemoProcedural("scene_geometric"), 2.4f,
                    ColorFilterType.VIVID_POP, emptySet(),
                    KenBurnsType.PAN_LEFT, TransitionType.WIPE_LEFT, 0.35f,
                    "APA SAJA ISINYA?", "Unit utama + aksesoris lengkap",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.SLIDE_LEFT,
                    OverlayFont.SPACE_GROTESK, TextPosition.LOWER_THIRD, TextAlignment.LEFT, accent = 0xFFFFB703
                ),
                slot(
                    "Kesan Pertama", SlideSource.DemoDrawable("product"), 2.6f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.CROSSFADE, 0.4f,
                    "FIRST IMPRESSION: 9.5/10", "Finishing halus dan terasa kokoh",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.ZOOM_POP,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 30f, accent = 0xFFFF4D6D
                ),
                slot(
                    "Kesimpulan", SlideSource.DemoDrawable("sunset"), 2.4f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.4f,
                    "WORTH IT BANGET!", "Mau dibikinin review lanjutan?",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.FADE_UP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFFA2D2FF
                )
            )
        ),

        // 10. Tutorial Cepat (5 step-by-step slots)
        TikTokTemplate(
            id = "tt_tutorial_cepat",
            name = "Tutorial Cepat",
            badgeTag = "How-To • 5 Slot",
            subtitle = "Panduan 3 langkah ringkas & jelas anti-bingung",
            themeId = "theme_corporate_bold",
            musicTrackId = "music_harmoni_minimal",
            previewDrawableKey = "product",
            slots = listOf(
                slot(
                    "Judul Tutorial", SlideSource.DemoProcedural("scene_geometric"), 2.2f,
                    ColorFilterType.DRAMATIC_CONTRAST, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.SLIDE_LEFT, 0.3f,
                    "CARA CEPAT 3 LANGKAH", "Simpan video ini biar nggak lupa!",
                    TextBadgeStyle.BRUTAL_SHADOW, TextAnimationType.ZOOM_POP,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 32f, accent = 0xFF3A86FF
                ),
                slot(
                    "Langkah 1", SlideSource.DemoDrawable("product"), 2.4f,
                    ColorFilterType.NORMAL, emptySet(),
                    KenBurnsType.PAN_RIGHT, TransitionType.PUSH_LEFT, 0.3f,
                    "LANGKAH 1", "Siapkan bahan dan atur pencahayaan",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.SLIDE_RIGHT,
                    OverlayFont.MONTSERRAT, TextPosition.TOP_LEFT, TextAlignment.LEFT, accent = 0xFF2EE6D6
                ),
                slot(
                    "Langkah 2", SlideSource.DemoProcedural("scene_coffee"), 2.4f,
                    ColorFilterType.WARM_GOLDEN, emptySet(),
                    KenBurnsType.PAN_LEFT, TransitionType.PUSH_LEFT, 0.3f,
                    "LANGKAH 2", "Gabungkan secara merata selama 2 menit",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.SLIDE_LEFT,
                    OverlayFont.MONTSERRAT, TextPosition.TOP_LEFT, TextAlignment.LEFT, accent = 0xFFFFB703
                ),
                slot(
                    "Langkah 3", SlideSource.DemoDrawable("city"), 2.4f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.FLASH_WHITE, 0.3f,
                    "LANGKAH 3", "Sentuhan akhir agar tampilan makin rapi",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.SLIDE_RIGHT,
                    OverlayFont.MONTSERRAT, TextPosition.TOP_LEFT, TextAlignment.LEFT, accent = 0xFFFF4D6D
                ),
                slot(
                    "Hasil Akhir", SlideSource.DemoDrawable("mountain"), 2.8f,
                    ColorFilterType.TEAL_ORANGE, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.45f,
                    "SELESAI & SIAP PAKAI!", "Gampang banget kan? Coba sekarang!",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.BOUNCE_IN,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFF3A86FF
                )
            )
        ),

        // 11. Meme/Reaksi (4 punchy comedic slots)
        TikTokTemplate(
            id = "tt_meme_reaksi",
            name = "Meme/Reaksi",
            badgeTag = "Seru • 4 Slot",
            subtitle = "Format setup-punchline cepat dengan teks besar tebal",
            themeId = "theme_retro_vhs",
            musicTrackId = "music_neon_malam",
            previewDrawableKey = "city",
            slots = listOf(
                slot(
                    "Setup", SlideSource.DemoProcedural("scene_coffee"), 2.2f,
                    ColorFilterType.FADED_FILM, setOf(AtmosphericOverlay.FILM_GRAIN),
                    KenBurnsType.NONE, TransitionType.CUT, 0.2f,
                    "EKSPEKTASI PAGI INI:", "\"Hari ini mau tidur lebih awal\"",
                    TextBadgeStyle.CINEMA_BAR, TextAnimationType.TYPEWRITER,
                    OverlayFont.BEBAS_NEUE, TextPosition.TOP_CENTER, size = 30f, accent = 0xFFFF006E
                ),
                slot(
                    "Realita", SlideSource.DemoDrawable("city"), 2.0f,
                    ColorFilterType.COOL_CYBER, setOf(AtmosphericOverlay.FILM_GRAIN),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.FLASH_WHITE, 0.25f,
                    "REALITA JAM 02:30:", "Malah scroll video sampai subuh 👀",
                    TextBadgeStyle.BRUTAL_SHADOW, TextAnimationType.GLITCH_PULSE,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 34f, accent = 0xFF00F5D4
                ),
                slot(
                    "Reaksi Kaget", SlideSource.DemoProcedural("scene_geometric"), 1.8f,
                    ColorFilterType.DRAMATIC_CONTRAST, emptySet(),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.SPIN_ZOOM, 0.3f,
                    "PAS LIHAT JAM:", "WADUH, UDAH PAGI LAGI!",
                    TextBadgeStyle.NEON_GLOW, TextAnimationType.BOUNCE_IN,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 36f, accent = 0xFFFFB703
                ),
                slot(
                    "Outro Meme", SlideSource.DemoProcedural("scene_celebration"), 2.2f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.CROSSFADE, 0.35f,
                    "SIAPA YANG RELATE?", "Tag temanmu yang begini juga 😂",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.ZOOM_POP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFFFF006E
                )
            )
        ),

        // 12. Kuliner (5 appetizing foodie slots)
        TikTokTemplate(
            id = "tt_kuliner",
            name = "Kuliner",
            badgeTag = "Foodie • 5 Slot",
            subtitle = "Warna hangat menggugah selera dengan info lokasi & harga",
            themeId = "theme_sunset_warm",
            musicTrackId = "music_kopi_hangat",
            previewDrawableKey = "sunset",
            slots = listOf(
                slot(
                    "Hidangan Utama", SlideSource.DemoProcedural("scene_coffee"), 2.5f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.4f,
                    "HIDDEN GEM KULINER!", "Wajib mampir kalau lagi lewat sini",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.BOUNCE_IN,
                    OverlayFont.BEBAS_NEUE, TextPosition.TOP_CENTER, size = 32f, accent = 0xFFFF7B00
                ),
                slot(
                    "Menu Andalan", SlideSource.DemoDrawable("product"), 2.4f,
                    ColorFilterType.VIVID_POP, emptySet(),
                    KenBurnsType.PAN_LEFT, TransitionType.WIPE_LEFT, 0.35f,
                    "MENU FAVORIT: 9.5/10", "Porsi melimpah & bumbu meresap",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.SLIDE_LEFT,
                    OverlayFont.PLUS_JAKARTA, TextPosition.LOWER_THIRD, TextAlignment.LEFT, accent = 0xFFFFB703
                ),
                slot(
                    "Minuman Segar", SlideSource.DemoProcedural("scene_ocean_prism"), 2.2f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.PAN_UP, TransitionType.SLIDE_UP, 0.35f,
                    "SEGER BANGET!", "Es kopi & mocktail racikan spesial",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.FADE_UP,
                    OverlayFont.PACIFICO, TextPosition.BOTTOM_CENTER, size = 28f, accent = 0xFF2EE6D6
                ),
                slot(
                    "Suasana Tempat", SlideSource.DemoDrawable("sunset"), 2.5f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK, AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.PAN_RIGHT, TransitionType.BLUR_DISSOLVE, 0.45f,
                    "TEMPATNYA COZY", "Nyaman buat nongkrong sore bareng teman",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.MONTSERRAT, TextPosition.CENTER, accent = 0xFFFF7B00
                ),
                slot(
                    "Info Harga & Jam", SlideSource.DemoDrawable("city"), 2.6f,
                    ColorFilterType.TEAL_ORANGE, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.CROSSFADE, 0.4f,
                    "MULAI RP 25.000", "Buka setiap hari • 10.00 - 22.00 WIB",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.FADE_UP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFFFFB703
                )
            )
        ),

        // 13. Motivasi Pagi (5 uplifting slots)
        TikTokTemplate(
            id = "tt_motivasi_pagi",
            name = "Motivasi Pagi",
            badgeTag = "Inspirasi • 5 Slot",
            subtitle = "Pesan positif pagi hari dengan visual alam yang tenang",
            themeId = "theme_nature_fresh",
            musicTrackId = "music_pagi_tenang",
            previewDrawableKey = "mountain",
            slots = listOf(
                slot(
                    "Sapaan Pagi", SlideSource.DemoDrawable("mountain"), 2.8f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.BLUR_DISSOLVE, 0.6f,
                    "SELAMAT PAGI!", "Awali harimu dengan pikiran tenang",
                    TextBadgeStyle.MINIMAL_UNDERLINE, TextAnimationType.FADE_UP,
                    OverlayFont.PLAYFAIR, TextPosition.CENTER, size = 30f, accent = 0xFF2EC4B6
                ),
                slot(
                    "Pesan 1", SlideSource.DemoDrawable("sunset"), 2.8f,
                    ColorFilterType.NORMAL, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PAN_RIGHT, TransitionType.CROSSFADE, 0.6f,
                    "KONSISTENSI ITU KUNCI", "Langkah kecil setiap hari tetap berarti",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFF80ED99
                ),
                slot(
                    "Pesan 2", SlideSource.DemoProcedural("scene_ocean_prism"), 2.6f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.PAN_UP, TransitionType.WIPE_UP, 0.5f,
                    "FOKUS PADA PROSES", "Jangan bandingkan awalmu dengan akhir orang lain",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.CINEMA_REVEAL,
                    OverlayFont.MONTSERRAT, TextPosition.CENTER, accent = 0xFF2EC4B6
                ),
                slot(
                    "Pesan 3", SlideSource.DemoProcedural("scene_coffee"), 2.6f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.CROSSFADE, 0.6f,
                    "KAMU MAMPU", "Percaya pada usaha terbaikmu hari ini",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.FADE_UP,
                    OverlayFont.PLUS_JAKARTA, TextPosition.LOWER_THIRD, TextAlignment.LEFT, accent = 0xFFFFB703
                ),
                slot(
                    "Penutup Semangat", SlideSource.DemoDrawable("mountain"), 2.8f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.5f,
                    "SEMANGAT HARI INI ✨", "Bagikan ke teman yang butuh energi pagi!",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.BOUNCE_IN,
                    OverlayFont.PLUS_JAKARTA, TextPosition.BOTTOM_CENTER, accent = 0xFF2EC4B6
                )
            )
        ),

        // 14. Kenangan Keluarga (6 warm nostalgic slots)
        TikTokTemplate(
            id = "tt_kenangan_keluarga",
            name = "Kenangan Keluarga",
            badgeTag = "Keluarga • 6 Slot",
            subtitle = "Album hangat untuk momen kebersamaan & nostalgia",
            themeId = "theme_wedding",
            musicTrackId = "music_angin_bukit",
            previewDrawableKey = "wedding",
            slots = listOf(
                slot(
                    "Sampul Album", SlideSource.DemoDrawable("wedding"), 3.2f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.BLUR_DISSOLVE, 0.7f,
                    "KENANGAN KELUARGA", "Cerita hangat yang selalu dirindukan",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.WAVE_FLOAT,
                    OverlayFont.PLAYFAIR, TextPosition.CENTER, size = 28f, accent = 0xFFF4D5C6
                ),
                slot(
                    "Momen Bersama 1", SlideSource.DemoDrawable("sunset"), 3.0f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PAN_LEFT, TransitionType.CROSSFADE, 0.6f,
                    "Tawa di Sore Hari", "Waktu terbaik adalah saat berkumpul",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.PACIFICO, TextPosition.BOTTOM_CENTER, size = 26f, accent = 0xFFE6B8A2
                ),
                slot(
                    "Momen Bersama 2", SlideSource.DemoDrawable("mountain"), 3.0f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.VIGNETTE),
                    KenBurnsType.PAN_RIGHT, TransitionType.PUSH_LEFT, 0.6f,
                    "Liburan Bersama", "Jejak langkah di tempat baru",
                    TextBadgeStyle.MINIMAL_UNDERLINE, TextAnimationType.SLIDE_RIGHT,
                    OverlayFont.PLAYFAIR, TextPosition.TOP_CENTER, accent = 0xFFFFB703
                ),
                slot(
                    "Momen Hangat", SlideSource.DemoProcedural("scene_coffee"), 2.8f,
                    ColorFilterType.VINTAGE_SEPIA, setOf(AtmosphericOverlay.FILM_GRAIN),
                    KenBurnsType.PAN_DOWN, TransitionType.FADE_BLACK, 0.6f,
                    "Cerita di Meja Makan", "Hangat, sederhana, penuh syukur",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.TYPEWRITER,
                    OverlayFont.JETBRAINS_MONO, TextPosition.BOTTOM_LEFT, TextAlignment.LEFT, 22f, accent = 0xFFD4A373
                ),
                slot(
                    "Kebahagiaan", SlideSource.DemoProcedural("scene_ocean_prism"), 2.8f,
                    ColorFilterType.PASTEL_DREAM, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.CROSSFADE, 0.6f,
                    "Selalu Saling Menjaga", "Rumah adalah tempat di mana keluarga berada",
                    TextBadgeStyle.OUTLINE_BOX, TextAnimationType.FADE_UP,
                    OverlayFont.PLAYFAIR, TextPosition.CENTER, accent = 0xFFF4D5C6
                ),
                slot(
                    "Penutup Doa", SlideSource.DemoDrawable("wedding"), 3.4f,
                    ColorFilterType.WARM_GOLDEN, setOf(AtmosphericOverlay.BOKEH, AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.7f,
                    "Terima Kasih, Keluarga ❤️", "Semoga selalu sehat & bahagia bersama",
                    TextBadgeStyle.CINEMA_BAR, TextAnimationType.CINEMA_REVEAL,
                    OverlayFont.PLAYFAIR, TextPosition.BOTTOM_CENTER, accent = 0xFFE6B8A2
                )
            )
        ),

        // 15. Promo UMKM (5 clear business promo slots)
        TikTokTemplate(
            id = "tt_promo_umkm",
            name = "Promo UMKM",
            badgeTag = "UMKM • 5 Slot",
            subtitle = "Tingkatkan penjualan usaha lokal dengan info promo jelas",
            themeId = "theme_promo_produk",
            musicTrackId = "music_kristal_es",
            previewDrawableKey = "product",
            slots = listOf(
                slot(
                    "Banner Promo", SlideSource.DemoDrawable("product"), 2.4f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.LIGHT_LEAK),
                    KenBurnsType.PULSE_DRAMATIC, TransitionType.ZOOM_IN, 0.35f,
                    "PROMO SPESIAL UMKM!", "Produk lokal kualitas juara",
                    TextBadgeStyle.BRUTAL_SHADOW, TextAnimationType.BOUNCE_IN,
                    OverlayFont.BEBAS_NEUE, TextPosition.TOP_CENTER, size = 32f, accent = 0xFFFFB703
                ),
                slot(
                    "Keunggulan 1", SlideSource.DemoProcedural("scene_coffee"), 2.4f,
                    ColorFilterType.WARM_GOLDEN, emptySet(),
                    KenBurnsType.PAN_RIGHT, TransitionType.SLIDE_LEFT, 0.35f,
                    "DIBUAT FRESH SETIAP HARI", "100% bahan pilihan tanpa pengawet",
                    TextBadgeStyle.RIBBON_TAG, TextAnimationType.SLIDE_LEFT,
                    OverlayFont.PLUS_JAKARTA, TextPosition.LOWER_THIRD, TextAlignment.LEFT, accent = 0xFFFF4D6D
                ),
                slot(
                    "Keunggulan 2", SlideSource.DemoProcedural("scene_geometric"), 2.4f,
                    ColorFilterType.VIVID_POP, emptySet(),
                    KenBurnsType.PAN_LEFT, TransitionType.WIPE_RIGHT, 0.35f,
                    "HARGA RAMAH DI KANTONG", "Paket hemat mulai Rp 20.000",
                    TextBadgeStyle.SOLID_PILL, TextAnimationType.ZOOM_POP,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 30f, accent = 0xFF2EE6D6
                ),
                slot(
                    "Testimoni / Bukti", SlideSource.DemoDrawable("sunset"), 2.4f,
                    ColorFilterType.NORMAL, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_OUT_SLOW, TransitionType.PUSH_LEFT, 0.35f,
                    "RATUSAN PELANGGAN PUAS", "Bisa kirim ke seluruh kota!",
                    TextBadgeStyle.GLASS_BLUR, TextAnimationType.FADE_UP,
                    OverlayFont.MONTSERRAT, TextPosition.BOTTOM_CENTER, accent = 0xFFFFB703
                ),
                slot(
                    "Cara Order", SlideSource.DemoProcedural("scene_celebration"), 2.8f,
                    ColorFilterType.VIVID_POP, setOf(AtmosphericOverlay.BOKEH),
                    KenBurnsType.ZOOM_IN_SLOW, TransitionType.CROSSFADE, 0.45f,
                    "PESAN SEKARANG!", "Klik bio atau DM kami untuk order",
                    TextBadgeStyle.GRADIENT_POP, TextAnimationType.BOUNCE_IN,
                    OverlayFont.BEBAS_NEUE, TextPosition.CENTER, size = 32f, accent = 0xFFFF4D6D
                )
            )
        )
    )
}
