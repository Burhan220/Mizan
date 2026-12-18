package com.mizan.app.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import com.mizan.app.data.local.entities.Salary
import kotlinx.coroutines.flow.Flow

@Dao
interface SalaryDao {
    @Query("SELECT * FROM salaries ORDER BY date DESC, id DESC")
    fun getAll(): Flow<List<Salary>>

    @Insert
    suspend fun insert(salary: Salary): Long

    @Delete
    suspend fun delete(salary: Salary)
}
