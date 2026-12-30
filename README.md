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
- Ekspor laporan transaksi ke CSV

Pemetaan lengkap ke nomor REQ di SRS ada di `docs/PEMETAAN_SRS.md`.

## Belum diimplementasikan

- Penyimpanan lokal Room (offline-first) dan backup cloud
- Login biometrik dan kunci otomatis setelah tidak aktif
- Notifikasi sistem lewat WorkManager (saat ini peringatan tampil sebagai pesan di layar)
- Ekspor PDF

## Cara menjalankan

Lihat `docs/PANDUAN_MENJALANKAN.md`.

## Struktur

- `data/`: model, ApiService, ApiClient dan SessionManager, Repository
- `viewmodel/`: ViewModel tiap fitur
- `ui/`: layar dan komponen Compose, navigasi

Penjelasan arsitektur ada di `docs/ARSITEKTUR.md`.