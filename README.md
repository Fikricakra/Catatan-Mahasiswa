# Catatan Kuliah

Aplikasi Android untuk membantu mahasiswa mengelola catatan perkuliahan secara terstruktur, praktis, dan efisien. Aplikasi ini dikembangkan menggunakan Kotlin dan Jetpack Compose dengan penyimpanan data lokal menggunakan Room Database.

## Fitur Utama

- **Dashboard** — Menampilkan ringkasan jumlah catatan dan kategori serta catatan terbaru.
- **Manajemen Catatan** — Membuat, melihat, mengubah, dan menghapus catatan perkuliahan.
- **Manajemen Kategori** — Mengelompokkan catatan berdasarkan kategori.
- **Pencarian Catatan** — Memudahkan pencarian catatan.
- **Tema Aplikasi** — Mendukung mode terang, gelap, dan mengikuti sistem.
- **Backup Data** — Mengekspor catatan ke file berformat JSON.
- **Restore Data** — Memulihkan catatan dari file backup JSON.
- **Backup Otomatis Sebelum Restore** — Membuat salinan data lama di penyimpanan internal aplikasi sebelum proses pemulihan.

## Teknologi yang Digunakan

| Teknologi | Kegunaan |
|---|---|
| Kotlin | Bahasa pemrograman utama |
| Jetpack Compose | Membangun antarmuka pengguna |
| Material 3 | Sistem desain antarmuka |
| Room Database | Penyimpanan data lokal |
| Kotlin Coroutines | Operasi asinkron |
| StateFlow | Pengelolaan state aplikasi |
| Navigation Compose | Navigasi antarhalaman |
| SharedPreferences | Penyimpanan preferensi tema |
| JSON | Format ekspor dan impor data |
| Android Studio | IDE pengembangan |

## Arsitektur Aplikasi

Project menggunakan pendekatan MVVM dan pemisahan tanggung jawab berdasarkan lapisan aplikasi.

```text
com.example.catatankuliah/
│
├── data/
│   ├── backup/
│   ├── local/
│   └── repository/
│
├── di/
│
├── domain/
│   ├── model/
│   ├── repository/
│   └── usecase/
│
├── presentation/
│   ├── catatan/
│   ├── dashboard/
│   ├── kategori/
│   ├── navigation/
│   └── settings/
│
└── ui/
    └── theme/
```

**Pembagian tanggung jawab:**

- **Data Layer:** Mengelola database lokal, proses backup, dan implementasi repository.
- **Domain Layer:** Menyediakan model, kontrak repository, dan use case.
- **Presentation Layer:** Mengelola tampilan, interaksi pengguna, dan ViewModel.
- **UI Layer:** Mengelola tema dan tampilan visual aplikasi.

## Tampilan Aplikasi

Screenshot aplikasi akan ditambahkan pada bagian ini setelah dokumentasi visual disiapkan.

## Instalasi dan Menjalankan Project

### Persyaratan

- Android Studio.
- Android SDK yang sesuai dengan konfigurasi project.
- Git.
- Perangkat Android atau Android Emulator.

### Clone Repository

```bash
git clone https://github.com/Fikricakra/Catatan-Mahasiswa.git
```

### Buka Project

1. Buka Android Studio.
2. Pilih **Open**.
3. Pilih folder `Catatan-Mahasiswa`.
4. Tunggu proses Gradle Sync selesai.
5. Jalankan aplikasi menggunakan emulator atau perangkat Android.

## Backup dan Restore

Aplikasi menyediakan mekanisme pencadangan dan pemulihan data:

1. Backup mengekspor catatan ke file JSON.
2. Restore membaca dan memvalidasi file backup.
3. Pengguna diminta mengonfirmasi sebelum data diganti.
4. Aplikasi membuat backup otomatis data lama sebelum Restore.
5. Data dipulihkan ke Room Database.

Backup otomatis disimpan di penyimpanan internal aplikasi dan dapat terhapus ketika data aplikasi dihapus atau aplikasi di-uninstall.

## Roadmap Pengembangan

- [x] Dashboard catatan.
- [x] Manajemen catatan.
- [x] Manajemen kategori.
- [x] Tema terang dan gelap.
- [x] Backup dan Restore JSON.
- [x] Validasi dasar file backup.
- [x] Backup otomatis sebelum Restore.
