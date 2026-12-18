package com.mizan.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Transaction
import com.mizan.app.data.local.entities.Debt
import com.mizan.app.data.local.entities.DebtWithPayments
import kotlinx.coroutines.flow.Flow

@Dao
interface DebtDao {
    @Transaction
    @Query("SELECT * FROM debts ORDER BY createdAt DESC")
    fun getAllWithPayments(): Flow<List<DebtWithPayments>>

    @Insert
    suspend fun insert(debt: Debt): Long

    @Delete
    suspend fun delete(debt: Debt)
}
