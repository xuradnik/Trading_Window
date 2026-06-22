package com.example.tradingwindow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tradingwindow.domain.model.MarketType

/**
 * Room entity backing the archived_markets table; a snapshot of a market saved by the user.
 *
 * @property symbol ticker symbol, also the primary key.
 * @property id stable identifier of the archived snapshot.
 * @property name human-readable market name.
 * @property price price at the time the snapshot was archived.
 * @property changePercent24h 24-hour price change in percent.
 * @property high24h highest price over the last 24 hours.
 * @property low24h lowest price over the last 24 hours.
 * @property volume24h trading volume over the last 24 hours.
 * @property marketCap market capitalization.
 * @property chartPoints chart price series, persisted as JSON via [com.example.tradingwindow.data.local.DatabaseConverters].
 * @property type market category (crypto, ETF, …).
 * @property archivedAt epoch millis when the snapshot was archived.
 */
@Entity(tableName = "archived_markets")
data class ArchivedMarketEntity(
    @PrimaryKey val symbol: String,
    val id: Long,
    val name: String,
    val price: Double,
    val changePercent24h: Double,
    val high24h: Double,
    val low24h: Double,
    val volume24h: Double,
    val marketCap: Double,
    val chartPoints: List<Float>,
    val type: MarketType,
    val archivedAt: Long
)
