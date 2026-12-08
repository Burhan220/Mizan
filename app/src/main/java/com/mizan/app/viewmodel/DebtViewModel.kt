package com.mizan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mizan.app.data.local.dao.DebtWithPayments
import com.mizan.app.data.local.entities.Debt
import com.mizan.app.data.local.entities.Payment
import com.mizan.app.repository.AppRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class DebtViewModel(private val repo: AppRepository) : ViewModel() {
    val debtsWithPayments: StateFlow<List<DebtWithPayments>> =
        repo.getAllDebtsWithPayments().stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), emptyList())

    fun addDebt(debt: Debt) = viewModelScope.launch { repo.addDebt(debt) }
    fun updateDebt(debt: Debt) = viewModelScope.launch { repo.updateDebt(debt) }
    fun deleteDebt(debt: Debt) = viewModelScope.launch { repo.deleteDebt(debt) }

    fun addPayment(payment: Payment) = viewModelScope.launch {
        if (payment.amount > 0.0) repo.addPayment(payment)
    }
    fun updatePayment(payment: Payment) = viewModelScope.launch { repo.updatePayment(payment) }
    fun deletePayment(payment: Payment) = viewModelScope.launch { repo.deletePayment(payment) }

    fun getRemainingForDebt(principal: Double, payments: List<Payment>): Double =
        (principal - payments.sumOf { it.amount }).coerceAtLeast(0.0)
}
