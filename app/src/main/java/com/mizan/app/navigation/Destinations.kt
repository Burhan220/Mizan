package com.mizan.app.navigation

object Dest {
    const val HOME = "home"
    const val EXPENSES = "expenses"
    const val INCOME = "income"
    const val DEBTS = "debts"
    const val CURRENCY = "currency"
    const val ACCOUNTS = "accounts"
    const val ABOUT = "about"
    const val APPEARANCE = "appearance"

    // عناصر الشريط السفلي: المسار، العنوان، الأيقونة
    val bottom = listOf(
        Triple(HOME, "الرئيسية", "🏠"),
        Triple(EXPENSES, "المصروفات", "💸"),
        Triple(INCOME, "الدخل", "💰"),
        Triple(DEBTS, "الديون", "📒"),
        Triple(CURRENCY, "العملات", "💱")
    )
}
