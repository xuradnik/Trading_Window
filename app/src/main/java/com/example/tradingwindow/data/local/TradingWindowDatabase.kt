package com.example.tradingwindow.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.TypeConverters
import com.example.tradingwindow.data.local.dao.AlertsDao
import com.example.tradingwindow.data.local.dao.ArchiveDao
import com.example.tradingwindow.data.local.dao.WatchlistDao
import com.example.tradingwindow.data.local.entity.ArchivedMarketEntity
import com.example.tradingwindow.data.local.entity.PriceAlertEntity
import com.example.tradingwindow.data.local.entity.WatchlistMarketEntity

/**
 * Room database for the app, persisting the watchlist, archived markets and price alerts.
 * Registers [DatabaseConverters] for the custom column types and exposes a DAO per table.
 */
@Database(
    entities = [
        WatchlistMarketEntity::class,
        ArchivedMarketEntity::class,
        PriceAlertEntity::class
    ],
    version = 1,
    exportSchema = false
)
@TypeConverters(DatabaseConverters::class)
abstract class TradingWindowDatabase : RoomDatabase() {
    /** Provides access to the watchlist_markets table. */
    abstract fun watchlistDao(): WatchlistDao

    /** Provides access to the archived_markets table. */
    abstract fun archiveDao(): ArchiveDao

    /** Provides access to the price_alerts table. */
    abstract fun alertsDao(): AlertsDao

    companion object {
        @Volatile
        private var instance: TradingWindowDatabase? = null

        /**
         * Returns the process-wide singleton instance, creating it on first use with
         * double-checked locking so only one database is ever opened.
         *
         * @param context any context; the application context is used to avoid leaks.
         * @return the shared [TradingWindowDatabase] instance.
         */
        // Will exist only one instance of the db
        fun getInstance(context: Context): TradingWindowDatabase =
            instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    TradingWindowDatabase::class.java,
                    "trading_window.db"
                ).build().also { database ->
                    instance = database
                }
            }
    }
}
