package com.mizan.app.ui.screens

import androidx.compose.foundation.background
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
import com.mizan.app.ui.theme.*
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
        modifier = Modifier
            .fillMaxSize()
            .background(BackgroundLight)
            .padding(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("محول العملات", fontSize = 24.sp, fontWeight = FontWeight.Bold, color = TextDark, modifier = Modifier.padding(bottom = 20.dp))

        if (isLoading) {
            CircularProgressIndicator(color = PrimaryBlue)
        } else if (rates.isEmpty()) {
            Text("تعذر تحميل الأسعار. تأكد من اتصال الإنترنت.", color = ExpenseRed)
        } else {
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.large,
                colors = CardDefaults.cardColors(containerColor = CardWhite),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    OutlinedTextField(
                        value = amountText,
                        onValueChange = { amountText = it },
                        label = { Text("المبلغ") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth(),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
                    )

                    Spacer(modifier = Modifier.height(16.dp))

                    CurrencyDropdown(label = "من عملة", selectedCurrency = fromCurrency, currencies = currencies, onCurrencySelected = { fromCurrency = it })

                    Spacer(modifier = Modifier.height(8.dp))

                    IconButton(
                        onClick = {
                            val temp = fromCurrency
                            fromCurrency = toCurrency
                            toCurrency = temp
                        },
                        modifier = Modifier.align(Alignment.CenterHorizontally)
                    ) {
                        Icon(Icons.Default.Refresh, contentDescription = "تبديل", tint = PrimaryBlue)
                    }

                    Spacer(modifier = Modifier.height(8.dp))

                    CurrencyDropdown(label = "إلى عملة", selectedCurrency = toCurrency, currencies = currencies, onCurrencySelected = { toCurrency = it })
                }
            }

            Spacer(modifier = Modifier.height(24.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(PrimaryBlue, shape = MaterialTheme.shapes.large)
                    .padding(24.dp),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Text("النتيجة", color = CardWhite.copy(alpha = 0.8f), fontSize = 14.sp)
                    Text(
                        text = String.format("%.2f %s", result, toCurrency),
                        fontSize = 32.sp,
                        fontWeight = FontWeight.Bold,
                        color = CardWhite
                    )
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
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = PrimaryBlue)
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
