package com.iwe.agentic.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.iwe.agentic.presentation.DashboardContent
import com.iwe.agentic.presentation.ui.botarmy.BotArmyScreen
import com.iwe.agentic.presentation.ui.dashboard.DashboardScreen
import com.iwe.agentic.presentation.ui.dashboard23.Dashboard23Screen

/**
 * App Navigation - Mengatur routing antar screen
 *
 * Rute baru (Full #22 + #23):
 * - "bot_army": Pasukan Bot #22 — Account Manager + kill switch.
 * - "dashboard23": Dashboard #23 — katalog, order, deposit manual, pengaturan.
 * - "debug_dump": Layar dump lama (DashboardContent di MainActivity.kt) —
 *   SEMENTARA untuk validasi selector Instagram (Tahap 1). HAPUS SEBELUM RILIS.
 *
 * PENTING: MainActivity WAJIB memanggil AppNavigation() sebagai entry point.
 * Kalau tidak, semua rute di sini jadi kode mati (bug PR #3).
 */
@Composable
fun AppNavigation() {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = "dashboard"
    ) {
        composable(route = "dashboard") {
            DashboardScreen(
                onSettingsClick = {
                    // TODO: Navigate ke settings screen
                    // navController.navigate("settings")
                },
                onAddBusinessClick = {
                    // TODO: Navigate ke add business screen
                    // navController.navigate("add_business")
                },
                onBotArmyClick = {
                    navController.navigate("bot_army")
                },
                onDashboard23Click = {
                    navController.navigate("dashboard23")
                },
                onDebugClick = {
                    navController.navigate("debug_dump")
                }
            )
        }

        composable(route = "debug_dump") {
            DashboardContent(
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = "bot_army") {
            BotArmyScreen(
                onBack = { navController.popBackStack() }
            )
        }

        composable(route = "dashboard23") {
            Dashboard23Screen(
                onBack = { navController.popBackStack() }
            )
        }

        // TODO: Tambahkan route lain di sini
        // composable(route = "settings") {
        //     SettingsScreen()
        // }

        // composable(route = "add_business") {
        //     AddBusinessScreen()
        // }
    }
}
