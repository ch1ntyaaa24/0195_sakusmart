@file:OptIn(ExperimentalMaterial3Api::class)

package com.example.sakusmart.ui

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavController
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.sakusmart.data.Repository
import com.example.sakusmart.viewmodel.*

private data class NavItem(val route: String, val label: String, val icon: ImageVector)

private val navItems = listOf(
    NavItem("dashboard", "Beranda", Icons.Default.Home),
    NavItem("transaksi", "Transaksi", Icons.Default.AccountBalanceWallet),
    NavItem("anggaran", "Anggaran", Icons.Default.PieChart),
    NavItem("kategori", "Kategori", Icons.Default.Category),
    NavItem("pengaturan", "Akun", Icons.Default.Settings)
)

private fun NavController.resetTo(route: String) {
    navigate(route) { popUpTo(graph.findStartDestination().id) { inclusive = true } }
}

@Composable
fun SakuSmartRoot(repo: Repository) {
    val factory = remember { VMFactory(repo) }
    val authVm: AuthViewModel = viewModel(factory = factory)
    val dashVm: DashboardViewModel = viewModel(factory = factory)
    val trxVm: TransaksiViewModel = viewModel(factory = factory)
    val agVm: AnggaranViewModel = viewModel(factory = factory)

    val nav = rememberNavController()
    val snackbar = remember { SnackbarHostState() }
    val expired by repo.sessionExpired.collectAsState()

    val resetSemua = { dashVm.clear(); trxVm.clear(); agVm.clear() }

    val start = remember {
        when {
            repo.session.token == null -> "login"
            repo.session.punyaPin -> "pin"
            else -> "dashboard"
        }
    }

    LaunchedEffect(Unit) { repo.messages.collect { snackbar.showSnackbar(it) } }

    val perluKunci by repo.kunciOtomatis.collectAsState()
    LaunchedEffect(perluKunci) {
        if (perluKunci) {
            repo.kunciOtomatis.value = false
            if (repo.session.token != null && repo.session.punyaPin) nav.resetTo("pin")
        }
    }
    LaunchedEffect(expired) {
        if (expired) {
            resetSemua()
            repo.notify("Sesi berakhir, silakan login kembali")
            nav.resetTo("login")
        }
    }

    val entry by nav.currentBackStackEntryAsState()
    val route = entry?.destination?.route
    val tampilBar = route in navItems.map { it.route }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            if (tampilBar) {
                NavigationBar {
                    navItems.forEach { item ->
                        NavigationBarItem(
                            selected = route == item.route,
                            onClick = {
                                nav.navigate(item.route) {
                                    popUpTo("dashboard") { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(item.icon, item.label) },
                            label = { Text(item.label) }
                        )
                    }
                }
            }
        }
    ) { pad ->
        NavHost(nav, startDestination = start, modifier = Modifier.padding(pad)) {
            composable("login") {
                LoginScreen(authVm, onSuccess = { nav.resetTo("dashboard") }, onRegister = { nav.navigate("register") })
            }
            composable("register") {
                RegisterScreen(authVm, onSuccess = { nav.resetTo("dashboard") }, onLogin = { nav.popBackStack() })
            }
            composable("pin") {
                PinScreen(
                    authVm,
                    onSuccess = { nav.resetTo("dashboard") },
                    onLogout = { authVm.logout(); resetSemua(); nav.resetTo("login") }
                )
            }
            composable("dashboard") { DashboardScreen(dashVm, authVm.nama) }
            composable("transaksi") {
                TransaksiScreen(trxVm, onAdd = { nav.navigate("form") }, onEdit = { nav.navigate("form?id=$it") })
            }
            composable(
                "form?id={id}",
                arguments = listOf(navArgument("id") { type = NavType.IntType; defaultValue = -1 })
            ) { e ->
                val id = e.arguments?.getInt("id") ?: -1
                FormTransaksiScreen(trxVm, if (id == -1) null else id) { nav.popBackStack() }
            }
            composable("anggaran") { AnggaranScreen(agVm) }
            composable("kategori") { KategoriScreen(trxVm) }
            composable("pengaturan") {
                PengaturanScreen(authVm) { authVm.logout(); resetSemua(); nav.resetTo("login") }
            }
        }
    }
}