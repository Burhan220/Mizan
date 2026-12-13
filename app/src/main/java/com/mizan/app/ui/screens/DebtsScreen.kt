package com.mizan.app.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizan.app.ui.theme.*

@Composable
fun DebtsScreen(onNavigate: (String) -> Unit = {}) {
    // بيانات تجريبية (لاحقاً سنربطها بقاعدة البيانات)
    var debts by remember { mutableStateOf(listOf<Pair<String, Double>>()) }
    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }, containerColor = PrimaryBlue, contentColor = CardWhite) {
                Icon(Icons.Default.Add, contentDescription = "إضافة دين")
            }
        },
        containerColor = BackgroundLight
    ) { padding ->
        Column(modifier = Modifier.fillMaxSize().padding(padding).padding(16.dp)) {
            Text("سجل الديون", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark)
            Spacer(modifier = Modifier.height(8.dp))
            Text("تتبع الأموال التي لك أو التي عليك", color = TextGray)
            Spacer(modifier = Modifier.height(16.dp))

            if (debts.isEmpty()) {
                Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("لا توجد ديون مسجلة. اضغط + للإضافة", color = TextGray)
                }
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    items(debts) { (person, amount) ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = CardWhite),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Row(modifier = Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                                Box(
                                    modifier = Modifier.size(40.dp).clip(RoundedCornerShape(8.dp)).background(PrimaryBlue.copy(alpha = 0.1f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.Default.Person, contentDescription = null, tint = PrimaryBlue)
                                }
                                Spacer(modifier = Modifier.width(16.dp))
                                Text(person, fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.weight(1f))
                                Text("$amount", fontWeight = FontWeight.Bold, color = PrimaryBlue)
                            }
                        }
                    }
                }
            }
        }

        if (showAddDialog) {
            AddDebtDialog(
                onDismiss = { showAddDialog = false },
                onSave = { person, amount ->
                    debts = debts + (person to amount)
                    showAddDialog = false
                }
            )
        }
    }
}

@Composable
fun AddDebtDialog(onDismiss: () -> Unit, onSave: (String, Double) -> Unit) {
    var person by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var isOwedToMe by remember { mutableStateOf(true) } // true = لي، false = علي

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("إضافة دين جديد", fontWeight = FontWeight.Bold) },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = isOwedToMe, onClick = { isOwedToMe = true })
                    Text("مستحق لي (أنا الدائن)")
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = !isOwedToMe, onClick = { isOwedToMe = false })
                    Text("مستحق علي (أنا المدين)")
                }
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = person,
                    onValueChange = { person = it },
                    label = { Text("اسم الشخص") },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(modifier = Modifier.height(8.dp))
                OutlinedTextField(
                    value = amount,
                    onValueChange = { amount = it },
                    label = { Text("المبلغ") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amountDouble = amount.toDoubleOrNull() ?: 0.0
                if (person.isNotBlank() && amountDouble > 0) {
                    val finalAmount = if (isOwedToMe) amountDouble else -amountDouble
                    onSave(person, finalAmount)
                }
            }) {
                Text("حفظ")
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("إلغاء") } }
    )
}
