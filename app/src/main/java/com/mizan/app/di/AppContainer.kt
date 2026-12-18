package com.mizan.app.di

import android.content.Context
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.sqlite.db.SupportSQLiteDatabase
import com.mizan.app.data.local.AppDatabase
import com.mizan.app.repository.AppRepository
import com.mizan.app.repository.CurrencyRepository

class AppContainer(context: Context) {
    private val appContext = context.applicationContext

    val database: AppDatabase = Room.databaseBuilder(appContext, AppDatabase::class.java, "mizan.db")
        .fallbackToDestructiveMigration()
        .addCallback(object : RoomDatabase.Callback() {
            override fun onCreate(db: SupportSQLiteDatabase) {
                super.onCreate(db)
                db.execSQL("INSERT INTO accounts (name, balance, currency) VALUES ('نقدي', 0.0, 'YER')")
                val expense = listOf("طعام وشراب", "مواصلات", "فواتير", "سكن", "صحة", "تعليم", "ترفيه", "ملابس", "أخرى")
                for (n in expense) {
                    db.execSQL("INSERT INTO categories (name, type) VALUES ('$n', 'EXPENSE')")
                }
                val income = listOf("راتب", "مكافأة", "عمل حر", "أخرى")
                for (n in income) {
                    db.execSQL("INSERT INTO categories (name, type) VALUES ('$n', 'INCOME')")
                }
            }
        })
        .build()

    val repository = AppRepository(database)
    val currency = CurrencyRepository(appContext)
}
