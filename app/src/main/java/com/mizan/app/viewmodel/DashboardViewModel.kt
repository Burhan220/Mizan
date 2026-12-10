package com.mizan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mizan.app.data.local.entities.DebtType
import com.mizan.app.repository.AppRepository
import kotlinx.coroutines.flow.Flow // تمت إضافة هذا الاستيراد
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.util.Calendar

data class DashboardState(
    val totalOwedToMe: Double = 0.0,
    val totalIowe: Double = 0.0,
    val netBalance: Double = 0.0,
    val expensesThisMonth: Double = 0.0
)

class DashboardViewModel(private val repo: AppRepository) : ViewModel() {

    private val monthRange: Pair<Long, Long> by lazy {
        val cal = Calendar.getInstance()
        cal.set(Calendar.DAY_OF_MONTH, 1)
        cal.set(Calendar.HOUR_OF_DAY, 0)
        cal.set(Calendar.MINUTE, 0)
        cal.set(Calendar.SECOND, 0)
        cal.set(Calendar.MILLISECOND, 0)
        val from = cal.timeInMillis
        val to = System.currentTimeMillis()
        from to to
    }

    // 🔥 الحل السحري: تحديد النوع Flow<Double?> بشكل صريح
    private val owedFlow: Flow<Double?> = repo.getTotalDebtByType(DebtType.OwedToMe)
    private val oweFlow: Flow<Double?> = repo.getTotalDebtByType(DebtType.Owe)
    private val expensesFlow: Flow<Double?> = repo.getTotalExpensesBetween(monthRange.first, monthRange.second)

    // إزالة الأنواع من الـ lambda لأن المترجم سيعرفها من الـ Flows أعلاه
    val state: StateFlow<DashboardState> = combine(owedFlow, oweFlow, expensesFlow) { owed, owe, expenses ->
        val o = owed ?: 0.0
        val w = owe ?: 0.0
        val e = expenses ?: 0.0
        DashboardState(
            totalOwedToMe = o,
            totalIowe = w,
            netBalance = o - w,
            expensesThisMonth = e
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = DashboardState()
    )
}
