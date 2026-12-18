package com.mizan.app.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.mizan.app.data.remote.RetrofitClient

/**
 * أسعار العملات: كل سعر = عدد وحدات العملة مقابل 1 دولار.
 * الأسعار الرسمية من الإنترنت تُحفظ للعمل بدون اتصال،
 * ويمكن للمستخدم تثبيت سعر يدوي لأي عملة (مثل سعر الصرف في السوق).
 */
class CurrencyRepository(context: Context) {

    private val prefs = context.getSharedPreferences("mizan_prefs", Context.MODE_PRIVATE)
    private val gson = Gson()
    private val mapType = object : TypeToken<Map<String, Double>>() {}.type

    private fun readMap(key: String): Map<String, Double> {
        val json = prefs.getString(key, null) ?: return emptyMap()
        return try {
            gson.fromJson<Map<String, Double>>(json, mapType) ?: emptyMap()
        } catch (e: Exception) {
            emptyMap()
        }
    }

    fun official(): Map<String, Double> = readMap("official_rates")
    fun manual(): Map<String, Double> = readMap("manual_rates")
    fun rates(): Map<String, Double> = official() + manual()
    fun updatedAt(): String = prefs.getString("updated_at", "") ?: ""

    fun display(): String = prefs.getString("display_currency", "YER") ?: "YER"
    fun setDisplay(code: String) {
        prefs.edit().putString("display_currency", code).apply()
    }

    /** يعيد رسالة خطأ أو null عند النجاح */
    suspend fun refresh(): String? {
        return try {
            val r = RetrofitClient.api.getRates("USD")
            val rates = r.rates
            if (rates == null || rates.isEmpty()) {
                "لم تصل أسعار من الخادم"
            } else {
                prefs.edit()
                    .putString("official_rates", gson.toJson(rates))
                    .putString("updated_at", r.timeLastUpdateUtc ?: "")
                    .apply()
                null
            }
        } catch (e: Exception) {
            "تعذر تحديث الأسعار، تحقق من الإنترنت"
        }
    }

    /** يثبّت السعر: 1 [from] = [price] [to] ثم يحفظ سعر [to] مقابل الدولار */
    fun setManual(from: String, to: String, price: Double): String? {
        if (from == to) return "اختر عملتين مختلفتين"
        if (price <= 0.0) return "أدخل سعراً صحيحاً"
        val rf = rates()[from] ?: return "حدّث الأسعار أولاً"
        val m = manual().toMutableMap()
        m[to] = price * rf
        prefs.edit().putString("manual_rates", gson.toJson(m)).apply()
        return null
    }

    fun clearManual(code: String) {
        val m = manual().toMutableMap()
        m.remove(code)
        prefs.edit().putString("manual_rates", gson.toJson(m)).apply()
    }
}

/** تحويل مبلغ بين عملتين، أو null إن لم يتوفر سعر إحداهما */
fun convert(amount: Double, from: String, to: String, rates: Map<String, Double>): Double? {
    if (from == to) return amount
    val rf = rates[from] ?: return null
    val rt = rates[to] ?: return null
    if (rf == 0.0) return null
    return amount / rf * rt
}
