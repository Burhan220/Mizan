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
import com.mizan.app.ui.components.AppCard
import com.mizan.app.ui.components.CURRENCIES
import com.mizan.app.ui.components.ChipRow
import com.mizan.app.ui.components.ScreenHeader
import com.mizan.app.ui.components.TextField2
import com.mizan.app.ui.components.currencyName
import com.mizan.app.ui.components.money
import com.mizan.app.viewmodel.MainViewModel

@Composable
fun AccountsScreen(vm: MainViewModel, onBack: () -> Unit) {
    val accounts by vm.accounts.collectAsState()
    var showAdd by remember { mutableStateOf(false) }
    var toDelete by remember { mutableStateOf<Account?>(null) }

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("المحافظ والحسابات", onBack)
        Box(Modifier.weight(1f)) {
            LazyColumn(modifier = Modifier.fillMaxSize(), contentPadding = PaddingValues(12.dp)) {
                items(accounts, key = { it.id }) { a ->
                    AppCard {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text(a.name, fontWeight = FontWeight.Bold)
                            Text(money(a.balance) + " " + a.currency, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                        }
                        Text(currencyName(a.currency), color = MaterialTheme.colorScheme.onSurfaceVariant)
                        if (accounts.size > 1) {
                            TextButton(onClick = { toDelete = a }) { Text("حذف") }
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
        var name by remember { mutableStateOf("") }
        var balance by remember { mutableStateOf("0") }
        var currency by remember { mutableStateOf("YER") }
        var error by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showAdd = false },
            title = { Text("إضافة حساب") },
            text = {
                Column(Modifier.verticalScroll(rememberScrollState())) {
                    TextField2(name, { name = it }, "اسم الحساب (نقدي، بنك، محفظة...)")
                    TextField2(balance, { balance = it }, "الرصيد الافتتاحي", Modifier.padding(top = 8.dp))
                    Text("العملة", modifier = Modifier.padding(top = 8.dp))
                    ChipRow(CURRENCIES, currency) { currency = it }
                    if (error.isNotEmpty()) {
                        Text(error, color = MaterialTheme.colorScheme.error, modifier = Modifier.padding(top = 8.dp))
                    }
                }
            },
            confirmButton = {
                Button(onClick = {
                    val b = balance.trim().replace(',', '.').toDoubleOrNull()
                    if (name.isBlank()) { error = "أدخل اسم الحساب"; return@Button }
                    if (b == null) { error = "الرصيد غير صحيح"; return@Button }
                    vm.addAccount(name.trim(), b, currency)
                    showAdd = false
                }) { Text("حفظ") }
            },
            dismissButton = { TextButton(onClick = { showAdd = false }) { Text("إلغاء") } }
        )
    }

    val del = toDelete
    if (del != null) {
        AlertDialog(
            onDismissRequest = { toDelete = null },
            title = { Text("حذف الحساب؟") },
            text = { Text("تبقى عمليات هذا الحساب مسجلة، لكنه لن يظهر في القوائم.") },
            confirmButton = {
                Button(onClick = {
                    vm.deleteAccount(del)
                    toDelete = null
                }) { Text("حذف") }
            },
            dismissButton = { TextButton(onClick = { toDelete = null }) { Text("إلغاء") } }
        )
    }
}
