# News Story

Aplikasi Android sederhana untuk mencari dan membaca berita dari [NewsAPI](https://newsapi.org/).

## Menjalankan aplikasi

1. Buka proyek di Android Studio dengan SDK 37 dan JDK bawaan Studio.
2. Tambahkan `NEWS_API_KEY=isi_dengan_key_sendiri` di `local.properties` pada root proyek, atau gunakan environment variable `NEWS_API_KEY`.
3. Sync Gradle dan jalankan modul app pada Android 7.0 atau lebih baru.

API key dikirim melalui header X-Api-Key. Nilai BuildConfig bisa diekstrak dari APK. Untuk distribusi publik gunakan backend sebagai perantara.

## Alur

Pilih kategori, cari nama penerbit, lalu pilih artikel untuk membuka situsnya di WebView. Contoh untuk dicoba adalah General → BBC News. Isi berita bergantung pada ketersediaan dan kuota akun.

- [Sources](https://newsapi.org/docs/endpoints/sources) memberikan daftar per kategori. Pencarian nama dilakukan pada seluruh hasil dan daftar ditampilkan 10 sumber per halaman.
- [Everything](https://newsapi.org/docs/endpoints/everything) menerima ID sumber dan kata kunci. Setiap permintaan memuat maksimal 20 artikel terbaru. Mengetik ulang membatalkan permintaan sebelumnya.
- WebView hanya membuka HTTPS. Halaman yang membutuhkan JavaScript atau langganan mungkin tidak tampil lengkap.

## Struktur

- `domain` berisi model, kontrak repository dan logika pencarian sumber.
- `data` menangani Retrofit, konversi respons dan validasi artikel.
- `di` menyediakan repository melalui AppContainer. Dependensi ViewModel diberikan melalui konstruktor.
- `viewmodel` mengelola StateFlow, pencarian, nomor halaman dan percobaan ulang.
- `ui` menampilkan state menggunakan Jetpack Compose dan Material 3.

## Pengujian di Windows

```powershell
.\gradlew.bat testDebugUnitTest assembleDebug
.\gradlew.bat connectedDebugAndroidTest
```

Perintah kedua memerlukan emulator atau perangkat yang terhubung. Tes menggunakan data lokal agar tidak bergantung pada kuota NewsAPI.
