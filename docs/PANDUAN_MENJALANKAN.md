# Panduan Menjalankan

## Prasyarat

- Android Studio dengan emulator atau HP Android (minimal Android 7.0)
- Node.js dan MySQL (XAMPP) untuk backend `0195_API_SakuSmart`

## Langkah

1. Nyalakan MySQL, lalu jalankan backend dengan `npm run dev`. Server aktif di port 3000.
2. Buka proyek ini di Android Studio dan tunggu sinkronisasi Gradle.
3. Pilih emulator (disarankan Android 14) lalu tekan Run.
4. Daftar akun baru di aplikasi, lalu gunakan fitur transaksi, anggaran, dan dashboard.

## Alamat server

Di berkas `ApiClient.kt`, `BASE_URL` bernilai `http://10.0.2.2:3000/` untuk emulator. Untuk HP asli, ganti dengan IP laptop pada jaringan WiFi yang sama, misalnya `http://192.168.1.10:3000/`, dan izinkan port 3000 di firewall.

## Masalah umum

- Pesan "Tidak dapat terhubung ke server": backend atau MySQL belum menyala, atau BASE_URL salah.
- Login berulang gagal setelah JWT_SECRET diganti: login ulang, token lama tidak berlaku.