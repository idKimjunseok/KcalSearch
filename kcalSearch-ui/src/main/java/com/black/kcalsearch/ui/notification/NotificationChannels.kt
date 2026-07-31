package com.black.kcalsearch.ui.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Context
import androidx.core.content.getSystemService
import com.black.kcalsearch.resources.R

object NotificationChannels {
    /** 서버(Firebase Console)에서 오후 2시 리마인더 등을 보낼 때 구독 대상으로 사용하는 토픽. */
    const val DAILY_REMINDER_TOPIC = "daily_reminder"

    fun createDefaultChannels(context: Context) {
        val channel =
            NotificationChannel(
                context.getString(R.string.notification_channel_id_reminder),
                context.getString(R.string.notification_channel_name_reminder),
                NotificationManager.IMPORTANCE_DEFAULT,
            ).apply {
                description = context.getString(R.string.notification_channel_description_reminder)
            }
        context.getSystemService<NotificationManager>()?.createNotificationChannel(channel)
    }
}
