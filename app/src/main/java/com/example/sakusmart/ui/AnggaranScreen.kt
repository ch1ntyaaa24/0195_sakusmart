@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sakusmart.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.sakusmart.data.Anggaran
import com.example.sakusmart.viewmodel.AnggaranViewModel

@Composable
fun AnggaranScreen(vm: AnggaranViewModel) {
    LaunchedEffect(Unit) { vm.load(); vm.loadKategori() }
    var showDialog by remember { mutableStateOf(false) }
    var hapus by remember { mutableStateOf<Anggaran?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Text("Anggaran Bulanan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
            MonthSwitcher(vm.bulan, vm.tahun, vm::geser)
            if (vm.list.isEmpty() && !vm.loading) Text("Belum ada anggaran. Tekan tombol + untuk menambahkan.")
            LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 88.dp)) {
                items(vm.list, key = { it.id_anggaran }) { a ->
                    ProgresAnggaranItem(a) { hapus = a }
                }
            }
        }
        FloatingActionButton(onClick = { showDialog = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            Icon(Icons.Default.Add, "Atur anggaran")
        }
    }

    if (showDialog) {
        var kat by remember { mutableStateOf<Int?>(null) }
        var batas by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showDialog = false },
            title = { Text("Atur Anggaran ${namaBulan[vm.bulan - 1]} ${vm.tahun}") },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    DropdownField(
                        "Kategori pengeluaran",
                        vm.kategori.firstOrNull { it.id_kategori == kat }?.nama_kategori ?: "Pilih kategori",
                        vm.kategori.map { it.id_kategori as Int? to it.nama_kategori }
                    ) { kat = it }
                    OutlinedTextField(
                        batas, { batas = it.filter(Char::isDigit) }, label = { Text("Batas anggaran") },
                        prefix = { Text("Rp ") }, singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number)
                    )
                }
            },
            confirmButton = {
                TextButton(onClick = { vm.simpan(kat, batas.toDoubleOrNull()) { showDialog = false } }) { Text("Simpan") }
            },
            dismissButton = { TextButton(onClick = { showDialog = false }) { Text("Batal") } }
        )
    }

    hapus?.let { a ->
        AlertDialog(
            onDismissRequest = { hapus = null },
            title = { Text("Hapus anggaran?") },
            text = { Text("Anggaran ${a.nama_kategori} bulan ini akan dihapus.") },
            confirmButton = { TextButton(onClick = { vm.hapus(a.id_anggaran); hapus = null }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { hapus = null }) { Text("Batal") } }
        )
    }
}