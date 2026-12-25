@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sakusmart.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.sakusmart.viewmodel.DashboardViewModel

@Composable
private fun KartuRingkas(judul: String, nilai: Double, warna: Color, modifier: Modifier) {
    Card(modifier) {
        Column(Modifier.padding(12.dp)) {
            Text(judul, style = MaterialTheme.typography.bodySmall)
            Text(rupiah(nilai), color = warna, fontWeight = FontWeight.Bold)
        }
    }
}

@Composable
fun DashboardScreen(vm: DashboardViewModel, nama: String) {
    LaunchedEffect(Unit) { vm.load() }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Halo, $nama", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        MonthSwitcher(vm.bulan, vm.tahun, vm::geser)
        if (vm.loading) LinearProgressIndicator(Modifier.fillMaxWidth())

        vm.ringkasan?.let { r ->
            Card(
                Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Saldo ${namaBulan[vm.bulan - 1]}")
                    Text(rupiah(r.saldo), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                }
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                KartuRingkas("Pemasukan", r.total_pemasukan, WarnaMasuk, Modifier.weight(1f))
                KartuRingkas("Pengeluaran", r.total_pengeluaran, WarnaKeluar, Modifier.weight(1f))
            }
        }

        SectionTitle("Pengeluaran per Kategori")
        val pk = vm.perKategori
        if (pk == null || pk.kategori.isEmpty()) {
            Text("Belum ada pengeluaran pada bulan ini")
        } else {
            pk.kategori.forEach { k ->
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row {
                        Text(k.nama_kategori, Modifier.weight(1f))
                        Text("${rupiah(k.total)} (${k.persentase}%)", style = MaterialTheme.typography.bodySmall)
                    }
                    LinearProgressIndicator(
                        progress = { (k.persentase / 100).toFloat().coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth().height(8.dp)
                    )
                }
            }
        }

        SectionTitle("Progres Anggaran")
        if (vm.anggaran.isEmpty()) Text("Belum ada anggaran untuk bulan ini")
        vm.anggaran.forEach { ProgresAnggaranItem(it) }

        SectionTitle("Tren ${vm.tahun}")
        TrenChart(vm.tren)
    }
}