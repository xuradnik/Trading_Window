package com.example.tradingwindow.ui.screens.archive

import com.example.tradingwindow.domain.model.ArchivedMarket

/**
 * Immutable UI state for the Archive screen.
 *
 * @property markets Markets that have been archived for offline viewing.
 * @property isLoading True while the archived markets are being loaded.
 * @property error Error message to display, or null when there is none.
 */
data class ArchiveUiState(
    val markets: List<ArchivedMarket> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)
