package com.mizan.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizan.app.data.local.entities.Debt
import com.mizan.app.data.local.entities.DebtType
import com.mizan.app.data.local.entities.DebtWithPayments
import com.mizan.app.ui.components.AppCard
import com.mizan.app.ui.components.CURRENCIES
import com.mizan.app.ui.components.ChipBox
import com.mizan.app.ui.components.ChipRow
import com.mizan.app.ui.components.NumberField
import com.mizan.app.ui.components.ScreenHeader
import com.mizan.app.ui.components.TextField2
import com.mizan.app.ui.components.fmtDate
import com.mizan.app.ui.components.money
import com.mizan.app.ui.components.parseAmount
import com.mizan.app.ui.components.parseDate
import com.mizan.app.viewmodel.MainViewModel

@Composable
fun DebtsScreen(vm: MainViewModel) {
    val debts by vm.debts.collectAsState()
    var tab by remember { mutableStateOf(DebtType.OwedToMe) }
    var showAdd by remember { mutableStateOf(false) }
    var payFor by remember { mutableStateOf<DebtWithPayments?>(null) }
    var toDelete by remember { mutableStateOf<DebtWithPayments?>(null) }

    val list = debts.filter { it.debt.type == tab }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("الديون")
        Row(Modifier.padding(12.dp), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            ChipBox("ديون لي", tab == DebtType.OwedToMe) { tab = DebtType.OwedToMe }
            ChipBox("ديون عليّ", tab == DebtType.Owe) { tab = DebtType.Owe }
        }
        Box(Modifier.weight(1f)) {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
                if (list.isEmpty()) {
                    item {
                        Text(
                            "لا توجد ديون هنا. اضغط ＋ لإضافة دين.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
                items(list, key = { it.debt.id }) { d ->
                    val progress = if (d.debt.principal > 0.0) (d.paid / d.debt.principal).toFloat().coerceIn(0f, 1f) else 0f
                    AppCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(d.debt.name, fontWeight = FontWeight.Bold)
                            Text(money(d.debt.principal) + " " + d.debt.currency, fontWeight = FontWeight.Bold)
                        }
                        LinearProgressIndicator(progress = { progress }, modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp))
                        Text("المسدد: " + money(d.paid) + "  •  المتبقي: " + money(d.remaining) + " " + d.debt.currency)
                        Text(fmtDate(d.debt.date) + (if (d.debt.notes.isNullOrBlank()) "" else " • " + d.debt.notes), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        for (p in d.payments) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Text("دفعة " + fmtDate(p.date) + ": " + money(p.amount), color = MaterialTheme.colorScheme.onSurfaceVariant)
                                TextButton(onClick = { vm.deletePayment(p) }) { Text("✕") }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            OutlinedButton(onClick = { payFor = d }) { Text("إضافة دفعة") }
                            TextButton(onClick = { toDelete = d }) { Text("حذف") }
                        }
                    }
                }
            }
            FloatingActionButton(
                onClick = { showAdd = true },
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(16.dp)
            ) { Text("＋", fontSize = 24.sp) }
        }
    }

    if (showAdd) {
        AddDebtDialog(
            initialType = tab,
            onDismiss = { showAdd = false },
            onSave = { debt ->
                vm.addDebt(debt)
                showAdd = false
            }
        )
    }

    val pf = payFor
    if (pf != null) {
        AddPaymentDialog(
            onDismiss = { payFor = null },
            onSave = { amount, date, notes ->
                vm.addPayment(pf.debt.id, amount, date, notes)
                payFor = null
            }
        )
    }

    val del = toDelete
    if (del != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("حذف الدين؟") },
            text = { Text("سيُحذف الدين وكل دفعاته.") },
            confirmButton = {
                Button(onClick = {
                    vm.deleteDebt(del.debt)
                    toDelete = null
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun AddDebtDialog(initialType: DebtType, onDismiss: () -> Unit, onSave: (Debt) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(fmtDate(System.currentTimeMillis())) }
    var type by remember { mutableStateOf(initialType) }
    var currency by remember { mutableStateOf("YER") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة دين") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    ChipBox("لي", type == DebtType.OwedToMe) { type = DebtType.OwedToMe }
                    ChipBox("عليّ", type == DebtType.Owe) { type = DebtType.Owe }
                }
                TextField2(name, { name = it }, "اسم الشخص أو الجهة", Modifier.padding(top = 8.dp))
                NumberField(amount, { amount = it }, "المبلغ")
                Text("العملة", modifier = Modifier.padding(top = 8.dp))
                ChipRow(CURRENCIES, currency) { currency = it }
                TextField2(date, { date = it }, "التاريخ (YYYY-MM-DD)")
                TextField2(notes, { notes = it }, "ملاحظات (اختياري)")
                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val a = parseAmount(amount)
                val d = parseDate(date)
                if (name.isBlank()) { error = "أدخل الاسم"; return@Button }
                if (a == null) { error = "أدخل مبلغاً صحيحاً"; return@Button }
                if (d == null) { error = "التاريخ غير صحيح"; return@Button }
                onSave(
                    Debt(
                        name = name.trim(),
                        principal = a,
                        date = d,
                        notes = notes.trim().ifEmpty { null },
                        type = type,
                        currency = currency
                    )
                )
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}

@Composable
private fun AddPaymentDialog(onDismiss: () -> Unit, onSave: (Double, Long, String?) -> Unit) {
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(fmtDate(System.currentTimeMillis())) }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة دفعة") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                NumberField(amount, { amount = it }, "المبلغ")
                TextField2(date, { date = it }, "التاريخ (YYYY-MM-DD)")
                TextField2(notes, { notes = it }, "ملاحظات (اختياري)")
                if (error.isNotEmpty()) {
                    Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                }
            }
        },
        confirmButton = {
            Button(onClick = {
                val a = parseAmount(amount)
                val d = parseDate(date)
                if (a == null) { error = "أدخل مبلغاً صحيحاً"; return@Button }
                if (d == null) { error = "التاريخ غير صحيح"; return@Button }
                onSave(a, d, notes.trim().ifEmpty { null })
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
