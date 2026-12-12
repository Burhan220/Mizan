package com.mizan.app.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mizan.app.ui.screens.*
import com.mizan.app.viewmodel.*
import com.mizan.app.repository.AppRepository

@Composable
fun MizanNavGraph(
    navController: NavHostController,
    repository: AppRepository,
    modifier: Modifier = Modifier
) {
    val factory = ViewModelFactory(repository)

    NavHost(navController = navController, startDestination = Destinations.DASHBOARD, modifier = modifier) {
        composable(Destinations.DASHBOARD) {
            DashboardScreen(onNavigate = { route -> navController.navigate(route) })
        }
        composable(Destinations.EXPENSES) {
            ExpensesScreen(onNavigate = {})
        }
        composable(Destinations.DEBTS) {
            DebtsScreen(onNavigate = {})
        }
        composable(Destinations.SALARY) {
            SalaryScreen(onNavigate = {}) // 🔥 إضافة شاشة الراتب هنا
        }
        composable(Destinations.CURRENCY) {
            val viewModel: CurrencyViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            CurrencyScreen(viewModel)
        }
        composable("about") {
            AboutScreen()
        }
    }
}
