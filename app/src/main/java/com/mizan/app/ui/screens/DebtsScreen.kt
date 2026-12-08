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
import com.mizan.app.data.local.dao.DebtWithPayments
import com.mizan.app.data.local.entities.Debt
import com.mizan.app.data.local.entities.DebtType
import com.mizan.app.data.local.entities.Payment
import com.mizan.app.di.AppModule
import com.mizan.app.viewmodel.DebtViewModel
import com.mizan.app.viewmodel.ViewModelFactory

@Composable
fun DebtsScreen(onNavigate: (String) -> Unit = {}) {
    val context = LocalContext.current
    val vm: DebtViewModel = viewModel(factory = ViewModelFactory(AppModule.provideRepository(context)))
    val debts by vm.debtsWithPayments.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var showPaymentFor by remember { mutableStateOf<DebtWithPayments?>(null) }
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var direction by remember { mutableStateOf(DebtType.OwedToMe) }
    var paymentAmount by remember { mutableStateOf("") }

    val owedToMe = debts.filter { it.debt.type == DebtType.OwedToMe }.sumOf {
        (it.debt.principal - it.payments.sumOf { payment -> payment.amount }).coerceAtLeast(0.0)
    }
    val iOwe = debts.filter { it.debt.type == DebtType.Owe }.sumOf {
        (it.debt.principal - it.payments.sumOf { payment -> payment.amount }).coerceAtLeast(0.0)
    }

    Column(Modifier.fillMaxSize().padding(16.dp)) {
        Text("الديون", style = MaterialTheme.typography.h5)
        Spacer(Modifier.height(8.dp))
        Text("المتبقي لي: %.2f".format(owedToMe))
        Text("المتبقي عليّ: %.2f".format(iOwe))
        Spacer(Modifier.height(12.dp))
        LazyColumn(Modifier.weight(1f)) {
            items(debts, key = { it.debt.id }) { item ->
                val remaining = (item.debt.principal - item.payments.sumOf { it.amount }).coerceAtLeast(0.0)
                Column(Modifier.fillMaxWidth().padding(vertical = 8.dp)) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column(Modifier.weight(1f)) {
                            Text(item.debt.name, style = MaterialTheme.typography.subtitle1)
                            Text(if (item.debt.type == DebtType.OwedToMe) "دين لي" else "دين عليّ")
                            Text("المتبقي: %.2f".format(remaining))
                        }
                        TextButton(onClick = { showPaymentFor = item; paymentAmount = "" }) { Text("دفعة") }
                        TextButton(onClick = { vm.deleteDebt(item.debt) }) { Text("حذف") }
                    }
                    item.payments.forEach { payment ->
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                            Text("دفعة: %.2f".format(payment.amount))
                            Spacer(Modifier.width(8.dp))
                            TextButton(onClick = { vm.deletePayment(payment) }) { Text("حذف الدفعة") }
                        }
                    }
                }
                Divider()
            }
        }
        Button(onClick = { name = ""; amount = ""; direction = DebtType.OwedToMe; showAdd = true },
            modifier = Modifier.fillMaxWidth()) { Text("إضافة دين") }
    }

    if (showAdd) {
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("تسجيل دين") },
            text = {
                Column {
                    OutlinedTextField(name, { name = it }, label = { Text("اسم الشخص") }, singleLine = true)
                    OutlinedTextField(amount, { amount = it }, label = { Text("المبلغ") }, singleLine = true)
                    Row {
                        TextButton(onClick = { direction = DebtType.OwedToMe }) {
                            Text(if (direction == DebtType.OwedToMe) "✓ دين لي" else "دين لي")
                        }
                        TextButton(onClick = { direction = DebtType.Owe }) {
                            Text(if (direction == DebtType.Owe) "✓ دين عليّ" else "دين عليّ")
                        }
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = amount.toDoubleOrNull()
                    if (name.isNotBlank() && value != null && value > 0.0) {
                        vm.addDebt(Debt(name = name.trim(), principal = value,
                            date = System.currentTimeMillis(), type = direction))
                        showAdd = false
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }

    showPaymentFor?.let { selected ->
        AlertDialog(
            onDismissRequest = { showPaymentFor = null },
            title = { Text("تسجيل دفعة") },
            text = {
                Column {
                    Text(selected.debt.name)
                    OutlinedTextField(paymentAmount, { paymentAmount = it },
                        label = { Text("مبلغ الدفعة") }, singleLine = true)
                }
            },
            confirmButton = {
                TextButton(onClick = {
                    val value = paymentAmount.toDoubleOrNull()
                    if (value != null && value > 0.0) {
                        vm.addPayment(Payment(debtId = selected.debt.id, amount = value,
                            date = System.currentTimeMillis()))
                        showPaymentFor = null
                    }
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showPaymentFor = null }) { Text("إلغاء") } }
        )
    }
}
