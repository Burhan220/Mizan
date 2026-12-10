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
            // لا نمرر viewModel لأن الشاشة تجلبه بنفسها
            DashboardScreen(onNavigate = {}) 
        }
        composable(Destinations.EXPENSES) {
            ExpensesScreen(onNavigate = {})
        }
        composable(Destinations.DEBTS) {
            DebtsScreen(onNavigate = {})
        }
        composable(Destinations.CURRENCY) {
            // شاشة العملات هي الوحيدة التي تقبل تمرير الـ viewModel
            val viewModel: CurrencyViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            CurrencyScreen(viewModel)
        }
    }
}
