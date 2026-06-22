package com.example.tradingwindow.data.remote

import com.example.tradingwindow.data.remote.dto.CoinGeckoChartResponse
import com.example.tradingwindow.data.remote.dto.CoinGeckoDetailDto
import com.example.tradingwindow.data.remote.dto.CoinGeckoMarketDto
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

/**
 * Retrofit service describing the subset of the CoinGecko v3 REST API the app consumes.
 * Each function maps to a coins endpoint and returns the corresponding DTO(s).
 */
interface CoinGeckoApiService {
    /**
     * Fetches market summaries for the requested coins.
     *
     * @param vsCurrency quote currency for prices.
     * @param ids comma-separated CoinGecko coin ids to fetch.
     * @param order sort order applied by the API.
     * @return list of [CoinGeckoMarketDto] summaries.
     */
    // get list of coins
    @GET("coins/markets")
    suspend fun getMarkets(
        @Query("vs_currency") vsCurrency: String = "usd",
        @Query("ids") ids: String = "bitcoin,ethereum,solana",
        @Query("order") order: String = "market_cap_desc"
    ): List<CoinGeckoMarketDto>

    /**
     * Fetches the detailed market record for a single coin.
     *
     * @param vsCurrency quote currency for prices.
     * @param id CoinGecko coin id to fetch.
     * @return list of [CoinGeckoDetailDto] (expected to hold a single element).
     */
    // get details of a coin
    @GET("coins/markets")
    suspend fun getMarketDetail(
        @Query("vs_currency") vsCurrency: String = "usd",
        @Query("ids") id: String
    ): List<CoinGeckoDetailDto>

    /**
     * Fetches historical price chart data for a coin.
     *
     * @param id CoinGecko coin id.
     * @param vsCurrency quote currency for prices.
     * @param days number of days of history to return.
     * @return a [CoinGeckoChartResponse] holding the price series.
     */
    // get market chart data for a coin
    @GET("coins/{id}/market_chart")
    suspend fun getMarketChart(
        @Path("id") id: String,
        @Query("vs_currency") vsCurrency: String = "usd",
        @Query("days") days: Int
    ): CoinGeckoChartResponse
}