package com.krishifarms.mobile.core.notifications

import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.krishifarms.mobile.MainActivity
import com.krishifarms.mobile.R
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PushNotificationHelper @Inject constructor(
    @ApplicationContext private val context: Context,
    private val pendingDeepLinkStore: PendingDeepLinkStore,
) {
    fun show(
        title: String,
        body: String,
        data: Map<String, String>,
    ) {
        NotificationChannels.ensureCreated(context)

        val type = data["type"]
        val deepLink = when (type) {
            "procurement" -> PendingDeepLink(
                type = type,
                id = data["id"],
                status = data["status"],
            )
            "farmer_comment" -> PendingDeepLink(
                type = type,
                farmerId = data["farmer_id"],
            )
            "document" -> PendingDeepLink(
                type = type,
                id = data["id"],
            )
            else -> null
        }
        deepLink?.let(pendingDeepLinkStore::set)

        val intent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TOP
            type?.let { putExtra(EXTRA_TYPE, it) }
            data["id"]?.let { putExtra(EXTRA_ID, it) }
            data["farmer_id"]?.let { putExtra(EXTRA_FARMER_ID, it) }
            data["status"]?.let { putExtra(EXTRA_STATUS, it) }
        }
        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId(data),
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, NotificationChannels.CRM_EVENTS)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        try {
            NotificationManagerCompat.from(context).notify(notificationId(data), notification)
        } catch (_: SecurityException) {
            // POST_NOTIFICATIONS not granted — ignore
        }
    }

    private fun notificationId(data: Map<String, String>): Int =
        (data["type"].orEmpty() + data["id"].orEmpty() + data["farmer_id"].orEmpty()).hashCode()

    companion object {
        const val EXTRA_TYPE = "type"
        const val EXTRA_ID = "id"
        const val EXTRA_FARMER_ID = "farmer_id"
        const val EXTRA_STATUS = "status"
    }
}
