package com.example.livingdatagarden.ui

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.livingdatagarden.ui.screens.DashboardScreen
import com.example.livingdatagarden.ui.screens.HomeScreen
import com.example.livingdatagarden.ui.screens.LoadingScreen

sealed class Screen(val route: String) {
    object Loading : Screen("loading")
    object Home : Screen("home")
    object Dashboard : Screen("dashboard")
}

@Composable
fun AppNav() {
    val vm: GardenViewModel = viewModel()
    val nav = rememberNavController()

    NavHost(navController = nav, startDestination = Screen.Loading.route) {

        composable(Screen.Loading.route) {
            LoadingScreen(
                onFinished = {
                    nav.navigate(Screen.Home.route) {
                        popUpTo(Screen.Loading.route) { inclusive = true }
                    }
                }
            )
        }

        composable(Screen.Home.route) {
            HomeScreen(
                vm = vm,
                onDashboard = { nav.navigate(Screen.Dashboard.route) }
            )
        }

        composable(Screen.Dashboard.route) {
            DashboardScreen(
                vm = vm,
                onHome = { nav.popBackStack() }
            )
        }
    }
}