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
- **Backend API**: [`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir) (Node.js, Express.js, Sequelize ORM, PostgreSQL Cloud)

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

Berikut adalah linimasa pengembangan proyek **Readoir** berdasarkan riwayat *git commit* dan tahapan perancangan:

### 📅 Minggu 9 (12 November – 18 November 2026)
- **Penentuan Judul & Inisiasi Proyek Android** ( `b953a55` ) : Penentuan konsep dan judul proyek akhir *Readoir* (*Personal Book Library, Reading Tracker, Journal & Statistics*) serta inisialisasi proyek Android Jetpack Compose pada repositori `0113_Readoir`.

### 📅 Minggu 10 (19 November – 25 November 2026)
- **Analisis Kebutuhan & Perancangan Sistem (SRS)** : Penyusunan Use Case Diagram, Activity Diagram seluruh modul CRUDS, rancangan arsitektur MVVM, Entity Relationship Diagram (ERD), Relasi Antar Tabel (RAT), dan Kamus Data untuk 7 tabel utama.

### 📅 Minggu 11 (26 November – 2 Desember 2026)
- **Finalisasi SRS & Inisiasi Repositori API** ( [`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir): `7fb6969` ) : Finalisasi dan pengumpulan dokumen `Readoir_SRS_0113.pdf` pada 28 November 2026 serta inisialisasi awal repositori backend API `0113_API_Readoir`.

### 📅 Minggu 12 (3 Desember – 9 Desember 2026)
- **Konfigurasi Dependensi, Plugin & Izin Aplikasi Android** ( `b4e4555` , `1642723` , `cb23f66` , `eaa1de8` , `ccc0ccb` , `6a731b6` , `f766ecf` , `72ffeba` , `57c8fa6` , `be8b388` , `e1b1517` , `6f71ec6` , `9589dc0` , `545303b` , `bb78313` ) : Penambahan dependensi MVVM/Lifecycle, Navigation Compose, Retrofit + OkHttp + Kotlinx Serialization, Material Icons Extended, Coil Compose, aktivasi plugin `kotlin-serialization`, serta konfigurasi izin internet di `AndroidManifest.xml`.
- **Implementasi Skema Database & API Autentikasi** ( [`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir): `df6ce1e` , `584ef26` , `07bc20f` ) : Pembuatan `schema.sql` (7 tabel sesuai Kamus Data SRS), setup server Express.js + koneksi PostgreSQL (`pg`), serta implementasi modul autentikasi JWT (`register`, `login`, `refresh`, `logout`, `me`).

### 📅 Minggu 13 (10 Desember – 16 Desember 2026)
- **Konfigurasi Tema, Orientasi & Aplikasi Utama** ( `04b8a69` , `ee5c7a6` , `0cf74a9` , `1130166` , `beb4f18` , `42ebb98` ) : Penambahan kelas `AplikasiReadoir`, penguncian orientasi *portrait*, penyesuaian skema warna Material Design 3 (*Deep Emerald* & *Light Neutral*) sesuai SRS, serta integrasi `ReadoirApp` pada `MainActivity`.
- **Fondasi Jaringan, Token JWT & Komponen UI Global** ( `2f3f0d3` , `a137e42` , `9e581e6` , `ada94dd` , `fe05f26` , `d02cee1` , `158881e` , `6220e9b` ) : Implementasi `DataAuth`, `ServiceApiReadoir`, `TokenManager`, `AuthInterceptor`, `TokenAuthenticator` (auto-refresh JWT), `AppContainer`, `RepositoryAuth`, serta komponen UI global (`ReadoirTopAppBar`, `AppSearchBar`, `StatusBadge`, `BookCoverImage`, `LoadingIndicator`, `ErrorView`, `EmptyStateView`, `ConfirmActionDialog`).
- **Sistem Autentikasi, Beranda, Profil & Navigasi** ( `38e80c0` , `8316761` , `3541be6` , `cad54d6` , `8209716` , `b39359f` , `48a0865` , `5edd362` , `22c4c4d` , `0ff53fb` ) : Implementasi `AuthViewModel`, `PenyediaViewModel`, `PetaNavigasi` + *Bottom Navigation Bar*, `HalamanSplash`, `HalamanLogin`, `HalamanRegister`, `HalamanHome`, dan `HalamanProfile` (logout dengan konfirmasi).
- **Modul Category Management (CRUDS)** ( `557cc6b` , `b8dbbb6` , `ea4f9b2` , `13604b6` , `3d3408b` ) : Implementasi `DataCategory`, `RepositoryCategory`, `CategoryViewModel`, `HalamanKategori` (daftar, cari, tambah, edit, hapus), dan `HalamanDetailKategori` (daftar buku dalam kategori).
- **Modul Digital Library (CRUDS & Google Books API)** ( `81d45ca` , `10e9d7d` , `e5bee2b` , `5630046` , `b6d39bf` , `35bfdfc` ) : Implementasi `DataBook`, `RepositoryBook`, `LibraryViewModel`, `HalamanLibrary` (filter 4 status & pencarian), `HalamanDetailBuku`, serta `HalamanTambahEditBuku` (input manual, pencarian otomatis via Google Books API, dan pilih multi-kategori).
- **Integrasi Backend Category, Digital Library & Migrasi Sequelize** ( [`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir): `bf54d35` , `9273f89` , `b375bd2` , `0c72456` , `a39b01b` , `400b4ca` ) : Penambahan endpoint CRUDS `categories` dan `books` (termasuk relasi `book_categories` dan proxy Google Books API), serta migrasi lapisan database backend ke **Sequelize ORM** dengan 7 model sesuai Kamus Data SRS.

### 📅 Minggu 14 (17 Desember – 23 Desember 2026)
- **Modul Reading Tracker (CRUDS)** ( `767cd9d` , `5000ef2` , `fbcb9e7` , `35840b1` , `dd7487f` , `3d47f0b` ) : Implementasi `DataReadingSession`, `RepositoryTracker`, `TrackerViewModel`, `HalamanTracker` (daftar riwayat sesi membaca, pencarian & notifikasi), `HalamanDetailTracker` (detail sesi, navigasi ke detail buku, edit & hapus), serta `HalamanTambahEditTracker` (pemilihan buku, tanggal, halaman awal–akhir & durasi).
- **Modul Rating & Review (CRUDS)** ( `2e27e54` , `c27eb12` , `a93ce3a` , `a2fd033` , `0cb37f6` , `f931328` , `d837b38` ) : Implementasi `DataReview`, `RepositoryReview`, `ReviewViewModel`, `HalamanReview` (daftar ulasan & skor 1–10), `HalamanDetailReview`, `HalamanTambahEditReview`, serta integrasi aksi tambah/kelola ulasan pada `HalamanDetailBuku`.
- **Integrasi API, Dependency Injection & Navigasi Tracker dan Review** ( `856fec3` , `e54601c` , `10c9344` , `f984562` , `a50fefe` ) : Penambahan endpoint `reading-sessions` & `reviews` pada `ServiceApiReadoir`, registrasi repositori pada `AppContainer`, initializer ViewModel pada `PenyediaViewModel`, serta penambahan destinasi & rute navigasi modul Tracker dan Review pada `PetaNavigasi`.
- **Pondasi Modul Reading Journal & Local File Storage** ( `873143e` , `f93b3d5` , `73c4b05` ) : Implementasi `LocalFileHelper` untuk manajemen penyimpanan file lampiran lokal (`filesDir`), `DataJournal`, serta `RepositoryJournal`.
- **Integrasi Backend Reading Journal, Rating & Review, dan Reading Tracker** ( [`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir): `4af69ff` , `c9239df` , `867c982` , `3e6f16d` ) : Penambahan endpoint CRUDS `/api/journals`, `/api/reviews`, dan `/api/reading-sessions` (termasuk sinkronisasi progres baca transaksional) serta pembaruan dokumentasi migrasi Sequelize pada backend API.

### 📅 Minggu 15 (24 Desember – 30 Desember 2026)
- **Penyelesaian Modul Reading Journal (CRUDS & Lampiran Lokal)** ( `818c112` , `b96ee6c` , `2b1e9ad` , `6bca955` ) : Implementasi `JournalViewModel`, `HalamanJournal` (daftar catatan jurnal & pencarian), `HalamanTambahEditJournal` (catatan refleksi, kutipan, nomor halaman, serta pemilihan lampiran gambar/dokumen lokal via `filesDir`), dan `HalamanDetailJournal` (detail catatan, pratinjau lampiran lokal, edit & hapus).
- **Modul Reading Statistics & Pembaruan Beranda** ( `56eb454` , `fa579e9` , `f5ae971` , `7ab5690` , `b2efd8c` ) : Implementasi `DataStatistics`, `RepositoryStatistics`, `StatisticsViewModel`, `HalamanStatistik` (filter periode *Minggu Ini*/*Bulan Ini*/*Tahun Ini*/*Semua Waktu*, kartu metrik ringkasan, grafik tren bulanan, distribusi kategori, dan buku rating tertinggi), serta pembaruan `HalamanHome` dengan ringkasan statistik dan progres buku *Sedang Dibaca*.
- **Integrasi API, Dependency Injection & Navigasi Home, Journal & Statistik** ( `ada15ec` , `29f7574` , `102fc31` , `626a17b` , `9670249` ) : Penambahan endpoint `journals` & `statistics` pada `ServiceApiReadoir`, registrasi `RepositoryJournal` & `RepositoryStatistics` pada `AppContainer`, initializer `JournalViewModel` & `StatisticsViewModel` pada `PenyediaViewModel`, serta penambahan destinasi & rute navigasi lengkap modul Home, Journal, dan Statistik pada `PetaNavigasi`.
- **Dokumentasi & Integrasi Backend Reading Statistics** ( `356e9a1` , `479185a` , `018e8f2` , [`0113_API_Readoir`](https://github.com/RizqiMaulana14/0113_API_Readoir): `f385645` , `2acfc6c` , `4c6bdae` , `6407d27` ) : Pembaruan dokumentasi progres mingguan, penambahan endpoint `GET /api/statistics`, aktivasi seluruh rute modul, serta penguatan validasi seluruh controller & batas payload JSON `1mb` pada backend API.
- **Perbaikan Bug Navigasi, Serialisasi, Jaringan & Batas File Lokal** ( `9c4ff22` , `c79db5c` , `73e8fef` , `10ac187` , `6177384` , `5324504` , `07a70e5` , `2eece54` , `447d61b` , `16df19e` ) : Aktivasi `encodeDefaults = true` (perbaikan hapus lampiran jurnal & kosongkan kategori buku), penambahan timeout OkHttp 30 detik & logging aman produksi, pembatasan ukuran lampiran lokal maks. 10 MB, perbaikan tombol *Back* pada *Bottom Navigation* (`popUpTo(DestinasiHome.route)`), reset state ViewModel saat logout, serta penyeragaman pesan error koneksi jaringan (`NFR-SAFE-04`).
- **Penguatan Validasi Input & Sinkronisasi Progres Form** ( `d7f0b3b` , `b389621` , `33213fb` , `016345a` , `bf5ff3c` , `27a0d71` , `a3febcd` , `5489f8e` , `28d0bf5` , `a89f8a0` , `f7a8947` ) : Pengetatan validasi pada seluruh ViewModel & form (nama/kategori/penulis/penerbit/bahasa min. 2 karakter, tahun terbit wajar, URL sampul valid, validasi tanggal Tracker maks. hari ini via `DatePickerDialog` *read-only* & durasi 1–1440 menit, validasi kutipan & halaman kutipan jurnal, serta sinkronisasi otomatis status baca saat mengubah `halaman_terakhir` dengan tetap menghormati status `DNF`).
- **Ekstraksi Resource Teks & Dimensi (`strings.xml` & `dimens.xml`)** ( `21a9a4f` , `f2db1aa` , `d799eeb` , `9a3c6ad` ) : Pemindahan seluruh teks antarmuka ke `strings.xml`, pembuatan `dimens.xml` (padding, spasi, ketebalan garis `HorizontalDivider`, tinggi *progress bar*, radius sudut, elevasi, ukuran ikon & sampul), serta refaktor `DestinasiNavigasi`/`PetaNavigasi`, `KomponenGlobal`, dan seluruh 18 layar Compose agar menggunakan `stringResource` dan `dimensionResource`.
