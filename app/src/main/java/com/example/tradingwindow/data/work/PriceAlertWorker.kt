package com.example.tradingwindow.data.work

import android.content.Context
import android.util.Log
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.example.tradingwindow.data.repository.AlertsRepository
import com.example.tradingwindow.data.repository.MarketRepository
import com.example.tradingwindow.ui.notifications.PriceAlertNotifier

/**
 * WorkManager [CoroutineWorker] that periodically refreshes price-alert statuses in the background.
 * Fetches the latest markets, re-evaluates active alerts and posts a notification for each newly
 * triggered one; self-cancels its schedule when no alerts remain active.
 */
class PriceAlertWorker(
    appContext: Context,
    workerParams: WorkerParameters
) : CoroutineWorker(appContext, workerParams) {
    companion object {
        private const val TAG = "PriceAlertWorker"
    }

    private val alertsRepository = AlertsRepository(appContext)
    private val marketRepository = MarketRepository()

    /**
     * Runs one background refresh pass: cancels future work and succeeds if no alerts are active,
     * otherwise refreshes statuses against fresh market data and notifies newly triggered alerts.
     *
     * @return [Result.success] on completion, or [Result.retry] if the refresh fails.
     */
    // Check for active alerts, if there are none, cancel the work and return success
    override suspend fun doWork(): Result {
        if (!alertsRepository.hasActiveAlerts()) {
            PriceAlertWorkScheduler.sync(applicationContext, hasActiveAlerts = false)
            return Result.success()
        }

        return runCatching {
            val markets = marketRepository.getMarkets()                                 // Get the latest market data to check against the alert
            val newlyTriggered = alertsRepository.refreshStatuses(markets)              // Refresh the alert statuses based on the latest market data, and get the list of alerts that were newly triggered
            newlyTriggered.forEach { alert ->
                PriceAlertNotifier.notifyTriggeredAlert(applicationContext, alert)
            }
            Result.success()
        }.getOrElse { error ->
            Log.e(TAG, "Failed to refresh alerts in the background.", error)
            Result.retry()
        }
    }
}
