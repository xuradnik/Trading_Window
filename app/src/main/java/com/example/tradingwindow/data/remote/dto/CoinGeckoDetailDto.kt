package com.example.tradingwindow.data.remote.dto

import com.google.gson.annotations.SerializedName

/**
 * DTO mapped from a CoinGecko `coins/markets` record, carrying the detailed market fields.
 *
 * @property symbol ticker symbol of the coin.
 * @property name human-readable coin name.
 * @property currentPrice current price in the requested currency.
 * @property priceChange24h absolute price change over the last 24 hours.
 * @property priceChangePercentage24h 24-hour price change in percent.
 * @property high24h highest price over the last 24 hours.
 * @property low24h lowest price over the last 24 hours.
 * @property totalVolume trading volume over the last 24 hours.
 * @property marketCap market capitalization.
 */
data class CoinGeckoDetailDto(
    @SerializedName("symbol") val symbol: String,
    @SerializedName("name") val name: String,
    @SerializedName("current_price") val currentPrice: Double,
    @SerializedName("price_change_24h") val priceChange24h: Double,
    @SerializedName("price_change_percentage_24h") val priceChangePercentage24h: Double,
    @SerializedName("high_24h") val high24h: Double,
    @SerializedName("low_24h") val low24h: Double,
    @SerializedName("total_volume") val totalVolume: Double,
    @SerializedName("market_cap") val marketCap: Double
)