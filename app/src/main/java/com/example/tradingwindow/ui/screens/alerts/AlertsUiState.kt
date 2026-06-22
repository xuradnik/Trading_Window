package com.example.tradingwindow.ui.screens.alerts

import com.example.tradingwindow.domain.model.Market
import com.example.tradingwindow.domain.model.PriceAlert

/**
 * Immutable UI state for the Alerts screen.
 *
 * @property availableMarkets Markets that can be chosen when creating a new alert.
 * @property selectedMarket Market currently selected in the new-alert form, or null if none picked.
 * @property targetPriceInput Raw text entered in the target-price field.
 * @property alerts Existing price alerts shown in the active list (dismissed ones excluded).
 * @property isLoadingMarkets True while the initial market list is being fetched.
 * @property isRefreshing True while a refresh of markets and alert statuses is in progress.
 * @property isSaving True while a new alert is being persisted.
 * @property error Top-level error message for the markets/refresh load, or null.
 * @property formError Validation message for the new-alert form, or null.
 * @property message Transient one-shot message to surface in a snackbar, or null.
 */
data class AlertsUiState(
    val availableMarkets: List<Market> = emptyList(),
    val selectedMarket: Market? = null,
    val targetPriceInput: String = "",
    val alerts: List<PriceAlert> = emptyList(),
    val isLoadingMarkets: Boolean = true,
    val isRefreshing: Boolean = false,
    val isSaving: Boolean = false,
    val error: String? = null,
    val formError: String? = null,
    val message: String? = null
)
