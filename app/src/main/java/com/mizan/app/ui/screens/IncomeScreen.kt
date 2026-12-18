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
import androidx.compose.material3.MaterialTheme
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
import com.mizan.app.data.local.entities.Account
import com.mizan.app.data.local.entities.Category
import com.mizan.app.data.local.entities.Salary
import com.mizan.app.ui.components.AppCard
import com.mizan.app.ui.components.ChipRowOf
import com.mizan.app.ui.components.NumberField
import com.mizan.app.ui.components.ScreenHeader
import com.mizan.app.ui.components.TextField2
import com.mizan.app.ui.components.fmtDate
import com.mizan.app.ui.components.money
import com.mizan.app.ui.components.parseAmount
import com.mizan.app.ui.components.parseDate
import com.mizan.app.viewmodel.MainViewModel

@Composable
fun IncomeScreen(vm: MainViewModel) {
    val incomes by vm.incomes.collectAsState()
    val accounts by vm.accounts.collectAsState()
    val categories by vm.categories.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Salary?>(null) }

    val incomeCategories = categories.filter { it.type == "INCOME" }
    val accountName = accounts.associate { it.id to it.name }
    val accountCur = accounts.associate { it.id to it.currency }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("الدخل")
        Box(Modifier.weight(1f)) {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
                if (incomes.isEmpty()) {
                    item {
                        Text(
                            "لا يوجد دخل مسجل بعد. اضغط ＋ لإضافة دخل.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
                items(incomes, key = { it.id }) { s ->
                    AppCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(s.source, fontWeight = FontWeight.Bold)
                            Text(
                                "+ " + money(s.amount) + " " + (accountCur[s.accountId] ?: ""),
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            (accountName[s.accountId] ?: "-") + " • " + fmtDate(s.date) + (if (s.note.isNullOrBlank()) "" else " • " + s.note),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { toDelete = s }) { Text("حذف") }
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
        AddIncomeDialog(
            accounts = accounts,
            categories = incomeCategories,
            onDismiss = { showAdd = false },
            onSave = { amount, source, date, accId, note ->
                vm.addIncome(amount, source, date, accId, note)
                showAdd = false
            }
        )
    }

    val del = toDelete
    if (del != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("حذف الدخل؟") },
            text = { Text("سيُخصم المبلغ من رصيد الحساب.") },
            confirmButton = {
                Button(onClick = {
                    vm.deleteIncome(del)
                    toDelete = null
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun AddIncomeDialog(
    accounts: List<Account>,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Double, String, Long, Long, String?) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(fmtDate(System.currentTimeMillis())) }
    var accId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }
    var source by remember { mutableStateOf(categories.firstOrNull()?.name ?: "راتب") }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة دخل") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                NumberField(amount, { amount = it }, "المبلغ")
                TextField2(date, { date = it }, "التاريخ (YYYY-MM-DD)")
                Text("المصدر", modifier = Modifier.padding(top = 8.dp))
                ChipRowOf(categories, { it.name == source }, { it.name }) { source = it.name }
                Text("الحساب", modifier = Modifier.padding(top = 8.dp))
                ChipRowOf(accounts, { it.id == accId }, { it.name + " (" + it.currency + ")" }) { accId = it.id }
                TextField2(note, { note = it }, "ملاحظة (اختياري)", Modifier.padding(top = 8.dp))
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
                if (accId == 0L) { error = "أضف حساباً أولاً"; return@Button }
                onSave(a, source, d, accId, note.trim().ifEmpty { null })
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
