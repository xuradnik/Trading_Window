package com.example.tradingwindow.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Singleton that builds and holds the configured Retrofit stack for the CoinGecko API.
 * Sets the base URL, an OkHttp client with logging and 30s timeouts, and the Gson converter.
 */
object RetrofitClient {
    private const val BASE_URL = "https://api.coingecko.com/api/v3/"

    // Configure OkHttpClient with logging and timeouts
    private val httpClient = OkHttpClient.Builder()
        .addInterceptor(HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        })
        .connectTimeout(30, TimeUnit.SECONDS)
        .readTimeout(30, TimeUnit.SECONDS)
        .writeTimeout(30, TimeUnit.SECONDS)
        .build()

    /** Lazily created [CoinGeckoApiService] backed by the shared Retrofit/OkHttp stack. */
    //
    val apiService: CoinGeckoApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(httpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(CoinGeckoApiService::class.java)
    }
}