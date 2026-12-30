# Arsitektur Aplikasi

Aplikasi memakai pola MVVM dengan tiga lapisan.

## UI (paket ui)

Layar dibuat dengan Jetpack Compose. Layar hanya menampilkan state dari ViewModel dan meneruskan aksi pengguna. Navigasi diatur di `Navigation.kt` (login, register, PIN, dashboard, transaksi, form transaksi, anggaran, kategori, pengaturan).

## ViewModel (paket viewmodel)

- AuthViewModel: login, register, PIN, logout, ekspor CSV
- DashboardViewModel: ringkasan bulanan, grafik, tren
- TransaksiViewModel: daftar, pencarian, filter, simpan dan hapus transaksi, serta kategori
- AnggaranViewModel: progres dan pengaturan anggaran

State disimpan sebagai state Compose sehingga UI otomatis diperbarui.

## Data (paket data)

- ApiService: definisi endpoint Retrofit
- ApiClient: pembuatan klien HTTP dan penyisipan token JWT
- SessionManager: penyimpanan token dan nama pengguna di SharedPreferences
- Repository: pemanggilan API, penanganan error jaringan, dan pesan untuk pengguna

## Alur data

Layar memanggil ViewModel, ViewModel memanggil Repository, Repository memanggil ApiService, lalu hasilnya kembali sebagai state yang dirender layar. Perhitungan saldo, terpakai, sisa, dan persentase anggaran dilakukan di server dan tidak disimpan, sesuai aturan integritas data di SRS bagian B.2.1.

## Penanganan sesi

Jika server menjawab 401 karena token tidak valid, sesi dihapus dan pengguna diarahkan ke layar login.