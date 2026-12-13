package com.mizan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mizan.app.data.local.entities.DebtType
import com.mizan.app.repository.AppRepository
import kotlinx.coroutines.flow.*
import java.util.Calendar

data class DashboardState(
    val totalOwedToMe: Double = 0.0,
    val totalIowe: Double = 0.0,
    val netBalance: Double = 0.0,
    val expensesThisMonth: Double = 0.0,
    val totalIncome: Double = 0.0 // أضفنا حقل الدخل
)

class DashboardViewModel(private val repo: AppRepository) : ViewModel() {

    private val owedFlow = repo.getTotalDebtByType(DebtType.OwedToMe)
    private val oweFlow = repo.getTotalDebtByType(DebtType.Owe)
    private val expensesFlow = repo.getTotalExpenses() // نجلب كل المصروفات
    private val salariesFlow = repo.getAllSalaries() // نجلب كل الرواتب

    val state: StateFlow<DashboardState> = combine(owedFlow, oweFlow, expensesFlow, salariesFlow) { owed: Double?, owe: Double?, expenses: Double?, salaries: List<com.mizan.app.data.local.entities.Salary> ->
        
        val o = owed ?: 0.0
        val w = owe ?: 0.0
        val e = expenses ?: 0.0
        val totalSalary = salaries.sumOf { it.amount } // جمع كل الرواتب

        // المعادلة الاحترافية للرصيد: (الرواتب - المصروفات) + (المستحق لي - المستحق علي)
        val finalBalance = (totalSalary - e) + (o - w)

        DashboardState(
            totalOwedToMe = o,
            totalIowe = w,
            netBalance = finalBalance,
            expensesThisMonth = e,
            totalIncome = totalSalary
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardState()
    )
}
