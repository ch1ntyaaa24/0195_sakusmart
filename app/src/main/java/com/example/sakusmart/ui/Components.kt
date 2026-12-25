@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sakusmart.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.sakusmart.data.Anggaran
import com.example.sakusmart.data.BulanTren
import java.text.NumberFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone

val namaBulan = listOf(
    "Januari", "Februari", "Maret", "April", "Mei", "Juni",
    "Juli", "Agustus", "September", "Oktober", "November", "Desember"
)

val WarnaMasuk = Color(0xFF2E7D32)
val WarnaKeluar = Color(0xFFC62828)

fun rupiah(v: Double): String =
    "Rp " + NumberFormat.getInstance(Locale("id", "ID")).format(v.toLong())

fun hariIni(): String = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(Date())

fun warnaStatus(status: String): Color = when (status) {
    "MELAMPAUI" -> WarnaKeluar
    "HAMPIR_HABIS" -> Color(0xFFEF6C00)
    else -> WarnaMasuk
}

@Composable
fun SectionTitle(text: String) {
    Text(text, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
}

@Composable
fun MonthSwitcher(bulan: Int, tahun: Int, onGeser: (Int) -> Unit) {
    Row(
        Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(onClick = { onGeser(-1) }) { Icon(Icons.Default.ChevronLeft, "Bulan sebelumnya") }
        Text("${namaBulan[bulan - 1]} $tahun", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
        IconButton(onClick = { onGeser(1) }) { Icon(Icons.Default.ChevronRight, "Bulan berikutnya") }
    }
}

@Composable
fun DateField(label: String, value: String, onChange: (String) -> Unit) {
    var show by remember { mutableStateOf(false) }
    OutlinedTextField(
        value = value, onValueChange = {}, readOnly = true,
        label = { Text(label) }, modifier = Modifier.fillMaxWidth(),
        trailingIcon = { IconButton(onClick = { show = true }) { Icon(Icons.Default.DateRange, "Pilih tanggal") } }
    )
    if (show) {
        val state = rememberDatePickerState()
        DatePickerDialog(
            onDismissRequest = { show = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let {
                        val f = SimpleDateFormat("yyyy-MM-dd", Locale.US).apply { timeZone = TimeZone.getTimeZone("UTC") }
                        onChange(f.format(Date(it)))
                    }
                    show = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { show = false }) { Text("Batal") } }
        ) { DatePicker(state = state) }
    }
}

@Composable
fun <T> DropdownField(label: String, selectedText: String, options: List<Pair<T, String>>, onSelect: (T) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    Box {
        OutlinedTextField(
            value = selectedText, onValueChange = {}, readOnly = true,
            label = { Text(label) }, modifier = Modifier.fillMaxWidth(),
            trailingIcon = { IconButton(onClick = { expanded = true }) { Icon(Icons.Default.ArrowDropDown, "Pilih") } }
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            options.forEach { (value, text) ->
                DropdownMenuItem(text = { Text(text) }, onClick = { onSelect(value); expanded = false })
            }
        }
    }
}

@Composable
fun ProgresAnggaranItem(a: Anggaran, onDelete: (() -> Unit)? = null) {
    val warna = warnaStatus(a.status)
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(a.nama_kategori, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
                if (onDelete != null) {
                    IconButton(onClick = onDelete) { Icon(Icons.Default.Delete, "Hapus anggaran") }
                }
            }
            LinearProgressIndicator(
                progress = { (a.persentase / 100).toFloat().coerceIn(0f, 1f) },
                color = warna, modifier = Modifier.fillMaxWidth().height(8.dp)
            )
            Text("${rupiah(a.terpakai)} dari ${rupiah(a.batas_nominal)} (${a.persentase}%)", style = MaterialTheme.typography.bodySmall)
            Text(
                if (a.sisa >= 0) "Sisa ${rupiah(a.sisa)}" else "Melampaui ${rupiah(-a.sisa)}",
                color = warna, style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun TrenChart(data: List<BulanTren>) {
    if (data.isEmpty()) return
    val maxV = (data.maxOf { maxOf(it.pemasukan, it.pengeluaran) }).coerceAtLeast(1.0)
    Column {
        Canvas(Modifier.fillMaxWidth().height(150.dp)) {
            val groupW = size.width / data.size
            val barW = groupW / 3
            data.forEachIndexed { i, d ->
                val x = i * groupW + barW / 2
                val h1 = (d.pemasukan / maxV * size.height).toFloat()
                val h2 = (d.pengeluaran / maxV * size.height).toFloat()
                drawRect(WarnaMasuk, Offset(x, size.height - h1), Size(barW, h1))
                drawRect(WarnaKeluar, Offset(x + barW, size.height - h2), Size(barW, h2))
            }
        }
        Row(Modifier.fillMaxWidth()) {
            data.forEach {
                Text(
                    namaBulan[it.bulan - 1].take(3), fontSize = 9.sp,
                    textAlign = TextAlign.Center, modifier = Modifier.weight(1f)
                )
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(16.dp), modifier = Modifier.padding(top = 8.dp)) {
            Legend(WarnaMasuk, "Pemasukan")
            Legend(WarnaKeluar, "Pengeluaran")
        }
    }
}

@Composable
private fun Legend(color: Color, text: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.size(10.dp).background(color))
        Spacer(Modifier.width(6.dp))
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}