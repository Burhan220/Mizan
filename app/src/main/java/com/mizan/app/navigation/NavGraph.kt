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
            val viewModel: DashboardViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            DashboardScreen(viewModel = viewModel, onNavigate = {}) // أضفنا onNavigate فارغة
        }
        composable(Destinations.EXPENSES) {
            val viewModel: ExpenseViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            ExpensesScreen(viewModel = viewModel, onNavigate = {}) // أضفنا onNavigate فارغة
        }
        composable(Destinations.DEBTS) {
            val viewModel: DebtViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            DebtsScreen(viewModel = viewModel, onNavigate = {}) // أضفنا onNavigate فارغة
        }
        composable(Destinations.CURRENCY) {
            val viewModel: CurrencyViewModel = androidx.lifecycle.viewmodel.compose.viewModel(factory = factory)
            CurrencyScreen(viewModel)
        }
    }
}
