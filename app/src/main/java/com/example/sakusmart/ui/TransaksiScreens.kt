@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sakusmart.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons

import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sakusmart.data.Transaksi
import com.example.sakusmart.data.TransaksiRequest
import com.example.sakusmart.viewmodel.TransaksiViewModel

@Composable
private fun TransaksiItem(t: Transaksi, onEdit: () -> Unit, onDelete: () -> Unit) {
    val masuk = t.jenis == "Pemasukan"
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(12.dp), verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(t.nama_kategori, fontWeight = FontWeight.Bold)
                Text(t.catatan?.ifBlank { "-" } ?: "-", style = MaterialTheme.typography.bodySmall)
                Text(t.tanggal, style = MaterialTheme.typography.bodySmall)
            }
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    (if (masuk) "+ " else "- ") + rupiah(t.nominal),
                    color = if (masuk) WarnaMasuk else WarnaKeluar, fontWeight = FontWeight.Bold
                )
                Row {
                    IconButton(onClick = onEdit) { Icon(Icons.Default.Edit, "Ubah") }
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Hapus") }
                }

            }
        }
    }
}

@Composable
fun TransaksiScreen(vm: TransaksiViewModel, onAdd: () -> Unit, onEdit: (Int) -> Unit) {
    LaunchedEffect(Unit) { vm.loadKategori(); vm.load() }
    var showFilter by remember { mutableStateOf(false) }
    var hapusId by remember { mutableStateOf<Int?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(horizontal = 16.dp)) {
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = vm.q, onValueChange = vm::onQuery, modifier = Modifier.fillMaxWidth(),
                placeholder = { Text("Cari catatan atau kategori") }, singleLine = true,
                leadingIcon = { Icon(Icons.Default.Search, null) },
                trailingIcon = { IconButton(onClick = { showFilter = true }) { Icon(Icons.Default.FilterList, "Filter") } }
            )
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(vertical = 8.dp)) {
                listOf<String?>(null, "Pemasukan", "Pengeluaran").forEach { j ->
                    FilterChip(selected = vm.jenis == j, onClick = { vm.pilihJenis(j) }, label = { Text(j ?: "Semua") })
                }
            }
            if (vm.list.isEmpty() && !vm.loading) {
                Text("Data tidak ditemukan", Modifier.padding(top = 24.dp))
            }
            LazyColumn(
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(bottom = 88.dp)
            ) {
                items(vm.list, key = { it.id_transaksi }) { t ->
                    TransaksiItem(t, onEdit = { onEdit(t.id_transaksi) }, onDelete = { hapusId = t.id_transaksi })
                }
            }
        }
        FloatingActionButton(onClick = onAdd, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            Icon(Icons.Default.Add, "Tambah transaksi")
        }
    }

    if (showFilter) {
        var kat by remember { mutableStateOf(vm.idKategori) }
        var dari by remember { mutableStateOf(vm.dari) }
        var sampai by remember { mutableStateOf(vm.sampai) }
        AlertDialog(
            onDismissRequest = { showFilter = false },
            title = { Text("Filter lanjutan") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownField(
                        "Kategori",
                        vm.kategori.firstOrNull { it.id_kategori == kat }?.nama_kategori ?: "Semua kategori",
                        listOf<Pair<Int?, String>>(null to "Semua kategori") + vm.kategori.map { it.id_kategori to it.nama_kategori }
                    ) { kat = it }
                    DateField("Dari tanggal", dari) { dari = it }
                    DateField("Sampai tanggal", sampai) { sampai = it }
                }
            },
            confirmButton = { TextButton(onClick = { vm.terapkanFilter(kat, dari, sampai); showFilter = false }) { Text("Terapkan") } },
            dismissButton = { TextButton(onClick = { vm.resetFilter(); showFilter = false }) { Text("Reset") } }
        )
    }

    hapusId?.let { id ->
        AlertDialog(
            onDismissRequest = { hapusId = null },
            title = { Text("Hapus transaksi?") },
            text = { Text("Data yang dihapus tidak dapat dikembalikan.") },
            confirmButton = { TextButton(onClick = { vm.hapus(id); hapusId = null }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { hapusId = null }) { Text("Batal") } }
        )
    }
}

@Composable
fun FormTransaksiScreen(vm: TransaksiViewModel, id: Int?, onDone: () -> Unit) {
    val existing = remember(id) { vm.list.firstOrNull { it.id_transaksi == id } }
    var jenis by remember { mutableStateOf(existing?.jenis ?: "Pengeluaran") }
    var idKat by remember { mutableStateOf(existing?.id_kategori) }
    var nominal by remember { mutableStateOf(existing?.nominal?.toLong()?.toString() ?: "") }
    var tanggal by remember { mutableStateOf(existing?.tanggal ?: hariIni()) }
    var catatan by remember { mutableStateOf(existing?.catatan ?: "") }
    LaunchedEffect(Unit) { vm.loadKategori() }

    val opsi = vm.kategori.filter { it.jenis == jenis }.map { it.id_kategori as Int? to it.nama_kategori }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(
            if (id == null) "Tambah Transaksi" else "Ubah Transaksi",
            style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold
        )
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Pengeluaran", "Pemasukan").forEach { j ->
                FilterChip(
                    selected = jenis == j,
                    onClick = {
                        jenis = j
                        if (vm.kategori.none { it.id_kategori == idKat && it.jenis == j }) idKat = null
                    },
                    label = { Text(j) }
                )
            }
        }
        DropdownField(
            "Kategori",
            vm.kategori.firstOrNull { it.id_kategori == idKat }?.nama_kategori ?: "Pilih kategori",
            opsi
        ) { idKat = it }
        OutlinedTextField(
            nominal, { nominal = it.filter(Char::isDigit) }, label = { Text("Nominal") },
            prefix = { Text("Rp ") }, singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
            modifier = Modifier.fillMaxWidth()
        )
        DateField("Tanggal", tanggal) { tanggal = it }
        OutlinedTextField(
            catatan, { if (it.length <= 255) catatan = it }, label = { Text("Catatan (opsional)") },
            modifier = Modifier.fillMaxWidth()
        )
        Button(
            onClick = {
                val n = nominal.toDoubleOrNull()
                when {
                    idKat == null -> vm.info("Pilih kategori terlebih dahulu")
                    n == null || n <= 0 -> vm.info("Nominal harus lebih dari 0")
                    else -> vm.simpan(
                        id,
                        TransaksiRequest(idKat!!, jenis, n, tanggal, catatan.ifBlank { null }),
                        onDone
                    )
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Simpan") }
        OutlinedButton(onClick = onDone, modifier = Modifier.fillMaxWidth()) { Text("Batal") }
    }
}
