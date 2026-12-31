package com.black.kcalsearch

import android.app.Application
import com.black.kcalsearch.data.image.FoodImageStore
import com.black.kcalsearch.ui.notification.NotificationChannels
import com.google.firebase.messaging.FirebaseMessaging
import dagger.hilt.android.HiltAndroidApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch
import timber.log.Timber
import java.io.IOException
import javax.inject.Inject

@HiltAndroidApp
class KcalSearchApplication : Application() {
    @Inject
    lateinit var foodImageStore: FoodImageStore

    private val applicationScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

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
        compressExistingFoodImages()
    }

    private fun compressExistingFoodImages() {
        applicationScope.launch {
            try {
                foodImageStore.compressExisting()
            } catch (e: IOException) {
                Timber.w(e, "Failed to compress existing food images")
            }
        }
    }
}
