# Football Clip Editor

Aplikasi Android sederhana untuk memotong (trim) klip 1-2 menit dari
rekaman latihan atau pertandingan sepak bola. Dibangun tanpa Android
Studio, dibuild otomatis lewat GitHub Actions.

## Cara pakai (tanpa Android Studio)

1. Buat repo baru di GitHub, lalu push seluruh folder ini ke repo tersebut:

   ```bash
   cd FootballClipEditor
   git init
   git add .
   git commit -m "Init: Football Clip Editor MVP"
   git branch -M main
   git remote add origin https://github.com/USERNAME/NAMA-REPO.git
   git push -u origin main
   ```

2. Buka tab **Actions** di repo GitHub kamu. Workflow "Build APK" akan
   otomatis jalan setiap kali push ke branch `main`.

3. Setelah selesai (biasanya 2-4 menit), buka hasil run tersebut lalu
   scroll ke bagian **Artifacts** → download `football-clip-editor-debug`.
   File itu berisi `app-debug.apk`.

4. Pindahkan APK ke HP Android (lewat Google Drive/USB/dsb), lalu install
   manual (aktifkan "Install dari sumber tidak dikenal" jika diminta).

## Struktur fitur saat ini (MVP)

- Pilih video dari galeri (`ActivityResultContracts.GetContent`)
- Input titik mulai & selesai (detik) untuk memotong
- Export hasil potongan lewat `androidx.media3:media3-transformer`,
  disimpan di penyimpanan internal aplikasi

Logic pemotongan ada di `TrimEngine.kt`, UI di `MainActivity.kt`.

## Rencana pengembangan lanjutan

- **Gabung klip**: satukan beberapa `EditedMediaItem` dalam satu
  `EditedMediaItemSequence` untuk highlight reel.
- **Slow-motion**: terapkan efek kecepatan lewat Media3 Effects.
- **Overlay teks** (skor, nama pemain, menit ke-): pakai `OverlayEffect`.
- **Preview video** sebelum potong: tambahkan `ExoPlayer`/`PlayerView`.
- **Simpan ke Galeri publik**: gunakan `MediaStore` API, bukan hanya
  penyimpanan internal app.

## Rilis ke Play Store (langkah berikutnya)

Untuk publish, kamu nanti perlu:
1. Buat *keystore* untuk signing (`keytool -genkeypair ...`)
2. Simpan keystore sebagai GitHub Secret, tambahkan job `assembleRelease`
   dengan konfigurasi signing di `app/build.gradle.kts`
3. Daftar akun Google Play Console (biaya pendaftaran sekali bayar)
4. Siapkan ikon, screenshot, deskripsi, dan privacy policy (wajib karena
   app mengakses video dari galeri)

Beri tahu saya kalau kamu sudah siap ke tahap ini — saya bisa bantu
siapkan signing config dan workflow release-nya.
