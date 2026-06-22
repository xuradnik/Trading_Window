package com.example.tradingwindow.domain.model

/**
 * Domain model holding the full detail of a single market, shown on the market detail screen.
 *
 * @property symbol Ticker symbol of the market (e.g. "BTC").
 * @property name Human-readable market name.
 * @property currentPrice Latest price, in USD.
 * @property priceChange24h Absolute 24-hour price change, in USD.
 * @property priceChangePercent24h 24-hour price change, in percent.
 * @property high24h Highest price over the trailing 24 hours.
 * @property low24h Lowest price over the trailing 24 hours.
 * @property volume24h Trading volume over the trailing 24 hours.
 * @property marketCap Market capitalization.
 * @property type Market category (ETF or crypto).
 */
data class MarketDetail(
    val symbol: String,
    val name: String,
    val currentPrice: Double,
    val priceChange24h: Double,
    val priceChangePercent24h: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: Double,
    val type: MarketType
)