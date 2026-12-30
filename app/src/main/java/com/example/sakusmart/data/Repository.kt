package com.example.sakusmart.data

import com.google.gson.Gson
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import retrofit2.HttpException
import java.io.IOException

class Repository(private val api: ApiService, val session: SessionManager) {

    val sessionExpired = MutableStateFlow(false)
    val kunciOtomatis = MutableStateFlow(false)
    val messages = MutableSharedFlow<String>(extraBufferCapacity = 16)

    fun notify(msg: String) { messages.tryEmit(msg) }

    private suspend fun <T> safe(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: HttpException) {
        val raw = try { e.response()?.errorBody()?.string() } catch (ex: Exception) { null }
        val msg = (try { Gson().fromJson(raw, ApiResponse::class.java)?.message } catch (ex: Exception) { null })
            ?: "Terjadi kesalahan (${e.code()})"
        if (e.code() == 401 && msg.startsWith("Token")) {
            session.clear()
            sessionExpired.value = true
        }
        Result.failure(Exception(msg))
    } catch (e: IOException) {
        Result.failure(Exception("Tidak dapat terhubung ke server. Pastikan server menyala dan alamat benar"))
    } catch (e: Exception) {
        Result.failure(Exception(e.message ?: "Terjadi kesalahan"))
    }

    private fun simpanSesi(d: AuthData?) {
        if (d == null) return
        session.token = d.token
        session.nama = d.nama
        session.punyaPin = d.punya_pin
        sessionExpired.value = false
    }

    // Auth
    suspend fun login(u: String, p: String) = safe { api.login(LoginRequest(u, p)) }.onSuccess { simpanSesi(it.data) }
    suspend fun register(n: String, u: String, p: String) = safe { api.register(RegisterRequest(n, u, p)) }.onSuccess { simpanSesi(it.data) }
    suspend fun setPin(pin: String) = safe { api.setPin(PinRequest(pin)) }.onSuccess { session.punyaPin = true }
    suspend fun verifyPin(pin: String) = safe { api.verifyPin(PinRequest(pin)) }
    fun logout() { session.clear() }

    // Kategori
    suspend fun kategori(jenis: String? = null) = safe { api.kategori(jenis) }
    suspend fun tambahKategori(b: KategoriRequest) = safe { api.tambahKategori(b) }
    suspend fun ubahKategori(id: Int, nama: String) = safe { api.ubahKategori(id, NamaRequest(nama)) }
    suspend fun hapusKategori(id: Int) = safe { api.hapusKategori(id) }

    // Transaksi
    suspend fun transaksi(q: String?, jenis: String?, idKategori: Int?, dari: String?, sampai: String?) =
        safe { api.transaksi(q, jenis, idKategori, dari, sampai) }
    suspend fun tambahTransaksi(b: TransaksiRequest) = safe { api.tambahTransaksi(b) }
    suspend fun ubahTransaksi(id: Int, b: TransaksiRequest) = safe { api.ubahTransaksi(id, b) }
    suspend fun hapusTransaksi(id: Int) = safe { api.hapusTransaksi(id) }

    // Anggaran
    suspend fun anggaran(bulan: Int, tahun: Int) = safe { api.anggaran(bulan, tahun) }
    suspend fun simpanAnggaran(b: AnggaranRequest) = safe { api.simpanAnggaran(b) }
    suspend fun hapusAnggaran(id: Int) = safe { api.hapusAnggaran(id) }

    // Dashboard dan ekspor
    suspend fun ringkasan(bulan: Int, tahun: Int) = safe { api.ringkasan(bulan, tahun) }
    suspend fun perKategori(bulan: Int, tahun: Int) = safe { api.perKategori(bulan, tahun) }
    suspend fun tren(tahun: Int) = safe { api.tren(tahun) }
    suspend fun exportCsv(): Result<ByteArray> = safe { api.export().bytes() }
}