package com.example.tradingwindow.domain.model

// Alert class for markets
/**
 * Domain model representing a user-configured price alert for a market.
 *
 * @property id Local database identifier; defaults to 0 for not-yet-persisted instances.
 * @property symbol Ticker symbol the alert watches (e.g. "BTC").
 * @property name Human-readable market name.
 * @property targetPrice Price threshold, in USD, that triggers the alert.
 * @property status Current lifecycle state of the alert; defaults to [AlertStatus.ACTIVE].
 * @property direction Whether the alert fires when price rises to or falls to the target;
 * defaults to [AlertDirection.ABOVE_OR_EQUAL].
 */
data class PriceAlert(
    val id: Long = 0,
    val symbol: String,
    val name: String,
    val targetPrice: Double,
    val status: AlertStatus = AlertStatus.ACTIVE,
    val direction: AlertDirection = AlertDirection.ABOVE_OR_EQUAL
)

/**
 * Enumerates the lifecycle states of a [PriceAlert].
 *
 * - `ACTIVE`: armed and watching the price.
 * - `TRIGGERED`: target price reached and the alert has fired.
 * - `DISMISSED`: dismissed by the user.
 */
enum class AlertStatus { ACTIVE, TRIGGERED, DISMISSED }

/**
 * Enumerates the price-crossing direction that triggers a [PriceAlert].
 *
 * - `ABOVE_OR_EQUAL`: fires when the price rises to or above the target.
 * - `BELOW_OR_EQUAL`: fires when the price falls to or below the target.
 */
enum class AlertDirection { ABOVE_OR_EQUAL, BELOW_OR_EQUAL }
