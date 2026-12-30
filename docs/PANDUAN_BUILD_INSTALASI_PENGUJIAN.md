# Panduan Build, Instalasi, dan Pengujian — LK21 Android TV

## 1. Struktur Source Code Utama

- `app/src/main/java/com/example/lk21tv/MainActivity.kt` — Activity utama landscape 16:9, penanganan tombol remote TV (D-Pad, OK/Enter, Back, Menu, Play/Pause, Rewind, Fast Forward, Volume), siklus hidup aplikasi, dan UI Compose TV.
- `app/src/main/java/com/example/lk21tv/TvWebViewClient.kt` — Pembatasan domain (`lk21official.cc`), wajib HTTPS, pemblokiran skema URL berbahaya, validasi ketat sertifikat SSL (`handler.cancel()`), dan penanganan error jaringan/HTTP.
- `app/src/main/java/com/example/lk21tv/TvWebChromeClient.kt` — Pemutaran video HTML5 fullscreen, pemblokiran popup tidak dipercaya, serta penolakan permission perangkat yang tidak diperlukan.
- `app/src/main/java/com/example/lk21tv/VideoFullscreenManager.kt` — Pengelolaan tampilan layar penuh video, mode immersive, `FLAG_KEEP_SCREEN_ON`, kontrol playback remote TV, serta penyimpanan/pemulihan posisi tontonan (*resume playback*).
- `app/src/main/java/com/example/lk21tv/AppSettings.kt` — Pengaturan lokal berbasis DataStore Preferences (kualitas koneksi, mode cache, layar penuh, buka otomatis website, dan hapus data sesi).
- `app/src/main/java/com/example/lk21tv/TvNetworkMonitor.kt` — Pemantau konektivitas internet real-time melalui `ConnectivityManager`.
- `app/src/main/java/com/example/lk21tv/TvComponents.kt` — Komponen TV Dark Mode (menu sidebar 7 item, tombol fokus kontras, OSD volume/media, dan dialog konfirmasi).
- `app/src/main/java/com/example/lk21tv/TvScreens.kt` — Layar Beranda TV, Pengaturan, Informasi Aplikasi & Panduan Remote, Error/Offline, dan Overlay Kontrol Fullscreen Video.
- `app/src/main/java/com/example/lk21tv/TvWebViewHost.kt` — Konfigurasi WebView aman (tanpa akses file lokal, mixed content diblokir, debugging dimatikan saat Release).
- `app/src/main/res/xml/network_security_config.xml` — Kebijakan keamanan jaringan HTTPS wajib (`cleartextTrafficPermitted="false"`).
- `app/src/main/res/drawable-xhdpi/tv_banner.png` — Banner Android TV Launcher (`320x180`).

## 2. Panduan Build APK (Android Studio / Gradle)

### A. Build APK Debug
Jalankan di terminal root proyek:
```bash
./gradlew :app:assembleDebug
```
Hasil APK Debug:
`app/build/outputs/apk/debug/app-debug.apk`

### B. Build APK Release
1. Di Android Studio, buka **Build → Generate Signed Bundle / APK...** lalu pilih **APK**.
2. Pilih keystore produksi milik Anda (jangan pernah menyimpan keystore atau password di repository Git).
3. Pilih varian **release** dan aktifkan tanda tangan V1 & V2.
4. Alternatif CLI dengan environment variable keystore:
   ```bash
   export KEYSTORE_PATH="/path/to/upload-key.jks"
   export STORE_PASSWORD="your_store_password"
   export KEY_PASSWORD="your_key_password"
   ./gradlew :app:assembleRelease
   ```
Hasil APK Release:
`app/build/outputs/apk/release/app-release.apk`

Catatan keamanan Release: `WebView.setWebContentsDebuggingEnabled(BuildConfig.DEBUG)` otomatis **nonaktif** pada build Release.

## 3. Panduan Instalasi ke Android TV / Google TV / TV Box

### Melalui Flashdisk USB & File Manager TV
1. Salin file `app-debug.apk` atau `app-release.apk` ke flashdisk USB (format FAT32 atau exFAT).
2. Tancapkan flashdisk ke port USB pada Android TV, Google TV, atau TV Box (seperti Mi Box).
3. Pada TV, aktifkan izin **Instal dari sumber tidak dikenal** untuk aplikasi File Manager:
   - **Settings → Apps → Special app access → Install unknown apps** → pilih aplikasi File Manager (misalnya FX File Explorer / X-plore / File Commander) → **Allow**.
4. Buka File Manager di TV, akses drive USB, lalu pilih file APK.
5. Tekan **Install**, tunggu hingga selesai, lalu buka **LK21 Android TV** dari launcher Android TV (ikon banner 16:9 akan muncul otomatis berkat `CATEGORY_LEANBACK_LAUNCHER`).

## 4. Dokumentasi Checklist Pengujian Android TV

| No | Skenario Uji | Ekspektasi |
|----|--------------|------------|
| 1 | Instalasi APK Debug & Release | Berhasil diinstal pada Android 7.0+ (API 24+) tanpa meminta izin kamera/lokasi/penyimpanan |
| 2 | Tampilan Launcher TV | Banner 16:9 dan ikon adaptif tampil tajam di Android TV / Google TV |
| 3 | Beranda & Buka Website | Layar penuh 16:9 Dark Mode tampil, menekan OK pada **Buka Website** memuat `https://tv14.lk21official.cc/` |
| 4 | Navigasi Remote (D-Pad) | Fokus berwarna emas kontras (`#FFB703`) berpindah mulus antar tombol, sidebar 7 menu, dan elemen web |
| 5 | Tombol Menu | Membuka / menutup sidebar 7 menu (Beranda, Muat Ulang, Kembali, Beranda Website, Pengaturan, Informasi Aplikasi, Keluar) |
| 6 | Pemutaran Video HTML5 & Fullscreen | Video diputar layar penuh, layar TV tidak redup/mati, dan posisi terakhir disimpan |
| 7 | Kontrol Media Remote | Play/Pause, Rewind (-10 dtk), Fast Forward (+10 dtk), dan Volume +/- memunculkan OSD jelas |
| 8 | Tombol Back | Keluar fullscreen → kembali halaman sebelumnya → buka menu sidebar → dialog konfirmasi keluar |
| 9 | Koneksi Terputus / Offline | Menampilkan layar error ramah dengan tombol **Muat Ulang** dan **Kembali ke Beranda** |
| 10 | Validasi SSL & Domain | Sertifikat SSL tidak valid langsung ditolak; skema berbahaya (`javascript:`, `file:`, `intent:`) diblokir |
| 11 | Hapus Data Sesi | Cookies, cache, riwayat, dan posisi tontonan terhapus setelah konfirmasi pengguna |
| 12 | Resolusi & Stabilitas | Responsif pada HD (720p), Full HD (1080p), dan 4K (2160p) tanpa force close atau kebocoran memori WebView |
