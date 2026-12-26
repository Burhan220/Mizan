package com.mizan.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.mizan.app.data.local.entities.DebtType
import com.mizan.app.repository.convert
import com.mizan.app.ui.components.AppCard
import com.mizan.app.ui.components.CURRENCIES
import com.mizan.app.ui.components.ChipRow
import com.mizan.app.ui.components.LabeledRow
import com.mizan.app.ui.components.ScreenHeader
import com.mizan.app.ui.components.SectionTitle
import com.mizan.app.ui.components.money
import com.mizan.app.ui.components.monthStart
import com.mizan.app.viewmodel.MainViewModel

@Composable
fun DashboardScreen(vm: MainViewModel, onAccounts: () -> Unit, onAbout: () -> Unit, onAppearance: () -> Unit) {
    val accounts by vm.accounts.collectAsState()
    val expenses by vm.expenses.collectAsState()
    val incomes by vm.incomes.collectAsState()
    val debts by vm.debts.collectAsState()
    val rates by vm.rates.collectAsState()
    val display by vm.display.collectAsState()
    val start = remember { monthStart() }

    // مجموع قائمة (مبلغ، عملة) محوّلاً إلى عملة العرض، وnull إن نقص سعر
    fun total(items: List<Pair<Double, String>>): Double? {
        var t = 0.0
        for ((amount, cur) in items) {
            val v = convert(amount, cur, display, rates) ?: return null
            t += v
        }
        return t
    }

    val currencyOf = accounts.associate { it.id to it.currency }

    val balance = total(accounts.map { Pair(it.balance, it.currency) })
    val monthIncome = total(incomes.filter { it.date >= start }.map { Pair(it.amount, currencyOf[it.accountId] ?: display) })
    val monthExpense = total(expenses.filter { it.date >= start }.map { Pair(it.amount, currencyOf[it.accountId] ?: display) })
    val net = if (monthIncome != null && monthExpense != null) monthIncome - monthExpense else null
    val owedToMe = total(debts.filter { it.debt.type == DebtType.OwedToMe }.map { Pair(it.remaining, it.debt.currency) })
    val iOwe = total(debts.filter { it.debt.type == DebtType.Owe }.map { Pair(it.remaining, it.debt.currency) })

    fun show(v: Double?): String = if (v == null) "—" else money(v) + " " + display

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("ميزان")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            Text("عملة العرض", color = MaterialTheme.colorScheme.onSurfaceVariant)
            ChipRow(CURRENCIES, display) { vm.setDisplayCurrency(it) }

            AppCard {
                Text("إجمالي الرصيد", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(show(balance), style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
            }

            SectionTitle("هذا الشهر")
            AppCard {
                LabeledRow("الدخل", show(monthIncome))
                LabeledRow("المصروفات", show(monthExpense))
                LabeledRow("الصافي", show(net))
            }

            SectionTitle("الديون")
            AppCard {
                LabeledRow("ديون لي", show(owedToMe))
                LabeledRow("ديون عليّ", show(iOwe))
            }

            if (balance == null || monthIncome == null || monthExpense == null || owedToMe == null || iOwe == null) {
                Text(
                    "تنبيه: لا يتوفر سعر لبعض العملات، حدّث الأسعار من تبويب العملات.",
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(vertical = 8.dp)
                )
            }

            Row(Modifier.fillMaxWidth().padding(top = 8.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onAccounts, modifier = Modifier.weight(1f)) { Text("المحافظ والحسابات") }
                OutlinedButton(onClick = onAbout, modifier = Modifier.weight(1f)) { Text("حول التطبيق") }
            }
            OutlinedButton(onClick = onAppearance, modifier = Modifier.fillMaxWidth().padding(top = 8.dp)) { Text("🎨 المظهر والخط والألوان") }
        }
    }
}
