package com.mizan.app.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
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
import com.mizan.app.repository.convert
import com.mizan.app.ui.components.AppCard
import com.mizan.app.ui.components.CURRENCIES
import com.mizan.app.ui.components.ChipRow
import com.mizan.app.ui.components.NumberField
import com.mizan.app.ui.components.ScreenHeader
import com.mizan.app.ui.components.SectionTitle
import com.mizan.app.ui.components.currencyName
import com.mizan.app.ui.components.money
import com.mizan.app.ui.components.parseAmount
import com.mizan.app.viewmodel.MainViewModel

@Composable
fun CurrencyScreen(vm: MainViewModel) {
    val rates by vm.rates.collectAsState()
    val manual by vm.manualRates.collectAsState()
    val updated by vm.updatedAt.collectAsState()
    val busy by vm.busy.collectAsState()
    val message by vm.message.collectAsState()

    var amount by remember { mutableStateOf("1") }
    var from by remember { mutableStateOf("USD") }
    var to by remember { mutableStateOf("YER") }
    var base by remember { mutableStateOf("USD") }
    var mFrom by remember { mutableStateOf("SAR") }
    var mTo by remember { mutableStateOf("YER") }
    var mPrice by remember { mutableStateOf("") }

    val value = parseAmount(amount)
    val result = if (value != null) convert(value, from, to, rates) else null
    val unit = convert(1.0, from, to, rates)

    Column(Modifier.fillMaxSize()) {
        ScreenHeader("أسعار العملات وتحويلها")
        Column(
            Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(12.dp)
        ) {
            // ---- حالة الأسعار والتحديث ----
            AppCard {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("آخر تحديث للأسعار", color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text(if (updated.isBlank()) "لم تُحدَّث بعد" else updated, fontWeight = FontWeight.Bold)
                    }
                    if (busy) {
                        CircularProgressIndicator(modifier = Modifier.padding(8.dp))
                    } else {
                        Button(onClick = { vm.refreshRates() }) { Text("تحديث الأسعار") }
                    }
                }
                if (message.isNotBlank()) {
                    Text(message, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
                }
            }

            // ---- المحوّل ----
            SectionTitle("تحويل العملات")
            AppCard {
                NumberField(amount, { amount = it }, "المبلغ")
                Text("من", modifier = Modifier.padding(top = 8.dp), color = MaterialTheme.colorScheme.onSurfaceVariant)
                ChipRow(CURRENCIES, from) { from = it }
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
                    OutlinedButton(onClick = {
                        val t = from
                        from = to
                        to = t
                    }) { Text("⇅ تبديل") }
                }
                Text("إلى", color = MaterialTheme.colorScheme.onSurfaceVariant)
                ChipRow(CURRENCIES, to) { to = it }
                if (result != null && value != null) {
                    Text(
                        money(value) + " " + from + " = " + money(result) + " " + to,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                    if (unit != null) {
                        Text("1 " + from + " = " + money(unit) + " " + to, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                } else {
                    Text(
                        "لا يتوفر سعر لهذه العملات، اضغط «تحديث الأسعار».",
                        color = MaterialTheme.colorScheme.error,
                        modifier = Modifier.padding(top = 12.dp)
                    )
                }
            }

            // ---- قائمة الأسعار ----
            SectionTitle("الأسعار مقابل عملة واحدة")
            AppCard {
                Text("العملة الأساسية", color = MaterialTheme.colorScheme.onSurfaceVariant)
                ChipRow(CURRENCIES, base) { base = it }
                for (code in CURRENCIES) {
                    if (code == base) continue
                    val r = convert(1.0, base, code, rates)
                    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(currencyName(code) + " (" + code + ")" + (if (manual.containsKey(code) || manual.containsKey(base)) " ✎" else ""))
                        Text(if (r == null) "—" else money(r), fontWeight = FontWeight.Bold)
                    }
                }
                Text("✎ يعني أن السعر مثبّت يدوياً", color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(top = 4.dp))
            }

            // ---- سعر يدوي ----
            SectionTitle("تثبيت سعر يدوي")
            AppCard {
                Text(
                    "مفيد إذا كان سعر السوق عندك يختلف عن السعر الرسمي. مثال: 1 SAR = 140 YER.",
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text("1 وحدة من", modifier = Modifier.padding(top = 8.dp))
                ChipRow(CURRENCIES, mFrom) { mFrom = it }
                Text("تساوي")
                NumberField(mPrice, { mPrice = it }, "السعر")
                Text("من العملة")
                ChipRow(CURRENCIES, mTo) { mTo = it }
                Button(
                    onClick = {
                        val p = parseAmount(mPrice)
                        if (p == null) {
                            vm.message.value = "أدخل سعراً صحيحاً"
                        } else {
                            vm.setManualRate(mFrom, mTo, p)
                            mPrice = ""
                        }
                    },
                    modifier = Modifier.padding(top = 8.dp)
                ) { Text("حفظ السعر") }

                if (manual.isNotEmpty()) {
                    Text("الأسعار اليدوية الحالية", fontWeight = FontWeight.Bold, modifier = Modifier.padding(top = 12.dp))
                    for ((code, perUsd) in manual) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Text(code + ": " + money(perUsd) + " لكل 1 USD")
                            TextButton(onClick = { vm.clearManualRate(code) }) { Text("حذف") }
                        }
                    }
                }
            }
        }
    }
}
