package com.example.tradingwindow.data.repository

import android.content.Context
import com.example.tradingwindow.data.local.TradingWindowDatabase
import com.example.tradingwindow.data.local.entity.PriceAlertEntity
import com.example.tradingwindow.domain.model.AlertDirection
import com.example.tradingwindow.domain.model.AlertStatus
import com.example.tradingwindow.domain.model.Market
import com.example.tradingwindow.domain.model.PriceAlert
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * Repository for price alerts, sitting between [AlertsDao] and the UI/domain layer.
 * Exposes alerts as an observable [StateFlow] of domain [PriceAlert]s and offers create,
 * dismiss, delete and status-refresh operations, mapping between entity and domain models.
 */
//
class AlertsRepository(context: Context) {
    private val dao = TradingWindowDatabase.getInstance(context.applicationContext).alertsDao()

    /** Observable list of alerts as domain models, kept in sync with the database. */
    // converts the DB info to alerts and observes changes in the DB, so the UI can react to them
    val alerts: StateFlow<List<PriceAlert>> = dao.observeAlerts()
        .map { items -> items.map { item -> item.toDomainModel() } }
        .stateIn(repositoryScope, SharingStarted.Eagerly, emptyList())

    /**
     * Persists an alert. Existing alerts (non-zero id) are updated; new ones get the next free id.
     * The symbol is normalized to upper case before saving. Runs on a background scope.
     *
     * @param alert the alert to insert or update.
     */
    // if the alert has an id, update it, otherwise insert a new alert with a new id
    fun upsertAlert(alert: PriceAlert) {
        repositoryScope.launch {
            val nextId = alert.id.takeIf { it != 0L }
                ?: ((alerts.value.maxOfOrNull { it.id } ?: 0L) + 1L)
            dao.upsert(alert.copy(id = nextId, symbol = alert.symbol.uppercase()).toEntity())
        }
    }

    /**
     * Marks the alert as dismissed so it no longer fires. Runs on a background scope.
     *
     * @param id primary key of the alert to dismiss.
     */
    // when an alert is triggered, update the status to triggered, so the UI can react to it
    fun dismissAlert(id: Long) {
        repositoryScope.launch {
            dao.updateStatus(id, AlertStatus.DISMISSED.name)
        }
    }

    /**
     * Permanently deletes the alert. Runs on a background scope.
     *
     * @param id primary key of the alert to delete.
     */
    // delete the alert from the DB, so it won't be observed anymore and won't trigger in the future
    fun deleteAlert(id: Long) {
        repositoryScope.launch {
            dao.deleteAlert(id)
        }
    }

    /** @return true if any alert is currently active; used to decide whether to schedule background work. */
    suspend fun hasActiveAlerts(): Boolean = dao.hasActiveAlerts()

    /**
     * Re-evaluates active alerts against the latest market prices, persisting any that should
     * transition to triggered, and returns only those newly triggered on this pass.
     * Writes to the database only when at least one status changed.
     *
     * @param markets latest market snapshots used to look up current prices by symbol.
     * @return the alerts that transitioned to triggered during this refresh.
     */
    // Calculate the new status of the alerts based on the current prices of the markets, and return the newly triggered alerts
    suspend fun refreshStatuses(markets: List<Market>): List<PriceAlert> {
        val priceMap = markets.associateBy { it.symbol.uppercase() }
        val current = dao.getAlerts().map { item -> item.toDomainModel() }

        val updated = current.map { alert ->
            val currentPrice = priceMap[alert.symbol.uppercase()]?.currentPrice ?: return@map alert
            if (alert.status != AlertStatus.ACTIVE) {
                return@map alert
            }

            val shouldTrigger = when (alert.direction) {
                AlertDirection.ABOVE_OR_EQUAL -> currentPrice >= alert.targetPrice
                AlertDirection.BELOW_OR_EQUAL -> currentPrice <= alert.targetPrice
            }

            if (shouldTrigger) {
                alert.copy(status = AlertStatus.TRIGGERED)
            } else {
                alert
            }
        }

        // Compare the old and new alert lists to find which alerts were newly triggered
        val newlyTriggered = current.zip(updated).mapNotNull { (oldAlert, newAlert) ->
            if (oldAlert.status != AlertStatus.TRIGGERED && newAlert.status == AlertStatus.TRIGGERED) {
                newAlert
            } else {
                null
            }
        }

        // Only update the database if there are changes to avoid unnecessary writes and UI updates
        if (updated != current) {
            dao.upsertAll(updated.map { alert -> alert.toEntity() })
        }

        return newlyTriggered
    }

    //
    private companion object {
        private val repositoryScope =
            CoroutineScope(SupervisorJob() + Dispatchers.IO)  // Runs on separate thread to avoid blocking the UI

    }
        // convert the domain model to the DB entity for storage
    private fun PriceAlert.toEntity() = PriceAlertEntity(
        id = id,
        symbol = symbol.uppercase(),
        name = name,
        targetPrice = targetPrice,
        status = status,
        direction = direction
    )

        //convert the DB entity to the domain model for use in the app
    private fun PriceAlertEntity.toDomainModel() = PriceAlert(
        id = id,
        symbol = symbol,
        name = name,
        targetPrice = targetPrice,
        status = status,
        direction = direction
    )
}
