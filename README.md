# KlipSlide

**Editor template video pendek 9:16 & pembuat slideshow Android 100% offline tanpa server.**

KlipSlide membantu kreator menyusun video slideshow 9:16, 1:1, maupun 16:9 langsung di perangkat Android—mulai dari memilih template slot siap pakai, memotong dan mengatur komposisi media, menambahkan teks hook beranimasi, sinkronisasi beat musik, efek atmosferik & transisi cepat, hingga ekspor video MP4 720p/1080p secara lokal tanpa mengunggah data ke server mana pun.

---

## Fitur Utama

- **15 Template Slot Video Pendek 9:16 & 20 Template Klasik:** Struktur slot otomatis lengkap dengan durasi, filter, overlay, teks, transisi, dan preset musik (*POV/Storytime*, *Photo Dump*, *Before/After*, *Katalog Produk*, *Travel Aesthetic*, dan lainnya).
- **Editor Bebas Potong & Atur Slot:** Ganti foto/video lokal langsung dari penyimpanan perangkat, atur *crop/pan/zoom* manual per slot, ubah durasi (0,5–10 detik), duplikat/geser urutan slot, serta fitur **Kunci Gaya** agar slot tidak berubah saat berganti tema.
- **Teks Hook & Caption Instan:** Tap 1 kali teks di pratinjau untuk langsung edit, pilih preset font (*Bold Condensed*, *Clean Sans*, *Handwriting*, *Typewriter*), ukuran, warna, outline/stroke tebal, shadow, background pill, panduan area aman video, dan 10 animasi masuk/keluar (*Pop*, *Slam / Zoom*, *Slide*, *Glitch / Shake*, *Typewriter*, dll.).
- **Musik & Sinkronisasi Beat/Tempo:** Gunakan 10 musik demo synth *built-in* atau unggah file audio lokal (MP3/WAV/M4A). Rekam ketukan dengan tombol **Tap Beat**, lihat penanda beat di timeline, potong durasi slot otomatis dengan **Auto-Split Beat**, atau ulangi dengan **Hapus Beat**.
- **20 Tema Visual, Efek & Filter:** 10 filter warna per slot atau semua slot, 4 overlay atmosferik (*Vignette*, *Film Grain*, *Light Leak*, *Bokeh*), serta 10 gerakan *Ken Burns*.
- **20 Transisi Cepat:** Termasuk *Flash Putih*, *Flash Hitam*, *Zoom Punch*, *Slide*, *Wipe*, dan *Blur Dissolve* yang dapat diterapkan per slot maupun ke semua slot.
- **Stiker & Badge Video:** Tambahkan stiker dan badge tag yang posisinya bisa disesuaikan.
- **Ekspor MP4 100% Lokal (720p / 1080p, 30 FPS):** Render video beserta audio langsung di perangkat tanpa backend, API eksternal, atau penyimpanan awan.

---

## Privasi & Keamanan Kode

- Seluruh draf proyek, profil lokal, dan pengaturan tersimpan secara lokal di perangkat (`LocalDraftStorage`).
- **Tidak ada API key, token rahasia, database eksternal, ataupun data pribadi pengguna** di dalam repositori ini.

---

## Cara Menjalankan Aplikasi

### 1. Melalui Android Studio
1. Klon atau unduh repositori ini.
2. Buka folder root proyek menggunakan **Android Studio** (JDK 11+ dan Android SDK terpasang).
3. Tunggu Gradle selesai menyinkronkan dependensi.
4. Sambungkan perangkat Android (API 24+) dengan USB Debugging aktif atau jalankan Android Emulator.
5. Klik **Run** (`Shift + F10`) untuk memasang dan membuka aplikasi **KlipSlide**.

### 2. Melalui Terminal (ADB)
```bash
./gradlew installDebug
```

---

## Cara Build & Uji Lokal

Pastikan Anda berada di direktori root proyek:

```bash
# Build APK Debug
./gradlew assembleDebug

# Build APK Release (memerlukan konfigurasi keystore via env KEYSTORE_PATH, STORE_PASSWORD, KEY_PASSWORD)
./gradlew assembleRelease

# Menjalankan Unit Test & Robolectric Test
./gradlew :app:testDebugUnitTest
```

### Kebutuhan Sistem Minimum
- **Min SDK:** Android 7.0 (API 24)
- **Target / Compile SDK:** API 37
- **Bahasa & UI:** Kotlin, Jetpack Compose (Material 3)
- **JDK:** Java 11
