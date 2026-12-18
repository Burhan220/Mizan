package com.mizan.app.data.remote

import com.google.gson.annotations.SerializedName
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import java.util.concurrent.TimeUnit

data class ExchangeRateResponse(
    val result: String? = null,
    @SerializedName("time_last_update_utc") val timeLastUpdateUtc: String? = null,
    @SerializedName("base_code") val baseCode: String? = null,
    val rates: Map<String, Double>? = null
)

interface CurrencyApi {
    // مثال: https://open.er-api.com/v6/latest/USD
    @GET("v6/latest/{base}")
    suspend fun getRates(@Path("base") base: String): ExchangeRateResponse
}

object RetrofitClient {
    private val client = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    val api: CurrencyApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://open.er-api.com/")
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CurrencyApi::class.java)
    }
}
