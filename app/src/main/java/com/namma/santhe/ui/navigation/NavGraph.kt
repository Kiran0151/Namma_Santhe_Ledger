package com.namma.santhe.ui.navigation

import androidx.compose.animation.*
import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.namma.santhe.ui.screens.customer.CustomerLedgerScreen
import com.namma.santhe.ui.screens.entry.QuickEntryScreen
import com.namma.santhe.ui.screens.home.HomeScreen
import com.namma.santhe.ui.screens.summary.DailySummaryScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object QuickEntry : Screen("entry?customerId={customerId}") {
        fun withCustomer(id: Int?): String = "entry?customerId=${id ?: -1}"
    }
    object CustomerLedger : Screen("customer/{customerId}") {
        fun create(id: Int): String = "customer/$id"
    }
    object DailySummary : Screen("summary")
}

@Composable
fun NavGraph(
    navController: NavHostController
) {
    NavHost(
        navController = navController,
        startDestination = Screen.Home.route,
        enterTransition = { fadeIn() },
        exitTransition = { fadeOut() },
        popEnterTransition = { fadeIn() },
        popExitTransition = { fadeOut() }
    ) {
        composable(route = Screen.Home.route) {
            HomeScreen(
                onNavigateToEntry = { customerId ->
                    navController.navigate(Screen.QuickEntry.withCustomer(customerId))
                },
                onNavigateToCustomer = { customerId ->
                    navController.navigate(Screen.CustomerLedger.create(customerId))
                },
                onNavigateToSummary = {
                    navController.navigate(Screen.DailySummary.route)
                }
            )
        }

        composable(
            route = Screen.QuickEntry.route,
            arguments = listOf(
                navArgument("customerId") {
                    type = NavType.IntType
                    defaultValue = -1
                }
            )
        ) {
            QuickEntryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(
            route = Screen.CustomerLedger.route,
            arguments = listOf(
                navArgument("customerId") {
                    type = NavType.IntType
                }
            )
        ) {
            CustomerLedgerScreen(
                onNavigateBack = { navController.popBackStack() },
                onNavigateToEntry = { customerId ->
                    navController.navigate(Screen.QuickEntry.withCustomer(customerId))
                }
            )
        }

        composable(route = Screen.DailySummary.route) {
            DailySummaryScreen(
                onNavigateBack = { navController.popBackStack() }
            )
        }
    }
}
