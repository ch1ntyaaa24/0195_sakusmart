package com.example.sakusmart.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.sakusmart.data.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.util.Calendar

private fun bulanIni() = Calendar.getInstance().get(Calendar.MONTH) + 1
private fun tahunIni() = Calendar.getInstance().get(Calendar.YEAR)

// ---------------- Auth, PIN, ekspor ----------------
class AuthViewModel(private val repo: Repository) : ViewModel() {
    var loading by mutableStateOf(false); private set
    var error by mutableStateOf<String?>(null); private set

    val nama: String get() = repo.session.nama ?: ""
    fun clearError() { error = null }

    fun login(u: String, p: String, onOk: () -> Unit) {
        if (u.isBlank() || p.isBlank()) { error = "Username dan password wajib diisi"; return }
        jalankan(onOk) { repo.login(u.trim(), p) }
    }

    fun register(nama: String, u: String, p: String, konfirmasi: String, onOk: () -> Unit) {
        when {
            nama.isBlank() || u.isBlank() || p.isBlank() -> error = "Semua kolom wajib diisi"
            p.length < 6 -> error = "Password minimal 6 karakter"
            p != konfirmasi -> error = "Konfirmasi password tidak sama"
            else -> jalankan(onOk) { repo.register(nama.trim(), u.trim(), p) }
        }
    }

    fun verifyPin(pin: String, onOk: () -> Unit) {
        if (pin.length < 4) { error = "PIN minimal 4 digit"; return }
        jalankan(onOk) { repo.verifyPin(pin) }
    }

    fun setPin(pin: String) {
        if (!Regex("^\\d{4,6}$").matches(pin)) { repo.notify("PIN harus 4-6 digit angka"); return }
        viewModelScope.launch {
            repo.setPin(pin)
                .onSuccess { repo.notify("PIN berhasil disimpan") }
                .onFailure { repo.notify(it.message ?: "Gagal menyimpan PIN") }
        }
    }

    fun logout() { repo.logout() }

    fun exportPdf(buat: (List<Transaksi>) -> String) {
        viewModelScope.launch {
            repo.transaksi(null, null, null, null, null)
                .onSuccess { res ->
                    val data = res.data ?: emptyList()
                    if (data.isEmpty()) {
                        repo.notify("Belum ada transaksi untuk diekspor")
                        return@onSuccess
                    }
                    runCatching { withContext(Dispatchers.IO) { buat(data) } }
                        .onSuccess { repo.notify("Laporan PDF tersimpan di $it") }
                        .onFailure { repo.notify("Gagal membuat PDF: ${it.message}") }
                }
                .onFailure { repo.notify(it.message ?: "Gagal memuat transaksi") }
        }
    }

    fun exportCsv(simpan: (ByteArray) -> String) {
        viewModelScope.launch {
            repo.exportCsv()
                .onSuccess { bytes ->
                    runCatching { withContext(Dispatchers.IO) { simpan(bytes) } }
                        .onSuccess { repo.notify("Laporan tersimpan di $it") }
                        .onFailure { repo.notify("Gagal menyimpan file: ${it.message}") }
                }
                .onFailure { repo.notify(it.message ?: "Gagal mengekspor laporan") }
        }
    }

    private fun <T> jalankan(onOk: () -> Unit, block: suspend () -> Result<T>) {
        loading = true
        error = null
        viewModelScope.launch {
            block().onSuccess { onOk() }.onFailure { error = it.message }
            loading = false
        }
    }
}

// ---------------- Dashboard ----------------
class DashboardViewModel(private val repo: Repository) : ViewModel() {
    var bulan by mutableIntStateOf(bulanIni()); private set
    var tahun by mutableIntStateOf(tahunIni()); private set
    var ringkasan by mutableStateOf<Ringkasan?>(null); private set
    var perKategori by mutableStateOf<PerKategori?>(null); private set
    var tren by mutableStateOf<List<BulanTren>>(emptyList()); private set
    var anggaran by mutableStateOf<List<Anggaran>>(emptyList()); private set
    var loading by mutableStateOf(false); private set

    fun geser(delta: Int) {
        var b = bulan + delta
        var t = tahun
        if (b < 1) { b = 12; t-- } else if (b > 12) { b = 1; t++ }
        bulan = b; tahun = t
        load()
    }

    fun load() {
        val b = bulan
        val t = tahun
        viewModelScope.launch {
            loading = true
            val r = async { repo.ringkasan(b, t) }
            val p = async { repo.perKategori(b, t) }
            val tr = async { repo.tren(t) }
            val a = async { repo.anggaran(b, t) }
            r.await().onSuccess { ringkasan = it.data }.onFailure { repo.notify(it.message ?: "Gagal memuat data") }
            p.await().onSuccess { perKategori = it.data }
            tr.await().onSuccess { tren = it.data?.bulanan ?: emptyList() }
            a.await().onSuccess { anggaran = it.data ?: emptyList() }
            loading = false
        }
    }

    fun clear() {
        ringkasan = null; perKategori = null; tren = emptyList(); anggaran = emptyList()
    }
}

// ---------------- Transaksi + Kategori ----------------
class TransaksiViewModel(private val repo: Repository) : ViewModel() {
    var list by mutableStateOf<List<Transaksi>>(emptyList()); private set
    var kategori by mutableStateOf<List<Kategori>>(emptyList()); private set
    var loading by mutableStateOf(false); private set

    var q by mutableStateOf(""); private set
    var jenis by mutableStateOf<String?>(null); private set
    var idKategori by mutableStateOf<Int?>(null); private set
    var dari by mutableStateOf(""); private set
    var sampai by mutableStateOf(""); private set

    private var searchJob: Job? = null
    private var loadJob: Job? = null

    fun info(m: String) = repo.notify(m)

    fun onQuery(v: String) {
        q = v
        searchJob?.cancel()
        searchJob = viewModelScope.launch { delay(300); load() }   // pencarian real-time
    }

    fun pilihJenis(v: String?) { jenis = v; load() }

    fun terapkanFilter(k: Int?, d: String, s: String) {
        idKategori = k; dari = d; sampai = s
        load()
    }

    fun resetFilter() {
        idKategori = null; dari = ""; sampai = ""
        load()
    }

    fun load() {
        loadJob?.cancel()
        loadJob = viewModelScope.launch {
            loading = true
            repo.transaksi(q.ifBlank { null }, jenis, idKategori, dari.ifBlank { null }, sampai.ifBlank { null })
                .onSuccess { list = it.data ?: emptyList() }
                .onFailure { repo.notify(it.message ?: "Gagal memuat transaksi") }
            loading = false
        }
    }

    fun loadKategori() {
        viewModelScope.launch { repo.kategori(null).onSuccess { kategori = it.data ?: emptyList() } }
    }

    fun simpan(id: Int?, req: TransaksiRequest, onOk: () -> Unit) {
        viewModelScope.launch {
            val res = if (id == null) repo.tambahTransaksi(req) else repo.ubahTransaksi(id, req)
            res.onSuccess {
                repo.notify(it.message ?: "Transaksi disimpan")
                it.peringatan_anggaran?.let { w ->
                    repo.notify("Peringatan anggaran: ${w.pesan} (${w.persentase}%)")
                }
                load()
                onOk()
            }.onFailure { repo.notify(it.message ?: "Gagal menyimpan transaksi") }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            repo.hapusTransaksi(id)
                .onSuccess { repo.notify("Transaksi dihapus"); load() }
                .onFailure { repo.notify(it.message ?: "Gagal menghapus") }
        }
    }

    // Kategori
    fun tambahKategori(nama: String, jenis: String) {
        if (nama.isBlank()) { repo.notify("Nama kategori wajib diisi"); return }
        aksiKategori { repo.tambahKategori(KategoriRequest(nama.trim(), jenis)) }
    }

    fun ubahKategori(id: Int, nama: String) {
        if (nama.isBlank()) { repo.notify("Nama kategori wajib diisi"); return }
        aksiKategori { repo.ubahKategori(id, nama.trim()) }
    }

    fun hapusKategori(id: Int) = aksiKategori { repo.hapusKategori(id) }

    private fun <T> aksiKategori(block: suspend () -> Result<ApiResponse<T>>) {
        viewModelScope.launch {
            block()
                .onSuccess { repo.notify(it.message ?: "Berhasil"); loadKategori() }
                .onFailure { repo.notify(it.message ?: "Gagal") }
        }
    }

    fun clear() {
        list = emptyList(); kategori = emptyList()
        q = ""; jenis = null; idKategori = null; dari = ""; sampai = ""
    }
}

// ---------------- Anggaran ----------------
class AnggaranViewModel(private val repo: Repository) : ViewModel() {
    var bulan by mutableIntStateOf(bulanIni()); private set
    var tahun by mutableIntStateOf(tahunIni()); private set
    var list by mutableStateOf<List<Anggaran>>(emptyList()); private set
    var kategori by mutableStateOf<List<Kategori>>(emptyList()); private set
    var loading by mutableStateOf(false); private set

    fun geser(delta: Int) {
        var b = bulan + delta
        var t = tahun
        if (b < 1) { b = 12; t-- } else if (b > 12) { b = 1; t++ }
        bulan = b; tahun = t
        load()
    }

    fun load() {
        val b = bulan
        val t = tahun
        viewModelScope.launch {
            loading = true
            repo.anggaran(b, t)
                .onSuccess { list = it.data ?: emptyList() }
                .onFailure { repo.notify(it.message ?: "Gagal memuat anggaran") }
            loading = false
        }
    }

    fun loadKategori() {
        viewModelScope.launch {
            repo.kategori("Pengeluaran").onSuccess { kategori = it.data ?: emptyList() }
        }
    }

    fun simpan(idKategori: Int?, batas: Double?, onOk: () -> Unit) {
        if (idKategori == null) { repo.notify("Pilih kategori terlebih dahulu"); return }
        if (batas == null || batas <= 0) { repo.notify("Batas anggaran harus lebih dari 0"); return }
        viewModelScope.launch {
            repo.simpanAnggaran(AnggaranRequest(idKategori, bulan, tahun, batas))
                .onSuccess { repo.notify("Anggaran disimpan"); load(); onOk() }
                .onFailure { repo.notify(it.message ?: "Gagal menyimpan anggaran") }
        }
    }

    fun hapus(id: Int) {
        viewModelScope.launch {
            repo.hapusAnggaran(id)
                .onSuccess { repo.notify("Anggaran dihapus"); load() }
                .onFailure { repo.notify(it.message ?: "Gagal menghapus") }
        }
    }

    fun clear() { list = emptyList(); kategori = emptyList() }
}

// ---------------- Factory ----------------
class VMFactory(private val repo: Repository) : ViewModelProvider.Factory {
    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = when {
        modelClass.isAssignableFrom(AuthViewModel::class.java) -> AuthViewModel(repo) as T
        modelClass.isAssignableFrom(DashboardViewModel::class.java) -> DashboardViewModel(repo) as T
        modelClass.isAssignableFrom(TransaksiViewModel::class.java) -> TransaksiViewModel(repo) as T
        modelClass.isAssignableFrom(AnggaranViewModel::class.java) -> AnggaranViewModel(repo) as T
        else -> throw IllegalArgumentException("ViewModel tidak dikenal")
    }
}