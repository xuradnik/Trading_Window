package com.example.tradingwindow.ui.screens.marketlist

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tradingwindow.data.repository.MarketRepository
import com.example.tradingwindow.domain.model.Market
import com.example.tradingwindow.domain.model.MarketType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * Backs the Market List screen. Loads markets once, caches them, and re-derives the visible list
 * whenever the search query or type filter changes. State is exposed through [uiState], with the
 * current [searchQuery] and [selectedFilter] exposed as read-only Compose state.
 */
class MarketListViewModel(
    private val repository: MarketRepository = MarketRepository()
) : ViewModel() {

    // UI state flow to represent loading, success, and error states
    private val _uiState = MutableStateFlow<MarketListUiState>(MarketListUiState.Loading)
    /** Observable UI state (loading / success / error) for the Market List screen. */
    val uiState: StateFlow<MarketListUiState> = _uiState.asStateFlow()

    // Search query and selected filter state
    /** Current search query text; updated via [onSearchQueryChange]. */
    var searchQuery by mutableStateOf("")
        private set
    // Default filter is ALL, which shows both ETFs and Cryptos
    /** Currently selected market-type filter; updated via [onFilterChange]. */
    var selectedFilter by mutableStateOf(MarketFilter.ALL)
        private set

    // Cache of all markets to apply filters on, so we don't have to fetch from the internet every time
    private var allMarkets: List<Market> = emptyList()

    init {
        loadMarkets()
    }

    /** Fetches markets from the repository into the cache and applies the active filters, or emits an error state on failure. */
    // Loads the markets from the repository and updates the UI state accordingly
    fun loadMarkets() {
        viewModelScope.launch {
            _uiState.value = MarketListUiState.Loading  // Show loading state while fetching data
            try {
                allMarkets = repository.getMarkets()    // Fetch markets from the repository
                applyFilters()                          // Apply the current search query and filter to the fetched
            } catch (e: Exception) {
                _uiState.value = MarketListUiState.Error(e.message.orEmpty())
                                                        // Show error state if fetching fails
            }
        }
    }

    /**
     * Updates the search query and re-filters the cached markets.
     *
     * @param query New search text (matched against market name and symbol).
     */
    // Updates the search query and reapplies filters to update the displayed market list
    fun onSearchQueryChange(query: String) {
        searchQuery = query
        applyFilters()
    }

    /**
     * Updates the active market-type filter and re-filters the cached markets.
     *
     * @param filter Filter to apply.
     */
    // Updates the selected filter and reapplies filters to update the displayed market list
    fun onFilterChange(filter: MarketFilter) {
        selectedFilter = filter
        applyFilters()
    }

    // Applies the current search query and selected filter to the cached list of all markets, and updates the UI state with the filtered list
    private fun applyFilters() {
        var result = allMarkets     // Start with the full list of markets

        if (searchQuery.isNotBlank()) {         // If there is a search query, filter the markets by name or symbol containing the query
            result = result.filter { market ->
                market.name.contains(searchQuery, ignoreCase = true) ||
                market.symbol.contains(searchQuery, ignoreCase = true)
            }
        }

        result = when (selectedFilter) {        //  Then apply the selected filter to show only the relevant market types
            MarketFilter.ETF    -> result.filter { it.type == MarketType.ETF }
            MarketFilter.CRYPTO -> result.filter { it.type == MarketType.CRYPTO }
            MarketFilter.ALL    -> result
        }

        _uiState.value = MarketListUiState.Success(result)      // Update the UI state with the filtered list of markets
    }
}