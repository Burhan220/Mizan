package com.mizan.app.repository
import com.mizan.app.data.local.entities.DebtType

import com.mizan.app.data.local.AppDatabase
import com.mizan.app.data.local.dao.DebtWithPayments
import com.mizan.app.data.local.entities.*
import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {

    // --- المصروفات (Expenses) ---
    fun getAllExpenses(): Flow<List<Expense>> = db.expenseDao().getAllExpenses()
    suspend fun insertExpense(expense: Expense) = db.expenseDao().insertExpense(expense)
    suspend fun deleteExpense(expense: Expense) = db.expenseDao().deleteExpense(expense)
    fun getTotalExpenses(): Flow<Double?> = db.expenseDao().getTotalExpenses()

    // --- المحافظ (Accounts) ---
    fun getAllAccounts(): Flow<List<Account>> = db.accountDao().getAllAccounts()
    suspend fun insertAccount(account: Account) = db.accountDao().insertAccount(account)
    suspend fun updateAccountBalance(accountId: Long, amount: Double) =
        db.accountDao().updateBalance(accountId, amount)

    // --- التصنيفات (Categories) ---
    fun getAllCategories(): Flow<List<Category>> = db.categoryDao().getAllCategories()
    fun getCategoriesByType(type: String): Flow<List<Category>> =
        db.categoryDao().getCategoriesByType(type)
    suspend fun insertCategory(category: Category) = db.categoryDao().insertCategory(category)

    // --- الرواتب (Salaries) ---
    fun getAllSalaries(): Flow<List<Salary>> = db.salaryDao().getAllSalaries()
    suspend fun insertSalary(salary: Salary) = db.salaryDao().insertSalary(salary)
    suspend fun addSalary(salary: Salary) = db.salaryDao().insertSalary(salary)

    // --- الديون (Debts) ---
    fun getAllDebtsWithPayments(): Flow<List<DebtWithPayments>> =
        db.debtDao().getAllDebtsWithPayments()
    suspend fun insertDebt(debt: Debt) = db.debtDao().insertDebt(debt)
    suspend fun addDebt(debt: Debt) = db.debtDao().insertDebt(debt)

    // --- الدفعات (Payments) ---
    suspend fun addPayment(payment: Payment) = db.paymentDao().insertPayment(payment)

    fun getTotalExpensesBetween(from: Long, to: Long): Flow<Double?> =
        db.expenseDao().getTotalExpensesBetween(from, to)

    fun getTotalDebtByType(type: DebtType): Flow<Double?> =
        db.debtDao().getTotalDebtByType(type)
}
