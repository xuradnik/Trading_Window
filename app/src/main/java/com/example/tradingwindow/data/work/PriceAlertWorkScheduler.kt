package com.example.tradingwindow.data.work

import android.content.Context
import androidx.work.Constraints
import androidx.work.ExistingPeriodicWorkPolicy
import androidx.work.NetworkType
import androidx.work.PeriodicWorkRequestBuilder
import androidx.work.WorkManager
import com.example.tradingwindow.data.repository.AlertsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import java.util.concurrent.TimeUnit

/**
 * Schedules and cancels the periodic [PriceAlertWorker] via WorkManager based on whether any
 * alerts are active. Enqueues a unique 15-minute periodic job (requiring network) when needed
 * and cancels it otherwise.
 */
// Singleton object run on slow thread
object PriceAlertWorkScheduler {
    private const val WORK_NAME = "price-alert-refresh"
    private val schedulerScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    /**
     * Queries the database off the main thread for active alerts, then schedules or cancels the
     * background worker accordingly.
     *
     * @param context context used to access the database and WorkManager.
     */
    // Sync the alerts base on what is in the db, slow thread to prevent app lagging
    fun sync(context: Context) {
        schedulerScope.launch {
            sync(
                context = context,
                hasActiveAlerts = AlertsRepository(context).hasActiveAlerts()
            )
        }
    }

    /**
     * Schedules the periodic worker when alerts are active, or cancels it otherwise.
     *
     * @param context context used to access WorkManager.
     * @param hasActiveAlerts whether at least one alert is currently active.
     */
    // if there is an alert, set up the work for checking otherwise cancel the work
    fun sync(context: Context, hasActiveAlerts: Boolean) {
        if (hasActiveAlerts) {
            schedule(context)
        } else {
            cancel(context)
        }
    }

    // schedule periodic work
    private fun schedule(context: Context) {
        val request = PeriodicWorkRequestBuilder<PriceAlertWorker>(
            15,
            TimeUnit.MINUTES,
            5,
            TimeUnit.MINUTES
        )
            .setConstraints(
                Constraints.Builder()
                    .setRequiredNetworkType(NetworkType.CONNECTED)
                    .build()
            )
            .build()

        WorkManager.getInstance(context).enqueueUniquePeriodicWork(
            WORK_NAME,
            ExistingPeriodicWorkPolicy.UPDATE,
            request
        )
    }

    private fun cancel(context: Context) {
        WorkManager.getInstance(context).cancelUniqueWork(WORK_NAME)
    }
}
