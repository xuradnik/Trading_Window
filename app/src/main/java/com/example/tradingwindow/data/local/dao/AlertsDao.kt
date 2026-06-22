package com.example.tradingwindow.data.local.dao

import androidx.room.Dao
import androidx.room.Query
import androidx.room.Upsert
import com.example.tradingwindow.data.local.entity.PriceAlertEntity
import kotlinx.coroutines.flow.Flow

/**
 * Room DAO for the price_alerts table.
 * Exposes reactive and one-shot reads plus insert/update/delete operations on [PriceAlertEntity].
 */
@Dao
interface AlertsDao {
    /** Returns a reactive Flow of all alerts, newest id first; re-emits on every table change. */
    @Query("SELECT * FROM price_alerts ORDER BY id DESC")
    fun observeAlerts(): Flow<List<PriceAlertEntity>>

    /** Returns a one-shot snapshot of all alerts, newest id first. */
    @Query("SELECT * FROM price_alerts ORDER BY id DESC")
    suspend fun getAlerts(): List<PriceAlertEntity>

    /** @return true if at least one alert currently has status `ACTIVE`. */
    @Query("SELECT COUNT(*) > 0 FROM price_alerts WHERE status = 'ACTIVE'")
    suspend fun hasActiveAlerts(): Boolean

    /** Inserts the alert, or replaces the existing row with the same primary key. */
    @Upsert
    suspend fun upsert(alert: PriceAlertEntity)

    /** Inserts or replaces every alert in the list in a single transaction. */
    @Upsert
    suspend fun upsertAll(alerts: List<PriceAlertEntity>)

    /**
     * Updates the status column of a single alert.
     *
     * @param id primary key of the alert to update.
     * @param status the new [com.example.tradingwindow.domain.model.AlertStatus] name to store.
     */
    @Query("UPDATE price_alerts SET status = :status WHERE id = :id")
    suspend fun updateStatus(id: Long, status: String)

    /** Deletes the alert with the given primary key, if present. */
    @Query("DELETE FROM price_alerts WHERE id = :id")
    suspend fun deleteAlert(id: Long)
}
