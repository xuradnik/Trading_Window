package com.example.tradingwindow.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO mapped from a CoinGecko `coins/markets` record, carrying the summary market fields.
 *
 * @property id CoinGecko coin id.
 * @property symbol ticker symbol of the coin.
 * @property name human-readable coin name.
 * @property currentPrice current price in the requested currency.
 * @property priceChangePercentage24h 24-hour price change in percent.
 */
data class CoinGeckoMarketDto(
    @SerializedName("id") val id: String,
    @SerializedName("symbol") val symbol: String,
    @SerializedName("name") val name: String,
    @SerializedName("current_price") val currentPrice: Double,
    @SerializedName("price_change_percentage_24h") val priceChangePercentage24h: Double
)