package com.mizan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mizan.app.data.local.entities.Account
import com.mizan.app.data.local.entities.Category
import com.mizan.app.data.local.entities.Expense
import com.mizan.app.repository.AppRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class ExpenseViewModel(private val repository: AppRepository) : ViewModel() {

    val expenses = repository.getAllExpenses()
    val accounts = repository.getAllAccounts()
    val categories = repository.getAllCategories()

    private val _isSaved = MutableStateFlow(false)
    val isSaved: StateFlow<Boolean> = _isSaved.asStateFlow()

    fun addExpense(amount: Double, description: String, accountId: Long, categoryId: Long) {
        viewModelScope.launch {
            val expense = Expense(
                amount = amount,
                description = description,
                date = System.currentTimeMillis(),
                accountId = accountId,
                categoryId = categoryId
            )
            repository.insertExpense(expense)
            // خصم المبلغ من المحفظة
            repository.updateAccountBalance(accountId, -amount)
            _isSaved.value = true
        }
    }

    fun resetSavedState() {
        _isSaved.value = false
    }
}
