@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sakusmart.ui

import android.content.ContentValues
import android.content.Context
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.sakusmart.viewmodel.AuthViewModel
import java.io.File
import java.io.IOException

fun simpanCsv(context: Context, bytes: ByteArray): String {
    val nama = "laporan-sakusmart-${System.currentTimeMillis()}.csv"
    return if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
        val values = ContentValues().apply {
            put(MediaStore.Downloads.DISPLAY_NAME, nama)
            put(MediaStore.Downloads.MIME_TYPE, "text/csv")
            put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS)
        }
        val uri = context.contentResolver.insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, values)
            ?: throw IOException("Gagal membuat file")
        context.contentResolver.openOutputStream(uri)?.use { it.write(bytes) }
        "folder Download/$nama"
    } else {
        val dir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
        val file = File(dir, nama)
        file.writeBytes(bytes)
        file.absolutePath
    }
}

@Composable
fun PengaturanScreen(vm: AuthViewModel, onLogout: () -> Unit) {
    val context = LocalContext.current
    var pin by remember { mutableStateOf("") }
    var konfirmasiLogout by remember { mutableStateOf(false) }

    Column(
        Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Pengaturan", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
        Text("Akun: ${vm.nama}")

        SectionTitle("PIN Keamanan")
        Text("PIN dipakai untuk membuka aplikasi pada penggunaan berikutnya.", style = MaterialTheme.typography.bodySmall)
        OutlinedTextField(
            pin, { if (it.length <= 6) pin = it.filter(Char::isDigit) },
            label = { Text("PIN baru (4-6 digit)") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth()
        )
        Button(onClick = { vm.setPin(pin); pin = "" }, modifier = Modifier.fillMaxWidth()) { Text("Simpan PIN") }

        SectionTitle("Laporan")
        OutlinedButton(
            onClick = { vm.exportCsv { bytes -> simpanCsv(context, bytes) } },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Ekspor transaksi ke CSV") }
        OutlinedButton(
            onClick = { vm.exportPdf { data -> buatPdfLaporan(context, data) } },
            modifier = Modifier.fillMaxWidth()
        ) { Text("Ekspor transaksi ke PDF") }

        Spacer(Modifier.height(16.dp))
        Button(
            onClick = { konfirmasiLogout = true },
            colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error),
            modifier = Modifier.fillMaxWidth()
        ) { Text("Keluar") }
    }

    if (konfirmasiLogout) {
        AlertDialog(
            onDismissRequest = { konfirmasiLogout = false },
            title = { Text("Keluar dari akun?") },
            text = { Text("Sesi kamu akan dihapus dari perangkat ini.") },
            confirmButton = { TextButton(onClick = { konfirmasiLogout = false; onLogout() }) { Text("Keluar") } },
            dismissButton = { TextButton(onClick = { konfirmasiLogout = false }) { Text("Batal") } }
        )
    }
}