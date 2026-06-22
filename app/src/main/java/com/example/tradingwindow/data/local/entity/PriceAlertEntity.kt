package com.example.tradingwindow.data.local.entity

import androidx.room.Entity
import androidx.room.PrimaryKey
import com.example.tradingwindow.domain.model.AlertDirection
import com.example.tradingwindow.domain.model.AlertStatus

/**
 * Room entity backing the price_alerts table; a user-defined price threshold for a market.
 *
 * @property id primary key of the alert.
 * @property symbol ticker symbol of the watched market.
 * @property name human-readable market name.
 * @property targetPrice price level at which the alert should fire.
 * @property status current alert state (active, triggered, dismissed).
 * @property direction whether the alert fires above-or-equal or below-or-equal the target.
 */
@Entity(tableName = "price_alerts")
data class PriceAlertEntity(
    @PrimaryKey val id: Long,
    val symbol: String,
    val name: String,
    val targetPrice: Double,
    val status: AlertStatus,
    val direction: AlertDirection
)
