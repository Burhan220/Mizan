package com.mizan.app.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.mizan.app.ui.screens.AboutScreen
import com.mizan.app.ui.screens.AccountsScreen
import com.mizan.app.ui.screens.AppearanceScreen
import com.mizan.app.ui.screens.CurrencyScreen
import com.mizan.app.ui.screens.DashboardScreen
import com.mizan.app.ui.screens.DebtsScreen
import com.mizan.app.ui.screens.ExpensesScreen
import com.mizan.app.ui.screens.IncomeScreen
import com.mizan.app.viewmodel.MainViewModel

@Composable
fun NavGraph(nav: NavHostController, vm: MainViewModel, modifier: Modifier = Modifier) {
    NavHost(navController = nav, startDestination = Dest.HOME, modifier = modifier) {
        composable(Dest.HOME) {
            DashboardScreen(
                vm,
                onAccounts = { nav.navigate(Dest.ACCOUNTS) },
                onAbout = { nav.navigate(Dest.ABOUT) },
                onAppearance = { nav.navigate(Dest.APPEARANCE) }
            )
        }
        composable(Dest.EXPENSES) { ExpensesScreen(vm) }
        composable(Dest.INCOME) { IncomeScreen(vm) }
        composable(Dest.DEBTS) { DebtsScreen(vm) }
        composable(Dest.CURRENCY) { CurrencyScreen(vm) }
        composable(Dest.ACCOUNTS) { AccountsScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Dest.APPEARANCE) { AppearanceScreen(vm, onBack = { nav.popBackStack() }) }
        composable(Dest.ABOUT) { AboutScreen(onBack = { nav.popBackStack() }) }
    }
}
