package com.example.tradingwindow.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO mapped from the CoinGecko `market_chart` endpoint response.
 *
 * @property prices price series where each inner list is a `[timestampMs, price]` pair.
 */
data class CoinGeckoChartResponse(
    @SerializedName("prices") val prices: List<List<Double>>
)