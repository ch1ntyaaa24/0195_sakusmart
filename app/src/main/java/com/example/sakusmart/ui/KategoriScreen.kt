@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sakusmart.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sakusmart.data.Kategori
import com.example.sakusmart.viewmodel.TransaksiViewModel

@Composable
fun KategoriScreen(vm: TransaksiViewModel) {
    LaunchedEffect(Unit) { vm.loadKategori() }
    val jenisList = listOf("Pengeluaran", "Pemasukan")
    var jenis by remember { mutableStateOf("Pengeluaran") }
    var showTambah by remember { mutableStateOf(false) }
    var ubah by remember { mutableStateOf<Kategori?>(null) }
    var hapus by remember { mutableStateOf<Kategori?>(null) }

    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize()) {
            Text(
                "Kategori", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(16.dp)
            )
            TabRow(selectedTabIndex = jenisList.indexOf(jenis)) {
                jenisList.forEach { j -> Tab(selected = jenis == j, onClick = { jenis = j }, text = { Text(j) }) }
            }
            LazyColumn(
                Modifier.padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 88.dp)
            ) {
                items(vm.kategori.filter { it.jenis == jenis }, key = { it.id_kategori }) { k ->
                    Card(Modifier.fillMaxWidth()) {
                        Row(Modifier.padding(start = 16.dp, end = 4.dp, top = 4.dp, bottom = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text(k.nama_kategori, Modifier.weight(1f))
                            if (k.is_default == 1) {
                                Text("Bawaan", style = MaterialTheme.typography.bodySmall, modifier = Modifier.padding(end = 12.dp))
                            } else {
                                IconButton(onClick = { ubah = k }) { Icon(Icons.Default.Edit, "Ubah") }
                                IconButton(onClick = { hapus = k }) { Icon(Icons.Default.Delete, "Hapus") }
                            }
                        }
                    }
                }
            }
        }
        FloatingActionButton(onClick = { showTambah = true }, modifier = Modifier.align(Alignment.BottomEnd).padding(16.dp)) {
            Icon(Icons.Default.Add, "Tambah kategori")
        }
    }

    if (showTambah) {
        var nama by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showTambah = false },
            title = { Text("Kategori $jenis baru") },
            text = { OutlinedTextField(nama, { if (it.length <= 50) nama = it }, label = { Text("Nama kategori") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { vm.tambahKategori(nama, jenis); showTambah = false }) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { showTambah = false }) { Text("Batal") } }
        )
    }

    ubah?.let { k ->
        var nama by remember { mutableStateOf(k.nama_kategori) }
        AlertDialog(
            onDismissRequest = { ubah = null },
            title = { Text("Ubah kategori") },
            text = { OutlinedTextField(nama, { if (it.length <= 50) nama = it }, label = { Text("Nama kategori") }, singleLine = true) },
            confirmButton = { TextButton(onClick = { vm.ubahKategori(k.id_kategori, nama); ubah = null }) { Text("Simpan") } },
            dismissButton = { TextButton(onClick = { ubah = null }) { Text("Batal") } }
        )
    }

    hapus?.let { k ->
        AlertDialog(
            onDismissRequest = { hapus = null },
            title = { Text("Hapus kategori?") },
            text = { Text("Kategori ${k.nama_kategori} akan dihapus. Kategori yang masih dipakai transaksi tidak dapat dihapus.") },
            confirmButton = { TextButton(onClick = { vm.hapusKategori(k.id_kategori); hapus = null }) { Text("Hapus") } },
            dismissButton = { TextButton(onClick = { hapus = null }) { Text("Batal") } }
        )
    }
}