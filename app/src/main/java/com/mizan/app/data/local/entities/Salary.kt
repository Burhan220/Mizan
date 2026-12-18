package com.mizan.app.data.local.entities

import androidx.room.Entity
import androidx.room.PrimaryKey

// الدخل (راتب، مكافأة، عمل حر ...)
@Entity(tableName = "salaries")
data class Salary(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val month: Int, // 1..12
    val year: Int,
    val source: String = "راتب",
    val createdAt: Long = System.currentTimeMillis(),
    val accountId: Long = 0,
    val date: Long = System.currentTimeMillis(),
    val note: String? = null
)
