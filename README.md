# Readoir — Personal Digital Library & Reading Tracker (Android)
**Readoir** adalah aplikasi mobile Android berbasis **Jetpack Compose** yang dirancang untuk membantu pengguna mengelola koleksi buku pribadi, mengklasifikasikan buku berdasarkan kategori, mencatat sesi aktivitas membaca (*Reading Tracker*), menulis jurnal & kutipan beserta lampiran lokal (*Reading Journal*), memberikan penilaian & ulasan (*Rating & Review*), serta memantau statistik kebiasaan membaca (*Reading Statistics*).

---

## 1. Arsitektur & Teknologi
- **Bahasa**: Kotlin
- **UI Framework**: Jetpack Compose (Material Design 3)
- **Arsitektur**: MVVM (*Model-View-ViewModel*) dengan `ContainerApp` & `PenyediaViewModel`
- **Navigasi**: Navigation Compose
- **Networking & Serialization**: Retrofit, OkHttp, `kotlinx-serialization-json`
- **Image Loading**: Coil Compose
- **Local File Storage**: App-specific Internal Storage (`filesDir`) untuk lampiran jurnal
- **Backend API**: [`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir) (Node.js, Express.js, PostgreSQL Cloud)

---

## 2. Daftar Fitur Utama (Sesuai SRS)
1. **Authentication**: Registrasi akun, login, auto-refresh token (JWT Access & Refresh Token), serta logout.
2. **Digital Library (CRUDS)**: Kelola koleksi buku pribadi secara manual maupun pencarian otomatis via Google Books API, filter status (`Want to Read`, `Currently Reading`, `Completed`, `DNF`), dan pencarian buku.
3. **Category Management (CRUDS)**: Kelola kategori/genre personal dan relasi *Many-to-Many* antar buku dan kategori.
4. **Reading Tracker (CRUDS)**: Catat riwayat sesi membaca (tanggal, halaman awal–akhir, durasi) dengan pembaruan progres & status baca otomatis.
5. **Reading Journal (CRUDS + Local Storage)**: Catatan refleksi, kutipan, nomor halaman, serta simpan/baca lampiran file/gambar dari penyimpanan lokal perangkat.
6. **Rating & Review (CRUDS)**: Penilaian skor 1–10 dan ulasan pribadi per buku (*One-to-One*).
7. **Reading Statistics**: Ringkasan metrik, tren bulanan, distribusi kategori, buku rating tertinggi, serta filter periode (*Minggu Ini*, *Bulan Ini*, *Tahun Ini*, *Semua Waktu*).

---

## 3. Cara Menjalankan Proyek
1. Pastikan layanan backend [`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir) sudah berjalan.
2. Buka folder `Readoir` menggunakan **Android Studio**.
3. Lakukan **Gradle Sync**, lalu jalankan aplikasi pada Emulator (`minSdk 24` / Android 7.0+) atau perangkat fisik.

---

## 4. Progress Mingguan (Weekly Progress)

Berikut adalah linimasa pengembangan proyek **Readoir** berdasarkan riwayat git commit dan tahapan perancangan:

### 📅 Minggu 9 (12 November – 18 November 2026)
- **Mencari judul untuk projek akhir**. Readoir.
- **Inisiasi Proyek & Repositori Mobile** (`b953a55`): Penentuan judul dan konsep aplikasi *Readoir* (Personal Book Library, Reading Tracker, Journal & Statistics), serta inisialisasi proyek Android Jetpack Compose pada repositori `0113_Readoir`.

### 📅 Minggu 10 (19 November – 25 November 2026)
- **Analisis Kebutuhan & Perancangan Sistem (Dokumentasi)**: Penyusunan rancangan Use Case Diagram, Activity Diagram seluruh modul CRUDS, arsitektur MVVM, Entity Relationship Diagram (ERD), Relasi Antar Tabel (RAT), dan Kamus Data untuk 7 tabel utama.

### 📅 Minggu 11 (26 November – 2 Desember 2026)
- **Finalisasi SRS & Inisiasi Repositori API** ([`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir): `7fb6969`): Pengumpulan dokumen `Readoir_SRS_0113.pdf` (28 Nov), pembuatan repositori backend, penyusunan skema PostgreSQL (`schema.sql`), serta setup Express.js dan modul autentikasi JWT (`register`, `login`, `refresh`, `logout`).

### 📅 Minggu 12 (3 Desember – 9 Desember 2026)
- **Konfigurasi Dependensi & Izin Aplikasi Android** (`b4e4555`, `1642723`, `cb23f66`, `eaa1de8`, `ccc0ccb`, `6a731b6`, `f766ecf`, `72ffeba`, `57c8fa6`, `be8b388`, `e1b1517`, `6f71ec6`, `9589dc0`, `545303b`, `bb78313`): Penambahan plugin `kotlin-serialization`, dependensi Lifecycle/ViewModel Compose, Navigation Compose, Retrofit + OkHttp + Kotlinx Serialization, Material Icons Extended, Coil Compose, serta konfigurasi izin internet pada `AndroidManifest.xml`.
- **Implementasi Skema Database & API Autentikasi** ( 0113_API_Readoir: df6ce1e , 584ef26 , 07bc20f ) : Pembuatan schema.sql (7 tabel sesuai Kamus Data SRS), setup server Express.js + koneksi PostgreSQL (pg), serta implementasi modul autentikasi JWT (register, login, refresh, logout, me).
