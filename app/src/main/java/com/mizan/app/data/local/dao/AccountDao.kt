package com.mizan.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.mizan.app.data.local.entities.Account
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM accounts ORDER BY id ASC")
    fun getAll(): Flow<List<Account>>

    @Insert
    suspend fun insert(account: Account): Long

    @Delete
    suspend fun delete(account: Account)

    @Query("UPDATE accounts SET balance = balance + :delta WHERE id = :id")
    suspend fun adjust(id: Long, delta: Double)
}
