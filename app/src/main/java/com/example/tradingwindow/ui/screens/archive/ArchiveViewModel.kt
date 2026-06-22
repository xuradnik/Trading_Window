package com.example.tradingwindow.ui.screens.archive

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.tradingwindow.data.repository.ArchiveRepository
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn

/**
 * Backs the Archive screen. Exposes the persisted archived markets as UI state via [uiState] and
 * supports removing a single market or clearing the whole archive.
 */
class ArchiveViewModel(
    application: Application,
    private val archiveRepository: ArchiveRepository = ArchiveRepository(application)
) : AndroidViewModel(application) {

    /** Observable UI state for the Archive screen, derived from the archived-markets store. */
    val uiState = archiveRepository.markets
        .map { ArchiveUiState(markets = it) }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ArchiveUiState())

    /**
     * Removes a single archived market.
     *
     * @param symbol Symbol of the archived market to remove.
     */
    fun removeArchivedMarket(symbol: String) {
        archiveRepository.removeMarket(symbol)
    }

    /** Clears every archived market. */
    fun clearAll() {
        archiveRepository.clearAll()
    }
}
