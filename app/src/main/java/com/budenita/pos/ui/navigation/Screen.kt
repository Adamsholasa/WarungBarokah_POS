package com.budenita.pos.ui.navigation

/**
 * Daftar rute navigasi aplikasi POS Warung Barokah Bu'de Nita.
 */
sealed class Screen(val route: String) {
    data object Splash : Screen("splash")
    data object Login : Screen("login")
    data object Register : Screen("register")
    data object ForgotPassword : Screen("forgot_password")
    data object MainShell : Screen("main_shell")
    data object RiwayatTransaksi : Screen("riwayat_transaksi")
}

enum class MainTab(val route: String, val label: String) {
    KASIR("tab_kasir", "Kasir"),
    MENU("tab_menu", "Menu"),
    PENGELUARAN("tab_pengeluaran", "Pengeluaran"),
    REKAP("tab_rekap", "Rekap")
}
