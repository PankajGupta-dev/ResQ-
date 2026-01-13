package com.example.resq.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.example.resq.data.model.VitalType
import com.example.resq.ui.screen.DashboardScreen
import com.example.resq.ui.screen.VitalDetailScreen
import com.example.resq.ui.screen.SettingsScreen
import com.example.resq.ui.screen.ProfileScreen

sealed class Screen(val route: String) {
    object Dashboard : Screen("dashboard")
    data class VitalDetail(val type: VitalType) : Screen("vital_detail/${type.name}") {
        companion object {
            const val routeWithArg = "vital_detail/{vitalType}"
            fun getRoute(type: VitalType) = "vital_detail/${type.name}"
        }
    }
    object Emergency : Screen("emergency")
    object Settings : Screen("settings")
    object Profile : Screen("profile")
}

@Composable
fun NavGraph(
    navController: NavHostController,
    onThemeChange: ((Boolean) -> Unit)? = null
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Dashboard.route
    ) {
        composable(Screen.Dashboard.route) {
            DashboardScreen(navController = navController)
        }
        composable(
            route = Screen.VitalDetail.routeWithArg,
            arguments = listOf(
                navArgument("vitalType") {
                    type = NavType.StringType
                }
            )
        ) { backStackEntry ->
            val vitalTypeString = backStackEntry.arguments?.getString("vitalType") ?: "HEART_RATE"
            val vitalType = try {
                VitalType.valueOf(vitalTypeString)
            } catch (e: IllegalArgumentException) {
                VitalType.HEART_RATE
            }
            VitalDetailScreen(
                navController = navController,
                vitalType = vitalType
            )
        }
        composable(Screen.Settings.route) {
            SettingsScreen(
                navController = navController,
                onThemeChange = onThemeChange
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(navController = navController)
        }
    }
}

