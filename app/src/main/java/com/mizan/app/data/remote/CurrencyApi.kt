package com.mizan.app.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

// نموذج استقبال البيانات من الإنترنت
data class ExchangeRateResponse(
    val rates: Map<String, Double>
)

interface CurrencyApi {
    @GET("v6/latest/{base}")
    suspend fun getRates(@Path("base") base: String): ExchangeRateResponse
}

object RetrofitClient {
    private const val BASE_URL = "https://open.er-api.com/"
    
    val api: CurrencyApi by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CurrencyApi::class.java)
    }
}
