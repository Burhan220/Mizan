package com.mizan.app.data.local.entities

import androidx.room.Embedded
import androidx.room.Relation

data class DebtWithPayments(
    @Embedded val debt: Debt,
    @Relation(parentColumn = "id", entityColumn = "debtId")
    val payments: List<Payment>
) {
    val paid: Double get() = payments.sumOf { it.amount }
    val remaining: Double get() = debt.principal - paid
}
