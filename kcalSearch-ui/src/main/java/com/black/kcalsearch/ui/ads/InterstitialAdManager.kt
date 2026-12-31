package com.black.kcalsearch.ui.ads

import android.app.Activity
import android.content.Context
import android.content.pm.ApplicationInfo
import com.google.android.gms.ads.AdError
import com.google.android.gms.ads.AdRequest
import com.google.android.gms.ads.FullScreenContentCallback
import com.google.android.gms.ads.LoadAdError
import com.google.android.gms.ads.MobileAds
import com.google.android.gms.ads.RequestConfiguration
import com.google.android.gms.ads.interstitial.InterstitialAd
import com.google.android.gms.ads.interstitial.InterstitialAdLoadCallback
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton
import timber.log.Timber

/**
 * 전면 광고(Interstitial) 로드/표시를 담당.
 *
 * Application Context만 보관하며, Activity는 [showAd] 호출 시점에만 파라미터로 전달받아
 * 즉시 사용하고 저장하지 않는다 (Context 누수 방지).
 */
@Singleton
class InterstitialAdManager
    @Inject
    constructor(
        @ApplicationContext private val context: Context,
    ) {
        private var interstitialAd: InterstitialAd? = null

        init {
            if (isDebuggable) {
                // 디버그 빌드에서는 본인 기기를 테스트 기기로 등록해 실제 광고 ID로도
                // 안전한 테스트 광고만 노출되도록 한다. 등록되지 않은 기기로 실제 광고를
                // 직접 클릭하면 AdMob 정책 위반(invalid traffic)으로 계정이 정지될 수 있다.
                // Logcat의 "Ads" 태그에서 출력되는 본인 기기의 테스트 ID를 TEST_DEVICE_IDS에 추가할 것.
                MobileAds.setRequestConfiguration(
                    RequestConfiguration.Builder().setTestDeviceIds(TEST_DEVICE_IDS).build(),
                )
            }
            MobileAds.initialize(context) { status ->
                Timber.tag(TAG).d("MobileAds initialized: $status")
                loadAd()
            }
        }

        private fun loadAd() {
            InterstitialAd.load(
                context,
                AD_UNIT_ID,
                AdRequest.Builder().build(),
                object : InterstitialAdLoadCallback() {
                    override fun onAdLoaded(ad: InterstitialAd) {
                        Timber.tag(TAG).d("Interstitial ad loaded")
                        interstitialAd = ad
                    }

                    override fun onAdFailedToLoad(error: LoadAdError) {
                        Timber.tag(TAG).w("Interstitial ad failed to load: $error")
                        interstitialAd = null
                    }
                },
            )
        }

        /**
         * 로드된 전면 광고가 있으면 표시하고, 다음 표시를 위해 새 광고를 다시 로드한다.
         * 로드된 광고가 없으면 아무 동작 없이 다음 표시를 위한 로드만 시작한다.
         */
        fun showAd(activity: Activity) {
            val ad = interstitialAd
            if (ad == null) {
                Timber.tag(TAG).d("Interstitial ad not ready, skip showing")
                loadAd()
                return
            }

            ad.fullScreenContentCallback =
                object : FullScreenContentCallback() {
                    override fun onAdShowedFullScreenContent() {
                        Timber.tag(TAG).d("Interstitial ad shown")
                    }

                    override fun onAdDismissedFullScreenContent() {
                        Timber.tag(TAG).d("Interstitial ad dismissed")
                        interstitialAd = null
                        loadAd()
                    }

                    override fun onAdFailedToShowFullScreenContent(error: AdError) {
                        Timber.tag(TAG).w("Interstitial ad failed to show: $error")
                        interstitialAd = null
                        loadAd()
                    }
                }
            ad.show(activity)
        }

        private val isDebuggable: Boolean
            get() = (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

        companion object {
            private const val TAG = "InterstitialAdManager"
            private const val AD_UNIT_ID = "ca-app-pub-2645918334202556/4687279100"

            private val TEST_DEVICE_IDS = listOf("04A6FA43E7E26ED71D2212A13BE9C524")
        }
    }
