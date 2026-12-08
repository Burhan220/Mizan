package com.mizan.app.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.mizan.app.data.remote.RetrofitClient
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CurrencyViewModel : ViewModel() {
    
    // تخزين الأسعار بناءً على الدولار
    private val _rates = MutableStateFlow<Map<String, Double>>(emptyMap())
    val rates: StateFlow<Map<String, Double>> = _rates.asStateFlow()

    private val _isLoading = MutableStateFlow(false)
    val isLoading: StateFlow<Boolean> = _isLoading.asStateFlow()

    init {
        fetchRates()
    }

    fun fetchRates(baseCurrency: String = "USD") {
        viewModelScope.launch {
            _isLoading.value = true
            try {
                val response = RetrofitClient.api.getRates(baseCurrency)
                _rates.value = response.rates
            } catch (e: Exception) {
                e.printStackTrace()
                // يمكن إضافة معالجة الأخطاء هنا لاحقاً
            } finally {
                _isLoading.value = false
            }
        }
    }

    // دالة تحويل العملات
    // مثال: تحويل 100 دولار إلى ريال يمني
    fun convert(amount: Double, fromCurrency: String, toCurrency: String): Double? {
        val currentRates = _rates.value
        if (currentRates.isEmpty()) return null

        // إذا كانت العملة الأساسية دولار (لأننا جلبنا الأسعار بناءً على الدولار)
        val amountInUsd = when (fromCurrency) {
            "USD" -> amount
            else -> {
                val fromRate = currentRates[fromCurrency] ?: return null
                amount / fromRate
            }
        }

        return when (toCurrency) {
            "USD" -> amountInUsd
            else -> {
                val toRate = currentRates[toCurrency] ?: return null
                amountInUsd * toRate
            }
        }
    }
}
