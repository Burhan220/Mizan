package com.mizan.app.ui.screens

import android.content.Context
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.Button
import androidx.compose.material.Card
import androidx.compose.material.DropdownMenu
import androidx.compose.material.DropdownMenuItem
import androidx.compose.material.MaterialTheme
import androidx.compose.material.OutlinedTextField
import androidx.compose.material.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.URL
import java.text.DateFormat
import java.util.Date

private data class Currency(val code: String, val label: String)
private val currencies = listOf(
    Currency("YER", "الريال اليمني"), Currency("SAR", "الريال السعودي"),
    Currency("USD", "الدولار الأمريكي"), Currency("AED", "الدرهم الإماراتي"),
    Currency("EUR", "اليورو"), Currency("EGP", "الجنيه المصري"),
    Currency("GBP", "الجنيه الإسترليني"), Currency("KWD", "الدينار الكويتي"),
    Currency("OMR", "الريال العماني"), Currency("QAR", "الريال القطري"),
    Currency("BHD", "الدينار البحريني"), Currency("JOD", "الدينار الأردني")
)

private fun preferences(context: Context) =
    context.getSharedPreferences("mizan_currency_settings", Context.MODE_PRIVATE)

private fun rateMap(context: Context): JSONObject =
    runCatching { JSONObject(preferences(context).getString("rates", "{}") ?: "{}") }
        .getOrDefault(JSONObject())

@Composable
private fun CurrencyPicker(
    selected: String,
    onSelected: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }
    Column(modifier = modifier) {
        Button(onClick = { expanded = true }, modifier = Modifier.fillMaxWidth()) {
            Text(currencies.firstOrNull { it.code == selected }?.let { "${it.label} (${it.code})" } ?: selected)
        }
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            currencies.forEach { currency ->
                DropdownMenuItem(onClick = {
                    onSelected(currency.code)
                    expanded = false
                }) { Text("${currency.label} (${currency.code})") }
            }
        }
    }
}

@Composable
fun SettingsScreen() {
    val context = LocalContext.current
    val prefs = remember { preferences(context) }
    val scope = rememberCoroutineScope()
    var base by remember { mutableStateOf(prefs.getString("base_currency", "YER") ?: "YER") }
    var from by remember { mutableStateOf("USD") }
    var to by remember { mutableStateOf("YER") }
    var amount by remember { mutableStateOf("1") }
    var rates by remember { mutableStateOf(rateMap(context)) }
    var updatedAt by remember { mutableStateOf(prefs.getLong("updated_at", 0L)) }
    var status by remember { mutableStateOf("يمكن تحديث الأسعار عند توفر الإنترنت.") }
    var loading by remember { mutableStateOf(false) }

    val fromRate = rates.optDouble(from, Double.NaN)
    val toRate = rates.optDouble(to, Double.NaN)
    val converted = amount.toDoubleOrNull()?.let { value ->
        if (fromRate.isFinite() && toRate.isFinite() && fromRate > 0.0) value / fromRate * toRate else null
    }

    Column(
        modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("إعدادات العملات", style = MaterialTheme.typography.h5)
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp)) {
                Text("العملة الأساسية للتطبيق", style = MaterialTheme.typography.subtitle1)
                Spacer(Modifier.height(6.dp))
                CurrencyPicker(selected = base, onSelected = {
                    base = it
                    prefs.edit().putString("base_currency", it).apply()
                })
                Text("يُستخدم هذا الاختيار لعرض العملة المفضلة. لا يتم تغيير القيم الأصلية المسجلة في دفاترك.")
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("محول العملات", style = MaterialTheme.typography.subtitle1)
                OutlinedTextField(
                    value = amount, onValueChange = { amount = it },
                    label = { Text("المبلغ") }, modifier = Modifier.fillMaxWidth(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
                Text("من")
                CurrencyPicker(selected = from, onSelected = { from = it })
                Text("إلى")
                CurrencyPicker(selected = to, onSelected = { to = it })
                Text(
                    text = converted?.let { "%.2f %s".format(it, to) }
                        ?: "لا تتوفر أسعار محفوظة لهاتين العملتين. حدّث الأسعار أولاً.",
                    style = MaterialTheme.typography.h6
                )
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("أسعار الصرف", style = MaterialTheme.typography.subtitle1)
                Text(if (updatedAt > 0L) "آخر تحديث: ${DateFormat.getDateTimeInstance().format(Date(updatedAt))}" else "لم يتم جلب أسعار بعد.")
                Text(status)
                Button(
                    onClick = {
                        if (loading) return@Button
                        loading = true
                        status = "جارٍ جلب أحدث الأسعار..."
                        scope.launch {
                            val result = withContext(Dispatchers.IO) {
                                runCatching {
                                    val connection = URL("https://open.er-api.com/v6/latest/USD").openConnection()
                                    connection.connectTimeout = 12000
                                    connection.readTimeout = 12000
                                    val body = connection.getInputStream().bufferedReader().use { it.readText() }
                                    val json = JSONObject(body)
                                    check(json.optString("result") == "success") { "لم ينجح مزود أسعار الصرف." }
                                    json.getJSONObject("rates")
                                }
                            }
                            loading = false
                            result.onSuccess { fresh ->
                                rates = fresh
                                updatedAt = System.currentTimeMillis()
                                prefs.edit().putString("rates", fresh.toString()).putLong("updated_at", updatedAt).apply()
                                status = "تم تحديث الأسعار بنجاح. الأسعار مرجعية وقد تختلف عن سعر السوق المحلي."
                            }.onFailure {
                                rates = rateMap(context)
                                status = if (updatedAt > 0L) {
                                    "تعذر الاتصال. يتم استخدام آخر أسعار محفوظة دون اتصال."
                                } else {
                                    "تعذر جلب الأسعار. تحقق من الإنترنت وحاول مجدداً."
                                }
                            }
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = !loading
                ) { Text(if (loading) "جارٍ التحديث..." else "تحديث أسعار العملات") }
            }
        }
        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text("حول التطبيق", style = MaterialTheme.typography.subtitle1)
                Text("Mizan — ميزان", style = MaterialTheme.typography.h6)
                Text("تطوير وإعداد")
                Text("Burhan Ahmed", style = MaterialTheme.typography.h6, color = MaterialTheme.colors.secondary)
                Text("الإصدار 1.0.0")
                Text("تطبيق شخصي لإدارة الديون والدخل والمصروفات.")
            }
        }
    }
}