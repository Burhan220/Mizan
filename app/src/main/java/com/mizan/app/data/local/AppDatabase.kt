package com.mizan.app.data.local

import androidx.room.Database
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.mizan.app.data.local.dao.*
import com.mizan.app.data.local.entities.*

@Database(
    entities = [
        Expense::class,
        Salary::class,
        Debt::class,
        Payment::class,
        Account::class,
        Category::class
    ],
    version = 2,
    exportSchema = false
)
@TypeConverters(Converters::class)
abstract class AppDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun salaryDao(): SalaryDao
    abstract fun debtDao(): DebtDao
    abstract fun paymentDao(): PaymentDao
    abstract fun accountDao(): AccountDao      // تمت الإضافة
    abstract fun categoryDao(): CategoryDao    // تمت الإضافة
}
