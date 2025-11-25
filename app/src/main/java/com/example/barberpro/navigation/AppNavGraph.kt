package com.example.barberpro.navigation

import androidx.compose.runtime.*
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.rememberNavController
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.barberpro.ui.screens.LoginScreen
import com.example.barberpro.ui.screens.RegisterScreen
import com.example.barberpro.ui.screens.RegisterAdminScreen
import com.example.barberpro.ui.screens.AdminHomeScreen
import com.example.barberpro.ui.screens.CustomerHomeScreen
import com.example.barberpro.ui.screens.SelectTimeScreen
import com.example.barberpro.ui.screens.BookingSummaryScreen
import com.example.barberpro.viewmodel.AuthViewModel
import com.example.barberpro.viewmodel.AuthUiState

@Composable
fun AppNavGraph() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = viewModel()
    val uiState by authViewModel.uiState.collectAsState()

    // Observe auth state and navigate accordingly
    LaunchedEffect(uiState) {
        when (uiState) {
            is AuthUiState.Success -> {
                val role = (uiState as AuthUiState.Success).user.role
                if (role == "admin") {
                    navController.navigate("admin_home") {
                        popUpTo("login") { inclusive = true }
                    }
                } else {
                    navController.navigate("customer_home") {
                        popUpTo("login") { inclusive = true }
                    }
                }
            }
            is AuthUiState.Idle -> {
                navController.navigate("login") {
                    popUpTo(navController.graph.startDestinationId) { inclusive = true }
                }
            }
            else -> {}
        }
    }

    NavHost(navController = navController, startDestination = "login") {
        composable("login") {
            LoginScreen(
                authViewModel = authViewModel,
                onLoginSuccess = {},
                onNavigateToRegister = { navController.navigate("register") },
                onNavigateToRegisterAdmin = { navController.navigate("register_admin") }
            )
        }

        composable("register") {
            RegisterScreen(
                authViewModel = authViewModel,
                onNavigateToSignIn = {
                    navController.navigate("login") {
                        popUpTo("register") { inclusive = true }
                    }
                }
            )
        }

        composable("register_admin") {
            RegisterAdminScreen(
                authViewModel = authViewModel,
                onNavigateToSignIn = {
                    navController.navigate("login") {
                        popUpTo("register_admin") { inclusive = true }
                    }
                }
            )
        }

        composable("admin_home") {
            AdminHomeScreen(
                viewModel = authViewModel,
                onLogout = {
                    authViewModel.signOut()
                }
            )
        }

        composable("customer_home") {
            CustomerHomeScreen(
                authViewModel = authViewModel,
                navController = navController,
                onLogout = {
                    authViewModel.signOut()
                }
            )
        }

        // Select Time Screen
        composable(
            route = "select_time/{serviceId}/{serviceName}/{serviceCategory}/{serviceDuration}/{servicePrice}/{capsterId}/{capsterName}",
            arguments = listOf(
                navArgument("serviceId") { type = NavType.StringType },
                navArgument("serviceName") { type = NavType.StringType },
                navArgument("serviceCategory") { type = NavType.StringType },
                navArgument("serviceDuration") { type = NavType.StringType },
                navArgument("servicePrice") { type = NavType.StringType },
                navArgument("capsterId") { type = NavType.StringType },
                navArgument("capsterName") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            SelectTimeScreen(
                navController = navController,
                serviceId = backStackEntry.arguments?.getString("serviceId") ?: "",
                serviceName = backStackEntry.arguments?.getString("serviceName") ?: "",
                serviceCategory = backStackEntry.arguments?.getString("serviceCategory") ?: "",
                serviceDuration = backStackEntry.arguments?.getString("serviceDuration") ?: "",
                servicePrice = backStackEntry.arguments?.getString("servicePrice") ?: "",
                capsterId = backStackEntry.arguments?.getString("capsterId") ?: "",
                capsterName = backStackEntry.arguments?.getString("capsterName") ?: ""
            )
        }

        // Booking Summary Screen
        composable(
            route = "booking_summary/{serviceId}/{serviceName}/{serviceCategory}/{serviceDuration}/{servicePrice}/{capsterId}/{capsterName}/{selectedDate}/{selectedTime}",
            arguments = listOf(
                navArgument("serviceId") { type = NavType.StringType },
                navArgument("serviceName") { type = NavType.StringType },
                navArgument("serviceCategory") { type = NavType.StringType },
                navArgument("serviceDuration") { type = NavType.StringType },
                navArgument("servicePrice") { type = NavType.StringType },
                navArgument("capsterId") { type = NavType.StringType },
                navArgument("capsterName") { type = NavType.StringType },
                navArgument("selectedDate") { type = NavType.StringType },
                navArgument("selectedTime") { type = NavType.StringType }
            )
        ) { backStackEntry ->
            BookingSummaryScreen(
                navController = navController,
                authViewModel = authViewModel,
                serviceId = backStackEntry.arguments?.getString("serviceId") ?: "",
                serviceName = backStackEntry.arguments?.getString("serviceName") ?: "",
                serviceCategory = backStackEntry.arguments?.getString("serviceCategory") ?: "",
                serviceDuration = backStackEntry.arguments?.getString("serviceDuration") ?: "",
                servicePrice = backStackEntry.arguments?.getString("servicePrice") ?: "",
                capsterId = backStackEntry.arguments?.getString("capsterId") ?: "",
                capsterName = backStackEntry.arguments?.getString("capsterName") ?: "",
                selectedDate = backStackEntry.arguments?.getString("selectedDate") ?: "",
                selectedTime = backStackEntry.arguments?.getString("selectedTime") ?: ""
            )
        }
    }
}