package com.mizan.app.data.local

import androidx.room.TypeConverter
import com.mizan.app.data.local.entities.DebtCategory
import com.mizan.app.data.local.entities.DebtType

class Converters {
    // DebtType
    @TypeConverter
    fun fromDebtType(value: DebtType?): String? = value?.name

    @TypeConverter
    fun toDebtType(value: String?): DebtType? = value?.let { DebtType.valueOf(it) }

    // DebtCategory
    @TypeConverter
    fun fromDebtCategory(value: DebtCategory?): String? = value?.name

    @TypeConverter
    fun toDebtCategory(value: String?): DebtCategory? = value?.let { DebtCategory.valueOf(it) }
}
