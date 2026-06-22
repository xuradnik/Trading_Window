package com.example.tradingwindow.ui.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.tradingwindow.R
import com.example.tradingwindow.domain.model.AlertDirection
import com.example.tradingwindow.domain.model.PriceAlert

/**
 * Singleton helper that builds and posts system notifications when a [PriceAlert] is triggered,
 * handling notification-permission checks and notification-channel creation.
 */
object PriceAlertNotifier {
    private const val CHANNEL_ID = "price-alerts"

    // check the permissions
    /**
     * Posts a notification informing the user that the given alert has been triggered.
     * No-ops when the POST_NOTIFICATIONS permission is missing on Android 13+. Creates the
     * notification channel as needed and selects an above/below message based on the alert direction.
     *
     * @param context Context used to read permissions, string resources, and the notification service.
     * @param alert The triggered alert whose details (symbol, name, target price, direction) drive the message.
     */
    fun notifyTriggeredAlert(context: Context, alert: PriceAlert) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        createNotificationChannel(context)

        val formattedTargetPrice = "%,.2f".format(alert.targetPrice)
        val description = when (alert.direction) {
            AlertDirection.ABOVE_OR_EQUAL -> context.getString(
                R.string.notification_description_above,
                alert.symbol,
                formattedTargetPrice
            )
            AlertDirection.BELOW_OR_EQUAL -> context.getString(
                R.string.notification_description_below,
                alert.symbol,
                formattedTargetPrice
            )
        }

        // build the notification with the alert details and description, and show it
        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(context.getString(R.string.notification_title, alert.name))
            .setContentText(description)
            .setStyle(NotificationCompat.BigTextStyle().bigText(description))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setAutoCancel(true)
            .build()

        // send the notification
        NotificationManagerCompat.from(context).notify(alert.id.toInt(), notification)
    }

    // create the notification channel for Android O and above, required for showing notifications
    private fun createNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }

        val manager = context.getSystemService(NotificationManager::class.java)
        val channel = NotificationChannel(
            CHANNEL_ID,
            context.getString(R.string.notifications_channel_name),
            NotificationManager.IMPORTANCE_DEFAULT
        )
        manager.createNotificationChannel(channel)
    }
}
