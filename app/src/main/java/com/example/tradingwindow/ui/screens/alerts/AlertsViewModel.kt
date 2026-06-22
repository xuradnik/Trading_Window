package com.example.tradingwindow.ui.screens.alerts

import android.app.Application
import androidx.annotation.StringRes
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tradingwindow.R
import com.example.tradingwindow.data.repository.AlertsRepository
import com.example.tradingwindow.data.repository.MarketRepository
import com.example.tradingwindow.data.work.PriceAlertWorkScheduler
import com.example.tradingwindow.domain.model.AlertDirection
import com.example.tradingwindow.domain.model.AlertStatus
import com.example.tradingwindow.domain.model.Market
import com.example.tradingwindow.domain.model.MarketType
import com.example.tradingwindow.domain.model.PriceAlert
import com.example.tradingwindow.ui.notifications.PriceAlertNotifier
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/**
 * Backs the Alerts screen. Loads the available markets and the user's price alerts, validates and
 * persists new alerts, refreshes alert statuses against live prices (firing notifications for any
 * newly triggered alert), and keeps the background price-check work scheduled while active alerts
 * exist. State is exposed through [uiState].
 */
// ViewModel for the alerts screen, responsible for managing the state and business logic related to price alerts
class AlertsViewModel(
    application: Application,
    private val alertsRepository: AlertsRepository = AlertsRepository(application),
    private val marketRepository: MarketRepository = MarketRepository()
) : AndroidViewModel(application) {

    // UI state flow to represent the current state of the alerts screen, including loading, error, and success states
    private val _uiState = MutableStateFlow(AlertsUiState()) // Backing mutable state flow to hold the current UI state, initialized with default values
    /** Observable UI state for the Alerts screen. */
    val uiState: StateFlow<AlertsUiState> = _uiState.asStateFlow() // Expose the UI state as an immutable StateFlow to the UI layer

    // Initialization block to load existing alerts and markets, and set up any necessary background work
    init {
        viewModelScope.launch {
            alertsRepository.alerts.collect { alerts ->
                PriceAlertWorkScheduler.sync(
                    getApplication(),
                    hasActiveAlerts = alerts.any { alert -> alert.status == AlertStatus.ACTIVE }
                )
                _uiState.update {
                    it.copy(
                        alerts = alerts.filterNot { alert -> alert.status == AlertStatus.DISMISSED }
                    )
                }
            }
        }

        refreshAlerts()
    }

    /**
     * Pre-selects a market in the new-alert form, typically when navigating in from a market screen.
     * No-op if any required field is missing. Falls back to a synthesized [Market] when the symbol
     * is not in the loaded list.
     *
     * @param symbol Market symbol to select.
     * @param name Display name of the market.
     * @param currentPrice Current price used for the fallback market.
     * @param typeName Name of the [MarketType]; defaults to crypto when unknown or null.
     */
    // Prefills the market selection based on provided parameters, which can be used when navigating from a market list to the alert creation screen
    fun prefillSelection(
        symbol: String?,
        name: String?,
        currentPrice: Double?,
        typeName: String?
    ) {
        if (symbol.isNullOrBlank() || name.isNullOrBlank() || currentPrice == null) {
            return
        }
 // Attempt to parse the market type from the provided type name, defaulting to crypto
        val marketType = typeName?.let {
            runCatching { MarketType.valueOf(it) }.getOrDefault(MarketType.CRYPTO)
        } ?: MarketType.CRYPTO

        // Create a fallback market object in case the provided symbol is not found in the available markets, using the provided parameters
        val fallbackMarket = Market(
            symbol = symbol,
            name = name,
            currentPrice = currentPrice,
            changePercent24h = 0.0,
            type = marketType
        )

        // Update the UI state to set the selected market based on the provided symbol, or use the fallback market if the symbol is not found in the available markets
        _uiState.update { state ->
            val selectedMarket = state.availableMarkets.firstOrNull { it.symbol == symbol } ?: fallbackMarket
            state.copy(selectedMarket = selectedMarket)
        }
    }


    /**
     * Selects the market matching [symbol] from the available markets and clears any form error.
     *
     * @param symbol Symbol of the market chosen in the dropdown.
     */
    // Handles the event when a market is selected from the dropdown
    fun onMarketSelected(symbol: String) {
        val market = _uiState.value.availableMarkets.firstOrNull { it.symbol == symbol } ?: return
        _uiState.update { it.copy(selectedMarket = market, formError = null) }
    }

    /**
     * Updates the target-price text field and clears any form error.
     *
     * @param value New raw text from the price input.
     */
    // Handles the event when the target price input is changed, updating the UI state accordingly
    fun onTargetPriceChange(value: String) {
        _uiState.update { it.copy(targetPriceInput = value, formError = null) }
    }

    /**
     * Validates the form and persists a new price alert. Sets [AlertsUiState.formError] and returns
     * early when no market is selected or the price is not a positive number; otherwise derives the
     * alert direction from the current price, upserts the alert, clears the input, and refreshes.
     */
    // Saves a new price alert based on the current UI state, performing validation and updating the repository, and then refreshing the alerts list
    fun saveAlert() {
         // validate the input
        val state = _uiState.value
        val selectedMarket = state.selectedMarket
        if (selectedMarket == null) {
            _uiState.update { it.copy(formError = appString(R.string.alerts_form_choose_market_error)) }
            return
        }

        // Attempt to parse the target price input as a double, and validate that it is a positive number
        val targetPrice = state.targetPriceInput.toDoubleOrNull()
        if (targetPrice == null || targetPrice <= 0.0) {
            _uiState.update { it.copy(formError = appString(R.string.alerts_form_invalid_price_error)) }
            return
        }

        // Determine the alert direction based on whether the target price is above or below the current price of the selected market
        val direction = if (targetPrice >= selectedMarket.currentPrice) {
            AlertDirection.ABOVE_OR_EQUAL
        } else {
            AlertDirection.BELOW_OR_EQUAL
        }

        // Update the UI state to indicate that the alert is being saved
        _uiState.update { it.copy(isSaving = true, formError = null) }

        // Upsert the alert in the repository, which will insert a new alert or update an existing one for the same market symbol
        alertsRepository.upsertAlert(
            PriceAlert(
                symbol = selectedMarket.symbol,
                name = selectedMarket.name,
                targetPrice = targetPrice,
                direction = direction
            )
        )

        // Update the UI state to indicate that the alert has been saved, clear the input field, and show a success message
        _uiState.update {
            it.copy(
                isSaving = false,
                targetPriceInput = "",
                message = appString(R.string.alerts_saved_message, selectedMarket.symbol)
            )
        }

        refreshAlerts(showSpinner = false)
    }


    /**
     * Marks the alert with the given id as dismissed so it is hidden from the active list.
     *
     * @param id Identifier of the alert to dismiss.
     */
    fun dismissAlert(id: Long) {
        alertsRepository.dismissAlert(id)
    }


    /**
     * Permanently deletes the alert with the given id.
     *
     * @param id Identifier of the alert to delete.
     */
    fun deleteAlert(id: Long) {
        alertsRepository.deleteAlert(id)
    }

    /**
     * Reloads the available markets, re-evaluates alert statuses against the latest prices, and
     * sends notifications for any newly triggered alerts. Updates loading/error state accordingly.
     *
     * @param showSpinner Whether to surface the refresh spinner; pass false for silent refreshes.
     */
    // Refreshes the list of markets and alerts, showing a loading spinner if specified, and updates the UI state accordingly based on the success or failure of the refresh operation
    fun refreshAlerts(showSpinner: Boolean = true) {

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoadingMarkets = it.availableMarkets.isEmpty(),
                    isRefreshing = showSpinner,
                    error = null
                )
            }

            // Fetch the latest markets from the repository
            runCatching { marketRepository.getMarkets() }
                .onSuccess { markets ->
                    val newlyTriggered = alertsRepository.refreshStatuses(markets)
                    newlyTriggered.forEach { alert ->
                        PriceAlertNotifier.notifyTriggeredAlert(getApplication(), alert)
                    }

                    // Update the UI state with the new list of markets
                    _uiState.update { state ->
                        val selectedMarket = state.selectedMarket?.let { selected ->
                            markets.firstOrNull { it.symbol == selected.symbol } ?: selected
                        }

                        // Update the UI state with the new markets, selected market, and any messages about triggered alerts
                        state.copy(
                            availableMarkets = markets,
                            selectedMarket = selectedMarket,
                            isLoadingMarkets = false,
                            isRefreshing = false,
                            error = null,
                            message = if (newlyTriggered.isNotEmpty()) {
                                appString(R.string.alerts_triggered_message, newlyTriggered.size)
                            } else {
                                state.message
                            }
                        )
                    }
                }
                .onFailure { error ->
                    _uiState.update {
                        it.copy(
                            isLoadingMarkets = false,
                            isRefreshing = false,
                            error = error.message ?: appString(R.string.alerts_refresh_error)
                        )
                    }
                }
        }
    }

    /** Clears the transient snackbar message after it has been shown. */
    // Clears any displayed message in the UI state
    fun consumeMessage() {
        _uiState.update { it.copy(message = null) }
    }

    // Helper function to get a string resource from the application context
    private fun appString(@StringRes resId: Int, vararg args: Any): String =
        getApplication<Application>().getString(resId, *args)
}
