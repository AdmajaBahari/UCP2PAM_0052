package com.example.ucp2.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ucp2.data.local.TokenManager
import com.example.ucp2.ui.screen.HewanFormScreen
import com.example.ucp2.ui.screen.HewanListScreen
import com.example.ucp2.ui.screen.LoginScreen
import com.example.ucp2.ui.screen.RegisterScreen

@Composable
fun AppNavigation() {
    val navController = rememberNavController()
    val context = LocalContext.current

    // Kalau token sudah tersimpan, langsung ke daftar katalog (tidak perlu login ulang)
    val startDestination = remember {
        if (TokenManager(context).isLoggedIn()) Routes.HEWAN_LIST else Routes.LOGIN
    }

    // Dipakai tombol Keluar dan saat token ditolak server (401/403)
    val logout: () -> Unit = {
        TokenManager(context).clear()
        navController.navigate(Routes.LOGIN) {
            popUpTo(navController.graph.id) { inclusive = true }
        }
    }

    NavHost(navController = navController, startDestination = startDestination) {

        composable(Routes.LOGIN) {
            LoginScreen(
                onLoginSuccess = {
                    navController.navigate(Routes.HEWAN_LIST) {
                        popUpTo(Routes.LOGIN) { inclusive = true }
                    }
                },
                onNavigateToRegister = { navController.navigate(Routes.REGISTER) }
            )
        }

        composable(Routes.REGISTER) {
            RegisterScreen(
                onRegisterSuccess = { navController.popBackStack() },
                onNavigateToLogin = { navController.popBackStack() }
            )
        }

        composable(Routes.HEWAN_LIST) {
            HewanListScreen(
                onAddClick = { navController.navigate(Routes.HEWAN_ADD) },
                onEditClick = { id -> navController.navigate(Routes.hewanEdit(id)) },
                onLogout = logout
            )
        }

        composable(Routes.HEWAN_ADD) {
            HewanFormScreen(
                hewanId = null,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onLogout = logout
            )
        }

        composable(
            route = Routes.HEWAN_EDIT,
            arguments = listOf(navArgument("id") { type = NavType.IntType })
        ) { backStackEntry ->
            val id = backStackEntry.arguments?.getInt("id")
            HewanFormScreen(
                hewanId = id,
                onBack = { navController.popBackStack() },
                onSaved = { navController.popBackStack() },
                onLogout = logout
            )
        }
    }
}