package com.example.tradingwindow.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.tradingwindow.data.local.entity.ArchivedMarketEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for the archived_markets table.
 * Exposes a reactive read plus insert/delete operations on [ArchivedMarketEntity].
 */
@Dao
interface ArchiveDao {
    /** Returns a reactive Flow of archived markets, most recently archived first. */
    @Query("SELECT * FROM archived_markets ORDER BY archivedAt DESC")
    fun observeMarkets(): Flow<List<ArchivedMarketEntity>>

    /** Inserts the archived market, or replaces the existing row with the same symbol. */
    @Upsert
    suspend fun upsert(market: ArchivedMarketEntity)

    /** Deletes the archived market identified by [symbol], if present. */
    @Query("DELETE FROM archived_markets WHERE symbol = :symbol")
    suspend fun deleteBySymbol(symbol: String)

    /** Clears the entire archive. */
    @Query("DELETE FROM archived_markets")
    suspend fun deleteAll()
}
