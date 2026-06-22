package com.example.tradingwindow.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.tradingwindow.data.local.entity.WatchlistMarketEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for the watchlist_markets table.
 * Exposes a reactive read plus insert/delete operations on [WatchlistMarketEntity].
 */
@Dao
interface WatchlistDao {
    /** Returns a reactive Flow of watchlisted markets ordered by symbol ascending. */
    @Query("SELECT * FROM watchlist_markets ORDER BY symbol ASC")
    fun observeMarkets(): Flow<List<WatchlistMarketEntity>>

    /** Inserts the market, or replaces the existing row with the same symbol. */
    @Upsert
    suspend fun upsert(market: WatchlistMarketEntity)

    /** Deletes the watchlisted market identified by [symbol], if present. */
    @Query("DELETE FROM watchlist_markets WHERE symbol = :symbol")
    suspend fun deleteBySymbol(symbol: String)
}
