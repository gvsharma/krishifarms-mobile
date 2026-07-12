package com.krishifarms.mobile.core.notifications

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import android.os.Build
import com.krishifarms.mobile.R

object NotificationChannels {
    const val CRM_EVENTS = "crm_events"

    fun ensureCreated(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CRM_EVENTS,
            context.getString(R.string.notification_channel_crm_name),
            NotificationManager.IMPORTANCE_DEFAULT,
        ).apply {
            description = context.getString(R.string.notification_channel_crm_description)
        }
        manager.createNotificationChannel(channel)
    }
}
