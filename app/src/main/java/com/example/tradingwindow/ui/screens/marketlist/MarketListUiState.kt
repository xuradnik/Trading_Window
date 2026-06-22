package com.example.tradingwindow.ui.screens.marketlist

import com.example.tradingwindow.domain.model.Market

// all possible states for the market list screen
/** Sealed set of mutually exclusive UI states for the Market List screen. */
sealed class MarketListUiState {
    /** Markets are being fetched; no data is available yet. */
    object Loading : MarketListUiState()

    /**
     * Markets loaded successfully.
     *
     * @property markets Markets to display, already filtered by search query and selected filter.
     */
    data class Success(val markets: List<Market>) : MarketListUiState()

    /**
     * Loading the markets failed.
     *
     * @property message Human-readable error message.
     */
    data class Error(val message: String) : MarketListUiState()
}

/** Market-type filter applied to the market list. */
enum class MarketFilter { ALL, ETF, CRYPTO }