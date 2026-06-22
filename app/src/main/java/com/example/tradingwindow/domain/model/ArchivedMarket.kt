package com.example.tradingwindow.domain.model

// Here it is saved teh snapshot of the market for offline use
/**
 * Domain model representing a persisted snapshot of a market for offline viewing in the Archive tab.
 *
 * @property id Local database identifier; defaults to 0 for not-yet-persisted instances.
 * @property symbol Ticker symbol of the market (e.g. "BTC").
 * @property name Human-readable market name.
 * @property price Price captured at archival time, in USD.
 * @property changePercent24h 24-hour price change, in percent, at archival time.
 * @property high24h Highest price over the trailing 24 hours.
 * @property low24h Lowest price over the trailing 24 hours.
 * @property volume24h Trading volume over the trailing 24 hours.
 * @property marketCap Market capitalization at archival time.
 * @property chartPoints Sampled price points used to render the snapshot chart.
 * @property type Market category (ETF or crypto).
 * @property archivedAt Epoch-millis timestamp marking when the snapshot was archived.
 */
data class ArchivedMarket(
    val id: Long = 0,
    val symbol: String,
    val name: String,
    val price: Double,
    val changePercent24h: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: Double,
    val chartPoints: List<Float> = emptyList(),
    val type: MarketType,
    val archivedAt: Long
)
