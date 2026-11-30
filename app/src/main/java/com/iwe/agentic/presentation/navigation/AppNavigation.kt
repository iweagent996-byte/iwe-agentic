package com.iwe.agentic.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.iwe.agentic.presentation.ui.dashboard.DashboardScreen

/**
 * App Navigation - Mengatur routing antar screen
 *
 * TODO: Tambahkan screen lain saat sudah dibuat
 * - PermissionScreen
 * - SettingsScreen
 * - AgentDetailScreen
 * - BusinessScreen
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
                }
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