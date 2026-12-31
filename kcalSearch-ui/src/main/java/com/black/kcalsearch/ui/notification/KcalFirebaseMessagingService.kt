package com.black.kcalsearch.ui.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.PendingIntent
import android.content.Intent
import android.content.pm.PackageManager
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.black.kcalsearch.resources.R
import com.black.kcalsearch.ui.main.MainActivity
import com.google.firebase.messaging.FirebaseMessagingService
import com.google.firebase.messaging.RemoteMessage

/**
 * 오후 2시 식사 기록 리마인더 등 서버(Firebase Console/Cloud Functions)에서 보낸 푸시를 수신해
 * 로컬 알림으로 표시한다. 알림 탭 시 [MainActivity]를 열어 홈 화면으로 진입한다.
 */
class KcalFirebaseMessagingService : FirebaseMessagingService() {

    override fun onMessageReceived(message: RemoteMessage) {
        super.onMessageReceived(message)
        val title =
            message.notification?.title ?: getString(R.string.notification_meal_reminder_title)
        val body =
            message.notification?.body ?: getString(R.string.notification_meal_reminder_body)
        showNotification(title, body)
    }

    // Lint가 아래 checkSelfPermission 가드를 NotificationManagerCompat.notify()의
    // MissingPermission 요구사항과 연결하지 못하는 알려진 false-positive가 있어 suppress한다.
    // (런타임 가드는 이미 존재하므로 실제로는 안전함.)
    @SuppressLint("MissingPermission")
    private fun showNotification(
        title: String,
        body: String,
    ) {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) !=
            PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val contentIntent =
            Intent(this, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
        val pendingIntent =
            PendingIntent.getActivity(
                this,
                0,
                contentIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )

        val notification =
            NotificationCompat.Builder(this, getString(R.string.notification_channel_id_reminder))
                .setSmallIcon(R.drawable.ic_nav_record)
                .setColor(getColor(R.color.brand_green))
                .setContentTitle(title)
                .setContentText(body)
                .setAutoCancel(true)
                .setContentIntent(pendingIntent)
                .build()

        NotificationManagerCompat.from(this).notify(NOTIFICATION_ID, notification)
    }

    private companion object {
        const val NOTIFICATION_ID = 2001
    }
}
