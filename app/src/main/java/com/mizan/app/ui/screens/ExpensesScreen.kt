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
import com.mizan.app.data.local.entities.Expense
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
fun ExpensesScreen(vm: MainViewModel) {
    val expenses by vm.expenses.collectAsState()
    val accounts by vm.accounts.collectAsState()
    val categories by vm.categories.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Expense?>(null) }

    val expenseCategories = categories.filter { it.type == "EXPENSE" }
    val accountName = accounts.associate { it.id to it.name }
    val accountCur = accounts.associate { it.id to it.currency }
    val categoryName = categories.associate { it.id to it.name }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("المصروفات")
        Box(Modifier.weight(1f)) {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
                if (expenses.isEmpty()) {
                    item {
                        Text(
                            "لا توجد مصروفات بعد. اضغط ＋ لإضافة مصروف.",
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(24.dp)
                        )
                    }
                }
                items(expenses, key = { it.id }) { e ->
                    AppCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(e.description.ifBlank { categoryName[e.categoryId] ?: "مصروف" }, fontWeight = FontWeight.Bold)
                            Text(
                                "- " + money(e.amount) + " " + (accountCur[e.accountId] ?: ""),
                                color = MaterialTheme.colorScheme.error,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Text(
                            (categoryName[e.categoryId] ?: "-") + " • " + (accountName[e.accountId] ?: "-") + " • " + fmtDate(e.date),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        TextButton(onClick = { toDelete = e }) { Text("حذف") }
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
        AddExpenseDialog(
            accounts = accounts,
            categories = expenseCategories,
            onDismiss = { showAdd = false },
            onSave = { amount, desc, date, accId, catId ->
                vm.addExpense(amount, desc, date, accId, catId)
                showAdd = false
            }
        )
    }

    val del = toDelete
    if (del != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("حذف المصروف؟") },
            text = { Text("سيُعاد المبلغ إلى رصيد الحساب.") },
            confirmButton = {
                Button(onClick = {
                    vm.deleteExpense(del)
                    toDelete = null
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("إلغاء") } }
        )
    }
}

@Composable
private fun AddExpenseDialog(
    accounts: List<Account>,
    categories: List<Category>,
    onDismiss: () -> Unit,
    onSave: (Double, String, Long, Long, Long) -> Unit
) {
    var amount by remember { mutableStateOf("") }
    var desc by remember { mutableStateOf("") }
    var date by remember { mutableStateOf(fmtDate(System.currentTimeMillis())) }
    var accId by remember { mutableStateOf(accounts.firstOrNull()?.id ?: 0L) }
    var catId by remember { mutableStateOf(categories.firstOrNull()?.id ?: 0L) }
    var error by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة مصروف") },
        text = {
            Column(Modifier.verticalScroll(rememberScrollState())) {
                NumberField(amount, { amount = it }, "المبلغ")
                TextField2(desc, { desc = it }, "الوصف")
                TextField2(date, { date = it }, "التاريخ (YYYY-MM-DD)")
                Text("التصنيف", modifier = Modifier.padding(top = 8.dp))
                ChipRowOf(categories, { it.id == catId }, { it.name }) { catId = it.id }
                Text("الحساب", modifier = Modifier.padding(top = 8.dp))
                ChipRowOf(accounts, { it.id == accId }, { it.name + " (" + it.currency + ")" }) { accId = it.id }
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
                if (catId == 0L) { error = "اختر تصنيفاً"; return@Button }
                onSave(a, desc.trim(), d, accId, catId)
            }) { Text("حفظ") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
