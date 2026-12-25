@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sakusmart.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.sakusmart.viewmodel.AuthViewModel

@Composable
private fun AuthContainer(content: @Composable ColumnScope.() -> Unit) {
    Box(Modifier.fillMaxSize().padding(24.dp), contentAlignment = Alignment.Center) {
        Column(
            Modifier.verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
            content = content
        )
    }
}

@Composable
private fun TombolUtama(teks: String, loading: Boolean, onClick: () -> Unit) {
    Button(onClick = onClick, enabled = !loading, modifier = Modifier.fillMaxWidth()) {
        if (loading) CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp) else Text(teks)
    }
}

@Composable
fun LoginScreen(vm: AuthViewModel, onSuccess: () -> Unit, onRegister: () -> Unit) {
    var u by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.clearError() }

    AuthContainer {
        Text("SakuSmart", style = MaterialTheme.typography.headlineLarge, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        Text("Catat keuanganmu, kendalikan pengeluaranmu", style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(8.dp))
        OutlinedTextField(u, { u = it; vm.clearError() }, label = { Text("Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            p, { p = it; vm.clearError() }, label = { Text("Password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier.fillMaxWidth()
        )
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        TombolUtama("Masuk", vm.loading) { vm.login(u, p, onSuccess) }
        TextButton(onClick = onRegister) { Text("Belum punya akun? Daftar") }
    }
}

@Composable
fun RegisterScreen(vm: AuthViewModel, onSuccess: () -> Unit, onLogin: () -> Unit) {
    var nama by remember { mutableStateOf("") }
    var u by remember { mutableStateOf("") }
    var p by remember { mutableStateOf("") }
    var k by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.clearError() }

    AuthContainer {
        Text("Buat Akun", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        OutlinedTextField(nama, { nama = it; vm.clearError() }, label = { Text("Nama lengkap") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(u, { u = it; vm.clearError() }, label = { Text("Email / Username") }, singleLine = true, modifier = Modifier.fillMaxWidth())
        OutlinedTextField(
            p, { p = it; vm.clearError() }, label = { Text("Password (min. 6 karakter)") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth()
        )
        OutlinedTextField(
            k, { k = it; vm.clearError() }, label = { Text("Konfirmasi password") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password), modifier = Modifier.fillMaxWidth()
        )
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        TombolUtama("Daftar", vm.loading) { vm.register(nama, u, p, k, onSuccess) }
        TextButton(onClick = onLogin) { Text("Sudah punya akun? Masuk") }
    }
}

@Composable
fun PinScreen(vm: AuthViewModel, onSuccess: () -> Unit, onLogout: () -> Unit) {
    var pin by remember { mutableStateOf("") }
    LaunchedEffect(Unit) { vm.clearError() }

    AuthContainer {
        Text("Masukkan PIN", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Text("Halo, ${vm.nama}. Buka SakuSmart dengan PIN kamu.")
        OutlinedTextField(
            pin, { if (it.length <= 6) pin = it.filter(Char::isDigit); vm.clearError() },
            label = { Text("PIN") }, singleLine = true,
            visualTransformation = PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
            modifier = Modifier.fillMaxWidth()
        )
        vm.error?.let { Text(it, color = MaterialTheme.colorScheme.error) }
        TombolUtama("Buka", vm.loading) { vm.verifyPin(pin, onSuccess) }
        TextButton(onClick = onLogout) { Text("Lupa PIN? Keluar dan login ulang") }
    }
}