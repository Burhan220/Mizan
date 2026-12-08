package com.mizan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.mizan.app.data.local.entities.Expense
import com.mizan.app.di.AppModule
import com.mizan.app.viewmodel.ExpenseViewModel
import com.mizan.app.viewmodel.ViewModelFactory

@Composable
fun ExpensesScreen(onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    val vm: ExpenseViewModel = viewModel(factory = ViewModelFactory(AppModule.provideRepository(context)))
    val expenses by vm.expenses.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }
    val total = expenses.sumOf { it.amount }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("المصروفات", style = MaterialTheme.typography.h5)
        Spacer(Modifier.height(8.dp))
        Text("إجمالي المصروفات المسجلة: %.2f".format(total))
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(expenses, key = { it.id }) { expense ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(expense.category.name, style = MaterialTheme.typography.subtitle1)
                        Text(expense.notes.orEmpty(), style = MaterialTheme.typography.body2)
                    }
                    Text("%.2f".format(expense.amount))
                    TextButton(onClick = { vm.deleteExpense(expense) }) { Text("حذف") }
                }
                Divider()
            }
        }
        Button(onClick = { amount = ""; notes = ""; showAdd = true }, modifier = Modifier.fillMaxWidth()) {
            Text("إضافة مصروف")
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("مصروف جديد") },
            text = {
                Column {
                    OutlinedTextField(amount, { amount = it }, label = { Text("المبلغ") }, singleLine = true)
                    OutlinedTextField(notes, { notes = it }, label = { Text("البيان (اختياري)") })
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = amount.toDoubleOrNull()
                    if (value != null && value > 0.0) {
                        vm.addExpense(Expense(amount = value, date = System.currentTimeMillis(), notes = notes.ifBlank { null }))
                        showAdd = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }
}
