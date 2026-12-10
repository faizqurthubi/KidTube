# KidTube — Video Player Offline Bergaya TikTok untuk Anak

Saya membuat KidTube untuk anak saya: pemutar video offline dengan
tampilan seperti TikTok, tapi tanpa internet, tanpa iklan, tanpa
analytics, dan tanpa link keluar. Anak tinggal swipe, videonya
berputar — semua video berasal dari file yang saya siapkan sendiri.

**[Download APK v1.0](https://github.com/faizqurthubi/KidTube/releases/tag/v1.0)**
— APK debug, siap sideload. Lihat [Releases](https://github.com/faizqurthubi/KidTube/releases)
untuk versi terbaru.

---

## Kenapa saya buat ini

Aplikasi video anak yang umum beredar hampir selalu butuh internet,
penuh iklan, dan mengumpulkan data. Saya mau yang sebaliknya: sebuah
pemutar yang **hanya memutar video lokal**, tidak menghubungi server
mana pun, dan tidak bisa membawa anak ke konten lain. Jadi saya
menulisnya sendiri.

- **Tanpa permission apa pun** — tidak ada `INTERNET` di manifest,
  tidak ada akses kontak, lokasi, atau mikrofon.
- **Tanpa iklan, tanpa analytics, tanpa pelacakan.**
- **Tanpa input teks dan tanpa link keluar** — tidak ada kolom
  komentar, tidak ada tombol share ke aplikasi lain.
- **Layar selalu menyala** selama video diputar, fullscreen immersive,
  tanpa tab atau menu yang bisa ditekan anak secara tidak sengaja.

---

## Fitur

- Satu layar fullscreen, swipe atas/bawah seperti TikTok, autoplay + looping
- Video di-shuffle per ronde; video pertama ronde baru tidak sama dengan
  video terakhir ronde sebelumnya; pager infinite (10.000 halaman)
- Tap = pause/play dengan ikon pop; double-tap = like dengan ledakan hati
- Kolom kanan ala TikTok: avatar, like, komentar (emoji saja), simpan,
  share (animasi saja, tidak keluar app), piringan berputar
- Nama video + caption di bawah, progress bar tipis yang bisa di-scrub
- Like/bookmark tersimpan di perangkat (DataStore); komentar berupa
  bottom sheet emoji — tanpa teks
- Tombol besar (≥64dp) dengan animasi spring + haptic, confetti,
  dan transisi scale+fade antar video
- Satu ExoPlayer dipakai ulang dengan prefetch video berikutnya;
  video korup otomatis dilewati; video pause saat app ke background
- Scan video setiap kali app dibuka, jadi video baru langsung muncul

---

## Cara memasukkan video

Video yang didukung: **.mp4, .mkv, .webm, .3gp**.

### Cara 1 — Pilih folder dari dalam app (paling mudah)

1. Buka KidTube. Kalau folder masih kosong, muncul layar **"Belum Ada Video!"**.
2. Tap **📁 Pilih Folder Video** → pilih folder berisi video di HP
   (mis. folder `Download/Video Anak`) → tap **Izinkan / Allow**.
3. Folder tersimpan permanen. Video langsung muncul dan di-scan ulang
   setiap kali app dibuka.

### Cara 2 — Copy manual ke folder app

Copy file video ke:

```
Android/data/com.faiz.kidtube/files/Movies/
```

(Jalur lengkap: `Internal storage/Android/data/com.faiz.kidtube/files/Movies/`.)
Folder ini dibuat otomatis saat app pertama kali dibuka.

> Catatan: folder Cara 2 ikut terhapus kalau app di-uninstall.
> Supaya video awet, pakai Cara 1.

### Kalau video tidak muncul

- Pastikan ekstensinya salah satu dari empat di atas.
- Pastikan file tidak korup (coba putar dulu di pemutar lain).
- Tap **🔄 Cek Lagi** di layar kosong, atau tutup-buka app.
- Kalau folder Cara 1 dipindah/dihapus, pilih ulang foldernya.

---

## Build dari source

### Android Studio (paling mudah)

1. Buka Android Studio (Hedgehog ke atas) → **Open** → pilih folder project ini.
2. Biarkan Gradle sync selesai (butuh internet **sekali** untuk download
   dependency — APK hasil build-nya sendiri tetap offline).
3. Colok HP Android (USB debugging ON) atau buat emulator.
4. Klik **Run ▶** (atau `Shift+F10`).

### Command line

```bash
chmod +x gradlew            # pertama kali, di Linux/macOS
./gradlew assembleDebug
# Hasil: app/build/outputs/apk/debug/app-debug.apk
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

**Syarat build:** JDK 17, Android SDK Platform 34 + Build-Tools.
Setiap push ke `main` menjalankan build debug otomatis via
GitHub Actions, dan setiap tag `v*` menerbitkan Release dengan APK-nya.

---

## Teknologi

- **Kotlin 2.0.20, Jetpack Compose (BOM 2024.09.00), Material3**
- **Media3 ExoPlayer 1.4.1** — pemutar video lokal
- **VerticalPager** — swipe vertikal ala TikTok
- **DataStore Preferences** — like, bookmark, dan folder pilihan
- **minSdk 24, targetSdk 34, compileSdk 34**

### Struktur project

```
KidTube/
├── settings.gradle.kts
├── build.gradle.kts                 # AGP 8.5.2, Kotlin 2.0.20
├── gradle/wrapper/                  # Gradle 8.7
├── .github/workflows/               # build debug + release APK
└── app/
    ├── build.gradle.kts             # Compose BOM, Media3, DataStore
    └── src/main/
        ├── AndroidManifest.xml      # tanpa permission, portrait, singleTop
        ├── java/com/faiz/kidtube/
        │   ├── MainActivity.kt      # fullscreen immersive + layar menyala
        │   ├── data/
        │   │   ├── VideoItem.kt         # model video
        │   │   ├── VideoRepository.kt   # scan folder default + SAF
        │   │   ├── LikesStore.kt        # DataStore: like, bookmark, reaksi
        │   │   └── PlaylistManager.kt   # shuffle per ronde + pager infinite
        │   ├── player/
        │   │   └── PlayerHolder.kt      # 1 ExoPlayer reuse, loop, prefetch
        │   └── ui/
        │       ├── KidTubeViewModel.kt  # scan tiap buka app
        │       ├── PlayerScreen.kt      # VerticalPager + PlayerView
        │       ├── VideoPage.kt         # tap/double-tap, nama + caption
        │       ├── RightActions.kt      # avatar, like, komentar, simpan, share
        │       ├── EmojiSheet.kt        # bottom sheet reaksi emoji
        │       ├── EmptyStateScreen.kt  # layar kosong + petunjuk orang tua
        │       ├── components/          # BouncyButton, Effects, ScrubBar
        │       └── theme/Theme.kt       # warna cerah, font besar & tebal
        └── res/                         # ikon launcher (vector)
```

### Cara kerja intinya

| Bagian | Cara kerja |
|---|---|
| Pager infinite | `pageCount = 10_000`, `initialPage` = tengah yang selaras awal ronde. `globalIndex -> ronde = index / size`, `offset = index % size`. |
| Shuffle ronde | `PlaylistManager.round(n)` di-cache. Ronde baru diacak ulang; kalau video pertama ronde baru == video terakhir ronde lama, posisi 0 ditukar dengan posisi 1. |
| Player | **1 ExoPlayer** dipakai ulang (`PlayerHolder`). Playlist 2 item `[current, next]` supaya next ter-prefetch. `REPEAT_MODE_ONE` = looping. File korup -> skip ke video berikut. |
| Play/pause | `detectTapGestures(onTap)` di halaman aktif; ikon pop scale+fade. |
| Like | `onDoubleTap` -> hati di titik sentuh + confetti + tersimpan di DataStore. |
| Background | `LifecycleEventObserver`: `ON_PAUSE` -> pause, `ON_RESUME` -> resume (kecuali user sengaja pause). |
| Progress | Poll `currentPosition/duration` tiap 200ms; drag horizontal di `ScrubBar` -> `seekToFraction`. |
