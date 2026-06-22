package com.example.tradingwindow.data.repository

import android.content.Context
import com.example.tradingwindow.data.local.TradingWindowDatabase
import com.example.tradingwindow.data.local.entity.WatchlistMarketEntity
import com.example.tradingwindow.domain.model.Market
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Repository for the user's watchlist, sitting between [WatchlistDao] and the UI/domain layer.
 * Exposes the watchlist as an observable [StateFlow] of domain [Market]s and offers add, remove
 * and membership-check operations, mapping between entity and domain models.
 */
class WatchlistRepository(context: Context) {

    // The repository serves as an intermediary between the data source (the database) and the UI. It abstracts away the details of data access and provides a clean API for the UI to interact with the watchlist data.
    private val dao = TradingWindowDatabase.getInstance(context.applicationContext).watchlistDao()

    /** Observable list of watchlisted markets as domain models, kept in sync with the database. */
    val markets: StateFlow<List<Market>> = dao.observeMarkets()
        .map { items -> items.map { item -> item.toDomainModel() } }
        .stateIn(repositoryScope, SharingStarted.Eagerly, emptyList())

    /**
     * Adds a market to the watchlist if not already present (matched case-insensitively by symbol).
     * Runs on a background scope.
     *
     * @param market the market to add.
     */
    // add a market to the watchlist if it's not already in the watchlist, otherwise do nothing
    fun addMarket(market: Market) {
        if (markets.value.none { it.symbol.equals(market.symbol, ignoreCase = true) }) {
            repositoryScope.launch {
                dao.upsert(market.toEntity())
            }
        }
    }

    /**
     * Removes the market with the given symbol from the watchlist. Runs on a background scope.
     *
     * @param symbol ticker symbol of the market to remove (matched case-insensitively).
     */
    // remove a market from the watchlist by its symbol, if it's in the watchlist, otherwise do nothing
    fun removeMarket(symbol: String) {
        repositoryScope.launch {
            dao.deleteBySymbol(symbol.uppercase())
        }
    }
    /**
     * Checks whether a market is on the watchlist.
     *
     * @param symbol ticker symbol to look up (matched case-insensitively).
     * @return true if the market is currently watchlisted.
     */
    // check if a market is in the watchlist by its symbol, ignoring case
    fun isInWatchlist(symbol: String): Boolean =
        markets.value.any { it.symbol.equals(symbol, ignoreCase = true) }

    // when the user adds a market to the watchlist, we want to insert it into the database, and when the user removes a market from the watchlist, we want to delete it from the database.
    private companion object {
        private val repositoryScope = CoroutineScope(SupervisorJob() + Dispatchers.IO) // Runs on a background thread to avoid blocking the UI thread
    }

    // convert from model to db
    private fun Market.toEntity() = WatchlistMarketEntity(
        symbol = symbol.uppercase(),
        name = name,
        currentPrice = currentPrice,
        changePercent24h = changePercent24h,
        type = type
    )

    // convert from db to model
    private fun WatchlistMarketEntity.toDomainModel() = Market(
        symbol = symbol,
        name = name,
        currentPrice = currentPrice,
        changePercent24h = changePercent24h,
        type = type
    )
}
