package com.mizan.app.repository

import androidx.room.withTransaction
import com.mizan.app.data.local.AppDatabase
import com.mizan.app.data.local.entities.Account
import com.mizan.app.data.local.entities.Category
import com.mizan.app.data.local.entities.Debt
import com.mizan.app.data.local.entities.DebtWithPayments
import com.mizan.app.data.local.entities.Expense
import com.mizan.app.data.local.entities.Payment
import com.mizan.app.data.local.entities.Salary
import kotlinx.coroutines.flow.Flow

class AppRepository(private val db: AppDatabase) {

    val accounts: Flow<List<Account>> = db.accountDao().getAll()
    val categories: Flow<List<Category>> = db.categoryDao().getAll()
    val expenses: Flow<List<Expense>> = db.expenseDao().getAll()
    val incomes: Flow<List<Salary>> = db.salaryDao().getAll()
    val debts: Flow<List<DebtWithPayments>> = db.debtDao().getAllWithPayments()

    suspend fun addExpense(e: Expense) {
        db.withTransaction {
            db.expenseDao().insert(e)
            db.accountDao().adjust(e.accountId, -e.amount)
        }
    }

    suspend fun deleteExpense(e: Expense) {
        db.withTransaction {
            db.expenseDao().delete(e)
            db.accountDao().adjust(e.accountId, e.amount)
        }
    }

    suspend fun addIncome(s: Salary) {
        db.withTransaction {
            db.salaryDao().insert(s)
            db.accountDao().adjust(s.accountId, s.amount)
        }
    }

    suspend fun deleteIncome(s: Salary) {
        db.withTransaction {
            db.salaryDao().delete(s)
            db.accountDao().adjust(s.accountId, -s.amount)
        }
    }

    suspend fun addDebt(d: Debt) {
        db.debtDao().insert(d)
    }

    suspend fun deleteDebt(d: Debt) {
        db.debtDao().delete(d)
    }

    suspend fun addPayment(p: Payment) {
        db.paymentDao().insert(p)
    }

    suspend fun deletePayment(p: Payment) {
        db.paymentDao().delete(p)
    }

    suspend fun addAccount(a: Account) {
        db.accountDao().insert(a)
    }

    suspend fun deleteAccount(a: Account) {
        db.accountDao().delete(a)
    }
}
