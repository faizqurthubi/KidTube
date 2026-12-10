# KidTube — Video Player Offline Bergaya TikTok untuk Anak

Satu layar, fullscreen, tanpa internet, tanpa iklan, tanpa analytics,
tanpa link keluar. Swipe atas/bawah seperti TikTok, video di-shuffle,
tap = pause/play, double-tap = like dengan ledakan hati.

- **Stack:** Kotlin 2.0.20, Jetpack Compose (BOM 2024.09.00), Material3,
  Media3 ExoPlayer 1.4.1, VerticalPager, DataStore Preferences
- **minSdk 24, targetSdk 34, compileSdk 34**
- **Permission: TIDAK ADA** — tidak ada `INTERNET` di manifest.
  Video dibaca dari folder khusus app + folder SAF pilihan orang tua.

---

## 1. Struktur project

```
KidTube/
├── settings.gradle.kts
├── build.gradle.kts                 # AGP 8.5.2, Kotlin 2.0.20
├── gradle.properties
├── gradle/wrapper/gradle-wrapper.properties   # Gradle 8.7
├── README.md
├── .github/workflows/           # DITAMBAH TERPISAH — lihat catatan di bawah
└── app/
    ├── build.gradle.kts             # Compose BOM, Media3, DataStore
    ├── proguard-rules.pro
    └── src/main/
        ├── AndroidManifest.xml      # tanpa permission, portrait, singleTop
        ├── java/com/faiz/kidtube/
        │   ├── MainActivity.kt      # fullscreen immersive + FLAG_KEEP_SCREEN_ON
        │   ├── data/
        │   │   ├── VideoItem.kt         # model video (id = URI, nama, caption)
        │   │   ├── VideoRepository.kt   # scan folder default + SAF (mp4/mkv/webm/3gp)
        │   │   ├── LikesStore.kt        # DataStore: like, bookmark, reaksi, URI SAF
        │   │   └── PlaylistManager.kt   # shuffle per ronde + pager infinite
        │   ├── player/
        │   │   └── PlayerHolder.kt      # 1 ExoPlayer reuse, loop, prefetch next, skip korup
        │   └── ui/
        │       ├── KidTubeViewModel.kt  # scan tiap buka app, state like/bookmark
        │       ├── PlayerScreen.kt      # VerticalPager infinite + PlayerView + lifecycle
        │       ├── VideoPage.kt         # overlay: tap/double-tap, kanan, nama+caption
        │       ├── RightActions.kt      # avatar+, like, komentar, simpan, share, piringan
        │       ├── EmojiSheet.kt        # bottom sheet reaksi emoji (tanpa teks)
        │       ├── EmptyStateScreen.kt  # layar kosong ramah anak + petunjuk ortu
        │       ├── components/
        │       │   ├── BouncyButton.kt  # tombol 64dp, spring bouncy + haptic
        │       │   ├── Effects.kt       # PlayPausePop, HeartBurst, Confetti
        │       │   └── ScrubBar.kt      # progress tipis, bisa di-scrub (28dp sentuh)
        │       └── theme/Theme.kt       # warna cerah, font besar & tebal
        └── res/
            ├── values/themes.xml
            ├── drawable/ic_launcher*.xml
            └── mipmap-anydpi-v26/ic_launcher*.xml   # adaptive icon
```

### Cara kerja intinya (biar gampang dirawat)

| Bagian | Cara kerja |
|---|---|
| Pager infinite | `pageCount = 10_000`, `initialPage` = tengah yang selaras awal ronde. `globalIndex -> ronde = index / size`, `offset = index % size`. Tidak ada ujung. |
| Shuffle ronde | `PlaylistManager.round(n)` di-cache. Ronde baru diacak ulang; kalau video pertama ronde baru == video terakhir ronde lama, posisi 0 ditukar dengan posisi 1. |
| Player | **1 ExoPlayer** dipakai ulang (`PlayerHolder`). Playlist 2 item `[current, next]` supaya next ter-prefetch. `REPEAT_MODE_ONE` = looping. `onPlayerError` -> skip ke video berikut. |
| Play/pause | `detectTapGestures(onTap)` di halaman aktif; ikon pop scale+fade 110dp. |
| Like | `onDoubleTap` -> hati di titik sentuh + confetti + `setLiked(true)`. Tombol hati juga memicu confetti. Tersimpan di DataStore. |
| Background | `LifecycleEventObserver`: `ON_PAUSE` -> pause, `ON_RESUME` -> resume (kecuali user sengaja pause). |
| Progress | Poll `currentPosition/duration` tiap 200ms; drag horizontal di `ScrubBar` -> `seekToFraction`. |

---

## 2. Build APK debug

### Cara A — Android Studio (paling mudah)

1. Buka Android Studio (Hedgehog ke atas) → **Open** → pilih folder `KidTube/`.
2. Biarkan Gradle sync selesai (butuh internet **sekali** untuk download
   dependency — APK hasil build-nya sendiri tetap offline).
3. Colok HP Android (USB debugging ON) atau buat emulator.
4. Klik **Run ▶** (atau `Shift+F10`). APK debug langsung terinstal.

### Cara B — Command line

```bash
cd KidTube
# Pertama kali: beri izin eksekusi wrapper (di Linux/macOS)
chmod +x gradlew

# Build APK debug
./gradlew assembleDebug

# Hasilnya:
# app/build/outputs/apk/debug/app-debug.apk
```

Instal ke HP yang tercolok:

```bash
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

### Syarat build

- JDK 17 (yang dibundel Android Studio sudah cukup).
- Android SDK Platform 34 + Build-Tools terinstal lewat SDK Manager.
- Kalau Gradle gagal download dependency, cek koneksi sekali itu saja;
  setelah dependency ter-cache, build berikutnya bisa offline
  (`./gradlew --offline assembleDebug`).

---

## 3. Cara copy video ke folder

### Cara 1 — Dari dalam app (paling mudah, untuk orang tua)

1. Buka KidTube. Kalau folder kosong, muncul layar **"Belum Ada Video!"**.
2. Tap **📁 Pilih Folder Video** → pilih folder berisi video di HP
   (mis. folder `Download/Video Anak`) → tap **Izinkan / Allow**.
3. Folder tersimpan permanen (persistable URI). Video langsung muncul,
   tiap buka app di-scan ulang otomatis.

### Cara 2 — Copy manual ke folder khusus app

1. Colok HP ke laptop, atau pakai file manager di HP.
2. Copy file video ke folder ini (buat kalau belum ada):

```
Android/data/com.faiz.kidtube/files/Movies/
```

   Jalur lengkap di penyimpanan internal HP:
   `Internal storage/Android/data/com.faiz.kidtube/files/Movies/`
3. Format yang didukung: **.mp4, .mkv, .webm, .3gp**.
4. Buka / buka-ulang KidTube → video langsung ter-scan.

> Catatan: folder di Cara 2 ikut terhapus kalau app di-uninstall.
> Kalau video mau awet, pakai Cara 1 (folder di luar folder app).

### Kalau video tidak muncul

- Pastikan ekstensi salah satu dari 4 di atas (huruf besar/kecil tidak masalah).
- Pastikan file tidak korup: coba putar dulu di pemutar lain.
- Tap **🔄 Cek Lagi** di layar kosong, atau tutup-buka app (scan tiap buka).
- Kalau pakai Cara 1 dan folder dipindah/dihapus, pilih ulang foldernya.

---

## 4. Daftar aset yang perlu disiapkan

**Tidak ada aset wajib.** Semua visual sudah dibuat di kode:

| Aset | Status |
|---|---|
| Ikon launcher | ✅ Sudah ada (vector: ungu + tombol play pink) |
| Avatar | ✅ Huruf pertama nama video di lingkaran ungu |
| Emoji reaksi | ✅ Emoji sistem (😍🥰😂🤩⭐🎈🦄…) — tanpa file gambar |
| Musik / suara | ❌ Tidak ada — suara berasal dari video itu sendiri |
| Video | ⚠️ **Satu-satunya yang perlu disiapkan: file video anak** (.mp4/.mkv/.webm/.3gp, lihat §3) |

Opsional, kalau mau lebih cantik nanti (bukan blocker):
- Foto avatar anak sebagai gambar (saat ini huruf, bukan foto — sengaja,
  supaya tidak ada file foto yang perlu dikelola).
- Nada / jingle — tidak dibutuhkan, video sudah bersuara.

---

## 5. Checklist fitur vs permintaan

- [x] Satu layar, fullscreen immersive, layar menyala, tanpa tab/menu
- [x] Folder default `getExternalFilesDir(Movies)` dibuat otomatis
- [x] Pilih folder via SAF `ACTION_OPEN_DOCUMENT_TREE`, persistable URI
- [x] Scan mp4/mkv/webm/3gp setiap app dibuka; empty state ramah anak
- [x] Swipe atas = berikutnya, bawah = sebelumnya; autoplay + looping
- [x] Shuffle per ronde, pertama ronde baru ≠ terakhir ronde lama, pager infinite
- [x] Tap = pause/play + ikon pop; double-tap = like + hati di titik sentuh
- [x] Kolom kanan: avatar+, like, komentar, simpan, share, piringan berputar
- [x] Nama video + caption bawah, progress bar tipis bisa di-scrub
- [x] Like/bookmark di DataStore; komentar = bottom sheet emoji; share = animasi saja
- [x] Tanpa input teks, tanpa Intent keluar, tanpa INTERNET/analytics/iklan
- [x] Tombol bouncy spring + haptic, sentuh ≥64dp, confetti, scale+fade antar video
- [x] 1 ExoPlayer (+ prefetch next), pause di background, skip file korup

## 6. Catatan soal workflow GitHub Actions (penting)

Push kode ke `faizqurthubi/KidTube` sudah berhasil (10 Des 2026, commit
`642fda1`). Tapi file `.github/workflows/*.yml` **belum ada di repo**,
karena GitHub menolak PAT untuk membuat file workflow
(`refusing to allow a Personal Access Token to create or update workflow
... without 'workflow' scope`, dan via API: `403 Resource not accessible
by personal access token`). Ini aturan GitHub, bukan salah kode.

Supaya release APK otomatis jalan, tambahkan 2 file ini lewat web GitHub
(pakai akun Bapak, 2 menit, dari HP juga bisa):
1. Buka https://github.com/faizqurthubi/KidTube/new/main
2. Di kolom nama file ketik `.github/workflows/build.yml`,
   paste isi file `build.yml` (ada di zip project, folder `.github/workflows/`),
   lalu Commit.
3. Ulangi untuk `.github/workflows/release.yml`.
4. Kabari Ezra — Ezra lalu push tag `v1.0`, Actions build APK debug,
   dan Release v1.0 terbit otomatis dengan APK-nya.

Alternatif: buatkan classic PAT baru dengan scope `workflow`
(ditambah `repo`), taruh di Drive seperti biasa — Ezra yang push
kedua file workflow + tag-nya.

## 7. Catatan verifikasi (jujur)

- Struktur, keseimbangan kurung semua file Kotlin, dan validitas semua
  file XML sudah dicek di mesin ini.
- **Full build Gradle belum dijalankan di mesin ini** karena VM ini tidak
  punya Android SDK / Android Studio — build pertama harus dijalankan di
  Android Studio atau mesin dengan SDK 34 (lihat §2). Dua risiko compile
  yang sempat ditemukan sudah diperbaiki sebelum diserahkan:
  1. `kotlinCompilerExtensionVersion` manual dihapus (plugin Compose 2.0.20
     sudah membawa compiler yang cocok).
  2. Ikon launcher legacy ditambahkan untuk API 24–25 (adaptive icon
     saja tidak cukup di bawah API 26).
- Kalau build gagal di dependency (mis. Media3 1.4.1 belum ter-cache),
  error-nya akan menyebut versi persisnya — kirim pesan error itu dan
  saya perbaiki versinya.
