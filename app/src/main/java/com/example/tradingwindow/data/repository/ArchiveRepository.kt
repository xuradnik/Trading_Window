package com.example.tradingwindow.data.repository

import android.content.Context
import com.example.tradingwindow.data.local.TradingWindowDatabase
import com.example.tradingwindow.data.local.entity.ArchivedMarketEntity
import com.example.tradingwindow.domain.model.ArchivedMarket
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch


/**
 * Repository for archived market snapshots, sitting between [ArchiveDao] and the UI/domain layer.
 * Exposes the archive as an observable [StateFlow] of domain [ArchivedMarket]s and offers
 * save, remove and clear operations, mapping between entity and domain models.
 */
class ArchiveRepository(context: Context) {
    // The repository serves as an intermediary between the DB and the UI.
    private val dao = TradingWindowDatabase.getInstance(context.applicationContext).archiveDao()

    /** Observable list of archived markets as domain models, kept in sync with the database. */
    val markets: StateFlow<List<ArchivedMarket>> = dao.observeMarkets() // Convert from db to model
        .map { items -> items.map { item -> item.toDomainModel() } }
        .stateIn(repositoryScope, SharingStarted.Eagerly, emptyList())

    /**
     * Saves a market snapshot to the archive, reusing the existing id when the symbol is already
     * archived and stamping the current time as the archived-at timestamp. Runs on a background scope.
     *
     * @param market the market snapshot to archive or update.
     */
    // Save a merket to a archive, if the market is already in the archive, update it
    fun upsertMarket(market: ArchivedMarket) {
        val current = markets.value
        val updatedMarket = market.copy(
            id = current.firstOrNull { it.symbol.equals(market.symbol, ignoreCase = true) }?.id
                ?: market.id.takeIf { it != 0L }
                ?: System.currentTimeMillis(),
            symbol = market.symbol.uppercase(),
            archivedAt = System.currentTimeMillis()
        )
        repositoryScope.launch {
            dao.upsert(updatedMarket.toEntity())
        }
    }

    /**
     * Removes the archived market with the given symbol. Runs on a background scope.
     *
     * @param symbol ticker symbol of the market to remove (matched case-insensitively).
     */
    fun removeMarket(symbol: String) {
        repositoryScope.launch {
            dao.deleteBySymbol(symbol.uppercase())
        }
    }

    /** Clears the entire archive. Runs on a background scope. */
    fun clearAll() {
        repositoryScope.launch {
            dao.deleteAll()
        }
    }

    private companion object {
        private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO) // Runs on a background thread to avoid blocking the UI thread
    }

    private fun ArchivedMarket.toEntity() = ArchivedMarketEntity(
        symbol = symbol.uppercase(),
        id = id,
        name = name,
        price = price,
        changePercent24h = changePercent24h,
        high24h = high24h,
        low24h = low24h,
        volume24h = volume24h,
        marketCap = marketCap,
        chartPoints = chartPoints,
        type = type,
        archivedAt = archivedAt
    )

    private fun ArchivedMarketEntity.toDomainModel() = ArchivedMarket(
        id = id,
        symbol = symbol,
        name = name,
        price = price,
        changePercent24h = changePercent24h,
        high24h = high24h,
        low24h = low24h,
        volume24h = volume24h,
        marketCap = marketCap,
        chartPoints = chartPoints,
        type = type,
        archivedAt = archivedAt
    )
}
