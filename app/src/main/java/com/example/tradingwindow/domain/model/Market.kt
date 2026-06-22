package com.example.tradingwindow.domain.model

// Class of market
/**
 * Domain model representing a market summary as shown in list rows (Markets, Watchlist).
 *
 * @property symbol Ticker symbol of the market (e.g. "BTC").
 * @property name Human-readable market name.
 * @property currentPrice Latest price, in USD.
 * @property changePercent24h 24-hour price change, in percent.
 * @property type Market category (ETF or crypto).
 */
data class Market(
    val symbol: String,
    val name: String,
    val currentPrice: Double,    // USD type $$$$$
    val changePercent24h: Double,
    val type: MarketType
)

/**
 * Enumerates the supported market categories.
 *
 * - `ETF`: exchange-traded fund.
 * - `CRYPTO`: cryptocurrency.
 */
enum class MarketType { ETF, CRYPTO }