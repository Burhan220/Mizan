package com.mizan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mizan.app.data.local.entities.DebtType
import com.mizan.app.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class DashboardState(
    val totalOwedToMe: Double = 0.0,
    val totalIowe: Double = 0.0,
    val netBalance: Double = 0.0,
    val expensesThisMonth: Double = 0.0,
    val incomeThisMonth: Double = 0.0
)

class DashboardViewModel(private val repo: AppRepository) : ViewModel() {

    private val monthSnapshot = Calendar.getInstance()
    private val monthRange: Pair<Long, Long> = run {
        val start = (monthSnapshot.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, 1)
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val end = (monthSnapshot.clone() as Calendar).apply {
            set(Calendar.DAY_OF_MONTH, getActualMaximum(Calendar.DAY_OF_MONTH))
            set(Calendar.HOUR_OF_DAY, 23)
            set(Calendar.MINUTE, 59)
            set(Calendar.SECOND, 59)
            set(Calendar.MILLISECOND, 999)
        }.timeInMillis
        start to end
    }

    private val owedFlow = repo.getOutstandingDebtByType(DebtType.OwedToMe)
    private val oweFlow = repo.getOutstandingDebtByType(DebtType.Owe)
    private val expensesFlow =
        repo.getTotalExpensesBetween(monthRange.first, monthRange.second)
    private val incomeFlow = repo.getTotalIncomeForMonth(
        monthSnapshot.get(Calendar.MONTH) + 1,
        monthSnapshot.get(Calendar.YEAR)
    )

    val state: StateFlow<DashboardState> =
        combine(owedFlow, oweFlow, expensesFlow, incomeFlow) { owed, owe, expenses, income ->
            DashboardState(
                totalOwedToMe = owed,
                totalIowe = owe,
                netBalance = owed - owe,
                expensesThisMonth = expenses,
                incomeThisMonth = income
            )
        }.stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = DashboardState()
        )
}
