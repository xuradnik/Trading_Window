package com.example.tradingwindow.ui.screens.watchlist

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tradingwindow.data.repository.WatchlistRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Backs the Watchlist screen. Exposes the user's watchlisted markets as UI state via [uiState] and
 * supports removing a market from the watchlist.
 */
// ViewModel for the watchlist screen, responsible for managing the watchlist data and exposing it to the UI
class WatchlistViewModel(
    application: Application,
    private val watchlistRepository: WatchlistRepository = WatchlistRepository(application)
) : AndroidViewModel(application) {

    /** Observable UI state for the Watchlist screen, derived from the watchlist store. */
    //
    val uiState = watchlistRepository.markets
        .map { WatchlistUiState(markets = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), WatchlistUiState()) // wait 5 seconds before stopping the flow

    /**
     * Removes a market from the watchlist.
     *
     * @param symbol Symbol of the market to remove.
     */
    fun removeFromWatchlist(symbol: String) {
        watchlistRepository.removeMarket(symbol)
    }
}
