package com.mizan.app.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.mizan.app.MizanApplication
import com.mizan.app.data.local.entities.Account
import com.mizan.app.data.local.entities.Category
import com.mizan.app.data.local.entities.Debt
import com.mizan.app.data.local.entities.DebtWithPayments
import com.mizan.app.data.local.entities.Expense
import com.mizan.app.data.local.entities.Payment
import com.mizan.app.data.local.entities.Salary
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar

class MainViewModel(app: Application) : AndroidViewModel(app) {

    private val container = (app as MizanApplication).container
    private val repo = container.repository
    private val currency = container.currency

    val accounts: StateFlow<List<Account>> =
        repo.accounts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val categories: StateFlow<List<Category>> =
        repo.categories.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenses: StateFlow<List<Expense>> =
        repo.expenses.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val incomes: StateFlow<List<Salary>> =
        repo.incomes.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val debts: StateFlow<List<DebtWithPayments>> =
        repo.debts.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // المظهر (يُحفظ على الجهاز)
    private val uiPrefs = app.getSharedPreferences("mizan_prefs", Context.MODE_PRIVATE)
    val palette = MutableStateFlow(uiPrefs.getString("palette", "navygold") ?: "navygold")
    val fontId = MutableStateFlow(uiPrefs.getString("font", "tajawal") ?: "tajawal")
    val fontScale = MutableStateFlow(uiPrefs.getFloat("font_scale", 1.0f))

    fun setPalette(id: String) {
        uiPrefs.edit().putString("palette", id).apply()
        palette.value = id
    }

    fun setFont(id: String) {
        uiPrefs.edit().putString("font", id).apply()
        fontId.value = id
    }

    fun setFontScale(v: Float) {
        uiPrefs.edit().putFloat("font_scale", v).apply()
        fontScale.value = v
    }

    // العملات
    val rates = MutableStateFlow(currency.rates())
    val manualRates = MutableStateFlow(currency.manual())
    val updatedAt = MutableStateFlow(currency.updatedAt())
    val display = MutableStateFlow(currency.display())
    val busy = MutableStateFlow(false)
    val message = MutableStateFlow("")

    init {
        // تحديث تلقائي عند فتح التطبيق إن لم تتوفر أسعار
        if (currency.official().isEmpty()) refreshRates()
    }

    private fun reloadRates() {
        rates.value = currency.rates()
        manualRates.value = currency.manual()
        updatedAt.value = currency.updatedAt()
    }

    fun refreshRates() {
        viewModelScope.launch {
            busy.value = true
            val err = currency.refresh()
            reloadRates()
            message.value = err ?: "تم تحديث الأسعار"
            busy.value = false
        }
    }

    fun setManualRate(from: String, to: String, price: Double) {
        val err = currency.setManual(from, to, price)
        reloadRates()
        message.value = err ?: "تم حفظ السعر اليدوي"
    }

    fun clearManualRate(code: String) {
        currency.clearManual(code)
        reloadRates()
        message.value = "تم حذف السعر اليدوي"
    }

    fun setDisplayCurrency(code: String) {
        currency.setDisplay(code)
        display.value = code
    }

    fun clearMessage() {
        message.value = ""
    }

    // المصروفات
    fun addExpense(amount: Double, description: String, date: Long, accountId: Long, categoryId: Long) {
        viewModelScope.launch {
            repo.addExpense(Expense(amount = amount, description = description, date = date, accountId = accountId, categoryId = categoryId))
        }
    }

    fun deleteExpense(e: Expense) {
        viewModelScope.launch { repo.deleteExpense(e) }
    }

    // الدخل
    fun addIncome(amount: Double, source: String, date: Long, accountId: Long, note: String?) {
        val c = Calendar.getInstance()
        c.timeInMillis = date
        viewModelScope.launch {
            repo.addIncome(
                Salary(
                    amount = amount,
                    month = c.get(Calendar.MONTH) + 1,
                    year = c.get(Calendar.YEAR),
                    source = source,
                    accountId = accountId,
                    date = date,
                    note = note
                )
            )
        }
    }

    fun deleteIncome(s: Salary) {
        viewModelScope.launch { repo.deleteIncome(s) }
    }

    // الديون
    fun addDebt(d: Debt) {
        viewModelScope.launch { repo.addDebt(d) }
    }

    fun deleteDebt(d: Debt) {
        viewModelScope.launch { repo.deleteDebt(d) }
    }

    fun addPayment(debtId: Long, amount: Double, date: Long, notes: String?) {
        viewModelScope.launch { repo.addPayment(Payment(debtId = debtId, amount = amount, date = date, notes = notes)) }
    }

    fun deletePayment(p: Payment) {
        viewModelScope.launch { repo.deletePayment(p) }
    }

    // الحسابات
    fun addAccount(name: String, balance: Double, currency: String) {
        viewModelScope.launch { repo.addAccount(Account(name = name, balance = balance, currency = currency)) }
    }

    fun deleteAccount(a: Account) {
        viewModelScope.launch { repo.deleteAccount(a) }
    }
}
