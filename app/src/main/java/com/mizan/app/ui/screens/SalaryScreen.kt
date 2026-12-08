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
import com.mizan.app.data.local.entities.Salary
import com.mizan.app.di.AppModule
import com.mizan.app.viewmodel.SalaryViewModel
import com.mizan.app.viewmodel.ViewModelFactory
import java.util.Calendar

@Composable
fun SalaryScreen(onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    val vm: SalaryViewModel = viewModel(factory = ViewModelFactory(AppModule.provideRepository(context)))
    val salaries by vm.salaries.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var amount by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("") }
    val calendar = remember { Calendar.getInstance() }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("الدخل والرواتب", style = MaterialTheme.typography.h5)
        Spacer(Modifier.height(8.dp))
        Text("إجمالي الدخل المسجل: %.2f".format(salaries.sumOf { it.amount }))
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(salaries, key = { it.id }) { salary ->
                Row(Modifier.fillMaxWidth().padding(vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Column(Modifier.weight(1f)) {
                        Text(salary.source, style = MaterialTheme.typography.subtitle1)
                        Text("%02d/%d".format(salary.month, salary.year), style = MaterialTheme.typography.body2)
                    }
                    Text("%.2f".format(salary.amount))
                    TextButton(onClick = { vm.deleteSalary(salary) }) { Text("حذف") }
                }
                Divider()
            }
        }
        Button(onClick = { amount = ""; source = ""; showAdd = true }, modifier = Modifier.fillMaxWidth()) {
            Text("إضافة دخل")
        }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إضافة دخل") },
            text = {
                Column {
                    OutlinedTextField(amount, { amount = it }, label = { Text("المبلغ") }, singleLine = true)
                    OutlinedTextField(source, { source = it }, label = { Text("مصدر الدخل") }, singleLine = true)
                    Text("سيُسجل الدخل للشهر الحالي")
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = amount.toDoubleOrNull()
                    if (value != null && value > 0.0) {
                        vm.addSalary(Salary(amount = value, month = calendar.get(Calendar.MONTH) + 1,
                            year = calendar.get(Calendar.YEAR), source = source.ifBlank { "دخل" }))
                        showAdd = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }
}
