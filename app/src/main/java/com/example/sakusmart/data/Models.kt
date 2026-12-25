package com.example.sakusmart.data

data class ApiResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null,
    val peringatan_anggaran: Peringatan? = null
)

data class Peringatan(val status: String = "", val persentase: Double = 0.0, val pesan: String = "")

data class AuthData(
    val id_user: Int = 0, val nama: String = "", val username: String = "",
    val punya_pin: Boolean = false, val token: String = ""
)

data class Kategori(
    val id_kategori: Int = 0, val nama_kategori: String = "",
    val jenis: String = "", val is_default: Int = 0
)

data class Transaksi(
    val id_transaksi: Int = 0, val id_kategori: Int = 0, val nama_kategori: String = "",
    val jenis: String = "", val nominal: Double = 0.0, val tanggal: String = "",
    val catatan: String? = null
)

data class Anggaran(
    val id_anggaran: Int = 0, val id_kategori: Int = 0, val nama_kategori: String = "",
    val bulan: Int = 0, val tahun: Int = 0, val batas_nominal: Double = 0.0,
    val terpakai: Double = 0.0, val sisa: Double = 0.0, val persentase: Double = 0.0,
    val status: String = "AMAN"
)

data class Ringkasan(
    val bulan: Int = 0, val tahun: Int = 0, val total_pemasukan: Double = 0.0,
    val total_pengeluaran: Double = 0.0, val saldo: Double = 0.0
)

data class KategoriTotal(
    val id_kategori: Int = 0, val nama_kategori: String = "",
    val total: Double = 0.0, val persentase: Double = 0.0
)

data class PerKategori(
    val bulan: Int = 0, val tahun: Int = 0, val total_pengeluaran: Double = 0.0,
    val kategori: List<KategoriTotal> = emptyList()
)

data class BulanTren(val bulan: Int = 0, val pemasukan: Double = 0.0, val pengeluaran: Double = 0.0)
data class Tren(val tahun: Int = 0, val bulanan: List<BulanTren> = emptyList())

// Request body
data class LoginRequest(val username: String, val password: String)
data class RegisterRequest(val nama: String, val username: String, val password: String)
data class PinRequest(val pin: String)
data class KategoriRequest(val nama_kategori: String, val jenis: String)
data class NamaRequest(val nama_kategori: String)
data class TransaksiRequest(
    val id_kategori: Int, val jenis: String, val nominal: Double,
    val tanggal: String, val catatan: String?
)
data class AnggaranRequest(val id_kategori: Int, val bulan: Int, val tahun: Int, val batas_nominal: Double)