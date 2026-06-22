package com.example.tradingwindow.ui.screens.watchlist

import com.example.tradingwindow.domain.model.Market

/**
 * Immutable UI state for the Watchlist screen.
 *
 * @property isLoading True while the watchlist is being loaded.
 * @property markets Markets the user has added to their watchlist.
 * @property error Error message to display, or null when there is none.
 */
data class WatchlistUiState(
    val isLoading: Boolean = false,
    val markets: List<Market> = emptyList(),
    val error: String? = null
)
