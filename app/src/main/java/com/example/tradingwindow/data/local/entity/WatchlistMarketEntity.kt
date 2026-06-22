package com.example.tradingwindow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tradingwindow.domain.model.MarketType

/**
 * Room entity backing the watchlist_markets table; a market the user is tracking.
 *
 * @property symbol ticker symbol, also the primary key.
 * @property name human-readable market name.
 * @property currentPrice last known price.
 * @property changePercent24h 24-hour price change in percent.
 * @property type market category (crypto, ETF, …).
 */
@Entity(tableName = "watchlist_markets")
data class WatchlistMarketEntity(
    @PrimaryKey val symbol: String,
    val name: String,
    val currentPrice: Double,
    val changePercent24h: Double,
    val type: MarketType
)
