# SakuSmart (Aplikasi Mobile)

Aplikasi Android pencatat pengeluaran pribadi dan anggaran bulanan, dibuat berdasarkan dokumen SRS SakuSmart v0.1 (27 November 2026).

Penulis: Chintya Nuryaman (20240140195), Universitas Muhammadiyah Yogyakarta.
Mata kuliah: Pengembangan Aplikasi Mobile.

Repositori backend: `0195_API_SakuSmart` (Node.js, Express, MySQL, JWT).

## Teknologi

- Kotlin, Jetpack Compose, Material Design 3
- Arsitektur MVVM (ViewModel, Repository, state Compose)
- Retrofit dan Gson untuk komunikasi dengan API
- Navigation Compose

## Fitur yang sudah ada

- Register, login, logout, dan PIN
- Transaksi pemasukan dan pengeluaran (tambah, ubah, hapus dengan konfirmasi)
- Pencarian real-time dan filter (jenis, kategori, rentang tanggal)
- Kategori bawaan dan kustom
- Anggaran bulanan per kategori dengan progres dan peringatan 80% dan 100%
- Dashboard saldo, komposisi pengeluaran per kategori, dan tren 12 bulan
- Ekspor laporan transaksi ke CSV dan PDF
- Kunci otomatis: PIN diminta lagi jika aplikasi ditinggalkan lebih dari 2 menit

Pemetaan lengkap ke nomor REQ di SRS ada di `docs/PEMETAAN_SRS.md`.

## Belum diimplementasikan

- Penyimpanan lokal Room (offline-first) dan backup cloud
- Login biometrik
- Notifikasi sistem lewat WorkManager (saat ini peringatan tampil sebagai pesan di layar)
- Grafik pada laporan PDF (saat ini hanya tabel)

## Cara menjalankan

Lihat `docs/PANDUAN_MENJALANKAN.md`.

## Struktur

- `data/`: model, ApiService, ApiClient dan SessionManager, Repository
- `viewmodel/`: ViewModel tiap fitur
- `ui/`: layar dan komponen Compose, navigasi

Penjelasan arsitektur ada di `docs/ARSITEKTUR.md`.
## Progress Mingguan

Linimasa berikut direkonstruksi dari riwayat git commit (tanggal sesuai riwayat asli):

## Minggu 1 ( 15 Desember 2026 - 22 Desember 2026)
- Membuat Backend
- Melanjutkan pengerjaan Backend
- Memperbaiki File Backend yang error
- Memastikan File yang masih error dan memindahkan lokasi folder
- menyiapkan struktur database MySQL bagi backend SakuSmart
- menguji API backend SakuSmart (sakusmart-be) secara langsung dari terminal setelah server berjalan di http://localhost:3000
- memastikan database MySQL sakusmart sudah ada dan backend Node.js (sakusmart-be) benar-benar bisa terhubung ke database sebelum menjalankan API atau aplikasinya.
- skenario untuk pengujian menyeluruh (end-to-end smoke/integration test) untuk backend SakuSmart

### Minggu 2 (25 Desember 2026 - 30 Desember 2026)

- Initial commit: SakuSmart Android app (`9f865e9`)
- feat: dashboard statistik serta CRUD transaksi dengan pencarian dan filter (`77f089b`)
- docs: tambah README proyek mobile (`8a87012`)
- docs: tambah penjelasan arsitektur MVVM (`c41a11b`)
- docs: tambah pemetaan kebutuhan SRS ke fitur aplikasi (`861b5cd`)
- docs: tambah panduan menjalankan aplikasi dan backend (`fc6b464`)
- test: uji format Rupiah (`536eac8`)
- test: uji warna status anggaran dan format tanggal (`9c55d79`)
- test: uji parsing respons API dan peringatan anggaran (`f966774`)

