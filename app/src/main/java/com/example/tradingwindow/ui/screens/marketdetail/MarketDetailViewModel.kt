package com.example.tradingwindow.ui.screens.marketdetail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.tradingwindow.data.repository.MarketRepository
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Backs the Market Detail screen for a single [symbol]. On creation it loads the market detail and
 * the one-day chart in parallel, and reloads the chart when a different time range is selected.
 * State is exposed through [uiState].
 */
class MarketDetailViewModel(
    private val symbol: String,
    private val repository: MarketRepository = MarketRepository()
) : ViewModel() {

    private val _uiState = MutableStateFlow(MarketDetailUiState()) //Copy of the original uiState
    /** Observable UI state for the Market Detail screen. */
    val uiState: StateFlow<MarketDetailUiState> = _uiState.asStateFlow() // Using uiState as immutable state flow for the UI to observe only

    init {
        if (symbol.isNotEmpty()) {
            loadAll(TimeRange.ONE_DAY)
        }
    }

    /**
     * Switches the chart to a new time range and reloads its points. No-op when the range is
     * already selected and chart data is present.
     *
     * @param range Time range to display.
     */
    fun onRangeSelected(range: TimeRange) {
        if (range == _uiState.value.selectedRange && _uiState.value.chartPoints.isNotEmpty()) {
            return
        }

        _uiState.update {
            it.copy(
                selectedRange = range,
                chartPoints = emptyList(),
                isChartLoading = true,
                chartError = null
            )
        }
        loadChart(range)
    }

    private fun loadAll(range: TimeRange) {
        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    isChartLoading = true,
                    selectedRange = range,
                    chartPoints = emptyList(),
                    error = null,
                    chartError = null
                )
            }

            // Load detail and chart separately
            val detailDeferred = async { runCatching { repository.getMarketDetail(symbol) } }
            val chartDeferred = async { runCatching { repository.getChartPoints(symbol, range.days) } }

            // Await both results and update the state together to avoid multiple state updates
            val detailResult = detailDeferred.await()
            val chartResult = chartDeferred.await()

            // Update the state with both results, showing the detail even if the chart fails, and vice versa
            _uiState.update { currentState ->
                val loadedDetail = detailResult.getOrNull() ?: currentState.detail
                val loadedChart = chartResult.getOrNull() ?: emptyList()

                // if the detail fails to load, we won't show the chart, so we set the chart error to the detail error, otherwise we show the chart error if it exists
                currentState.copy(
                    isLoading = false,
                    isChartLoading = false,
                    detail = loadedDetail,
                    chartPoints = loadedChart,
                    selectedRange = range,
                    error = detailResult.exceptionOrNull()?.message,
                    chartError = if (loadedDetail != null) {
                        chartResult.exceptionOrNull()?.message
                    } else {
                        null
                    }
                )
            }
        }
    }


    // Load only the chart points for the selected range, without affecting the already loaded market detail, and handle errors separately
    private fun loadChart(range: TimeRange) {
        viewModelScope.launch {
            val result = runCatching { repository.getChartPoints(symbol, range.days) }
            _uiState.update { currentState ->
                currentState.copy(
                    isChartLoading = false,
                    chartPoints = result.getOrNull() ?: emptyList(),
                    chartError = result.exceptionOrNull()?.message
                )
            }
        }
    }
}
