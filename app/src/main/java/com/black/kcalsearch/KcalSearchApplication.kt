package com.black.kcalsearch

import android.app.Application
import com.black.kcalsearch.ui.notification.NotificationChannels
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp
import timber.log.Timber

@HiltAndroidApp
class KcalSearchApplication : Application() {
    override fun onCreate() {
        super.onCreate()
        if (BuildConfig.DEBUG) {
            Timber.plant(Timber.DebugTree())
        } else {
            Timber.plant(CrashlyticsTree())
        }

        NotificationChannels.createDefaultChannels(this)
        // Firebase Console/Cloud Functions에서 이 토픽으로 발송하면 모든 설치 기기가 수신한다
        // (예: 매일 오후 2시 식사 기록 리마인더 예약 캠페인).
        FirebaseMessaging.getInstance().subscribeToTopic(NotificationChannels.DAILY_REMINDER_TOPIC)
    }
}
