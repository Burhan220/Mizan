package com.mizan.app.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.mizan.app.viewmodel.CurrencyViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyScreen(viewModel: CurrencyViewModel) {
    val rates by viewModel.rates.collectAsState()
    val isLoading by viewModel.isLoading.collectAsState()

    var amountText by remember { mutableStateOf("1") }
    var fromCurrency by remember { mutableStateOf("USD") }
    var toCurrency by remember { mutableStateOf("YER") }

    val currencies = listOf("USD", "YER", "SAR", "AED", "EUR", "EGP", "KWD", "OMR")

    val result = if (amountText.isNotEmpty()) {
        viewModel.convert(amountText.toDoubleOrNull() ?: 0.0, fromCurrency, toCurrency) ?: 0.0
    } else 0.0

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("محول العملات", fontSize = 24.sp, fontWeight = FontWeight.Bold, modifier = Modifier.padding(bottom = 20.dp))

        if (isLoading) {
            CircularProgressIndicator()
        } else if (rates.isEmpty()) {
            Text("تعذر تحميل الأسعار. تأكد من اتصال الإنترنت.", color = Color.Red)
        } else {
            OutlinedTextField(
                value = amountText,
                onValueChange = { amountText = it },
                label = { Text("المبلغ") },
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            CurrencyDropdown(label = "من عملة", selectedCurrency = fromCurrency, currencies = currencies, onCurrencySelected = { fromCurrency = it })

            Spacer(modifier = Modifier.height(10.dp))

            IconButton(onClick = {
                val temp = fromCurrency
                fromCurrency = toCurrency
                toCurrency = temp
            }) {
                Icon(Icons.Default.Refresh, contentDescription = "تبديل", tint = MaterialTheme.colorScheme.primary)
            }

            Spacer(modifier = Modifier.height(10.dp))

            CurrencyDropdown(label = "إلى عملة", selectedCurrency = toCurrency, currencies = currencies, onCurrencySelected = { toCurrency = it })

            Spacer(modifier = Modifier.height(30.dp))

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Column(modifier = Modifier.padding(20.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Text(text = "النتيجة", fontSize = 16.sp)
                    Text(text = String.format("%.2f %s", result, toCurrency), fontSize = 32.sp, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CurrencyDropdown(label: String, selectedCurrency: String, currencies: List<String>, onCurrencySelected: (String) -> Unit) {
    var expanded by remember { mutableStateOf(false) }
    ExposedDropdownMenuBox(expanded = expanded, onExpandedChange = { expanded = !expanded }, modifier = Modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = selectedCurrency,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            modifier = Modifier.menuAnchor().fillMaxWidth()
        )
        ExposedDropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            currencies.forEach { currency ->
                DropdownMenuItem(text = { Text(currency) }, onClick = {
                    onCurrencySelected(currency)
                    expanded = false
                })
            }
        }
    }
}
